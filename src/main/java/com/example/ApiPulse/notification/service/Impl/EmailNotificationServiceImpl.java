package com.example.ApiPulse.notification.service.Impl;

import com.example.ApiPulse.common.exception.ResourceNotFoundException;
import com.example.ApiPulse.incident.entity.Incident;
import com.example.ApiPulse.incident.repository.IncidentRepository;
import com.example.ApiPulse.notification.dto.response.NotificationResponse;
import com.example.ApiPulse.notification.service.EmailNotificationService;
import com.example.ApiPulse.notification.entity.Notification;
import com.example.ApiPulse.notification.entity.NotificationHistory;
import com.example.ApiPulse.notification.entity.NotificationStatus;
import com.example.ApiPulse.notification.entity.NotificationType;
import com.example.ApiPulse.notification.repository.NotificationHistoryRepository;
import com.example.ApiPulse.notification.repository.NotificationRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationServiceImpl
		implements EmailNotificationService {

	private final JavaMailSender mailSender;
	private final IncidentRepository incidentRepository;
	private final NotificationRepository notificationRepository;
	private final NotificationHistoryRepository notificationHistoryRepository;

	@Override
	@Transactional
	public NotificationResponse sendIncidentNotification(
			Long incidentId,
			String recipient,
			String subject,
			String message) {

		return sendEmailNotification(
				incidentId,
				recipient,
				subject,
				message
		);
	}

	@Override
	@Transactional
	public NotificationResponse sendRecoveryNotification(
			Long incidentId,
			String recipient,
			String subject,
			String message) {

		return sendEmailNotification(
				incidentId,
				recipient,
				subject,
				message
		);
	}

	private NotificationResponse sendEmailNotification(
			Long incidentId,
			String recipient,
			String subject,
			String message) {

		Incident incident = incidentRepository.findById(incidentId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Incident not found with id: " + incidentId
				));

		Notification notification = Notification.builder()
				.incident(incident)
				.notificationType(NotificationType.EMAIL)
				.recipient(recipient)
				.subject(subject)
				.message(message)
				.status(NotificationStatus.PENDING)
				.build();

		notification = notificationRepository.saveAndFlush(notification);

		int attemptNumber = notificationHistoryRepository
				.countByNotificationId(notification.getId()) + 1;

		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();

			MimeMessageHelper helper = new MimeMessageHelper(
					mimeMessage,
					false,
					"UTF-8"
			);

			helper.setTo(recipient);
			helper.setSubject(subject);
			helper.setText(message, false);

			mailSender.send(mimeMessage);

			notification.setStatus(NotificationStatus.SENT);
			notification.setSentAt(LocalDateTime.now());
			notification.setErrorMessage(null);

			notificationHistoryRepository.save(
					NotificationHistory.builder()
							.notification(notification)
							.attemptNumber(attemptNumber)
							.status(NotificationStatus.SENT)
							.build()
			);

			log.info(
					"Notification email sent successfully. Notification id: {}",
					notification.getId()
			);

		} catch (MailException | MessagingException exception) {

			String errorMessage = exception.getMessage();

			notification.setStatus(NotificationStatus.FAILED);
			notification.setErrorMessage(errorMessage);

			notificationHistoryRepository.save(
					NotificationHistory.builder()
							.notification(notification)
							.attemptNumber(attemptNumber)
							.status(NotificationStatus.FAILED)
							.errorMessage(errorMessage)
							.build()
			);

			log.error(
					"Failed to send notification email. Notification id: {}",
					notification.getId(),
					exception
			);
		}

		Notification savedNotification =
				notificationRepository.save(notification);

		return toResponse(savedNotification);
	}

	@Override
	@Transactional(readOnly = true)
	public NotificationResponse getNotificationById(Long notificationId) {

		Notification notification = notificationRepository.findById(notificationId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Notification not found with id: " + notificationId
				));

		return toResponse(notification);
	}

	@Override
	@Transactional(readOnly = true)
	public List<NotificationResponse> getNotificationsByIncident(
			Long incidentId) {

		if (!incidentRepository.existsById(incidentId)) {
			throw new ResourceNotFoundException(
					"Incident not found with id: " + incidentId
			);
		}

		return notificationRepository
				.findByIncidentIdOrderByCreatedAtDesc(incidentId)
				.stream()
				.map(this::toResponse)
				.toList();
	}

	private NotificationResponse toResponse(Notification notification) {
		return NotificationResponse.builder()
				.id(notification.getId())
				.incidentId(notification.getIncident().getId())
				.notificationType(notification.getNotificationType())
				.recipient(notification.getRecipient())
				.subject(notification.getSubject())
				.message(notification.getMessage())
				.status(notification.getStatus())
				.createdAt(notification.getCreatedAt())
				.sentAt(notification.getSentAt())
				.errorMessage(notification.getErrorMessage())
				.build();
	}
}