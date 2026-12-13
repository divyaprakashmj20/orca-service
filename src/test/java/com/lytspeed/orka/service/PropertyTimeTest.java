package com.lytspeed.orka.service;

import com.lytspeed.orka.controller.FoodController;
import com.lytspeed.orka.entity.FoodSettings;
import com.lytspeed.orka.entity.Hotel;
import com.lytspeed.orka.entity.Request;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;

class PropertyTimeTest {
    @Test void countryDefaultsAndExplicitOverrides() {
        assertEquals("IN", PropertyTime.countryCode("India"));
        assertEquals("Europe/Dublin", PropertyTime.nextTimezone("IE", null, null));
        assertEquals("Asia/Kolkata", PropertyTime.nextTimezone("IN", null, null));
        assertNull(PropertyTime.nextTimezone("US", null, null));
        assertEquals("America/New_York", PropertyTime.nextTimezone("US","America/New_York",null));
        assertEquals("Asia/Kolkata", PropertyTime.nextTimezone("IE",null,"Asia/Kolkata"));
        assertThrows(IllegalArgumentException.class, () -> PropertyTime.nextTimezone("IN","+05:30",null));
        assertThrows(IllegalArgumentException.class, () -> PropertyTime.nextTimezone("IN","Mars/Olympus",null));
    }

    @Test void foodUsesPropertyZoneButPreservesLegacyFallback() {
        var s = new FoodSettings();
        s.setOpens("09:00"); s.setCloses("17:00"); s.setEnabled(true); s.setPaused(false); s.setAutomaticOpening(true);
        var now = Instant.parse("2026-12-13T04:00:00Z");
        assertFalse(FoodController.isOpen(s, now, PropertyTime.foodZone(null, "UTC")));
        assertTrue(FoodController.isOpen(s, now, PropertyTime.foodZone("Asia/Kolkata", "UTC")));
        assertFalse(FoodController.isOpen(s, now, PropertyTime.foodZone("Europe/Dublin", "UTC")));
        assertTrue(FoodController.isOpen(s, Instant.parse("2026-06-13T08:30:00Z"), PropertyTime.foodZone("Europe/Dublin", "UTC")));
    }

    @Test void sseUsesTheWriterClockNotTheHotelClock() {
        var hotel = new Hotel();
        hotel.setTimezone("Asia/Kolkata");
        var r = new Request(); r.setHotel(hotel);
        var now = Instant.parse("2026-12-13T16:53:15Z");
        r.setCreatedAt(LocalDateTime.ofInstant(now, ZoneId.systemDefault()));
        var dto = RequestSseService.toDto(r);
        assertEquals(now, dto.getCreatedAt());
        assertEquals("Asia/Kolkata", dto.getHotel().getTimezone());
        assertNull(dto.getCompletedAt());
    }
}
