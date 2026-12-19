-- Menambahkan 3 acara UII dan mengganti poster Kuliah Umum YBW UII Leadership Academy di server yang sudah berisi data, tanpa Reset Data Demo.
-- Jalankan di Supabase Dashboard → SQL Editor. Aman dijalankan ulang: acara yang sudah ada hanya
-- diperbarui info dan tanggalnya; kuota dan jumlah pendaftar tidak diubah.
-- Isinya sama dengan evt-upcoming-03 s.d. 05 di DemoEventData.kt.
insert into public.events (
    id, title, category, date_time, location, organizer, status_label, is_featured, poster_url,
    local_image_res, description, registration_deadline, total_quota, registered_count, price_label,
    date_bucket, location_area, is_completed, is_organizer_verified, skp_points, organizer_id,
    publish_status, additional_notes, moderation_notes, submitted_at
) values
    ('evt-upcoming-03',
     'Ngaji bareng Gus Baha',
     'SEMINAR',
     '4 Januari 2027 • 08:30 WIB - 12:00 WIB',
     'Auditorium Prof. K.H. Abdul Kahar Muzakkir UII',
     'Universitas Islam Indonesia & Pusat Studi Al-Qur''an',
     'Tersedia', false, null,
     'poster_ngaji_gus_baha',
     E'Ngaji bareng K.H. Ahmad Baha''uddin Nursalim (Gus Baha) dan Dr. M. Quraish Shihab, Lc., M.A. dengan tema "Al-Qur''an Sumber Harapan Sepanjang Zaman".\n\nAcara berlangsung pukul 08.30–12.00 WIB di Auditorium Prof. K.H. Abdul Kahar Muzakkir, Kampus Terpadu UII, Jl. Kaliurang Km. 14,5 Yogyakarta, dan terbuka untuk umum. Siaran langsung tersedia di uii.id/ngajibarengUII.',
     '3 Januari 2027 • 23:59 WIB',
     500, 320, 'Gratis',
     'BULAN_INI',
     'Auditorium Kahar Muzakir',
     false, true, '2 SKP', 'usr-panitia-01', 'DIPUBLIKASIKAN', '', '', '19 Des 2026 • 17:40 WIB'),
    ('evt-upcoming-04',
     'Pelatihan Akademik Python & Docker',
     'WORKSHOP',
     '29 Desember 2026 • 09:00 WIB',
     'Lab. IF 4.1 & 4.2, Gedung K.H. Mas Mansur (FTI UII)',
     'Himpunan Mahasiswa Informatika (HMIF) UII',
     'Tersedia', false, null,
     'poster_pelatihan_python_docker',
     E'Pelatihan akademik untuk mahasiswa Informatika UII, dimulai pukul 09.00 WIB sampai selesai dan gratis.\n\nKetentuan peserta:\n1. Pelatihan Python untuk mahasiswa semester 1 di Lab. IF 4.1.\n2. Pelatihan Docker untuk mahasiswa semester 3 di Lab. IF 4.2.',
     '28 Desember 2026 • 23:59 WIB',
     80, 0, 'Gratis',
     'BULAN_INI',
     'Gedung FTI UII',
     false, true, '2 SKP', 'usr-panitia-01', 'DIPUBLIKASIKAN', '', '', '19 Des 2026 • 17:40 WIB'),
    ('evt-upcoming-05',
     'Informatics Expo 2026 Vol. 2',
     'FESTIVAL',
     '7 Januari 2027 • 08:00 WIB - 15:00 WIB',
     'Auditorium Prof. K.H. Abdul Kahar Muzakkir UII',
     'Informatika UII',
     'Tersedia', false, null,
     'poster_informatics_expo',
     E'Informatics Expo 2026 Vol. 2 mengusung tema "A Space for Ideas and Innovation" dan terbuka untuk umum pukul 08.00–15.00 WIB.\n\nRangkaian acara meliputi pameran karya mahasiswa Informatika, kompetisi e-sports, merchandise Informatics gratis, serta photobooth eksklusif.',
     '6 Januari 2027 • 23:59 WIB',
     500, 0, 'Gratis',
     'BULAN_INI',
     'Auditorium Kahar Muzakir',
     false, true, '2 SKP', 'usr-panitia-01', 'DIPUBLIKASIKAN', '', '', '19 Des 2026 • 17:40 WIB')
on conflict (id) do update set
    title = excluded.title,
    category = excluded.category,
    date_time = excluded.date_time,
    location = excluded.location,
    organizer = excluded.organizer,
    local_image_res = excluded.local_image_res,
    description = excluded.description,
    registration_deadline = excluded.registration_deadline,
    date_bucket = excluded.date_bucket,
    location_area = excluded.location_area,
    organizer_id = excluded.organizer_id;

-- Poster baru untuk Kuliah Umum YBW UII Leadership Academy (yang akan datang dan sesi perdana yang sudah selesai).
update public.events
set local_image_res = 'poster_leadership_academy'
where id in ('evt-upcoming-01', 'evt-past-03');

select id, title, date_time, local_image_res, organizer_id, total_quota, registered_count
from public.events
where id in ('evt-upcoming-01', 'evt-upcoming-03', 'evt-upcoming-04', 'evt-upcoming-05', 'evt-past-03')
order by id;
