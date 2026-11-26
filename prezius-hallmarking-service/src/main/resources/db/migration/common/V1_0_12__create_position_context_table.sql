alter table hallmarking drop column if exists order_id;

create table if not exists position_context
(
    position_id uuid not null primary key,
    order_id uuid not null,
    order_business_id varchar not null,
    control_office varchar not null,
    creation_date timestamp
);

alter table hallmarking add column if not exists position_context_id uuid;