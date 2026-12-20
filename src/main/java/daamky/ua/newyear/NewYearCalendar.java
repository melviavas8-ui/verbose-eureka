package daamky.ua.newyear;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class NewYearCalendar {
    public static final ZoneId MOSCOW = ZoneId.of("Europe/Moscow");
    public static final LocalDate EVENT_DATE = LocalDate.of(2027, 1, 1);

    private NewYearCalendar() {
    }

    public static ZonedDateTime moscowNow() {
        return ZonedDateTime.now(MOSCOW);
    }

    public static ZonedDateTime nextNewYear() {
        ZonedDateTime now = NewYearCalendar.moscowNow();
        int year = now.getYear();
        ZonedDateTime target = LocalDate.of(year, 1, 1).atStartOfDay(MOSCOW);
        if (!now.isBefore(target)) {
            target = LocalDate.of(year + 1, 1, 1).atStartOfDay(MOSCOW);
        }
        return target;
    }

    public static Duration untilNewYear() {
        ZonedDateTime now = NewYearCalendar.moscowNow();
        ZonedDateTime target = NewYearCalendar.nextNewYear();
        Duration d = Duration.between(now, target);
        return d.isNegative() ? Duration.ZERO : d;
    }

    public static String countdownText() {
        Duration d = NewYearCalendar.untilNewYear();
        long totalSeconds = Math.max(0L, d.getSeconds());
        long days = totalSeconds / 86400L;
        long hours = totalSeconds % 86400L / 3600L;
        long minutes = totalSeconds % 3600L / 60L;
        long seconds = totalSeconds % 60L;
        return String.format("%02dд %02dч %02dм %02dс", days, hours, minutes, seconds);
    }

    public static int adventToday() {
        LocalDate now = LocalDate.now(MOSCOW);
        if (now.getMonthValue() == 12) {
            return Math.min(25, now.getDayOfMonth());
        }
        if (now.getMonthValue() == 1) {
            return 25;
        }
        return 0;
    }

    public static int adventYear() {
        LocalDate now = LocalDate.now(MOSCOW);
        return now.getMonthValue() == 1 ? now.getYear() - 1 : now.getYear();
    }

    public static LocalDateTime adventDate(int day) {
        return LocalDate.of(NewYearCalendar.adventYear(), 12, Math.max(1, Math.min(25, day))).atStartOfDay();
    }

    public static boolean isEventActive() {
        LocalDate now = LocalDate.now(MOSCOW);
        return now.getMonthValue() == 12 || now.getMonthValue() == 1 && now.getDayOfMonth() <= 14;
    }
}

