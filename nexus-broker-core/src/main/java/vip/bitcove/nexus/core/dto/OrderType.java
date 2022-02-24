package vip.bitcove.nexus.core.dto;

import java.util.Optional;

public enum OrderType implements CodedEnum {

    ASK_LIMIT(0),
    BID_LIMIT(1),
    ;

    private final int code;

    OrderType(int code) {
        this.code = code;
    }

    @Override
    public int getCode() {
        return code;
    }

    public static Optional<OrderType> from(int code) {
        switch (code) {
            case 0:
                return Optional.of(ASK_LIMIT);
            case 1:
                return Optional.of(BID_LIMIT);
        }
        return Optional.empty();
    }

    public int askOrBid() {
        return getCode();
    }
}
