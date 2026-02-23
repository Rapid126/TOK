package com.example.system_zarzadzania_wydarzeniami.controller;

import com.example.system_zarzadzania_wydarzeniami.model.User;
import com.example.system_zarzadzania_wydarzeniami.dto.UserRegistrationDTO;
import com.example.system_zarzadzania_wydarzeniami.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Kontroler REST obsługujący operacje autoryzacji użytkowników:
 * logowanie, wylogowanie, rejestrację oraz pobieranie danych aktualnie zalogowanego użytkownika.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:8080", allowCredentials = "true")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    /**
     * Loguje użytkownika na podstawie loginu i hasła.
     * Przy poprawnych danych ustawia identyfikator użytkownika w sesji.
     *
     * @param login    login użytkownika
     * @param password hasło użytkownika
     * @param session  sesja HTTP
     * @return "success" przy poprawnym logowaniu, "failure" w przeciwnym wypadku
     */
    @PostMapping("/login")
    public String login(@RequestParam String login,
                        @RequestParam String password,
                        HttpSession session) {

        Optional<User> userOpt = userRepository.findByLogin(login);

        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            session.setAttribute("userId", userOpt.get().getId());
            return "success";
        }

        return "failure";
    }

    /**
     * Wylogowuje aktualnego użytkownika przez unieważnienie sesji.
     *
     * @param session sesja HTTP
     * @return komunikat "logged_out"
     */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "logged_out";
    }

    /**
     * Zwraca aktualnie zalogowanego użytkownika na podstawie danych sesji.
     *
     * @param session sesja HTTP
     * @return obiekt User lub null jeśli brak zalogowanego użytkownika
     */
    @GetMapping("/me")
    public User getCurrentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return null;
        return userRepository.findById(userId).orElse(null);
    }

    /**
     * Rejestruje nowego użytkownika na podstawie przesłanych danych.
     * Sprawdza unikalność loginu i poprawność roli.
     *
     * @param registrationDTO dane rejestracji (login, hasło, email, rola)
     * @return "registered" przy sukcesie, "user_exists" gdy login zajęty,
     *         "invalid_role" gdy rola niepoprawna
     */
    @PostMapping("/register")
    public String register(@RequestBody UserRegistrationDTO registrationDTO) {
        Optional<User> existingUser = userRepository.findByLogin(registrationDTO.getLogin());

        if (existingUser.isPresent()) {
            return "user_exists";
        }

        User.Role role;
        try {
            role = User.Role.valueOf(registrationDTO.getRole().toUpperCase());

            if (role != User.Role.client && role != User.Role.organizer) {
                return "invalid_role";
            }

        } catch (IllegalArgumentException e) {
            return "invalid_role";
        }

        User newUser = new User();
        newUser.setLogin(registrationDTO.getLogin());
        newUser.setPassword(registrationDTO.getPassword()); // w produkcji: haszuj!
        newUser.setEmail(registrationDTO.getEmail());
        newUser.setRole(role);

        userRepository.save(newUser);
        return "registered";
    }
}
