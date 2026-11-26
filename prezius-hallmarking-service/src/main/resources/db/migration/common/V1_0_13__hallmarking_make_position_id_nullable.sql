alter table hallmarking alter column position_id DROP NOT NULL;

create index if not exists index__position_context__order_business_id on position_context (order_business_id);
create index if not exists index__hallmarking__position_context_id on hallmarking (position_context_id);
