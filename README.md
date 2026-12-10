# SHUBXFOCUS - Modules 1-2 (Foundation + Login)

Kotlin + Jetpack Compose + Hilt + DataStore. Android only (minSdk 26).

## What works in Module 1
- Black + Gold Neon theme, plus Light, Gold Neon, Electric Blue, Purple Neon (saved on device)
- Bottom bar (Home, Focus, Tasks, Planner, More) and side menu with all other screens
- Hindi and English strings (follows the phone language)
- Splash screen, adaptive app icon (starter logo)
- No permissions requested

## What does NOT work yet
Every screen except Home and Settings is an honest placeholder naming its module.

## Build without a computer
1. Create a free GitHub account and a new repository.
2. Upload this project's files (GitHub app or mobile browser: Add file > Upload files).
3. Open the Actions tab > "Android Build" > Run workflow.
4. When done, download the artifact "SHUBXFOCUS-debug-apk" and install the APK.

The CI runs the unit tests first. If they fail, the build stops and the log shows why.

## Module 2 additions
Supabase schema with RLS (`supabase/schema.sql`), Email + Google + Guest login,
password reset. Setup steps: `docs/SUPABASE_SETUP.md`.

## Module 3 additions
Local Room database, Focus timer (25/45/60/custom, Pomodoro, 3 designs), foreground service
with notification, session history, daily focus score and streak. Phone checklist:
`docs/MODULE3_TESTING.md`.

Formulas: focus score = today's focus minutes / daily goal (max 100). A streak day needs
at least 10 focus minutes. Focus under 1 minute is not saved.
