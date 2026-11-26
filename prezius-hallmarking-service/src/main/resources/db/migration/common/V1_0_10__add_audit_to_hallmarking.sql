ALTER TABLE hallmarking ADD if not exists modified_by_full_name varchar;
ALTER TABLE hallmarking ADD if not exists modified_by_preferred_username varchar;
ALTER TABLE hallmarking ADD if not exists modified_by_system boolean not null default false;
ALTER TABLE hallmarking ADD if not exists modified_at timestamp;
