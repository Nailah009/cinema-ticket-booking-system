package com.example.paymentservice.consumer;

import com.example.paymentservice.config.RabbitConfig;
import com.example.paymentservice.event.BookingCreatedEvent;
import com.example.paymentservice.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class BookingCreatedConsumer {

    private static final Logger log = LoggerFactory.getLogger(BookingCreatedConsumer.class);

    private final PaymentService paymentService;

    public BookingCreatedConsumer(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @RabbitListener(queues = RabbitConfig.BOOKING_CREATED_QUEUE)
    public void handleBookingCreated(BookingCreatedEvent event) {
        log.info("""
============================================================
PAYMENT CONSUMER - RECEIVE BOOKING CREATED
============================================================
Queue         : {}
Booking ID    : {}
Customer      : {}
Email         : {}
Movie ID      : {}
Schedule ID   : {}
Seats         : {}
Total         : {}
Payment Method: {}
============================================================
""",
                RabbitConfig.BOOKING_CREATED_QUEUE,
                event.getBookingId(),
                event.getCustomerName(),
                event.getEmail(),
                event.getMovieId(),
                event.getScheduleId(),
                event.getSeats(),
                event.getTotalPrice(),
                event.getPaymentMethod());
        paymentService.processBookingPayment(event);
    }
}
