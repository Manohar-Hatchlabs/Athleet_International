-- Phase 4: Delete requests (expense approvals use the expense table).

create table delete_request (
    id                   uuid primary key,
    version              bigint,
    created_at           timestamptz  not null,
    updated_at           timestamptz  not null,
    organization_id      uuid         not null references organization (id),
    center_id            uuid         references center (id),
    target_type          varchar(30)  not null,
    target_id            uuid         not null,
    target_label         varchar(200) not null,
    reason               varchar(500) not null,
    requested_by_user_id uuid         not null references app_user (id),
    requested_by_name    varchar(120) not null,
    status               varchar(20)  not null,
    reviewed_by_user_id  uuid         references app_user (id),
    reviewed_by_name     varchar(120),
    reviewed_at          timestamptz,
    review_note          varchar(500)
);

create index ix_delete_request_org_status on delete_request (organization_id, status, created_at desc);
create index ix_delete_request_org_center on delete_request (organization_id, center_id);
create index ix_delete_request_target on delete_request (organization_id, target_type, target_id);
