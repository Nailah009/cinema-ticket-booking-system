package com.example.bookingservice.consumer;

import com.example.bookingservice.config.RabbitConfig;
import com.example.bookingservice.event.PaymentResultEvent;
import com.example.bookingservice.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentResultConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentResultConsumer.class);

    private final BookingService bookingService;

    public PaymentResultConsumer(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @RabbitListener(queues = RabbitConfig.BOOKING_PAYMENT_SUCCESS_QUEUE)
    public void handlePaymentSuccess(PaymentResultEvent event) {
        log.info("""
============================================================
BOOKING CONSUMER - RECEIVE PAYMENT SUCCESS
============================================================
Queue         : {}
Booking ID    : {}
Customer      : {}
Payment Status: {}
Payment Method: {}
Amount        : {}
Seats         : {}
Reason        : {}
============================================================
""",
                RabbitConfig.BOOKING_PAYMENT_SUCCESS_QUEUE,
                event.getBookingId(),
                event.getCustomerName(),
                event.getPaymentStatus(),
                event.getPaymentMethod(),
                event.getAmount(),
                event.getSeats(),
                event.getReason());
        bookingService.updateFromPaymentResult(event);
    }

    @RabbitListener(queues = RabbitConfig.BOOKING_PAYMENT_FAILED_QUEUE)
    public void handlePaymentFailed(PaymentResultEvent event) {
        log.info("""
============================================================
BOOKING CONSUMER - RECEIVE PAYMENT FAILED
============================================================
Queue         : {}
Booking ID    : {}
Customer      : {}
Payment Status: {}
Payment Method: {}
Amount        : {}
Seats         : {}
Reason        : {}
============================================================
""",
                RabbitConfig.BOOKING_PAYMENT_FAILED_QUEUE,
                event.getBookingId(),
                event.getCustomerName(),
                event.getPaymentStatus(),
                event.getPaymentMethod(),
                event.getAmount(),
                event.getSeats(),
                event.getReason());
        bookingService.updateFromPaymentResult(event);
    }
}
