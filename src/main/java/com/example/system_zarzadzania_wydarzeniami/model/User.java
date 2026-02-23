package com.example.system_zarzadzania_wydarzeniami.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.List;

/**
 * Reprezentuje użytkownika systemu.
 * Może pełnić rolę klienta, organizatora lub administratora.
 * Zawiera dane logowania, e-mail oraz powiązania z innymi obiektami (rezerwacje, bilety, wydarzenia, powiadomienia).
 */
@Entity
@Table(name = "users")
public class User {

    /** Unikalny identyfikator użytkownika (auto-generowany). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Login użytkownika. */
    private String login;

    /** Hasło użytkownika (zaszyfrowane). */
    private String password;

    /** Adres e-mail użytkownika. */
    private String email;

    /** Rola użytkownika w systemie (admin, client, organizer). */
    @Enumerated(EnumType.STRING)
    private Role role;

    /**
     * Lista powiadomień przypisanych do użytkownika.
     * Ukryte w serializacji JSON.
     */
    @JsonIgnore
    @OneToMany(mappedBy = "recipient", cascade = CascadeType.ALL)
    private List<Notification> notifications;

    /**
     * Lista rezerwacji dokonanych przez użytkownika.
     * Zarządzane referencje JSON dla poprawnej serializacji (unika zapętlenia).
     */
    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Reservation> reservations;

    /**
     * Lista biletów przypisanych użytkownikowi (np. do przesłania e-mailem).
     * Ukryte w serializacji JSON.
     */
    @JsonIgnore
    @OneToMany(mappedBy = "assignedUser")
    private List<Ticket> assignedTickets;

    /**
     * Lista wydarzeń zorganizowanych przez użytkownika (jeśli ma rolę organizatora).
     * Ukryte w serializacji JSON.
     */
    @JsonIgnore
    @OneToMany(mappedBy = "organizer")
    private List<Event> organizedEvents;

    /**
     * Enum reprezentujący role użytkownika w systemie.
     */
    public enum Role {
        admin, client, organizer
    }

    // --- GETTERY ---

    /** @return Identyfikator użytkownika */
    public Long getId() { return id; }

    /** @return Login użytkownika */
    public String getLogin() { return login; }

    /** @return Hasło użytkownika */
    public String getPassword() { return password; }

    /** @return Adres e-mail użytkownika */
    public String getEmail() { return email; }

    /** @return Rola użytkownika */
    public Role getRole() { return role; }

    /** @return Lista powiadomień użytkownika */
    public List<Notification> getNotifications() { return notifications; }

    /** @return Lista rezerwacji użytkownika */
    public List<Reservation> getReservations() { return reservations; }

    /** @return Lista biletów przypisanych do użytkownika */
    public List<Ticket> getAssignedTickets() { return assignedTickets; }

    /** @return Lista wydarzeń zorganizowanych przez użytkownika */
    public List<Event> getOrganizedEvents() { return organizedEvents; }

    // --- SETTERY ---

    /** @param id Identyfikator użytkownika do ustawienia */
    public void setId(Long id) { this.id = id; }

    /** @param login Login użytkownika do ustawienia */
    public void setLogin(String login) { this.login = login; }

    /** @param password Hasło użytkownika do ustawienia */
    public void setPassword(String password) { this.password = password; }

    /** @param email Adres e-mail użytkownika do ustawienia */
    public void setEmail(String email) { this.email = email; }

    /** @param role Rola użytkownika do ustawienia */
    public void setRole(Role role) { this.role = role; }

    /** @param notifications Lista powiadomień użytkownika */
    public void setNotifications(List<Notification> notifications) { this.notifications = notifications; }

    /** @param reservations Lista rezerwacji użytkownika */
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }

    /** @param assignedTickets Lista biletów przypisanych do użytkownika */
    public void setAssignedTickets(List<Ticket> assignedTickets) { this.assignedTickets = assignedTickets; }

    /** @param organizedEvents Lista wydarzeń zorganizowanych przez użytkownika */
    public void setOrganizedEvents(List<Event> organizedEvents) { this.organizedEvents = organizedEvents; }
}
