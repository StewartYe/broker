package vip.bitcove.nexus.component;

import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.core.dto.*;
import vip.bitcove.nexus.dao.repository.ClearingResultRepository;
import vip.bitcove.nexus.dao.repository.StickRepository;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;

@Slf4j
@Component
public class MarketsImpl implements Markets {

    final ConcurrentHashMap<String, SymbolIndex> indices = new ConcurrentHashMap<>();

    private boolean loaded = false;

    @Autowired
    StickRepository sticks;

    @Autowired
    ClearingResultRepository clearingResultRepository;

    @Autowired
    MetaWatchdog watchdog;

    @PostConstruct
    public void load() {
        Map<String, List<Stick>> loaded = new HashMap<>();
        for (Symbol s : watchdog.symbols()) {
            List<Stick> m1 = sticks.findAll(s.getBase(), s.getQuote());
            m1.forEach(m -> m.setQuote(s.getQuote()).setBase(s.getBase()));
            loaded.put(s.key(), m1);
        }
        init(loaded, System.currentTimeMillis());
    }

    @Override
    public void init(Map<String, List<Stick>> loaded, Long timestamp) {
        for (var s : loaded.entrySet()) {
            LinkedList<Stick> dense = new LinkedList<>();
            for (Stick m : s.getValue()) {
                m.setScale(Scale.MINUTE.getMillis());
                while (!dense.isEmpty() && dense.peekLast().getId() + m.getScale() < m.getId()) {
                    var last = dense.peekLast();
                    dense.add(new Stick(last.getId() + last.getScale(),
                            last.getScale(),
                            last.getClose(),
                            BigDecimal.ZERO,
                            last.getBase(),
                            last.getQuote(),
                            last.getLastCr()));
                }
                dense.add(m);
            }
            if (!dense.isEmpty()) {
                Stick sti = dense.getLast();
                var crs = clearingResultRepository.selectAfter(sti.getBase(), sti.getQuote(), sti.getLastCr(), 1);
                if (!crs.isEmpty()) {
                    timestamp = crs.get(0).getTimestamp().getTime();
                }
            }
            indices.put(s.getKey(), new SymbolIndex(dense, timestamp));
        }
        this.loaded = true;
    }

    @Override
    public boolean isLoaded() {
        return loaded;
    }

    @Override
    public Map<String, Stick> getDailyIndex() {
        try {
            var r = new HashMap<String, Stick>();
            for (String key : indices.keySet()) {
                var si = indices.get(key);
                if (si != null && !si.isEmpty()) {
                    r.put(key, si.getDailyIndex());
                }
            }
            return r;
        } catch (Exception e) {
            log.error("error", e);
            return new HashMap<>();
        }
    }

    @Override
    public List<Stick> getSticks(String symbol, Scale scale) {
        List<Stick> allStick = indices.get(symbol).getSticks(scale);
        if (allStick.size() <= scale.getPushCount()) {
            return allStick;
        }
        return allStick.subList(allStick.size() - scale.getPushCount(), allStick.size());
    }

    @Override
    public Pair<List<Stick>, List<Stick>> applyOnTimeout(String symbol, Long timestamp) {
        var index = indices.get(symbol);
        if (index.isEmpty()) {
            return Pair.of(Collections.emptyList(), Collections.emptyList());
        }
        return index.applyNop(timestamp);
    }

    @Override
    public Pair<List<Stick>, List<Stick>> applyOnTrade(ClearingResult cr) {
        if (cr.getRole() == Role.MAKER.getCode()) {
            var delta = indices.get(cr.key()).apply(cr);
            if (!delta.getFirst().isEmpty()) {
                log.debug("stick finalized {}", delta.getFirst().get(0));
                sticks.saveIfAbsent(delta.getFirst().get(0));
            }
            return delta;
        }
        return Pair.of(Collections.emptyList(), Collections.emptyList());
    }

    @Override
    public Optional<Long> getRecentId(String symbol) {
        try {
            return Optional.ofNullable(indices.get(symbol).sticks.get(Scale.MINUTE).peekLast()).map(Stick::getLastCr);
        } catch (Exception e) {
            return Optional.of(0L);
        }
    }

    static class SymbolIndex implements Function<ClearingResult, Pair<List<Stick>, List<Stick>>> {

