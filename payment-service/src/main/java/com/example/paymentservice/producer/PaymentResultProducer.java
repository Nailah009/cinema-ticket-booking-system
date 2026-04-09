package com.example.paymentservice.producer;

import com.example.paymentservice.config.RabbitConfig;
import com.example.paymentservice.event.PaymentResultEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentResultProducer {

    private static final Logger log = LoggerFactory.getLogger(PaymentResultProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public PaymentResultProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendSuccess(PaymentResultEvent event) {
        log.info("""
============================================================
PAYMENT PRODUCER - PUBLISH PAYMENT SUCCESS
============================================================
Exchange      : {}
Routing Key   : payment.success
Booking ID    : {}
Customer      : {}
Email         : {}
Amount        : {}
Seats         : {}
============================================================
""",
                RabbitConfig.EXCHANGE,
                event.getBookingId(),
                event.getCustomerName(),
                event.getEmail(),
                event.getAmount(),
                event.getSeats());
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "payment.success", event);
    }

    public void sendFailure(PaymentResultEvent event) {
        log.info("""
============================================================
PAYMENT PRODUCER - PUBLISH PAYMENT FAILED
============================================================
Exchange      : {}
Routing Key   : payment.failed
Booking ID    : {}
Customer      : {}
Email         : {}
Amount        : {}
Seats         : {}
Reason        : {}
============================================================
""",
                RabbitConfig.EXCHANGE,
                event.getBookingId(),
                event.getCustomerName(),
                event.getEmail(),
                event.getAmount(),
                event.getSeats(),
                event.getReason());
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "payment.failed", event);
    }
}
