package com.example.seatservice.service;

import com.example.seatservice.dto.LockSeatRequest;
import com.example.seatservice.dto.SeatLockResponse;
import com.example.seatservice.entity.Seat;
import com.example.seatservice.entity.SeatStatus;
import com.example.seatservice.event.PaymentResultEvent;
import com.example.seatservice.repository.SeatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SeatService {

    private static final Logger log = LoggerFactory.getLogger(SeatService.class);

    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    public List<Seat> getSeatsBySchedule(String scheduleId) {
        return seatRepository.findByScheduleIdOrderBySeatNumberAsc(scheduleId);
    }

    @Transactional
    public SeatLockResponse lockSeats(LockSeatRequest request) {
        log.info("""
============================================================
SEAT SERVICE - START LOCK SEATS
============================================================
Booking ID    : {}
Schedule ID   : {}
Requested Seat: {}
============================================================
""",
                request.getBookingId(),
                request.getScheduleId(),
                request.getSeats());

        for (String seatNumber : request.getSeats()) {
            Seat seat = seatRepository.findByScheduleIdAndSeatNumber(request.getScheduleId(), seatNumber)
                    .orElseThrow(() -> new IllegalArgumentException("Seat not found: " + seatNumber));

            log.info("""
------------------------------------------------------------
SEAT SERVICE - CHECK SEAT
------------------------------------------------------------
Schedule ID   : {}
Seat Number   : {}
Current Status: {}
Current Book. : {}
------------------------------------------------------------
""",
                    request.getScheduleId(),
                    seatNumber,
                    seat.getStatus(),
                    seat.getBookingId());

            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                log.error("""
============================================================
SEAT SERVICE - SEAT NOT AVAILABLE
============================================================
Schedule ID   : {}
Seat Number   : {}
Current Status: {}
============================================================
""",
                        request.getScheduleId(),
                        seatNumber,
                        seat.getStatus());
                throw new IllegalStateException("Seat is not available: " + seatNumber);
            }

            seat.setStatus(SeatStatus.LOCKED);
            seat.setBookingId(request.getBookingId());
            seatRepository.save(seat);

            log.info("""
------------------------------------------------------------
SEAT SERVICE - SEAT LOCKED
------------------------------------------------------------
Booking ID    : {}
Seat Number   : {}
New Status    : {}
------------------------------------------------------------
""",
                    request.getBookingId(),
                    seatNumber,
                    seat.getStatus());
        }

        return new SeatLockResponse(request.getBookingId(), request.getScheduleId(), request.getSeats(), "LOCKED");
    }

    @Transactional
    public void confirmSeats(PaymentResultEvent event) {
        log.info("""
============================================================
SEAT SERVICE - CONFIRM SEATS AFTER PAYMENT SUCCESS
============================================================
Booking ID    : {}
Customer      : {}
Schedule ID   : {}
Seats         : {}
============================================================
""",
                event.getBookingId(),
                event.getCustomerName(),
                event.getScheduleId(),
                event.getSeats());

        for (String seatNumber : event.getSeats()) {
            Seat seat = seatRepository.findByScheduleIdAndSeatNumber(event.getScheduleId(), seatNumber)
                    .orElseThrow(() -> new IllegalArgumentException("Seat not found: " + seatNumber));

            if (event.getBookingId().equals(seat.getBookingId())) {
                SeatStatus oldStatus = seat.getStatus();
                seat.setStatus(SeatStatus.BOOKED);
                seatRepository.save(seat);
                log.info("""
------------------------------------------------------------
SEAT SERVICE - SEAT CONFIRMED
------------------------------------------------------------
Booking ID    : {}
Seat Number   : {}
Old Status    : {}
New Status    : {}
------------------------------------------------------------
""",
                        event.getBookingId(),
                        seatNumber,
                        oldStatus,
                        seat.getStatus());
            }
        }
    }

    @Transactional
    public void releaseSeats(PaymentResultEvent event) {
        List<Seat> seats = seatRepository.findByBookingId(event.getBookingId());
        log.info("""
============================================================
SEAT SERVICE - RELEASE LOCKED SEATS
============================================================
Booking ID    : {}
Seat Count    : {}
Reason        : {}
============================================================
""",
                event.getBookingId(),
                seats.size(),
                event.getReason());

        for (Seat seat : seats) {
            SeatStatus oldStatus = seat.getStatus();
            String seatNumber = seat.getSeatNumber();
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setBookingId(null);
            seatRepository.save(seat);
            log.info("""
------------------------------------------------------------
SEAT SERVICE - SEAT RELEASED
------------------------------------------------------------
Seat Number   : {}
Old Status    : {}
New Status    : {}
Booking Clear : true
------------------------------------------------------------
""",
                    seatNumber,
                    oldStatus,
                    seat.getStatus());
        }
    }
}
