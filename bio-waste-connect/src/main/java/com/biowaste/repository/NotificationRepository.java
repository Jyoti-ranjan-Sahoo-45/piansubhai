package com.biowaste.repository;

import com.biowaste.model.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByRecipientIdAndRecipientRoleOrderByCreatedAtDesc(Long recipientId, String recipientRole, Pageable pageable);
    long countByRecipientIdAndRecipientRoleAndIsReadFalse(Long recipientId, String recipientRole);
    List<Notification> findByRecipientIdAndRecipientRoleAndIsReadFalse(Long recipientId, String recipientRole);
}
