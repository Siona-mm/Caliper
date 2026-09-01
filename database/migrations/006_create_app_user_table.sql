create table if not exists public.app_user (
    user_id bigserial primary key,
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    role varchar(20) not null,
    active boolean not null default true,
    created_at timestamp not null default current_timestamp,
    check (role in ('ANALYST', 'ADMIN'))
);