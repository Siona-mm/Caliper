create table if not exists analytics.generated_report (
    report_id bigserial primary key,
    report_name varchar(180) not null,
    report_type varchar(40) not null check (report_type in ('portfolio_summary', 'model_performance')),
    schedule varchar(20) not null default 'on_demand' check (schedule = 'on_demand'),
    date_from date not null,
    date_to date not null,
    generated_at timestamp not null default current_timestamp,
    generated_by varchar(255) not null,
    file_name varchar(220) not null,
    pdf_content bytea not null,
    check (date_from <= date_to)
);

create index if not exists idx_generated_report_generated_at
    on analytics.generated_report (generated_at desc);
