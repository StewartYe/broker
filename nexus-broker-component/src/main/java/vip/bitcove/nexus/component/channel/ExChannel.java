package vip.bitcove.nexus.component.channel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vip.bitcove.nexus.core.exception.ChannelClosedException;
import vip.bitcove.nexus.core.exception.ChannelNotConnectedException;
import vip.bitcove.nexus.core.exception.ReadBufferFullException;
import vip.bitcove.nexus.core.exception.WriteBufferFullException;
import vip.bitcove.nexus.core.dto.Command;
import vip.bitcove.nexus.core.dto.Event;
import vip.bitcove.nexus.core.dto.JsonEvent;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousChannelGroup;
import java.nio.channels.AsynchronousSocketChannel;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

public class ExChannel {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExChannel.class);
    private static final long _MAGIC_N_MASK = 0x0316000000000000L;
    private static final long _PAYLOAD_MASK = 0x0000ffff00000000L;
    private static final long _CHK_SUM_MASK = 0x00000000ffff0000L;
    private static final long _TRK_EVT_MASK = 0x0000000000000001L;
    private static final long _NXT_FRM_MASK = 0x0000000000000002L;
    private static final int WRITE_QUEUE_MAX_COUNT = 10000;
    private static final long OUT_TIME = 5000;
    private static final int MAX_RECONNECT_DELAY = 512;

    //重连相关的两个字段
    //重连计数器
    private AtomicLong reconnectCounter = new AtomicLong(0L);
    //重连延迟计数器
    private AtomicLong reconnectDelay = new AtomicLong(0L);

    private final AtomicLong requestCounter = new AtomicLong(0);
    private final ReentrantLock writeQueueLock = new ReentrantLock();
    private AtomicInteger writeQueueCount = new AtomicInteger(0);
    private LinkedList<BufferWithExtra> writeBuffers = new LinkedList<>();
    private final Semaphore semaphore = new Semaphore(1);
    private volatile BufferWithExtra writeBuffer;

    private AtomicReference<ExChannelState> state = new AtomicReference<>(ExChannelState.NOT_CONNECT);
    private final ConcurrentHashMap<Long, BufferWithExtra> pendents = new ConcurrentHashMap<>();
    private MessageProcessor messageProcessor = new ExChannelMessageProcessor();

    private AsynchronousChannelGroup channelGroup;
    private AtomicReference<AsynchronousSocketChannel> channel = new AtomicReference<>(null);
    private ByteBuffer readBuffer = ByteBuffer.allocate(128);
    private final ReadCompletionHandler readCompletionHandler = new ReadCompletionHandler(this);
    private final WriteCompletionHandler writeCompletionHandler = new WriteCompletionHandler(this);
    private final ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
    private String host;
    private int port;

    public ExChannel(AsynchronousChannelGroup channelGroup, String host, int port, boolean connect) {
        this.channelGroup = channelGroup;
        this.host = host;
        this.port = port;
        if (connect) {
            submitCleanUpAndReconnect();
        }
    }

    void connectSuccess() {
        if (state.get() == ExChannelState.NOT_CONNECT) {
            state.set(ExChannelState.NORMAL);
        }
        writeBuffer = null;
        readBuffer.clear();

        reconnectCounter.set(0L);
        reconnectDelay.set(0L);

        semaphore.release();
        continueRead();
        flush();
    }

    void readCompleted(boolean eof) {
        if (eof) {
            channelError();
            return;
        }

        readBuffer.flip();
        if (!readBuffer.hasRemaining()) {
            readBuffer.clear();
            continueRead();
            return;
        }

        messageProcessor.process(readBuffer);
        readBuffer.compact();
        if (!readBuffer.hasRemaining()) {
            throw new ReadBufferFullException();
        }
        continueRead();
    }

    private void continueRead() {
        var ch = channel.get();
        ch.read(readBuffer, ch, readCompletionHandler);
    }

    private void flush() {
        if (!semaphore.tryAcquire()) {
            return;
        }
        if (channel.get() == null) {
            semaphore.release();
            return;
        }

        writeQueueLock.lock();
        boolean cw = false;

        try {
            writeBuffer = writeBuffers.poll();
            if (writeBuffer != null) {
                writeQueueCount.decrementAndGet();
                cw = true;
            }
        } finally {
            writeQueueLock.unlock();
        }

        if (cw) {
            continueWrite();
        } else {
            semaphore.release();
        }
    }

    void writeCompleted() {
        if (writeBuffer.buffer.hasRemaining()) {
            continueWrite();
            return;
        }

        writeBuffer.buffer = null;
        writeBuffer = null;
        semaphore.release();
        flush();
    }

    private void continueWrite() {
        var ch = channel.get();
        ch.write(writeBuffer.buffer, ch, writeCompletionHandler);
    }

    public CompletableFuture<Event> request(Command req) {
        CompletableFuture<Event> future = new CompletableFuture<>();
        ExChannelState currentState = state.get();
        if (currentState == ExChannelState.NOT_CONNECT) {
            future.completeExceptionally(new ChannelNotConnectedException());
            return future;
        }

        ObjectMapper mapper = new ObjectMapper();
        try {
            byte[] payload = mapper.writeValueAsBytes(req);
            long reqId = requestCounter.incrementAndGet();
            long header = _MAGIC_N_MASK | (long) payload.length << 32;
            ByteBuffer buffer = ByteBuffer.allocate(payload.length + 16);
            buffer.putLong(header);
            buffer.putLong(reqId);
            buffer.put(payload);
            buffer.flip();
            writeQueueLock.lock();
            try {
                currentState = state.get();
                if (currentState != ExChannelState.NORMAL) {
                    future.completeExceptionally(new ChannelClosedException());
                    return future;
                }
                if (writeQueueCount.get() >= WRITE_QUEUE_MAX_COUNT) {
                    future.completeExceptionally(new WriteBufferFullException());
                    return future;
                }
                writeQueueCount.incrementAndGet();
                BufferWithExtra bwe = new BufferWithExtra(buffer, future, reqId, System.currentTimeMillis());
                writeBuffers.add(bwe);
                pendents.put(reqId, bwe);
            } finally {
                writeQueueLock.unlock();
            }
            flush();
        } catch (JsonProcessingException e) {
            future.completeExceptionally(e);
        }
        return future;
    }

    void channelError() {
        if (!semaphore.tryAcquire()) {
            return;
        }
        channel.set(null);
        semaphore.release();
    }

    void writeError() {
        channel.set(null);
        semaphore.release();
    }

    void connectError() {
        var count = reconnectCounter.getAndIncrement();
        var delay = Math.pow(2, count);
        delay = Math.min(delay, MAX_RECONNECT_DELAY);
        reconnectDelay.set((long) delay);
        channel.set(null);
        semaphore.release();
    }

    private void reConnect() {
        if (reconnectDelay.get() > 0) {
            LOGGER.debug("重连延迟{}毫秒", reconnectDelay.getAndDecrement());
            return;
        }

        LOGGER.debug("准备连接到交易核心");
        if (!semaphore.tryAcquire()) {
            return;
        }
        if (channel.get() != null) {
            LOGGER.debug("已经连接到交易核心");
            semaphore.release();
            return;
        }

        try {
            var ch = AsynchronousSocketChannel.open(channelGroup);
            channel.set(ch);
            SocketAddress address = new InetSocketAddress(host, port);
            ch.connect(address, ch, new ConnectCompletionHandler(this));
            LOGGER.debug("发起到交易核心的连接");
        } catch (IOException e) {
            LOGGER.error("连接交易核心出错", e);
            ChannelUtil.close(channel.get());
            channel.set(null);
            semaphore.release();
        }
    }

    private void cleanUp() {
        writeQueueLock.lock();
        try {
            long currentTime = System.currentTimeMillis() - OUT_TIME;
            Iterator<Map.Entry<Long, BufferWithExtra>> pIter = pendents.entrySet().iterator();
            while (pIter.hasNext()) {
                Map.Entry<Long, BufferWithExtra> entry = pIter.next();
                BufferWithExtra bwe = entry.getValue();
                if (bwe.submitTime <= currentTime) {
                    bwe.future.completeExceptionally(new TimeoutException());
                    pIter.remove();
                }
            }

            Iterator<BufferWithExtra> wIter = writeBuffers.iterator();
            while (wIter.hasNext()) {
                BufferWithExtra bwe = wIter.next();
                if (bwe.submitTime <= currentTime) {
                    bwe.future.completeExceptionally(new TimeoutException());
                    wIter.remove();
                }
            }

        } finally {
            writeQueueLock.unlock();
        }
        submitCleanUpAndReconnect();
    }

    private void cleanAll() {
        writeQueueLock.lock();
        try {
            Iterator<Map.Entry<Long, BufferWithExtra>> pIter = pendents.entrySet().iterator();
            while (pIter.hasNext()) {
                Map.Entry<Long, BufferWithExtra> entry = pIter.next();
                BufferWithExtra bwe = entry.getValue();
                bwe.future.completeExceptionally(new TimeoutException());
                pIter.remove();
            }

            Iterator<BufferWithExtra> wIter = writeBuffers.iterator();
            while (wIter.hasNext()) {
                BufferWithExtra bwe = wIter.next();
                bwe.future.completeExceptionally(new TimeoutException());
                wIter.remove();
            }
        } finally {
            writeQueueLock.unlock();
        }
    }

    private void submitCleanUpAndReconnect() {
        if (state.get() != ExChannelState.CLOSED) {
            scheduledExecutorService.schedule(() -> {
                cleanUp();
                reConnect();
            }, 1, TimeUnit.SECONDS);
        }
    }

    public final CompletableFuture<Void> close() {
        CompletableFuture<Void> future = new CompletableFuture<>();
        state.set(ExChannelState.CLOSED);
        ChannelUtil.close(channel.get());
        channel.set(null);
        scheduledExecutorService.shutdownNow();
        cleanAll();
        return future;
    }

    private static int getPayloadLen(long header) {
        return (int) ((header & _PAYLOAD_MASK) >> 32);
    }

    private static boolean checkMagicNumber(long header) {
        return (header & _MAGIC_N_MASK) == _MAGIC_N_MASK;
    }

    private static boolean hasNextFrame(long header) {
        return (header & _NXT_FRM_MASK) == _NXT_FRM_MASK;
    }

    private class ExChannelMessageProcessor implements MessageProcessor {
        private volatile long header;
        private volatile long reqId;
        private volatile ByteArrayOutputStream data;
        private AtomicInteger payloadLen = new AtomicInteger(0);

        @Override
        public void process(ByteBuffer buffer) {
            do {
                if (header == 0) {
                    if (buffer.remaining() < 16) {
                        return;
                    }
                    header = buffer.getLong();
                    reqId = buffer.getLong();
                    data = new ByteArrayOutputStream();
                    payloadLen.set(getPayloadLen(header));
                }

                readPayload(buffer);
                if (payloadLen.get() <= 0) {
                    if (!hasNextFrame(header)) {
                        processEvent();
                        data = null;
                    }
                    header = 0;
                }
            } while (buffer.hasRemaining());
        }

        private void readPayload(ByteBuffer buffer) {
            int readCnt = Math.min(payloadLen.get(), buffer.remaining());
            payloadLen.addAndGet(-readCnt);
            for (int i = 0; i < readCnt; i++) {
                data.write(buffer.get());
            }
        }

        private void processEvent() {
            JsonEvent event = new JsonEvent(data.toByteArray(), reqId);
            long id = event.getReceiptId();
            BufferWithExtra bwe = pendents.remove(id);
            if (bwe != null) {
                CompletableFuture<Event> future = bwe.future;
                future.complete(event);
            }
        }
    }

    private class BufferWithExtra {
        ByteBuffer buffer;
        CompletableFuture<Event> future;
        long id;
        long submitTime;

        public BufferWithExtra(ByteBuffer buffer, CompletableFuture<Event> future, long id, long submitTime) {
            this.buffer = buffer;
            this.future = future;
            this.id = id;
            this.submitTime = submitTime;
        }
    }
}