        private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

        private final EnumMap<Scale, CustomCircularFifoDeque<Stick>> sticks = new EnumMap<>(Scale.class);

        // dense array
        SymbolIndex(List<Stick> loaded, Long timestamp) {
            sticks.put(Scale.MINUTE, new CustomCircularFifoDeque<>(Scale.MINUTE.getPushCount()));
            sticks.put(Scale.MINUTE_5, new CustomCircularFifoDeque<>(Scale.MINUTE_5.getPushCount()));
            sticks.put(Scale.MINUTE_15, new CustomCircularFifoDeque<>(Scale.MINUTE_15.getPushCount()));
            sticks.put(Scale.MINUTE_30, new CustomCircularFifoDeque<>(Scale.MINUTE_30.getPushCount()));
            sticks.put(Scale.HOUR, new CustomCircularFifoDeque<>(Scale.HOUR.getPushCount()));
            sticks.put(Scale.HOUR_4, new CustomCircularFifoDeque<>(Scale.HOUR_4.getPushCount()));
            sticks.put(Scale.DAY, new CustomCircularFifoDeque<>(Scale.DAY.getPushCount()));
            sticks.put(Scale.WEEK, new CustomCircularFifoDeque<>(Scale.WEEK.getPushCount()));
            for (Stick m : loaded) {
                for (var e : sticks.entrySet()) {
                    if (e.getValue().isEmpty()) {
                        e.getValue().add(m.rescale(e.getKey().getMillis()));
                    } else {
                        var newstick = e.getValue().peekLast().fold(m);
                        newstick.ifPresent(s -> e.getValue().add(s));
                    }
                }
            }
            applyNop(timestamp);
        }

        public boolean isEmpty() {
            return sticks.get(Scale.MINUTE).isEmpty();
        }

        public ImmutableList<Stick> getSticks(Scale s) {
            try {
                lock.readLock().lock();
                return ImmutableList.copyOf(sticks.get(s));
            } finally {
                lock.readLock().unlock();
            }
        }

        public Stick getDailyIndex() {
            try {
                lock.readLock().lock();
                return sticks.get(Scale.DAY).peekLast();
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public Pair<List<Stick>, List<Stick>> apply(ClearingResult cr) {
            try {
                List<Stick> finalized = new LinkedList<>();
                List<Stick> generated = new LinkedList<>();
                lock.writeLock().lock();
                for (var e : sticks.entrySet()) {
                    if (e.getValue().isEmpty()) {
                        e.getValue().add(new Stick(cr, e.getKey().getMillis()));
                    } else {
                        var oldstick = e.getValue().peekLast();
                        if (Objects.equals(oldstick.getLastCr(), cr.getId())) {
                            continue;
                        }

                        var newstick = oldstick.apply(cr);
                        if (newstick.isPresent()) {
                            for (long sid = oldstick.getId() + oldstick.getScale(); sid < newstick.get().getId(); sid += oldstick.getScale()) {
                                Stick s = new Stick(sid, oldstick.getScale(), oldstick.getClose(), BigDecimal.ZERO, oldstick.getBase(), oldstick.getQuote(), oldstick.getLastCr());
                                e.getValue().add(s);
                            }
                        }
                        newstick.ifPresent(s -> {
                            e.getValue().add(s);
                            finalized.add(oldstick);
                            generated.add(s);
                        });
                    }
                }
                return Pair.of(finalized, generated);
            } finally {
                lock.writeLock().unlock();
            }
        }

        public Pair<List<Stick>, List<Stick>> applyNop(Long timestamp) {
            try {
                List<Stick> finalized = new LinkedList<>();
                List<Stick> generated = new LinkedList<>();
                lock.writeLock().lock();
                for (var e : sticks.entrySet()) {
                    if (!e.getValue().isEmpty()) {
                        var oldstick = e.getValue().peekLast();
                        var newstick = oldstick.applyNop(timestamp);
                        e.getValue().addAll(newstick);
                        if (!newstick.isEmpty()) {
                            finalized.add(oldstick);
                            generated.add(newstick.get(newstick.size() - 1));
                        }
                    }
                }
                return Pair.of(finalized, generated);
            } finally {
                lock.writeLock().unlock();
            }
        }

    }

}
