-- Owns the starter projects. "!" is not a valid password hash, so nobody can log in as this account.
INSERT INTO users (email, password_hash, display_name) VALUES ('starter-projects@electra.invalid', '!', 'Electra');

INSERT INTO part_types (name, category, description) VALUES
    ('Robot car chassis',       'Mechanical', 'Base plate and wheels for a small robot'),
    ('Keypad 4x4',              'Modules',    '16 keys for typing codes'),
    ('DS3231 clock module',     'Modules',    'Keeps the time when the power is off'),
    ('Sound sensor',            'Sensors',    'Reacts to noise'),
    ('Load cell with HX711',    'Sensors',    'Measures weight'),
    ('USB to serial adapter',   'Modules',    'Loads code onto boards without a USB port');

-- Descriptions say what a project is for in everyday words, because the AI search compares meanings.
INSERT INTO projects (owner_id, title, description)
SELECT (SELECT id FROM users WHERE email = 'starter-projects@electra.invalid'), p.title, p.description
FROM (VALUES
    ('Blinking LED', 'The classic first project. A light turns on and off, and you learn how to load code onto a board.'),
    ('Traffic light', 'Red, yellow and green lights that change in order like a real junction. A good second project for beginners and children.'),
    ('Automatic night light', 'A small lamp that turns itself on when the room gets dark and off again in daylight. Needs no programming.'),
    ('Room thermometer', 'Shows the temperature and humidity of a room on a small screen, so you can see if it is too hot, cold or damp.'),
    ('Automatic plant watering system', 'Checks how dry the soil is and pumps water when your plants need it. Keeps houseplants alive while you are away or forget.'),
    ('Thirsty plant alarm', 'Beeps and lights up when the soil in a flowerpot is too dry, to remind you to water it yourself.'),
    ('Parking distance helper', 'Beeps faster and changes lights as a car gets closer to the garage wall, so you know when to stop.'),
    ('Obstacle avoiding robot car', 'A small robot that drives by itself, looks around for walls and furniture, and steers away from them.'),
    ('Bluetooth remote control car', 'A toy car you drive from your phone.'),
    ('Line following robot', 'A robot that follows a black line on the floor, like a tiny train. Popular in school competitions.'),
    ('Motion alarm', 'Sounds an alarm when somebody walks into the room. A simple way to protect a room or catch whoever takes your snacks.'),
    ('RFID door lock', 'Opens a small lock when you hold the right card or tag against it, and refuses all other cards.'),
    ('Keypad safe', 'A box that opens only when you type the secret code. Good for keeping small valuables away from others.'),
    ('Wi-Fi weather station', 'Measures temperature, humidity and air pressure, shows them on a screen and shares them over Wi-Fi.'),
    ('Check the room temperature from your phone', 'Puts the temperature and humidity of a room on a web page that you can open on your phone.'),
    ('Motion activated security camera', 'Takes a picture when something moves, to see who is at the door or which animal visits the garden.'),
    ('Mood lamp', 'A colourful light strip for the desk or bedroom. Turn a knob to change the colour and relax.'),
    ('Music reactive lights', 'Lights that jump and change colour with the beat of the music. Good for parties.'),
    ('Electronic dice', 'Press a button to roll. Seven lights show a random number like a real dice, for board games.'),
    ('Reaction time game', 'A two-player game: wait for the light, then be the first to press your button.'),
    ('Mini piano', 'Eight buttons that each play a note, so you can play simple tunes. A first musical instrument.'),
    ('Digital alarm clock', 'Shows the time on a screen, wakes you up in the morning and keeps the right time after a power cut.'),
    ('Step counter', 'A small wearable that counts your steps while you walk or run and shows them on a screen.'),
    ('Smoke and gas warning', 'Sounds a buzzer when it notices smoke or cooking gas. For learning only: it does not replace a certified alarm.'),
    ('Touch-free bin', 'The lid opens when you hold your hand above the bin, so you never touch it with dirty hands.'),
    ('Light following sunflower', 'A paper flower that turns towards the brightest light, like a solar panel following the sun.'),
    ('Robot arm', 'A small arm that you move with four knobs to pick things up and put them down.'),
    ('Kitchen scale', 'Weighs small things such as ingredients or parcels and shows the weight on a screen.'),
    ('Automatic pet feeder', 'Gives your cat, dog or fish a portion of food at set times each day, even when you are not at home.'),
    ('Lamp you switch from your phone', 'Turns a battery-powered lamp on and off over Wi-Fi. Only for low voltage, never for mains electricity.')
) AS p (title, description);

