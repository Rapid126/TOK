package com.example.system_zarzadzania_wydarzeniami.controller;

import com.example.system_zarzadzania_wydarzeniami.model.Event;
import com.example.system_zarzadzania_wydarzeniami.model.User;
import com.example.system_zarzadzania_wydarzeniami.dto.CreateEventRequest;
import com.example.system_zarzadzania_wydarzeniami.dto.EventDTO;
import com.example.system_zarzadzania_wydarzeniami.repository.EventRepository;
import com.example.system_zarzadzania_wydarzeniami.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Kontroler REST obsługujący endpointy związane z wydarzeniami.
 * Umożliwia pobieranie listy wydarzeń, tworzenie nowych,
 * usuwanie wydarzeń oraz pobieranie wydarzeń zarezerwowanych przez użytkownika.
 */
@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {

    @Autowired
    private UserRepository userRepository;

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    /**
     * Pobiera listę wszystkich wydarzeń.
     * @return lista DTO wydarzeń
     */
    @GetMapping
    public List<EventDTO> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(EventDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Pobiera listę nadchodzących wydarzeń (data >= dziś).
     * @return lista DTO nadchodzących wydarzeń
     */
    @GetMapping("/upcoming")
    public List<EventDTO> getUpcomingEvents() {
        LocalDate today = LocalDate.now();
        return eventRepository.findByDateGreaterThanEqual(today).stream()
                .map(EventDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Pobiera listę nadchodzących wydarzeń zarezerwowanych przez danego użytkownika.
     * @param userId identyfikator użytkownika
     * @return lista DTO wydarzeń
     */
    @GetMapping("/reserved/upcoming/{userId}")
    public List<EventDTO> getUserReservedUpcomingEvents(@PathVariable Long  userId) {
        LocalDate today = LocalDate.now();
        return eventRepository.findReservedByUserAndDateNotPassed(userId, today).stream()
                .map(EventDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Pobiera listę przeszłych wydarzeń zarezerwowanych przez danego użytkownika.
     * @param userId identyfikator użytkownika
     * @return lista DTO wydarzeń
     */
    @GetMapping("/reserved/past/{userId}")
    public List<EventDTO> getUserReservedPastEvents(@PathVariable Long  userId) {
        LocalDate today = LocalDate.now();
        return eventRepository.findReservedByUserAndDatePassed(userId, today).stream()
                .map(EventDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Tworzy nowe wydarzenie.
     * Organizator jest pobierany z sesji użytkownika.
     * @param request dane nowego wydarzenia
     * @param session sesja HTTP z danymi użytkownika
     * @return odpowiedź HTTP z komunikatem sukcesu lub błędu
     */
    @PostMapping
    public ResponseEntity<String> createEvent(@RequestBody CreateEventRequest request, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(401).body("Użytkownik niezalogowany");
        }

        Optional<User> organizerOpt = userRepository.findById(userId);
        if (organizerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Organizator nie istnieje");
        }

        User organizer = organizerOpt.get();
        if (organizer.getRole() != User.Role.organizer) {
            return ResponseEntity.status(403).body("Użytkownik nie ma roli organizatora");
        }

        Event event = new Event();
        event.setName(request.getName());
        event.setDescription(request.getDescription());
        event.setLocation(request.getLocation());
        event.setDate(request.getDate());
        event.setTime(request.getTime());
        event.setTotalSeats(request.getTotalSeats());
        event.setReservedSeats(0);
        event.setOrganizer(organizer);

        eventRepository.save(event);

        return ResponseEntity.ok("Wydarzenie zostało utworzone");
    }

    /**
     * Usuwa wydarzenie o podanym UUID.
     * Sprawdza czy użytkownik w sesji jest organizatorem wydarzenia.
     * @param id UUID wydarzenia do usunięcia
     * @param session sesja HTTP z danymi użytkownika
     * @return odpowiedź HTTP z komunikatem o powodzeniu lub błędzie
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEvent(@PathVariable UUID id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Nie jesteś zalogowany");
        }

        Optional<Event> eventOpt = eventRepository.findById(id);

        if (eventOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Wydarzenie nie istnieje");
        }

        Event event = eventOpt.get();

        if (!event.getOrganizer().getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Nie jesteś organizatorem tego wydarzenia");
        }

        eventRepository.delete(event);
        return ResponseEntity.ok("Wydarzenie usunięte");
    }

    /**
     * Pobiera wydarzenia utworzone przez aktualnie zalogowanego użytkownika (organizatora).
     * @param session sesja HTTP z danymi użytkownika
     * @return lista DTO wydarzeń lub komunikat o niezalogowaniu
     */
    @GetMapping("/my-events")
    public ResponseEntity<?> getMyEvents(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Nie jesteś zalogowany");
        }

        List<EventDTO> events = eventRepository.findByOrganizerId(userId).stream()
                .map(EventDTO::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(events);
    }
}
