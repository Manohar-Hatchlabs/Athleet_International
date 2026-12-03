-- Phase 5B: assessments (a test run over several batches) and the scores entered for them.

create table assessment (
    id                 uuid primary key,
    version            bigint,
    created_at         timestamptz  not null,
    updated_at         timestamptz  not null,
    organization_id    uuid         not null references organization (id),
    -- Set when a class role created it (they may then change it); null for academy-wide assessments of head office.
    center_id          uuid references center (id),
    name               varchar(120) not null,
    start_date         date         not null,
    end_date           date         not null,
    frequency          varchar(20)  not null check (frequency in ('ONE_TIME')),
    show_on_home       boolean      not null default false,
    created_by_user_id uuid         not null references app_user (id),
    constraint ck_assessment_dates check (end_date >= start_date)
);

create index ix_assessment_org_start on assessment (organization_id, start_date);
create index ix_assessment_center on assessment (center_id);

create table assessment_test_link (
    assessment_id uuid not null references assessment (id) on delete cascade,
    test_id       uuid not null references assessment_test (id),
    primary key (assessment_id, test_id)
);

create index ix_assessment_test_link_test on assessment_test_link (test_id);

create table assessment_staff (
    assessment_id uuid not null references assessment (id) on delete cascade,
    user_id       uuid not null references app_user (id),
    primary key (assessment_id, user_id)
);

create table assessment_batch (
    id                   uuid primary key,
    version              bigint,
    created_at           timestamptz not null,
    updated_at           timestamptz not null,
    organization_id      uuid        not null references organization (id),
    assessment_id        uuid        not null references assessment (id) on delete cascade,
    batch_id             uuid        not null references batch (id),
    center_id            uuid        not null references center (id),
    status               varchar(20) not null check (status in ('DRAFT', 'COMPLETED')),
    assessed_on          date,
    saved_at             timestamptz,
    saved_by_user_id     uuid references app_user (id),
    completed_at         timestamptz,
    completed_by_user_id uuid references app_user (id),
    reopen_reason        varchar(500),
    constraint ux_assessment_batch unique (assessment_id, batch_id)
);

create index ix_assessment_batch_batch on assessment_batch (batch_id);
create index ix_assessment_batch_org_center on assessment_batch (organization_id, center_id);

-- One value per student and parameter in an assessment, owned by the batch it was entered in.
create table assessment_score (
    id                  uuid primary key,
    version             bigint,
    created_at          timestamptz not null,
    updated_at          timestamptz not null,
    organization_id     uuid        not null references organization (id),
    assessment_id       uuid        not null references assessment (id) on delete cascade,
    assessment_batch_id uuid        not null references assessment_batch (id) on delete cascade,
    student_id          uuid        not null references student (id),
    parameter_id        uuid        not null references assessment_parameter (id),
    numeric_value       numeric(10, 3),
    option_label        varchar(60),
    comment             varchar(500),
    constraint ck_assessment_score_one_value check (numeric_value is null or option_label is null),
    constraint ck_assessment_score_not_empty check (numeric_value is not null or option_label is not null or comment is not null),
    constraint ux_assessment_score unique (assessment_id, student_id, parameter_id)
);

create index ix_assessment_score_batch on assessment_score (assessment_batch_id);
create index ix_assessment_score_student on assessment_score (student_id);
create index ix_assessment_score_parameter on assessment_score (parameter_id);
