create table if not exists analytics.monitoring_alert (
    alert_id bigserial primary key,
    alert_key varchar(160) not null unique,
    severity varchar(20) not null check (severity in ('critical', 'warning', 'info')),
    title varchar(160) not null,
    description text not null,
    status varchar(20) not null default 'open' check (status in ('open', 'acknowledged', 'resolved')),
    source_type varchar(40) not null,
    source_id varchar(120),
    detected_at timestamp not null default current_timestamp,
    acknowledged_at timestamp,
    acknowledged_by varchar(255),
    resolved_at timestamp
);

create index if not exists idx_monitoring_alert_status_severity_detected
    on analytics.monitoring_alert (status, severity, detected_at desc);
