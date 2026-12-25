# v0.2: private authentication
Status: client implementation; not production-ready until dedicated Supabase is configured and real-device tests pass.

1. Create a dedicated project. Never reuse a casino or other application database.
2. Dashboard Authentication: keep email/password, disable new user signups, anonymous sign-ins and other providers. Set a strong password policy and appropriate rate limits. Confirm email for admin-created accounts; no public registration.
3. In Authentication > Users, create exactly two users with admin-confirmed internal email aliases using the format username@login.lyubovka.invalid. These are synthetic aliases; email recovery is not available. Verify the dashboard accepts this domain before proceeding. Enter unique strong passwords directly in the dashboard, not Git or chat.
4. Run docs/auth-setup.sql in that dedicated project. Insert only the two verified Auth user UUIDs into public.lyubovka_members, slots 1 and 2, from the trusted dashboard. No user is authorized based on editable user metadata; only a server-side row with matching auth.uid().
5. Configure GitHub Actions repository variables LYUBOVKA_SUPABASE_URL (https://<project-ref>.supabase.co) and LYUBOVKA_SUPABASE_PUBLISHABLE_KEY (sb_publishable_...). These are public client settings; **never** use a secret or service_role key. The build without variables is intentionally locked.
6. Build debug APK. Verify both accounts, bad password, an unauthorized account or missing membership, no network, logout, and restart on two phones. Verify API unauthorized SELECT and UPDATE fail and only the caller's membership row is visible.
7. Keep access tokens only in memory in v0.2. No persistent login; expiry or app process restart requires sign-in. Local sign-out clears UI immediately and attempts server logout. Access JWTs can remain valid until expiry, so server membership policies must be checked with every future data operation.

v0.2 still has only local demo messages. There is no synchronization or E2EE yet.
