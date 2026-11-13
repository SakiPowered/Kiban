package gg.saki.kiban.util;

import lombok.experimental.UtilityClass;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author ROH0N
 */
@UtilityClass
public class TimeUtil {

    public final long HOUR = TimeUnit.HOURS.toMillis(1L);
    public final long MINUTE = TimeUnit.MINUTES.toMillis(1L);
    public final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MM/dd/yyyy HH:mm");

    public String formatIntoFancy(long millis) {

        if (millis >= MINUTE) {
            return formatIntoMMSS(millis);
        }

        double seconds = millis / 1000.0;

        return (seconds > 0.1 ? Math.round(10.0 * seconds) / 10.0 : 0.1) + "s";
    }

    public String formatIntoHHMMSS(long millis) {

        long toReturn = (millis / 1000);

        long seconds = toReturn % 60;

        toReturn -= seconds;

        long minutesCount = (toReturn / 60);
        long minutes = minutesCount % 60;

        minutesCount -= minutes;

        long hours = minutesCount / 60;

        return ((hours < 10 ? "0" : "") + hours + ":") + (minutes < 10 ? "0" : "") + minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
    }

    public String formatIntoMMSS(long millis) {

        long toReturn = (millis / 1000);

        long seconds = toReturn % 60;

        toReturn -= seconds;

        long minutesCount = (toReturn / 60);
        long minutes = minutesCount % 60;

        minutesCount -= minutes;

        long hours = minutesCount / 60;

        return (hours > 0 ? (hours < 10 ? "0" : "") + hours + ":" : "") + (minutes < 10 ? "0" : "") + minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
    }

    public String formatIntoDetailedString(long millis) {

        if (millis <= 0L) {
            return "0 seconds";
        }

        long secs = millis / 1000L;

        long remainder = secs % 86400;

        long days = secs / 86400;
        long hours = remainder / 3600;
        long minutes = remainder / 60 - hours * 60;
        long seconds = remainder % 3600 - minutes * 60;

        String fDays = days > 0 ? " " + days + " day" + (days > 1 ? "s" : "") : "";

        String fHours = "";
        String fMinutes = "";
        String fSeconds = "";

        if (days < 1) {
            fHours = hours > 0 ? " " + hours + " hour" + (hours > 1 ? "s" : "") : "";

            if (hours < 1) {
                fMinutes = minutes > 0 ? " " + minutes + " minute" + (minutes > 1 ? "s" : "") : "";
                fSeconds = seconds > 0 ? " " + seconds + " second" + (seconds > 1 ? "s" : "") : "";
            }

        }

        return (fDays + fHours + fMinutes + fSeconds).trim();
    }

    public String formatIntoShortString(long millis) {
        return formatIntoShortString(millis, true);
    }

    public String formatIntoShortString(long millis, boolean suppress) {

        if (millis <= 1000L) {
            return "0s";
        }

        long secs = millis / 1000L;

        if (secs < 60) {
            return secs + "s";
        }

        long remainder = secs % 86400;

        long days = secs / 86400;
        long hours = remainder / 3600;
        long minutes = remainder / 60 - hours * 60;
        long seconds = remainder % 3600 - minutes * 60;

        String fDays = days > 0 ? " " + days + "d" : "";

        String fHours = "";
        String fMinutes = "";
        String fSeconds = "";

        if (days >= 1 && suppress) {
            return fDays;
        }

        fHours = hours > 0 ? " " + hours + "h" : "";

        if (!suppress) {

            if (minutes > 0) {
                fMinutes = " " + minutes + "m";
            } else if (seconds > 0) {
                fSeconds = " " + seconds + "s";
            }

        }

        if (hours < 1) {

            if (minutes > 0) {
                fMinutes = " " + minutes + "m";
            }

            if (!suppress && seconds > 0) {
                fSeconds = " " + seconds + "s";
            }

        }

        return (fDays + fHours + fMinutes + fSeconds).trim();
    }

    public String formatIntoCalendarString(Date date) {
        return DATE_FORMAT.format(date);
    }

    public long parseTime(String time) {

        if (time.isEmpty() || time.toLowerCase().startsWith("perm")) {
            return 0L;
        }

        String[] lifeMatch = {"y", "M", "w", "d", "h", "m", "s"};
        int[] lifeInterval = {31536000, 2592000, 604800, 86400, 3600, 60, 1};

        long seconds = 0;

        for (int i = 0; i < lifeMatch.length; i++) {

            Matcher matcher = Pattern.compile("([0-9]*)" + lifeMatch[i]).matcher(time);

            while (matcher.find()) {
                seconds += (long) Integer.parseInt(matcher.group(1)) * lifeInterval[i];
            }

        }

        return seconds * 1000L;
    }

    public long getTimeBetween(Date a, Date b) {
        return Math.abs(a.getTime() - b.getTime());
    }

}
