package com.example.system_zarzadzania_wydarzeniami.controller;

import com.example.system_zarzadzania_wydarzeniami.model.Event;
import com.example.system_zarzadzania_wydarzeniami.model.Reservation;
import com.example.system_zarzadzania_wydarzeniami.model.Ticket;
import com.example.system_zarzadzania_wydarzeniami.model.User;
import com.example.system_zarzadzania_wydarzeniami.dto.ReservationDTO;
import com.example.system_zarzadzania_wydarzeniami.dto.ReservationResponse;
import com.example.system_zarzadzania_wydarzeniami.repository.EventRepository;
import com.example.system_zarzadzania_wydarzeniami.repository.ReservationRepository;
import com.example.system_zarzadzania_wydarzeniami.repository.TicketRepository;
import com.example.system_zarzadzania_wydarzeniami.repository.UserRepository;
import com.example.system_zarzadzania_wydarzeniami.service.EmailService;
import com.example.system_zarzadzania_wydarzeniami.service.PdfService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Kontroler REST zarządzający rezerwacjami wydarzeń.
 * Udostępnia endpointy do tworzenia, potwierdzania, pobierania i anulowania rezerwacji.
 * Po potwierdzeniu rezerwacji generuje bilet PDF i wysyła go na e-mail użytkownika.
 */
@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "http://localhost:8080", allowCredentials = "true")
public class ReservationController {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PdfService pdfService;

    @Autowired
    private EmailService emailService;

    /**
     * Tworzy nową rezerwację dla zalogowanego użytkownika na wskazane wydarzenie.
     * Sprawdza dostępność miejsc i zapisuje rezerwację ze statusem "NIEOPŁACONA".
     *
     * @param request zawiera identyfikator wydarzenia
     * @param session sesja HTTP zawierająca dane zalogowanego użytkownika
     * @return ResponseEntity z ID rezerwacji lub odpowiednim statusem błędu
     */
    @PostMapping
    public ResponseEntity<?> makeReservation(@RequestBody ReservationRequest request, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().build();
        }

        var eventOpt = eventRepository.findById(request.getEventId());
        if (eventOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Event event = eventOpt.get();

        if (event.getReservedSeats() >= event.getTotalSeats()) {
            return ResponseEntity.status(409).body("Brak wolnych miejsc");
        }

        Reservation reservation = new Reservation();
        reservation.setReservationDate(LocalDateTime.now());
        reservation.setStatus("NIEOPŁACONA");
        reservation.setUser(user);
        reservation.setEvent(event);

        event.setReservedSeats(event.getReservedSeats() + 1);

        eventRepository.save(event);
        reservationRepository.save(reservation);

        return ResponseEntity.ok(new ReservationResponse(reservation.getId()));
    }

    /**
     * Pobiera listę nieopłaconych rezerwacji zalogowanego użytkownika.
     *
     * @param session sesja HTTP z danymi użytkownika
     * @return ResponseEntity z listą DTO rezerwacji lub 401 jeśli brak sesji
     */
    @GetMapping("/unpaid")
    public ResponseEntity<List<ReservationDTO>> getUnpaidReservations(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }

        List<Reservation> reservations = reservationRepository.findByUserIdAndStatus(userId, "NIEOPŁACONA");
        List<ReservationDTO> dtos = reservations.stream()
                .map(reservation -> new ReservationDTO(reservation))
                .toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * DTO reprezentujący żądanie utworzenia rezerwacji.
     */
    public static class ReservationRequest {
        private UUID eventId;

        public UUID getEventId() {
            return eventId;
        }

        public void setEventId(UUID eventId) {
            this.eventId = eventId;
        }
    }

    /**
     * Potwierdza rezerwację (zmienia status na "OPŁACONA"), tworzy bilet i wysyła go mailowo w formacie PDF.
     *
     * @param reservationId identyfikator rezerwacji do potwierdzenia
     * @param session sesja HTTP z danymi użytkownika
     * @return ResponseEntity z informacją o powodzeniu lub błędzie
     */
    @PostMapping("/confirm")
    public ResponseEntity<String> confirmReservation(@RequestParam UUID reservationId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body("Brak autoryzacji");
        }

        var reservationOpt = reservationRepository.findById(reservationId);
        if (reservationOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Nie znaleziono rezerwacji");
        }

        Reservation reservation = reservationOpt.get();

        if (!reservation.getUser().getId().equals(userId)) {
            return ResponseEntity.status(403).body("Brak dostępu");
        }

        if (!"NIEOPŁACONA".equals(reservation.getStatus())) {
            return ResponseEntity.badRequest().body("Rezerwacja jest już opłacona lub anulowana");
        }

        reservation.setStatus("OPŁACONA");
        reservationRepository.save(reservation);

        Ticket ticket = new Ticket();
        ticket.setReservation(reservation);
        ticket.setEvent(reservation.getEvent());
        ticket.setAssignedUser(reservation.getUser());
        ticket.setType("NORMALNY");
        ticket.setPrice(BigDecimal.valueOf(20));
        ticket.setSeat("Automatyczne");
        ticket.setStatus("ZWYKŁY");

        ticketRepository.save(ticket);

        try {
            var event = reservation.getEvent();
            String title = "Bilet na wydarzenie: " + event.getName();
            String content = "Nazwa: " + event.getName() + "\n" +
                    "Opis: " + event.getDescription() + "\n" +
                    "Miejsce: " + event.getLocation() + "\n" +
                    "Data: " + event.getDate() + "\n" +
                    "Godzina: " + event.getTime() + "\n\n" +
                    "Użytkownik: " + reservation.getUser().getLogin() + "\n" +
                    "Cena: " + ticket.getPrice();

            byte[] pdfBytes = pdfService.generateSimplePdf(title, content);
            String filename = "bilet_na_wydarzenie_" + event.getName().replaceAll("\\s+", "_") + ".pdf";

            emailService.sendEmailWithAttachment(
                    reservation.getUser().getEmail(),
                    "Twój bilet",
                    "W załączniku znajduje się bilet.",
                    pdfBytes,
                    filename
            );
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Błąd wysyłania maila: " + e.getMessage());
        }

        return ResponseEntity.ok("Rezerwacja opłacona, bilet wysłany");
    }

    /**
     * Anuluje rezerwację użytkownika (zmienia status na "ANULOWANA"),
     * usuwa przypisany bilet oraz zwalnia miejsce na wydarzeniu.
     *
     * @param id identyfikator rezerwacji do anulowania
     * @param session sesja HTTP z danymi użytkownika
     * @return ResponseEntity z informacją o powodzeniu lub błędzie
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> cancelReservation(@PathVariable UUID id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body("Brak autoryzacji");
        }

        var reservationOpt = reservationRepository.findById(id);
        if (reservationOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Rezerwacja nie istnieje");
        }

        Reservation reservation = reservationOpt.get();

        if (!reservation.getUser().getId().equals(userId)) {
            return ResponseEntity.status(403).body("Brak dostępu do tej rezerwacji");
        }

        reservation.setStatus("ANULOWANA");
        reservationRepository.save(reservation);

        ticketRepository.findByReservationId(reservation.getId())
                .ifPresent(ticketRepository::delete);

        Event event = reservation.getEvent();
        event.setReservedSeats(event.getReservedSeats() - 1);
        eventRepository.save(event);

        return ResponseEntity.ok("Rezerwacja anulowana, bilet usunięty");
    }
}
