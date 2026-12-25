-- Run ONLY in the dedicated Lyubovka project, after checking its identity.
-- No credentials or personal identifiers in this file.
-- Each of the two seats is permanently assigned by a trusted administrator.
begin;
create table public.lyubovka_members (
    slot smallint primary key check (slot in (1, 2)),
    user_id uuid not null unique references auth.users(id) on delete cascade
);
alter table public.lyubovka_members enable row level security;
revoke all on public.lyubovka_members from public, anon, authenticated;
grant select on public.lyubovka_members to authenticated;
create policy "Member can read own seat"
on public.lyubovka_members for select to authenticated
using ((select auth.uid()) = user_id and (select auth.jwt()->>'is_anonymous') is distinct from 'true');
commit;
-- The dashboard administrator must insert the two verified UUIDs, never passwords.
-- No INSERT/UPDATE/DELETE for app clients. Future data policies must check membership too.
