package org.kreyzon.stripe.service;

import org.kreyzon.stripe.entity.StudentNotification;
import org.kreyzon.stripe.repository.StudentNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentNotificationService {
    @Autowired
    private StudentNotificationRepository studentNotificationRepository;

    public List<StudentNotification> getAllNotifications() {
        return studentNotificationRepository.findAll();
    }

    public Optional<StudentNotification> getNotificationById(Long id) {
        return studentNotificationRepository.findById(id);
    }

    public StudentNotification markNotificationAsSeen(Long id) {
        Optional<StudentNotification> optionalNotification = studentNotificationRepository.findById(id);
        if (optionalNotification.isPresent()) {
            StudentNotification notification = optionalNotification.get();
            notification.setSeen(true);
            return studentNotificationRepository.save(notification);
        } else {
            throw new RuntimeException("Notification not found with id " + id);
        }
    }

    public void markAllAsSeen() {
        List<StudentNotification> notifications = studentNotificationRepository.findAll();
        for (StudentNotification notification : notifications) {
            if (!notification.isSeen()) {
                notification.setSeen(true);
            }
        }
        studentNotificationRepository.saveAll(notifications);
    }

    public long getUnseenNotificationsCount() {
        return studentNotificationRepository.countBySeenFalse();
    }

    public List<StudentNotification> getUnseenNotifications() {
        return studentNotificationRepository.findBySeenFalse();
    }

    public List<StudentNotification> getNotificationsByStudentId(Long studentId) {
        return studentNotificationRepository.findByStudentId(studentId);
    }

    public void markAllAsSeenByStudentId(Long studentId) {
        List<StudentNotification> notifications = studentNotificationRepository.findByStudentIdAndSeenFalse(studentId);
        for (StudentNotification notification : notifications) {
            notification.setSeen(true);
        }
        studentNotificationRepository.saveAll(notifications);
    }

    public List<StudentNotification> getUnseenNotificationsByStudentId(Long studentId) {
        return studentNotificationRepository.findByStudentIdAndSeenFalse(studentId);
    }

    public long getUnseenNotificationsCountByStudentId(Long studentId) {
        return studentNotificationRepository.countByStudentIdAndSeenFalse(studentId);
    }


}