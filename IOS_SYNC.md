# iOS Sync Queue

Android is the reference implementation for the iOS app.

This file tracks Android changes that affect cross-platform app behavior and therefore may need to be replicated in the iOS repository.

## Pending

iOS source audit: 2026-10-23, against iOS commit `7a1e058` (clean working tree). Checked boxes below mean implementation is present in source; they do not mean acceptance checks passed. Those 19 entries remain Pending because native compilation, XCTest/StoreKit execution, or device acceptance is still outstanding. Android requirements and acceptance checks remain authoritative.

### Current iOS status

“Implemented in source” means no additional code gap was identified in this review; it is not a declaration of verified parity. “Partial” means a concrete implementation gap or unresolved platform behavior remains.

2026-11-11 screen/UX recheck: see [the fresh alignment audit](docs/android-ios-ux-audit.md), against Android `94be4d7` and iOS `9860dd3` plus both current working trees. For the confirmed choices it reviews, that audit supersedes older source-gap descriptions below. Source contains the time-format setting, internal-only testing, automatic trial conversion, adaptive iOS layouts, and 1,000/650 ms pose arrival. The previous Try pose route, ringing/recovery hierarchy, test-completion presentation, and panel-interaction gaps are now resolved in source. Small shared-copy differences remain, including Android's fixed free-pose hint and quiet-practice instruction. All implementation entries retain their Pending status until required native acceptance. No entry was marked completed by this source audit.

| ID | Source status | Remaining work |
| --- | --- | --- |
| SYNC-029 | Pending | Implement the app-wide time format and verify editor, report, and system-preference changes. |
| SYNC-028 | Partial | Update the November 1 implementation for internal-only testing, single Save, automatic legacy conversion and purchase without routine restoration. Verify the native StoreKit rating reminder on iPhone. Verify StoreKit recovery, restart and AlarmKit delivery. Measurement remains unconfigured. |
| SYNC-027 | Not audited | Notification Start opens the camera flow directly, requesting camera permission when needed. |
| SYNC-026 | Partial | Backup inactivity watchdog and silent missed reports are implemented alongside AlarmKit; native tests/device acceptance remain pending and enforcement requires app execution. |
| SYNC-025 | Not audited | Add long-press pose-card reordering, edge scrolling and position-based pose numbering. |
| SYNC-024 | Not audited | Add Squat as the fourth free pose, with frontal detection, illustration and camera guidance. |
| SYNC-023 | Not audited | Add a dark translucent circle behind the routine countdown. |
| SYNC-022 | Not audited | Add inline streak history, twelve-month retention and persistent personal best. |
| SYNC-021 | Not audited | Add persistent long-press alarm reordering, drag/drop animation, edge scrolling and a bottom delete drop target. |
| SYNC-020 | Not audited | Scroll to the bottom after adding a pose card. |
| SYNC-019 | Partial | Verify ordinary and guided Save, durable repair across restart, Retry, explicit off and preservation of active occurrences. |
| SYNC-018 | Partial | Portrait-only app, fixed camera rotation, non-scrollable preparation, missing compact routine split and short-window time-picker behavior. |
| SYNC-017 | Partial | Settings and weekday preference exist; M/S touch targets are 44 points, below the required 48. |
| SYNC-016 | Partial | Main 14-step tour exists; transition, scroll, swipe and preview timings and completed-practice copy differ. |
| SYNC-015 | Implemented in source | Run boundary/default-name regressions and draft/save/device acceptance. |
| SYNC-014 | Implemented in source | Verify installed version/build label offline and with larger text. |
| SYNC-013 | Implemented in source | Verify duration persistence, countdowns, Pro routing and picker accessibility. |
| SYNC-012 | Implemented in source | Verify compact layout, larger text, safe areas and native context-menu placement. |
| SYNC-011 | Partial | Scheduled-day/yellow pause markers now exist; pose arrival timing differs (see SYNC-007); motion/device acceptance remains. |
| SYNC-010 | Partial | Restrict overrides to internal builds (SYNC-028) and verify StoreKit purchases and restoration on device. |
| SYNC-009 | Implemented in source | Verify swipe-back selection through Save/reopen/Test and locked-pose cases. |
| SYNC-008 | Implemented in source | Run scheduling regressions and verify actual AlarmKit DST delivery/rescheduling. |
| SYNC-007 | Partial | Persistent mirroring exists; arrival uses 250 ms hold / 300 ms travel instead of 1,000 / 650 ms. |
| SYNC-006 | Implemented in source | Verify permission recovery, pointer advancement, VoiceOver and Reduce Motion. |
| SYNC-005 | Implemented in source | Verify Settings-to-privacy presentation, policy opening and text layout. |
| SYNC-004 | Partial | Foreground ten-second grace exists; completed lock-screen presentation remains unresolved. |
| SYNC-003 | Implemented in source | Verify explicit permission requests/recovery; tour permission prelude is governed by SYNC-016. |
| SYNC-002 | Implemented in source | Square opaque sunrise artwork exists in all icon sizes; verify installed mask/cropping. |
| SYNC-001 | Partial | Scheduled-day accounting/deferred reset exist; silent/vibration modes and system alarm differences remain unresolved. |

Audit validation (2026-10-23):
- `scripts/verify-corrections.sh` passed its source/project-membership checks; it does not execute tests.
- `scripts/verify-bucket6.sh` failed its privacy-link check: it expects the policy URL in `ProPaywallView.swift`, while the current policy action is in `AlarmHomeView.swift` (`PrivacySafetyView`). This failure does not establish that all remaining privacy checks pass.
- `scripts/test-onboarding-geometry.sh` could not run: `swiftc` is unavailable. Swift and Xcode are unavailable on this Linux host; no compilation, XCTest, StoreKit or device acceptance is claimed.
- Icon inspection confirmed all eight PNGs are opaque RGB, including the 1,024-pixel source, with the square sunrise/Warrior II artwork. Installed-mask acceptance remains open.

### SYNC-029 — App time format

Status: pending
Date: 2026-11-10
Android commit: <pending>

Under Preferences, beside First day of week (SYNC-017), offer Follow phone, 24-hour, and 12-hour (AM/PM). Missing or unrecognized values follow the phone. Refresh after a preference change, system settings return, or configuration change. Apply the choice to home clocks and accessibility, the editor, ringing, tour summaries and app-written missed-report ranges (SYNC-026). OS-rendered timestamps follow the OS. In 12-hour mode the wheel shows 1–12 with AM/PM. Midnight is 12 AM and noon is 12 PM. Preserve draft minutes, the canonical hour (0–23), weekdays and scheduled instants. Verify in compact/large-text layouts (SYNC-018).

Use the device locale for digits, separators, and day-period labels and placement in clocks and missed reports. Changing the hour cycle still preserves the local formatting conventions.

Android references: `app/src/main/java/com/lurremcfly/yogaalarm/data/TimeFormat.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/TimeFormat.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmForegroundService.kt`.

### SYNC-028 — Monetization parity: plan the native iOS implementation before coding

Status: pending
Date: 2026-10-28
Android commit: <pending>

2026-11-10 Android update (commit <pending>). One Save stores the latest customization and automatically derives its free settings. At unpaid expiry, keep free poses in the first three positions, including duplicates. Replace Pro or missing poses by position with Mountain, Warrior II and Tree. Each hold is 20 seconds. Keep a free sound or use Sunbird Morning Call. Convert only future records. Repair missing/stale fallback metadata and legacy APPLIED records with current Pro customization through checked reconciliation. Preserve snapshots, order, enabled state, date accounting, ownership verification and offline-access rules. Purchase keeps the current routine. Keep Restore purchases. Debug alone exposes or honors test flags. Public builds ignore old flags and use the normal trial and genuine ownership. The November 9 decisions supersede earlier review, restoration and public-testing instructions below. See `docs/android-ux-unification-handoff.md`, `app/src/main/java/com/lurremcfly/yogaalarm/data/AlarmStore.kt` and `app/src/main/java/com/lurremcfly/yogaalarm/data/ProTrialStore.kt`.
2026-11-22 update (commit <pending>). During cold-start ownership checks, preserve customized future alarms until unpaid ownership is confirmed. Keep a pending conversion across restart. Observe the committed automatic conversion to record `free_transition_applied` once, including when it completes after the alarm screen closes. See `app/src/main/java/com/lurremcfly/yogaalarm/data/ProTrialStore.kt` and `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt`.

**Rating reminders · Android commit `23f1e17` · implemented in iOS source, awaiting native validation**

