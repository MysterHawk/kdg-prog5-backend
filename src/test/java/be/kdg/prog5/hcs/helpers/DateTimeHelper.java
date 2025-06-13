package be.kdg.prog5.hcs.helpers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Helper class for date and time operations.
 */
public final class DateTimeHelper {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private DateTimeHelper() {
        // Utility class
    }

    /**
     * Helper method to get the current date
     *
     * @return current date in format dd-MM-yyyy
     */
    public static String getCurrentDate() {
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return LocalDate.now().format(formatter);
    }

    /**
     * Helper method to get the current year
     *
     * @return current year in format yyyy
     */
    public static String getCurrentYear() {
        return String.valueOf(LocalDate.now().getYear());
    }

    /**
     * Helper method to get the current time
     *
     * @return current time in format HH:mm
     */
    public static String getCurrentTime() {
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return LocalTime.now().format(formatter);
    }

    /**
     * Helper method to format date time
     *
     * @param dateTime date time to format
     * @return formatted date time
     */
    public static String formatDateTime(final LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
