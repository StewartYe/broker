package vip.bitcove.nexus.web.component;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

public class WsMessageDeserializer {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static <T> T deserialize(String payload, Class<T> clazz) throws IOException {
        return objectMapper.readValue(payload, clazz);
    }
}
