-- ============================================================================
-- PRJ-1: Kutuphane Yonetim Sistemi - Sunum ve Test Ornek Verileri (Seed Data)
-- Tum ornek hesaplarin sifresi: 123456 (BCrypt hash ile dogrulanmistir)
-- ============================================================================

-- 1. KULLANICILAR (1 Personel + 2 Uye)
INSERT INTO users (id, user_number, username, email, password_hash, full_name, phone, role, department, active)
VALUES
    ('usr-staff-0001', 'STF-1001', 'personel1', 'personel1@kutuphane.edu.tr',
     '$2a$10$Q1d0j/SUBry4CcZoGqwEPuuAb40Z..O4IcrOn4SvAuCfbIJ6uknHm',
     'Ayse Demir', '0555 100 0001', 'STAFF', 'Katalog ve Odunc', TRUE),

    ('usr-member-0001', 'MBR-1001', 'uye1', 'uye1@ogrenci.edu.tr',
     '$2a$10$Q1d0j/SUBry4CcZoGqwEPuuAb40Z..O4IcrOn4SvAuCfbIJ6uknHm',
     'Ali Yilmaz', '0555 200 0001', 'MEMBER', NULL, TRUE),

    ('usr-member-0002', 'MBR-1002', 'uye2', 'uye2@ogrenci.edu.tr',
     '$2a$10$Q1d0j/SUBry4CcZoGqwEPuuAb40Z..O4IcrOn4SvAuCfbIJ6uknHm',
     'Zeynep Kaya', '0555 200 0002', 'MEMBER', NULL, TRUE)
ON CONFLICT (id) DO NOTHING;

-- 2. KITAPLAR (5 Katalog Kaydi)
INSERT INTO books (id, isbn, title, author, publisher, publication_year, category, shelf_location, description)
VALUES
    ('bk-0001', '978-975-07-3860-9', 'Suc ve Ceza', 'Fyodor Dostoyevski', 'Is Bankasi Kultur', 2020, 'Klasik Roman', 'A-12', 'Rus edebiyatinin basyapiti.'),
    ('bk-0002', '978-0-13-235088-4', 'Clean Code', 'Robert C. Martin', 'Prentice Hall', 2008, 'Yazilim Muhendisligi', 'B-04', 'Temiz ve surdurulebilir kod yazma prensipleri.'),
    ('bk-0003', '978-0-201-63361-0', 'Design Patterns: Elements of Reusable OO Software', 'Gang of Four', 'Addison-Wesley', 1994, 'Yazilim Mimarisi', 'B-01', '23 klasik GoF yazilim tasarim deseni.'),
    ('bk-0004', '978-975-07-1853-3', '1984', 'George Orwell', 'Can Yayinlari', 2019, 'Distopya', 'A-08', 'Distopik klasik roman.'),
    ('bk-0005', '978-975-458-720-3', 'Sefiller', 'Victor Hugo', 'Is Bankasi Kultur', 2018, 'Klasik Roman', 'A-15', 'Fransiz edebiyatinin unutulmaz eseri.')
ON CONFLICT (id) DO NOTHING;

-- 3. FIZIKSEL KITAP KOPYALARI (5 Durumu da Kapsayan 10 Kopya)
INSERT INTO book_copies (id, book_id, barcode, status, condition_notes)
VALUES
    ('cpy-0001', 'bk-0001', 'CPY-1001', 'LOANED',    'Temiz kopya - Ali Yilmaz odunc aldi'),
    ('cpy-0002', 'bk-0001', 'CPY-1002', 'AVAILABLE', 'Rafta mevcut'),
    ('cpy-0003', 'bk-0001', 'CPY-1003', 'DAMAGED',   'Kapagi yirtilmis, onarim bekliyor'),

    ('cpy-0004', 'bk-0002', 'CPY-2001', 'LOANED',    'Gecikmis odunc demo kopyasi'),
    ('cpy-0005', 'bk-0002', 'CPY-2002', 'AVAILABLE', 'Rafta mevcut'),

    ('cpy-0006', 'bk-0003', 'CPY-3001', 'AVAILABLE', 'Yeni baski'),
    ('cpy-0007', 'bk-0003', 'CPY-3002', 'LOST',      'Envanter sayiminda bulunamadi'),

    ('cpy-0008', 'bk-0004', 'CPY-4001', 'AVAILABLE', 'Rafta mevcut'),
    ('cpy-0009', 'bk-0004', 'CPY-4002', 'RESERVED',  'Zeynep Kaya icin ayrildi'),

    ('cpy-0010', 'bk-0005', 'CPY-5001', 'AVAILABLE', 'Rafta mevcut')
