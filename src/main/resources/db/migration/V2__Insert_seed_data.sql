-- V2__Insert_seed_data.sql

-- Insert venues
INSERT INTO venues (name, city, address) VALUES
('PVR Cinemas Phoenix', 'Mumbai', 'Phoenix Market City, Kurla West, Mumbai'),
('INOX Megaplex', 'Delhi', 'Rajouri Garden, New Delhi'),
('Cinepolis Fun Republic', 'Bangalore', 'Anand Rao Circle, Bangalore');

-- Insert screens
INSERT INTO screens (venue_id, name, type, capacity) VALUES
(1, 'Screen 1', 'IMAX', 200),
(1, 'Screen 2', 'Standard', 150),
(2, 'Screen 1', '4DX', 180),
(3, 'Screen 1', 'Standard', 160);

-- Insert sample seats for Screen 1 (simplified - rows A to E, seats 1 to 10)
INSERT INTO seats (screen_id, row_label, seat_number, seat_type)
SELECT 1, row_label, seat_number, 
    CASE 
        WHEN row_label IN ('A', 'B') THEN 'REGULAR'
        WHEN row_label IN ('C', 'D') THEN 'PREMIUM'
        ELSE 'VIP'
    END
FROM (
    SELECT chr(65 + row_num) as row_label, seat_num as seat_number
    FROM generate_series(0, 4) as row_num,
         generate_series(1, 10) as seat_num
) as seat_data;

-- Insert events
INSERT INTO events (title, description, type, language, genre, duration_mins) VALUES
('Avengers: Endgame', 'The epic conclusion to the Infinity Saga', 'MOVIE', 'English', 'Action', 181),
('Coldplay Concert', 'Live music concert by Coldplay', 'CONCERT', 'English', 'Music', 120),
('IPL Final 2024', 'Cricket match - IPL Final', 'SPORTS', 'Hindi', 'Sports', 240);

-- Insert shows (for next 3 days)
INSERT INTO shows (event_id, screen_id, start_time, end_time, base_price, status) VALUES
(1, 1, CURRENT_TIMESTAMP + INTERVAL '1 day' + INTERVAL '10 hours', CURRENT_TIMESTAMP + INTERVAL '1 day' + INTERVAL '13 hours', 300.00, 'SCHEDULED'),
(1, 1, CURRENT_TIMESTAMP + INTERVAL '1 day' + INTERVAL '15 hours', CURRENT_TIMESTAMP + INTERVAL '1 day' + INTERVAL '18 hours', 350.00, 'SCHEDULED'),
(1, 2, CURRENT_TIMESTAMP + INTERVAL '2 days' + INTERVAL '11 hours', CURRENT_TIMESTAMP + INTERVAL '2 days' + INTERVAL '14 hours', 250.00, 'SCHEDULED');

-- Insert show seats for the first show
INSERT INTO show_seats (show_id, seat_id, status, price)
SELECT 1, s.id, 'AVAILABLE',
    CASE 
        WHEN s.seat_type = 'REGULAR' THEN 300.00
        WHEN s.seat_type = 'PREMIUM' THEN 450.00
        WHEN s.seat_type = 'VIP' THEN 600.00
        ELSE 750.00
    END
FROM seats s
WHERE s.screen_id = 1;
