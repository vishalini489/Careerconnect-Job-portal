package com.job.service;

import com.job.dto.NotificationDTO;
import com.job.entity.JobSeeker;
import com.job.entity.Notification;
import com.job.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public List<NotificationDTO> getNotificationsFor(JobSeeker jobSeeker, String baseUrl) {
        return notificationRepository.findByJobSeekerOrderByCreatedAtDesc(jobSeeker).stream()
                .map(notification -> mapToDTO(notification, baseUrl))
                .toList();
    }

    public void markAsRead(Long notificationId, JobSeeker jobSeeker) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
        if (!notification.getJobSeeker().getId().equals(jobSeeker.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }
        notification.setSeen(true);
        notificationRepository.save(notification);
    }

    public void deleteAllNotificationsForUser(JobSeeker jobSeeker) {
        notificationRepository.deleteAllByJobSeeker(jobSeeker);
    }

    private NotificationDTO mapToDTO(Notification notification, String baseUrl) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setMessage(notification.getMessage());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setSeen(notification.isSeen());

        String logoFile = notification.getApplication()
                .getJob()
                .getEmployer()
                .getProfilePictureFileName();
        dto.setCompanyLogoUrl(StringUtils.hasText(logoFile)
                ? baseUrl + "/files/profile-picture/" + logoFile
                : "/default-logo.png");
        return dto;
    }
}
