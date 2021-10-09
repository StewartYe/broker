package vip.bitcove.nexus.core.dto;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;

/**
 * @author yehuan
 */
public class JsonEvent implements Event {
    private final long reqId;
    private final byte[] data;

    public JsonEvent(byte[] data, long reqId) {
        this.data = data;
        this.reqId = reqId;
    }

    @Override
    public long getReceiptId() {
        return reqId;
    }

    @Override
    public boolean isBroadcast() {
        return reqId == 0L;
    }

    @SneakyThrows
    @Override
    public <T> T decode(Class<T> clazz) {
        if (data == null || data.length == 0) {
            return null;
        }
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(data, clazz);
    }

    @SneakyThrows
    @Override
    public <T> T decode(TypeReference<T> ref) {
        if (data == null || data.length == 0) {
            return null;
        }
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(data, ref);
    }
}
