package com.example.ApiPulse.notification.repository;

import com.example.ApiPulse.notification.entity.NotificationHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationHistoryRepository
		extends JpaRepository<NotificationHistory, Long> {

	List<NotificationHistory> findByNotificationIdOrderByAttemptNumberAsc(
			Long notificationId
	);

	int countByNotificationId(Long notificationId);
}