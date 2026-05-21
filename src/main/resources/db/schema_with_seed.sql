-- Complete MySQL database for Smart Cinema Booking System
-- Database: cinema_booking_db
-- Seed account password for all sample users: password

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS cinema_booking_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE cinema_booking_db;

DROP TABLE IF EXISTS tickets;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS showtimes;
DROP TABLE IF EXISTS seats;
DROP TABLE IF EXISTS movie_genres;
DROP TABLE IF EXISTS movies;
DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS genres;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('CUSTOMER','STAFF','ADMIN')),
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE','LOCKED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE genres (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT uk_genres_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE rooms (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    total_seats INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_rooms_name UNIQUE (name),
    CONSTRAINT chk_rooms_total_seats CHECK (total_seats > 0),
    CONSTRAINT chk_rooms_status CHECK (status IN ('ACTIVE','INACTIVE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description TEXT NULL,
    duration_minutes INT NOT NULL,
    poster_url VARCHAR(500) NULL,
    release_date DATE NULL,
    ticket_price BIGINT NOT NULL DEFAULT 75000,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_movies_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_movies_ticket_price CHECK (ticket_price >= 0),
    CONSTRAINT chk_movies_status CHECK (status IN ('ACTIVE','INACTIVE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movie_genres (
    movie_id BIGINT NOT NULL,
    genre_id BIGINT NOT NULL,
    PRIMARY KEY (movie_id, genre_id),
    CONSTRAINT fk_movie_genres_movie FOREIGN KEY (movie_id) REFERENCES movies (id) ON DELETE CASCADE,
    CONSTRAINT fk_movie_genres_genre FOREIGN KEY (genre_id) REFERENCES genres (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE showtimes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    movie_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_showtimes_movie FOREIGN KEY (movie_id) REFERENCES movies (id) ON DELETE RESTRICT,
    CONSTRAINT fk_showtimes_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT chk_showtimes_time CHECK (end_time > start_time),
    CONSTRAINT chk_showtimes_status CHECK (status IN ('SCHEDULED','CANCELLED')),
    INDEX idx_showtimes_room_start (room_id, start_time),
    INDEX idx_showtimes_movie_start (movie_id, start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE seats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    seat_name VARCHAR(10) NOT NULL,
    row_label VARCHAR(5) NOT NULL,
    seat_number INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_seats_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT uk_seats_room_seat_name UNIQUE (room_id, seat_name),
    CONSTRAINT chk_seats_number CHECK (seat_number > 0),
    CONSTRAINT chk_seats_status CHECK (status IN ('ACTIVE','INACTIVE')),
    INDEX idx_seats_room (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    showtime_id BIGINT NOT NULL,
    total_amount BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_showtime FOREIGN KEY (showtime_id) REFERENCES showtimes (id) ON DELETE RESTRICT,
    CONSTRAINT chk_bookings_total CHECK (total_amount >= 0),
    CONSTRAINT chk_bookings_status CHECK (status IN ('CONFIRMED','CANCELLED')),
    INDEX idx_bookings_user (user_id),
    INDEX idx_bookings_showtime (showtime_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tickets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    showtime_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    price BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    issued_at DATETIME NULL,
    checked_in_at DATETIME NULL,
    -- Generates 'ACTIVE' or NULL, used to prevent duplicate active seats while allowing multiple cancellations
    active_seat_status VARCHAR(20) GENERATED ALWAYS AS (IF(status = 'ACTIVE', 'ACTIVE', NULL)) VIRTUAL,
    CONSTRAINT fk_tickets_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_tickets_showtime FOREIGN KEY (showtime_id) REFERENCES showtimes (id) ON DELETE RESTRICT,
    CONSTRAINT fk_tickets_seat FOREIGN KEY (seat_id) REFERENCES seats (id) ON DELETE RESTRICT,
    CONSTRAINT chk_tickets_price CHECK (price >= 0),
    CONSTRAINT chk_tickets_status CHECK (status IN ('ACTIVE','CANCELLED')),
    CONSTRAINT uk_tickets_showtime_seat_active UNIQUE (showtime_id, seat_id, active_seat_status),
    INDEX idx_tickets_showtime (showtime_id),
    INDEX idx_tickets_booking (booking_id),
    INDEX idx_tickets_seat (seat_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================
-- Seed data
-- =========================

INSERT INTO users (id, email, full_name, password_hash, role, status) VALUES
(1, 'admin@cinema.com', 'Quản trị viên', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'ACTIVE'),
(2, 'staff@cinema.com', 'Nhân viên rạp', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STAFF', 'ACTIVE'),
(3, 'customer@cinema.com', 'Khách hàng mẫu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER', 'ACTIVE'),
(4, 'locked@cinema.com', 'Tài khoản bị khóa', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER', 'LOCKED');

INSERT INTO genres (id, name) VALUES
(1, 'Hành động'),
(2, 'Phiêu lưu'),
(3, 'Hài'),
(4, 'Tình cảm'),
(5, 'Kinh dị'),
(6, 'Hoạt hình'),
(7, 'Khoa học viễn tưởng'),
(8, 'Tâm lý'),
(9, 'Gia đình');

INSERT INTO rooms (id, name, total_seats, status) VALUES
(1, 'Phòng 1', 50, 'ACTIVE'),
(2, 'Phòng 2', 50, 'ACTIVE'),
(3, 'Phòng VIP', 30, 'ACTIVE');

INSERT INTO seats (id, room_id, seat_name, row_label, seat_number, status) VALUES
(1, 1, 'A1', 'A', 1, 'ACTIVE'),
(2, 1, 'A2', 'A', 2, 'ACTIVE'),
(3, 1, 'A3', 'A', 3, 'ACTIVE'),
(4, 1, 'A4', 'A', 4, 'ACTIVE'),
(5, 1, 'A5', 'A', 5, 'ACTIVE'),
(6, 1, 'A6', 'A', 6, 'ACTIVE'),
(7, 1, 'A7', 'A', 7, 'ACTIVE'),
(8, 1, 'A8', 'A', 8, 'ACTIVE'),
(9, 1, 'A9', 'A', 9, 'ACTIVE'),
(10, 1, 'A10', 'A', 10, 'ACTIVE'),
(11, 1, 'B1', 'B', 1, 'ACTIVE'),
(12, 1, 'B2', 'B', 2, 'ACTIVE'),
(13, 1, 'B3', 'B', 3, 'ACTIVE'),
(14, 1, 'B4', 'B', 4, 'ACTIVE'),
(15, 1, 'B5', 'B', 5, 'ACTIVE'),
(16, 1, 'B6', 'B', 6, 'ACTIVE'),
(17, 1, 'B7', 'B', 7, 'ACTIVE'),
(18, 1, 'B8', 'B', 8, 'ACTIVE'),
(19, 1, 'B9', 'B', 9, 'ACTIVE'),
(20, 1, 'B10', 'B', 10, 'ACTIVE'),
(21, 1, 'C1', 'C', 1, 'ACTIVE'),
(22, 1, 'C2', 'C', 2, 'ACTIVE'),
(23, 1, 'C3', 'C', 3, 'ACTIVE'),
(24, 1, 'C4', 'C', 4, 'ACTIVE'),
(25, 1, 'C5', 'C', 5, 'ACTIVE'),
(26, 1, 'C6', 'C', 6, 'ACTIVE'),
(27, 1, 'C7', 'C', 7, 'ACTIVE'),
(28, 1, 'C8', 'C', 8, 'ACTIVE'),
(29, 1, 'C9', 'C', 9, 'ACTIVE'),
(30, 1, 'C10', 'C', 10, 'ACTIVE'),
(31, 1, 'D1', 'D', 1, 'ACTIVE'),
(32, 1, 'D2', 'D', 2, 'ACTIVE'),
(33, 1, 'D3', 'D', 3, 'ACTIVE'),
(34, 1, 'D4', 'D', 4, 'ACTIVE'),
(35, 1, 'D5', 'D', 5, 'ACTIVE'),
(36, 1, 'D6', 'D', 6, 'ACTIVE'),
(37, 1, 'D7', 'D', 7, 'ACTIVE'),
(38, 1, 'D8', 'D', 8, 'ACTIVE'),
(39, 1, 'D9', 'D', 9, 'ACTIVE'),
(40, 1, 'D10', 'D', 10, 'ACTIVE'),
(41, 1, 'E1', 'E', 1, 'ACTIVE'),
(42, 1, 'E2', 'E', 2, 'ACTIVE'),
(43, 1, 'E3', 'E', 3, 'ACTIVE'),
(44, 1, 'E4', 'E', 4, 'ACTIVE'),
(45, 1, 'E5', 'E', 5, 'ACTIVE'),
(46, 1, 'E6', 'E', 6, 'ACTIVE'),
(47, 1, 'E7', 'E', 7, 'ACTIVE'),
(48, 1, 'E8', 'E', 8, 'ACTIVE'),
(49, 1, 'E9', 'E', 9, 'ACTIVE'),
(50, 1, 'E10', 'E', 10, 'ACTIVE'),
(51, 2, 'A1', 'A', 1, 'ACTIVE'),
(52, 2, 'A2', 'A', 2, 'ACTIVE'),
(53, 2, 'A3', 'A', 3, 'ACTIVE'),
(54, 2, 'A4', 'A', 4, 'ACTIVE'),
(55, 2, 'A5', 'A', 5, 'ACTIVE'),
(56, 2, 'A6', 'A', 6, 'ACTIVE'),
(57, 2, 'A7', 'A', 7, 'ACTIVE'),
(58, 2, 'A8', 'A', 8, 'ACTIVE'),
(59, 2, 'A9', 'A', 9, 'ACTIVE'),
(60, 2, 'A10', 'A', 10, 'ACTIVE'),
(61, 2, 'B1', 'B', 1, 'ACTIVE'),
(62, 2, 'B2', 'B', 2, 'ACTIVE'),
(63, 2, 'B3', 'B', 3, 'ACTIVE'),
(64, 2, 'B4', 'B', 4, 'ACTIVE'),
(65, 2, 'B5', 'B', 5, 'ACTIVE'),
(66, 2, 'B6', 'B', 6, 'ACTIVE'),
(67, 2, 'B7', 'B', 7, 'ACTIVE'),
(68, 2, 'B8', 'B', 8, 'ACTIVE'),
(69, 2, 'B9', 'B', 9, 'ACTIVE'),
(70, 2, 'B10', 'B', 10, 'ACTIVE'),
(71, 2, 'C1', 'C', 1, 'ACTIVE'),
(72, 2, 'C2', 'C', 2, 'ACTIVE'),
(73, 2, 'C3', 'C', 3, 'ACTIVE'),
(74, 2, 'C4', 'C', 4, 'ACTIVE'),
(75, 2, 'C5', 'C', 5, 'ACTIVE'),
(76, 2, 'C6', 'C', 6, 'ACTIVE'),
(77, 2, 'C7', 'C', 7, 'ACTIVE'),
(78, 2, 'C8', 'C', 8, 'ACTIVE'),
(79, 2, 'C9', 'C', 9, 'ACTIVE'),
(80, 2, 'C10', 'C', 10, 'ACTIVE'),
(81, 2, 'D1', 'D', 1, 'ACTIVE'),
(82, 2, 'D2', 'D', 2, 'ACTIVE'),
(83, 2, 'D3', 'D', 3, 'ACTIVE'),
(84, 2, 'D4', 'D', 4, 'ACTIVE'),
(85, 2, 'D5', 'D', 5, 'ACTIVE'),
(86, 2, 'D6', 'D', 6, 'ACTIVE'),
(87, 2, 'D7', 'D', 7, 'ACTIVE'),
(88, 2, 'D8', 'D', 8, 'ACTIVE'),
(89, 2, 'D9', 'D', 9, 'ACTIVE'),
(90, 2, 'D10', 'D', 10, 'ACTIVE'),
(91, 2, 'E1', 'E', 1, 'ACTIVE'),
(92, 2, 'E2', 'E', 2, 'ACTIVE'),
(93, 2, 'E3', 'E', 3, 'ACTIVE'),
(94, 2, 'E4', 'E', 4, 'ACTIVE'),
(95, 2, 'E5', 'E', 5, 'ACTIVE'),
(96, 2, 'E6', 'E', 6, 'ACTIVE'),
(97, 2, 'E7', 'E', 7, 'ACTIVE'),
(98, 2, 'E8', 'E', 8, 'ACTIVE'),
(99, 2, 'E9', 'E', 9, 'ACTIVE'),
(100, 2, 'E10', 'E', 10, 'ACTIVE'),
(101, 3, 'A1', 'A', 1, 'ACTIVE'),
(102, 3, 'A2', 'A', 2, 'ACTIVE'),
(103, 3, 'A3', 'A', 3, 'ACTIVE'),
(104, 3, 'A4', 'A', 4, 'ACTIVE'),
(105, 3, 'A5', 'A', 5, 'ACTIVE'),
(106, 3, 'A6', 'A', 6, 'ACTIVE'),
(107, 3, 'A7', 'A', 7, 'ACTIVE'),
(108, 3, 'A8', 'A', 8, 'ACTIVE'),
(109, 3, 'A9', 'A', 9, 'ACTIVE'),
(110, 3, 'A10', 'A', 10, 'ACTIVE'),
(111, 3, 'B1', 'B', 1, 'ACTIVE'),
(112, 3, 'B2', 'B', 2, 'ACTIVE'),
(113, 3, 'B3', 'B', 3, 'ACTIVE'),
(114, 3, 'B4', 'B', 4, 'ACTIVE'),
(115, 3, 'B5', 'B', 5, 'ACTIVE'),
(116, 3, 'B6', 'B', 6, 'ACTIVE'),
(117, 3, 'B7', 'B', 7, 'ACTIVE'),
(118, 3, 'B8', 'B', 8, 'ACTIVE'),
(119, 3, 'B9', 'B', 9, 'ACTIVE'),
(120, 3, 'B10', 'B', 10, 'ACTIVE'),
(121, 3, 'C1', 'C', 1, 'ACTIVE'),
(122, 3, 'C2', 'C', 2, 'ACTIVE'),
(123, 3, 'C3', 'C', 3, 'ACTIVE'),
(124, 3, 'C4', 'C', 4, 'ACTIVE'),
(125, 3, 'C5', 'C', 5, 'ACTIVE'),
(126, 3, 'C6', 'C', 6, 'ACTIVE'),
(127, 3, 'C7', 'C', 7, 'ACTIVE'),
(128, 3, 'C8', 'C', 8, 'ACTIVE'),
(129, 3, 'C9', 'C', 9, 'ACTIVE'),
(130, 3, 'C10', 'C', 10, 'ACTIVE');

INSERT INTO movies (id, title, description, duration_minutes, poster_url, release_date, ticket_price, status) VALUES
(1, 'Lật Mặt 8', 'Một bộ phim Việt Nam giải trí, phù hợp để demo chức năng đặt vé.', 120, 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?auto=format&fit=crop&w=600&q=80', '2026-04-30', 85000, 'ACTIVE'),
(2, 'Avengers: Secret Wars', 'Bom tấn siêu anh hùng với nhiều cảnh hành động và kỹ xảo.', 150, 'https://images.unsplash.com/photo-1635805737707-575885ab0820?auto=format&fit=crop&w=600&q=80', '2026-05-01', 95000, 'ACTIVE'),
(3, 'Doraemon: Nobita Movie', 'Phim hoạt hình gia đình dành cho thiếu nhi.', 105, 'https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?auto=format&fit=crop&w=600&q=80', '2026-05-10', 75000, 'ACTIVE'),
(4, 'Ngôi Nhà Bí Ẩn', 'Phim kinh dị với bối cảnh căn nhà bỏ hoang.', 110, 'https://images.unsplash.com/photo-1509248961158-e54f6934749c?auto=format&fit=crop&w=600&q=80', '2026-05-15', 80000, 'ACTIVE'),
(5, 'Tình Yêu Sài Gòn', 'Câu chuyện tình cảm nhẹ nhàng trong thành phố.', 115, 'https://images.unsplash.com/photo-1518199266791-5375a83190b7?auto=format&fit=crop&w=600&q=80', '2026-05-20', 70000, 'ACTIVE'),
(6, 'Phim Ngừng Chiếu', 'Dữ liệu mẫu cho phim không hoạt động.', 100, 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=600&q=80', '2025-12-01', 65000, 'INACTIVE');

INSERT INTO movie_genres (movie_id, genre_id) VALUES
(1, 1), (1, 3),
(2, 1), (2, 2), (2, 7),
(3, 6), (3, 9),
(4, 5), (4, 8),
(5, 4), (5, 8),
(6, 3);

INSERT INTO showtimes (id, movie_id, room_id, start_time, end_time, status) VALUES
(1, 1, 1, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 09:00:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 11:00:00') AS DATETIME), 'SCHEDULED'),
(2, 2, 1, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 13:00:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 15:30:00') AS DATETIME), 'SCHEDULED'),
(3, 3, 2, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 10:00:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 11:45:00') AS DATETIME), 'SCHEDULED'),
(4, 4, 2, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 19:00:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 20:50:00') AS DATETIME), 'SCHEDULED'),
(5, 5, 3, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 2 DAY), ' 18:00:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 2 DAY), ' 19:55:00') AS DATETIME), 'SCHEDULED'),
(6, 2, 3, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 2 DAY), ' 20:30:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 2 DAY), ' 23:00:00') AS DATETIME), 'SCHEDULED'),
(7, 1, 1, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 3 DAY), ' 16:00:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 3 DAY), ' 18:00:00') AS DATETIME), 'SCHEDULED'),
(8, 4, 2, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 3 DAY), ' 21:00:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 3 DAY), ' 22:50:00') AS DATETIME), 'SCHEDULED'),
(9, 3, 1, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 4 DAY), ' 08:30:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 4 DAY), ' 10:15:00') AS DATETIME), 'SCHEDULED'),
(10, 5, 2, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 4 DAY), ' 14:00:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 4 DAY), ' 15:55:00') AS DATETIME), 'SCHEDULED'),
(11, 1, 3, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 5 DAY), ' 19:30:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 5 DAY), ' 21:30:00') AS DATETIME), 'SCHEDULED'),
(12, 2, 2, CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 5 DAY), ' 20:00:00') AS DATETIME), CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 5 DAY), ' 22:30:00') AS DATETIME), 'CANCELLED');

-- Booking mẫu: user customer@cinema.com đặt 2 ghế A1, A2 cho suất chiếu đầu tiên.
INSERT INTO bookings (id, user_id, showtime_id, total_amount, status) VALUES
(1, 3, 1, 170000, 'CONFIRMED');

INSERT INTO tickets (id, booking_id, showtime_id, seat_id, price, status, issued_at) VALUES
(1, 1, 1, 1, 85000, 'ACTIVE', NOW()),
(2, 1, 1, 2, 85000, 'ACTIVE', NOW());

ALTER TABLE users AUTO_INCREMENT = 100;
ALTER TABLE genres AUTO_INCREMENT = 100;
ALTER TABLE rooms AUTO_INCREMENT = 100;
ALTER TABLE seats AUTO_INCREMENT = 1000;
ALTER TABLE movies AUTO_INCREMENT = 100;
ALTER TABLE showtimes AUTO_INCREMENT = 100;
ALTER TABLE bookings AUTO_INCREMENT = 100;
ALTER TABLE tickets AUTO_INCREMENT = 100;
