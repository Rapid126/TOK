package com.example.system_zarzadzania_wydarzeniami.service;

import com.example.system_zarzadzania_wydarzeniami.model.Reservation;
import com.example.system_zarzadzania_wydarzeniami.repository.ReservationRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Harmonogram wysyłający codzienne przypomnienia e-mail o wydarzeniach, które odbędą się następnego dnia.
 * Sprawdza rezerwacje powiązane z wydarzeniami na dzień jutrzejszy i wysyła powiadomienia do użytkowników
 * posiadających bilety typu "ZWYKŁY".
 */
@Component
public class NotificationScheduler {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private EmailService emailService;

    /**
     * Metoda uruchamiana codziennie o północy (cron "0 0 0 * * *").
     * Wysyła e-mailowe przypomnienia do użytkowników, którzy mają rezerwacje na wydarzenia odbywające się następnego dnia.
     * Wysyłka dotyczy tylko rezerwacji z co najmniej jednym biletem o statusie "ZWYKŁY".
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void sendEventReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        List<Reservation> reservations = reservationRepository.findAllWithEventDate(tomorrow);

        for (Reservation reservation : reservations) {
            boolean hasZwyklyTicket = reservation.getTickets().stream()
                    .anyMatch(ticket -> "ZWYKŁY".equalsIgnoreCase(ticket.getStatus()));

            if (hasZwyklyTicket) {
                String email = reservation.getUser().getEmail();
                String eventName = reservation.getEvent().getName();
                String message = "Przypomnienie: wydarzenie \"" + eventName + "\" odbędzie się jutro.\n"
                        + "Sprawdź szczegóły na naszej stronie.";

                emailService.sendEmail(email, "Przypomnienie o wydarzeniu", message);
            }
        }
    }
}
