-- 1. Users table matching UserDAO.java
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(30) UNIQUE NOT NULL,
    password_hash VARCHAR(64) NOT NULL,
    email VARCHAR(50) UNIQUE NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'user'
);

-- 2. Blue Lock Volumes table matching getAllVolumes()
CREATE TABLE IF NOT EXISTS blue_lock_volumes (
    volume_number INTEGER PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    arc VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL
);

-- 3. Seed sample users
INSERT OR IGNORE INTO users (id, username, password_hash, email, role)
VALUES 
    (1, 'london', 'hash_123', 'london@gmail.com', 'admin'),
    (2, 'dc', 'hash_456', 'dc@yahoo.com', 'volunteer'),
    (3, 'justin', 'hash_789', 'justin@gmail.com', 'user'),
    (4, 'yaw', 'hash_012', 'yaw@gmail.com', 'volunteer');

-- 4. Seed sample Blue Lock volumes
INSERT OR IGNORE INTO blue_lock_volumes (volume_number, title, arc, status)
VALUES
    (1, 'Dream', 'First Selection', 'Available'),
    (2, 'Monster', 'First Selection', 'Available'),
    (3, 'King', 'First Selection', 'Checked Out');