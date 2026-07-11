create table if not exists analytics.fact_macro_snapshot (
    macro_snapshot_id bigserial primary key,
    snapshot_date date not null,
    unemployment_rate numeric(8, 4) not null,
    gdp_growth_yoy numeric(8, 4) not null,
    inflation_yoy numeric(8, 4) not null,
    fed_funds_rate numeric(8, 4) not null,
    yield_curve_10y2y numeric(8, 4) not null,
    macro_score numeric(8, 4) not null,
    macro_regime varchar(50) not null,
    macro_multiplier numeric(8, 4) not null,
    created_at timestamp not null default current_timestamp
);