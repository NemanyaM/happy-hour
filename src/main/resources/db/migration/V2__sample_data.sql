-- Sample Restaurant Data
INSERT INTO restaurants (name, address, latitude, longitude, timezone)
VALUES 
    ('Downtown Brewery', '123 Main Street, New York, NY', 40.7128, -74.0060, 'America/New_York'),
    ('Seaside Grill', '456 Ocean Drive, Miami, FL', 25.7617, -80.1918, 'America/New_York'),
    ('Mountain View Pub', '789 Alpine Road, Denver, CO', 39.7392, -104.9903, 'America/Denver'),
    ('Sunset Lounge', '101 Beachfront Ave, Los Angeles, CA', 34.0522, -118.2437, 'America/Los_Angeles'),
    ('Urban Taproom', '234 Downtown Blvd, Chicago, IL', 41.8781, -87.6298, 'America/Chicago');

-- Sample Restaurant Working Hours Data
INSERT INTO restaurant_working_hours (restaurant_id, day_of_week, open_time, close_time)
VALUES
    -- Downtown Brewery
    (1, 'MONDAY', '11:00:00', '23:00:00'),
    (1, 'TUESDAY', '11:00:00', '23:00:00'),
    (1, 'WEDNESDAY', '11:00:00', '23:00:00'),
    (1, 'THURSDAY', '11:00:00', '23:00:00'),
    (1, 'FRIDAY', '11:00:00', '01:00:00'),
    (1, 'SATURDAY', '12:00:00', '01:00:00'),
    (1, 'SUNDAY', '12:00:00', '22:00:00'),
    
    -- Seaside Grill
    (2, 'MONDAY', '12:00:00', '22:00:00'),
    (2, 'TUESDAY', '12:00:00', '22:00:00'),
    (2, 'WEDNESDAY', '12:00:00', '22:00:00'),
    (2, 'THURSDAY', '12:00:00', '22:00:00'),
    (2, 'FRIDAY', '12:00:00', '23:30:00'),
    (2, 'SATURDAY', '12:00:00', '23:30:00'),
    (2, 'SUNDAY', '12:00:00', '21:00:00'),
    
    -- Mountain View Pub
    (3, 'MONDAY', '16:00:00', '23:00:00'),
    (3, 'TUESDAY', '16:00:00', '23:00:00'),
    (3, 'WEDNESDAY', '16:00:00', '23:00:00'),
    (3, 'THURSDAY', '16:00:00', '23:00:00'),
    (3, 'FRIDAY', '16:00:00', '02:00:00'),
    (3, 'SATURDAY', '14:00:00', '02:00:00'),
    (3, 'SUNDAY', '14:00:00', '22:00:00'),
    
    -- Sunset Lounge
    (4, 'MONDAY', '17:00:00', '01:00:00'),
    (4, 'TUESDAY', '17:00:00', '01:00:00'),
    (4, 'WEDNESDAY', '17:00:00', '01:00:00'),
    (4, 'THURSDAY', '17:00:00', '01:00:00'),
    (4, 'FRIDAY', '17:00:00', '03:00:00'),
    (4, 'SATURDAY', '17:00:00', '03:00:00'),
    (4, 'SUNDAY', '17:00:00', '00:00:00'),
    
    -- Urban Taproom
    (5, 'MONDAY', '15:00:00', '00:00:00'),
    (5, 'TUESDAY', '15:00:00', '00:00:00'),
    (5, 'WEDNESDAY', '15:00:00', '00:00:00'),
    (5, 'THURSDAY', '15:00:00', '00:00:00'),
    (5, 'FRIDAY', '15:00:00', '02:00:00'),
    (5, 'SATURDAY', '12:00:00', '02:00:00'),
    (5, 'SUNDAY', '12:00:00', '23:00:00');

