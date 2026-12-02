package org.example.chargewisebackend.reservation;

import org.example.chargewisebackend.charger.Charger;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "charger_id", nullable = false)
    private Charger charger;
    private String userName;
    private Instant startAt;
    private Instant endAt;
    private boolean cancelled;

    protected Reservation() {}

    public Reservation(Charger charger, String userName, Instant startAt, Instant endAt) {
        this.charger = charger;
        this.userName = userName;
        this.startAt = startAt;
        this.endAt = endAt;
    }

    public Long getId() { return id; }
    public Charger getCharger() { return charger; }
    public String getUserName() { return userName; }
    public Instant getStartAt() { return startAt; }
    public Instant getEndAt() { return endAt; }
    public boolean isCancelled() { return cancelled; }
    public void cancel() { this.cancelled = true; }
}
