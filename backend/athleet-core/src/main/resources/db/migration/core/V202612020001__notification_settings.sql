-- Per-organization notification settings (13 automated notification toggles + customizable message text).

create table notification_setting (
    id               uuid primary key,
    version          bigint,
    created_at       timestamptz not null,
    updated_at       timestamptz not null,
    organization_id  uuid        not null references organization (id),
    notification_key varchar(50) not null,
    enabled          boolean     not null default false,
    email_enabled    boolean     not null default true,
    sms_enabled      boolean     not null default false,
    message_text     text        not null,
    constraint uq_notification_setting_org_key unique (organization_id, notification_key)
);

create index ix_notification_setting_org on notification_setting (organization_id);
