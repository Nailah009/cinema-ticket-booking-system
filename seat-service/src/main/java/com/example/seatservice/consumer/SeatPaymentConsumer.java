package com.example.seatservice.consumer;

import com.example.seatservice.config.RabbitConfig;
import com.example.seatservice.event.PaymentResultEvent;
import com.example.seatservice.service.SeatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SeatPaymentConsumer {

    private static final Logger log = LoggerFactory.getLogger(SeatPaymentConsumer.class);

    private final SeatService seatService;

    public SeatPaymentConsumer(SeatService seatService) {
        this.seatService = seatService;
    }

    @RabbitListener(queues = RabbitConfig.PAYMENT_SUCCESS_QUEUE)
    public void handlePaymentSuccess(PaymentResultEvent event) {
        log.info("""
============================================================
SEAT CONSUMER - RECEIVE PAYMENT SUCCESS
============================================================
Queue         : {}
Booking ID    : {}
Customer      : {}
Schedule ID   : {}
Seats         : {}
Payment Status: {}
============================================================
""",
                RabbitConfig.PAYMENT_SUCCESS_QUEUE,
                event.getBookingId(),
                event.getCustomerName(),
                event.getScheduleId(),
                event.getSeats(),
                event.getPaymentStatus());
        seatService.confirmSeats(event);
    }

    @RabbitListener(queues = RabbitConfig.PAYMENT_FAILED_QUEUE)
    public void handlePaymentFailed(PaymentResultEvent event) {
        log.info("""
============================================================
SEAT CONSUMER - RECEIVE PAYMENT FAILED
============================================================
Queue         : {}
Booking ID    : {}
Customer      : {}
Schedule ID   : {}
Seats         : {}
Payment Status: {}
Reason        : {}
============================================================
""",
                RabbitConfig.PAYMENT_FAILED_QUEUE,
                event.getBookingId(),
                event.getCustomerName(),
                event.getScheduleId(),
                event.getSeats(),
                event.getPaymentStatus(),
                event.getReason());
        seatService.releaseSeats(event);
    }
}
