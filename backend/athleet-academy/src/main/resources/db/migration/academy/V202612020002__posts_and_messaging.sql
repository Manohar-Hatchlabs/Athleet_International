-- Phase 3 Communication: Posts (with RSVP) and Messaging (templates, campaigns, inbox recipients).

create table post (
    id                 uuid primary key,
    version            bigint,
    created_at         timestamptz  not null,
    updated_at         timestamptz  not null,
    organization_id    uuid         not null references organization (id),
    title              varchar(200) not null,
    content            text         not null,
    author_user_id     uuid         not null references app_user (id),
    author_name        varchar(120) not null,
    posted_date        date         not null,
    status             varchar(20)  not null,
    audience_scope     varchar(20)  not null,
    audience_target_id uuid,
    audience_label     varchar(150) not null,
    media_file_id      uuid references stored_file (id),
    media_url          varchar(500),
    rsvp_enabled       boolean      not null default false
);
create index ix_post_org_date on post (organization_id, posted_date desc, created_at desc);
create index ix_post_org_status on post (organization_id, status);

create table post_rsvp (
    id           uuid primary key,
    version      bigint,
    created_at   timestamptz  not null,
    updated_at   timestamptz  not null,
    post_id      uuid         not null references post (id) on delete cascade,
    user_id      uuid         not null references app_user (id),
    user_name    varchar(120) not null,
    response     varchar(20)  not null,
    responded_at timestamptz  not null,
    constraint uq_post_rsvp_post_user unique (post_id, user_id)
);
create index ix_post_rsvp_post on post_rsvp (post_id);

create table message_template (
    id              uuid primary key,
    version         bigint,
    created_at      timestamptz  not null,
    updated_at      timestamptz  not null,
    organization_id uuid         not null references organization (id),
    name            varchar(120) not null,
    channel         varchar(20)  not null,
    subject         varchar(200),
    body            text         not null,
    active          boolean      not null default true
);
create index ix_message_template_org on message_template (organization_id, active);

create table message_campaign (
    id              uuid primary key,
    version         bigint,
    created_at      timestamptz  not null,
    updated_at      timestamptz  not null,
    organization_id uuid         not null references organization (id),
    sender_user_id  uuid         not null references app_user (id),
    sender_name     varchar(120) not null,
    recipient_scope varchar(20)  not null,
    target_id       uuid,
    target_label    varchar(150) not null,
    channel         varchar(20)  not null,
    subject         varchar(200),
    body            text         not null,
    recipient_count integer      not null,
    status          varchar(20)  not null,
    sent_at         timestamptz  not null
);
create index ix_message_campaign_org_sent on message_campaign (organization_id, sent_at desc);

create table message_recipient (
    id                   uuid primary key,
    version              bigint,
    created_at           timestamptz  not null,
    updated_at           timestamptz  not null,
    campaign_id          uuid         not null references message_campaign (id) on delete cascade,
    organization_id      uuid         not null references organization (id),
    recipient_user_id    uuid references app_user (id),
    recipient_student_id uuid references student (id),
    recipient_name       varchar(150) not null,
    recipient_contact    varchar(254),
    channel              varchar(20)  not null,
    delivery_status      varchar(20)  not null,
    read_at              timestamptz
);
create index ix_message_recipient_org_created on message_recipient (organization_id, created_at desc);
create index ix_message_recipient_user_read on message_recipient (organization_id, recipient_user_id, read_at);
