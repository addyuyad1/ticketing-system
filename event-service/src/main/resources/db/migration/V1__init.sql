CREATE TABLE events (
    id UUID PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    venue VARCHAR(150) NOT NULL,
    starts_at TIMESTAMP WITH TIME ZONE NOT NULL,
    total_seats INTEGER NOT NULL,
    available_seats INTEGER NOT NULL,
    version BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE seats (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(id),
    seat_number VARCHAR(30) NOT NULL,
    booked BOOLEAN NOT NULL,
    booking_id UUID,
    booked_by_user_id UUID,
    booked_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_seats_event_seat_number UNIQUE (event_id, seat_number)
);

CREATE INDEX idx_seats_event_id ON seats (event_id);
CREATE INDEX idx_seats_event_booked ON seats (event_id, booked);
