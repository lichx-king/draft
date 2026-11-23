-- Minimal data needed by the first runnable version.
-- Demo Product Manager login: manager@aims.test / manager123 (BCrypt hash below).
SET NAMES utf8mb4;
USE aims;

INSERT INTO User (id, email, passwordHash) VALUES (1, 'manager@aims.test', '$2a$10$Vn62sl7bhK/n5niKcxjgAuDvbcgdMsAvCTF64mbl33pWVPgs6YT0a');
INSERT INTO ProductManager (user_id) VALUES (1);

-- ------------------------------------------------------------
-- Sample products: 6 books, 6 newspapers, 6 CDs, 6 DVDs and 1 deactivated book.
-- Prices in VND excl. VAT; currentPrice stays within 60% - 120% of originalValue.
-- Description lines "Label: value" are shown as rows of "General information".
-- Price ranges covered: under 100k, 100k-300k, 300k-500k, over 500k.
-- ------------------------------------------------------------
INSERT INTO Product (id, title, type, category, description, barcode, height, width, length, weight, originalValue, currentPrice, qtyStock, isActive, createdBy) VALUES
-- Books
( 1, 'Fundamentals of Database Systems', 'BOOK', 'Textbook', 'Condition: New\nPrimary color: Blue\nReturn condition: Returnable within 7 days if unopened', '9780133970777', 24, 19, 4, 1.4, 250000, 229000, 20, TRUE, 1),
( 2, 'Clean Code', 'BOOK', 'Programming', 'Condition: New\nPrimary color: White\nReturn condition: Returnable within 7 days if unopened', '9780132350884', 23.5, 17.8, 2.3, 0.7, 330000, 315000, 15, TRUE, 1),
( 3, 'Dế Mèn Phiêu Lưu Ký', 'BOOK', 'Children''s literature', 'Condition: New\nPrimary color: Green\nReturn condition: Returnable within 7 days if unopened', '8935244814539', 20.5, 14.5, 1.2, 0.3, 75000, 68000, 40, TRUE, 1),
( 4, 'Sapiens: A Brief History of Humankind', 'BOOK', 'History', 'Condition: New\nPrimary color: White\nReturn condition: Returnable within 7 days if unopened', '9780099590088', 19.8, 12.9, 3, 0.4, 210000, 189000, 12, TRUE, 1),
( 5, 'The Pragmatic Programmer', 'BOOK', 'Programming', 'Condition: New\nPrimary color: Black\nReturn condition: Returnable within 7 days if unopened', '9780135957059', 23.5, 19, 2.5, 0.8, 360000, 342000, 8, TRUE, 1),
( 6, 'Nhà Giả Kim', 'BOOK', 'Novel', 'Condition: Used - like new\nPrimary color: Yellow\nReturn condition: Not returnable', '8935235226272', 20.5, 13, 1.2, 0.25, 89000, 79000, 30, TRUE, 1),
-- Newspapers
( 7, 'Tuổi Trẻ Cuối Tuần', 'NEWSPAPER', 'News', 'Condition: New\nPrimary color: Red\nReturn condition: Not returnable', '8934567000017', 42, 29.7, 0.5, 0.15, 16000, 15000, 100, TRUE, 1),
( 8, 'The Saigon Times Weekly', 'NEWSPAPER', 'Business', 'Condition: New\nPrimary color: Blue\nReturn condition: Not returnable', '8934567000024', 29.7, 21, 0.5, 0.2, 42000, 40000, 60, TRUE, 1),
( 9, 'Thể Thao Văn Hóa', 'NEWSPAPER', 'Sports', 'Condition: New\nPrimary color: Green\nReturn condition: Not returnable', '8934567000031', 42, 29.7, 0.4, 0.12, 12000, 12000, 80, TRUE, 1),
(10, 'Vietnam Investment Review', 'NEWSPAPER', 'Business', 'Condition: New\nPrimary color: White\nReturn condition: Not returnable', '8934567000048', 29.7, 21, 0.5, 0.2, 38000, 35000, 50, TRUE, 1),
(11, 'Nhân Dân Cuối Tuần', 'NEWSPAPER', 'News', 'Condition: New\nPrimary color: Red\nReturn condition: Not returnable', '8934567000055', 42, 29.7, 0.4, 0.12, 10000, 10000, 70, TRUE, 1),
(12, 'Khoa Học Phổ Thông', 'NEWSPAPER', 'Science', 'Condition: New\nPrimary color: Orange\nReturn condition: Not returnable', '8934567000062', 29.7, 21, 0.4, 0.15, 20000, 18000, 45, TRUE, 1),
-- CDs
(13, 'Acoustic Morning Sessions', 'CD', 'Acoustic', 'Condition: New\nPrimary color: Brown\nReturn condition: Returnable within 7 days if sealed', '8931234500013', 14.2, 12.5, 1, 0.1, 200000, 185000, 25, TRUE, 1),
(14, 'Hanoi Jazz Collection Vol. 2', 'CD', 'Jazz', 'Condition: New\nPrimary color: Black\nReturn condition: Returnable within 7 days if sealed', '8931234500020', 14.2, 12.5, 1, 0.1, 280000, 260000, 10, TRUE, 1),
(15, 'Classical Piano Favourites', 'CD', 'Classical', 'Condition: New\nPrimary color: White\nReturn condition: Returnable within 7 days if sealed', '8931234500037', 14.2, 12.5, 1, 0.1, 230000, 210000, 18, TRUE, 1),
(16, 'Summer Pop Hits 2026', 'CD', 'Pop', 'Condition: New\nPrimary color: Pink\nReturn condition: Returnable within 7 days if sealed', '8931234500044', 14.2, 12.5, 1, 0.1, 160000, 150000, 35, TRUE, 1),
(17, 'Traditional Vietnamese Folk Songs', 'CD', 'Folk', 'Condition: New\nPrimary color: Red\nReturn condition: Returnable within 7 days if sealed', '8931234500051', 14.2, 12.5, 1, 0.1, 190000, 175000, 14, TRUE, 1),
(18, 'Lo-fi Study Beats', 'CD', 'Electronic', 'Condition: Used - good\nPrimary color: Purple\nReturn condition: Not returnable', '8931234500068', 14.2, 12.5, 1, 0.1, 100000, 95000, 6, TRUE, 1),
-- DVDs
(19, 'Planet Ocean', 'DVD', 'Documentary', 'Condition: New\nPrimary color: Blue\nReturn condition: Returnable within 7 days if sealed', '8939876500019', 19, 13.5, 1.5, 0.12, 300000, 280000, 16, TRUE, 1),
(20, 'The Long Road Home', 'DVD', 'Drama', 'Condition: New\nPrimary color: Grey\nReturn condition: Returnable within 7 days if sealed', '8939876500026', 19, 13.5, 1.5, 0.12, 220000, 199000, 11, TRUE, 1),
(21, 'Learn English with Stories', 'DVD', 'Education', 'Condition: New\nPrimary color: Yellow\nReturn condition: Returnable within 7 days if sealed', '8939876500033', 19, 13.5, 1.5, 0.12, 130000, 120000, 22, TRUE, 1),
(22, 'City of Lights', 'DVD', 'Romance', 'Condition: New\nPrimary color: Purple\nReturn condition: Returnable within 7 days if sealed', '8939876500040', 19, 13.5, 1.5, 0.12, 180000, 165000, 9, TRUE, 1),
(23, 'Mountain Rescue', 'DVD', 'Action', 'Condition: New\nPrimary color: White\nReturn condition: Returnable within 7 days if sealed', '8939876500057', 19, 13.5, 1.5, 0.12, 260000, 245000, 13, TRUE, 1),
(24, 'Space Explorers Box Set', 'DVD', 'Animation', 'Condition: New\nPrimary color: Black\nReturn condition: Returnable within 7 days if sealed', '8939876500064', 19, 14, 6, 0.6, 600000, 540000, 5, TRUE, 1),
-- Deactivated: hidden from customers, visible to the Product Manager
(25, 'World Atlas 2010 Edition', 'BOOK', 'Reference', 'Condition: Used - fair\nPrimary color: Green\nReturn condition: Not returnable', '9780000000250', 31, 24, 3, 1.8, 400000, 260000, 3, FALSE, 1);

