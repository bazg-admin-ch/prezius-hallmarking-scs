CREATE TABLE prezius_batch
(
    id uuid not null primary key,
    order_id varchar(21) not null,
    piece_type varchar not null,
    position integer not null,
    batch_count integer not null,
    piece_per_batch_count integer not null,
    silver boolean not null default false,
    gold boolean not null default false,
    palladium boolean not null default false,
    platinum boolean not null default false,
    creation_date timestamp,
    deletion_date timestamp
);

CREATE TABLE prezius_hallmarking
(
    id uuid not null primary key,
    batch_id uuid not null,
    hallmarking_type varchar not null,
    hallmarking_method varchar not null,
    hallmarking_tool_reference varchar,
    creation_date timestamp,
    deletion_date timestamp
);