package com.example.system_zarzadzania_wydarzeniami.service;

import com.example.system_zarzadzania_wydarzeniami.model.Event;
import com.example.system_zarzadzania_wydarzeniami.model.Reservation;
import com.example.system_zarzadzania_wydarzeniami.repository.EventRepository;
import com.example.system_zarzadzania_wydarzeniami.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Serwis odpowiedzialny za automatyczne czyszczenie (anulowanie) nieopłaconych rezerwacji po upływie określonego czasu.
 * Co minutę sprawdza rezerwacje ze statusem "NIEOPŁACONA" starsze niż 15 minut i zmienia ich status na "ANULOWANA".
 * Dodatkowo zmniejsza liczbę zarezerwowanych miejsc w powiązanym wydarzeniu.
 */
@Service
public class ReservationCleanupService {

    private static final Logger logger = LoggerFactory.getLogger(ReservationCleanupService.class);

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private EventRepository eventRepository;

    /**
     * Zadanie uruchamiane co minutę (fixedRate = 60000 ms).
     * Anuluje wszystkie rezerwacje o statusie "NIEOPŁACONA" starsze niż 15 minut.
     * Po anulowaniu aktualizuje liczbę zarezerwowanych miejsc w wydarzeniu.
     */
    @Scheduled(fixedRate = 60000) // Co minutę
    public void cancelExpiredReservations() {
        logger.info("Rozpoczynam czyszczenie nieopłaconych rezerwacji...");
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(15);
        List<Reservation> expired = reservationRepository.findByStatusAndReservationDateBefore("NIEOPŁACONA", cutoff);

        logger.info("Znaleziono {} rezerwacji do anulowania", expired.size());

        for (Reservation reservation : expired) {
            reservation.setStatus("ANULOWANA");
            reservationRepository.save(reservation);

            Event event = reservation.getEvent();
            event.setReservedSeats(event.getReservedSeats() - 1);
            eventRepository.save(event);

            logger.info("Anulowano rezerwację ID: {}", reservation.getId());
        }

        logger.info("Czyszczenie zakończone.");
    }
}
