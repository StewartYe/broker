package vip.bitcove.nexus.core.dto;

public enum Role implements CodedEnum {
    MAKER(0),
    TAKER(1);

    private final int value;

    Role(int value) {
        this.value = value;
    }

    @Override
    public int getCode() {
        return value;
    }
}
