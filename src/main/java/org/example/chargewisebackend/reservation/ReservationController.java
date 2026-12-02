package org.example.chargewisebackend.reservation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.example.chargewisebackend.charger.Charger;
import org.example.chargewisebackend.charger.ChargerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationRepository reservations;
    private final ChargerRepository chargers;

    public ReservationController(ReservationRepository reservations, ChargerRepository chargers) {
        this.reservations = reservations;
        this.chargers = chargers;
    }

    @GetMapping
    public List<Reservation> list() { return reservations.findAllByOrderByStartAtAsc(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Reservation create(@Valid @RequestBody CreateReservation request) {
        Instant start = request.startAt();
        Instant end = request.endAt();
        long hours = Duration.between(start, end).toHours();
        if (!end.isAfter(start) || hours < 1 || hours > 6 || Duration.between(start, end).toMinutes() != hours * 60 || start.atZone(java.time.ZoneOffset.UTC).getMinute() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reservation must start on a full UTC hour and last 1 to 6 full hours.");
        }
        Charger charger = chargers.findById(request.chargerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Charger not found."));
        if (reservations.hasOverlap(charger.getId(), start, end)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This charger is already reserved for part of that time.");
        }
        return reservations.save(new Reservation(charger, request.userName().trim(), start, end));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void cancel(@PathVariable Long id) {
        Reservation reservation = reservations.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found."));
        reservation.cancel();
    }

    public record CreateReservation(@NotNull Long chargerId, @NotBlank String userName,
                                    @NotNull Instant startAt, @NotNull Instant endAt) {}
}
