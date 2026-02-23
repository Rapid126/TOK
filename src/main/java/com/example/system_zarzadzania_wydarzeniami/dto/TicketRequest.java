package com.example.system_zarzadzania_wydarzeniami.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Data Transfer Object (DTO) reprezentujący żądanie utworzenia biletu.
 * <p>
 * Zawiera informacje niezbędne do przypisania biletu do rezerwacji, wydarzenia i użytkownika,
 * oraz szczegóły dotyczące typu biletu, ceny i miejsca.
 */
public class TicketRequest {
    private UUID reservationId;
    private UUID eventId;
    private Long assignedUserId;
    private String type;
    private BigDecimal price;
    private String seat;

    /**
     * Pobiera identyfikator rezerwacji powiązanej z biletem.
     *
     * @return UUID rezerwacji
     */
    public UUID getReservationId() { return reservationId; }

    /**
     * Ustawia identyfikator rezerwacji powiązanej z biletem.
     *
     * @param reservationId UUID rezerwacji
     */
    public void setReservationId(UUID reservationId) { this.reservationId = reservationId; }

    /**
     * Pobiera identyfikator wydarzenia powiązanego z biletem.
     *
     * @return UUID wydarzenia
     */
    public UUID getEventId() { return eventId; }

    /**
     * Ustawia identyfikator wydarzenia powiązanego z biletem.
     *
     * @param eventId UUID wydarzenia
     */
    public void setEventId(UUID eventId) { this.eventId = eventId; }

    /**
     * Pobiera identyfikator użytkownika, któremu przypisany jest bilet.
     *
     * @return identyfikator użytkownika
     */
    public Long getAssignedUserId() { return assignedUserId; }

    /**
     * Ustawia identyfikator użytkownika, któremu przypisany jest bilet.
     *
     * @param assignedUserId identyfikator użytkownika
     */
    public void setAssignedUserId(Long assignedUserId) { this.assignedUserId = assignedUserId; }

    /**
     * Pobiera typ biletu (np. NORMALNY, VIP).
     *
     * @return typ biletu
     */
    public String getType() { return type; }

    /**
     * Ustawia typ biletu (np. NORMALNY, VIP).
     *
     * @param type typ biletu
     */
    public void setType(String type) { this.type = type; }

    /**
     * Pobiera cenę biletu.
     *
     * @return cena biletu
     */
    public BigDecimal getPrice() { return price; }

    /**
     * Ustawia cenę biletu.
     *
     * @param price cena biletu
     */
    public void setPrice(BigDecimal price) { this.price = price; }

    /**
     * Pobiera numer miejsca przypisanego do biletu.
     *
     * @return numer miejsca
     */
    public String getSeat() { return seat; }

    /**
     * Ustawia numer miejsca przypisanego do biletu.
     *
     * @param seat numer miejsca
     */
    public void setSeat(String seat) { this.seat = seat; }
}
