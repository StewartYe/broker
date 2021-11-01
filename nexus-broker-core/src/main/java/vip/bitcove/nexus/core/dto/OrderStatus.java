package vip.bitcove.nexus.core.dto;

public enum OrderStatus implements CodedEnum {

    PLACED(0),
    CANCELED(1),
    FILLED(2),
    PARTIAL_FILLED(3),
    CONDITIONAL_CANCELED(4),
    REJECT(900);

    final int code;

    OrderStatus(int code) {
        this.code = code;
    }

    @Override
    public int getCode() {
        return code;
    }

    public static OrderStatus from(int code) {
        switch (code) {
            case 0:
                return PLACED;
            case 1:
                return CANCELED;
            case 2:
                return FILLED;
            case 3:
                return PARTIAL_FILLED;
            case 900:
                return REJECT;
        }
        throw new IllegalArgumentException();
    }
}
