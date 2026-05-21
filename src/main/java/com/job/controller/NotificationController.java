package com.job.controller;

import com.job.dto.NotificationDTO;
import com.job.entity.JobSeeker;
import com.job.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getNotifications(@RequestAttribute JobSeeker jobSeeker,
                                                                  HttpServletRequest request) {
        String baseUrl = ServletUriComponentsBuilder.fromRequestUri(request)
                .replacePath(null)
                .build()
                .toUriString();
        return ResponseEntity.ok(notificationService.getNotificationsFor(jobSeeker, baseUrl));
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long notificationId,
                                           @RequestAttribute JobSeeker jobSeeker) {
        notificationService.markAsRead(notificationId, jobSeeker);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearAllNotifications(@RequestAttribute JobSeeker jobSeeker) {
        notificationService.deleteAllNotificationsForUser(jobSeeker);
        return ResponseEntity.noContent().build();
    }
}
