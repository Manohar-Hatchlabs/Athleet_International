-- Cluster Manager (Head Office) joins the default roles. Add it to organizations created before that.
-- An organization that already has a role with this name keeps its own, permissions untouched.
with added as (
    insert into role (id, organization_id, name, role_type, system_role, version, created_at, updated_at)
    select gen_random_uuid(), o.id, 'Cluster Manager', 'HEAD_OFFICE', false, 0, now(), now()
    from organization o
    where not exists (select 1 from role r where r.organization_id = o.id and lower(r.name) = 'cluster manager')
    returning id
)
insert into role_permission (role_id, module, access_level)
select added.id, p.module, p.access_level
from added
cross join (values
    ('DASHBOARD', 'VIEW'),
    ('STUDENT', 'MANAGE'),
    ('CENTER', 'VIEW'),
    ('STAFF', 'VIEW'),
    ('REPORTS', 'VIEW'),
    ('REQUEST', 'MANAGE'),
    ('EXPENSE', 'MANAGE'),
    ('MESSAGING', 'MANAGE'),
    ('POSTS', 'MANAGE'),
    ('ASSESSMENT', 'MANAGE'),
    ('COACHING_DRILLS', 'MANAGE'),
    ('ATTENDANCE', 'MANAGE'),
    ('ATTENDANCE_APPROVAL', 'MANAGE')
) as p(module, access_level);
