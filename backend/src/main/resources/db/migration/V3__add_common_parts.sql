INSERT INTO part_families (name) VALUES
    ('ESP boards'),
    ('Arduino boards'),
    ('Raspberry Pi boards'),
    ('LEDs'),
    ('Resistors'),
    ('Capacitors'),
    ('Transistors'),
    ('Jumper wires'),
    ('Buzzers'),
    ('Temperature sensors'),
    ('Servo motors'),
    ('Stepper motors'),
    ('Batteries');

-- An empty family means the part stands on its own.
INSERT INTO part_types (family_id, name, category, description)
SELECT f.id, p.name, p.category, p.description
FROM (VALUES
    ('ESP boards',          'ESP32 DevKit',                 'Boards',     'Microcontroller board with Wi-Fi and Bluetooth'),
    ('ESP boards',          'ESP32-CAM',                    'Boards',     'ESP32 board with a small camera'),
    ('ESP boards',          'ESP8266 NodeMCU',              'Boards',     'Microcontroller board with Wi-Fi'),
    ('Arduino boards',      'Arduino Uno',                  'Boards',     'The common beginner board'),
    ('Arduino boards',      'Arduino Nano',                 'Boards',     'Small board that fits a breadboard'),
    ('Arduino boards',      'Arduino Mega 2560',            'Boards',     'Larger board with many more pins'),
    ('Raspberry Pi boards', 'Raspberry Pi 4',               'Boards',     'Small computer that runs Linux'),
    ('Raspberry Pi boards', 'Raspberry Pi 5',               'Boards',     'Faster small computer that runs Linux'),
    ('Raspberry Pi boards', 'Raspberry Pi Pico',            'Boards',     'Microcontroller board; does not run Linux'),

    ('LEDs',                'LED',                          'Lights',     'Single-colour light; needs a resistor'),
    ('LEDs',                'RGB LED',                      'Lights',     'One light that mixes red, green and blue'),
    ('LEDs',                'WS2812B LED strip',            'Lights',     'Strip where each light is controlled separately'),

    ('Resistors',           'Resistor 220 ohm',             'Basics',     'Often used with an LED'),
    ('Resistors',           'Resistor 1k ohm',              'Basics',     ''),
    ('Resistors',           'Resistor 10k ohm',             'Basics',     'Often used with buttons and sensors'),
    ('Capacitors',          'Ceramic capacitor 100 nF',     'Basics',     'Smooths the supply next to a chip'),
    ('Capacitors',          'Electrolytic capacitor 10 uF', 'Basics',     'Has a plus and a minus side'),
    ('Capacitors',          'Electrolytic capacitor 100 uF','Basics',     'Has a plus and a minus side'),
    ('Transistors',         'BC547 transistor',             'Basics',     'Small NPN switch or amplifier'),
    ('Transistors',         '2N2222 transistor',            'Basics',     'NPN switch for small loads'),
    ('Transistors',         'IRLZ44N MOSFET',               'Basics',     'Switch for larger loads'),
    ('',                    '1N4007 diode',                 'Basics',     'Lets current flow one way'),
    ('',                    'NE555 timer',                  'Basics',     'Chip for timing and blinking circuits'),
    ('',                    'Push button',                  'Basics',     ''),
    ('',                    'Potentiometer 10k ohm',        'Basics',     'Turning knob that changes resistance'),
    ('',                    'Breadboard',                   'Basics',     'For building circuits without soldering'),

    ('Jumper wires',        'Jumper wire male to male',     'Wires',      ''),
    ('Jumper wires',        'Jumper wire male to female',   'Wires',      ''),
    ('Jumper wires',        'Jumper wire female to female', 'Wires',      ''),
    ('',                    'Lead wire',                    'Wires',      'Plain wire, cut to length'),

    ('Buzzers',             'Active buzzer',                'Sound',      'Beeps as soon as it has power'),
    ('Buzzers',             'Passive buzzer',               'Sound',      'Plays the tone you send it'),

    ('Temperature sensors', 'DHT11 sensor',                 'Sensors',    'Temperature and humidity'),
    ('Temperature sensors', 'DHT22 sensor',                 'Sensors',    'Temperature and humidity, more accurate than DHT11'),
    ('Temperature sensors', 'LM35 sensor',                  'Sensors',    'Temperature, with an analogue output'),
    ('Temperature sensors', 'BMP280 sensor',                'Sensors',    'Air pressure and temperature'),
    ('',                    'HC-SR04 ultrasonic sensor',    'Sensors',    'Measures distance with sound'),
    ('',                    'HC-SR501 motion sensor',       'Sensors',    'Notices people moving'),
    ('',                    'Photoresistor',                'Sensors',    'Resistance changes with light'),
    ('',                    'Soil moisture sensor',         'Sensors',    'Tells how wet soil is'),
    ('',                    'MQ-2 gas sensor',              'Sensors',    'Reacts to smoke and flammable gas'),
    ('',                    'MPU6050 motion sensor',        'Sensors',    'Measures tilt, turning and acceleration'),
    ('',                    'IR obstacle sensor',           'Sensors',    'Notices nearby objects'),

    ('Servo motors',        'SG90 servo',                   'Motors',     'Small servo for light loads'),
    ('Servo motors',        'MG996R servo',                 'Motors',     'Stronger servo with metal gears'),
    ('Stepper motors',      '28BYJ-48 stepper motor',       'Motors',     'Small, slow and exact'),
    ('Stepper motors',      'NEMA 17 stepper motor',        'Motors',     'Common in 3D printers'),
    ('',                    'TT gear motor',                'Motors',     'Yellow motor used in small robot cars'),
    ('',                    'L298N motor driver',           'Motors',     'Runs two DC motors'),
    ('',                    'A4988 stepper driver',         'Motors',     'Runs one stepper motor'),
    ('',                    'Water pump 5V',                'Motors',     'Small pump for watering projects'),

    ('',                    'OLED display 0.96 inch',       'Displays',   'Small, sharp screen, 128 by 64 dots'),
    ('',                    'LCD 16x2 display',             'Displays',   'Two lines of 16 letters'),

    ('',                    'Relay module 5V',              'Modules',    'Switches a separate circuit on and off'),
    ('',                    'HC-05 Bluetooth module',       'Modules',    ''),
    ('',                    'NRF24L01 radio module',        'Modules',    'Short-range radio'),
    ('',                    'RC522 RFID reader',            'Modules',    'Reads cards and tags'),

    ('Batteries',           'AA battery',                   'Power',      ''),
    ('Batteries',           '9V battery',                   'Power',      ''),
    ('Batteries',           '18650 battery',                'Power',      'Rechargeable lithium-ion cell'),
    ('',                    'TP4056 charger module',        'Power',      'Charges one lithium-ion cell'),
    ('',                    'LM2596 voltage converter',     'Power',      'Lowers a voltage, adjustable')
) AS p (family, name, category, description)
LEFT JOIN part_families f ON f.name = p.family;

