package com.example.system_zarzadzania_wydarzeniami.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Data Transfer Object (DTO) reprezentujący żądanie utworzenia nowego wydarzenia.
 * <p>
 * Zawiera podstawowe informacje potrzebne do zdefiniowania wydarzenia,
 * takie jak nazwa, opis, miejsce, data, godzina oraz liczba dostępnych miejsc.
 */
public class CreateEventRequest {

    private String name;
    private String description;
    private String location;
    private LocalDate date;
    private LocalTime time;
    private int totalSeats;

    /**
     * Pobiera nazwę wydarzenia.
     *
     * @return nazwa wydarzenia
     */
    public String getName() { return name; }

    /**
     * Pobiera opis wydarzenia.
     *
     * @return opis wydarzenia
     */
    public String getDescription() { return description; }

    /**
     * Pobiera lokalizację wydarzenia.
     *
     * @return miejsce wydarzenia
     */
    public String getLocation() { return location; }

    /**
     * Pobiera datę wydarzenia.
     *
     * @return data wydarzenia
     */
    public LocalDate getDate() { return date; }

    /**
     * Pobiera godzinę rozpoczęcia wydarzenia.
     *
     * @return godzina wydarzenia
     */
    public LocalTime getTime() { return time; }

    /**
     * Pobiera całkowitą liczbę miejsc dostępnych na wydarzeniu.
     *
     * @return liczba miejsc
     */
    public int getTotalSeats() { return totalSeats; }

    /**
     * Ustawia nazwę wydarzenia.
     *
     * @param name nazwa wydarzenia
     */
    public void setName(String name) { this.name = name; }

    /**
     * Ustawia opis wydarzenia.
     *
     * @param description opis wydarzenia
     */
    public void setDescription(String description) { this.description = description; }

    /**
     * Ustawia lokalizację wydarzenia.
     *
     * @param location miejsce wydarzenia
     */
    public void setLocation(String location) { this.location = location; }

    /**
     * Ustawia datę wydarzenia.
     *
     * @param date data wydarzenia
     */
    public void setDate(LocalDate date) { this.date = date; }

    /**
     * Ustawia godzinę rozpoczęcia wydarzenia.
     *
     * @param time godzina wydarzenia
     */
    public void setTime(LocalTime time) { this.time = time; }

    /**
     * Ustawia całkowitą liczbę miejsc dostępnych na wydarzeniu.
     *
     * @param totalSeats liczba miejsc
     */
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }
}
