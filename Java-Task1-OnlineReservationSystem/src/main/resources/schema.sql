CREATE TABLE IF NOT EXISTS users (
  id            INTEGER PRIMARY KEY AUTOINCREMENT,
  username      TEXT NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  salt          TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS trains (
  train_number TEXT PRIMARY KEY,
  train_name   TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS bookings (
  pnr            TEXT PRIMARY KEY,
  passenger_name TEXT NOT NULL,
  train_number   TEXT NOT NULL REFERENCES trains(train_number),
  class_type     TEXT NOT NULL,
  journey_date   TEXT NOT NULL,
  source         TEXT NOT NULL,
  destination    TEXT NOT NULL,
  booked_by      INTEGER NOT NULL REFERENCES users(id),
  created_at     TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
