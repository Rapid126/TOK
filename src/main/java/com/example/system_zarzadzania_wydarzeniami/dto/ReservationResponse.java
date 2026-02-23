package com.example.system_zarzadzania_wydarzeniami.dto;

import java.util.UUID;

/**
 * Klasa reprezentująca odpowiedź z identyfikatorem rezerwacji.
 * <p>
 * Używana do zwracania prostych odpowiedzi, które zawierają jedynie
 * identyfikator nowo utworzonej lub przetworzonej rezerwacji.
 */
public class ReservationResponse {
    private UUID id;

    /**
     * Konstruktor tworzący odpowiedź z podanym identyfikatorem rezerwacji.
     *
     * @param id unikalny identyfikator rezerwacji
     */
    public ReservationResponse(UUID id) {
        this.id = id;
    }

    /**
     * Zwraca identyfikator rezerwacji.
     *
     * @return identyfikator rezerwacji
     */
    public UUID getId() {
        return id;
    }

    /**
     * Ustawia identyfikator rezerwacji.
     *
     * @param id nowy identyfikator rezerwacji
     */
    public void setId(UUID id) {
        this.id = id;
    }
}
