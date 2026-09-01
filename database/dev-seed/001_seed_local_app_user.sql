create extension if not exists pgcrypto;

insert into public.app_user (
    email,
    password_hash,
    role,
    active
)
values (
    'analyst@caliper.local',
    crypt(
        'CaliperLocal123!',
        gen_salt('bf', 12)
    ),
    'ANALYST',
    true
)
on conflict (email)
do update set
    password_hash = excluded.password_hash,
    role = excluded.role,
    active = excluded.active;