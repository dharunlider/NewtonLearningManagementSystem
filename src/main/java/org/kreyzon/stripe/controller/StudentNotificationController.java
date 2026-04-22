package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.StudentNotification;
import org.kreyzon.stripe.service.StudentNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/student-notifications")
public class StudentNotificationController {
    @Autowired
    private StudentNotificationService studentNotificationService;

    @GetMapping
    public ResponseEntity<List<StudentNotification>> getAllNotifications() {
        List<StudentNotification> notifications = studentNotificationService.getAllNotifications();
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentNotification> getNotificationById(@PathVariable Long id) {
        return studentNotificationService.getNotificationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/seen")
    public ResponseEntity<StudentNotification> markNotificationAsSeen(@PathVariable Long id) {
        StudentNotification updatedNotification = studentNotificationService.markNotificationAsSeen(id);
        return ResponseEntity.ok(updatedNotification);
    }

    @PostMapping("/mark-all-seen")
    public ResponseEntity<Void> markAllNotificationsAsSeen() {
        studentNotificationService.markAllAsSeen();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/unseen-count")
    public long getUnseenNotificationsCount() {
        return studentNotificationService.getUnseenNotificationsCount();
    }

    @GetMapping("/unseen")
    public ResponseEntity<List<StudentNotification>> getUnseenNotifications() {
        List<StudentNotification> unseenNotifications = studentNotificationService.getUnseenNotifications();
        return ResponseEntity.ok(unseenNotifications);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentNotification>> getNotificationsByStudentId(@PathVariable Long studentId) {
        List<StudentNotification> notifications = studentNotificationService.getNotificationsByStudentId(studentId);
        return ResponseEntity.ok(notifications);
    }

    @PostMapping("/mark-all-seen/{studentId}")
    public ResponseEntity<Void> markAllNotificationsAsSeenByStudentId(@PathVariable Long studentId) {
        studentNotificationService.markAllAsSeenByStudentId(studentId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/unseen/student/{studentId}")
    public ResponseEntity<List<StudentNotification>> getUnseenNotificationsByStudentId(@PathVariable Long studentId) {
        List<StudentNotification> unseenNotifications = studentNotificationService.getUnseenNotificationsByStudentId(studentId);
        return ResponseEntity.ok(unseenNotifications);
    }

    @GetMapping("/unseen-count/student/{studentId}")
    public long getUnseenNotificationsCountByStudentId(@PathVariable Long studentId) {
        return studentNotificationService.getUnseenNotificationsCountByStudentId(studentId);
    }


}
