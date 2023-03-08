package vip.bitcove.nexus.core.dto;

import lombok.Getter;

@Getter
public enum Scale {
    MINUTE(60_000, 14400),
    MINUTE_5(300_000, 7200),
    MINUTE_15(900_000, 7200),
    MINUTE_30(1800_000, 1840),
    HOUR(3600_000, 1440),
    HOUR_4(14400_000, 1440),
    DAY(86400_000, 720),
    WEEK(604800_000, 120),
    ;

    private final long millis;

    private final int pushCount;

    Scale(long millis, int pushCount) {
        this.millis = millis;
        this.pushCount = pushCount;
    }

    public static String findByMillis(long time) {

        for (Scale s : Scale.values()) {
            if (s.millis == time) {
                return s.name().toLowerCase();
            }
        }

        return "";

    }

}
