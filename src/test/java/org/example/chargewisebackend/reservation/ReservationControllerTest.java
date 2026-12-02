package org.example.chargewisebackend.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import org.example.chargewisebackend.charger.Charger;
import org.example.chargewisebackend.charger.ChargerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ReservationControllerTest {
    private static final Long CHARGER_ID = 7L;
    private static final Instant START = Instant.parse("2030-06-15T10:00:00Z");

    @Mock private ReservationRepository reservations;
    @Mock private ChargerRepository chargers;
    @InjectMocks private ReservationController controller;

    private Charger charger;

    @BeforeEach
    void setUp() {
        charger = new Charger("ESB Energy — Russell Square (Taxi only)", "Russell Square, London", "Not listed", 50);
        ReflectionTestUtils.setField(charger, "id", CHARGER_ID);
        lenient().when(chargers.findById(CHARGER_ID)).thenReturn(Optional.of(charger));
    }

    @Test
    void createsReservationAndTrimsUserName() {
        var request = new ReservationController.CreateReservation(CHARGER_ID, "  Jamie Doe  ", START, START.plusSeconds(2 * 60 * 60));
        when(reservations.hasOverlap(CHARGER_ID, request.startAt(), request.endAt())).thenReturn(false);
        when(reservations.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reservation result = controller.create(request);

        assertEquals("Jamie Doe", result.getUserName());
        assertEquals(CHARGER_ID, result.getCharger().getId());
        assertEquals(START, result.getStartAt());
        assertEquals(START.plusSeconds(2 * 60 * 60), result.getEndAt());
    }

    @Test
    void acceptsMaximumSixHourReservation() {
        var request = new ReservationController.CreateReservation(CHARGER_ID, "Jamie", START, START.plusSeconds(6 * 60 * 60));
        when(reservations.hasOverlap(CHARGER_ID, request.startAt(), request.endAt())).thenReturn(false);
        when(reservations.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reservation result = controller.create(request);

        assertEquals(START.plusSeconds(6 * 60 * 60), result.getEndAt());
    }

    @Test
    void rejectsReservationLongerThanSixHours() {
        var request = new ReservationController.CreateReservation(CHARGER_ID, "Jamie", START, START.plusSeconds(7 * 60 * 60));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> controller.create(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(chargers, never()).findById(any());
    }

    @Test
    void rejectsFractionalDurationAndNonHourlyStart() {
        var fractional = new ReservationController.CreateReservation(CHARGER_ID, "Jamie", START, START.plusSeconds(90 * 60));
        var offHour = new ReservationController.CreateReservation(CHARGER_ID, "Jamie", START.plusSeconds(30 * 60), START.plusSeconds(90 * 60));

        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class, () -> controller.create(fractional)).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class, () -> controller.create(offHour)).getStatusCode());
        verify(reservations, never()).save(any());
    }

    @Test
    void rejectsAnOverlappingReservation() {
        var request = new ReservationController.CreateReservation(CHARGER_ID, "Jamie", START, START.plusSeconds(60 * 60));
        when(reservations.hasOverlap(CHARGER_ID, request.startAt(), request.endAt())).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> controller.create(request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(reservations, never()).save(any());
    }

    @Test
    void marksReservationCancelled() {
        Reservation reservation = new Reservation(charger, "Jamie", START, START.plusSeconds(60 * 60));
        when(reservations.findById(23L)).thenReturn(Optional.of(reservation));

        controller.cancel(23L);

        assertTrue(reservation.isCancelled());
    }

    @Test
    void cancellationOfUnknownReservationReturnsNotFound() {
        when(reservations.findById(404L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> controller.cancel(404L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
