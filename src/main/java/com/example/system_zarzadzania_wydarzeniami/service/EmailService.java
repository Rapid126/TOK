package com.example.system_zarzadzania_wydarzeniami.service;

import com.example.system_zarzadzania_wydarzeniami.model.Notification;
import com.example.system_zarzadzania_wydarzeniami.repository.NotificationRepository;
import com.example.system_zarzadzania_wydarzeniami.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Serwis odpowiedzialny za wysyłanie e-maili oraz zapisywanie powiadomień do bazy.
 * Obsługuje wiadomości zwykłe oraz z załącznikami.
 */
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Wysyła e-mail z załącznikiem.
     *
     * @param to adres odbiorcy wiadomości
     * @param subject temat wiadomości
     * @param content treść wiadomości
     * @param attachment zawartość załącznika jako tablica bajtów
     * @param attachmentFilename nazwa pliku załącznika
     * @throws MessagingException w przypadku problemów z tworzeniem wiadomości MIME
     */
    public void sendEmailWithAttachment(String to, String subject, String content, byte[] attachment, String attachmentFilename) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content);
        helper.addAttachment(attachmentFilename, new ByteArrayResource(attachment));

        mailSender.send(message);
        saveNotification(to, subject, content);
    }

    /**
     * Wysyła zwykły e-mail bez załączników.
     *
     * @param to adres odbiorcy wiadomości
     * @param subject temat wiadomości
     * @param content treść wiadomości
     */
    public void sendEmail(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
        mailSender.send(message);
        saveNotification(to, subject, content);
    }

    /**
     * Zapisuje powiadomienie o wysłanym e-mailu w bazie powiadomień.
     * Powiadomienie jest przypisane do użytkownika o podanym adresie e-mail, jeśli taki istnieje.
     *
     * @param email adres e-mail odbiorcy
     * @param subject temat wiadomości
     * @param content treść wiadomości
     */
    private void saveNotification(String email, String subject, String content) {
        userRepository.findByEmail(email).ifPresent(user -> {
            Notification notification = new Notification();
            notification.setRecipient(user);
            notification.setType("EMAIL");
            notification.setDate(LocalDateTime.now());
            notification.setContent(subject + ": " + content);
            notificationRepository.save(notification);
        });
    }
}
