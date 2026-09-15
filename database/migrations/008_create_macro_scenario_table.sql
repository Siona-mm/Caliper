create table if not exists analytics.dim_macro_scenario (
    scenario_id bigserial primary key,
    scenario_name varchar(120) not null,
    scenario_type varchar(20) not null default 'custom',
    owner_user_id bigint references public.app_user(user_id),
    unemployment_rate numeric(8,4) not null,
    gdp_growth_yoy numeric(8,4) not null,
    inflation_yoy numeric(8,4) not null,
    fed_funds_rate numeric(8,4) not null,
    yield_curve_10y_2y numeric(8,4) not null,
    macro_regime varchar(50) not null,
    macro_multiplier numeric(8,4),
    last_modified_at timestamp not null default current_timestamp,
    archived_at timestamp,
    check (scenario_type in ('custom')),
    check (owner_user_id is not null)
);

create index if not exists idx_dim_macro_scenario_owner_active
    on analytics.dim_macro_scenario(owner_user_id, last_modified_at desc)
    where archived_at is null;