-- A wrong part name here gives NULL, which the table refuses, so mistakes stop the migration.
INSERT INTO part_aliases (part_type_id, alias)
SELECT (SELECT id FROM part_types WHERE name = a.part), a.alias
FROM (VALUES
    ('ESP32 DevKit',              'ESP32-WROOM'),
    ('ESP32 DevKit',              'NodeMCU-32S'),
    ('ESP8266 NodeMCU',           'ESP-12E'),
    ('Arduino Uno',               'Uno R3'),
    ('Arduino Mega 2560',         'Mega R3'),
    ('Raspberry Pi 4',            'RPi 4'),
    ('Raspberry Pi 5',            'RPi 5'),
    ('Raspberry Pi Pico',         'RP2040'),
    ('LED',                       'Light emitting diode'),
    ('WS2812B LED strip',         'NeoPixel'),
    ('Ceramic capacitor 100 nF',  '104 capacitor'),
    ('Ceramic capacitor 100 nF',  '0.1 uF capacitor'),
    ('NE555 timer',               '555 timer'),
    ('Push button',               'Tactile switch'),
    ('Potentiometer 10k ohm',     'Variable resistor'),
    ('Jumper wire male to male',  'Dupont wire'),
    ('Jumper wire male to female','Dupont wire'),
    ('Jumper wire female to female','Dupont wire'),
    ('Lead wire',                 'Hook-up wire'),
    ('DHT22 sensor',              'AM2302'),
    ('HC-SR04 ultrasonic sensor', 'Distance sensor'),
    ('HC-SR501 motion sensor',    'PIR sensor'),
    ('Photoresistor',             'LDR'),
    ('Photoresistor',             'Light sensor'),
    ('MPU6050 motion sensor',     'GY-521'),
    ('MPU6050 motion sensor',     'Gyroscope'),
    ('MPU6050 motion sensor',     'Accelerometer'),
    ('SG90 servo',                'Micro servo'),
    ('TT gear motor',             'DC motor'),
    ('L298N motor driver',        'H-bridge'),
    ('OLED display 0.96 inch',    'SSD1306'),
    ('LCD 16x2 display',          'LCD1602'),
    ('RC522 RFID reader',         'MFRC522'),
    ('18650 battery',             'Li-ion cell'),
    ('LM2596 voltage converter',  'Buck converter')
) AS a (part, alias);
