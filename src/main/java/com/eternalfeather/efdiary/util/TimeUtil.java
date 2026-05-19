package com.eternalfeather.efdiary.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TimeUtil {

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy年M月d日 HH:mm:ss", Locale.CHINA);

    private TimeUtil() {
    }

    public static String getCurrentDateText() {
        return DATE_FORMAT.format(new Date());
    }
}