-- Breadboards and jumper wires are left out: nearly every project needs some.
-- A wrong title or part name gives NULL, which the table refuses, so mistakes stop the migration.
INSERT INTO project_parts (project_id, part_type_id, quantity)
SELECT (SELECT id FROM projects WHERE title = n.title), (SELECT id FROM part_types WHERE name = n.part), n.quantity
FROM (VALUES
    ('Blinking LED', 'Arduino Uno', 1),
    ('Blinking LED', 'LED', 1),
    ('Blinking LED', 'Resistor 220 ohm', 1),

    ('Traffic light', 'Arduino Uno', 1),
    ('Traffic light', 'LED', 3),
    ('Traffic light', 'Resistor 220 ohm', 3),

    ('Automatic night light', 'Photoresistor', 1),
    ('Automatic night light', 'BC547 transistor', 1),
    ('Automatic night light', 'LED', 1),
    ('Automatic night light', 'Resistor 1k ohm', 1),
    ('Automatic night light', 'Resistor 10k ohm', 1),
    ('Automatic night light', '9V battery', 1),

    ('Room thermometer', 'Arduino Uno', 1),
    ('Room thermometer', 'DHT11 sensor', 1),
    ('Room thermometer', 'LCD 16x2 display', 1),
    ('Room thermometer', 'Potentiometer 10k ohm', 1),
    ('Room thermometer', 'Resistor 220 ohm', 1),

    ('Automatic plant watering system', 'Arduino Uno', 1),
    ('Automatic plant watering system', 'Soil moisture sensor', 1),
    ('Automatic plant watering system', 'Relay module 5V', 1),
    ('Automatic plant watering system', 'Water pump 5V', 1),
    ('Automatic plant watering system', 'AA battery', 3),

    ('Thirsty plant alarm', 'Arduino Nano', 1),
    ('Thirsty plant alarm', 'Soil moisture sensor', 1),
    ('Thirsty plant alarm', 'Active buzzer', 1),
    ('Thirsty plant alarm', 'LED', 1),
    ('Thirsty plant alarm', 'Resistor 220 ohm', 1),

    ('Parking distance helper', 'Arduino Uno', 1),
    ('Parking distance helper', 'HC-SR04 ultrasonic sensor', 1),
    ('Parking distance helper', 'Active buzzer', 1),
    ('Parking distance helper', 'LED', 3),
    ('Parking distance helper', 'Resistor 220 ohm', 3),

    ('Obstacle avoiding robot car', 'Arduino Uno', 1),
    ('Obstacle avoiding robot car', 'Robot car chassis', 1),
    ('Obstacle avoiding robot car', 'TT gear motor', 2),
    ('Obstacle avoiding robot car', 'L298N motor driver', 1),
    ('Obstacle avoiding robot car', 'HC-SR04 ultrasonic sensor', 1),
    ('Obstacle avoiding robot car', 'SG90 servo', 1),
    ('Obstacle avoiding robot car', '18650 battery', 2),

    ('Bluetooth remote control car', 'Arduino Uno', 1),
    ('Bluetooth remote control car', 'Robot car chassis', 1),
    ('Bluetooth remote control car', 'TT gear motor', 2),
    ('Bluetooth remote control car', 'L298N motor driver', 1),
    ('Bluetooth remote control car', 'HC-05 Bluetooth module', 1),
    ('Bluetooth remote control car', 'Resistor 1k ohm', 3),
    ('Bluetooth remote control car', '18650 battery', 2),

    ('Line following robot', 'Arduino Uno', 1),
    ('Line following robot', 'Robot car chassis', 1),
    ('Line following robot', 'TT gear motor', 2),
    ('Line following robot', 'L298N motor driver', 1),
    ('Line following robot', 'IR obstacle sensor', 2),
    ('Line following robot', '18650 battery', 2),

    ('Motion alarm', 'Arduino Uno', 1),
    ('Motion alarm', 'HC-SR501 motion sensor', 1),
    ('Motion alarm', 'Active buzzer', 1),

    ('RFID door lock', 'Arduino Uno', 1),
    ('RFID door lock', 'RC522 RFID reader', 1),
    ('RFID door lock', 'SG90 servo', 1),
    ('RFID door lock', 'LED', 2),
    ('RFID door lock', 'Resistor 220 ohm', 2),

    ('Keypad safe', 'Arduino Uno', 1),
    ('Keypad safe', 'Keypad 4x4', 1),
    ('Keypad safe', 'SG90 servo', 1),
    ('Keypad safe', 'Active buzzer', 1),

    ('Wi-Fi weather station', 'ESP8266 NodeMCU', 1),
    ('Wi-Fi weather station', 'DHT22 sensor', 1),
    ('Wi-Fi weather station', 'BMP280 sensor', 1),
    ('Wi-Fi weather station', 'OLED display 0.96 inch', 1),

    ('Check the room temperature from your phone', 'ESP32 DevKit', 1),
    ('Check the room temperature from your phone', 'DHT11 sensor', 1),

    ('Motion activated security camera', 'ESP32-CAM', 1),
    ('Motion activated security camera', 'HC-SR501 motion sensor', 1),
    ('Motion activated security camera', 'USB to serial adapter', 1),

    ('Mood lamp', 'Arduino Nano', 1),
    ('Mood lamp', 'WS2812B LED strip', 1),
    ('Mood lamp', 'Potentiometer 10k ohm', 1),
    ('Mood lamp', 'Resistor 220 ohm', 1),

    ('Music reactive lights', 'Arduino Nano', 1),
    ('Music reactive lights', 'Sound sensor', 1),
    ('Music reactive lights', 'WS2812B LED strip', 1),
    ('Music reactive lights', 'Resistor 220 ohm', 1),

    ('Electronic dice', 'Arduino Nano', 1),
    ('Electronic dice', 'LED', 7),
    ('Electronic dice', 'Resistor 220 ohm', 7),
    ('Electronic dice', 'Push button', 1),

    ('Reaction time game', 'Arduino Uno', 1),
    ('Reaction time game', 'LED', 1),
    ('Reaction time game', 'Resistor 220 ohm', 1),
    ('Reaction time game', 'Push button', 2),
    ('Reaction time game', 'Passive buzzer', 1),

    ('Mini piano', 'Arduino Uno', 1),
    ('Mini piano', 'Push button', 8),
    ('Mini piano', 'Passive buzzer', 1),

    ('Digital alarm clock', 'Arduino Nano', 1),
    ('Digital alarm clock', 'DS3231 clock module', 1),
    ('Digital alarm clock', 'OLED display 0.96 inch', 1),
    ('Digital alarm clock', 'Active buzzer', 1),
    ('Digital alarm clock', 'Push button', 2),

    ('Step counter', 'Arduino Nano', 1),
    ('Step counter', 'MPU6050 motion sensor', 1),
    ('Step counter', 'OLED display 0.96 inch', 1),
    ('Step counter', '9V battery', 1),

    ('Smoke and gas warning', 'Arduino Uno', 1),
    ('Smoke and gas warning', 'MQ-2 gas sensor', 1),
    ('Smoke and gas warning', 'Active buzzer', 1),
    ('Smoke and gas warning', 'LED', 1),
    ('Smoke and gas warning', 'Resistor 220 ohm', 1),

    ('Touch-free bin', 'Arduino Uno', 1),
    ('Touch-free bin', 'HC-SR04 ultrasonic sensor', 1),
    ('Touch-free bin', 'SG90 servo', 1),

    ('Light following sunflower', 'Arduino Uno', 1),
    ('Light following sunflower', 'Photoresistor', 2),
    ('Light following sunflower', 'Resistor 10k ohm', 2),
    ('Light following sunflower', 'SG90 servo', 1),

    ('Robot arm', 'Arduino Uno', 1),
    ('Robot arm', 'MG996R servo', 3),
    ('Robot arm', 'SG90 servo', 1),
    ('Robot arm', 'Potentiometer 10k ohm', 4),
    ('Robot arm', 'AA battery', 4),

    ('Kitchen scale', 'Arduino Nano', 1),
    ('Kitchen scale', 'Load cell with HX711', 1),
    ('Kitchen scale', 'OLED display 0.96 inch', 1),
    ('Kitchen scale', 'Push button', 1),

    ('Automatic pet feeder', 'Arduino Nano', 1),
    ('Automatic pet feeder', 'DS3231 clock module', 1),
    ('Automatic pet feeder', 'SG90 servo', 1),

    ('Lamp you switch from your phone', 'ESP8266 NodeMCU', 1),
    ('Lamp you switch from your phone', 'Relay module 5V', 1),
    ('Lamp you switch from your phone', 'LED', 1),
    ('Lamp you switch from your phone', 'Resistor 220 ohm', 1),
    ('Lamp you switch from your phone', 'AA battery', 3)
) AS n (title, part, quantity);
