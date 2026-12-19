-- Mengganti nama penyelenggara lama (BEM/LEM) pada data yang sudah ada di server menjadi nama kepanitiaan
-- yang netral, sama dengan DemoEventData.kt. Panitia acara umumnya mahasiswa di luar LEM maupun DPM.
-- Jalankan di Supabase Dashboard → SQL Editor. Aman dijalankan ulang.

begin;

create temporary table organizer_rename (old_name text primary key, new_name text not null) on commit drop;
insert into organizer_rename (old_name, new_name) values
    ('Himpunan Mahasiswa Informatika LEM FTI UII', 'Himpunan Mahasiswa Informatika (HMIF) UII'),
    ('LEM Fakultas Teknologi Industri UII',        'Panitia Mahasiswa FTI UII'),
    ('LEM FTI UII',                                'Panitia Mahasiswa FTI UII'),
    ('LEM Fakultas Bisnis dan Ekonomika UII',      'Panitia Mahasiswa FBE UII'),
    ('BEM Fakultas Bisnis dan Ekonomika UII',      'Panitia Mahasiswa FBE UII'),
    ('LEM Fakultas Kedokteran UII',                'Panitia Mahasiswa FK UII'),
    ('BEM Fakultas Kedokteran UII',                'Panitia Mahasiswa FK UII'),
    ('LEM Fakultas Hukum UII',                     'Panitia Mahasiswa FH UII'),
    ('LEM Universitas Islam Indonesia',            'Panitia Forum Kepemimpinan Mahasiswa UII'),
    ('UKM Olahraga & LEM UII',                     'UKM Olahraga UII'),
    ('UKM Olahraga & BEM KM UII',                  'UKM Olahraga UII'),
    ('Himpunan Mahasiswa Informatika BEM FTI UII', 'Himpunan Mahasiswa Informatika (HMIF) UII'),
    ('BEM Fakultas Teknologi Industri UII',        'Panitia Mahasiswa FTI UII'),
    ('BEM FTI UII',                                'Panitia Mahasiswa FTI UII'),
    ('BEM Fakultas Hukum UII',                     'Panitia Mahasiswa FH UII'),
    ('BEM Universitas Islam Indonesia',            'Panitia Forum Kepemimpinan Mahasiswa UII'),
    ('BEM KM UII',                                 'Panitia Forum Kepemimpinan Mahasiswa UII');

update public.events t set organizer = r.new_name from organizer_rename r where t.organizer = r.old_name;
update public.tickets t set organizer = r.new_name from organizer_rename r where t.organizer = r.old_name;
update public.certificates t set organizer = r.new_name from organizer_rename r where t.organizer = r.old_name;
update public.activity_history t set organizer = r.new_name from organizer_rename r where t.organizer = r.old_name;
update public.profiles t set organization_name = r.new_name from organizer_rename r where t.organization_name = r.old_name;
update public.verification_requests t set organization_name = r.new_name from organizer_rename r where t.organization_name = r.old_name;
update public.verification_applications t set organization_name = r.new_name from organizer_rename r where t.organization_name = r.old_name;

-- Sisa nama lain yang masih memuat BEM/LEM/DPM, mis. "BEM Fakultas Psikologi UII" → "Panitia Mahasiswa Fakultas Psikologi UII".
update public.events set organizer = regexp_replace(organizer, '\m(BEM|LEM|DPM)( KM)?\M', 'Panitia Mahasiswa', 'g') where organizer ~ '\m(BEM|LEM|DPM)\M';
update public.tickets set organizer = regexp_replace(organizer, '\m(BEM|LEM|DPM)( KM)?\M', 'Panitia Mahasiswa', 'g') where organizer ~ '\m(BEM|LEM|DPM)\M';
update public.certificates set organizer = regexp_replace(organizer, '\m(BEM|LEM|DPM)( KM)?\M', 'Panitia Mahasiswa', 'g') where organizer ~ '\m(BEM|LEM|DPM)\M';
update public.activity_history set organizer = regexp_replace(organizer, '\m(BEM|LEM|DPM)( KM)?\M', 'Panitia Mahasiswa', 'g') where organizer ~ '\m(BEM|LEM|DPM)\M';
update public.profiles set organization_name = regexp_replace(organization_name, '\m(BEM|LEM|DPM)( KM)?\M', 'Panitia Mahasiswa', 'g') where organization_name ~ '\m(BEM|LEM|DPM)\M';
update public.verification_requests set organization_name = regexp_replace(organization_name, '\m(BEM|LEM|DPM)( KM)?\M', 'Panitia Mahasiswa', 'g') where organization_name ~ '\m(BEM|LEM|DPM)\M';
update public.verification_applications set organization_name = regexp_replace(organization_name, '\m(BEM|LEM|DPM)( KM)?\M', 'Panitia Mahasiswa', 'g') where organization_name ~ '\m(BEM|LEM|DPM)\M';

-- Deskripsi Forum Kepemimpinan Mahasiswa.
update public.events
set description = replace(replace(replace(description,
        'ketua lembaga mahasiswa lintas fakultas', 'ketua organisasi mahasiswa lintas fakultas'),
        'jejaring antar-LEM/DPM', 'jejaring antar-organisasi mahasiswa'),
        'jejaring antar-BEM', 'jejaring antar-organisasi mahasiswa')
where description ~ '(LEM|BEM|DPM)' or description like '%lembaga mahasiswa lintas fakultas%';

commit;