INSERT INTO Book (product_id, coverType, publisher, publicationDate, numberOfPages, language, genre) VALUES
( 1, 'PAPERBACK', 'Pearson', '2015-06-15', 1272, 'English', 'Computer science'),
( 2, 'PAPERBACK', 'Prentice Hall', '2008-08-01', 464, 'English', 'Software engineering'),
( 3, 'HARDCOVER', 'NXB Kim Đồng', '2020-01-10', 144, 'Vietnamese', 'Fiction'),
( 4, 'PAPERBACK', 'Vintage', '2015-04-30', 512, 'English', 'Non-fiction'),
( 5, 'HARDCOVER', 'Addison-Wesley', '2019-09-13', 352, 'English', 'Software engineering'),
( 6, 'PAPERBACK', 'NXB Hội Nhà Văn', '2020-05-01', 228, 'Vietnamese', NULL),
(25, 'HARDCOVER', 'Global Maps', '2010-03-01', NULL, NULL, NULL);

INSERT INTO BookAuthor (product_id, name) VALUES
( 1, 'Ramez Elmasri'), ( 1, 'Shamkant B. Navathe'),
( 2, 'Robert C. Martin'),
( 3, 'Tô Hoài'),
( 4, 'Yuval Noah Harari'),
( 5, 'David Thomas'), ( 5, 'Andrew Hunt'),
( 6, 'Paulo Coelho'),
(25, 'Global Maps Editorial Team');

