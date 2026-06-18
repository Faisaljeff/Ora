-- ============================================================
-- Ora — Supabase schema
-- Run this in: Supabase Dashboard → SQL Editor
-- ============================================================
-- IMPORTANT: The server stores ONLY encrypted blobs.
-- Even with full DB access, no one can read health data.
-- The encryption key lives on the user's device (Android Keystore).
-- ============================================================

-- 1. Minimal user profile (NO health data here)
create table public.user_profiles (
  id          uuid references auth.users primary key,
  created_at  timestamptz default now() not null,
  last_sync   timestamptz,
  app_version text
);

-- Automatically create a profile row when a user signs up
create or replace function public.handle_new_user()
returns trigger language plpgsql security definer set search_path = public as $$
begin
  insert into public.user_profiles (id) values (new.id);
  return new;
end;
$$;

create trigger on_auth_user_created
  after insert on auth.users
  for each row execute procedure public.handle_new_user();

-- 2. Encrypted health data blobs
-- The server stores CIPHERTEXT only — AES-256-GCM encrypted on-device.
-- data_type: 'cycles' | 'logs'
-- encrypted_data: base64-encoded AES-256-GCM ciphertext
-- iv: base64-encoded 12-byte GCM initialization vector
create table public.health_data (
  id             uuid default gen_random_uuid() primary key,
  user_id        uuid references auth.users not null,
  data_type      text not null check (data_type in ('cycles', 'logs')),
  encrypted_data text not null,
  iv             text not null,
  updated_at     timestamptz default now() not null
);

-- Ensure one row per (user, type) — upsert semantics
create unique index idx_health_data_user_type on public.health_data(user_id, data_type);

-- Automatically update updated_at
create or replace function public.set_updated_at()
returns trigger language plpgsql as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

create trigger set_health_data_updated_at
  before update on public.health_data
  for each row execute procedure public.set_updated_at();

-- 3. Row Level Security — users can ONLY access their own rows
alter table public.user_profiles enable row level security;
alter table public.health_data    enable row level security;

create policy "users: own profile only"
  on public.user_profiles for all
  using (auth.uid() = id)
  with check (auth.uid() = id);

create policy "users: own health blobs only"
  on public.health_data for all
  using (auth.uid() = user_id)
  with check (auth.uid() = user_id);

-- ============================================================
-- What the server CANNOT know even with full DB access:
--   • Cycle dates, period length, flow intensity
--   • Symptoms, mood, BBT, pain level, condition data
--   • LH tests, cervical mucus, any logged health value
--
-- What the server CAN see (metadata only):
--   • A user_id exists (UUID — no name/email exposed in health_data)
--   • Last sync timestamp
--   • Encrypted blob size (~proportional to data volume)
-- ============================================================
