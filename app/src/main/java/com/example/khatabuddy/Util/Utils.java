package com.example.khatabuddy.Util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Utils {

    public static String convertDateToString(Date date)
    {
        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault());
        String formattedDate = df.format(date);
        return formattedDate;
    }

    public static String convertDateToStandardFormat(Date date)
    {
        SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        String formattedDate = df.format(date);
        return formattedDate;
    }

    public static String convertDateToDatabaseFormat(Date date)
    {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String formattedDate = df.format(date);
        return formattedDate;
    }

    public static String convertAppToDBFormat(String sdate)
    {
        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
        try {
            Date date = format.parse(sdate);

            return convertDateToDatabaseFormat(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String convertDBtoAppFormat(String sdate)
    {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date date = format.parse(sdate);

            return convertDateToStandardFormat(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static long getDiff(String date, String format)
    {
        if (date.equals(""))
        {
            return -1;
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
        try {
            Date date1 = simpleDateFormat.parse(date);
            Date date2 = new Date();

            return  printDifference(date1, date2);

        } catch (ParseException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static long printDifference(Date startDate, Date endDate) {
        //milliseconds
        long different = endDate.getTime() - startDate.getTime();


        long secondsInMilli = 1000;
        long minutesInMilli = secondsInMilli * 60;
        long hoursInMilli = minutesInMilli * 60;
        long daysInMilli = hoursInMilli * 24;

        long elapsedDays = different / daysInMilli;

//        System.out.printf( "%d days", elapsedDays);
        return  elapsedDays;
    }
}