INSERT INTO Newspaper (product_id, editorInChief, publisher, publicationDate, issueNumber, publicationFrequency, issn, language) VALUES
( 7, 'Nguyễn Văn An', 'Báo Tuổi Trẻ', '2026-11-07', 45, 'Weekly', '1859-1001', 'Vietnamese'),
( 8, 'Trần Minh Khoa', 'Saigon Times Group', '2026-11-05', 1220, 'Weekly', '1859-1002', 'English'),
( 9, 'Lê Hoàng Long', 'TTXVN', '2026-11-09', 312, 'Daily', NULL, 'Vietnamese'),
(10, 'Phạm Thu Hà', 'Ministry of Finance Press', '2026-11-03', 44, 'Weekly', '1859-1004', 'English'),
(11, 'Đỗ Quang Huy', 'Báo Nhân Dân', '2026-11-08', 45, 'Weekly', NULL, 'Vietnamese'),
(12, 'Vũ Thị Mai', 'Liên hiệp các Hội KH&KT', '2026-11-01', NULL, NULL, NULL, 'Vietnamese');

INSERT INTO Section (product_id, title) VALUES
( 7, 'Thời sự'), ( 7, 'Văn hóa'), ( 7, 'Thể thao'),
( 8, 'Business'), ( 8, 'Economy'), ( 8, 'Real estate'),
( 9, 'Bóng đá'), ( 9, 'Quần vợt'), ( 9, 'Văn hóa'),
(10, 'Investment'), (10, 'Banking'),
(11, 'Chính trị'), (11, 'Xã hội');

INSERT INTO CD (product_id, artists, recordLabel, genre, releaseDate) VALUES
(13, 'The Morning Band', 'Indie Sound Records', 'Acoustic', '2024-03-15'),
(14, 'Hanoi Jazz Quartet, Linh Nguyen', 'Old Quarter Records', 'Jazz', '2023-10-20'),
(15, 'Linh Tran', 'Maple Classics', 'Classical', NULL),
(16, 'Various Artists', 'Sunwave Music', 'Pop', '2026-06-01'),
(17, 'Hue Folk Ensemble', 'Heritage Records', 'Folk', '2022-02-12'),
(18, 'Chill Room', 'Night Owl Beats', 'Electronic', '2025-09-09');

INSERT INTO Track (product_id, trackNo, title, lengthSeconds) VALUES
(13, 1, 'Sunrise', 225), (13, 2, 'Coffee and Rain', 252), (13, 3, 'Slow Walk', 198), (13, 4, 'Window Seat', 241),
(14, 1, 'Old Quarter Blues', 312), (14, 2, 'West Lake Swing', 275), (14, 3, 'Midnight on Hang Bac', 340),
(15, 1, 'Für Elise', 175), (15, 2, 'Clair de Lune', 300), (15, 3, 'Gymnopédie No. 1', 210),
(16, 1, 'Summer Nights', 201), (16, 2, 'Dancing Lights', 189), (16, 3, 'Ocean Breeze', 215),
(17, 1, 'Lý Ngựa Ô', 233), (17, 2, 'Hò Mái Nhì', 287), (17, 3, 'Trống Cơm', 196),
(18, 1, 'Late Study', 150), (18, 2, 'Rain on Glass', 168);

INSERT INTO DVD (product_id, discType, director, runtime, studio, language, subtitles, genre, releaseDate) VALUES
(19, 'BLURAY', 'Anna Rivers', 95, 'Blue Planet Films', 'English', 'Vietnamese, English', 'Documentary', '2023-06-08'),
(20, 'HD-DVD', 'Minh Pham', 118, 'Lotus Studio', 'Vietnamese', 'English', 'Drama', '2021-12-24'),
(21, 'BLURAY', 'Sarah Cole', 60, 'Kids Learning Co.', 'English', 'Vietnamese', NULL, NULL),
(22, 'BLURAY', 'Pierre Laurent', 104, 'Seine Pictures', 'French', 'Vietnamese, English', 'Romance', '2022-02-14'),
(23, 'HD-DVD', 'Jack Stone', 121, 'Summit Studios', 'English', 'Vietnamese', 'Action', '2024-07-19'),
(24, 'BLURAY', 'Mai Hoang', 360, 'Starlight Animation', 'English', 'Vietnamese, English, Japanese', 'Animation', '2025-11-01');
