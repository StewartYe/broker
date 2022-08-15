package vip.bitcove.nexus.core.dto;

import lombok.Getter;

@Getter
public enum Scale {
    MINUTE(60_000, 1440),
    MINUTE_5(300_000, 1440),
    MINUTE_15(900_000, 1440),
    MINUTE_30(1800_000, 960),
    HOUR(3600_000, 720),
    HOUR_4(14400_000, 360),
    DAY(86400_000, 180),
    WEEK(604800_000, 60),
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
