package com.example.ApiPulse.notification.repository;

import com.example.ApiPulse.notification.entity.Notification;
import com.example.ApiPulse.notification.entity.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
		extends JpaRepository<Notification, Long> {

	List<Notification> findByIncidentIdOrderByCreatedAtDesc(
			Long incidentId
	);

	List<Notification> findByStatusOrderByCreatedAtAsc(
			NotificationStatus status
	);
}