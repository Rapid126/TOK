package com.example.system_zarzadzania_wydarzeniami.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Reprezentuje wydarzenie w systemie zarządzania wydarzeniami.
 * Zawiera informacje o nazwie, lokalizacji, dacie, godzinie oraz miejscach.
 * Połączone relacjami z organizatorem, rezerwacjami i biletami.
 */
@Entity
public class Event {

    /** Unikalny identyfikator wydarzenia (UUID). */
    @Id
    @GeneratedValue
    private UUID id;

    /** Nazwa wydarzenia. */
    private String name;

    /** Opis wydarzenia. */
    private String description;

    /** Miejsce, w którym odbędzie się wydarzenie. */
    private String location;

    /** Data wydarzenia. */
    private LocalDate date;

    /** Godzina rozpoczęcia wydarzenia. */
    private LocalTime time;

    /** Całkowita liczba dostępnych miejsc na wydarzeniu. */
    private int totalSeats;

    /** Liczba miejsc już zarezerwowanych. */
    private int reservedSeats;

    /**
     * Organizator wydarzenia.
     * Ukryte w serializacji JSON.
     */
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "organizer_id")
    private User organizer;

    /**
     * Lista biletów powiązanych z tym wydarzeniem.
     * Cascade.REMOVE usuwa bilety przy usunięciu wydarzenia.
     */
    @OneToMany(mappedBy = "event", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @JsonIgnore
    private List<Ticket> tickets;

    /**
     * Lista rezerwacji powiązanych z tym wydarzeniem.
     * Cascade.REMOVE usuwa rezerwacje przy usunięciu wydarzenia.
     */
    @OneToMany(mappedBy = "event", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @JsonIgnore
    private List<Reservation> reservations;

    // --- Gettery ---

    /** @return Lista biletów przypisanych do wydarzenia */
    public List<Ticket> getTickets() { return tickets; }

    /** @return Lista rezerwacji przypisanych do wydarzenia */
    public List<Reservation> getReservations() { return reservations; }

    /** @return Identyfikator wydarzenia */
    public UUID getId() { return id; }

    /** @return Nazwa wydarzenia */
    public String getName() { return name; }

    /** @return Opis wydarzenia */
    public String getDescription() { return description; }

    /** @return Lokalizacja wydarzenia */
    public String getLocation() { return location; }

    /** @return Data wydarzenia */
    public LocalDate getDate() { return date; }

    /** @return Godzina rozpoczęcia wydarzenia */
    public LocalTime getTime() { return time; }

    /** @return Całkowita liczba miejsc */
    public int getTotalSeats() { return totalSeats; }

    /** @return Liczba już zarezerwowanych miejsc */
    public int getReservedSeats() { return reservedSeats; }

    /** @return Organizator wydarzenia */
    public User getOrganizer() { return organizer; }

    // --- Settery ---

    /** @param tickets Lista biletów do ustawienia */
    public void setTickets(List<Ticket> tickets) { this.tickets = tickets; }

    /** @param reservations Lista rezerwacji do ustawienia */
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }

    /** @param id UUID do ustawienia */
    public void setId(UUID id) { this.id = id; }

    /** @param name Nazwa wydarzenia do ustawienia */
    public void setName(String name) { this.name = name; }

    /** @param description Opis wydarzenia do ustawienia */
    public void setDescription(String description) { this.description = description; }

    /** @param location Lokalizacja wydarzenia do ustawienia */
    public void setLocation(String location) { this.location = location; }

    /** @param date Data wydarzenia do ustawienia */
    public void setDate(LocalDate date) { this.date = date; }

    /** @param time Godzina wydarzenia do ustawienia */
    public void setTime(LocalTime time) { this.time = time; }

    /** @param totalSeats Liczba wszystkich miejsc do ustawienia */
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    /** @param reservedSeats Liczba zarezerwowanych miejsc do ustawienia */
    public void setReservedSeats(int reservedSeats) { this.reservedSeats = reservedSeats; }

    /** @param organizer Organizator wydarzenia do ustawienia */
    public void setOrganizer(User organizer) { this.organizer = organizer; }
}
