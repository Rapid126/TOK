package com.example.system_zarzadzania_wydarzeniami.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Reprezentuje powiadomienie przypisane do użytkownika.
 * Zawiera informacje takie jak przypomnienie o wydarzeniu lub status biletu.
 */
@Entity
public class Notification {

    /** Unikalny identyfikator powiadomienia (UUID). */
    @Id
    @GeneratedValue
    private UUID id;

    /** Treść powiadomienia. */
    private String content;

    /** Typ powiadomienia (np. EMAIL, SMS, SYSTEM). */
    private String type;

    /** Data i godzina utworzenia lub wysłania powiadomienia. */
    private LocalDateTime date;

    /**
     * Odbiorca powiadomienia — użytkownik, do którego jest ono przypisane.
     */
    @ManyToOne
    @JoinColumn(name = "recipient", nullable = false)
    private User recipient;

    // --- Konstruktory ---

    /** Konstruktor bezargumentowy wymagany przez JPA. */
    public Notification() {}

    /**
     * Konstruktor inicjalizujący wszystkie pola powiadomienia.
     *
     * @param content   treść powiadomienia
     * @param type      typ powiadomienia
     * @param date      data i czas utworzenia
     * @param recipient użytkownik — odbiorca powiadomienia
     */
    public Notification(String content, String type, LocalDateTime date, User recipient) {
        this.content = content;
        this.type = type;
        this.date = date;
        this.recipient = recipient;
    }

    // --- Gettery ---

    /** @return Identyfikator powiadomienia */
    public UUID getId() {
        return id;
    }

    /** @return Treść powiadomienia */
    public String getContent() {
        return content;
    }

    /** @return Typ powiadomienia (np. EMAIL, SYSTEM) */
    public String getType() {
        return type;
    }

    /** @return Data i godzina utworzenia/wysłania powiadomienia */
    public LocalDateTime getDate() {
        return date;
    }

    /** @return Użytkownik, do którego przypisano powiadomienie */
    public User getRecipient() {
        return recipient;
    }

    // --- Settery ---

    /** @param id UUID do ustawienia */
    public void setId(UUID id) {
        this.id = id;
    }

    /** @param content Treść powiadomienia do ustawienia */
    public void setContent(String content) {
        this.content = content;
    }

    /** @param type Typ powiadomienia do ustawienia (np. EMAIL, SMS) */
    public void setType(String type) {
        this.type = type;
    }

    /** @param date Data i godzina utworzenia do ustawienia */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    /** @param recipient Użytkownik — odbiorca powiadomienia do ustawienia */
    public void setRecipient(User recipient) {
        this.recipient = recipient;
    }
}
