package com.example.system_zarzadzania_wydarzeniami.repository;

import com.example.system_zarzadzania_wydarzeniami.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repozytorium JPA dla encji {@link Reservation}.
 * Umożliwia wyszukiwanie rezerwacji na podstawie użytkownika, statusu oraz daty wydarzenia.
 */
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    /**
     * Znajduje rezerwacje dla konkretnego użytkownika o określonym statusie.
     *
     * @param userId identyfikator użytkownika
     * @param status status rezerwacji (np. "CONFIRMED", "CANCELLED")
     * @return lista rezerwacji spełniających kryteria
     */
    List<Reservation> findByUserIdAndStatus(Long userId, String status);

    /**
     * Znajduje rezerwacje o określonym statusie, których data rezerwacji jest wcześniejsza niż podany czas.
     *
     * @param status status rezerwacji
     * @param time   próg czasowy (np. LocalDateTime.now())
     * @return lista rezerwacji spełniających warunki
     */
    List<Reservation> findByStatusAndReservationDateBefore(String status, LocalDateTime time);

    /**
     * Znajduje rezerwacje, których powiązane wydarzenie odbywa się w określonym dniu.
     *
     * @param targetDate data wydarzenia
     * @return lista rezerwacji na wydarzenia odbywające się w danym dniu
     */
    @Query("SELECT r FROM Reservation r JOIN r.event e WHERE e.date = :targetDate")
    List<Reservation> findAllWithEventDate(@Param("targetDate") LocalDate targetDate);
}
