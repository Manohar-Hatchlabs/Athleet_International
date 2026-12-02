-- Phase 4: Item / Raise Requests (Acadware #/request Raise Request dialog).

create table item_request (
    id                   uuid primary key,
    version              bigint,
    created_at           timestamptz   not null,
    updated_at           timestamptz   not null,
    organization_id      uuid          not null references organization (id),
    center_id            uuid          references center (id),
    request_for          varchar(100)  not null,
    notes                varchar(1000),
    requested_by_user_id uuid          not null references app_user (id),
    requested_by_name    varchar(120)  not null,
    status               varchar(20)   not null,
    reviewed_by_user_id  uuid          references app_user (id),
    reviewed_by_name     varchar(120),
    reviewed_at          timestamptz,
    review_note          varchar(500)
);

create index ix_item_request_org_status on item_request (organization_id, status, created_at desc);
create index ix_item_request_org_center on item_request (organization_id, center_id);

create table item_request_line (
    id              uuid primary key,
    version         bigint,
    created_at      timestamptz  not null,
    updated_at      timestamptz  not null,
    item_request_id uuid         not null references item_request (id) on delete cascade,
    item_name       varchar(150) not null,
    item_size       varchar(40),
    quantity        integer      not null check (quantity >= 1),
    description     varchar(300)
);

create index ix_item_request_line_req on item_request_line (item_request_id);
