package com.example.system_zarzadzania_wydarzeniami.repository;

import com.example.system_zarzadzania_wydarzeniami.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repozytorium JPA dla encji {@link Event}.
 * Zawiera dodatkowe metody wyszukiwania wydarzeń na podstawie daty, użytkownika i organizatora.
 */
public interface EventRepository extends JpaRepository<Event, UUID> {

    /**
     * Znajduje wszystkie wydarzenia, które jeszcze się nie odbyły
     * (czyli mają datę dzisiejszą lub późniejszą).
     *
     * @param date data odniesienia (najczęściej LocalDate.now())
     * @return lista przyszłych wydarzeń
     */
    List<Event> findByDateGreaterThanEqual(LocalDate date);

    /**
     * Znajduje wydarzenia zarezerwowane przez konkretnego użytkownika,
     * które jeszcze się nie odbyły (czyli data >= podana data).
     *
     * @param userId identyfikator użytkownika
     * @param date   data odniesienia (najczęściej LocalDate.now())
     * @return lista przyszłych wydarzeń zarezerwowanych przez użytkownika
     */
    @Query("SELECT DISTINCT e FROM Event e " +
            "JOIN Ticket t ON t.event = e " +
            "JOIN Reservation r ON r = t.reservation " +
            "WHERE r.user.id = :userId AND e.date >= :date")
    List<Event> findReservedByUserAndDateNotPassed(@Param("userId") Long userId, @Param("date") LocalDate date);

    /**
     * Znajduje wydarzenia zarezerwowane przez użytkownika, które już się odbyły (czyli data < podana data).
     *
     * @param userId identyfikator użytkownika
     * @param date   data odniesienia (najczęściej LocalDate.now())
     * @return lista przeszłych wydarzeń zarezerwowanych przez użytkownika
     */
    @Query("SELECT DISTINCT e FROM Event e " +
            "JOIN Ticket t ON t.event = e " +
            "JOIN Reservation r ON r = t.reservation " +
            "WHERE r.user.id = :userId AND e.date < :date")
    List<Event> findReservedByUserAndDatePassed(@Param("userId") Long userId, @Param("date") LocalDate date);

    /**
     * Znajduje wszystkie wydarzenia zorganizowane przez wskazanego organizatora.
     *
     * @param organizerId identyfikator organizatora
     * @return lista wydarzeń utworzonych przez organizatora
     */
    @Query("SELECT e FROM Event e WHERE e.organizer.id = :organizerId")
    List<Event> findByOrganizerId(@Param("organizerId") Long organizerId);
}
