package vip.bitcove.nexus.component.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.channels.AsynchronousSocketChannel;
import java.nio.channels.CompletionHandler;

class ReadCompletionHandler implements CompletionHandler<Integer, AsynchronousSocketChannel> {
    private static final Logger LOGGER = LoggerFactory.getLogger(ReadCompletionHandler.class);
    private final ExChannel exChannel;

    public ReadCompletionHandler(final ExChannel session) {
        this.exChannel = session;
    }

    @Override
    public void completed(final Integer result, AsynchronousSocketChannel channel) {
        try {
            exChannel.readCompleted(result == -1);
        } catch (Exception e) {
            failed(e, channel);
        }
    }

    @Override
    public final void failed(Throwable exc, AsynchronousSocketChannel channel) {
        LOGGER.error("从交易核心读取数据出错", exc);
        ChannelUtil.close(channel);
        exChannel.channelError();
    }
}