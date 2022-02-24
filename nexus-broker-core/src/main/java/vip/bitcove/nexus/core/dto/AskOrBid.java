package vip.bitcove.nexus.core.dto;

public enum AskOrBid implements CodedEnum {

    ASK(0),
    BID(1),
    ;

    private final int value;

    AskOrBid(int value) {
        this.value = value;
    }

    @Override
    public int getCode() {
        return value;
    }

    public static AskOrBid from(int code) {
        switch (code) {
            case 0:
                return ASK;
            case 1:
                return BID;
        }
        throw new IllegalArgumentException();
    }
}
