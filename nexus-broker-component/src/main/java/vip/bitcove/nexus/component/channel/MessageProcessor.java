package vip.bitcove.nexus.component.channel;

import java.nio.ByteBuffer;

public interface MessageProcessor {
    /**
     * @param buffer
     * @return 是否需要继续读取数据
     */
    void process(ByteBuffer buffer);
}
