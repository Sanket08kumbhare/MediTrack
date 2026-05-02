package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;


public final class DateUtil {

    private DateUtil() {}

    public static String today() {
        return new SimpleDateFormat(Constants.DATE_FORMAT).format(new Date());
    }

    public static String now() {
        return new SimpleDateFormat(Constants.DATETIME_FORMAT).format(new Date());
    }

    public static boolean isValidDate(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_FORMAT);
            sdf.setLenient(false);
            sdf.parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    public static boolean isValidDateTime(String dateTimeStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATETIME_FORMAT);
            sdf.setLenient(false);
            sdf.parse(dateTimeStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    
    public static boolean isFuture(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_FORMAT);
            Date date = sdf.parse(dateStr);
            return date.after(new Date());
        } catch (ParseException e) {
            return false;
        }
    }
}
