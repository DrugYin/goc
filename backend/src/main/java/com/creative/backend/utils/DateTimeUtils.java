package com.creative.backend.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;

public final class DateTimeUtils {

    public static final ZoneId SHANGHAI_ZONE = ZoneId.of("Asia/Shanghai");

    private DateTimeUtils() {
    }

    public static LocalDateTime shanghaiNow() {
        return LocalDateTime.now(SHANGHAI_ZONE);
    }
}
