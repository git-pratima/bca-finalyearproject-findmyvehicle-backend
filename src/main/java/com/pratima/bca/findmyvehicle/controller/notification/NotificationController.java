package com.pratima.bca.findmyvehicle.controller.notification;

import com.pratima.bca.findmyvehicle.dto.Response;
import com.pratima.bca.findmyvehicle.dto.Status;
import com.pratima.bca.findmyvehicle.dto.notification.CreateNotificationRequest;
import com.pratima.bca.findmyvehicle.dto.notification.NotificationDetailsDto;
import com.pratima.bca.findmyvehicle.service.notification.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(
        name = "Notification Management",
        description = "Operations related to vehicle sightings, notifications, and notification status updates"
)
@RestController
@RequestMapping("/api")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/notifications")
    public ResponseEntity<Response<NotificationDetailsDto>> createNotification(
            @Valid @RequestBody CreateNotificationRequest request) {
        return createNotificationResponse(notificationService.createNotification(request));
    }

    @PostMapping(value = "/notifications", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response<NotificationDetailsDto>> createNotification(
            @Valid @RequestPart("notification") CreateNotificationRequest request,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile) {
        return createNotificationResponse(notificationService.createNotification(request, imageFile));
    }

    private ResponseEntity<Response<NotificationDetailsDto>> createNotificationResponse(
            NotificationDetailsDto notification) {
        Response<NotificationDetailsDto> response = new Response<>();
        Status status = new Status();
        status.setStatus(HttpStatus.CREATED.value());
        status.setMessage("Notification created.");
        response.setStatus(status);
        response.setData(notification);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/notifications")
    public ResponseEntity<Response<Page<NotificationDetailsDto>>> getCurrentUserNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (page < 0 || size < 1 || size > 100) {
            Response<Page<NotificationDetailsDto>> response = new Response<>();
            response.setStatus(Status.builder()
                    .status(HttpStatus.BAD_REQUEST.value())
                    .message("Page must be non-negative and size must be between 1 and 100.")
                    .build());
            return ResponseEntity.badRequest().body(response);
        }

        Response<Page<NotificationDetailsDto>> response = new Response<>();
        Status status = new Status();
        status.setStatus(HttpStatus.OK.value());
        status.setMessage("Notifications retrieved.");
        response.setStatus(status);
        response.setData(notificationService.getNotificationsForCurrentUser(page, size));
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/notifications/{notificationId}/seen")
    public ResponseEntity<Response<NotificationDetailsDto>> updateSeenStatus(
            @PathVariable Long notificationId,
            @RequestParam String seen) {
        if (!"Y".equals(seen) && !"N".equals(seen)) {
            Response<NotificationDetailsDto> response = new Response<>();
            response.setStatus(Status.builder()
                    .status(HttpStatus.BAD_REQUEST.value())
                    .message("seen must be Y or N.")
                    .build());
            return ResponseEntity.badRequest().body(response);
        }

        Response<NotificationDetailsDto> response = new Response<>();
        response.setStatus(Status.builder()
                .status(HttpStatus.OK.value())
                .message("Notification seen status updated.")
                .build());
        response.setData(notificationService.updateSeenStatusForCurrentUser(notificationId, seen));
        return ResponseEntity.ok(response);
    }
}
