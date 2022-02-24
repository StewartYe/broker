package vip.bitcove.nexus.core.dto;

public enum SequenceStatus implements CodedEnum {
    PENDING(0),
    ACCEPT(1),
    REJECT(2),
    ;

    private final int code;

    SequenceStatus(int code) {
        this.code = code;
    }

    @Override
    public int getCode() {
        return code;
    }

    public static SequenceStatus from(int code) {
        switch (code) {
            case 0:
                return PENDING;
            case 1:
                return ACCEPT;
            case 2:
                return REJECT;
        }
        throw new IllegalArgumentException();
    }
}
