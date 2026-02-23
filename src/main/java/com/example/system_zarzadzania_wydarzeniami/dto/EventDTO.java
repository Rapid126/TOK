package com.example.system_zarzadzania_wydarzeniami.dto;

import com.example.system_zarzadzania_wydarzeniami.model.Event;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Data Transfer Object (DTO) reprezentujący wydarzenie (Event).
 * <p>
 * Klasa służy do przenoszenia danych o wydarzeniu pomiędzy warstwami aplikacji,
 * zawiera podstawowe informacje o wydarzeniu takie jak nazwa, opis, lokalizacja,
 * data, godzina oraz liczba miejsc.
 * <p>
 * Obiekt tworzony jest na podstawie encji {@link Event}.
 */
public class EventDTO {
    private UUID id;
    private String name;
    private String description;
    private String location;
    private LocalDate date;
    private LocalTime time;
    private int totalSeats;
    private int reservedSeats;

    /**
     * Konstruktor tworzący obiekt DTO na podstawie encji {@link Event}.
     *
     * @param event encja wydarzenia, z której pobierane są dane
     */
    public EventDTO(Event event) {
        this.id = event.getId();
        this.name = event.getName();
        this.description = event.getDescription();
        this.location = event.getLocation();
        this.date = event.getDate();
        this.time = event.getTime();
        this.totalSeats = event.getTotalSeats();
        this.reservedSeats = event.getReservedSeats();
    }

    /** Zwraca unikalny identyfikator wydarzenia. */
    public UUID getId() {
        return id;
    }

    /** Ustawia unikalny identyfikator wydarzenia. */
    public void setId(UUID id) {
        this.id = id;
    }

    /** Zwraca nazwę wydarzenia. */
    public String getName() {
        return name;
    }

    /** Ustawia nazwę wydarzenia. */
    public void setName(String name) {
        this.name = name;
    }

    /** Zwraca opis wydarzenia. */
    public String getDescription() {
        return description;
    }

    /** Ustawia opis wydarzenia. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Zwraca lokalizację wydarzenia. */
    public String getLocation() {
        return location;
    }

    /** Ustawia lokalizację wydarzenia. */
    public void setLocation(String location) {
        this.location = location;
    }

    /** Zwraca datę wydarzenia. */
    public LocalDate getDate() {
        return date;
    }

    /** Ustawia datę wydarzenia. */
    public void setDate(LocalDate date) {
        this.date = date;
    }

    /** Zwraca godzinę rozpoczęcia wydarzenia. */
    public LocalTime getTime() {
        return time;
    }

    /** Ustawia godzinę rozpoczęcia wydarzenia. */
    public void setTime(LocalTime time) {
        this.time = time;
    }

    /** Zwraca całkowitą liczbę miejsc dostępnych na wydarzeniu. */
    public int getTotalSeats() {
        return totalSeats;
    }

    /** Ustawia całkowitą liczbę miejsc dostępnych na wydarzeniu. */
    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    /** Zwraca liczbę zarezerwowanych miejsc na wydarzeniu. */
    public int getReservedSeats() {
        return reservedSeats;
    }

    /** Ustawia liczbę zarezerwowanych miejsc na wydarzeniu. */
    public void setReservedSeats(int reservedSeats) {
        this.reservedSeats = reservedSeats;
    }
}
