package com.example.notificationservice.service;

import com.example.notificationservice.entity.NotificationLog;
import com.example.notificationservice.event.PaymentResultEvent;
import com.example.notificationservice.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void savePaymentNotification(PaymentResultEvent event) {
        NotificationLog notification = new NotificationLog();
        notification.setId(UUID.randomUUID().toString());
        notification.setBookingId(event.getBookingId());
        notification.setRecipient(event.getEmail());
        notification.setCreatedAt(LocalDateTime.now());

        if ("SUCCESS".equalsIgnoreCase(event.getPaymentStatus())) {
            notification.setType("E_TICKET");
            notification.setStatus("SENT");
            notification.setMessage("Hi " + event.getCustomerName() + ", booking " + event.getBookingId()
                    + " berhasil dibayar. E-ticket sudah dikirim.");
        } else {
            notification.setType("PAYMENT_FAILED");
            notification.setStatus("SENT");
            notification.setMessage("Hi " + event.getCustomerName() + ", pembayaran booking " + event.getBookingId()
                    + " gagal. Reason: " + event.getReason());
        }

        notificationRepository.save(notification);

        log.info("""
============================================================
NOTIFICATION SERVICE - NOTIFICATION SAVED
============================================================
Notification ID: {}
Booking ID     : {}
Recipient      : {}
Type           : {}
Status         : {}
Message        : {}
Created At     : {}
============================================================
""",
                notification.getId(),
                notification.getBookingId(),
                notification.getRecipient(),
                notification.getType(),
                notification.getStatus(),
                notification.getMessage(),
                notification.getCreatedAt());
    }

    public List<NotificationLog> findAll() {
        return notificationRepository.findAll();
    }

    public List<NotificationLog> findByBookingId(String bookingId) {
        return notificationRepository.findByBookingId(bookingId);
    }
}
