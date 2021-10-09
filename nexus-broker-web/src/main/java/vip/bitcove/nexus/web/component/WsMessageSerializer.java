package vip.bitcove.nexus.web.component;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.zip.GZIPOutputStream;

public class WsMessageSerializer {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @SneakyThrows
    public static <T> String serializeToJson(T t) {
        return objectMapper.writeValueAsString(t);
    }

    public static <T> ByteBuffer serializeToCompressed(T t) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             GZIPOutputStream gzip = new GZIPOutputStream(out)) {
            objectMapper.writeValue(gzip, t);
            gzip.finish();
            return ByteBuffer.wrap(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
