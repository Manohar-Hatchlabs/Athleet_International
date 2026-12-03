-- Phase 5D: activity categories (Acadware #/activity-categories) and coaching drills (#/coaching-drill).

create table activity_category (
    id              uuid primary key,
    version         bigint,
    created_at      timestamptz not null,
    updated_at      timestamptz not null,
    organization_id uuid        not null references organization (id),
    parent_id       uuid references activity_category (id),
    name            varchar(80) not null,
    scope           varchar(10) not null check (scope in ('STAFF', 'CENTER', 'ACADEMY')),
    active          boolean     not null
);

-- A name is unique among the categories under the same parent.
create unique index ux_activity_category_root_name on activity_category (organization_id, lower(name))
    where parent_id is null;
create unique index ux_activity_category_child_name on activity_category (parent_id, lower(name))
    where parent_id is not null;
create index ix_activity_category_org on activity_category (organization_id);

create table coaching_drill (
    id                 uuid primary key,
    version            bigint,
    created_at         timestamptz  not null,
    updated_at         timestamptz  not null,
    organization_id    uuid         not null references organization (id),
    category_id        uuid references activity_category (id),
    name               varchar(120) not null,
    objective          varchar(1000),
    setup              varchar(2000),
    instructions       varchar(4000),
    coaching_points    varchar(2000),
    video_url          varchar(500),
    status             varchar(20)  not null check (status in ('ACTIVE', 'INACTIVE')),
    created_by_user_id uuid         not null references app_user (id)
);

create unique index ux_coaching_drill_org_name on coaching_drill (organization_id, lower(name));
create index ix_coaching_drill_category on coaching_drill (category_id);

-- Pictures of a drill, in order. The bytes are described by core's stored_file.
create table coaching_drill_media (
    drill_id   uuid    not null references coaching_drill (id) on delete cascade,
    sort_order integer not null,
    file_id    uuid    not null references stored_file (id),
    primary key (drill_id, sort_order)
);

create index ix_coaching_drill_media_file on coaching_drill_media (file_id);
