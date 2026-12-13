package com.lytspeed.orka.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** A hotel's display/calendar zone is independent of the legacy database writer's clock. */
public final class PropertyTime {
    private PropertyTime() {}
    private static final Map<String, String> DEFAULTS = Map.of(
        "IN", "Asia/Kolkata", "IE", "Europe/Dublin", "GB", "Europe/London",
        "LK", "Asia/Colombo", "AE", "Asia/Dubai", "SG", "Asia/Singapore"
    );
    public record Country(String code, String name, String defaultTimezone) {}
    public record Options(List<Country> countries, List<String> timezones) {}
    public static String countryCode(String input) {
        if (input == null || input.isBlank()) return null;
        var value = input.strip();
        return Arrays.stream(Locale.getISOCountries()).filter(code -> {
            var locale = new Locale.Builder().setRegion(code).build();
            return value.equalsIgnoreCase(code) || value.equalsIgnoreCase(locale.getDisplayCountry(Locale.ENGLISH));
        }).findFirst().orElse(null);
    }
    public static String nextTimezone(String country, String override, String existing) {
        if (override != null && !override.isBlank()) {
            var id = override.strip();
            if (!(id.equals("UTC") || (id.contains("/") && ZoneId.getAvailableZoneIds().contains(id)))) {
                throw new IllegalArgumentException("Choose a valid named timezone.");
            }
            return id;
        }
        if (existing != null && !existing.isBlank()) return existing;
        var code = countryCode(country);
        return code == null ? null : DEFAULTS.get(code);
    }
    public static Options options() {
        var countries = Arrays.stream(Locale.getISOCountries())
            .map(code -> new Country(code, new Locale.Builder().setRegion(code).build().getDisplayCountry(Locale.ENGLISH), DEFAULTS.get(code)))
            .sorted(Comparator.comparing(Country::name)).toList();
        var zones = java.util.stream.Stream.concat(java.util.stream.Stream.of("UTC"),
            ZoneId.getAvailableZoneIds().stream().filter(id -> id.contains("/") && !id.startsWith("Etc/")))
            .sorted().toList();
        return new Options(countries, zones);
    }
    public static Instant legacyWriterInstant(LocalDateTime timestamp, ZoneId writerZone) {
        return timestamp == null ? null : timestamp.atZone(writerZone).toInstant();
    }
    public static ZoneId foodZone(String propertyTimezone, String existingFoodTimezone) {
        return ZoneId.of(propertyTimezone == null || propertyTimezone.isBlank() ? existingFoodTimezone : propertyTimezone);
    }
}
