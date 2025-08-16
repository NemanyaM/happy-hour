-- Create restaurants table
CREATE TABLE restaurants (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(500) NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    timezone VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create restaurant_working_hours table
CREATE TABLE restaurant_working_hours (
    restaurant_id BIGINT NOT NULL,
    day_of_week VARCHAR(20) NOT NULL,
    open_time TIME NOT NULL,
    close_time TIME NOT NULL,
    CONSTRAINT pk_restaurant_working_hours PRIMARY KEY (restaurant_id, day_of_week),
    CONSTRAINT fk_restaurant_working_hours_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (id) ON DELETE CASCADE
);

-- Create happy_hours table
CREATE TABLE happy_hours (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    restaurant_id BIGINT NOT NULL,
    offer_type VARCHAR(50) NOT NULL,
    offer_target VARCHAR(50) NOT NULL,
    discount_percentage INTEGER,
    is_two_for_one BOOLEAN NOT NULL DEFAULT FALSE,
    valid_from DATE NOT NULL,
    valid_until DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_happy_hours_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (id) ON DELETE CASCADE,
    CONSTRAINT check_discount_percentage CHECK (discount_percentage IS NULL OR (discount_percentage >= 1 AND discount_percentage <= 100))
);

-- Create happy_hour_schedules table
CREATE TABLE happy_hour_schedules (
    happy_hour_id BIGINT NOT NULL,
    day_of_week VARCHAR(20) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    CONSTRAINT pk_happy_hour_schedules PRIMARY KEY (happy_hour_id, day_of_week, start_time),
    CONSTRAINT fk_happy_hour_schedules_happy_hour FOREIGN KEY (happy_hour_id) REFERENCES happy_hours (id) ON DELETE CASCADE
);

-- Create indices for performance
CREATE INDEX idx_restaurants_coordinates ON restaurants (latitude, longitude);
CREATE INDEX idx_happy_hours_restaurant_id ON happy_hours (restaurant_id);
CREATE INDEX idx_happy_hours_offer_type_target ON happy_hours (offer_type, offer_target);
CREATE INDEX idx_happy_hours_valid_dates ON happy_hours (valid_from, valid_until);
CREATE INDEX idx_happy_hour_schedules_day_time ON happy_hour_schedules (day_of_week, start_time, end_time); 