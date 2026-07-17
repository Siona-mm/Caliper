create schema if not exists analytics;

create table if not exists analytics.fact_macro_scenario_summary(
    scenario_summary_id bigserial primary key,
    scenario varchar(50) not null,
    avg_default_probability numeric(12,10) not null,
    min_default_probability numeric(12, 10) not null,
    max_default_probability numeric(12, 10) not null,
    low_count integer not null,
    medium_count integer not null,
    high_count integer not null,
    critical_count integer not null,
    approve_count integer not null,
    review_count integer not null,
    reject_count integer not null,
    created_at timestamp not null default current_timestamp
);