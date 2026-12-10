-- SHUBXFOCUS database schema v1 (Module 2)
-- Run once in Supabase: SQL Editor > New query > paste > Run.
-- Design: every user row is protected by Row Level Security (RLS).
-- Sync-ready: client-generated UUIDs, updated_at (server-controlled), soft delete (deleted_at).

-- ============ helpers ============
create or replace function public.set_updated_at()
returns trigger language plpgsql set search_path = '' as $$
begin
  new.updated_at = now();
  return new;
end $$;

-- ============ tables ============
create table public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  display_name text check (char_length(display_name) <= 60),
  avatar_url text check (char_length(avatar_url) <= 500),
  language text not null default 'en' check (language ~ '^[a-z]{2}(-[A-Z]{2})?$'),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

-- Server-owned. The app can only READ this. 7-day trial is created at signup.
create table public.entitlements (
  user_id uuid primary key references auth.users(id) on delete cascade,
  plan text not null default 'free' check (plan in ('free','premium')),
  trial_started_at timestamptz,
  trial_ends_at timestamptz,
  premium_until timestamptz,
  source text check (source in ('trial','referral','google_play')),
  updated_at timestamptz not null default now()
);

create table public.user_settings (
  user_id uuid primary key references auth.users(id) on delete cascade,
  settings jsonb not null default '{}'::jsonb,
  sync_prefs jsonb not null default '{"focus_sessions":true,"tasks":true,"notes":true,"planner":true,"goals":true,"settings":true}'::jsonb,
  updated_at timestamptz not null default now()
);

create table public.focus_sessions (
  id uuid primary key,
  user_id uuid not null references auth.users(id) on delete cascade,
  kind text not null default 'focus' check (kind in ('focus','short_break','long_break')),
  profile text not null default 'study' check (profile in ('study','work','sleep','custom')),
  label text check (char_length(label) <= 120),
  started_at timestamptz not null,
  ended_at timestamptz,
  planned_seconds integer not null check (planned_seconds between 1 and 86400),
  focused_seconds integer not null default 0 check (focused_seconds between 0 and 86400),
  completed boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz
);

create table public.tasks (
  id uuid primary key,
  user_id uuid not null references auth.users(id) on delete cascade,
  title text not null check (char_length(title) between 1 and 200),
  details text check (char_length(details) <= 5000),
  priority smallint not null default 2 check (priority between 1 and 3),
  due_at timestamptz,
  completed_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz
);

create table public.notes (
  id uuid primary key,
  user_id uuid not null references auth.users(id) on delete cascade,
  title text not null default '' check (char_length(title) <= 200),
  body text not null default '' check (char_length(body) <= 50000),
  is_favorite boolean not null default false,
  is_important boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz
);

create table public.planner_items (
  id uuid primary key,
  user_id uuid not null references auth.users(id) on delete cascade,
  subject text check (char_length(subject) <= 100),
  title text not null check (char_length(title) between 1 and 200),
  kind text not null default 'study' check (kind in ('study','class','coaching','school','other')),
  starts_at timestamptz not null,
  ends_at timestamptz not null,
  completed boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  check (ends_at > starts_at)
);

create table public.goals (
  id uuid primary key,
  user_id uuid not null references auth.users(id) on delete cascade,
  title text not null check (char_length(title) between 1 and 200),
  period text not null default 'daily' check (period in ('daily','weekly','monthly','custom')),
  target_minutes integer check (target_minutes between 1 and 100000),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz
);

