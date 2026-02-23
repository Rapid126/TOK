package com.example.system_zarzadzania_wydarzeniami.controller;

import com.example.system_zarzadzania_wydarzeniami.dto.TicketRequest;
import com.example.system_zarzadzania_wydarzeniami.model.Event;
import com.example.system_zarzadzania_wydarzeniami.model.Reservation;
import com.example.system_zarzadzania_wydarzeniami.model.Ticket;
import com.example.system_zarzadzania_wydarzeniami.repository.*;
import com.example.system_zarzadzania_wydarzeniami.service.EmailService;
import com.example.system_zarzadzania_wydarzeniami.service.PdfService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Kontroler odpowiedzialny za zarządzanie biletami na wydarzenia.
 * Umożliwia tworzenie, ponowne wysyłanie, pobieranie oraz anulowanie biletów.
 */
@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PdfService pdfService;

    @Autowired
    private EmailService emailService;

    /**
     * Tworzy nowy bilet na podstawie przesłanego żądania, zapisuje go w bazie oraz wysyła
     * wygenerowany plik PDF biletu na adres e-mail przypisany do użytkownika.
     *
     * @param request obiekt zawierający dane potrzebne do utworzenia biletu
     * @param session sesja HTTP, z której pobierany jest identyfikator zalogowanego użytkownika
     * @return odpowiedź HTTP z informacją o sukcesie lub błędzie operacji
     */
    @PostMapping
    public ResponseEntity<String> createTicketAndSendEmail(@RequestBody TicketRequest request, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body("Brak autoryzacji");
        }

        var reservationOpt = reservationRepository.findById(request.getReservationId());
        Reservation reservation = reservationOpt.get();

        if (!"OPŁACONA".equalsIgnoreCase(reservation.getStatus())) {
            return ResponseEntity.badRequest().body("Rezerwacja nie jest opłacona");
        }

        var eventOpt = eventRepository.findById(request.getEventId());
        var userOpt = userRepository.findById(request.getAssignedUserId());

        if (reservationOpt.isEmpty() || eventOpt.isEmpty() || userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Niepoprawne dane");
        }

        Ticket ticket = new Ticket();
        ticket.setReservation(reservationOpt.get());
        ticket.setEvent(eventOpt.get());
        ticket.setAssignedUser(userOpt.get());
        ticket.setType(request.getType());
        ticket.setPrice(request.getPrice());
        ticket.setSeat(request.getSeat());
        ticket.setStatus("ZWYKŁY");

        ticketRepository.save(ticket);


        var event = ticket.getEvent();

        String title = "Bilet na wydarzenie: " + event.getName();
        String content = "Nazwa: " + event.getName() + "\n" +
                "Opis: " + event.getDescription() + "\n" +
                "Miejsce: " + event.getLocation() + "\n" +
                "Data: " + event.getDate() + "\n" +
                "Godzina: " + event.getTime() + "\n\n" +
                "Użytkownik: " + ticket.getAssignedUser().getLogin() + "\n" +
                "Miejsce na sali: " + ticket.getSeat() + "\n" +
                "Cena: " + ticket.getPrice();

        byte[] pdfBytes = pdfService.generateSimplePdf(title, content);

        String userEmail = ticket.getAssignedUser().getEmail();

        try {
            // Dynamiczna nazwa pliku PDF
            String filename = "bilet_na_wydarzenie_" + event.getName().replaceAll("\\s+", "_") + ".pdf";

            emailService.sendEmailWithAttachment(userEmail, "Twój bilet na wydarzenie",
                    "W załączniku znajduje się Twój bilet.",
                    pdfBytes, filename);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Błąd podczas wysyłania maila: " + e.getMessage());
        }

        return ResponseEntity.ok("Bilet został wysłany na email: " + userEmail);
    }

    /**
     * Ponownie wysyła bilet w formacie PDF na adres e-mail przypisany do zalogowanego użytkownika.
     *
     * @param ticketId identyfikator biletu, który ma zostać ponownie wysłany
     * @param session  sesja HTTP, z której pobierany jest identyfikator zalogowanego użytkownika
     * @return odpowiedź HTTP z informacją o sukcesie lub błędzie operacji
     */
    @PostMapping("/resend")
    public ResponseEntity<String> resendTicketByEmail(@RequestParam UUID ticketId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body("Brak autoryzacji");
        }

        var ticketOpt = ticketRepository.findById(ticketId);
        if (ticketOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Bilet nie istnieje");
        }

        Ticket ticket = ticketOpt.get();


        if (!ticket.getAssignedUser().getId().equals(userId)) {
            return ResponseEntity.status(403).body("Brak dostępu do tego biletu");
        }

        var event = ticket.getEvent();

        String title = "Bilet na wydarzenie: " + event.getName();
        String content = "Nazwa: " + event.getName() + "\n" +
                "Opis: " + event.getDescription() + "\n" +
                "Miejsce: " + event.getLocation() + "\n" +
                "Data: " + event.getDate() + "\n" +
                "Godzina: " + event.getTime() + "\n\n" +
                "Użytkownik: " + ticket.getAssignedUser().getLogin() + "\n" +
                "Miejsce na sali: " + ticket.getSeat() + "\n" +
                "Cena: " + ticket.getPrice();

        byte[] pdfBytes = pdfService.generateSimplePdf(title, content);

        String userEmail = ticket.getAssignedUser().getEmail();

        try {
            String filename = "bilet_na_wydarzenie_" + event.getName().replaceAll("\\s+", "_") + ".pdf";

            emailService.sendEmailWithAttachment(userEmail,
                    "Twój bilet na wydarzenie - ponowne wysłanie",
                    "W załączniku znajduje się Twój bilet.",
                    pdfBytes, filename);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Błąd podczas wysyłania maila: " + e.getMessage());
        }

        return ResponseEntity.ok("Bilet został ponownie wysłany na email: " + userEmail);
    }

    /**
     * Zwraca listę nieanulowanych biletów dla zalogowanego użytkownika i podanego wydarzenia.
     *
     * @param eventId identyfikator wydarzenia
     * @param session sesja HTTP, z której pobierany jest identyfikator zalogowanego użytkownika
     * @return odpowiedź HTTP zawierającą listę biletów lub informacje o błędzie
     */
    @GetMapping("/by-event-and-user/{eventId}")
    public ResponseEntity<?> getTicketsByEventAndUser(@PathVariable UUID eventId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Nie jesteś zalogowany"));
        }

        List<Ticket> tickets = ticketRepository.findByEventIdAndAssignedUserId(eventId, userId);


        List<Ticket> filteredTickets = tickets.stream()
                .filter(ticket -> !"ANULOWANY".equalsIgnoreCase(ticket.getStatus()))
                .collect(Collectors.toList());

        if (filteredTickets.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Nie znaleziono nieanulowanych biletów"));
        }

        List<Map<String, Object>> result = filteredTickets.stream().map(ticket -> {
            Map<String, Object> map = new HashMap<>();
            map.put("ticketId", ticket.getId());
            map.put("seatNumber", ticket.getSeat());
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /**
     * Anuluje bilet należący do zalogowanego użytkownika, jeśli wydarzenie odbywa się
     * za co najmniej 24 godziny. Po anulowaniu zmniejsza liczbę zarezerwowanych miejsc
     * i wysyła powiadomienie email.
     *
     * @param ticketId identyfikator biletu do anulowania
     * @param session  sesja HTTP, z której pobierany jest identyfikator zalogowanego użytkownika
     * @return odpowiedź HTTP z informacją o sukcesie lub błędzie operacji
     */
    @DeleteMapping("/{ticketId}")
    public ResponseEntity<String> cancelTicket(@PathVariable UUID ticketId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body("Brak autoryzacji");
        }

        var ticketOpt = ticketRepository.findById(ticketId);
        if (ticketOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Nie znaleziono biletu");
        }

        Ticket ticket = ticketOpt.get();

        if (!ticket.getAssignedUser().getId().equals(userId)) {
            return ResponseEntity.status(403).body("Brak dostępu do tego biletu");
        }

        Event event = ticket.getEvent();

        // Sprawdzenie 24h przed wydarzeniem
        LocalDateTime eventDateTime = LocalDateTime.of(event.getDate(), event.getTime());
        if (eventDateTime.isBefore(LocalDateTime.now().plusHours(24))) {
            return ResponseEntity.status(400).body("Nie można anulować biletu na mniej niż 24 godziny przed wydarzeniem");
        }

        ticket.setStatus("ANULOWANY");
        ticketRepository.save(ticket);

        event.setReservedSeats(event.getReservedSeats() - 1);
        eventRepository.save(event);

        emailService.sendEmail(
                ticket.getAssignedUser().getEmail(),
                "Anulowanie biletu",
                "Twój bilet na wydarzenie \"" + event.getName() + "\" został anulowany."
        );

        return ResponseEntity.ok("Bilet został anulowany");
    }
}
