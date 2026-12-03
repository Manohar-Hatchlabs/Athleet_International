-- Phase 5A: assessment test bank (Acadware #/Assessment, "Create/View Test").

create table assessment_test (
    id                 uuid primary key,
    version            bigint,
    created_at         timestamptz   not null,
    updated_at         timestamptz   not null,
    organization_id    uuid          not null references organization (id),
    name               varchar(120)  not null,
    description        varchar(1000),
    status             varchar(20)   not null check (status in ('ACTIVE', 'INACTIVE')),
    created_by_user_id uuid          not null references app_user (id)
);

create unique index ux_assessment_test_org_name on assessment_test (organization_id, lower(name));

create table assessment_parameter (
    id              uuid primary key,
    version         bigint,
    created_at      timestamptz  not null,
    updated_at      timestamptz  not null,
    organization_id uuid         not null references organization (id),
    test_id         uuid         not null references assessment_test (id) on delete cascade,
    name            varchar(120) not null,
    area            varchar(60)  not null,
    description     varchar(500),
    unit            varchar(30),
    score_type      varchar(20)  not null check (score_type in ('NUMERIC', 'DROPDOWN')),
    comment_rule    varchar(20)  not null check (comment_rule in ('OPTIONAL', 'MANDATORY')),
    better_when     varchar(20)  not null check (better_when in ('HIGHER', 'LOWER', 'NOT_RANKED')),
    display_order   integer      not null
);

create unique index ux_assessment_parameter_test_name on assessment_parameter (test_id, lower(name));
create index ix_assessment_parameter_org_area on assessment_parameter (organization_id, area);

-- Choices of a DROPDOWN parameter, in order.
create table assessment_parameter_option (
    parameter_id uuid        not null references assessment_parameter (id) on delete cascade,
    sort_order   integer     not null,
    label        varchar(60) not null,
    primary key (parameter_id, sort_order)
);