create table public.devices (
  id uuid primary key,
  user_id uuid not null references auth.users(id) on delete cascade,
  name text not null check (char_length(name) <= 100),
  platform text not null default 'android',
  app_version text check (char_length(app_version) <= 30),
  last_seen_at timestamptz not null default now(),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

-- Written only by server code (triggers / Edge Functions). Users can read their own.
create table public.audit_logs (
  id bigint generated always as identity primary key,
  user_id uuid not null references auth.users(id) on delete cascade,
  event text not null,
  meta jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now()
);

-- Referral tables. Redeeming is done by a server function added in Module 8.
create table public.referral_codes (
  user_id uuid primary key references auth.users(id) on delete cascade,
  code text not null unique check (code ~ '^[A-Z0-9]{6,12}$'),
  created_at timestamptz not null default now()
);

create table public.referrals (
  id uuid primary key default gen_random_uuid(),
  referrer_id uuid not null references auth.users(id) on delete cascade,
  referred_id uuid not null unique references auth.users(id) on delete cascade,
  rewarded boolean not null default false,
  created_at timestamptz not null default now(),
  check (referrer_id <> referred_id)
);

-- ============ signup trigger: profile + settings + 7-day trial ============
create or replace function public.handle_new_user()
returns trigger language plpgsql security definer set search_path = '' as $$
begin
  insert into public.profiles (id, display_name)
  values (new.id, left(coalesce(new.raw_user_meta_data->>'full_name', new.raw_user_meta_data->>'name'), 60));
  insert into public.user_settings (user_id) values (new.id);
  insert into public.entitlements (user_id, plan, trial_started_at, trial_ends_at, source)
  values (new.id, 'free', now(), now() + interval '7 days', 'trial');
  insert into public.audit_logs (user_id, event) values (new.id, 'account_created');
  return new;
end $$;

create trigger on_auth_user_created
after insert on auth.users
for each row execute function public.handle_new_user();

-- Is the current user premium right now? (trial or paid period still running)
create or replace function public.is_premium()
returns boolean language sql stable set search_path = '' as $$
  select exists (
    select 1 from public.entitlements e
    where e.user_id = (select auth.uid())
      and (coalesce(e.premium_until, '-infinity') > now() or coalesce(e.trial_ends_at, '-infinity') > now())
  );
$$;

-- ============ RLS + updated_at triggers + sync indexes for user-owned tables ============
do $$
declare t text;
begin
  foreach t in array array['user_settings','focus_sessions','tasks','notes','planner_items','goals','devices']
  loop
    execute format('alter table public.%I enable row level security', t);
    execute format('create policy "own rows" on public.%I for all to authenticated
                    using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()))', t);
    execute format('create trigger set_updated_at before update on public.%I
                    for each row execute function public.set_updated_at()', t);
    execute format('create index %I on public.%I (user_id, updated_at)', t || '_user_updated_idx', t);
  end loop;
end $$;

create trigger set_updated_at before update on public.profiles for each row execute function public.set_updated_at();
create trigger set_updated_at before update on public.entitlements for each row execute function public.set_updated_at();

-- profiles: read own; update only 3 columns (grants below); no insert/delete from the app
alter table public.profiles enable row level security;
create policy "read own profile" on public.profiles for select to authenticated using (id = (select auth.uid()));
create policy "update own profile" on public.profiles for update to authenticated
  using (id = (select auth.uid())) with check (id = (select auth.uid()));

-- read-only-for-user tables
alter table public.entitlements enable row level security;
create policy "read own entitlement" on public.entitlements for select to authenticated using (user_id = (select auth.uid()));

alter table public.audit_logs enable row level security;
create policy "read own audit logs" on public.audit_logs for select to authenticated using (user_id = (select auth.uid()));
create index audit_logs_user_created_idx on public.audit_logs (user_id, created_at desc);

alter table public.referral_codes enable row level security;
create policy "read own code" on public.referral_codes for select to authenticated using (user_id = (select auth.uid()));

alter table public.referrals enable row level security;
create policy "read own referrals" on public.referrals for select to authenticated
  using (referrer_id = (select auth.uid()) or referred_id = (select auth.uid()));

-- ============ privileges (least privilege) ============
revoke all on all tables in schema public from anon;
alter default privileges in schema public revoke all on tables from anon;

revoke all on public.profiles, public.entitlements, public.audit_logs, public.referral_codes, public.referrals from authenticated;
grant select on public.profiles, public.entitlements, public.audit_logs, public.referral_codes, public.referrals to authenticated;
grant update (display_name, avatar_url, language) on public.profiles to authenticated;

grant select, insert, update, delete on
  public.user_settings, public.focus_sessions, public.tasks, public.notes,
  public.planner_items, public.goals, public.devices
to authenticated;

revoke execute on function public.handle_new_user() from public, anon, authenticated;
grant execute on function public.is_premium() to authenticated;
