package com.example.system_zarzadzania_wydarzeniami.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Reprezentuje rezerwację miejsc na wydarzenie przez użytkownika.
 * Powiązana z użytkownikiem, wydarzeniem i biletami.
 */
@Entity
public class Reservation {

    /** Unikalny identyfikator rezerwacji (UUID). */
    @Id
    @GeneratedValue
    private UUID id;

    /** Data i godzina dokonania rezerwacji. */
    @Column(name = "reservation_date", nullable = false)
    private LocalDateTime reservationDate;

    /** Status rezerwacji (np. POTWIERDZONA, ODRZUCONA, OCZEKUJĄCA). */
    private String status;

    /**
     * Użytkownik, który dokonał rezerwacji.
     * Ukryte w serializacji JSON.
     */
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private User user;

    /**
     * Lista biletów powiązanych z tą rezerwacją.
     */
    @JsonIgnore
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Ticket> tickets;

    /**
     * Wydarzenie, którego dotyczy rezerwacja.
     */
    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    @JsonBackReference
    private Event event;

    // --- GETTERY ---

    /** @return Identyfikator rezerwacji */
    public UUID getId() {
        return id;
    }

    /** @return Data i godzina dokonania rezerwacji */
    public LocalDateTime getReservationDate() {
        return reservationDate;
    }

    /** @return Status rezerwacji */
    public String getStatus() {
        return status;
    }

    /** @return Użytkownik, który złożył rezerwację */
    public User getUser() {
        return user;
    }

    /** @return Lista biletów przypisanych do rezerwacji */
    public List<Ticket> getTickets() {
        return tickets;
    }

    /** @return Wydarzenie powiązane z rezerwacją */
    public Event getEvent() {
        return event;
    }

    // --- SETTERY ---

    /** @param reservationDate Data i godzina rezerwacji do ustawienia */
    public void setReservationDate(LocalDateTime reservationDate) {
        this.reservationDate = reservationDate;
    }

    /** @param status Status rezerwacji do ustawienia */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @param user Użytkownik przypisany do rezerwacji */
    public void setUser(User user) {
        this.user = user;
    }

    /** @param tickets Lista biletów przypisana do rezerwacji */
    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }

    /** @param event Wydarzenie przypisane do rezerwacji */
    public void setEvent(Event event) {
        this.event = event;
    }
}
