package com.biowaste.controller;

import com.biowaste.model.dto.response.ApiResponse;
import com.biowaste.model.dto.response.NotificationResponse;
import com.biowaste.service.NotificationService;
import com.biowaste.service.UserService;
import com.biowaste.service.VendorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;
    private final VendorService vendorService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getNotifications(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String role = auth.getAuthorities().stream()
                .findFirst().map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("USER");

        Long recipientId = extractId(auth.getName(), role);
        var notifications = notificationService.getNotifications(recipientId, role,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));

        Page<NotificationResponse> response = notifications.map(n -> NotificationResponse.builder()
                .id(n.getId()).title(n.getTitle()).message(n.getMessage())
                .type(n.getType()).isRead(n.isRead())
                .createdAt(n.getCreatedAt().toString()).build());

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(Authentication auth) {
        String role = auth.getAuthorities().stream()
                .findFirst().map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("USER");
        Long recipientId = extractId(auth.getName(), role);
        return ResponseEntity.ok(ApiResponse.success(notificationService.getUnreadCount(recipientId, role)));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok(ApiResponse.success("Marked as read", null));
    }

    private Long extractId(String email, String role) {
        if ("USER".equals(role)) {
            return userService.getUserByEmail(email).getId();
        } else if ("VENDOR".equals(role)) {
            return vendorService.getVendorByEmail(email).getId();
        }
        return 1L;
    }
}
