package com.example.system_zarzadzania_wydarzeniami.repository;

import com.example.system_zarzadzania_wydarzeniami.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repozytorium JPA dla encji {@link Notification}.
 * Umożliwia podstawowe operacje CRUD na powiadomieniach.
 */
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
}
