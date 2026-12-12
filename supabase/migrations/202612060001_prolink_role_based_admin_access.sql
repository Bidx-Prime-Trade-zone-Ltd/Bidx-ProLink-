-- Role-based ProLink administrator access. Preserve the existing administrator as Super Admin.
alter table public.prolink_admins
  drop constraint if exists prolink_admins_email_check,
  add column if not exists role text not null default 'admin',
  add column if not exists is_active boolean not null default true,
  add column if not exists granted_by uuid references auth.users(id),
  add column if not exists updated_at timestamptz not null default now();

alter table public.prolink_admins
  drop constraint if exists prolink_admins_role_check,
  add constraint prolink_admins_role_check
    check (role in ('super_admin','admin'));

update public.prolink_admins
set role='super_admin', is_active=true, updated_at=now()
where lower(email)=lower('ojepaamedu@gmail.com');

create or replace function public.prolink_is_admin()
returns boolean language sql stable security definer
set search_path = '' as $$
  select exists (
    select 1 from public.prolink_admins a
    join auth.users u on u.id=a.user_id
    where a.user_id=auth.uid()
      and a.is_active=true
      and u.email_confirmed_at is not null
      and lower(u.email)=lower(a.email)
  );
$$;
revoke all on function public.prolink_is_admin() from public;
grant execute on function public.prolink_is_admin() to authenticated;

create or replace function public.prolink_is_super_admin()
returns boolean language sql stable security definer
set search_path = '' as $$
  select exists (
    select 1 from public.prolink_admins a
    join auth.users u on u.id=a.user_id
    where a.user_id=auth.uid()
      and a.is_active=true
      and a.role='super_admin'
      and u.email_confirmed_at is not null
      and lower(u.email)=lower(a.email)
  );
$$;
revoke all on function public.prolink_is_super_admin() from public;
grant execute on function public.prolink_is_super_admin() to authenticated;

-- Admin roster is managed only through authenticated Worker endpoints using the
-- server-side service role key. No client may read or mutate this table directly.
revoke all on public.prolink_admins from anon, authenticated;
drop policy if exists "single admin reads audit" on public.prolink_admin_audit;
drop policy if exists "single admin records audit" on public.prolink_admin_audit;
drop policy if exists "active admins read audit" on public.prolink_admin_audit;
drop policy if exists "active admins record audit" on public.prolink_admin_audit;
create policy "active admins read audit" on public.prolink_admin_audit
  for select to authenticated using (public.prolink_is_admin());
create policy "active admins record audit" on public.prolink_admin_audit
  for insert to authenticated with check (public.prolink_is_admin() and admin_user_id=auth.uid());

drop policy if exists "single admin reads review records" on public.prolink_review_records;
drop policy if exists "active admins read review records" on public.prolink_review_records;
create policy "active admins read review records" on public.prolink_review_records
  for select to authenticated using (public.prolink_is_admin());

-- Existing email trigger remains only as a bootstrap safeguard for the original
-- account; it cannot overwrite the role of any other administrator.
