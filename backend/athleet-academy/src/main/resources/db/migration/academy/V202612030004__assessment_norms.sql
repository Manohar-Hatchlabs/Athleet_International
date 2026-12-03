-- Phase 5C: benchmark bands ("norms") that turn a numeric result into a grade from 1 to 5, by gender and age.

create table assessment_norm (
    id              uuid primary key,
    version         bigint,
    created_at      timestamptz    not null,
    updated_at      timestamptz    not null,
    organization_id uuid           not null references organization (id),
    parameter_id    uuid           not null references assessment_parameter (id) on delete cascade,
    -- Null applies to every gender that has no band of its own for the age.
    gender          varchar(10)    check (gender in ('MALE', 'FEMALE', 'OTHER')),
    age_from        integer        not null,
    age_to          integer        not null,
    -- The result needed for each grade; anything short of grade2 is grade 1.
    grade2          numeric(10, 3) not null,
    grade3          numeric(10, 3) not null,
    grade4          numeric(10, 3) not null,
    grade5          numeric(10, 3) not null,
    constraint ck_assessment_norm_ages check (age_from between 3 and 99 and age_to between age_from and 99)
);

create index ix_assessment_norm_parameter on assessment_norm (parameter_id);
create index ix_assessment_norm_org on assessment_norm (organization_id);

create index ix_assessment_home on assessment (organization_id, start_date) where show_on_home;
