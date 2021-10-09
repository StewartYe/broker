package vip.bitcove.nexus.component.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.channels.AsynchronousSocketChannel;
import java.nio.channels.CompletionHandler;

final class WriteCompletionHandler implements CompletionHandler<Integer, AsynchronousSocketChannel> {
    private static final Logger LOGGER = LoggerFactory.getLogger(WriteCompletionHandler.class);
    private final ExChannel exChannel;

    public WriteCompletionHandler(ExChannel channel) {
        this.exChannel = channel;
    }

    @Override
    public void completed(final Integer result, final AsynchronousSocketChannel channel) {
        this.exChannel.writeCompleted();
    }


    @Override
    public void failed(Throwable exc, AsynchronousSocketChannel channel) {
        LOGGER.error("写出到交易核心出错", exc);
        ChannelUtil.close(channel);
        this.exChannel.writeError();
    }
}