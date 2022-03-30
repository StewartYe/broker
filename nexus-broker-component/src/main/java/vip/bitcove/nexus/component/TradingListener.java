package vip.bitcove.nexus.component;

import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.core.dto.ClearingResult;
import vip.bitcove.nexus.core.dto.Currency;
import vip.bitcove.nexus.core.dto.Symbol;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Component
public class TradingListener {

    @Autowired
    ClearingService clearingService;

    @Autowired
    MetaWatchdog watchdog;

    @Autowired
    Markets markets;

    @Autowired
    NewestTradesCache newestTradesCache;

    @Autowired
    Orders orders;


    @Autowired
    MessageBroker<?> messageBroker;

    ThreadPoolTaskExecutor executor;

    private final Integer clearingResultPageSize = 50;

    private final ConcurrentHashMap<String, Long> lastHandledCrMap = new ConcurrentHashMap<>();


    private final ConcurrentHashMap<String, Symbol> onfly = new ConcurrentHashMap<>();


    @AllArgsConstructor
    private static class SymbolLastCR {
        Symbol symbol;

        Long lastCR;
    }

    @PostConstruct
    public void initExecutor() {
        executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(Runtime.getRuntime().availableProcessors() * 2);
        executor.setQueueCapacity(Runtime.getRuntime().availableProcessors());
        // block caller
        executor.setRejectedExecutionHandler(new RejectedExecutionHandler() {
            @SneakyThrows
            @Override
            public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                // executor.getQueue().put(r);
            }
        });
        executor.initialize();
    }


    @Scheduled(initialDelay = 100, fixedDelay = 1000)
    public void handle() {
        for (var e : watchdog.symbols()) {

            var s = onfly.putIfAbsent(e.key(), e);
            if (s == null) {
                executor.execute(() -> {
                    try {
                        handle(e);
                    } catch (Exception e1) {
                        log.error("trading listener handle error", e1);
                    } finally {
                        onfly.remove(e.key());
                    }
                });
            }
        }
    }


    @Scheduled(initialDelay = 10000, fixedDelay = 30000)
    public void padding() {
        for (var e : watchdog.symbols()) {
            var delta = markets.applyOnTimeout(e.key(), System.currentTimeMillis());
            for (var stick : delta.getFirst()) {
                messageBroker.onStickClose(stick);
            }
            for (var stick : delta.getSecond()) {
                messageBroker.onStickOpen(stick);
            }
        }
    }


    private Long getRecentCrId(Symbol symbol) {

        Long lastCR = lastHandledCrMap.get(symbol.key());
        if (lastCR == null) {
            lastCR = markets.getRecentId(symbol.key()).orElse(0L);
        }
        return lastCR;

    }

    private void handle(Symbol symbol) {

        Long lastCR = getRecentCrId(symbol);
        log.debug("current clearing id of {}: {}", symbol.name(), lastCR);
        while (true) {
            List<ClearingResult> crs = clearingService.queryGreaterThanId(symbol, lastCR, clearingResultPageSize);
            log.debug("prepare handle {} cr(s) of {}", crs.size(), symbol.name());
            if(crs.size() > 0) {
                for (var cr : crs) {
                    log.info("推送 symbol:{}, id:{}", symbol.key(), cr.getId());
                    orders.apply(cr).ifPresent(order -> messageBroker.onOrderUpdate(order));
                    var delta = markets.applyOnTrade(cr);
                    for (var stick : delta.getFirst()) {
                        messageBroker.onStickClose(stick);
                    }
                    for (var stick : delta.getSecond()) {
                        messageBroker.onStickOpen(stick);
                    }

                }
                messageBroker.onTrades(crs, symbol);
                newestTradesCache.offer(crs, symbol);
                lastCR = crs.get(crs.size() - 1).getId();
            }else {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
