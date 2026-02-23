package com.example.system_zarzadzania_wydarzeniami.repository;

import com.example.system_zarzadzania_wydarzeniami.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repozytorium JPA dla encji {@link User}.
 * Umożliwia wyszukiwanie użytkowników po loginie i adresie e-mail.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Znajduje użytkownika na podstawie unikalnego loginu.
     *
     * @param login login użytkownika
     * @return opcjonalny użytkownik o podanym loginie
     */
    Optional<User> findByLogin(String login);

    /**
     * Znajduje użytkownika na podstawie unikalnego adresu e-mail.
     *
     * @param email adres e-mail użytkownika
     * @return opcjonalny użytkownik o podanym e-mailu
     */
    Optional<User> findByEmail(String email);
}
