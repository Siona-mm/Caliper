create index if not exists idx_customer_risk_probability_customer
on analytics.fact_customer_risk_prediction (
    macro_adjusted_default_probability desc,
    customer_id asc
);


create index if not exists idx_customer_risk_band_probability_customer
on analytics.fact_customer_risk_prediction (
    macro_adjusted_risk_band,
    macro_adjusted_default_probability desc,
    customer_id asc
);


create index if not exists idx_customer_risk_age_customer
on analytics.fact_customer_risk_prediction (
    age asc,
    customer_id asc
);

create unique index if not exists idx_customer_risk_customer_id
on analytics.fact_customer_risk_prediction (
    customer_id
);