ON CONFLICT (id) DO NOTHING;

-- 4. ODUNC KAYITLARI (1 Aktif + 1 Gecikmis + 1 Gecmis Iade)
INSERT INTO loans (id, member_id, staff_id, book_copy_id, loan_date, due_date, return_date, late_days, fine_amount, fine_strategy_used, status, notes)
VALUES
    -- Aktif zamaninda odunc (Suc ve Ceza - CPY-1001)
    ('ln-0001', 'usr-member-0001', 'usr-staff-0001', 'cpy-0001',
     CURRENT_TIMESTAMP - INTERVAL '3 days', CURRENT_TIMESTAMP + INTERVAL '11 days',
     NULL, 0, 0.00, NULL, 'ACTIVE', 'Normal odunc islemi'),

    -- 5 gun GECIKMIS odunc (Clean Code - CPY-2001) -> Sunumda Strategy ile ceza testi icin!
    ('ln-0002', 'usr-member-0001', 'usr-staff-0001', 'cpy-0004',
     CURRENT_TIMESTAMP - INTERVAL '19 days', CURRENT_TIMESTAMP - INTERVAL '5 days',
     NULL, 0, 0.00, NULL, 'ACTIVE', 'Gecikme cezasi demo kaydi'),

    -- Gecmis tamamlanmis odunc (1984 - CPY-4001)
    ('ln-0003', 'usr-member-0001', 'usr-staff-0001', 'cpy-0008',
     CURRENT_TIMESTAMP - INTERVAL '30 days', CURRENT_TIMESTAMP - INTERVAL '16 days',
     CURRENT_TIMESTAMP - INTERVAL '14 days', 2, 10.00, 'STANDARD', 'RETURNED', '2 gun gecikmeli iade edildi')
ON CONFLICT (id) DO NOTHING;

-- 5. REZERVASYONLAR (1 Sirada Bekleyen + 1 Hazir Ayrilmis)
INSERT INTO reservations (id, member_id, book_id, assigned_copy_id, request_date, expires_at, status, notes)
VALUES
    -- Zeynep, Suc ve Ceza icin sirada bekliyor (CPY-1001 iade edilince Observer otomatik ayiracak!)
    ('res-0001', 'usr-member-0002', 'bk-0001', NULL,
     CURRENT_TIMESTAMP - INTERVAL '1 day', NULL, 'PENDING', 'Bekleme listesi demo kaydi'),

    -- Zeynep icin 1984 (CPY-4002) hazir ayrilmis
    ('res-0002', 'usr-member-0002', 'bk-0004', 'cpy-0009',
     CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP + INTERVAL '2 days', 'READY', 'Teslim almaya hazir')
ON CONFLICT (id) DO NOTHING;

-- 6. BASLANGIC BILDIRIMLERI
INSERT INTO notifications (id, user_id, title, message, notification_type, is_read)
VALUES
    ('ntf-0001', 'usr-member-0001', 'Gecikme Hatirlatmasi', 'Clean Code (CPY-2001) kitabinin son iade tarihi 5 gun gecmistir.', 'OVERDUE', FALSE),
    ('ntf-0002', 'usr-member-0002', 'Rezervasyonunuz Hazir!', '1984 kitabi icin CPY-4002 kopyasi ayrilmistir. 2 gun icinde teslim alabilirsiniz.', 'RESERVATION_READY', FALSE)
ON CONFLICT (id) DO NOTHING;

-- 7. BASLANGIC DENETIM GUNLUGU
INSERT INTO audit_logs (id, actor_user_id, action_type, entity_type, entity_id, description)
VALUES
    ('aud-0001', 'usr-staff-0001', 'LOAN_CREATED', 'LOAN', 'ln-0001', 'Ali Yilmaz adina Suc ve Ceza (CPY-1001) odunc verildi.'),
    ('aud-0002', 'usr-staff-0001', 'LOAN_CREATED', 'LOAN', 'ln-0002', 'Ali Yilmaz adina Clean Code (CPY-2001) odunc verildi.')
ON CONFLICT (id) DO NOTHING;
