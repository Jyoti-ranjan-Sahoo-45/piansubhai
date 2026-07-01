package com.biowaste.service;

import com.biowaste.model.entity.Notification;
import com.biowaste.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public void createNotification(Long recipientId, String recipientRole, String title, String message, String type) {
        Notification notification = Notification.builder()
                .recipientId(recipientId)
                .recipientRole(recipientRole)
                .title(title)
                .message(message)
                .type(type)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    public Page<Notification> getNotifications(Long recipientId, String recipientRole, Pageable pageable) {
        return notificationRepository.findByRecipientIdAndRecipientRoleOrderByCreatedAtDesc(recipientId, recipientRole, pageable);
    }

    public long getUnreadCount(Long recipientId, String recipientRole) {
        return notificationRepository.countByRecipientIdAndRecipientRoleAndIsReadFalse(recipientId, recipientRole);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setRead(true);
        notificationRepository.save(notification);
    }
}
