package com.example.bookingservice.producer;

import com.example.bookingservice.config.RabbitConfig;
import com.example.bookingservice.event.BookingCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class BookingEventProducer {

    private static final Logger log = LoggerFactory.getLogger(BookingEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public BookingEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendBookingCreated(BookingCreatedEvent event) {
        log.info("""
============================================================
BOOKING PRODUCER - PUBLISH EVENT
============================================================
Exchange      : {}
Routing Key   : booking.created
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
                RabbitConfig.EXCHANGE,
                event.getBookingId(),
                event.getCustomerName(),
                event.getEmail(),
                event.getMovieId(),
                event.getScheduleId(),
                event.getSeats(),
                event.getTotalPrice(),
                event.getPaymentMethod());

        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "booking.created", event);
    }
}
