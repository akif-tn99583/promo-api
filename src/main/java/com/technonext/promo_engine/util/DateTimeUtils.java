package com.technonext.promo_engine.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class DateTimeUtils {

    private DateTimeUtils() {}

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX")
            .withZone(ZoneOffset.UTC);

    // Returns the current timestamp in ISO 8601 format (UTC)
    public static String getIsoTimestamp() {
        return Instant.now()
                .truncatedTo(ChronoUnit.MILLIS)
                .atOffset(ZoneOffset.UTC)
                .format(ISO_FORMATTER);
    }

    // Converts a given epoch second timestamp to ISO 8601 format (UTC)
    public static String convertToIsoTimestamp(long epochSeconds) {
        return Instant.ofEpochSecond(epochSeconds)
                .truncatedTo(ChronoUnit.MILLIS)
                .atOffset(ZoneOffset.UTC)
                .format(ISO_FORMATTER);
    }

    // Overloaded method to convert an Instant to ISO 8601 format (UTC)
    public static String convertToIsoTimestamp(Instant instant) {
        return instant.truncatedTo(ChronoUnit.MILLIS)
                .atOffset(ZoneOffset.UTC)
                .format(ISO_FORMATTER);
    }

    /**
     * Converts a LocalDateTime to Instantly using the given ZoneId.
     *
     * @param localDateTime the LocalDateTime to convert (non-null)
     * @param zoneId the time zone to apply (non-null)
     * @return the corresponding Instant
     * @throws NullPointerException if any argument is null
     */
    public static Instant toInstant(LocalDateTime localDateTime, ZoneId zoneId) {
        Objects.requireNonNull(localDateTime, "LocalDateTime must not be null");
        Objects.requireNonNull(zoneId, "ZoneId must not be null");

        return localDateTime.atZone(zoneId).toInstant();
    }

    /**
     * Converts a LocalDateTime to Instant using the system default ZoneId.
     *
     * @param localDateTime the LocalDateTime to convert (non-null)
     * @return the corresponding Instant
     * @throws NullPointerException if localDateTime is null
     */
    public static Instant toInstant(LocalDateTime localDateTime) {
        return toInstant(localDateTime, ZoneId.systemDefault());
    }

    // localdate time to instant
    public static Instant toInstant(LocalDate localDate) {
        if (localDate == null) return null;
        return localDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
    }

    //instant to localdate
    public static LocalDate toLocalDate(Instant instant) {
        if (instant != null) {
            return instant.atZone(ZoneId.systemDefault()).toLocalDate();
        }
        return null;
    }

    public static LocalDateTime toLocalDateTime(Instant instant) {
        if (instant != null) {
            return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        }
        return null;
    }
}