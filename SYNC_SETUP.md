# Ora — Zero-Knowledge Auth + Sync Setup

This is how Ora gives users **accounts + cloud database (Supabase)** while being
**structurally more private than Flo** — the server stores only encrypted blobs
it cannot read.

---

## The architecture (why it beats Flo)

```
        YOUR PHONE                              SUPABASE (cloud)
┌──────────────────────────┐          ┌──────────────────────────────┐
│ Room (SQLCipher) ─ plain  │          │ auth.users   (email + UUID)  │
│        │                  │          │ user_profiles (UUID only)    │
│        ▼                  │  HTTPS   │ health_data:                 │
│ Serialize → JSON          │ ───────► │   • encrypted_data (blob)    │
│        ▼                  │          │   • iv                       │
│ AES-256-GCM encrypt       │          │   ← UNREADABLE without key   │
│ (key in Android Keystore, │          │                              │
│  never leaves device)     │ ◄─────── │ Row-Level Security:          │
│        ▼                  │  decrypt │   user sees only own rows    │
│ ciphertext + iv  ─────────┼──upload  └──────────────────────────────┘
└──────────────────────────┘
```

- **Flo's failure:** plaintext health data on servers + 3rd-party SDKs (Meta/Google) → $56M.
- **Clue:** plaintext on EU servers (policy promise only).
- **Ora:** ciphertext only. Even with a full DB breach or subpoena, **no health data is readable** — the key only exists on the user's device. This is a *structural* guarantee, not a promise.

---

## One-time setup (≈15 min)

### 1. Create a Supabase project
1. Go to https://supabase.com → New project (free tier is fine)
2. Wait for it to provision

### 2. Run the schema
1. Supabase Dashboard → **SQL Editor** → New query
2. Paste the contents of `SUPABASE_SCHEMA.sql` → Run
3. This creates `user_profiles` + `health_data` tables, the auto-profile trigger,
   and Row-Level Security policies

### 3. Enable email OTP auth
1. Dashboard → **Authentication → Providers → Email**
2. Turn ON "Email" and enable **"Email OTP"** (the 6-digit code flow)
3. (Optional) Customize the email template

### 4. Get your keys
1. Dashboard → **Project Settings → API**
2. Copy the **Project URL** and the **anon/public** key
   (NEVER use the `service_role` key in the app — it bypasses RLS)

### 5. Put keys in `local.properties` (gitignored — never committed)
Add these two lines to `D:\Women's App\Ora\local.properties`:
```properties
SUPABASE_URL=https://YOUR-PROJECT-ref.supabase.co
SUPABASE_ANON_KEY=eyJhbGciOi...your-anon-key...
```
`app/build.gradle.kts` reads these into `BuildConfig` at build time.

### 6. Sync Gradle & run
The app works fully offline without these keys (local-only).
With them set, **Me → Encrypted backup & sync** becomes functional.

---

## How a user experiences it

1. **Me → Encrypted backup & sync**
2. Enter email → receive a **6-digit code** (passwordless — nothing to leak)
3. Enter code → signed in; existing cloud backup auto-restores
4. **Back up now** → all data encrypted on-device, uploaded as ciphertext
5. New phone? Sign in with the same email → **Restore from backup**
6. **Delete cloud backup** → removes server blobs, keeps local data

---

## Security properties

| Threat | Outcome |
|--------|---------|
| Supabase database breached | Attacker gets ciphertext blobs — useless without device key |
| Government subpoena to Ora/Supabase | Only encrypted blobs + a UUID can be produced; no readable health data |
| Network MITM | TLS + payload already encrypted (double protection) |
| Ora employee curiosity | Cannot read any user's health data — no access to keys |
| Lost password | None exists — passwordless OTP; just request a new code |
| 3rd-party ad SDK leak (the Flo problem) | None present — no analytics/ad SDKs touch health data |

---

## Notes / troubleshooting

- **supabase-kt version:** pinned to `2.6.1` (uses the modern `supabase.auth` / `Auth`
  API). If you change versions, the auth accessor/plugin names may differ.
- **`upsert` API:** code uses `upsert(row, onConflict = "user_id,data_type")`. If your
  resolved version rejects that, use the DSL form:
  `upsert(row) { onConflict = "user_id,data_type" }`.
- **Account deletion of the auth user** (not just data) requires a Supabase **Edge
  Function** with the service-role key (can't be done from the client safely). For now
  "Delete cloud backup" removes all health rows + signs out, which covers the privacy need.
- **Conflict strategy:** current sync is "last push wins" per data type (simple + safe for
  single-user). Multi-device simultaneous editing would need field-level merge — a Phase 4 item.
