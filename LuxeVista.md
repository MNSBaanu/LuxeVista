---
title: LuxeVista
aliases: [LuxeVista Hotel App]
tags: [android, java, firebase, project]
status: active
version: 1.0
created: 2025-07-03
updated: 2026-12-05
repo: https://github.com/MNSBaanu/LuxeVista
author: MNS Baanu
---

> [!summary]
> Android (Java) hotel app. Guests browse rooms, services and attractions and book rooms/services; admins manage inventory, approve/reject bookings and view guests. Firebase Auth + Firestore, images on Cloudinary.

## Quick links
- [[README]]
- `firestore.rules`, `firestore-tests/rules.test.js`

## Tech stack
- Java 11, Android SDK 35 (minSdk 33), AppCompat/Material, RecyclerView
- Firebase Auth, Cloud Firestore (BOM 33.12.0)
- Glide 4.16, Cloudinary Android 2.3.1 (unsigned preset)
- Node 22 + Firestore emulator for rules tests; GitHub Actions CI

## Commands
- `./gradlew assembleDebug testDebugUnitTest`
- `cd firestore-tests && npm ci && npm test`
- `firebase deploy --only firestore:rules`

## Folder structure
- `app/src/main/java/com/example/luxevista/` activities, `BookingRepository`, `RoleRouter`, `CloudinaryUploader`
- `.../adapters`, `.../fragments`, `.../models`
- `firestore-tests/` rules tests, `.github/workflows/android.yml` CI

## How it works
- Splash → `RoleRouter` reads `users/{uid}.role` → `AdminActivity` or `HomeActivity`.
- Booking: `BookingRepository.createBooking` transaction writes the booking and locks the item (availability false, `heldBy` = booking id). Reject, cancel or admin check-out (`completed`) releases it.
- Rules only let guests lock an item in the same write that creates their booking, and release it in the same write that ends the booking holding it.
- Rules: admins via `users/{uid}.role == 'Admin'`; guest bookings must be `pending` with a price matching Firestore.

## Data (Firestore)
- `users` {email, role, username, imageUrl}
- `rooms` {name, type, pricePerNight, isAvailable, ...}, `services` {price, duration, available, ...}, `attractions`
- `bookings` {userId, itemId, itemType, itemName, startDate, endDate, totalPrice, status, createdAt}

## Deployment
- Release: R8 + resource shrinking on (keep rules for Firestore models). Signing from `local.properties` (`release.store_file`, `release.store_password`, `release.key_alias`, `release.key_password`); unsigned if absent. CI builds release too.
- applicationId still `com.example.luxevista` (Play Store rejects it; changing it needs a new Firebase app registration).

## Open issues
- [x] Any signed-in user can flip `isAvailable`/`available` on any room/service (rules)
- [x] Booking create rule doesn't require the item to be available or locked in the same write
- [x] Approved bookings hold the item forever (admin check-out added)
- [ ] Availability is one boolean, not date ranges
- [x] `RoomDetailActivity` continues after "Room ID is missing" (no `finish()`)
- [x] `ProfileFragment` snapshot listener never removed; Glide on detached fragment
- [x] Register can leave an Auth user without a Firestore profile
- [x] Admin edits could reopen a held room; login role casing; booking dates/name unchecked
- [x] Release build: R8 and signing config
- [ ] `com.example` package id (needs Firebase re-registration)
- [ ] Restrict Cloudinary unsigned preset and the Firebase API key in their consoles
- [ ] Email verification; paging for admin lists

- [ ] Run `scripts/migrate-seed-data.js --apply`: seeded rooms, services and attractions use field names the app doesn't read
- [ ] `@mipmap/logo` and `@mipmap/login_illustration` icon sets (and `logo_background.xml`) are unused
- [ ] Edge-to-edge opt-out stops working when targeting SDK 36

## Log
- 2026-12-04: Deep audit (security rules, booking flow, lifecycle, build). Note created.
- 2026-12-04: Rules tie availability to bookings via `heldBy`; admin check-out status `completed`; admin edits merge instead of overwrite.
- 2026-12-04: Medium audit fixes: profile listener cleanup, register rollback, login via RoleRouter, held items stay unavailable on edit, rules check booking dates and item name.
- 2026-12-04: PR #5 merged. Low audit fixes: R8 + signing, images resized before upload, LKR formatting, sorted admin lists, untrimmed passwords, password reset, Activity Result API.
- 2026-12-05: Dark luxury UI refresh (onyx + gold palette, Material3 dark themes for guest and admin, serif headings, recoloured drawables/icons) on branch `feat/dark-luxury-ui`.
- 2026-12-05: Second audit. Seed-data migration extended to services and attractions; placeholder tint fixed for dark mode; unused quick-action code removed; Inter OFL licence added under assets.
- 2026-12-05: Faster screens: bundled photos resized (about 28 MB to 1.8 MB) and moved to `drawable-nodpi`, loaded through Glide; placeholder vector 24dp; splash delay 500 ms.
