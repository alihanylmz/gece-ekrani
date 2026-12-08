-- Gece Ekranı — Supabase kurulumu
-- Supabase panelinde: SQL Editor → New query → bu dosyanın tamamını yapıştır → Run.
-- SADECE en alttaki 'SENIN_EPOSTAN' satırını kendi e-postanla değiştir.

-- 1) Kimler görebilir? Sadece bu listedeki e-postalar.
create table if not exists izinli (email text primary key);
alter table izinli enable row level security;          -- dışarıdan okunamaz

create or replace function benim_mi() returns boolean
language sql stable security definer set search_path = public as $$
  select exists (select 1 from izinli where lower(email) = lower(auth.jwt() ->> 'email'));
$$;

-- 2) Tablolar
create table if not exists ayarlar (
  id    int primary key default 1 check (id = 1),
  ad    text not null default 'Bebeğim',
  dogum date
);
insert into ayarlar (id) values (1) on conflict do nothing;

-- Annesine notlar: tarihi olan sadece o gün çıkar, tarihsizler rastgele havuza girer
create table if not exists notlar (
  id      bigint generated always as identity primary key,
  tarih   date unique,
  metin   text not null,
  eklendi timestamptz not null default now()
);

-- Fotoğraflar: tarihi olan sadece o gün çıkar, tarihsizler rastgele havuza girer
create table if not exists fotograflar (
  id      bigint generated always as identity primary key,
  yol     text not null unique,
  tarih   date,
  eklendi timestamptz not null default now()
);

-- Görüntü: tam ekran sakin videolar (YouTube)
create table if not exists videolar (
  id         bigint generated always as identity primary key,
  liste      text not null check (liste in ('somine','yagmur','doga')),
  youtube_id text not null,
  sira       int  not null default 0,
  unique (liste, youtube_id)
);

-- Müzik: kendi yüklediğin ses dosyaları (ninni, klasik, caz)
create table if not exists muzik (
  id      bigint generated always as identity primary key,
  liste   text not null check (liste in ('ninni','klasik','caz')),
  yol     text not null unique,
  ad      text not null,
  eklendi timestamptz not null default now()
);

-- 3) Güvenlik: sadece izinli kişiler okur/yazar
do $$ declare t text; begin
  foreach t in array array['ayarlar','notlar','fotograflar','videolar','muzik'] loop
    execute format('alter table %I enable row level security', t);
    execute format('drop policy if exists "izinli" on %I', t);
    execute format('create policy "izinli" on %I for all to authenticated using (benim_mi()) with check (benim_mi())', t);
  end loop;
end $$;

-- 4) Depolar (ikisi de herkese KAPALI)
insert into storage.buckets (id, name, public) values ('fotograflar','fotograflar',false), ('muzik','muzik',false)
on conflict (id) do update set public = false;

drop policy if exists "izinli dosya" on storage.objects;
create policy "izinli dosya" on storage.objects for all to authenticated
  using (bucket_id in ('fotograflar','muzik') and benim_mi())
  with check (bucket_id in ('fotograflar','muzik') and benim_mi());

-- 5) Başlangıç görüntüleri (müziksiz, sadece doğal ses)
insert into videolar (liste, youtube_id, sira) values
 ('somine','kapGrWV_Pnc',1),('somine','DqFtf-UAi_Y',2),('somine','wp2GVCZgpPE',3),('somine','L_LUpnjgPso',4),('somine','eyU3bRy2x44',5),
 ('yagmur','cjrZwn7JQvc',1),('yagmur','p7Mbl-SqVEU',2),('yagmur','uahFA3aXkjg',3),('yagmur','NgWtXGsGLKc',4),
 ('doga','Ku36yxNYAgY',1),('doga','JI70V6UoC50',2),('doga','eb06c-eRUxE',3),('doga','MvTnakZUyLc',4),('doga','zLzOlfb_0Lk',5),('doga','ev-6hKJUzD0',6)
on conflict do nothing;

-- 6) KENDİ E-POSTANI YAZ (Authentication'da oluşturduğun kullanıcının e-postası)
insert into izinli (email) values ('SENIN_EPOSTAN') on conflict do nothing;
