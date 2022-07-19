package vip.bitcove.nexus.component;

import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import vip.bitcove.nexus.core.dto.Depth;
import vip.bitcove.nexus.core.dto.DepthAndMarket;
import vip.bitcove.nexus.core.dto.Market;
import vip.bitcove.nexus.core.dto.Symbol;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;

import javax.annotation.PostConstruct;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Component
public class DepthUpdateListener {

    @Autowired
    ClearingService clearingService;

    @Autowired
    MetaWatchdog watchdog;

    @Autowired
    Markets markets;

    @Autowired
    Orders orders;

    @Autowired
    private RedisTemplate<String, String> redis;

    @Autowired
    MessageBroker<?> messageBroker;

    ThreadPoolTaskExecutor executor;

    private final ConcurrentHashMap<String, Symbol> onfly = new ConcurrentHashMap<>();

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
                executor.getQueue().put(r);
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
                    handle(e);
                    onfly.remove(e.key());
                });
            }
        }
    }

    private void handle(Symbol symbol) {
        try {
            String s = redis.opsForValue().get(String.format(Constants.DEPTH_PREFIX, symbol.key()));
            Depth depth = null;
            Market market = getMarket(symbol);
            if (!ObjectUtils.isEmpty(s)) {
                depth = JSONObject.parseObject(s, Depth.class);
            }
            var dm = new DepthAndMarket(depth == null?new Depth(): depth,
                                    market == null? new Market(): market);
            messageBroker.onDepthAndMarketUpdate(dm);
        } catch (Exception e) {
            log.error("推送深度错误:", e);
        }

    }

    private Market getMarket(Symbol symbol) {

        System.out.println("find market:"+ symbol.key());
        var stick = markets.getDailyIndex().get(symbol.key());
        if(stick == null){
            return null;
        }
        Market m = Market.valueOf(stick, symbol);
        m.setSymbol(symbol.name());
        return m;
    }

}
