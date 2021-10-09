package vip.bitcove.nexus.core.dto;


import com.fasterxml.jackson.core.type.TypeReference;

public interface Event {

    long getReceiptId();

    boolean isBroadcast();

    <T> T decode(Class<T> clazz);

    <T> T decode(TypeReference<T> ref);
}
