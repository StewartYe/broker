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
import vip.bitcove.nexus.core.dto.Symbol;

import javax.annotation.PostConstruct;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Component
public class DepthUpdateListener {

    private final static String DEPTH_PREFIX = "V2_DEPTH_L32_%s";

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

//    @Scheduled(initialDelay = 100, fixedDelay = 1000)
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
            String s = redis.opsForValue().get(String.format(DEPTH_PREFIX, symbol.key()));
            if(!ObjectUtils.isEmpty(s)) {
                Depth depth = JSONObject.parseObject(s, Depth.class);
                log.info("推送深度" +s);
                messageBroker.onDepthUpdate(depth);
            }

        }catch (Exception e) {
            log.error("推送深度错误:",e);
        }

    }

}
