package com.example.system_zarzadzania_wydarzeniami.dto;

import com.example.system_zarzadzania_wydarzeniami.model.Reservation;

import java.util.UUID;

/**
 * Data Transfer Object (DTO) reprezentujący rezerwację (Reservation).
 * <p>
 * Klasa służy do przenoszenia danych o rezerwacji pomiędzy warstwami aplikacji.
 * Zawiera identyfikator rezerwacji oraz powiązane wydarzenie w postaci {@link EventDTO}.
 * <p>
 * Obiekt tworzony jest na podstawie encji {@link Reservation}.
 */
public class ReservationDTO {
    private UUID id;
    private EventDTO event;

    /**
     * Konstruktor tworzący obiekt DTO na podstawie encji {@link Reservation}.
     *
     * @param reservation encja rezerwacji, z której pobierane są dane
     */
    public ReservationDTO(Reservation reservation) {
        this.id = reservation.getId();
        this.event = new EventDTO(reservation.getEvent());
    }

    /**
     * Zwraca unikalny identyfikator rezerwacji.
     *
     * @return identyfikator rezerwacji
     */
    public UUID getId() {
        return id;
    }

    /**
     * Zwraca DTO wydarzenia powiązanego z rezerwacją.
     *
     * @return obiekt EventDTO reprezentujący wydarzenie
     */
    public EventDTO getEvent() {
        return event;
    }
}
