package com.app.booking.modules.event.domain.model;

import com.app.booking.modules.event.domain.exception.EventError;
import com.app.booking.modules.event.domain.exception.NegativeException;
import com.app.booking.modules.event.domain.exception.NullException;
import com.app.booking.modules.event.domain.valueObject.EventId;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Event {
    private final EventId id;

    private final UUID providerId;
    private final Instant createdAt;
    private final Clock clock;
    private String venue;
    private String name;
    private BigDecimal price;
    private Instant startsAt;
    private Instant updatedAt;

    // constructor
    private Event(
            EventId id,
            UUID providerId,
            String name,
            String venue,
            BigDecimal price,
            Instant startsAt,
            Instant createdAt,
            Instant updatedAt,
            Clock clock
    ) {
        this.id = Objects.requireNonNull(id, "Event id cannot be null");
        this.providerId = Objects.requireNonNull(providerId, "Provider id cannot be null");
        this.name = requireNotBlank(name, EventError.NULL_OR_BLANK_NAME);
        this.venue = requireNotBlank(venue, EventError.NULL_OR_BLANK_REVENUE);
        this.price = validatePrice(price);
        this.startsAt = Objects.requireNonNull(startsAt, "Event must have starts time");
        this.createdAt = Objects.requireNonNull(createdAt, "Created at cannot be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "UpdatedAt cannot be null");

        this.clock = Objects.requireNonNull(clock);
    }

    public static Event create(
            UUID providerId,
            String name,
            String venue,
            BigDecimal price,
            Instant startsAt,
            Clock clock
    ) {
        Objects.requireNonNull(clock, "Clock cannot be null");

        Instant now = Instant.now(clock);
        return new Event(
                EventId.generate(),
                providerId,
                name,
                venue,
                price,
                startsAt,
                now,
                now,
                clock
        );
    }


    public static Event reconstitute(
            EventId id,
            UUID providerId,
            String name,
            String venue,
            BigDecimal price,
            Instant startsAt,
            Instant createdAt,
            Instant updatedAt,
            Clock clock
    ) {
        return new Event(id, providerId, name, venue, price, startsAt, createdAt, updatedAt, clock);
    }

    // helpers

    private static String requireNotBlank(String value, EventError error) {
        if (value == null || value.isBlank()) {
            throw new NullException(error);
        }
        return value.trim();
    }

    private static BigDecimal validatePrice(BigDecimal price) {
        if (price == null) {
            throw new NullException(EventError.NULL_PRICE);
        }

        if (price.signum() < 0) {
            throw new NegativeException();
        }

        return price.setScale(2, RoundingMode.UNNECESSARY);
    }

    public EventId getId() {
        return id;
    }

    public UUID getProviderId() {
        return providerId;
    }

    public String getName() {
        return name;
    }

    public String getVenue() {
        return venue;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Instant getStartsAt() {
        return startsAt;
    }


    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    // setters

    public void rename(String name) {
        this.name = requireNotBlank(name, EventError.NULL_OR_BLANK_NAME);
        updateAt();
    }

    public void reSchedule(Instant startsAt) {
        if (startsAt == null) {
            throw new NullException(EventError.NULL_STARTS_AT);
        }

        this.startsAt = startsAt;
        updateAt();
    }
    // helper

    public void changePrice(BigDecimal price) {
        this.price = validatePrice(price);
        updateAt();
    }

    public void changeVenue(String venue) {
        this.venue = requireNotBlank(venue, EventError.NULL_OR_BLANK_REVENUE);

        updateAt();
    }

    private void updateAt() {
        this.updatedAt = Instant.now(clock);
    }
}
