package com.example.system_zarzadzania_wydarzeniami.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Reprezentuje bilet przypisany do rezerwacji i wydarzenia.
 * Zawiera informacje o typie biletu, cenie, miejscu, statusie i przypisanym użytkowniku.
 */
@Entity
public class Ticket {

    /** Unikalny identyfikator biletu (UUID). */
    @Id
    @GeneratedValue
    private UUID id;

    /** Typ biletu (np. NORMALNY, ULGOWY, VIP). */
    private String type;

    /** Cena biletu. */
    private BigDecimal price;

    /** Numer miejsca przypisanego do biletu. */
    private String seat;

    /** Status biletu (np. AKTYWNY, UŻYTY, ANULOWANY). */
    private String status;

    /**
     * Użytkownik, do którego przypisano bilet.
     * Ukryte w serializacji JSON.
     */
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "assigned_user")
    private User assignedUser;

    /**
     * Rezerwacja, do której przypisano bilet.
     * Obowiązkowe pole.
     * Ukryte w serializacji JSON, by uniknąć zapętlenia.
     */
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "reservation_id", nullable = false)
    @JsonBackReference
    private Reservation reservation;

    /**
     * Wydarzenie, którego dotyczy bilet.
     * Ukryte w serializacji JSON.
     */
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    // --- GETTERY ---

    /** @return Identyfikator biletu */
    public UUID getId() {
        return id;
    }

    /** @return Typ biletu */
    public String getType() {
        return type;
    }

    /** @return Cena biletu */
    public BigDecimal getPrice() {
        return price;
    }

    /** @return Numer miejsca */
    public String getSeat() {
        return seat;
    }

    /** @return Status biletu */
    public String getStatus() {
        return status;
    }

    /** @return Przypisany użytkownik (lub null, jeśli nie przypisano) */
    public User getAssignedUser() {
        return assignedUser;
    }

    /** @return Rezerwacja, do której przypisano bilet */
    public Reservation getReservation() {
        return reservation;
    }

    /** @return Wydarzenie powiązane z biletem */
    public Event getEvent() {
        return event;
    }

    // --- SETTERY ---

    /** @param id Identyfikator biletu do ustawienia */
    public void setId(UUID id) {
        this.id = id;
    }

    /** @param type Typ biletu do ustawienia */
    public void setType(String type) {
        this.type = type;
    }

    /** @param price Cena biletu do ustawienia */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /** @param seat Miejsce przypisane do biletu */
    public void setSeat(String seat) {
        this.seat = seat;
    }

    /** @param status Status biletu do ustawienia */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @param assignedUser Użytkownik przypisany do biletu */
    public void setAssignedUser(User assignedUser) {
        this.assignedUser = assignedUser;
    }

    /** @param reservation Rezerwacja przypisana do biletu */
    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    /** @param event Wydarzenie przypisane do biletu */
    public void setEvent(Event event) {
        this.event = event;
    }
}
