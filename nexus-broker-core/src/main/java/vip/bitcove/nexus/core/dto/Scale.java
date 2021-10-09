package vip.bitcove.nexus.core.dto;

public enum Scale {
    MINUTE(60_000),
    MINUTE_5(300_000),
    MINUTE_15(900_000),
    MINUTE_30(1800_000),
    HOUR(3600_000),
    HOUR_4(14400_000),
    DAY(86400_000),
    WEEK(604800_000),
    ;

    private final long millis;

    Scale(long millis) {
        this.millis = millis;
    }

    public long getMillis() {
        return millis;
    }
}
