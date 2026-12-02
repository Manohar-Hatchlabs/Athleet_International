-- Phase 4: Staff Expense claims.

create table expense (
    id                  uuid primary key,
    version             bigint,
    created_at          timestamptz    not null,
    updated_at          timestamptz    not null,
    organization_id     uuid           not null references organization (id),
    center_id           uuid           references center (id),
    staff_user_id       uuid           not null references app_user (id),
    staff_name          varchar(120)   not null,
    expense_date        date           not null,
    title               varchar(200)   not null,
    category            varchar(80)    not null,
    amount              numeric(12, 2) not null check (amount > 0),
    description         text,
    receipt_file_id     uuid           references stored_file (id),
    status              varchar(20)    not null,
    reviewed_by_user_id uuid           references app_user (id),
    reviewed_by_name    varchar(120),
    reviewed_at         timestamptz,
    rejection_reason    varchar(500)
);

create index ix_expense_org_date on expense (organization_id, expense_date desc, created_at desc);
create index ix_expense_org_status on expense (organization_id, status);
create index ix_expense_org_staff on expense (organization_id, staff_user_id);
create index ix_expense_org_center on expense (organization_id, center_id);
