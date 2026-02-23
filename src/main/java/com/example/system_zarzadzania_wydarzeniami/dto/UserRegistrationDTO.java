package com.example.system_zarzadzania_wydarzeniami.dto;

/**
 * Data Transfer Object (DTO) używany podczas rejestracji nowego użytkownika.
 * <p>
 * Zawiera podstawowe informacje wymagane do utworzenia konta użytkownika,
 * takie jak login, hasło, email oraz przypisana rola.
 */
public class UserRegistrationDTO {
    private String login;
    private String password;
    private String email;
    private String role;

    /**
     * Pobiera login użytkownika.
     *
     * @return login użytkownika
     */
    public String getLogin() { return login; }

    /**
     * Ustawia login użytkownika.
     *
     * @param login login użytkownika
     */
    public void setLogin(String login) { this.login = login; }

    /**
     * Pobiera hasło użytkownika.
     *
     * @return hasło użytkownika
     */
    public String getPassword() { return password; }

    /**
     * Ustawia hasło użytkownika.
     *
     * @param password hasło użytkownika
     */
    public void setPassword(String password) { this.password = password; }

    /**
     * Pobiera adres email użytkownika.
     *
     * @return email użytkownika
     */
    public String getEmail() { return email; }

    /**
     * Ustawia adres email użytkownika.
     *
     * @param email email użytkownika
     */
    public void setEmail(String email) { this.email = email; }

    /**
     * Pobiera rolę przypisaną do użytkownika (np. ROLE_USER, ROLE_ADMIN).
     *
     * @return rola użytkownika
     */
    public String getRole() { return role; }

    /**
     * Ustawia rolę przypisaną do użytkownika.
     *
     * @param role rola użytkownika
     */
    public void setRole(String role) { this.role = role; }
}
