CREATE TABLE IF NOT EXISTS parking_spots (
    spot_id TEXT PRIMARY KEY,
    floor_number INTEGER NOT NULL,
    row_number INTEGER NOT NULL,
    spot_number INTEGER NOT NULL,
    spot_type TEXT NOT NULL,
    is_occupied INTEGER NOT NULL DEFAULT 0,
    current_plate TEXT
);

CREATE TABLE IF NOT EXISTS parking_tickets (
    ticket_id TEXT PRIMARY KEY,
    license_plate TEXT NOT NULL,
    vehicle_type TEXT NOT NULL,
    spot_id TEXT NOT NULL,
    entry_time TEXT NOT NULL,
    exit_time TEXT,
    duration_hours INTEGER,
    is_active INTEGER NOT NULL DEFAULT 1,
    has_handicapped_card INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (spot_id) REFERENCES parking_spots(spot_id)
);

CREATE TABLE IF NOT EXISTS fines (
    fine_id INTEGER PRIMARY KEY AUTOINCREMENT,
    license_plate TEXT NOT NULL,
    ticket_id TEXT NOT NULL,
    fine_type TEXT NOT NULL,
    fine_amount REAL NOT NULL,
    fine_scheme TEXT NOT NULL,
    is_paid INTEGER NOT NULL DEFAULT 0,
    created_at TEXT NOT NULL,
    paid_at TEXT,
    FOREIGN KEY (ticket_id) REFERENCES parking_tickets(ticket_id)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id INTEGER PRIMARY KEY AUTOINCREMENT,
    ticket_id TEXT NOT NULL,
    parking_fee REAL NOT NULL,
    fine_amount REAL NOT NULL DEFAULT 0,
    total_amount REAL NOT NULL,
    amount_paid REAL NOT NULL,
    change_amount REAL NOT NULL DEFAULT 0,
    payment_method TEXT NOT NULL,
    payment_time TEXT NOT NULL,
    FOREIGN KEY (ticket_id) REFERENCES parking_tickets(ticket_id)
);

CREATE TABLE IF NOT EXISTS system_config (
    config_key TEXT PRIMARY KEY,
    config_value TEXT NOT NULL
);

INSERT OR IGNORE INTO system_config (config_key, config_value) VALUES ('fine_scheme', 'A');
