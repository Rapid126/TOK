package com.example.system_zarzadzania_wydarzeniami.repository;

import com.example.system_zarzadzania_wydarzeniami.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repozytorium JPA dla encji {@link Ticket}.
 * Umożliwia wyszukiwanie biletów po różnych kryteriach, takich jak rezerwacja, wydarzenie oraz przypisany użytkownik.
 */
public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    /**
     * Znajduje pojedynczy bilet powiązany z daną rezerwacją.
     *
     * @param reservationId UUID rezerwacji
     * @return opcjonalny bilet powiązany z rezerwacją
     */
    Optional<Ticket> findByReservationId(UUID reservationId);

    /**
     * Znajduje wszystkie bilety na określone wydarzenie przypisane do konkretnego użytkownika.
     *
     * @param eventId UUID wydarzenia
     * @param userId  identyfikator użytkownika, do którego przypisane są bilety
     * @return lista biletów spełniających kryteria
     */
    List<Ticket> findByEventIdAndAssignedUserId(UUID eventId, Long userId);

    /**
     * Zlicza liczbę biletów powiązanych z daną rezerwacją.
     *
     * @param reservationId UUID rezerwacji
     * @return liczba biletów w rezerwacji
     */
    long countByReservationId(UUID reservationId);
}
