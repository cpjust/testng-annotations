package io.github.cpjust.testng_annotations.listeners.annotation_transformers;

import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Provides shared clock and time-zone handling for disable listeners.
 */
@Slf4j
abstract class DisableListenerBase implements IAnnotationFinder {
    private final Clock clock;

    /**
     * Creates a listener using the provided clock.
     *
     * @param clock The clock used to determine the current date and time.
     */
    protected DisableListenerBase(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Gets the current local date and time in the specified time zone.
     *
     * @param timezoneString The time-zone identifier.
     * @return The current date and time in the selected time zone.
     * @throws IllegalArgumentException If the time-zone identifier is invalid.
     */
    protected ZonedDateTime getCurrentDateTime(String timezoneString) {
        return ZonedDateTime.now(clock).withZoneSameInstant(parseTimezone(timezoneString));
    }

    /**
     * Gets the current date in the specified time zone.
     *
     * @param timezoneString The time-zone identifier.
     * @return The current local date in the selected time zone.
     * @throws IllegalArgumentException If the time-zone identifier is invalid.
     */
    protected LocalDate getCurrentDate(String timezoneString) {
        return getCurrentDateTime(timezoneString).toLocalDate();
    }

    /**
     * Gets the current time in the specified time zone.
     *
     * @param timezoneString The time-zone identifier.
     * @return The current local time in the selected time zone.
     * @throws IllegalArgumentException If the time-zone identifier is invalid.
     */
    protected LocalTime getCurrentTime(String timezoneString) {
        return getCurrentDateTime(timezoneString).toLocalTime();
    }

    /**
     * Parses the time-zone string and returns the corresponding zone.
     *
     * @param timezoneString The time-zone string to parse.
     * @return The corresponding zone, or the clock's zone if the string is blank.
     * @throws IllegalArgumentException If the time-zone string is invalid.
     */
    private ZoneId parseTimezone(String timezoneString) {
        if ((timezoneString == null) || timezoneString.isBlank()) {
            log.debug("No timezone specified on disable annotation, using clock timezone");
            return clock.getZone();
        }

        try {
            ZoneId zoneId = ZoneId.of(timezoneString.trim());
            log.debug("Parsed timezone '{}' into ZoneId '{}'", timezoneString, zoneId);
            return zoneId;
        } catch (DateTimeException e) {
            throw new IllegalArgumentException(String.format("Invalid timezone: '%s'", timezoneString), e);
        }
    }
}
