package vip.bitcove.nexus.component.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.channels.AsynchronousSocketChannel;
import java.nio.channels.CompletionHandler;

public class ConnectCompletionHandler implements CompletionHandler<Void, AsynchronousSocketChannel> {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConnectCompletionHandler.class);
    private ExChannel exChannel;

    public ConnectCompletionHandler(ExChannel exChannel) {
        this.exChannel = exChannel;
    }

    @Override
    public void completed(Void result, AsynchronousSocketChannel channel) {
        LOGGER.debug("连接交易核心成功");
        exChannel.connectSuccess();
    }

    @Override
    public void failed(Throwable exc, AsynchronousSocketChannel channel) {
        LOGGER.error("连接交易核心失败", exc);
        exChannel.connectError();
    }
}
