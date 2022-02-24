package vip.bitcove.nexus.core.dto;

public enum Direction implements CodedEnum {

    FALL(0),
    RISE(1),
    ;

    private final int value;

    Direction(int value) {
        this.value = value;
    }

    @Override
    public int getCode() {
        return value;
    }

    public static Direction from(int code) {
        switch (code) {
            case 0:
                return FALL;
            case 1:
                return RISE;
        }
        throw new IllegalArgumentException();
    }
}