-- Sample Happy Hours Data
INSERT INTO happy_hours (name, description, restaurant_id, offer_type, offer_target, discount_percentage, is_two_for_one, valid_from, valid_until)
VALUES
    -- Downtown Brewery
    ('Weekday Special', 'Enjoy discounted craft beers Monday through Friday', 1, 'DISCOUNT', 'DRINKS', 30, false, '2025-01-01', '2025-12-31'),
    ('Weekend Deal', 'Two-for-one on selected appetizers', 1, 'SPECIAL', 'FOOD', null, true, '2025-01-01', '2025-12-31'),
    
    -- Seaside Grill
    ('Ocean Hour', '25% off all seafood dishes', 2, 'DISCOUNT', 'FOOD', 25, false, '2025-01-01', '2025-12-31'),
    ('Sunset Special', 'Half-price cocktails', 2, 'DISCOUNT', 'DRINKS', 50, false, '2025-01-01', '2025-12-31'),
    
    -- Mountain View Pub
    ('Mountain Mule Monday', '30% off Moscow Mules', 3, 'DISCOUNT', 'DRINKS', 30, false, '2025-01-01', '2025-12-31'),
    ('Taco Tuesday', '2-for-1 on all tacos', 3, 'SPECIAL', 'FOOD', null, true, '2025-01-01', '2025-12-31'),
    ('Whiskey Wednesday', '25% off premium whiskeys', 3, 'DISCOUNT', 'DRINKS', 25, false, '2025-01-01', '2025-12-31'),
    
    -- Sunset Lounge
    ('Early Bird Special', '40% off all menu items', 4, 'DISCOUNT', 'BOTH', 40, false, '2025-01-01', '2025-12-31'),
    ('Late Night Bites', '2-for-1 on all appetizers after 10pm', 4, 'SPECIAL', 'FOOD', null, true, '2025-01-01', '2025-12-31'),
    
    -- Urban Taproom
    ('Business Lunch', '20% off lunch menu items', 5, 'DISCOUNT', 'FOOD', 20, false, '2025-01-01', '2025-12-31'),
    ('Craft Beer Hour', 'Buy one get one free on local craft beers', 5, 'SPECIAL', 'DRINKS', null, true, '2025-01-01', '2025-12-31');

-- Sample Happy Hour Schedules
INSERT INTO happy_hour_schedules (happy_hour_id, day_of_week, start_time, end_time)
VALUES
    -- Downtown Brewery - Weekday Special
    (1, 'MONDAY', '16:00:00', '19:00:00'),
    (1, 'TUESDAY', '16:00:00', '19:00:00'),
    (1, 'WEDNESDAY', '16:00:00', '19:00:00'),
    (1, 'THURSDAY', '16:00:00', '19:00:00'),
    (1, 'FRIDAY', '16:00:00', '19:00:00'),
    
    -- Downtown Brewery - Weekend Deal
    (2, 'SATURDAY', '14:00:00', '17:00:00'),
    (2, 'SUNDAY', '14:00:00', '17:00:00'),
    
    -- Seaside Grill - Ocean Hour
    (3, 'MONDAY', '15:00:00', '18:00:00'),
    (3, 'TUESDAY', '15:00:00', '18:00:00'),
    (3, 'WEDNESDAY', '15:00:00', '18:00:00'),
    (3, 'THURSDAY', '15:00:00', '18:00:00'),
    
    -- Seaside Grill - Sunset Special
    (4, 'FRIDAY', '17:00:00', '20:00:00'),
    (4, 'SATURDAY', '17:00:00', '20:00:00'),
    (4, 'SUNDAY', '17:00:00', '20:00:00'),
    
    -- Mountain View Pub - Mountain Mule Monday
    (5, 'MONDAY', '16:00:00', '20:00:00'),
    
    -- Mountain View Pub - Taco Tuesday
    (6, 'TUESDAY', '16:00:00', '20:00:00'),
    
    -- Mountain View Pub - Whiskey Wednesday
    (7, 'WEDNESDAY', '16:00:00', '20:00:00'),
    
    -- Sunset Lounge - Early Bird Special
    (8, 'MONDAY', '17:00:00', '19:00:00'),
    (8, 'TUESDAY', '17:00:00', '19:00:00'),
    (8, 'WEDNESDAY', '17:00:00', '19:00:00'),
    (8, 'THURSDAY', '17:00:00', '19:00:00'),
    (8, 'FRIDAY', '17:00:00', '19:00:00'),
    (8, 'SATURDAY', '17:00:00', '19:00:00'),
    (8, 'SUNDAY', '17:00:00', '19:00:00'),
    
    -- Sunset Lounge - Late Night Bites
    (9, 'THURSDAY', '22:00:00', '00:00:00'),
    (9, 'FRIDAY', '22:00:00', '01:00:00'),
    (9, 'SATURDAY', '22:00:00', '01:00:00'),
    
    -- Urban Taproom - Business Lunch
    (10, 'MONDAY', '11:00:00', '14:00:00'),
    (10, 'TUESDAY', '11:00:00', '14:00:00'),
    (10, 'WEDNESDAY', '11:00:00', '14:00:00'),
    (10, 'THURSDAY', '11:00:00', '14:00:00'),
    (10, 'FRIDAY', '11:00:00', '14:00:00'),
    
    -- Urban Taproom - Craft Beer Hour
    (11, 'MONDAY', '17:00:00', '19:00:00'),
    (11, 'TUESDAY', '17:00:00', '19:00:00'),
    (11, 'WEDNESDAY', '17:00:00', '19:00:00'),
    (11, 'THURSDAY', '17:00:00', '19:00:00'),
    (11, 'FRIDAY', '17:00:00', '19:00:00'); 