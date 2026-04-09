package com.example.paymentservice.service;

import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.entity.PaymentStatus;
import com.example.paymentservice.event.BookingCreatedEvent;
import com.example.paymentservice.event.PaymentResultEvent;
import com.example.paymentservice.producer.PaymentResultProducer;
import com.example.paymentservice.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final PaymentResultProducer paymentResultProducer;

    public PaymentService(PaymentRepository paymentRepository, PaymentResultProducer paymentResultProducer) {
        this.paymentRepository = paymentRepository;
        this.paymentResultProducer = paymentResultProducer;
    }

    public void processBookingPayment(BookingCreatedEvent event) {
        log.info("""
============================================================
PAYMENT SERVICE - START PROCESS PAYMENT
============================================================
Booking ID    : {}
Customer      : {}
Email         : {}
Amount        : {}
Payment Method: {}
Seats         : {}
============================================================
""",
                event.getBookingId(),
                event.getCustomerName(),
                event.getEmail(),
                event.getTotalPrice(),
                event.getPaymentMethod(),
                event.getSeats());

        Payment payment = new Payment();
        payment.setId(UUID.randomUUID().toString());
        payment.setBookingId(event.getBookingId());
        payment.setAmount(event.getTotalPrice());
        payment.setPaymentMethod(event.getPaymentMethod());
        payment.setCreatedAt(LocalDateTime.now());

        boolean success = !"FAIL".equalsIgnoreCase(event.getPaymentMethod());

        if (success) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setReason("Payment completed");
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setReason("Payment was simulated as FAILED because paymentMethod=FAIL");
        }

        paymentRepository.save(payment);

        log.info("""
============================================================
PAYMENT SERVICE - PAYMENT SAVED
============================================================
Payment ID    : {}
Booking ID    : {}
Customer      : {}
Method        : {}
Amount        : {}
Status        : {}
Reason        : {}
Created At    : {}
============================================================
""",
                payment.getId(),
                payment.getBookingId(),
                event.getCustomerName(),
                payment.getPaymentMethod(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getReason(),
                payment.getCreatedAt());

        PaymentResultEvent resultEvent = new PaymentResultEvent();
        resultEvent.setBookingId(event.getBookingId());
        resultEvent.setScheduleId(event.getScheduleId());
        resultEvent.setSeats(event.getSeats());
        resultEvent.setAmount(event.getTotalPrice());
        resultEvent.setPaymentMethod(event.getPaymentMethod());
        resultEvent.setEmail(event.getEmail());
        resultEvent.setCustomerName(event.getCustomerName());
        resultEvent.setPaymentStatus(payment.getStatus().name());
        resultEvent.setReason(payment.getReason());

        if (success) {
            paymentResultProducer.sendSuccess(resultEvent);
        } else {
            paymentResultProducer.sendFailure(resultEvent);
        }

        log.info("""
============================================================
PAYMENT SERVICE - RESULT PUBLISHED
============================================================
Booking ID    : {}
Customer      : {}
Routing Key   : payment.{}
Payment Status: {}
Recipient     : {}
============================================================
""",
                event.getBookingId(),
                event.getCustomerName(),
                success ? "success" : "failed",
                payment.getStatus(),
                event.getEmail());
    }

    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    public List<Payment> findByBookingId(String bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }
}
