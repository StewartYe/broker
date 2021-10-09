package vip.bitcove.nexus.web.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.component.channel.ExChannel;
import vip.bitcove.nexus.core.exception.ErrorMsg;

import java.io.IOException;
import java.nio.channels.AsynchronousChannelGroup;
import java.util.concurrent.Executors;


@Configuration
@Slf4j
public class ExChannelConfig {

    @Value("${ex.host}")
    private String host;

    @Value("${ex.port}")
    private int port;

    @Value("${ex.connect}")
    private boolean connect;

    @Bean
    public ExChannel exChannel() {
        return new ExChannel(asynchronousChannelGroup(), host, port, connect);
    }

    @Bean
    public AsynchronousChannelGroup asynchronousChannelGroup() {
        try {
            return AsynchronousChannelGroup.withThreadPool(Executors.newFixedThreadPool(10));
        } catch (IOException e) {
            log.error("创建链接失败", e);
            throw new CodeFormattedException(ErrorMsg.SYSTEM_ERROR);
        }
    }
}
