package com.createCode.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtils {

    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy_MM-dd HH:mm:ss";

    public static final String YYYY_MM_DD = "yyyy_mm_dd";

    public static final String X_YYYY_MM_DD = "yyyy/MM/dd";

    public static final String W_YYYY_MM_DD = "yyyyMMdd";


    public static String format(Date date, String pattern) {
        return new SimpleDateFormat(pattern).format(date);
    }

    public static Date parse(String date, String pattern) {
        try {
            return new SimpleDateFormat(pattern).parse(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }

}