iOS update (2026-12-02). Unpaid real-alarm sessions follow the milestones and celebration window below. iOS requests the native StoreKit prompt under [App Review Guideline 5.6.1](https://developer.apple.com/app-store/review/guidelines/#app-store-reviews). StoreKit decides whether to display it and exposes no dismissal, rating or listing-open result. The Android custom buttons, listing-open suppression and response events therefore do not apply on iOS. Focused XCTest cases cover same-day sessions, replay and restart. Xcode execution and on-device timing, background and lock checks remain pending.

- Count each successfully completed real alarm once for unpaid trial participants, including after expiry. Two separate alarms on the same local date count as two sessions. Exclude practice, test routines, stopped alarms and duplicate delivery of a completion. Persist the count across launches. For older records without a session counter, start from the number of saved trial dates.
- On sessions **2, 4, 10, 15, 20 and every five thereafter**, show “Would you like to rate Yoga Alarm on the App Store?” five seconds after completion while the unlocked celebration is still visible. Skip that opportunity if the user leaves, backgrounds the app or locks the device. Discard delayed prompts once ten seconds have elapsed.
- **Maybe later** or dismissal leaves the next scheduled reminder eligible. **Rate on the App Store** opens the iOS listing. After a successful launch, persistently stop reminders, including across restart. A failed launch leaves the next milestone eligible. Opening the listing is the only store action the app records. The Pro trial expires after five distinct successful alarm dates. Neither completion nor rating grants extra days.
- In Settings → Help & info, show **Rate on the App Store** for every user, including paid users and users who have already opened the listing. Opening it from Settings also ends automatic reminders after a successful launch. Android adds this row in `app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt` (commit pending).
- Verify with two alarms on one date, a restart between sessions 10 and 15, and another restart after opening the listing. Confirm one trial day is consumed for the two same-day alarms, the reminder schedule survives restart, and a successful listing launch suppresses later prompts. Where analytics are enabled, mirror `trial_review_prompt_shown`, `trial_review_later` and `trial_review_store_opened` with the session number.

Android references include `app/src/main/java/com/lurremcfly/yogaalarm/data/ProTrialStore.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt` and `app/src/test/java/com/lurremcfly/yogaalarm/data/ProTrialStoreTest.kt`.

Implementation state: Android implementation is present in the uncommitted checkout for internal validation; production enrollment/analytics remain disabled by default. Focused Android JVM checks have run, but device/Google Play/Firebase delivery and the current client-only billing policy are not device-verified. See the October 31 native implementation note below.

Android validation (2026-11-10, uncommitted). Debug and Release APKs built; 148 focused Debug tests and one public Release policy test passed. On an Android 15 emulator the public Release ignored seeded Testing/Test Pro/Test trial/expiry flags. Settings omitted Testing, and selecting a locked sound opened the Pro offer. Genuine Play purchases and physical-device delivery still require acceptance.

Android implementation update (2026-10-28, commit: <pending>):
- Implemented five distinct successful real-alarm dates with separate persisted enrollment, remaining access and milestone state. Assignment precedes default writes; existing persisted alarm/onboarding/wake use is ineligible. Local dates are captured once per occurrence. Completion, expiry, confirmed future fallback and original customization share one checked serialized commit; a completion journal recovers independent streak persistence. Failures favor a working alarm and an extra preview use over re-ringing or a phantom counted day.
- Added real-occurrence tokens/snapshots across receiver/service/activity/route/notification/snooze, terminal recovery, next-occurrence resets, token-scoped Stop/Start and stale-action guards. Preserve SYNC-027's explicit notification Start-to-camera behavior and automatic ringing-screen behavior. These are source implementations with regression coverage, not device reproduction claims.
- Added upfront actual fallback review, editable free choices, 60-second total hold disclosure (and increased-effort warning when applicable), automatic future-only conversion, disabled-state/order preservation, conflict-safe original restoration, editor draft rebasing and picker/drag cancellation. One-shot receiver writes, reorder and deletion merge against current stored records. Fallback corruption is exceptional repair/grace; closing the paywall never extends a normally converted preview.
- Implemented trial-aware onboarding/editor/home/Settings, optional post-tour length/timing customization, second/fourth home milestones, safely deferred expiry offer, localized lifetime/yearly/monthly ordering, stable selected plan, feature-specific upgrade copy, Continue free and direct purchase-success restoration. Paid ownership suppresses preview offers; purchasing remains available during preview.
- Added ownership-resolution/verification/pending guards and offline authenticated-cache infrastructure. The actual default Android verifier remains client-only, so trusted paid offline access is **not production-ready**. A real verifier with authenticated proof and verified subscription expiry is required; trial retirement waits for recoverable paid access. Never copy this interim limitation into weaker native StoreKit handling.
- Added default-disabled Firebase wiring and build gates, coarse event allowlists, local event replay guards and separate restoration events. No backend/Firebase credentials or external policies were invented or deployed. SDK acceptance/client purchases are not verified net revenue. Historical purchase eligibility remains unknown until authoritative reporting can establish it consistently.
- The public preview can enroll eligible users and count completions locally with analytics disabled. Production rollout requires billing/device readiness. Analytics is a separate opt-in with its own configuration and privacy review. Existing granted preview days and confirmed fallback behavior survive disabling enrollment. See `app/build.gradle.kts` (Android commit <pending>).
- Executed: debug/release Kotlin compilation and 135 focused JUnit/Robolectric tests passed, along with default release manifest and rollout/configuration-gate checks. All newly authored JVM tests ran; see `docs/monetization-implementation-plan.md` for scope. No device was connected. Native iOS checks, all Android physical-device/Play scenarios, Firebase-enabled compilation and analytics delivery remain outstanding.

- Historical expired preview repair (superseded by automatic reconciliation on 2026-11-10; 2026-10-31, Android commit <pending>). If an older alarm still has a Pro routine or sound without a matching confirmed fallback, keep it ringing as saved until the user reviews it. Identify that alarm in the free settings list. In its editor, offer editable free settings and require a free selection before saving even a time-only change or switching the alarm back on. Cancel leaves the saved alarm intact, and switching it off is allowed. Suggest the existing free poses from the first three slots with the usual replacements and a free sound. Save exactly three free 20-second holds and the chosen free sound, retain the previous customization for explicit paid restoration, and apply only to future occurrences. See `app/src/main/java/com/lurremcfly/yogaalarm/data/AlarmStore.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt`, and `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt`.

Home and editor trial presentation (2026-10-31, Android commit <pending>). This supersedes the earlier day-two and day-four Home prompts. Show one subtitle below “Your alarms” during an unpaid active trial, “Pro trial · 5 alarm days left” through “Pro trial · 1 alarm day left”. Use green, golden yellow, orange, red and dark red for five through one respectively. Keep the Keep Pro pill available throughout an unpaid trial; preview editing access does not count as paid ownership when deciding whether to show this purchase entry point. At zero, remove the subtitle and retain the existing Keep Pro pill. Keep test-mode details in Settings. The editor starts without a generic trial introduction and saves customized routines in one action. See `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt`, and `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt`.

Client-only paid-access release policy (2026-10-31, Android commit <pending>). This supersedes the trusted-backend release prerequisite described above. Persist last-known paid access only after a successful complete online ownership refresh, never from a purchase callback alone: subscription Pro lasts seven days from the last successful online ownership refresh, lifetime until a successful online refresh changes ownership. Query both subscription and one-time ownership successfully online before resolving an empty result; offline, partial, missing-result, failed or pending-only queries neither clear evidence nor renew its timestamp. Pending never grants access. Cancellation of renewal alone retains still-owned access; lifetime takes precedence. Android uses a validated-network signal, but Play can still return cached records; this is client best-effort access, not trusted server expiry/refund/revocation verification. Use native StoreKit verification/freshness capabilities on iOS without weakening stronger existing verification.

At local subscription-window expiry, lock new Pro editing and show a compact reconnect message/action on Home and in purchase Settings/paywall. Do not label that as confirmed free ownership, restart a retired preview, or automatically convert saved alarms. Preserve routine/sound, enabled state, schedule, order and in-flight ringing/snoozed snapshots. Refresh checks run on resume/Restore and periodically while foregrounded so expiry applies without restarting. Accepted paid access must be durably recoverable before retiring a preview. Keep optional analytics separate from runtime testing controls. The Local Free/Pro testing rules below supersede the former build-only overrides. Android retains `ACCESS_NETWORK_STATE` with analytics off solely for purchase-refresh checks. No device/Play/StoreKit acceptance is claimed by this update. Verify paid purchase → process death → offline restart, subscription-window boundary while open, failed/partial/pending refresh, successful online empty refresh, and later paid restoration. References: `app/src/main/java/com/lurremcfly/yogaalarm/billing/PlayBillingManager.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/billing/PaidEntitlementCache.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/data/ProTrialStore.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt`, and `docs/play-billing-setup.md`.

**Local Free/Pro testing** (2026-10-31, Android commit <pending>). This supersedes build-gated testing and the older non-paying/reset/advance UI. Only the internal Debug build exposes **Testing mode** in Settings beneath Preferences. It defaults off and persists across restart. When off, genuine paid ownership and normal preview rules apply, and saved local Pro overrides are ignored. When on, reveal **Test Pro access**, default off: off forces Free access even for a paid owner; on grants local Pro without a purchase. Persist that choice and reuse it after testing is turned off/on. A public build ignores all saved overrides. Android removed `proTrialInternalTesting` and `PRO_TRIAL_INTERNAL_TESTING`; public preview rollout/analytics gates remain independent.

Use the same runtime choice for UI locks, saving alarm customizations and restoration authorization. Without Test trial, testing hides preview UI and pauses preview accounting/expiry. Real alarm occurrences still complete and progress/history still record normally. Turning testing off resumes the existing preview and genuine purchase rules without resetting them. Settings describes selected test access instead of purchase/renewal controls, except when simulating the trial as described below. Keep genuine StoreKit/Play ownership intact. Toggling alone preserves saved alarms, schedules, history and normal preview records. Block mode/access/day changes during ringing/snooze, routines, onboarding, permission or paywall/restoration flows, while locked or outside resumed Home. Failed preference writes retain the previous setting. Verify both mode/access switches across restart, Free override for a real owner, Pro access without ownership, returning to genuine purchases after disabling testing, paused normal preview state, and in-flight/failed-write guards.

**Trial-day selection** (2026-11-01, Android commit <pending>). Under Testing mode with Test Pro access off, expose **Test trial**, default off. When enabled, expand a **Trial day** selector for Day 1–5, mapped to 5, 4, 3, 2 and 1 alarm days remaining. Enabling starts at Day 1. Selecting a day replaces only the separate test-trial record: assign preview access and seed zero to four distinct local dates before today, with no pending/presented milestone, retirement or purchase-resolution state. Do not create fake occurrences, streak/history entries, reset onboarding or change saved alarms. Show the production Home countdown/colors and Keep Pro pill, trial-aware Settings and the single-Save editor, even for a genuine paid owner. Keep trial-test checkout disabled and suppress simulated trial/paywall analytics. Settings and selected days persist across restart. Test Pro access temporarily takes priority; turning it off resumes the test trial. Toggling Testing mode off/on preserves the selection; switching Test trial off/on starts a fresh Day 1.

Successful real alarm completions consume one simulated trial day per distinct local completion date, including today's first completion immediately after selecting a day; duplicates and occurrence replays do not consume another. Alarm Test/practice does not count. At zero, use the same automatic future-alarm conversion and milestone rules as a real preview; ignore genuine paid ownership or billing verification for this simulation. Keep ringing/snoozed snapshots unchanged. The existing saved alarms are used, so confirmed fallbacks can apply at simulated expiry; selecting an earlier day never automatically restores converted routines. Keep the normal preview record isolated throughout selecting/completing/presenting test milestones, and restore normal paid/preview evaluation when testing is off. Re-selecting a day deliberately permits replaying the scenario on today's date. Verify all five selections, restart, day-four completion to day five, same-date duplicates, fifth completion/expiry, fallback validation, real-owner isolation, normal-record preservation and failed-write/in-flight guards.

Trial display refresh (2026-11-02, Android commit <pending>): after asynchronous billing reconciliation, reload the persisted trial when publishing UI state rather than publishing the earlier returned snapshot, which may predate a concurrent alarm completion. Also reload when returning Home from a ringing routine and opening Settings. A completed qualifying alarm must show the saved remaining count without restarting. Android added a focused service-lifecycle regression for selected Day 4 → completion → Day 5 across storage recreation. The separate device report of history updating while the count remains at two even after restart is not reproduced or resolved by these checks; it still requires installed-build/completion-state evidence. References: `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt` and `app/src/test/java/com/lurremcfly/yogaalarm/alarm/AlarmNotificationTest.kt`.

Archived payment-flow testing (2026-11-23, Android commit <pending>). Default development and production builds hide the entire testing section and ignore persisted simulated access and day selections. Development builds now use the public trial enrollment default. Reserve the simulation for an explicitly opted-in QA build. Android enables it only in Debug with `-PpaymentFlowTesting=true`.

Android debug remains a separate package labeled **Yoga Alarm (test)**; the ordinary release omits the testing controls. Android references: `app/build.gradle.kts`, `gradle.properties`, `app/src/main/java/com/lurremcfly/yogaalarm/data/ProTrialStore.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/data/AlarmStore.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/MonetizationTestingSection.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt`, and `docs/monetization-internal-testing.md`.

Additional Android references:
- `app/src/main/java/com/lurremcfly/yogaalarm/model/ProTrial.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/model/AlarmOccurrence.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/data/ProTrialStore.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/data/AlarmOccurrenceStore.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/data/AlarmStorageLock.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/billing/PaidEntitlementCache.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/analytics/MonetizationAnalytics.kt`
- `app/src/analyticsEnabled/java/com/lurremcfly/yogaalarm/analytics/AnalyticsSink.kt`

Required source:
- Read the entire [reviewed monetization implementation plan](docs/monetization-implementation-plan.md), including its review findings, confirmed expiry decision, state transitions, billing prerequisites, measurement limits, and validation matrix. When accessing this queue from the iOS repository, resolve that link against the Android repository, not a similarly named local document.
- The objective is to improve realized revenue while preserving reliable alarms and an intuitive experience. Android and iOS must have matching product rules and observable outcomes, implemented using each platform's native capabilities.
- Treat the plan as the agreed target and the current Android source as evidence of existing behavior, not proof that the proposed changes already work. Recheck the Android implementation/commits as they land; record which revision the iOS plan references.

Mandatory planning-first workflow for the iOS agent:
1. Read the iOS repository's own instructions and inspect its actual onboarding, editor, home, completion, alarm/AlarmKit, persistence, StoreKit, restoration, and analytics code. Review existing uncommitted changes and preserve them. Read the relevant Android files below and existing SYNC-010, SYNC-013, SYNC-016, SYNC-017, SYNC-024, SYNC-026, and SYNC-027 requirements. Do not merely translate the Kotlin plan into Swift terminology.
2. Before editing application code, write a native iOS plan at `docs/monetization-implementation-plan.md` in the iOS repository, or extend an existing equivalent document. Match the depth of the reviewed Android plan: current-code audit with file/symbol evidence; product/parity matrix; concrete file changes; persisted state and migrations; paid/trial/free precedence; completion/occurrence identity; upfront fallback and automatic expiry; purchase and restoration UX; failure/recovery rules; analytics and revenue attribution; staged implementation and rollback; focused tests and real-device acceptance.
3. Verify platform-specific assumptions against current official Apple documentation. In particular, determine how already-scheduled system alarm configuration and sounds can adopt the confirmed fallback, how ringing/snoozed occurrences retain their configuration, what executes while suspended/terminated, and how transaction updates, verification, pending purchases, cancellation, expiry, refunds/revocation, and offline access are handled. Record unsupported behavior and a proposed native alternative explicitly; do not claim parity from source inspection or silently weaken the agreed behavior.
4. Review the native plan against the actual iOS code before implementation. Use a separate focused review where useful. Walk through the lifecycle, persistence, payment, and UX cases below; resolve material contradictions and identify external configuration dependencies. Keep routine implementation decisions autonomous, but surface any product change required by an iOS constraint instead of inventing a different monetization policy.
5. Only after that written plan and its review are complete, implement in small, testable stages. Reuse existing iOS abstractions and avoid unrelated refactoring. Update the native plan when implementation evidence changes it. Do not substitute a generic checklist or an Android copy for the native audit.

Required observable parity:
- Use the existing Pro product name. Give eligible new users full feature access for five successful real-alarm completions on distinct local dates, with no card, calendar deadline, consecutive-day requirement, or automatic charge. Any time of day qualifies. Practice/tests, stopping, permission failures, missed alarms and snoozing alone consume nothing; successfully completing a snoozed real occurrence can count. Multiple completions on the same date consume at most one allowance. Do not derive the trial count from the streak. Existing users and restored purchasers follow the enrollment/ownership rules in the plan.
- Keep purchases available during the preview and paid ownership separate from trial feature access. Preserve valid paid access and suppress trial offers for paid owners. Retiring a trial after purchase must not worsen offline access, and later subscription expiry/refund must not restart a retired trial. Pending payment is not ownership and must not permit a second competing checkout.
- Keep the USD reference prices at $7.99 monthly, $19.99 yearly, and $29.99 lifetime for the initial experiment. Display App Store-localized prices and native renewal/one-time terms. Feature lifetime first and initially select it after the catalog attempt settles; preserve explicit selection through partial failures, refresh, and checkout. Map the existing native catalog correctly rather than copying Google Play identifiers. Do not introduce a StoreKit subscription free trial for this app-managed preview.
- Free retains unlimited alarms, three poses at 20 seconds each, four pose choices (Mountain, Warrior II, Tree, Squat), and two sounds (Sunbird Morning Call, Morning Temple Call). Pro/trial unlocks the current nine poses, 1–10 pose routines, holds of 5/10/15/20/30/45/60 seconds, and all ten sounds. Preserve core alarm, snooze, vibration, emergency-stop, and streak behavior. Refer to the Android catalog for exact names/assets and any subsequent accepted catalog changes.
- During setup, explain the preview without a compulsory paywall and expose paid choices to trial users. Preserve the simple default and guided three-pose teaching sequence. Provide an optional path to customize length/timing. A single Save derives the positional free fallback automatically. This must work when onboarding is skipped as well.
- During the preview, update the Home countdown after each qualifying day. Days two and four have no separate prompt. After day five, remove the countdown and defer the expiry offer until a plan is purchasable and Home is safely foregrounded and unlocked after dismissal.
- **Confirmed expiry policy:** immediately after the fifth qualifying completion, future occurrences use the automatic free projection of the latest saved customization unless the user has paid access. Closing/swiping away the paywall does not extend Pro. A later normal occurrence on that same date uses the fallback; a previously ringing or snoozed occurrence keeps its original configuration. This replaces the older indefinite manual-downgrade proposal. Do not switch unfamiliar poses/sounds silently, disable alarms, reset streaks, or put checkout in the dismissal path.
- Persist original trial customization and merge fallback/restoration into current saved data without altering schedule, enabled state, ordering, or unrelated edits. Preserve one-shot auto-disable and deleted alarms. Reconcile open drafts/pickers safely. After a later purchase keep the currently saved routine.
- Distinguish a recurring alarm's new occurrence from reattachment to an old occurrence. Retain occurrence identity and configuration through snooze/notification handoff, and a terminal outcome through process recreation. A completed alarm must not re-ring, and tomorrow's occurrence must not reuse yesterday's COMPLETE state. Use one captured completion time for trial and streak bookkeeping. Adapt storage and lifecycle handling natively; Android process/service APIs are not iOS requirements.
- Preserve native notification Start behavior from SYNC-027 and platform-supported alarm priority if a new alarm arrives during app or store UI. No analytics/network operation may delay alarm delivery or dismissal. Document iOS limitations and verify device behavior rather than assuming Android's execution model applies.
- Match experiment rules and event meanings, including stable new-user assignment, the same initial prices/paywall in both arms, actual offer exposure, and first-launch denominators. Keep platform results separately inspectable. Do not count restores as sales, exclude treatment-generated purchases from cohorts, or double-count automatic/custom revenue events. Distinguish provisional gross signals from verified net revenue/refunds. Audit native analytics collection and update actual privacy disclosures/store declarations before enabling it; never transmit camera frames, landmarks, routine contents, alarm names/times, or purchase secrets as analytics.

Relation to existing entries:
- For this monetization work, the new lifetime-first default and paid-versus-trial feature-access distinction supersede the yearly-first/store-only feature-access wording in SYNC-010. Verified ownership, restore, pending-payment safeguards, transaction completion and paid-owner purchase blocking remain required. The legitimate bounded product preview does not authorize restoring a debug/Test Pro bypass.
- Trial-enabled catalog choices supersede the free-only guided selection in SYNC-016 for eligible trial users. Preserve its unrelated navigation, permission, practice and accessibility behavior. Keep SYNC-013's duration choices and SYNC-024's fourth free pose.
- Do not mark older entries or this entry complete merely because the native plan exists. Keep the existing implementation history and checklists intact.

Important Android references (repository-relative):
- `docs/monetization-implementation-plan.md`
- `docs/play-billing-setup.md`
- `app/src/main/java/com/lurremcfly/yogaalarm/model/AlarmConfig.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/model/ProPlan.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/data/AlarmStore.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/data/WakeProgressStore.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/billing/PlayBillingManager.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/billing/PurchaseVerifier.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/Onboarding.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineRoute.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineViewModel.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/MainActivity.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmReceiver.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmForegroundService.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmScheduler.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/alarm/SnoozeReceiver.kt`

iOS implementation update (2026-10-31, working tree): The native plan and review are recorded in the iOS repository at `docs/monetization-implementation-plan.md`. The update covers the trial countdown, expired-alarm repair and fallback migration, StoreKit evidence/reconnect, gated QA controls and occurrence replay. Public enrollment and monetization testing default off. Keep this entry Pending for Xcode/StoreKit, real-device and measurement acceptance.

iOS implementation update (2026-11-01, working tree): Runtime Testing mode, Test Pro access and isolated Test trial Day 1–5 selection replace QA-only controls in every build. Atomic settings and real completion writes preserve the normal preview. UI, customization saves and restoration share effective access. Genuine StoreKit ownership is retained and simulated checkout is disabled. Syntax/project/configuration checks passed and regression tests were authored. Xcode, XCTest, StoreKit and device acceptance remain pending.

Planning and implementation acceptance:
- [ ] Verify a fresh public-configured iOS install has no testing menu. Then enable the non-paying and expiry overrides in a QA build and install a public-configured build over it with app data preserved. Verify the menu is absent, both overrides are ignored, and access matches current StoreKit ownership or valid cached access. Test the QA switch independently with preview days remaining and after expiry.
- [x] Native iOS code audit and full written plan completed; Android source/plan revision and native file mapping recorded.
- [x] Native plan independently/self-reviewed against concrete lifecycle, data, purchase and UX cases; material contradictions resolved and platform gaps explicitly recorded before implementation.
- [ ] Native feature implementation and migration follow the confirmed parity rules; unrelated existing work preserved.
- [ ] Focused native tests cover repeated same-day completions, skipped days, midnight/timezone/replay, tests versus fired alarms, migration/restoration, expiry versus purchase, partial catalog/pending verification, stale writes/drafts, missing fallback recovery, and idempotent completion/transaction handling.
- [ ] StoreKit tests and real-device acceptance cover purchase/restore/deferred approval/cancel/expiry/refund, purchase then offline cold start, lock screen and process recreation, completed-screen reopening, next recurring occurrence, pending snooze across expiry, notification Start/permission flow, overlapping alarm/store UI, and small-screen/Dynamic Type/VoiceOver behavior.
- [ ] On-device checks confirm that the exact upfront-approved fallback reaches future system/app alarms and sounds even across the platform states the implementation claims to support; active/snoozed occurrences remain unchanged. Any unsupported state is disclosed and resolved before claiming parity.
- [ ] Measurement delivery and transaction attribution verified; privacy/store disclosures reflect the actual build. Source checks alone are not evidence of runtime behavior or revenue improvement.
- [ ] Record executed checks versus authored/unrun tests and remaining risks. Keep this entry Pending until iOS behavior is implemented and verified; then move the entire entry to Completed. Replace the Android commit placeholder only when the corresponding implementation hash is available.

### SYNC-027 — Notification Start opens the camera directly

Status: pending
Date: 2026-10-28
Android commit: <pending>

Changes:
- Tapping Start in any active-alarm notification layout opens the camera/routine flow without requiring a second Start tap on the fullscreen ringing screen. Apply this by default to all alarms; there is no new setting.
- Once the current alarm screen is visible, withdraw its wake-up banner so it cannot cover the camera, including after unlocking or returning to the app. Keep ongoing alarm controls available in the notification center where supported. A later alarm still gets its own wake-up alert.
- With camera permission already granted, enter the camera immediately. Otherwise request permission once; granting continues into the camera, and denial retains the existing ringing/permission-recovery screen. Repeated Start taps while permission is pending must not open duplicate prompts.
- If a previous grant expires or resets, request camera access again whenever the OS permits a prompt. Route to system settings only when the OS requires it.
- Automatic fullscreen presentation and tapping the notification body still open the ringing screen with its Start button. Only explicit Start activation requests the camera. Stop, snooze, sound/vibration and routine completion behavior remain unchanged.
- Handle Start when the app is closed, backgrounded or already showing the same alarm. Scope the pending request to its alarm, preserve it across recreation until handled, and consume it once. Recreation/service updates must not replay a handled request, and repeated Start must not reset an ongoing routine. Explicit Start counts as activity for the ten-minute inactivity limit (SYNC-026).

Android references:
- `app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmForegroundService.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmScheduler.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/MainActivity.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineRoute.kt`
- `app/src/test/java/com/lurremcfly/yogaalarm/alarm/AlarmNotificationTest.kt`

Acceptance:
- Test notification Start with the app closed, backgrounded and already on the ringing screen, including locked-screen presentation and all notification layouts. One Start tap enters the camera when permission is granted.
- Verify permission grant, denial, repeated taps while the prompt is open, and recreation before/after handling. Grant continues automatically; denial allows recovery; recreation does not reopen a handled prompt or reset routine progress.
- Verify automatic fullscreen/body-tap presentation still requires Start, snooze counts survive handoff, and notification Start resets the inactivity deadline after service binding.

### SYNC-026 — Stop unattended alarms and report missed ringing

Status: pending
Date: 2026-10-27
Android commit: <pending>


iOS implementation progress (2026-10-27; source only, not verified parity):
- Scope clarification: this is a backup inactivity safeguard alongside AlarmKit. AlarmKit remains responsible for scheduling and firing system alarms; the watchdog does not schedule fallback alarm delivery. A native stop before handoff cancels its watchdog without a missed report.
- [x] Shared monotonic ten-minute inactivity monitor; actual touches, explicit Start (including accessibility) and earned progress extend the window. Rebinding, scene changes, volume and camera frames without progress do not.
- [x] Stop/close the active app presentation without wake credit or emergency-pass use; reuse occurrence cleanup for one-shot consumption and recurring-schedule preservation. Cancel on Stop/Snooze/completion; stop the prior native alarm before replacement, retain its monitor if that stop fails, and retry failed occurrence cleanup during reconciliation.
- [x] Silent/passive per-alarm missed notifications report total elapsed duration and local start/end times, use no alarm-routing payload, and support notification permission separately through the existing Notifications setup action. Fired app-owned audio may continue in the background; practice audio still pauses.
- [x] Authored 17 deterministic monitor tests and two product-experience regressions; added Stop/Snooze cancellation assertions. Whitespace, plist and project-membership checks pass; Swift/Xcode are unavailable on this Linux host, so no native compilation or XCTest execution is claimed.
- [ ] Verify iPhone audio/background/lifecycle/notification acceptance, all action/cancellation cases, silent/vibration-only schedules and local 12/24-hour clocks including midnight.
- [ ] Verify the backup watchdog within native execution limits: public AlarmKit configuration has no alert-expiry parameter or guaranteed background firing callback. Monitoring starts when running app code observes alerting, or the fired route opens; a late observation cannot establish actual ringing start. Existing deadlines are checked on resume, and reports are posted only after successful stop. Never-opened/suspended/terminated app enforcement at the exact ten-minute deadline is not guaranteed. Keep SYNC-026 Pending until native acceptance.

Changes:
- Apply a fixed ten-minute inactivity limit to every fired alarm, including silent/vibration-only alarms and alarms with Stop disabled. No new setting is added. Start the window when ringing begins; reset it on an actual touch in the alarm/routine screen, explicit Start activation (including accessibility), or newly earned routine progress. Automatic screen presentation, notification popup dismissal/restoration, screen recreation/rebinding, volume updates and camera frames without progress do not reset it. Longer routines remain active while the user continues earning progress; an abandoned routine times out ten minutes after its last activity.
- On timeout, stop sound and vibration, release playback/wake resources, remove the active alarm controls and close its alarm/routine presentation. Treat this as missed, with no routine completion, successful wake-up credit or emergency-pass use. Keep the normal repeating-alarm schedule and one-shot disable behavior. Stop, snooze, completion, service destruction and replacement by a different alarm cancel the old timer. A snoozed occurrence starts a fresh window when it rings again.
- Leave a silent, dismissible notification titled “Missed alarm: [alarm name]”. Expanded text: “Rang for [total minutes] minutes ([start time]–[end time]). Stopped automatically after 10 minutes without activity.” Report the whole ringing interval, including activity extensions, using elapsed time for duration and the user's local 12/24-hour format for the start/end wall-clock times. Midnight crossings display both local times. Tapping opens the app normally and must not restart the missed alarm. Keep one missed notification per alarm (a later missed occurrence of that same alarm replaces it); different alarms can retain separate notifications. Respect notification permission/channel settings; playback still stops when notifications are blocked.
- Android uses the existing foreground service and a separate low-importance “Missed alarms” channel with sound/vibration disabled. A service recreation that actually restarts playback starts a fresh inactivity window; re-delivery to the already active service does not extend it. Implement the native iOS equivalent within its alarm/background execution constraints.

Android references:
- `app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmForegroundService.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineRoute.kt`
- `app/src/main/res/values/notification.xml`
- `app/src/test/java/com/lurremcfly/yogaalarm/alarm/AlarmNotificationTest.kt`

Acceptance:
- Leave an alarm untouched on a locked/backgrounded phone: it continues before ten minutes, then stops sound/vibration and leaves the correct silent notification and times. Repeat with Stop disabled, vibration-only, silent, blocked notifications, 12/24-hour clocks and a midnight crossing.
- Touch the alarm at minute nine or keep earning routine progress beyond ten minutes: ringing remains active until ten minutes after the last activity. Leave the started routine idle and verify it then stops. Automatic screen opening, notification dismissal, rebinding and camera frames without progress must not postpone the timeout.
- Stop, snooze or complete before the deadline; verify no missed notification appears. Replace an active alarm, repeat the same-alarm start intent, destroy/recreate the service and verify the cancellation/restart rules above. Tap the missed notification and verify it opens home without ringing or awarding completion credit.

### SYNC-025 — Drag pose cards to reorder a routine

Status: pending
Date: 2026-10-26
Android commit: <pending>

Changes:
- In the alarm editor, long-press any pose card and drag it vertically to move the entire routine step, using the same haptic, lift and drop feedback as alarm-card reordering. Shift surrounding cards as it passes them and scroll continuously near the visible top/bottom edges, leaving room for the fixed editor actions.
- Keep each selected pose, hold duration and horizontal carousel state attached to its card, including duplicate poses. Recompute the top-left labels from the current order so they always read POSE 1, POSE 2, etc. Swiping a carousel, changing duration or trying a pose after reordering must affect the card at its new position.
- Apply the order to the current draft immediately, including Test full routine; Save persists it and Cancel discards it. Canceling an active drag restores the order from before that gesture. Holding/releasing without moving does not change the routine. Provide accessibility actions to move each card up/down where a neighboring position exists.
- Enable reordering for free and Pro routines; preserve the existing free three-slot restriction, Pro one-to-ten-slot limits, hold durations, add-at-bottom behavior and automatic scrolling after Add pose. Disable reordering during guided onboarding. Dragging does not delete poses.

Android references:
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt`

Acceptance:
- Add a pose, drag it from the bottom to the middle/top and back across offscreen cards; verify edge scrolling, lift/drop feedback and consecutive labels. Repeat with duplicate poses and different durations, a single-card Pro routine and ten cards.
- After reordering, swipe a moved carousel, change its duration and use Try pose/Test full routine; verify the correct card and sequence. Save/reopen and check persistence; cancel an edit and check the saved routine remains intact. Interrupt a drag and verify the original order returns.
- Verify normal vertical scrolling, horizontal carousel swipes, duration/Try pose taps, accessible Move up/down, Add/Remove pose and guided onboarding retain their expected behavior in portrait, landscape and larger text.

### SYNC-024 — Free held Squat pose

Status: pending
Date: 2026-10-25
Updated: 2026-10-27
Android commit: <pending>

Changes:
- Add `SQUAT`, displayed as “Squat”, as the fourth free pose after Tree. All users can select it in each of the three free routine slots, including guided setup, save/reopen it, practise it and use it in an alarm routine without a subscription. It is a held deep yoga squat (Malasana), facing the camera with wide knees, hips at or slightly below knee height, an upright or modestly forward-leaning torso, and hands at the chest. It does not count repetitions. Frontal behavior replaces the original side-view requirements so the user can watch the screen.
- Keep the default Mountain → Warrior II → Tree routine and all existing saved routines. Free routines still have three slots and fixed 20-second holds; practice still uses five seconds. Pro retains the existing hold durations and routine length limits. Onboarding says “Swipe to explore your available poses.” (2026-11-11 wording update; see SYNC-016.)
- Replace the Squat artwork and camera guide with a symmetric front-facing deep squat. Instruction: “Face the camera, lower your hips between wide knees and bring your hands to your chest”. Anchor the guide to the shoulder/hip midpoints and shoulder width, like other frontal poses; do not use side selection or facing-direction flipping.
- Match the Squat illustration to the rest of the pose library: a plain face with no eyes, eyebrows, nose or mouth, simple shading, and the same character/head scale as Warrior II and Triangle. The compact squat occupies less of its square image than standing poses. Reuse the supplied `pose_squat.webp` composition, including its transparent padding; do not crop the artwork or enlarge the figure to fill its card. Apply the updated artwork everywhere Squat appears, including selection, practice and the routine header. This is an artwork adjustment only; detection, timers and free access retain the behavior described here.
- Require both shoulders, hips, knees and ankles, plus at least one wrist. Head and elbows are optional, and either wrist may be hidden where prayer hands overlap. Required landmarks need visibility and presence >=0.38 and normalized coordinates within -0.08...1.08. Prompt for the first missing group: “Face the camera and bring both shoulders into view”, “Tilt the phone to include your hips”, “Tilt the phone to include both knees”, “Tilt the phone to include both feet”, or “Bring your hands to your chest in view”. When framed, say “Keep facing the camera with both knees and feet in view”.
- Use 2D image landmarks with shoulder/hip midpoints, torso scale = their Euclidean distance (minimum 0.08), and shoulder width = absolute shoulder x separation (minimum 0.05). Frontal knee angles are foreshortened and must not be used as a side-view depth gate. Score the minimum of six requirements, clamping to 0...1 and interpolating linearly: (1) maximum of left/right (knee.y - hip.y) / torso scores 1 at <=0.1 and 0 at >=0.6; (2) knee x separation / shoulder width scores 0 at <=0.85 and 1 at >=1.35; (3) upright torso uses the minimum of vertical shoulder-to-hip drop / torso (0 at <=0.45, 1 at >=0.8) and absolute midpoint x offset / shoulder width (1 at <=0.2, 0 at >=0.8); (4) choose the best visible wrist, each scored as the minimum of absolute wrist x offset from shoulder midpoint / shoulder width (1 at <=0.3, 0 at >=0.8) and wrist y offset below shoulder midpoint / torso (0 outside -0.4...0.95, 1 throughout -0.15...0.55, linear ramps); (5) minimum of left/right (ankle.y - knee.y) / torso scores 0 at <=0.05 and 1 at >=0.35; (6) minimum of left/right (ankle.y - hip.y) / torso scores 0 at <=-0.1 and 1 at >=0.15. The last requirement is more tolerant of low camera angles than the former side-view scorer, while rejecting floor sitting with hips level with the feet.
- Reuse existing detection and hold behavior: enter at score >=0.68 for 300 ms; exit below 0.58 for 450 ms; an interrupted hold retains earned time. No global threshold or timer changes. Synthetic-landmark tests cover frontal holds, a low-camera projection with knees above hips, either wrist occluded, head/elbows occluded, mirroring, translation/scale, required landmark confidence and negative postures. Device calibration remains required: 2D landmarks cannot reliably distinguish a hidden seat/support, verify heel contact or verify exact palm contact.

Android references:
- `app/src/main/java/com/lurremcfly/yogaalarm/model/AlarmConfig.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/model/PoseScoring.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/model/PoseDetectionGate.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineCameraScreen.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmTheme.kt`
- `app/src/main/java/com/lurremcfly/yogaalarm/ui/Onboarding.kt`
- `app/src/main/res/drawable-nodpi/pose_squat.webp`
- `app/src/test/java/com/lurremcfly/yogaalarm/model/SidePoseScoringTest.kt`
- `app/src/test/java/com/lurremcfly/yogaalarm/model/SquatScoringTest.kt`
- `app/src/test/java/com/lurremcfly/yogaalarm/model/PoseFramingHintTest.kt`
- `app/src/test/java/com/lurremcfly/yogaalarm/model/AlarmDraftTest.kt`

Acceptance:
- Without Pro, choose Squat in guided setup and the normal editor, save/reopen it, practise it and complete a routine containing it. Confirm the existing three-pose defaults, free duration restrictions and Pro poses remain correct.
- On a device, face the screen in a deep squat and check front/back camera, mirroring, low phone angles, either wrist hidden, missing shoulders/hips/knees/feet, readable phone distance, varied body proportions and lighting. Verify the frontal artwork/guide, prompts, pause/resume, countdown, audio fade and transition to/from another pose. Screenshots provided on 2026-10-26 show the desired frontal pose and an unsuccessful side-view hold; they do not include raw landmark confidence or scores.
- Confirm standing, shallow bends, a straight leg, narrow-knee sitting, floor sitting, pronounced sideways lean and overhead/dropped/wide Goddess hands do not advance the hold. Tune thresholds with real-camera samples if needed before marking verified.

### SYNC-023 — Readable countdown on bright camera backgrounds

Status: pending
Date: 2026-10-24
Android commit: <pending>

Changes:
- Show a centered black circle at 60% opacity behind the routine countdown, matching the progress ring's 144 dp diameter. The camera remains visible through the circle while the white numbers stay readable on bright backgrounds.
- Keep the circle visible during holding, paused and transition phases, behind the numbers or transition checkmark, progress ring and completion glow. It scales with the existing timer pulse in both portrait and compact landscape layouts. No setting is required.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineCameraScreen.kt

iOS acceptance checks:
- View holding, paused and transition states against bright and dark camera backgrounds in portrait and landscape. Confirm the circle remains centered beneath the ring and the numbers/checkmark, with existing animations and timing preserved.

### SYNC-022 — Expandable streak history and personal best

Status: pending
Date: 2026-10-24
Android commit: <pending>

Changes:
- Tap the home streak header to extend the same card downward in the alarm list, pushing alarms and readiness cards below it. Tap the header again to collapse. This works with a zero streak and is available without Pro. Keep the existing compact recent-day strip while collapsed; show current streak, Personal best and a collapse chevron at the top while expanded. Preserve the automatic earned-count/flame animation.
- Start collapsed with 3 months selected. Put a 1 month / 3 months / 1 year selector at the bottom. All ranges use the same 130 dp chart height, keeping the whole expanded card approximately 300 dp tall and keeping alarms in place when switching ranges. Allow the home list to scroll on short screens. Restore expansion/range through native saved UI state and respect reduced-motion settings when resizing.
- The monthly view is the current calendar month, with weekday labels and colored cells but **no day numbers**. Three months covers the current month plus the preceding two, in a weekly heatmap. One year covers the current month plus the preceding eleven, as twelve miniature monthly grids in four columns and three rows. Show month/range labels, respect the user's Monday/Sunday week-start setting, and keep month offsets correct across years, leap days and six-row months.
- Green means yoga completed; yellow means an elapsed unscheduled day that preserves an existing streak. Yellow days do not increment the count. A scheduled day without completion becomes a neutral missed day only after that day ends. Future dates are pale and must never appear completed/rested. Dates with no recorded history are neutral rather than invented successes or misses. Expose date/status descriptions to accessibility, with accessible expansion and range controls.
- Retain completed and scheduled dates from the first day of the month eleven months before today through the current month, rather than pruning after four days. Evaluate overdue scheduled days before pruning, and continue using the existing scheduled-day reset, one-completion-per-day and emergency-stop rules. Derive historical rest-day runs from retained completions/scheduled days, preserving earlier rest days even after a later missed alarm breaks the streak.
- Persist Personal best independently of retained dates. Seed it from the saved current streak on upgrade, preserve it when the current streak resets or history ages out, and increase it only when a larger count is earned. Previously discarded activity and historical personal bests cannot be recovered; retain the existing limited recent-marker migration without manufacturing a year of history.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/StreakHistory.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/main/java/com/lurremcfly/yogaalarm/model/WakeProgress.kt
- app/src/main/java/com/lurremcfly/yogaalarm/data/WakeProgressStore.kt
- app/src/test/java/com/lurremcfly/yogaalarm/model/WakeProgressTest.kt

iOS acceptance checks:
- Open/collapse from zero and nonzero streaks. Switch all three ranges and verify equal chart heights, stationary alarms, no monthly numbers, week-start preferences, accessibility, reduced motion and short-screen scrolling.
- Check December/January, leap February and six-row months. Verify completion beats rest, unknown/future/today-pending states, historical rest runs interrupted by missed scheduled days, and retention at the twelve-month calendar boundary.
- Relaunch after earning a new best, resetting a streak and pruning old history. Upgrade existing data and verify the saved count seeds best without fabricating old activity. Re-run scheduled-alarm, repeat completion and emergency-pass regressions.

### SYNC-021 — Drag alarms to reorder or delete them

Status: pending
Date: 2026-10-24
Android commit: <pending>

Changes:
- Long-press an alarm card, then drag vertically to change its position. Lift the held card slightly (2% scale and a soft shadow), provide long-press haptic feedback, and keep it above neighboring cards. Animate other cards into their new slots with a spring; spring the released card into place and remove its lift.
- Scroll the list continuously when a dragged card reaches the top or bottom edge so alarms beyond the visible screen can be reached. Keep the viewport steady as the first visible alarm changes position, and account for the fixed bottom action. Headers, streak and permission cards cannot be reordered.
- Save the final order on release and preserve it across app restarts, alarm edits and enable/disable changes. New alarms append to the list. Reordering changes presentation order only: retain every alarm's settings, enabled state, scheduled occurrence and pending snooze; do not reschedule alarms.
- While holding an alarm, replace the bottom + Add alarm pill with a red Delete alarm target and white trash icon/text. When the dragging finger enters that target, darken its red, add a white outline and provide haptic feedback. Keep the target visible above the held card. Pause reordering and edge scrolling while hovering over Delete.
- Delete only when a deliberate drag is released with the finger inside the visible Delete target. Reuse the existing deletion behavior, including cancellation of that alarm and its pending snooze. Releasing elsewhere saves the reordered position; entering Delete and then moving away must not delete. Restore + Add alarm when the gesture ends. Canceling a drag restores the prior order and never deletes. A single alarm can still be dragged to Delete even though it cannot be reordered.
- Remove the former long-press action popup, including its Turn on/off action; this supersedes the popup placement described in SYNC-012. Holding and releasing without dragging does nothing. Normal taps edit an alarm, normal swipes scroll, and card switches retain enable/disable behavior. Tapping the bottom target while dragging must not add an alarm or delete one. Disable drag/reorder/delete during guided onboarding.
- Offer accessible Move up / Move down actions only where that move is available, and a direct Delete alarm action so deletion does not require a drag gesture.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/main/java/com/lurremcfly/yogaalarm/data/AlarmStore.kt

iOS acceptance checks:
- Drag the first alarm to the last position and back with several screenfuls of alarms. Verify lift, neighboring-card animation, edge scrolling, final placement, cancellation, and replacement/restoration of the bottom action.
- Drag onto Delete and release; verify only the held alarm is deleted and its scheduling/snooze is canceled. Enter and leave Delete before releasing elsewhere; verify no deletion. Cancel while over Delete; verify no deletion or order change. Check the target's highlight, hit area, safe areas, visibility above the dragged card, and single/last-alarm deletion.
- Relaunch, edit/toggle an alarm, add/delete an alarm, and confirm the remaining custom order persists without changing other alarms' delivery or snooze behavior. Check large text, reduced motion, VoiceOver move/delete actions, normal scrolling, and that holding and releasing no longer opens a popup.

### SYNC-020 — Scroll to the newly added pose

Status: pending
Date: 2026-10-24
Android commit: <pending>

Changes:
- After a successful + Add pose action, wait for the new card and its surrounding spacing to be laid out, then smoothly scroll the editor to its new bottom (Android: 300 ms). When already at the bottom, the scroll distance equals the newly added card plus its spacing/border area; the pose controls remain reachable above the fixed Save/Cancel bar.
- Measure the actual content rather than assuming a fixed card height. If all content fits, no scrolling is needed. Rapid repeated additions must settle at the latest bottom. Respect native reduced-motion settings.
- Preserve existing access and limits: adding requires Pro, free users open the upgrade flow, and routines contain at most ten poses. Opening the editor, changing a pose/duration, removing a pose, opening the paywall or attempting to add at the limit must not trigger this new auto-scroll.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt

iOS acceptance checks:
- Add one or several poses from the bottom and verify each new card and its full spacing are accounted for. Check short/tall screens, large text, the ten-pose limit, the free-user upgrade flow and disabled animations.

### SYNC-019 — Enable alarms when saving from the editor

Status: pending
Date: 2026-10-23
Android commit: <pending>

2026-11-22 update (commit <pending>). Saving and registering the next alarm must survive leaving the editor. If interrupted, recover the saved request. Retry repeats the user's last requested action, including switching off. A failed save or toggle must leave streak history consistent with the previously committed alarm. See `app/src/main/java/com/lurremcfly/yogaalarm/data/AlarmStore.kt` and `app/src/main/java/com/lurremcfly/yogaalarm/data/WakeProgressStore.kt`.

2026-11-10 Android update (commit <pending>). Show “Alarm is being scheduled” while the request runs and “Alarm needs attention” with Retry on failure. Persist the repair request across restart. Report “saved and switched off” only after the disabled record commits. Retry uses the latest alarm and enables it on success. Switching off or selecting Keep off on a failed alarm clears repair. Preserve ringing and snoozed occurrences during retry and permission recovery. See `app/src/main/java/com/lurremcfly/yogaalarm/data/AlarmStore.kt` and `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt`.

iOS implementation progress (2026-10-23):
- [x] `AlarmEditorView.actionBar` explicitly enables both new and edited alarms on Save; Cancel and home toggles retain their separate paths.
- [ ] Apply the scheduling-failure fallback to normal editor Save as well as guided Save. `AlarmHomeView` currently passes `disableOnSchedulingFailure: isGuidedSave`; normal failure can leave the persisted alarm enabled and needing repair.
- [ ] Verify disabled unchanged/edited alarms, new alarms, guided Save, Cancel, home disable and permission/scheduling failure on iOS.

Changes:
- Save in the alarm editor enables and schedules both new and existing alarms, including previously disabled alarms, even when no other settings changed. This also applies to the guided onboarding Save action.
- Preserve the existing scheduling-failure behavior: if scheduling fails, save the alarm switched off and show the existing permission guidance. The home-screen switch can still explicitly disable an alarm; canceling the editor leaves its enabled state unchanged.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt

iOS acceptance checks:
- Open a disabled alarm and tap Save, with and without editing settings; confirm it is enabled and its next occurrence is scheduled. Verify new alarms and onboarding Save also enable the alarm.
- Confirm Cancel preserves a disabled alarm, the home switch can disable it, and scheduling failure leaves it switched off with accurate feedback.

### SYNC-018 — Safe areas and resizable routine screens

Status: pending
Date: 2026-10-17
Android commit: <pending>

iOS implementation progress (2026-10-23):
- [x] Session-owned routine progress, camera reacquisition on resume, monotonic completion deadline, scrollable normal completion, bounded onboarding content and light/dark presentation are present.
- [ ] Enable supported rotation/resizing: `Info.plist` remains portrait-only and `CameraPreview`/`CameraPipeline` hard-code 90-degree camera rotation.
- [ ] Make camera preparation scrollable and implement the compact 40%/60% routine layout; the active routine still uses fixed vertical stacks.
- [ ] Let the editor time picker scroll away below 600 points of usable height; it remains pinned regardless of height.
- [ ] Verify all safe areas, large-text/keyboard reachability, rotation/progress preservation, preview alignment (including 180 degrees), completion and alarm-launch isolation on device.

Changes:
- Support portrait, landscape and resizing on phones and larger screens. Keep interactive controls clear of top, bottom and side safe areas, including display cutouts and the keyboard. Screen backgrounds continue behind system bars; use dark system icons on light app screens and light icons during camera/routine presentation, restoring the prior appearance on exit.
- Make camera-ready controls a scrollable column so permission/start, snooze, stop and emergency-stop actions remain reachable in short windows and with large text. Preserve existing availability rules, snooze limits and emergency-stop confirmation behavior.
- In a routine window shorter than 600 dp and wider than it is tall, place the pose header in the left 40% and scrollable countdown/feedback/actions in the right 60%. Use a compact 72 dp pose glyph below Back/Stop so the controls cannot collide at narrow widths. Otherwise retain the 96 dp top glyph and bottom feedback, limiting the feedback height using the measured header height so it can scroll without covering the header at larger text sizes. Keep the camera preview and overlays behind the controls.
- Make the completion footer scrollable below the back control in short windows. Preserve greetings, streak presentation, Done and the existing ten-second completion wake deadline.
- Let the editor time picker scroll away when usable height, excluding safe areas and the keyboard, is shorter than 600 dp; retain its existing pinned behavior in taller windows. Keep draft edits and the current onboarding step through orientation changes. Bound full-page onboarding content to a readable 640 dp width and preserve scrolling and keyboard access.
- Rotation/resizing must preserve accumulated pose hold time, the active pose, snooze count and completion state. Reacquire camera tracking after interruption; do not replay a previously handled alarm launch or restart a completed routine. Refresh the preview crop and orientation, including a 180-degree rotation without a size change, while retaining selfie mirroring and aligned pose overlays.
- Keep all pose thresholds, routine durations, alarm scheduling, sound selection and purchase behavior unchanged. The Android Fragment/Gradle updates and Android-specific camera APIs need no iOS implementation.

Relevant Android files:
- app/src/main/AndroidManifest.xml
- app/src/main/java/com/lurremcfly/yogaalarm/MainActivity.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/Onboarding.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineRoute.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineCameraScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/camera/PoseCameraController.kt

iOS acceptance checks:
- Check phone and tablet portrait/landscape, live resizing, large text, side safe areas and keyboard-open editing/onboarding; all controls remain reachable without overlap.
- Rotate during camera startup, holding, transition and completion; preserve progress and completion deadline, with no duplicate alarm presentation or completion credit.
- Check camera alignment after resizing and 180-degree rotation. Confirm snooze, stop, emergency stop, camera retry and Done retain their existing behavior.
- Verify readable system icons on light screens and dark routine screens and after leaving the routine.

### SYNC-017 — Structured Settings and configurable first day of week

Status: pending
Date: 2026-10-17
Android commit: <pending>

iOS implementation progress (2026-10-23):
- [x] `AlarmSettingsView` has grouped cards, full-width help/privacy actions, version footer, subscription management and lifetime assurances.
- [x] Settings/editor share persisted `first_day_of_week`, defaulting to Monday. `FirstDayOfWeek.orderedDays` changes display order while canonical weekday IDs and selections remain unchanged; a Sunday-first scheduling regression is authored in `ProductAlarmSchedulingTests.swift`.
- [ ] Increase the M/S selector's minimum touch height from 44 to 48 points.
- [ ] Verify persistence/restart, guided day order, mutually exclusive VoiceOver selection, larger text and all purchase states on iOS.

Changes:
- Restyle the scrollable Settings sheet with the app's cream background, white rounded cards, subtle borders, forest text/actions, and lime selection highlights. Group content into Preferences, Yoga Alarm Pro, and Help & info, with the muted app version below the cards. Help and privacy use full-width rows; preserve their existing destinations.
- Add a free, app-wide “First day of week” setting with mutually exclusive Monday and Sunday options. Default to Monday for new and existing installations regardless of locale. Save changes immediately and retain the preference across restarts.
- Keep “First day of week” and a compact M / S pill selector in one row. Use a lime highlight for the selected option, full Monday/Sunday accessibility labels and mutually exclusive selection semantics. Preserve at least 48-point touch targets and let the label wrap and the sheet scroll at larger text sizes.
- Keep free, lifetime and subscription Pro states in a dedicated card. Free users see Get Pro; lifetime users see permanent-access information. Consolidate renewal/end-date and cancellation actions into one “Manage subscription” button opening the existing platform subscription management destination. Explain automatic renewal or canceled renewal and where to find the relevant date; retain paid-period access and lifetime-access assurances. Show management whenever a subscription entitlement or known renewal state exists, including a lifetime user with a separate subscription.
- Order the repeat-day picker Monday–Sunday or Sunday–Saturday according to the preference when creating or editing an alarm, including the guided setup tour and replay.
- Change display order only: preserve selected weekdays, weekday defaults (Monday–Friday), existing alarms, and scheduled firing days. Keep canonical weekday IDs Monday = 1 through Sunday = 7; selecting the first item in Sunday-first mode selects Sunday, not Monday. Selecting no days continues to use the existing one-time alarm behavior.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt

iOS acceptance checks:
- Verify Monday is initially selected; switch to Sunday, reopen Settings and restart the app, and confirm the preference persists.
- Create and edit alarms in both modes; verify day order, selected-day highlights, Sunday selection, and unchanged saved weekday identities and next occurrences. Replay the setup tour with Sunday first.
- Verify both options remain reachable with larger text and expose a single accessible radio selection.
- Verify the Settings groups, full-width help/privacy actions and version footer at narrow widths and larger text sizes. Check free, lifetime, renewing, canceled and unknown-renewal subscription states, including lifetime plus a separate subscription; confirm Get Pro and Manage subscription open their existing destinations.

### SYNC-016 — Guided first-use onboarding and Settings replay

2026-11-11 Android update (commit <pending>). The first-pose hint says “Swipe to explore your available poses.” for Free, trial and Pro access. This reflects the available catalog without a fixed pose count. Reference: `app/src/main/java/com/lurremcfly/yogaalarm/ui/Onboarding.kt`.

Status: pending — partially implemented on iOS; timing/copy parity and native verification remain
Date: 2026-10-17
Android commit: <pending>

2026-11-10 Android update (commit <pending>). Use US English and “Pro trial” on Welcome. Explain automatic free settings after five successful alarm days. Keep the invitation concise. Show the placement picture and “Prop your phone upright on the floor facing you, take about two steps back, then follow the pose.” Keep six-second preview cards and each platform’s ordinary navigation timing. See SYNC-006 and `app/src/main/java/com/lurremcfly/yogaalarm/ui/Onboarding.kt`.

Android monetization update (2026-10-28; SYNC-028): guided selection now uses all nine poses/ten sounds when paid or preview feature access applies, while free users have four poses/two sounds. The tour still teaches exactly three slots at the default 20-second holds. Eligible preview copy explains five successful real-alarm dates and the actual upfront-confirmed fallback. The saved summary adds optional “Customize length & timing,” finishing the tour and opening normal editing; Done and practice behavior are unchanged. This supersedes the historical unconditional free-only guided filtering below. Native implementation and device verification remain pending.

iOS implementation progress (2026-10-23):
- [x] The 14-step tour, first-use permission prelude, invitation dismissal/replay persistence, real editor controls, free-pose restrictions, quiet five-second practice, preserved draft, real-alarm priority, explicit Save and saved summary are present.
- [ ] Match guided transition timing: `OnboardingFlow` uses 80 ms fade-out / 180 ms reveal instead of 350 / 900 ms. Home-to-editor uses 180 / 300 ms instead of 450 / 1,100 ms and lacks the 100 ms lead-in. Guided editor scrolling uses 180 ms instead of 1,000 ms; match the routine-introduction pause as well.
- [ ] Slow the routine overview from three to six seconds per card and the 160-point finger traversal from 0.6 to 1.5 seconds.
- [ ] Match completed-practice placement copy (“You’ve got it.”); the current heading remains “Try your first pose.” with “Practice complete.”
- [ ] Verify invitation coverage, native spotlight interaction, sound-sheet close/scroll/reveal ordering, draft/practice isolation, accessibility, lifecycle and real-alarm interruption on iOS.

Updated tour sequence (2026-11-23, Android commit <pending>). Android references are `app/src/main/java/com/lurremcfly/yogaalarm/ui/Onboarding.kt` and `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt`.
- Use the native Android flow below as the current reference. The browser preview is design history and can differ from the latest native sequence.
- The invitation and optional first-use permission prelude are outside the numbered tour. The permission prelude shows “Getting ready”; the numbered tour has 15 steps. The separate “Test your full routine” teaching step has been removed.

| Step | Screen / prompt | Action and next behavior |
| --- | --- | --- |
| 1 | “An alarm that gets you moving.” | Introduce Set an alarm → Do your poses → Alarm stops. Set up an alarm advances to Add. |
| 2 | “Add an alarm” | Highlight the real Add alarm button. Tapping it opens a new editor draft with the slower screen transition. |
| 3 | “Set the time” | Scroll the actual hour/minute wheels, then Next. |
| 4 | “Name your alarm” | Edit the actual name field, then Next; clear focus and hide the keyboard. |
| 5 | “Choose repeat days” | Select repeat days, then Next. Green means selected; no days means a one-time alarm. |
| 6 | “Choose your alarm sound” | Tap the actual Sound row to open the sound sheet. |
| 7 | “Find your sound” | Preview/select either free sound. Next closes the sheet before highlighting the Stop button setting. |
| 8 | “Choose how to stop your alarm” | Highlight the real Stop button switch. It defaults to on for new alarms and allows manual dismissal. Turning it off requires completing the yoga routine. Next keeps the current choice and opens the routine introduction. |
| 9 | “Build your yoga routine” | Explain “Choose the poses you’ll do when your alarm rings.” Show the slow continuous three-pose preview, then Choose poses. |
| 10 | “Choose pose 1” | Swipe the first pose card among the three free poses, then Next. |
| 11 | “Choose pose 2” | Swipe the second card; explain the free 20-second holds, then Next. |
| 12 | “Choose pose 3” | Swipe the third card; explain top-to-bottom routine order. Try a pose opens placement instructions, without starting the camera yet. |
| 13 | “Try your first pose.” | Show the three-panel placement illustration. Try it now starts quiet five-second practice of the first chosen pose; Skip practice goes directly to Save. Successful practice shows Continue setup, which also goes directly to Save. |
| 14 | “Save your alarm” | Highlight the actual Save action. Back returns to placement; saving persists/schedules the configured alarm and opens the summary. |
| 15 | Saved-alarm summary | Show readiness, name, next occurrence when ready, ordered poses, per-pose durations and total duration. Offer Done and optional Test full routine. |

Observable behavior:
- On first launch, wait 600 ms on the home screen and offer a “Take a quick tour?” popup using the app’s cream background, 28 dp rounded corners, forest text/buttons, pose illustration and full-width Start tour button, with Later underneath. Start tour begins with a first-use-only “A few permissions first” page explaining why permissions are needed and reusing the normal camera/notifications/full-screen/exact-alarm checklist. Already granted permissions show as complete. Continue after granting permissions, or choose Set up later to continue the tour while retaining the home readiness checklist. Skip this page when all permissions are already ready, when it was previously introduced, and on Settings replay. Persist that it was introduced when leaving this page or skipping/finishing the tour. Later or dismissing the invitation suppresses future automatic invitations, with replay still available in Settings. Do not show the popup over another sheet, an editor/test, or a real ringing alarm.
- On iOS, use the equivalent native permission/readiness requirements; Android-only full-screen-intent and exact-alarm settings are not literal iOS permission requests. Keep the same first-use explanation, granted/denied/retry handling, deferral and replay behavior.
- Match the invitation’s position, width and height to the visible home permission card so the cream card fully covers its dark green background. Use a centered card with the same horizontal margins when no permission card exists. Keep content scrollable and clamp the card to the usable screen height for large text/small screens.
- Opening the alarm editor from home fades the home screen out over 450 ms and fades/slides the editor in over 1,100 ms after a 100 ms lead-in. This applies to Add alarm during the tour and normal use. Block taps during this transition to prevent duplicate actions; other navigation, especially real ringing alarms, remains immediate. Respect disabled/system-scaled animations.
- Keep the alarm-name field transparent with its normal text and underline colors when it becomes disabled outside its guided step. Clear focus and dismiss the keyboard when leaving Name, without introducing a grey fill or lingering focus highlight.
- Use a 350 ms fade out followed by a 900 ms fade in for guided Next/Back transitions, with a subtle 12 dp tooltip slide. Scroll the editor to the relevant control over 1,000 ms instead of jumping. Respect system animation scaling, including disabled animations. Prevent repeated Next/Back taps from queuing transitions.
- Use short, time-neutral copy to introduce the alarm → camera → poses → completed routine flow. Guide time, alarm name (40-character limit; generated names and blank-name fallback follow Android’s local-hour groups from SYNC-015), repeat days, sound selection, a dedicated yoga-routine introduction and each of three ordered pose slots. Back and Skip tour remain available; multi-choice steps advance with Next. Widen name, day and Sound highlights to nearly the editor card width and align rounded highlights with pose cards. Show a wide finger swipe without dashes or arrows.
- Use a dark translucent scrim (Android: #0D1913 at about 67% opacity), rounded spotlight corners up to 28 dp and a 2 dp lime outline. Leave only the active control available for interaction through the spotlight. Use a large pointing hand (54 sp on Android); on pose steps move the finger horizontally across about 160 dp over 1.5 seconds, then repeat after a short pause. Keep the gesture finger-only, without trailing dashes or arrows. Position hints around status/navigation bars and the keyboard, keep text scrollable at larger sizes, and scroll the editor so the active control and hint fit together.
- Guide the real editor controls: repeat-day order follows Settings (SYNC-017); Sound, Snooze and Stop button rows; Test full routine above the pose cards; no pose-reorder handle. The sound step opens Sound & vibration, offers the two free sounds (Sunbird Morning Call and Morning Temple Call), and supports ten-second local previews. Selecting a sound preserves the fully expanded sheet until Next; Pro sounds stay outside the guided selection. Stop previews when leaving the sheet or backgrounding the app. The routine introduction is a popout that scrolls slowly and continuously through the three numbered poses at a constant speed (six seconds per card, about 32 dp/second), with a repeated first card for a seamless loop. Do not pause or snap between poses; reduced-motion users see a static three-pose overview.
- Keep guided pose selection to the three free poses (Mountain, Warrior II, Tree). Explain the free 20-second holds and top-to-bottom routine order without leading users into Pro purchases.
- A new guided draft starts with Mountain → Warrior II → Tree, each held for 20 seconds (60 seconds total). Guide the same free catalog even for a Pro user. During the tour, disable adding/removing poses, duration changes, per-pose Try actions and the normal editor Test full routine action; keep the three pose slots available only during their respective selection steps. Restore ordinary editor/Pro behavior when the tour is skipped or finished. Keep the editor’s actual layout and current defaults rather than recreating an outdated mock screen; weekday defaults/order and local-hour time/name behavior follow SYNC-015/SYNC-017.
- In Find your sound, dim the entire screen outside the highlighted free sound choices, including the sheet’s drag handle and the editor behind/above the sheet. Use the same dark scrim opacity in the sheet and its modal backdrop. Keep guided switches in their actual on/off colors even when their interaction is temporarily disabled (on: lime track, forest thumb). After Next, fade the guide out, animate the sound sheet closed, scroll down to the first pose over 1,000 ms, pause briefly (200 ms unless animations are disabled), then reveal the Build your yoga routine popup with a 900 ms fade and subtle slide. Do not show the popup while the sheet is still visible. Stop sound previews before closing; preserve the chosen sound and draft. Back and Skip must also dismiss the sheet cleanly.
- Before optional practice, show the approved three-panel illustration: prop the phone upright on the floor facing the user, take about two steps back, then follow the pose. Start the camera only on explicit user action. Practice the first chosen pose for five seconds with sound, vibration and transition/completion cues off; preserve the configured routine and its durations. Practice and routine tests never record a real alarm completion or change streaks. Support retry and skipping practice. After successful practice, show a quiet completion screen with Continue setup; cancelling practice returns to placement.
- Reuse the approved static `onboarding_phone_setup.png` illustration of the default yoga woman, with the panels “Place your phone”, “Take 2 steps back” and “Follow the pose”. Do not substitute the rejected Remotion phone-placement scene or add a full-app animation. Placement copy also explains screen-facing orientation, “5 seconds · sound off” and local processing without recording. Returning to placement after a completed practice of the same first pose shows “You’ve got it.”, Next and Practise again; changing the first pose requires fresh practice. A practice cancellation/permission failure must leave the original alarm draft intact.
- After practice completion (or skipping practice), go directly to Save your alarm. Omit the separate Test your full routine teaching step; Save is step 13 of 14, and Back returns to phone placement/practice. Keep the normal Test full routine editor action and the optional test on the saved-alarm summary. Save explicitly through the normal persistence and OS scheduling path, then confirm the name, selected routine and durations. Show the next occurrence and “ready” only when the alarm is enabled and all existing readiness checks pass; otherwise say “saved” and direct the user to finish setup on the home screen. Preserve the existing native permissions checklist and scheduling-failure behavior (save switched off). Offer Done and Test full routine.
- Include permission setup at the start of the first-use tour. Persist tour completion when the user finishes or skips; allow replay through Settings → How to use Yoga Alarm without changing existing alarms automatically. Guide a new draft, restrict interactions to the highlighted control, preserve draft edits through Back and camera tests, and dismiss the keyboard when leaving the name step. Hardware Back navigates the guide or returns from practice/tests. A real ringing alarm takes priority over the guide, including during practice; it must retain the usual alarm completion/stop behavior. After the real alarm closes, an unfinished first-use tour can be offered again.
- Keep two persisted concepts: automatic-tour completion/dismissal, and whether the permission prelude has been introduced (Android keys `completed_v1` and `permissions_introduced_v1`). Back from Time to Add and then re-entering the editor must reuse the same unsaved draft. Skip tour in the editor leaves that draft editable without automatically saving; exiting the tour on home clears its pending draft. Settings replay creates a fresh guided draft and leaves existing saved alarms untouched. A full-routine test launched from the saved summary finishes the tour, uses the saved alarm’s normal sound/settings/durations, and returns home on exit.
- The browser remains a design/testing harness. Its camera-free simulation is not included in native onboarding.

Android references:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/Onboarding.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineRoute.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmTheme.kt
- app/src/main/java/com/lurremcfly/yogaalarm/model/AlarmConfig.kt
- app/src/test/java/com/lurremcfly/yogaalarm/ui/RoutineViewModelTest.kt
- app/src/main/res/drawable-nodpi/onboarding_phone_setup.png

Prototype references:
- web-tester/app/Onboarding.tsx
- web-tester/app/AlarmShell.tsx
- web-tester/app/AlarmOptions.tsx
- web-tester/app/page.tsx
- web-tester/app/globals.css
- web-tester/public/onboarding/phone-setup.png

Acceptance:
- Verify invitation alignment/complete coverage over the home permission card, its centered fallback when permissions are ready, small-screen/large-text scrolling, the slower Add alarm transition without double activation, name-field appearance after Next, initial permission page with partially/already granted permissions, denial/retry and Set up later, persisted omission on subsequent tours, Start/Later/dismiss behavior and Settings replay. Verify full-screen dimming around sound choices (including the handle/background), colored Sound switch, the ordered sheet-close → scroll → routine-popup transition, smooth step transitions and the continuous routine-preview loop, skip/back, sound selection and preview cleanup, each free pose selection, camera denial/retry, practice completion/cancellation, draft preservation, explicit save and next-alarm summary.
- Verify highlights follow the controls on small screens and with larger text; respect reduced motion and accessible navigation. Verify rotation, background/foreground, permission changes, and a fired alarm interrupting the guide or practice. Android compilation and focused unit tests pass; native device verification remains pending.
- Verify the final sequence has 14 numbered steps with Save at 13: both Skip practice and successful practice → Continue setup must go straight to Save, with no full-routine-test teaching step. Verify Back from the Save step returns to placement, including its completed-practice/retry state. Test the optional full routine from the final summary and the normal editor after leaving the guide.

Validation status:
- The latest Android debug APK builds successfully with the 14-step sequence. The 27 focused routine/draft/scheduler tests passed during this onboarding work, including isolation of quiet five-second practice from the configured routine; the final UI-only refinements were checked by compilation and diff review without rerunning those tests.
- Android-device screenshots/feedback informed the visual refinements. Final device acceptance of the latest revision, including timing, invitation coverage, name-field appearance and sound-sheet dimming, remains pending. This entry remains Pending until the iOS flow is implemented and verified; this documentation update does not change the iOS repository.

### SYNC-015 — Local-hour defaults and varied alarm names

Status: pending
Date: 2026-10-17
Android commit: <pending>

iOS implementation progress (2026-10-23):
- [x] `AlarmConfiguration.new` captures the local hour with minute 00 and picks an unused name from the matching eight-name group, allowing repeats after exhaustion.
- [x] `normalizeForSave` trims/limits names and uses the final hour for blank-name fallback, excluding the edited alarm. Defaults remain in the editor draft; time changes do not rename it.
- [x] Local-hour boundaries, name exhaustion and blank/custom-name regressions are authored in `AlarmPersistenceTests.swift`.
- [ ] Run those tests and verify redraw/test/return/save behavior and strictly future weekday scheduling on iOS.

Changes:
- When New alarm is tapped, read the device's current local time once and set the draft to that hour with minutes `00`: 14:37 → 14:00, 00:20 → 00:00, 23:59 → 23:00. Preserve the existing weekday/repeat and other defaults. A time already passed schedules the next future occurrence on a selected weekday using the existing scheduler, rather than firing immediately.
- Randomly select a name from the matching time group below. Prefer names not already used by saved alarms; if all eight names in that group are used, allow a repeat from the same group. Use local selection with no network dependency.
- Morning, 05:00–10:59: “Rise & stretch ☀️”; “Morning movement”; “A fresh start 🌱”; “Wake up gently”; “Hello, new day 🌤️”; “Start with a stretch”; “Meet the morning 🌅”; “Your morning moment”.
- Midday, 11:00–16:59: “Midday reset 🌿”; “A little movement”; “Find your balance ⚖️”; “Stretch break”; “Pause & stretch 🧘”; “Make space for you”; “Refresh & refocus ✨”; “Time to move”.
- Evening, 17:00–21:59: “Evening unwind 🌙”; “Release the day”; “Sunset stretch 🌅”; “Room to breathe”; “Let the day go 🍃”; “Ease into evening”; “A softer pace 🌿”; “Evening balance”.
- Night, 22:00–04:59: “Moonlight movement 🌙”; “Quiet reset”; “Night owl stretch 🦉”; “Move at your pace”; “A mindful moment ✨”; “Quiet strength”; “Under the stars 🌌”; “A gentle stretch”.
- Keep the generated draft time and name stable through redraws, rotation/restoration, and testing a routine then returning. Changing the draft time does not change its name. Users can edit the name normally; keep the existing 40-character limit.
- On save, trim the name. If empty or whitespace-only, select a name using the final selected alarm hour and the same duplicate-avoidance rule, excluding the alarm being edited from existing names. Preserve nonblank names and do not rename existing saved alarms automatically.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/model/AlarmConfig.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt
- app/src/test/java/com/lurremcfly/yogaalarm/model/AlarmDraftTest.kt

iOS acceptance checks:
- Create alarms around midnight and the 05:00, 11:00, 17:00, and 22:00 boundaries; confirm rounded-down local hours and matching names.
- Verify unused names are preferred, with valid repeats after all eight names are used.
- Change time, rotate/restore, test a routine and return, then save/reopen; confirm the draft name and selected time stay stable. Verify custom names, blank-name fallback based on the final hour, and existing saved alarms.
- Save a past rounded-down time and confirm the next occurrence respects selected weekdays.

### SYNC-014 — App version in Settings

Status: pending
Date: 2026-10-17
Android commit: <pending>

iOS implementation progress (2026-10-23):
- [x] Settings reads `CFBundleShortVersionString` and `CFBundleVersion` locally and shows `Version <version> (<build>)` in its scrollable muted, scaled 14-point footer.
- [ ] Verify the installed build's label offline and with larger text on iOS.

Changes:
- Show a read-only version label below Privacy & safety at the bottom of Settings, using muted 14-point text and an 8-point gap. Keep it in the existing scrollable content so it remains reachable with larger text.
- Format the label as `Version <release version> (<build number>)`, for example `Version 1.0.17 (18)` on the current Android build. Read both values from the installed app's build metadata so future releases update automatically; on iOS use the native app version and build number.
- Display the installed version immediately, including offline. This does not fetch the latest store version or check for updates.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt
- app/build.gradle.kts

iOS acceptance checks:
- Open Settings and confirm the label matches the installed iOS app's release version and build number, including offline and at larger text sizes.

### SYNC-013 — Five-second pose holds

Status: pending
Date: 2026-10-06
Android commit: <pending>

2026-11-10 Android update (commit <pending>). Keep duration limits and swipe dismissal. Omit the free 20-second helper and Done from the duration panel. Keep unlocked pose selection swipe-only with accessible navigation. Changing snooze duration/count enables it in the draft. See `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt`.

iOS implementation progress (2026-10-23):
- [x] Five-second holds in the shared duration catalog; 20-second default/free choice, Pro gates, scrollable picker, and 5–60-second benefits copy.
- [ ] Verify save/reopen, test/fired countdowns, free-user paywall routing, and all seven choices at accessibility text sizes on iOS.

Changes:
- Add 5 seconds as the shortest selectable hold duration, followed by the existing 10, 15, 20, 30, 45, and 60 seconds. Each pose can independently use 5 seconds; saving, testing, and fired routines use that duration.
- Preserve the 20-second default and existing access rules: 20 seconds is free; every other duration, including 5 seconds, requires Pro. Locked duration choices open the existing paywall.
- Let the duration picker scroll so all seven options remain reachable on smaller screens and with larger text. Update Pro benefits to describe 5–60-second holds.
- Pose detection/hold qualification and the 3-second between-pose transition are unchanged.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt
- docs/play-billing-setup.md

iOS acceptance checks:
- Select 5 seconds, save/reopen an alarm, and test or run it. Confirm the hold countdown uses 5 seconds and existing pose qualification still applies.
- Confirm free users retain 20 seconds and tapping 5 seconds opens the paywall. Check all seven choices remain reachable with larger text.

### SYNC-012 — Compact home layout with larger-text support

Status: pending
Date: 2026-10-06
Android commit: 31375f9c24d5046f7eb1ad8dda6433d3a634f4b3 (2026-10-10 streak update; earlier changes: <pending>)

2026-11-10 Android update (commit <pending>). Keep home routine summaries to one line with tail ellipsis. Omit Next/Snoozed time lines. See `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt`.

iOS implementation progress (2026-10-23):
- [x] Header Settings gear, free-user GET PRO, Pro access through Settings, adaptive title/action layout, and fixed bottom Add alarm pill.
- [x] Compact alarm-card padding/time typography, list spacing, and scroll clearance above the add pill.
- [x] Implement the fixed 80-point streak card and adaptive date markers specified in SYNC-011.
- [x] Subscription Settings controls are present; the consolidated Manage subscription design in SYNC-017 supersedes the older separate cancellation/date actions in SYNC-010.
- [ ] Verify small-phone/large-text layouts, safe areas, last-card clearance, and native alarm context-menu placement relative to the add pill.

Changes:
- Place Settings as a muted-ink gear in the header with an accessible label and 48-point touch area, eliminating its separate top row. Use 4-point spacing between header actions. The header no longer contains an add-alarm button.
- Place a fixed, bottom-center “+ Add alarm” pill above the bottom safe area, 12 points from it. Use lime background, forest content, fully rounded corners, a minimum 56-point height, 24-point plus icon, 8-point icon/text spacing, 14-point bold label, and a subtle shadow. Tapping opens the existing new-alarm editor. Keep the action visible while the list scrolls.
- Keep GET PRO in the header for free users. For existing Pro members, remove the header Pro pill and provide Pro/subscription access through Settings. GET PRO uses a white outlined pill, 10-point bold text, 10-point horizontal/8-point vertical padding, and a minimum 48-point touch height. It grows with native text size.
- Keep the full “Your alarms” title readable at larger text/display sizes. Use a 22-point title below 300 points of available header width, 24 below 340, otherwise 28. The title must wrap rather than truncate to “Your ala…”. If the title and actions cannot fit, wrap the action group together onto a second row with 10-point spacing. Preserve native text scaling; do not disable Dynamic Type to make the row fit.
- Start the home list 40 points below the top safe area with 22-point side padding. Retain 14-point spacing between list items and add another 14 points after the streak card, for a 28-point gap to the following card. Use the fixed-height compact streak layout in SYNC-011 (updated 2026-10-10). Finish with 96-point bottom padding above the bottom safe area so the final alarm can scroll clear of the fixed add pill. Position the existing alarm-action popup 80 points above the bottom safe area so it clears the pill.
- Compact alarm cards to 20-point horizontal/18-point vertical padding. Alarm times use 48-point text with 54-point line height; retain the existing name, switch, weekday, divider, and pose summary. Use 12-point gaps before and after the divider. Editing and toggling behavior remains unchanged.
- Settings contains the privacy and subscription controls specified in SYNC-005 and SYNC-010.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/main/res/drawable/ic_add.xml
- app/src/main/res/drawable/ic_settings.xml

iOS acceptance checks:
- Check default and largest accessibility text sizes, larger display size, and a small phone. Confirm the complete title remains readable, controls reflow, and Settings remains reachable.
- Check both free and Pro states: GET PRO stays visible for free users; paid users reach Pro through Settings. Verify the compact streak/count and adaptive markers fit side by side within an 80-point card, and the last alarm remains clear of the bottom safe area.
- Confirm the bottom Add alarm pill remains visible while scrolling, opens a new alarm, and does not obscure the last alarm or alarm-action popup. Check gesture navigation and three-button navigation safe areas.

Validation status:
- Streak update (2026-10-10): debug Kotlin compilation and 33 focused WakeProgress/StreakSchedule/AlarmScheduler tests passed. Device layout and zoom checks remain pending.
- Compact layout update (2026-10-06): debug Kotlin compilation and whitespace checks passed. Samsung device layout and larger-text verification remain pending.
- Android debug Kotlin compilation and eight focused WakeProgress tests passed for the 2026-10-05 changes. Device layout, animation timing, and real Play cancellation still need verification. iOS changes remain pending.

### SYNC-011 — Routine and alarm feedback animations

2026-11-11 Android update (commit <pending>). During a hold, show “Stay with it while the alarm fades” when sound is enabled and “Keep holding the pose.” when sound is off, including quiet five-second practice. Apply this to both hold-feedback presentations. Reference: `app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineCameraScreen.kt`.

Status: pending
Date: 2026-10-04
Android commit: <pending> (2026-10-27 grey pose guide removal; 2026-10-24 completion-number clipping fix; 2026-10-17 pause markers and completion-based eligibility; previous streak update: 31375f9c24d5046f7eb1ad8dda6433d3a634f4b3)

2026-11-10 Android update (commit <pending>). Show “Pose x of y” for the illustrated pose, including next-pose preview. Freeze the three-second transition while inactive, then require fresh detection. Preserve SYNC-007 picture timing. Test preparation has top Back, the tour image and full placement instructions, with no privacy footer. Ringing says “Place your phone where your full body fits on screen.” Snooze stays available only before yoga. An ordinary test ends with “Test complete. Your streak did not change.” Keep five-second onboarding practice and ten-second completion grace separate. Preserve accessible Stop alarm and its shared emergency-pass outcome. See `app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineRoute.kt` and `app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineViewModel.kt`.

iOS implementation progress (2026-10-23):
- [x] Sunrise completion with measured whole-number docking, entrance-settled three-second hold, multi-digit/zero handling, and usable Done/back controls.
- [x] Pose-complete check/glow, find/hold/return feedback, saved-progress pause/resume presentation, and traveling pose illustration are present; arrival timing remains below.
- [x] Session-owned earned-streak presentation, whole-count slide/fade, flame-only tap wobble, and Reduce Motion handling.
- [x] Recent completed-day persistence and bounded history reconstruction from an existing positive streak; future markers do not show checks.
- [x] Saved-card entrance keyed by alarm identity, insertion/removal reflow, and enable/disable color transitions.
- [x] Implement the fixed 80-point two-row card, scaled geometry budget, seven/five/three/one markers, label shortening, and full accessibility descriptions.
- [x] Add the specified 100 ms delay before the earned-count roll and coordinated flame wobble.
- [x] `StreakViews` renders yellow pause markers; `WakeProgress.dayMarkers` gates pauses on completion with no intervening unfinished due day. Fresh-install, missed/pending-day and older-history regressions are authored.
- [ ] Apply the 2026-10-23 correction: pause markers appear only on or before the current local date; future dates stay empty.
- [x] Scheduled-day accounting and migration rules in SYNC-001 are present without restoring previously reset counts.
- [ ] Restore the specified pose arrival timing (1,000 ms hold / 650 ms travel); `TravelingPoseIllustration` currently uses 250 / 300 ms (also SYNC-007).
- [ ] Apply the 2026-10-27 grey pose guide removal for all nine poses and verify it stays absent throughout finding, holding, tracking loss, transitions, and camera retry.
- [ ] Run iOS animation, recreation, rapid-tracking/toggle, midnight, large-text, and Reduce Motion acceptance checks.

Changes:
- Add five coordinated feedback animations: sunrise completion with a docking streak number, pose completion, find/hold/return feedback, an earned streak card with tap replay, and alarm changes. The specifications below describe the Android implementation, including the final resting state and when each animation may replay.
- These are presentation changes; use the updated scheduled-day streak accounting and full-routine test eligibility in SYNC-001. Keep alarm scheduling, hold progress, the 3-second next-pose transition, and the 10-second completion wake window. Pose selection stays unchanged.

#### Motion conventions

- Dimensions below are Android dp; use equivalent logical points on iOS. Text sizes are Android sp; preserve native text scaling. Use native text and shapes rather than a recording of the animation.
- Timed Android animations use the default `FastOutSlowIn` easing (cubic Bézier 0.4, 0, 0.2, 1). Spring durations depend on settling; do not replace them with loops. Damping ratios below describe the amount of bounce. Match the visible motion using native springs; Android stiffness values are references, not interchangeable iOS API values.
- Respect system motion preferences. With animations disabled or iOS Reduce Motion enabled, show the final state immediately, skip celebration waits, and keep all controls usable. Normal motion must never block dismissal, saving, toggling, deleting, or pose detection.

#### 1. Sunrise completion with streak number

Trigger and layout:
- Enter when the routine reaches COMPLETE. Replace the camera/pose UI with a full-screen vertical forest gradient: `#153523` at the top, `#07100A` at the bottom. No confetti.
- Reserve the bottom area for the existing greeting, completed-pose count, streak label, and Done button, with safe-area insets and 28-point horizontal/vertical padding. Center the sun horizontally in the remaining space above this footer and below the top controls. Its final diameter is the smallest of 220 points, 64% of screen width, and 80% of the remaining height, so it adapts to screen size and text scaling.
- The sun is a circle with a vertical gradient from pale yellow `#F9E4A7` to lime `#C9EE73`. A radial lime glow fades from 16% opacity at its center to transparent, extending to twice the sun radius.
- The final label is “🔥 N-day yoga streak”. The number and suffix use the same native bold 16-point font, with lime text. Render the actual integer count as text: support every digit 0–9 and multi-digit values such as 10, 30, and 100. Do not use separately drawn numeral paths or swap font families/weights between the large and final number.
- Completion-number visibility fix (2026-10-24): render the rising/holding/docking number above the scrollable footer, outside its clipping bounds. Keep the footer number's layout space reserved and reveal it only when docking finishes, avoiding a duplicate visible count. Positive streaks must remain visible inside the large sun throughout the entrance/three-second hold and the full move into the footer, including short windows and large text. Reduced motion still shows the final footer count immediately; zero streaks still omit the number. After docking, the count scrolls with the footer normally. Verify 1-, 2- and 3-digit counts and footer scrolling on device. Android reference: `app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineCameraScreen.kt`.

Sequence, measured from entering COMPLETE:

| Time | Observable motion |
| --- | --- |
| 0–900 ms | The sun rises 90 points from below its final center, scales from 80% to 100%, and fades from transparent to opaque. The greeting and pose-count text fade in alongside it. |
| Starting at 0 ms | The number appears at the moving sun center in dark forest `#153523`. It fades in and springs from 25% of its large scale to full size, with a small overshoot (damping 0.65, stiffness 180). |
| During entrance, then 3000 ms after both entrance animations settle | Keep the number centered inside the sun, including while the sun rises. Hold the fully presented number for 3 seconds before docking. The flame and “-day yoga streak” suffix remain invisible; their final layout space is already reserved. |
| After the 3-second hold | Over 850 ms, move the same number from the sun center to its measured position in the footer label while shrinking to its normal 16-point size. Interpolate its color from dark forest to lime. Fade the flame and suffix from transparent to opaque over the same docking motion. |
| After docking | Scale the entire streak label to 106% over 140 ms, then spring back to 100% (damping 0.6). Leave the sun, greeting, label, and button stationary afterward. |

Number sizing and edge cases:
- Scale the whole number as one unit. Its large scale is limited by both 72% of the sun diameter divided by the measured number width and 78% of the sun diameter divided by the normal font size. This keeps wider counts inside the sun. Use the actual final text position as the destination, so all digits land precisely without a font or position jump.
- Keep the existing time-of-day greeting and completed-pose count. Done and the applicable top Back action wait for completion logging, not for the animation.
- Show the saved streak after a ringing alarm or a full routine test completes. Try pose does not show a streak. A zero streak shows the sunrise, greeting, pose count, and Done button without a large number or streak label; zero still works as a digit within multi-digit counts.
- Do not replay an already-presented completion animation on screen recreation. If the supplied count updates as completion is recorded, show the updated count rather than an old value. Leaving the screen cancels its animation without delaying the existing completion/lock behavior.

#### 2. Pose complete

- Trigger only on a non-final pose entering the existing 3-second TRANSITION. Retain the hold ring with its completed progress; replace the countdown number with a lime checkmark, 64-point text, centered inside the ring.
- Fade the checkmark from transparent to opaque while scaling it from 65% to 100%, with a spring (damping 0.65). Simultaneously scale the ring/countdown container to 107% over 160 ms, then spring back to 100% (damping 0.6).
- Flash a soft lime radial glow behind the ring: 28% opacity at the center, fading to transparent at the edge of a 176-point area. Fade this glow to zero over 750 ms. There is one flash, not a repeating pulse.
- Below the ring, show “Next: [pose name]”, the next pose instruction, and “Starts in [remaining transition seconds]”. Feedback changes crossfade: incoming text takes 180 ms, outgoing text 120 ms. Keep the countdown running on the existing routine clock.
- When the guide pose changes, preserve its existing illustration arrival: it initially appears enlarged at screen center, holds for 1000 ms, then shrinks from 3.75× to 1× and moves into its 96-point header position over 650 ms. It fits inside the existing transition; add no extra wait before detecting the next pose.
- At the next pose, reset the completion check/glow state and show normal finding/holding UI. The final pose goes directly to the sunrise completion screen rather than adding another 3-second checkmark transition.

#### 3. Find → hold → return

- Updated 2026-10-27: remove the grey target-pose silhouette from the camera preview for all nine poses (Mountain, Warrior II, Tree, Squat, Chair, Forward Fold, Triangle, Goddess, and Wide Leg Fold), in both alarm and test routines. It must never appear, including before tracking starts, while finding or almost matched, during holds, after tracking loss, between poses, or after camera retry. This is unconditional, with no setting to restore it. Preserve the thin white/green live body-tracking lines, pose illustrations and their arrival animation, instructions, framing/error guidance, detection thresholds, hold progress, and countdown behavior. Android reference: `app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineCameraScreen.kt` (`RoutineOverlays` and `RoutineSkeletonOverlay`).
- On entering HOLDING, show the existing countdown in 84-point medium text inside a 144-point progress ring, with a 2-point round-capped stroke. The ring is lime `#C9EE73`; its track is white at 12% opacity. Pulse the container once to 107% over 160 ms, then spring to 100% (damping 0.6).
- Under the ring, show “Hold” and “Stay with it while the alarm fades”. Keep the feedback centered and reserve at least 100 points of vertical space to reduce ring movement when the message changes.
- On tracking loss, retain the ring and countdown with the saved hold progress. Stop counting down; do not reset, drain, hide, or continue filling the ring. Settle any active pulse to normal size and transition the ring color to white at 45% opacity over 220 ms.
- Replace the feedback with “↶ Return to pose” and “[N] sec remaining · your time is saved”, using the same 180/120 ms incoming/outgoing crossfade. Show existing framing/error guidance below it when needed. Camera retry and applicable stop actions remain available.
- On returning to HOLDING, transition the ring back to lime over 220 ms, repeat the single 107% pulse, restore hold feedback, and continue from saved time/progress. Do not replay the large pose illustration merely because tracking resumes on the same pose. Rapid tracking changes cancel/retarget feedback; never queue repeated pulses or affect pose detection.

#### 4. Streak earned and flame wobble

- Trigger an earned celebration when the home streak count becomes greater than the last count presented in this app session. Initialize that presented count from stored progress on a cold launch, so opening the app with an existing streak does not celebrate it again. Preserve presentation state across screen recreation.
- Updated 2026-10-10: keep the streak card exactly 80 points tall, with 24-point corners, 82% white surface, hairline border, and 14-point horizontal/10-point vertical padding. Use two shared rows: the left “day streak” label aligns with weekday labels; the flame/count align vertically with the marker centers beneath. Keep 4 points between the rows and at least 12 points between the count group and markers. Never wrap markers underneath the count or enlarge the card. Preserve the flame-only tap wobble.
- Flame clipping fix (2026-10-10; Android commit: <pending>): center the flame in the marker-height value row using its natural emoji font bounds and padding, rather than forcing its line height into a glyph-size square. The full emoji must remain visible at rest and during the wobble at every supported display/text scale; keep the card at 80 points and retain the existing flame size and horizontal spacing.
- Measure the complete count and label at the current text/display scale. Prefer seven dates, with TODAY FIFTH: four previous days, today, and two upcoming days. If they do not fit, show five dates (today third), then three (today second), then only today. These are consecutive local calendar dates, not a fixed week or carousel. Shorten “day streak” to “streak” when five markers cannot fit with the full label; accessibility always announces the full count as an N-day yoga streak. Refresh on alarm edits, app resume, and local midnight; Android checks the date every minute.
- Default label text is 12 points with a 16-point label row; count text is bold 28 points. Labels and count grow with text scale within the fixed card budget: the label row caps at 24 points, label glyph size at 22 points, and count glyph size at the marker-row height. Markers start at 28 points, increase toward 32–34 points with larger text, and are limited by the height remaining below labels and the 4-point gap. Keep at least 6 points between marker columns and distribute remaining horizontal space evenly. Marker corners are 8 points. Completed dates show green `#81BD50` squares with white checks, including completions before a streak break. Unfinished scheduled dates have empty hairline squares; dates without alarms show the yellow pause marker described below. Today's weekday uses forest text and its square has a 2-point outline (forest when unfinished, green when completed); other outlines are 1 point. Provide full-date, today, completed, rest-day, not-completed, and upcoming accessibility descriptions.
- Updated 2026-10-17 (future-date eligibility corrected 2026-10-23; Android commit: <pending>): rest-day markers use a solid yellow `#F5BF42` fill with a centered pause icon made of two forest-colored vertical bars, replacing the muted dash. Each bar is 12% of the marker width and 46% of its height, with a 12%-width gap and 1-point rounded corners. Use a matching yellow outline except for today's forest outline. Apply this only to eligible past and current rest days; future dates stay empty regardless of alarm schedule or an active streak. After completing Friday with no weekend alarms, Saturday and Sunday stay empty on Friday; Saturday becomes paused on Saturday, and Sunday becomes paused on Sunday. Refresh against the current local date using the existing resume/midnight behavior. A completed date always retains its green check even if no alarm is currently scheduled. Preserve the existing rest-day accessibility description, adaptive sizing, completion-chain eligibility, and streak accounting. Relevant Android files: `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/model/WakeProgress.kt`, `app/src/test/java/com/lurremcfly/yogaalarm/model/WakeProgressTest.kt`.
- Pause eligibility correction (2026-10-17): a date without an alarm is yellow only when it continues a chain from a completed yoga day. First install shows empty markers for past, current, and future dates. Dates before the first completion stay empty. A missed scheduled date ends the chain: later alarm-free dates stay empty until another real completion; earlier completed and paused dates remain visible. A pending alarm today or in the future is empty and does not authorize pauses after it until completed. Example: completed Friday → paused Saturday/Sunday → unfinished Monday → empty Tuesday; completing Monday allows an alarm-free Tuesday to show paused. If an active streak's last completion is older than the visible four-day history, its alarm-free days still show paused; an already broken streak must not revive pauses from an old completion. Stopping before today's completion preserves the numeric streak until midnight but does not mark today or following days as paused. This changes marker classification and its accessibility description only, not streak accounting. Relevant Android files: `app/src/main/java/com/lurremcfly/yogaalarm/model/WakeProgress.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt`, `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt`, and `app/src/test/java/com/lurremcfly/yogaalarm/model/WakeProgressTest.kt`.
- Persist recent actual completion dates separately from the current streak; retain today and the previous four calendar days. Stopping a later alarm or breaking a streak does not erase recent completed-day checkmarks. Multiple same-day completions produce one marker, test routines never add markers, and future dates never show checks. On upgrade with no history, reconstruct up to five known consecutive completed dates from the existing streak count and last completion date; do not invent older interrupted history. The relevant persistence/model files are listed below.
- Initially show the previous count. After 100 ms, change to the earned count: the old number slides upward by its own height over 350 ms and fades out over 200 ms; the new number enters from one height below over 350 ms and fades in over 250 ms. Animate the entire integer string, including transitions such as 9 → 10; do not cycle through intermediate counts.
- At the same time as the number change, rotate only the flame to −18 degrees over 100 ms, then +18 degrees over 180 ms, then spring back to zero (damping 0.45). The card and label keep their normal size and position.
- Consume the earned presentation once when home presents it. Ordinary navigation, reopening the same screen, and a same-day routine that does not increase the count must not roll the number or replay the earned wobble.
- Tapping a positive streak card runs only the flame wobble immediately. No gray pressed/selected background, card scaling, or label scaling. Keep the count unchanged: no increment, persistence, navigation, or new earned event. Repeated taps restart/retarget the wobble from its current angle rather than stacking animations.
- For zero streaks, show count 0 and the same adaptive markers, preserving known recent completions. There is no earned-count roll or tap celebration. If the streak decreases/resets, show the new value without an earned celebration.

#### 5. Alarm changes

- On saving a new or edited alarm and returning home, animate only that saved card: start at 0% opacity, 24 points below its resting position, and 97% scale. Animate all three to 100% opacity, zero offset, and 100% scale using one spring (damping 0.8, stiffness 220). Consume this saved-card presentation once when the card is composed; an offscreen card may present when it first appears.
- Initial loaded alarms and ordinary returns home without a save do not run this card entrance. Keep cards keyed by stable alarm identity so mutations animate the correct card.
- Adding/removing cards fades their appearance/disappearance and springs remaining cards to their new list positions. Android uses Compose `animateItem()` defaults: spring-based opacity and placement with medium-low stiffness. Match smooth native list insertion/removal/reflow rather than inventing a fixed delay or delaying deletion.
- On enable/disable, interpolate the alarm name and time colors over 250 ms. Enabled is dark ink `#142018`; disabled name is muted ink `#647069` at 55% opacity and disabled time at 45%. The existing native switch still changes checked state normally. Quick toggles retarget colors from their current value.
- Scheduling/cancellation and persistence run immediately as before. Do not wait for an entrance, fade, or color transition. Preserve the existing saved-but-disabled state and message when scheduling fails, and the existing snackbar confirmation. No celebration may imply that an unscheduled alarm is enabled.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineCameraScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineRoute.kt (existing completion callback and wake deadline)
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineViewModel.kt (existing hold/transition state and timing)
- app/src/main/java/com/lurremcfly/yogaalarm/model/WakeProgress.kt
- app/src/main/java/com/lurremcfly/yogaalarm/data/WakeProgressStore.kt
- app/src/test/java/com/lurremcfly/yogaalarm/model/WakeProgressTest.kt

Android validation:
- Future pause correction (2026-10-23): direct Kotlin compilation and all 31 focused `WakeProgressTest`/`StreakScheduleTest` cases passed, including Friday/Saturday/Sunday rollover. On-device midnight rollover remains unverified.
- Rolling five-day card: debug Kotlin compilation, ten focused `WakeProgressTest` cases, and whitespace checks passed. On-device layout and midnight rollover checks remain pending.
- Kotlin compilation and the 13 existing `RoutineViewModelTest` cases passed. On-device visual verification is still pending; no Android device was connected during implementation.

iOS acceptance checks:
- Finish a real routine with counts 1, 3, 7, 9, 10, 30, and 100. Confirm matching font/weight throughout, whole-number scaling, contrast inside the sun, exact docking into the label, no confetti, and a stable final state. Check the zero-streak test-routine case separately.
- Test smaller screens, landscape, large text, and safe-area insets. The sun should fit above the footer and the number should land at the actual label position; Done/back must remain usable during every stage.
- Dismiss completion before docking and recreate the screen after presentation. There must be no delayed navigation, duplicate streak day, forced replay, or extension of the completion wake window. Confirm Try pose leaves progress unchanged and a completed full routine test earns the same date marker as a ringing alarm.
- Lose and regain tracking partway through a hold, including repeated rapid losses and a camera error. Confirm saved time/progress freezes and resumes, text/color/pulse changes settle, and retry/stop actions work. Complete a non-final pose; confirm check/glow/next guide fit within the original 3 seconds. Complete the final pose; confirm sunrise appears directly.
- Earn a day and return home, then tap repeatedly, navigate away/back, recreate the screen, and cold launch. Only the earned increase rolls the count; taps only wobble the flame and never gray or resize the card. Check 9 → 10, same-day completion, and streak reset. Confirm the completion number holds for 3 seconds after its entrance, then docks.
- Check seven/five/three/one-marker layouts over midnight, month/year boundaries, a streak break, multiple same-day completions, restart, and upgrade. Confirm today is fifth when seven dates are visible, recent completed dates survive a reset, future days never show checks, and qualifying rest days show yellow pause markers. Check first install, pauses before/after a missed alarm, completion after a break, pending upcoming alarms, and an active streak with its completion outside the visible history. At larger text/display sizes and with wide counts, the card remains 80 points tall with aligned label/value rows and full-date accessibility descriptions.
- Save new/existing alarms, scroll to an offscreen saved card, toggle rapidly, and delete first/middle/last cards. Confirm correct card identity, one saved entrance, smooth reflow, and immediate schedule/persistence updates. Test scheduling failure: the disabled state and existing failure message must remain accurate.
- Repeat the flows with motion disabled/Reduce Motion. Final states should appear immediately without celebration waits, count mutations, timing changes, or blocked controls.

### SYNC-010 — Store purchases, localized prices, and restoration

Status: pending
Date: 2026-09-27
Android commit: <pending>

2026-11-10 Android update (commit <pending>). Open the Pro offer directly for locked sounds, label them PRO, and prevent locked playback. Preserve ten-second preview and 🎵 Stop. Omit Gentle pulse. The offer links to Privacy Policy and Terms of Use. Use https://www.yogaalarm.com/privacy and https://www.yogaalarm.com/terms. See `app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt`.

Monetization update (2026-10-28, Android commit: <pending>): SYNC-028's Android implementation now separates paid ownership from preview feature access, publishes the complete catalog attempt before defaulting to lifetime/yearly/monthly, preserves an explicitly selected unavailable plan without substitution, and blocks checkout for unresolved ownership, verification, pending payment or paid access. Authenticated paid-cache infrastructure exists but the actual client-only verifier cannot activate it; trusted production verification/expiry remains a release dependency. The native iOS planning workflow and existing verification status still apply.

iOS implementation progress (2026-10-23):
- [x] StoreKit Monthly/Yearly/Lifetime catalog, localized prices, unavailable-plan states, retry, restore with price reload, and available-plan selection fallback.
- [x] Expanded paywall with Close, scrolling content above a fixed App Store purchase area, renewal terms, and separate selection/checkout.
- [x] Shared verified entitlement authority, lifetime precedence, pending/canceled checkout handling, active-Pro purchase blocking, transaction updates/finish, and restore/foreground refresh.
- [x] Verified subscription renewal/cancellation and paid-through-date text for subscription-only ownership; native subscription management is available.
- [x] Explicit subscription/lifetime status, verified dates, cancellation explanation and management are present. Newer SYNC-017 consolidates the older cancellation/date controls into one Manage subscription action.
- [x] Show the verified localized renewal or subscription end date directly in Settings; use the App Store management destination when verified date information is unavailable (current SYNC-017 design).
- [x] Keep subscription status and management available when lifetime and a valid subscription coexist; explain that lifetime access is unaffected.
- [ ] Remove sandbox/Xcode Test Pro access and its entitlement bypass; the queue requires store-only unlocking in all builds.
- [ ] Verify real StoreKit checkout, deferred payments, restoration, expiry/grace/revocation, temporary failures, catalog IDs, and small-screen/large-text layout.

Changes:
- Restore Purchases retries loading product prices as well as checking owned purchases. If an earlier price lookup failed temporarily, a successful retry makes eligible purchase buttons usable again without restarting the app.
- Starting an already-connected billing session also reloads prices.
- Monthly and yearly select the `monthly` and `yearly` base plans of `yoga_alarm_pro`; lifetime uses the non-consumable `yoga_alarm_pro_lifetime` buy option. Map these choices to the iOS catalog independently.
- Lifetime's actual Play purchase-option ID is `yogaalarmprolifetime`, not `buy` (which was confused with the Buy purchase type). Correcting this filter allows the active lifetime product's price and checkout to appear. On iOS, match the actual App Store catalog identifiers rather than purchase-type labels.
- Always show Lifetime, Yearly (annual), and Monthly in that order. Show localized store prices only; unavailable plans cannot be purchased. After the complete initial catalog attempt, default to Lifetime when available, otherwise Yearly then Monthly. Preserve explicit selection even if it later becomes unavailable; disable checkout and let the user choose another plan. No introductory offers are selected.
- Open the paywall fully expanded with a visible Close action. Benefits, plans, restoration, and messages scroll independently above a fixed purchase area, which stays above the system navigation inset. Selected plans have a radio indicator and pale green highlight. Selecting a plan only updates the selection and price; it never launches checkout.
- The fixed purchase area shows the selected plan, localized billed amount and period, a full-width sky-blue (`#8ED8FF`) button with dark navy (`#102A43`) text, and renewal terms. Android labels subscriptions “Subscribe with Google Play” and lifetime “Buy with Google Play”, with a small Play icon. Use appropriate App Store wording/branding on iOS. Monthly/yearly say they renew monthly/annually and can be cancelled in the store; lifetime says “One-time payment. No subscription.”
- Keep unavailable plans visible even when other plans can be purchased. Offer a distinct Retry action when any plan is unavailable after loading or the store is disconnected; disable purchase when no plan is available or the store is disconnected. Restore Purchases remains an ownership action. The home entry says “GET PRO”, avoiding the implication of a free trial. Disable plan changes and repeat checkout while a purchase is opening.
- One entitlement source grants Pro for a purchased subscription or lifetime, with lifetime taking precedence. Pending payments never grant access; show a pending-payment message. Cancellation does not grant access. Already-owned errors trigger restoration. Active Pro disables new purchases; subscription owners can open store subscription management.
- Checkout cancellation returns to the paywall without an error or stuck purchase button. Payment failure leaves Pro locked and allows retry. Cancelling subscription renewal must not remove access before the paid entitlement expires.
- Settings → Pro displays “Subscription Pro active” and a prominent full-width outlined “Cancel subscription” button, with text explaining that cancellation is confirmed in the store and paid access continues until the period ends. After renewal cancellation, show “Subscription renewal canceled.” and change the button to “Manage subscription”. Include a separate “View renewal date in Google Play” link, or “View subscription end date in Google Play” after cancellation; use native App Store wording on iOS. The Pro sheet also provides subscription management. Android deep-links with the `yoga_alarm_pro` product and package.
- Lifetime settings display “Lifetime Pro active” and “One-time purchase. No renewal or expiry date.” Lifetime alone has no cancellation action. If a valid subscription also exists alongside lifetime, keep its renewal status and cancellation/date controls visible in Settings and the Pro sheet; explain that lifetime Pro access is unaffected by subscription cancellation. Lifetime still takes precedence for Pro access. Free users can open Get Pro from Settings.
- On store refresh after renewal cancellation, show “Renewal canceled” while preserving Pro through the paid period. Android reads the store's auto-renewing flag and currently directs users to Google Play for the exact end date. Do not invent a date from the initial purchase time. Displaying “Pro available until [localized date]” in Android remains pending backend verification of `purchases.subscriptionsv2.get` → `lineItems.expiryTime`; on iOS use verified native expiry/renewal information when available. Show renewal date for renewing subscriptions and access end date for canceled subscriptions; lifetime has no expiry.
- Restore on connection, foreground resume, and explicit Restore Purchases. Successful empty ownership queries remove access; temporary failures preserve the current session's entitlement. No entitlement persists across process death: offline cold starts stay free until the store responds.
- Remove the debug/free activation shortcut in all builds. All checkout uses the store; old debug preferences are ignored.
- Acknowledge accepted purchases (never consume lifetime), retry transient acknowledgement failures, and retry on future restoration. Interim verification trusts client purchase state; production needs backend verification, expiry/revocation handling and reliable acknowledgement. Restored subscriptions display “Subscription” because client records do not identify their base plan reliably.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/billing/PlayBillingManager.kt
- app/src/main/java/com/lurremcfly/yogaalarm/billing/PurchaseVerifier.kt
- app/src/main/java/com/lurremcfly/yogaalarm/model/ProPlan.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt
- app/src/main/res/drawable/ic_google_play.xml
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/test/java/com/lurremcfly/yogaalarm/billing/PurchaseVerifierTest.kt
- docs/play-billing-setup.md

iOS notes:
- Implement the same Monthly, Yearly, and non-consumable Lifetime choices using the independently configured App Store product IDs. Google Play product IDs, base-plan IDs, offer tokens, and acknowledgement calls are Android-specific and must not be copied into StoreKit code.
- Settings cancellation uses a full-width outlined button with a minimum 48-point touch height and labels “Cancel subscription” while renewal is enabled and “Manage subscription” after cancellation. Opening management does not itself cancel renewal; refresh verified store status when the app returns. Keep status, dates, and actions usable with larger text.
- Display “Next renewal: [localized date]” for an auto-renewing subscription and “Subscription ends: [localized date]” after cancellation, using verified StoreKit information. Do not wait for Android's backend integration when native verified date information is already available. If the date is unavailable, show an explicit App Store date/management link instead of estimating it. When lifetime and a subscription coexist, label the date as the subscription's date and keep lifetime access independent; lifetime alone has no end date.
- Preserve the existing native paywall design and use App Store localized prices. Keep one entitlement authority shared by all Pro feature gates; restore subscription and lifetime ownership after reinstall and when returning to the app.
- Handle native pending/deferred purchases without unlocking Pro. Use the native transaction verification and completion flow, including purchases that complete while the app is away. Lifetime ownership must remain restorable.
- Keep purchase verification isolated so the future backend can receive store-specific purchase evidence. Android's current client-only trust and offline cold-start behavior are interim limitations, not requirements to weaken iOS verification. Production must handle subscription expiry, grace period, account hold or equivalent store state, refunds/revocations, and durable transaction processing.
- Purchases restore through their originating store. No cross-store Google Play ↔ App Store entitlement transfer is implemented or promised.

iOS acceptance checks:
- Purchase Monthly, Yearly, and Lifetime separately; confirm localized prices, the selected store product, Pro unlock, and transaction completion.
- Cancel checkout, fail payment, and leave a purchase pending; none may grant new Pro. Complete a pending payment later and confirm access updates on return/restart.
- Reinstall and restore both subscription and lifetime purchases. Repeat Restore Purchases without duplicating entitlements or charging again.
- Confirm active Pro prevents a second purchase, lifetime takes precedence, and subscription management remains accessible for subscription owners.
- Open management from Settings and the Pro sheet. Cancel renewal, return to the app, and verify canceled status with Pro retained and the Settings button changed to “Manage subscription”. Verify lifetime alone explains no renewal/expiry, and lifetime plus a separate valid subscription still exposes subscription management. Confirm the correct paid-through date from verified store data; the Android in-app date remains a backend dependency.
- Verify Settings displays the localized verified date before and after cancellation, updates after renewal, and uses an App Store link when the date is unavailable. With lifetime plus a subscription, the subscription's end date must never imply lifetime Pro expires. Check date/button layout at accessibility text sizes.
- Verify renewal cancellation retains paid access, expiry/revocation removes the affected entitlement, and an independent valid lifetime purchase still grants Pro.
- Exercise unavailable products, temporary store failures, and reconnection. Verify there are no hardcoded price fallbacks or release free-Pro shortcuts.
- Verify the purchase area is visible immediately and stays fixed while scrolling on small screens and with larger text. Switching plans updates the billed amount, purchase wording, and renewal terms. Check the available-plan fallback, Retry, and separate restoration action.

Validation status:
- Subscription settings clarity update (2026-10-10): focused Android debug Kotlin compilation and whitespace checks passed. Cancellation/date links and lifetime-plus-subscription behavior still need on-device verification; exact in-app dates remain a backend dependency.
- Paywall layout update: focused Android debug Kotlin compilation and whitespace checks passed. On-device layout, large-text behavior, and real Google Play checkout still need verification.
- Android debug/release Kotlin compilation and eight focused billing tests passed. Real Google Play checkout still requires the Internal Testing checklist in `docs/play-billing-setup.md`.
- iOS implementation and StoreKit/device verification remain pending. Move this entire entry to Completed only after the native behavior is implemented and verified.

### SYNC-009 — Save the pose selected after swiping back

Status: pending
Date: 2026-09-20
Android commit: <pending>

iOS implementation progress (2026-10-23):
- [x] Each idle, unlocked carousel selection updates the draft, including swiping back to the original pose; locked poses do not commit.
- [ ] Verify Mountain → Warrior II → Mountain through Save, reopen, and Test, plus other steps and locked-pose cases on iOS.

Changes:
- Each settled, unlocked pose selection updates the alarm draft, including returning to the pose that was selected when the editor opened. For example, Mountain → Warrior II → Mountain must save and test Mountain.
- Locked poses remain unavailable without Pro. Pose durations and routine order are unchanged.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt

### SYNC-008 — Keep configured alarm times after a daylight-saving gap

Status: pending
Date: 2026-09-20
Android commit: <pending>

iOS implementation progress (2026-10-23):
- [x] Per-date configured-wall-time resolution, spring-gap minute preservation, overlap offset preference, and focused Stockholm regression tests authored.
- [ ] Run the iOS scheduling tests and verify native AlarmKit gap/overlap delivery and subsequent rescheduling; app next-occurrence calculations alone do not verify system delivery.

Changes:
- Resolve the configured local hour and minute independently for each candidate date. A spring daylight-saving gap may shift that day's alarm, but must not shift alarms on later dates.
- In Europe/Stockholm, 02:30 on March 29, 2026 resolves to 03:30. Scheduling the following Monday or Sunday must still use 02:30, including rescheduling after the gap-day alarm fires. One-time alarms moved to tomorrow follow the same rule.
- During an autumn overlap, preserve the current UTC offset when valid for the candidate time; otherwise use the zone's normal resolution. Existing weekday selection and strictly-future scheduling rules remain unchanged.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmScheduler.kt
- app/src/test/java/com/lurremcfly/yogaalarm/alarm/AlarmSchedulerTest.kt

### SYNC-007 — Pose illustration travels into the routine header

Status: pending
Date: 2026-09-17
Updated: 2026-10-20
Android commit: <pending>

iOS implementation progress (2026-10-23):
- [x] One illustration travels from screen center at 3.75× into the 96-point header slot, independently of routine timing.
- [ ] Match the one-second hold and 0.65-second travel; current `TravelingPoseIllustration` uses 250 ms and 300 ms.
- [x] `RoutineSessionModel.presentPoseIllustration` persists alternation per pose and caches orientation per routine slot, sharing the preview/hold appearance. Cross-session/repeated-slot regressions are authored in `RoutineEngineTests.swift`.
- [ ] Verify rapid pose changes, recreation/rotation, Reduce Motion, accessibility, and unchanged detection/countdown/control behavior on iOS.

Changes:
- When the routine first displays a pose or advances to a new one, show that pose's existing illustration centered on screen at about 3.75 times its final size. Hold it there for 1 second, then smoothly scale and move the same image into its existing small header slot over about 0.65 seconds.
- Render only one copy of the illustration during the transition so it appears to travel into place without flashing or overlapping a duplicate.
- Alternate each pose independently between its original image and a horizontal mirror, starting with the original on first use. Persist the next orientation across routines and app launches; alarm routines, test routines, and onboarding practice all count when the illustration appears, even if the user exits before completing the pose. Editor/catalog thumbnails do not count.
- Keep the chosen orientation throughout the large introduction, shrinking/moving animation, and small header display. Recomposition, rotation, background/resume, and camera retries must not advance alternation. Count the next-pose preview during the three-second transition as the start of that pose's appearance; entering its hold phase must not flip it again. Consecutive slots containing the same pose are separate appearances and restart the introduction with alternating orientation. Do not count the default placeholder pose before the routine starts or the completion screen.
- The animation is visual only: it must not delay pose order, transition or hold timers, scoring, camera-based detection, controls, or other routine behavior. A rapid pose change should replace and restart the visual transition for the newest pose cleanly.
- Keep the existing routine layout, wording, illustration accessibility description, and final 96-point-equivalent image slot unchanged.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineCameraScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmTheme.kt

iOS notes:
- Implement this as a presentation-only animation driven by the currently displayed guide pose, without coupling it to routine timing or detection state.

### SYNC-006 — Alarm setup card highlights the next step

Status: pending
Date: 2026-09-16
Android commit: <pending>

2026-11-10 Android update (commit <pending>). Show actual completed/total permission progress and “So your alarm rings and the camera can check your poses.” Label app-owned permission actions “Allow”, including recovery after denial. Route to settings when required. See `app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt`.

iOS implementation progress (2026-10-23):
- [x] All four readiness rows remain visible while incomplete, with completed checks, actions, and a decorative bouncing pointer on only the first incomplete action.
- [x] Pointer stops after tapping its row; existing readiness refresh and Camera/AlarmKit permission state are reused.
- [ ] Verify grant/denial/Settings recovery, pointer advancement, app resume, VoiceOver, and Reduce Motion. AlarmKit authorization supplies the three alarm capability rows together on iOS.

Changes:
- While any alarm readiness requirement is incomplete, keep all four setup rows visible in this order: Camera, Notifications, Full-screen alarms, and Exact alarms.
- Show a checkmark for each completed requirement. Keep the existing Allow or Enable action for incomplete requirements, including the existing title, detail text, permission behavior, and tap feedback.
- Show one decorative 👉 beside only the first incomplete action. Keep nudging it with short, gently spaced bounces until that row is tapped, then stop. When that requirement becomes ready, move the pointer to the next incomplete row and resume nudging until its row is tapped.
- Keep the pointer decorative for accessibility and never use it or color as the only indication that an action is tappable.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt

iOS notes:
- Reuse the app's existing readiness refresh lifecycle and permission state; do not add parallel permission tracking.

### SYNC-005 — Privacy policy website

Status: pending
Date: 2026-09-16
Android commit: <pending>

2026-11-10 Android update (commit <pending>). Add Support to Privacy & safety using https://www.yogaalarm.com/support. Both terms and support require the www host in Android link verification. See `app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt`.

iOS implementation progress (2026-10-23):
- [x] Privacy & safety is reached through header Settings; opening it dismisses Settings and shows the scrollable explanation and scalable policy action.
- [x] Privacy links use https://www.yogaalarm.com/privacy.
- [ ] Verify Settings-to-privacy presentation, policy opening, and accessibility text layout on iOS.

Changes:
- The Privacy & safety policy link opens https://www.yogaalarm.com/privacy.
- Remove the persistent Privacy & safety button from the bottom of the home screen. Place it under Settings, reached through the gear in the home header (see SYNC-012). Opening privacy closes Settings and shows the existing camera/privacy/safety explanation and Read privacy policy action. Let the explanation scroll and the policy button grow for larger text.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AppInfoSheets.kt

iOS notes:
- Use the same public policy URL.

### SYNC-004 — Completion screen stays awake for ten seconds

Status: pending
Date: 2026-09-16
Android commit: <pending>

iOS implementation progress (2026-10-23):
- [x] Session-owned monotonic ten-second foreground idle-timer deadline, immediate media/camera stop, cancellation on exit, and resume without extending the deadline.
- [ ] Lock-screen completion grace remains unmatched: the current iOS flow stops the system alarm before camera handoff and has no completed AlarmKit presentation.
- [ ] Verify real/test completion, immediate single completion recording, redraw/resume, early exit, and isolation from a subsequent routine on a physical iPhone.

Changes:
- After finishing a yoga routine, keep the completion screen awake for ten seconds. Apply this to real alarms and test routines.
- Stop alarm sound, vibration, and camera processing immediately; record a real alarm completion once, without waiting for the ten seconds.
- For a locked phone, retain the alarm's lock-screen presentation during this grace period. Afterwards restore normal screen timeout and lock-screen behavior; do not force sleep.
- Leaving early cancels the grace period. Screen recreation must preserve the original deadline, and a previous routine's timer must not affect a new alarm.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/MainActivity.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineRoute.kt

iOS notes:
- Use native idle-timer and supported alarm presentation behavior to keep the completed routine visible briefly.

### SYNC-003 — Permission setup stays on the home screen (popup reverted)

Status: pending
Date: 2026-09-16
Android commit: <pending>

iOS implementation progress (2026-10-23):
- [x] No legacy automatic permission popup; home readiness actions and explicit camera start request access, with denial/Settings recovery and no legacy setup-flag dependency. The opt-in tour invitation and first-use permission explanation are governed by the newer SYNC-016.
- [ ] Verify fresh/existing installs, cold-launch alarm routing, explicit permission prompts, and recovery on iOS. Separate Android alarm permissions are represented by AlarmKit authorization.

Changes:
- The first-launch setup popup was reverted. Do not show an automatic permission popup on first launch or subsequent launches.
- Keep the existing home-screen readiness card with actions for missing permissions, including the existing denial and settings recovery behavior.
- Request access after the user taps an existing setup action or starts the camera. Previously stored initial_setup_shown values are ignored.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineRoute.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt

iOS notes:
- If the earlier popup was implemented, remove it. Preserve existing permission controls and supported platform permissions.

### SYNC-002 — Launcher artwork and safe-area spacing

Status: pending
Date: 2026-09-11
Updated: 2026-10-10
Android commit: fcf38b3a8d17f5cbb5e073b48c26707c12827e51 (2026-10-10 artwork update; earlier changes: <pending>)

iOS implementation progress (2026-10-23):
- [x] Current `AppIcon.appiconset` contains the square sunrise/Warrior II artwork, including a 1,024-pixel source; visual inspection matches the Android artwork.
- [x] All eight current PNG sizes are opaque RGB without the old decorative frame or baked-in rounded corners.
- [ ] Verify hands/feet and overall cropping under the installed iOS mask.

Changes:
- Replace the framed launcher artwork with the supplied square artwork: a dark navy Warrior II silhouette over a coral/orange-to-yellow sunrise and navy ground, with no decorative border or baked-in rounded corners.
- Use the same artwork for all launcher sizes. Android's adaptive icon retains a uniform 4% foreground inset for safe-area spacing; the launcher supplies the final icon mask.

Relevant Android files:
- app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
- app/src/main/res/drawable/ic_launcher_foreground_inset.xml
- app/src/main/res/drawable-nodpi/ic_launcher_foreground.webp
- app/src/main/res/mipmap-mdpi/ic_launcher.png
- app/src/main/res/mipmap-hdpi/ic_launcher.png
- app/src/main/res/mipmap-xhdpi/ic_launcher.png
- app/src/main/res/mipmap-xxhdpi/ic_launcher.png
- app/src/main/res/mipmap-xxxhdpi/ic_launcher.png

iOS notes:
- Generate opaque iOS icon sizes from the new square artwork, preserving its colors, silhouette, and proportions. Let iOS apply rounded corners; do not add the old frame or transparent corners.
- Check the installed icon matches the new artwork and the pose's hands and feet remain visible within the platform mask.

### SYNC-001 — Yoga-only dismissal, emergency stops, and wake-up streak

Status: pending
Date: 2026-09-11
Android commit: <pending> (2026-10-23 full-screen ringing and notification layouts; 2026-10-17 deferred stop reset; previous streak update: 31375f9c24d5046f7eb1ad8dda6433d3a634f4b3)

2026-12-01 update (Android commit: <pending>): Finishing a ringing alarm or **Test full routine** (from the editor or after onboarding) earns one streak day on the local completion date. Show the saved count on the celebration and the same count and date checkmark on Alarm home. Completing either flow again on the same day does not add another streak day. Try pose, the short onboarding practice, and abandoned sessions do not count. A full routine test does not consume a Pro trial day or resolve a ringing alarm. Record streak progress from a completed alarm even if the Pro trial update fails; save the local streak day even when the ringing record is no longer available at the end of the session. Enable Done after the streak save succeeds. If saving fails, offer a retry for the original completion date.

iOS implementation progress (2026-10-23):
- [x] Sound/Snooze/Stop button editor order and copy, default-on Stop setting, vibration in Sound, conditional in-app Stop, and unrestricted test navigation.
- [x] Emergency 5/15-second holds with three monthly passes, after-completion warning/pass use, immediate technical camera exits, and streak-neutral system Stop recording.
- [x] Explicit alarm edits cancel pending snoozes with retryable cleanup; reconciliation retains pending snooze ownership/count.
- [x] The October implementation counts fired completions once per local day and shows the streak on home/completion/emergency UI.
- [ ] Apply the December completion logging and full-routine test eligibility update above.
- [x] `WakeProgress` uses scheduled-day accounting that preserves unscheduled weekends and all-disabled periods.
- [x] Exact due dates/effective first occurrences are tracked; `AlarmListModel` evaluates old schedules before persistence and records successful scheduling metadata, actual firing and snooze dates. Focused mutation/one-off/unchanged-schedule regressions are authored.
- [x] Normal/emergency stops preserve today’s streak and due obligation; prior unfinished due days reset on evaluation. Same-day recovery, next-day reset, repeated stops and completion-neutral stop regressions are authored.
- [x] Migration preserves saved progress and begins schedule tracking from the current time; old markers do not restore previously reset counts. Migration regressions are authored.
- [ ] Support or explicitly resolve current scheduling rejection of sound-disabled/vibration-disabled combinations and system Stop/secondary-action differences.
- [ ] Match the dedicated full-screen ringing presentation and equal-height notification controls described in the 2026-10-23 update, within supported native alarm APIs.
- [ ] Verify upcoming-shortcut routing does not start playback or mark an alarm fired, and clock/timezone rescheduling preserves snooze/count.
- [x] Adaptive zero/positive markers and completion-gated yellow pauses from SYNC-011 are implemented.
- [ ] Run the full iOS streak/lifecycle acceptance matrix, including authored `WakeProgressTests` and scheduling regressions.

Changes:
- Alarm editing has three primary rows in this order: Sound, Snooze, and "Stop button." The Stop button option defaults to on for new and existing alarms, uses the supporting text "Allow manual alarm stop," and shows the manual Stop action when enabled. Turning it off hides the normal Stop action.
- Vibration remains independently configurable but has moved into the Sound sheet. Sound-only, vibration-only, both, and neither are supported.
- When "Stop button" is off for a fired alarm, the normal Stop action is hidden and Android Back remains blocked. Snooze remains available. Test routines always retain normal navigation.
- While an alarm is ringing, its system notification offers a clear Start action, a Stop alarm action only when manual stopping is enabled, and a Snooze action only while configured snoozes remain. Stopping from the notification silences only that alarm and does not break the daily streak, so completing a later alarm that day can still continue it.
- Updated 2026-10-23: the expanded ringing notification uses the app's forest/lime palette, the alarm name and "Time to move," a full-width lime Start button, and a smaller secondary row. Stop alarm is outlined; "Snooze XX min" shows the configured duration (default 5 minutes; editor choices 5/10/15/20). Snooze stays narrow and is centered when Stop is disabled, with the same height whether Stop is present or absent. Hide Snooze when disabled or exhausted; hide the whole secondary row when neither secondary action is available. Start opens the existing active routine without dismissing the alarm or starting the camera automatically. Stop and Snooze keep their existing behavior and limits. Support light/dark notification appearance. Android supplies a shorter two-row heads-up layout with the same full-width Start hierarchy and a single-row compact layout so available actions do not depend solely on expansion. The system retains its header/expansion controls and decides popup size; automatic expanded presentation is not guaranteed on Samsung. Recreate the action hierarchy using supported native iOS alarm presentation rather than assuming Android custom views are available.
- Updated 2026-10-23 after device feedback: use a dedicated full-screen ringing presentation when the system opens a fired alarm. Show a large current local clock respecting the user's 12/24-hour setting, the alarm name, "Time to move," and phone-placement guidance on the app's soft off-white surface with forest text. Put a full-width lime Start button above smaller Stop/Snooze controls; center Snooze when Stop is hidden. Start explicitly requests camera permission if needed and starts the existing camera routine after permission is granted; opening this screen never starts the camera automatically or silences playback. Preserve normal Stop availability, configured/remaining snoozes, technical Stop after camera denial, emergency-stop confirmation, disabled Back for fired alarms, lock-screen display, screen wake/keep-awake behavior, configuration restoration and scrollable safe-area layout. Test routines retain their previous preparation screen. The full-screen alarm intent is already configured: with permission the OS can open it when locked/screen off; unlocked phones retain the notification fallback. Do not promise forced full-screen takeover while unlocked. In all Android notification layouts, Start/Stop/Snooze now have equal visible heights within that layout (48 dp collapsed/expanded; 40 dp heads-up to fit the platform's 88 dp content limit), with no inset shrinking only the secondary backgrounds.
- Responsive notification refinement (2026-10-23): Stop and Snooze fill equal-width columns in the popup/expanded view instead of small intrinsic-width buttons floating in those columns. When only one secondary action remains, center it at half the available content width; preserve equal heights. Button labels size down within 10–14 sp when space is tight (Start can reach 16 sp in the popup and 18 sp expanded). Android still reserves its icon/header/arrow space, so the app cannot make the outer notification match every phone's full screen width or force expansion.
- Dismissal recovery (2026-10-23): Android 14+ permits swiping ongoing notifications while unlocked, even though the app marks the ringing notification ongoing and not auto-cancelable. While that exact alarm service is still ringing, an explicit dismissal restores its notification controls silently. This does not silence/restart playback, change snooze counts, reopen the app, or trigger another full-screen launch. Ignore callbacks after Stop/Snooze/completion or from a different alarm, and unregister recovery when the service ends. There is no periodic repost loop. This is best-effort control recovery, not guaranteed swipe prevention or a bypass of disabled notifications, app force-stop, or OS restrictions; on iOS use supported native alarm persistence instead of recreating Android-specific receivers.
- Start popup dismissal (2026-10-27, Android commit: <pending>): when Start opens the active alarm flow, or the system opens its full-screen ringing screen, dismiss the heads-up popup so it does not cover the ringing/camera screen. Android updates the existing foreground notification silently and clears its full-screen intent, retaining notification-shade Start/Stop/Snooze controls with their existing availability rules. Keep alarm audio/vibration, routine progress and remaining snoozes unchanged; camera permission and the in-app Start flow retain their existing behavior. Reopening/recreating the flow must not re-alert. Ignore requests for finished or replaced alarms; a newly fired alarm must still show its normal initial alert. Use equivalent native iOS presentation behavior where supported.
- Notification Snooze validation (2026-10-23, Android commit: <pending>): before scheduling, require the action's alarm ID and remaining-snooze count to match the currently ringing alarm, require a positive count, and recheck that Snooze is enabled in saved settings. Ignore delayed actions after Stop/completion/successful Snooze, actions for an alarm replaced by another, and actions carrying an outdated or exhausted count. Ignored actions must neither schedule a new alarm nor stop the active one. A valid action uses the configured duration and decrements the count exactly once; if scheduling fails, leave the alarm ringing with its controls available. Apply equivalent active-alarm validation to native iOS notification actions.
- Opening a system shortcut for an upcoming alarm opens the app without starting playback or treating the alarm as fired. Ringing notifications still open the active routine.
- Rescheduling enabled alarms after a clock or timezone change must preserve any pending snooze and its remaining snooze count. Explicitly editing, disabling, or deleting an alarm still cancels its pending snooze.
- A subtle Emergency stop remains available. Before today's yoga is completed, a positive streak shows "Complete yoga before midnight to keep your N-day yoga streak." After completion today, it says stopping keeps the streak. It requires a 5-second hold while one of three monthly passes remains. After all passes are used, it requires a 15-second hold but is never blocked or paywalled. An emergency stop still consumes an available pass after today's completion.
- Camera permission denial or a camera failure provides an immediate technical Stop action. Technical exits do not consume a pass or break the streak.
- A qualifying completion starts or extends the global streak once per local calendar day. Unscheduled days without a completion preserve the count, including weekends and periods with every alarm disabled. Example: Friday count 5 remains 5 over a free weekend; completing Monday gives 6. Missing a day on which at least one alarm became due resets the streak when that calendar day ends; today remains available for completion. Snoozing preserves the existing rules. A normal or emergency stop preserves the streak and last completion date, and records today as due. A qualifying completion later that same day extends the existing streak; without completion it resets on the next local day, even if alarms were subsequently disabled or deleted. Repeated stops never increment the streak, and stopping after today's completion preserves it. Emergency stops still consume available monthly passes. Previously missed days still reset the streak when evaluated; stopping cannot restore an already broken streak.
- Persist due calendar dates and the active schedule's effective first occurrence. Before saving any alarm creation/edit/enable/disable/delete, evaluate the previous schedule through the current time. An alarm removed before it becomes due creates no obligation; removal after it became due cannot erase that day's obligation. Adding/changing an alarm cannot create past missed days. Union multiple alarms on the same date into one obligation. For a one-off alarm, retain only its actual scheduled date, including when it automatically disables as it fires; do not treat an empty weekday set as daily recurrence. Record the scheduler's exact trigger date after successful scheduling/rescheduling, including boot and clock-change rescheduling. Preserve unchanged alarms' occurrence dates when saving unrelated edits. Keep recent due-date and actual-completion markers independently of the streak count.
- On upgrade without schedule history, preserve the existing saved streak and completion dates, then begin schedule tracking from the current time. A genuinely fired alarm always marks its actual firing date as scheduled, including the first alarm after upgrade and a snooze firing. Do not retroactively judge past dates using the current alarm settings or claim to restore counts already reset by the old behavior. Preserve progress over app restarts and refresh it after alarm changes, app resume, and midnight.
- The streak appears on the alarm home screen, the completed-routine screen, and in the emergency-stop warning.
- With no streak, the home card shows count 0 and the adaptive rolling day markers described in SYNC-011.

Relevant Android files:
- app/src/main/java/com/lurremcfly/yogaalarm/model/AlarmConfig.kt
- app/src/main/java/com/lurremcfly/yogaalarm/model/WakeProgress.kt
- app/src/main/java/com/lurremcfly/yogaalarm/model/StreakSchedule.kt
- app/src/main/java/com/lurremcfly/yogaalarm/data/AlarmStore.kt
- app/src/main/java/com/lurremcfly/yogaalarm/data/WakeProgressStore.kt
- app/src/main/java/com/lurremcfly/yogaalarm/MainActivity.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/YogaAlarmRoot.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineRoute.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmRingingScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmHomeScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/AlarmEditorScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/ui/RoutineCameraScreen.kt
- app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmForegroundService.kt
- app/src/main/java/com/lurremcfly/yogaalarm/alarm/StopAlarmReceiver.kt
- app/src/main/java/com/lurremcfly/yogaalarm/alarm/SnoozeReceiver.kt
- app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmReceiver.kt
- app/src/main/java/com/lurremcfly/yogaalarm/alarm/AlarmScheduler.kt
- app/src/main/java/com/lurremcfly/yogaalarm/alarm/BootReceiver.kt
- app/src/main/res/layout/notification_alarm_expanded.xml
- app/src/main/res/layout/notification_alarm_heads_up.xml
- app/src/main/res/layout/notification_alarm_compact.xml
- app/src/main/res/layout/notification_alarm_secondary_actions.xml
- app/src/main/res/values/notification.xml
- app/src/main/res/values-night/notification.xml
- app/src/test/java/com/lurremcfly/yogaalarm/alarm/AlarmNotificationTest.kt

iOS notes:
- Verify weekday-only alarms across a weekend, a missed Monday, all alarms disabled, multiple alarms on one date, edits before/after an alarm time, one-off auto-disable, migration, restart, and month/year boundaries. For this update, leave the Android commit placeholder until a commit exists.
- Match the observable rules and copy using idiomatic iOS persistence and alarm presentation APIs.
- Verify ringing action availability with Stop on/off, Snooze on/off and exhausted snoozes; check all supported durations, long alarm names, larger text, light/dark appearance, locked/unlocked delivery, and that Start/Stop/Snooze reach the same existing flows without duplicate actions. Confirm supported native initial presentation on device instead of claiming forced expansion.
- Verify that dismissing the active Android notification restores accessible controls without replaying audio or opening UI; dismissals queued before Stop/Snooze/completion or a subsequent alarm must never restore stale controls. Test real Samsung gestures separately from the Android callback regression tests.
- Tap notification Start while unlocked and open the full-screen alarm while locked: verify the popup disappears when the alarm flow opens, including camera permission grant/denial and screen recreation. Playback and available shade controls must remain active, and the next alarm must still alert normally.
- System-level termination cannot be prevented; the setting controls supported in-app dismissal paths.

<!--
Add new items here using the next sequential SYNC-XXX ID. Keep each item focused on
observable behavior and include enough detail for an iOS agent to implement it
without reconstructing the full Android history.

### SYNC-XXX — Short descriptive title

Status: pending
Date: YYYY-MM-DD
Android commit: <commit hash if available>

Changes:
- Describe the user-facing or behavioral change.
- Describe important rules, defaults, limits, and edge cases.
- Focus on what the app should do rather than Kotlin-specific implementation.

Relevant Android files:
- path/to/file.kt
- path/to/other/file.kt

iOS notes:
- Add useful implementation or parity notes.
- Match Android behavior and UX, but use idiomatic iOS architecture.
-->

## Completed

<!-- Move items here once implemented and verified on iOS. Change Status to completed. -->
