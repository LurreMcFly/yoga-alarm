package com.lurremcfly.yogaalarm.ui

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lurremcfly.yogaalarm.alarm.AlarmForegroundService
import com.lurremcfly.yogaalarm.alarm.AlarmScheduler
import com.lurremcfly.yogaalarm.billing.OwnershipResolution
import com.lurremcfly.yogaalarm.billing.PlayBillingManager
import com.lurremcfly.yogaalarm.data.AlarmStore
import com.lurremcfly.yogaalarm.data.AlarmStorageLock
import com.lurremcfly.yogaalarm.data.AlarmOccurrenceStore
import com.lurremcfly.yogaalarm.data.ProTrialStore
import com.lurremcfly.yogaalarm.BuildConfig
import com.lurremcfly.yogaalarm.analytics.MonetizationAnalytics
import com.lurremcfly.yogaalarm.data.WakeProgressStore
import com.lurremcfly.yogaalarm.model.AlarmConfig
import com.lurremcfly.yogaalarm.model.FreeTransition
import com.lurremcfly.yogaalarm.model.TrialEnrollment
import com.lurremcfly.yogaalarm.model.YogaPose
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.time.LocalDate

private class PendingSchedule(val editorSave: Boolean)
private data class TrialReviewPrompt(val token: String, val session: Int, val completedAtMillis: Long)

@Composable
internal fun YogaAlarmRoot(
    firedAlarmId: Long?,
    firedOccurrenceToken: String?,
    cameraStartAlarmId: Long?,
    onCameraStartHandled: (Long) -> Unit,
    onFiredAlarmHandled: () -> Unit,
    onAlarmPresentationFinished: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val routineViewModel: RoutineViewModel = viewModel()
    val trialStore = remember { ProTrialStore(context.applicationContext) }
    var internalTestMode by remember { mutableStateOf(trialStore.internalTestingEnabled()) }
    var trial by remember { mutableStateOf(trialStore.enroll(BuildConfig.PRO_TRIAL_ROLLOUT_ENABLED && !internalTestMode)) }
    val analytics = remember { MonetizationAnalytics(context.applicationContext) }
    val occurrenceStore = remember { AlarmOccurrenceStore(context.applicationContext) }
    val store = remember { AlarmStore(context.applicationContext) }
    val wakeProgressStore = remember { WakeProgressStore(context.applicationContext) }
    val billingManager = remember { PlayBillingManager(context.applicationContext) }
    val billingState by billingManager.state.collectAsStateWithLifecycle()
    var alarms by remember { mutableStateOf(store.load()) }
    var wakeProgress by remember { mutableStateOf(wakeProgressStore.load()) }
    var today by remember { mutableStateOf(LocalDate.now()) }
    var presentedStreakDays by rememberSaveable { mutableStateOf(wakeProgress.streakDays) }
    var savedAlarmId by rememberSaveable { mutableStateOf<Long?>(null) }
    var internalTestPro by remember { mutableStateOf(trialStore.internalTestProEnabled()) }
    var internalTestTrial by remember { mutableStateOf(trialStore.internalTestTrialEnabled()) }
    val proEntitlement = billingState.entitlement.takeUnless { internalTestMode }
    val trialOfferAvailable = (if (internalTestTrial) billingState.copy(entitlement = null).canPurchase
        else billingState.canPurchase) && billingState.offers.isNotEmpty()
    var proPaywallOpen by rememberSaveable { mutableStateOf(false) }
    var privacySheetOpen by rememberSaveable { mutableStateOf(false) }
    var settingsSheetOpen by rememberSaveable { mutableStateOf(false) }
    val settingsPreferences = remember { context.getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
    var weekStartsOnSunday by remember {
        mutableStateOf(settingsPreferences.getBoolean("week_starts_on_sunday", false))
    }
    var route by rememberSaveable { mutableStateOf("home") }
    var editingAlarmId by rememberSaveable { mutableStateOf(-1L) }
    var pendingEditorAlarm by rememberSaveable { mutableStateOf<AlarmConfig?>(null) }
    var editorBase by rememberSaveable { mutableStateOf<AlarmConfig?>(null) }
    var cameraAlarm by rememberSaveable { mutableStateOf<AlarmConfig?>(null) }
    var routineOccurrenceToken by rememberSaveable { mutableStateOf<String?>(null) }
    var freeSettingsOpen by rememberSaveable { mutableStateOf(false) }
    var paywallEntry by rememberSaveable { mutableStateOf("manual") }
    var paywallFeature by rememberSaveable { mutableStateOf<String?>(null) }
    var testingBusy by remember { mutableStateOf(false) }
    var resumed by remember { mutableStateOf(false) }
    var reviewPauseCount by remember { mutableIntStateOf(0) }
    var reviewPrompt by remember { mutableStateOf<TrialReviewPrompt?>(null) }
    var reviewDialogOpen by remember { mutableStateOf(false) }
    val trialEnabled = !internalTestMode || internalTestTrial
    val activeTrial = trial.active && trialEnabled
    val effectivePro = (if (internalTestMode) internalTestPro else proEntitlement != null) || activeTrial
    val trialStatus = (if (proEntitlement != null || !trialEnabled) null else when {
        activeTrial -> "Pro trial · ${trial.remaining} alarm ${if (trial.remaining == 1) "day" else "days"} left"
        trial.awaitingPurchaseResolution -> "Pro trial complete. Checking purchase status."
        trial.exhausted -> "Your Pro trial is complete. Future alarms use your free settings."
        else -> null
    })
    val onboardingPreferences = remember { context.getSharedPreferences("onboarding", Context.MODE_PRIVATE) }
    var onboardingPending by rememberSaveable {
        mutableStateOf(!onboardingPreferences.getBoolean("completed_v1", false))
    }
    var onboardingInvitationOpen by rememberSaveable { mutableStateOf(false) }
    var onboardingStep by rememberSaveable {
        mutableStateOf<OnboardingStep?>(null)
    }
    val onboardingTargets = remember { OnboardingTargets() }
    var onboardingSavedAlarm by rememberSaveable { mutableStateOf<AlarmConfig?>(null) }
    var onboardingPractice by rememberSaveable { mutableStateOf(false) }
    var onboardingPracticeComplete by rememberSaveable { mutableStateOf(false) }
    var onboardingPracticePose by rememberSaveable { mutableStateOf<YogaPose?>(null) }
    fun finishOnboarding() {
        onboardingPreferences.edit().putBoolean("completed_v1", true)
            .putBoolean("permissions_introduced_v1", true).apply()
        onboardingPending = false
        onboardingInvitationOpen = false
        onboardingStep = null
        onboardingSavedAlarm = null
        if (route == "home") pendingEditorAlarm = null
    }
    val snackbarHost = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    var pendingSchedules by remember { mutableStateOf<Map<Long, PendingSchedule>>(emptyMap()) }
    var schedulingFailures by remember { mutableStateOf<Map<Long, Boolean>>(emptyMap()) }
    fun showScheduleResult(alarm: AlarmConfig, persisted: Boolean) {
        val message = when {
            !persisted -> "Couldn’t save the scheduling result. Alarm needs attention."
            alarm.scheduleNeedsRepair -> "Couldn’t enable alarm. It’s saved and switched off. Check alarm permissions or retry."
            alarm.enabled -> AlarmScheduler.confirmation(alarm)
            else -> "Alarm switched off"
        }
        snackbarHost.currentSnackbarData?.dismiss()
        snackbarScope.launch { snackbarHost.showSnackbar(message) }
    }
    fun scheduleAlarm(id: Long, expected: AlarmConfig? = null, retry: Boolean = false, enabled: Boolean? = null, showSuccess: Boolean = true) {
        val operation = PendingSchedule(editorSave = false)
        pendingSchedules = pendingSchedules + (id to operation)
        schedulingFailures = schedulingFailures - id
        snackbarScope.launch {
            val (requested, result) = withContext(Dispatchers.IO) {
                val latest = expected ?: store.load().firstOrNull { it.id == id }
                latest to latest?.let { store.schedule(it, retry, enabled) }
            }
            if (pendingSchedules[id] !== operation) return@launch
            val (latestAlarm, latestProgress) = withContext(Dispatchers.IO) {
                store.load().firstOrNull { it.id == id } to wakeProgressStore.load()
            }
            if (pendingSchedules[id] !== operation) return@launch
            wakeProgress = latestProgress
            pendingSchedules = pendingSchedules - id
            if (result == null || latestAlarm != result.alarm) return@launch
            // Publish only this operation's fields; another alarm may have changed during IO.
            alarms = alarms.map { if (it.id == id && (it == requested || it == result.alarm)) result.alarm else it }
            if (!result.persisted) schedulingFailures = schedulingFailures + (id to (enabled ?: true))
            if (!showSuccess && result.persisted && !result.alarm.scheduleNeedsRepair) return@launch
            showScheduleResult(result.alarm, result.persisted)
        }
    }
    suspend fun saveAlarm(config: AlarmConfig, base: AlarmConfig?): AlarmConfig? {
        if (pendingSchedules[config.id]?.editorSave == true) return null
        val operation = PendingSchedule(editorSave = true)
        pendingSchedules = pendingSchedules + (config.id to operation)
        val saved = withContext(Dispatchers.IO) {
            store.saveEdited(config, base, billingManager.state.value.entitlement != null, enableOnSave = true)
        }
        val (current, progress) = withContext(Dispatchers.IO) {
            store.load().firstOrNull { it.id == config.id } to wakeProgressStore.load()
        }
        if (pendingSchedules[config.id] !== operation) return null
        pendingSchedules = pendingSchedules - config.id
        wakeProgress = progress
        alarms = when {
            current == null -> alarms.filterNot { it.id == config.id }
            alarms.any { it.id == config.id } -> alarms.map { if (it.id == config.id) current else it }
            else -> alarms + current
        }
        if (saved == null) {
            snackbarScope.launch { snackbarHost.showSnackbar("Couldn’t save alarm. Review your routine and try Save again.") }
            return null
        }
        if (current == null) return null
        if (base == null) analytics.recordOnce("first_alarm_saved", "installation")
        if (!internalTestMode && activeTrial && !saved.customization.isFree) {
            analytics.record("trial_customization_saved", mapOf(
                "pose_count" to saved.routine.size.toString(),
                "hold_customized" to saved.routine.any { it.durationSeconds != 20 }.toString(),
                "sound_customized" to (!saved.sound.isFree).toString(),
            ))
        }
        schedulingFailures = schedulingFailures - saved.id
        showScheduleResult(current, persisted = true)
        return current
    }
    var firedRoutine by rememberSaveable { mutableStateOf(false) }
    var fullRoutineTest by rememberSaveable { mutableStateOf(false) }
    var remainingSnoozes by rememberSaveable { mutableStateOf(0) }
    fun closeFiredAlarm(token: String?, preserveSnooze: Boolean = false) {
        if (token != routineOccurrenceToken || (firedOccurrenceToken != null && token != firedOccurrenceToken && firedAlarmId != null)) return
        context.startService(Intent(context, AlarmForegroundService::class.java)
            .setAction(AlarmForegroundService.ACTION_STOP_ALARM)
            .putExtra(AlarmScheduler.EXTRA_ALARM_ID, cameraAlarm?.id ?: -1L)
            .putExtra(AlarmScheduler.EXTRA_OCCURRENCE_TOKEN, token)
            .putExtra(AlarmForegroundService.EXTRA_PRESERVE_OCCURRENCE, preserveSnooze))
        onAlarmPresentationFinished()
        reviewPrompt = null
        reviewDialogOpen = false
        firedRoutine = false
        remainingSnoozes = 0
        trial = trialStore.load()
        alarms = store.load()
        wakeProgress = wakeProgressStore.load()
        pendingEditorAlarm = null
        cameraAlarm = null
        routineOccurrenceToken = null
        route = "home"
    }
    var readinessRefresh by remember { mutableStateOf(0) }
    var permissionFlowInFlight by rememberSaveable { mutableStateOf(false) }
    val permissionPreferences = remember {
        context.getSharedPreferences("alarm_readiness", android.content.Context.MODE_PRIVATE)
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { permissionFlowInFlight = false; readinessRefresh += 1 }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        recordCameraPermissionResult(context, granted)
        permissionFlowInFlight = false
        readinessRefresh += 1
    }
    val fixCamera: () -> Unit = {
        if (!openSettingsForDeniedCamera(context)) {
            permissionFlowInFlight = true
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    val fixNotifications: () -> Unit = {
        val activity = context as? Activity
        val requested = permissionPreferences.getBoolean("notifications_requested", false)
        val channelBlocked = context.getSystemService(NotificationManager::class.java)
            .getNotificationChannel(AlarmForegroundService.CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE
        if (channelBlocked) {
            context.startActivity(Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .putExtra(Settings.EXTRA_CHANNEL_ID, AlarmForegroundService.CHANNEL_ID))
        } else if ((Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !requested) ||
            activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
        ) {
            permissionPreferences.edit().putBoolean("notifications_requested", true).apply()
            permissionFlowInFlight = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
        }
    }
    val fixFullScreen: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            context.startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:${context.packageName}")))
        }
    }
    val fixExactAlarms: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
        }
    }

    DisposableEffect(billingManager) {
        billingManager.start()
        onDispose { billingManager.close() }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        resumed = true
        today = LocalDate.now()
        billingManager.start()
        readinessRefresh += 1
        alarms = store.load()
        wakeProgress = wakeProgressStore.load()
        trial = trialStore.load()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        resumed = false
        reviewPauseCount++
        reviewPrompt = null
        reviewDialogOpen = false
    }
    LaunchedEffect(internalTestMode, trial.transition) {
        val observed = trial
        val testing = internalTestMode
        withContext(Dispatchers.IO) {
            if (!testing) {
                val variant = if (observed.enrollment == TrialEnrollment.PREVIEW) "trial" else observed.enrollment.name.lowercase()
                analytics.setAssignment(variant, 1, observed.enrolledAt)
            }
            analytics.recordOnce("first_launch", "installation")
            if (!testing) {
                analytics.recordOnce("experiment_assigned", "installation")
                if (observed.exhausted && observed.transition == FreeTransition.APPLIED) {
                    analytics.recordOnce("free_transition_applied", "preview_v1")
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            occurrenceStore.pendingCompletions().sortedBy { it.completedAt }
                .forEach(wakeProgressStore::recordOccurrenceCompletion)
        }
        wakeProgress = wakeProgressStore.load()
    }
    LaunchedEffect(billingState.entitlement, billingState.deferTrialConversion, billingState.recoverablePaidAccess, trial.transition, internalTestMode, internalTestPro, internalTestTrial) {
        withContext(Dispatchers.IO) {
            synchronized(AlarmStorageLock) {
                val state = billingManager.state.value
                trialStore.reconcile(state.entitlement != null, state.deferTrialConversion, state.recoverablePaidAccess,
                    state.ownershipResolution == OwnershipResolution.RESOLVED)
            }
        }
        trial = trialStore.load()
        alarms = store.load()
        if (trialStore.hasPaidAccess(billingManager.state.value.entitlement != null)) {
            proPaywallOpen = false
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            val currentDate = LocalDate.now()
            if (currentDate != today) {
                today = currentDate
                wakeProgress = wakeProgressStore.load()
            }
        }
    }
    val cameraReady = remember(readinessRefresh) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }
    LaunchedEffect(cameraReady) {
        if (cameraReady) recordCameraPermissionResult(context, granted = true)
    }
    val notificationsReady = remember(readinessRefresh) {
        val channelEnabled = context.getSystemService(NotificationManager::class.java)
            .getNotificationChannel(AlarmForegroundService.CHANNEL_ID)
            ?.importance
            ?.let { it != NotificationManager.IMPORTANCE_NONE }
            ?: false
        (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled() && channelEnabled
    }
    val fullScreenReady = remember(readinessRefresh) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE ||
            context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()
    }
    val exactAlarmsReady = remember(readinessRefresh) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    }
    val alarmReady = cameraReady && notificationsReady && fullScreenReady && exactAlarmsReady
    val canOfferOnboarding = onboardingPending && route == "home" &&
        onboardingStep == null && firedAlarmId == null && !firedRoutine &&
        !settingsSheetOpen && !privacySheetOpen && !proPaywallOpen
    LaunchedEffect(canOfferOnboarding) {
        if (canOfferOnboarding) {
            delay(600)
            onboardingInvitationOpen = true
        } else {
            onboardingInvitationOpen = false
        }
    }

    LaunchedEffect(exactAlarmsReady) {
        withContext(Dispatchers.IO) { store.load() }
            .filter { it.enabled || (exactAlarmsReady && it.scheduleNeedsRepair) }
            .filterNot { it.id in pendingSchedules }
            .forEach { scheduleAlarm(it.id, expected = it, retry = it.scheduleNeedsRepair, showSuccess = false) }
    }
    LaunchedEffect(firedAlarmId, firedOccurrenceToken) {
        val alarmId = firedAlarmId ?: return@LaunchedEffect
        val occurrence = occurrenceStore.find(firedOccurrenceToken) ?: return@LaunchedEffect
        if (occurrence.alarm.id != alarmId) return@LaunchedEffect
        if (occurrence.terminal) { onFiredAlarmHandled(); return@LaunchedEffect }
        if (!firedRoutine || routineOccurrenceToken != occurrence.token) routineViewModel.stop()
        alarms = store.load()
        val fired = occurrence.alarm
        routineOccurrenceToken = occurrence.token
        proPaywallOpen = false
        privacySheetOpen = false
        settingsSheetOpen = false
        freeSettingsOpen = false
        onboardingPractice = false
        onboardingPracticeComplete = false
        onboardingPending = !onboardingPreferences.getBoolean("completed_v1", false)
        onboardingInvitationOpen = false
        onboardingStep = null
        editingAlarmId = fired.id
        pendingEditorAlarm = fired
        cameraAlarm = fired
        firedRoutine = true
        fullRoutineTest = false
        remainingSnoozes = if (fired.snoozeEnabled) {
            occurrence.remainingSnoozes.coerceIn(0, fired.snoozeCount)
        } else {
            0
        }
        route = "camera"
        onFiredAlarmHandled()
    }

    val keyguard = context.getSystemService(KeyguardManager::class.java)
    val safeHome = resumed && !keyguard.isKeyguardLocked &&
        route == "home" && !firedRoutine && firedAlarmId == null &&
        AlarmForegroundService.ringingAlarm.value == null && !occurrenceStore.hasInFlight() && !onboardingPending && onboardingStep == null &&
        !onboardingInvitationOpen && !permissionFlowInFlight && !settingsSheetOpen && !privacySheetOpen && !freeSettingsOpen
    fun testingBlocked(): Boolean {
        return !resumed || route != "home" ||
            firedRoutine || firedAlarmId != null || AlarmForegroundService.ringingAlarm.value != null ||
            occurrenceStore.hasInFlight() || onboardingPending || onboardingStep != null ||
            onboardingInvitationOpen || permissionFlowInFlight || proPaywallOpen ||
            context.getSystemService(KeyguardManager::class.java).isKeyguardLocked
    }
    fun changeTestingState(change: () -> Boolean) {
        if (testingBusy || testingBlocked()) return
        testingBusy = true
        snackbarScope.launch {
            try {
                val saved = withContext(Dispatchers.IO) { change() }
                if (saved) {
                    internalTestMode = trialStore.internalTestingEnabled()
                    internalTestPro = trialStore.internalTestProEnabled()
                    internalTestTrial = trialStore.internalTestTrialEnabled()
                    trial = trialStore.load()
                }
            } finally {
                testingBusy = false
            }
        }
    }
    LaunchedEffect(alarms, editingAlarmId) {
        val current = alarms.firstOrNull { it.id == editingAlarmId }
        val base = editorBase
        if (current != null && base != null && current.customization != base.customization) {
            editorBase = base.copy(routine = current.routine, sound = current.sound,
                trialFallback = current.trialFallback, trialCustomization = current.trialCustomization, trialOriginal = current.trialOriginal)
            pendingEditorAlarm = pendingEditorAlarm?.copy(routine = current.routine, sound = current.sound,
                trialFallback = current.trialFallback, trialCustomization = current.trialCustomization, trialOriginal = current.trialOriginal)
        }
    }
    val canShowReview = route == "camera" && resumed && firedRoutine && firedAlarmId == null && trialEnabled && !trial.retired &&
        !trial.reviewRequested && !trialStore.hasPaidAccess(billingState.entitlement != null)
    LaunchedEffect(reviewPrompt, canShowReview, routineOccurrenceToken) {
        val prompt = reviewPrompt ?: return@LaunchedEffect
        if (!canShowReview || prompt.token != routineOccurrenceToken) {
            reviewPrompt = null
            reviewDialogOpen = false
            return@LaunchedEffect
        }
        delay((prompt.completedAtMillis + 5_000L - SystemClock.elapsedRealtime()).coerceAtLeast(0))
        if (!resumed || keyguard.isKeyguardLocked || trialStore.hasPaidAccess(billingManager.state.value.entitlement != null) ||
            SystemClock.elapsedRealtime() >= prompt.completedAtMillis + 10_000L
        ) {
            reviewPrompt = null
            return@LaunchedEffect
        }
        reviewDialogOpen = true
        if (!internalTestMode) analytics.record("trial_review_prompt_shown", mapOf("session" to prompt.session.toString()))
    }
    LaunchedEffect(safeHome, trial.pendingMilestone, trialOfferAvailable, proPaywallOpen, internalTestMode, internalTestPro, internalTestTrial) {
        if (trial.pendingMilestone != 5 || !safeHome || proPaywallOpen || (!BuildConfig.PRO_TRIAL_ROLLOUT_ENABLED && !internalTestTrial) ||
            !trialEnabled || !trialOfferAvailable || trialStore.hasPaidAccess(billingManager.state.value.entitlement != null)) return@LaunchedEffect
        paywallEntry = "expiry"
        proPaywallOpen = true
    }
    val paywallVisible = proPaywallOpen && resumed && !firedRoutine && firedAlarmId == null &&
        !context.getSystemService(KeyguardManager::class.java).isKeyguardLocked
    var paywallMeasured by remember(proPaywallOpen) { mutableStateOf(false) }
    LaunchedEffect(paywallVisible, trialOfferAvailable) {
        if (paywallVisible && proEntitlement == null) {
            if (trialOfferAvailable) {
                if (!paywallMeasured) {
                    if (!internalTestMode) analytics.record("paywall_viewed", mapOf("entry_point" to paywallEntry))
                    paywallMeasured = true
                }
                if (paywallEntry == "expiry" && trial.pendingMilestone == 5 && safeHome) {
                    withContext(Dispatchers.IO) { trialStore.markPresented(5) }
                    trial = trialStore.load()
                    if (!internalTestMode) analytics.record("trial_milestone_presented", mapOf("milestone" to "5"))
                }
            } else if (!internalTestMode) analytics.record("offer_unavailable", mapOf("entry_point" to paywallEntry))
        }
    }

    val navigation = updateTransition(route, label = "Alarm screen")
    Box(Modifier.fillMaxSize()) {
        navigation.AnimatedContent(transitionSpec = {
            if (initialState == "home" && targetState == "editor") {
                (fadeIn(tween(1_100, delayMillis = 100)) + slideInVertically(tween(1_100, delayMillis = 100)) { it / 24 }) togetherWith
                    fadeOut(tween(450))
            } else {
                EnterTransition.None togetherWith ExitTransition.None
            }
        }) { screen ->
            when (screen) {
                "editor" -> {
                    val current = alarms.firstOrNull { it.id == editingAlarmId }
                    val initial = pendingEditorAlarm?.let { draft ->
                        if (current != null && current.customization != editorBase?.customization) draft.copy(
                            routine = current.routine, sound = current.sound, trialFallback = current.trialFallback,
                            trialCustomization = current.trialCustomization, trialOriginal = current.trialOriginal,
                        ) else draft
                    } ?: current
                        ?: AlarmConfig.create(editingAlarmId)
                    AlarmEditorScreen(
                        initialAlarm = initial,
                        existingAlarmNames = alarms.filter { it.id != initial.id }.map { it.name },
                        weekStartsOnSunday = weekStartsOnSunday,
                        isPro = effectivePro,
                        trialActive = activeTrial && proEntitlement == null,
                        onUpgrade = { feature ->
                            paywallEntry = "locked_feature"
                            paywallFeature = when (feature) {
                                "pose" -> "Pro unlocks all nine poses, including this pose."
                                "duration" -> "Pro lets you choose holds of 5, 10, 15, 20, 30, 45 or 60 seconds."
                                "count" -> "Pro lets you choose 1–10 poses for your routine."
                                "sound" -> "Pro unlocks all ten alarm sounds."
                                else -> null
                            }
                            proPaywallOpen = true
                        },
                        onCancel = {
                            pendingEditorAlarm = null
                            route = "home"
                        },
                        onSave = { saved ->
                            val base = editorBase
                            snackbarScope.launch {
                                val actual = saveAlarm(saved, base) ?: return@launch
                                if (route != "editor" || editingAlarmId != saved.id || firedRoutine) return@launch
                                savedAlarmId = saved.id
                                pendingEditorAlarm = null
                                route = "home"
                                if (onboardingStep == OnboardingStep.Save) {
                                    onboardingSavedAlarm = actual
                                    onboardingStep = OnboardingStep.Complete
                                }
                            }
                        },
                        onTestRoutine = { draft ->
                            pendingEditorAlarm = draft
                            cameraAlarm = draft
                            firedRoutine = false
                            fullRoutineTest = true
                            onboardingPractice = false
                            route = "camera"
                        },
                        onTestPose = { draft, step ->
                            pendingEditorAlarm = draft
                            cameraAlarm = draft.copy(routine = listOf(step))
                            firedRoutine = false
                            fullRoutineTest = false
                            onboardingPractice = false
                            route = "camera"
                        },
                        onboardingStep = onboardingStep.takeIf { firedAlarmId == null && !firedRoutine },
                        onboardingTargets = onboardingTargets,
                        onOnboardingStep = { step, draft ->
                            pendingEditorAlarm = draft
                            onboardingStep = step
                            if (step == OnboardingStep.Add) route = "home"
                        },
                        onSkipOnboarding = ::finishOnboarding,
                        onPractice = { draft ->
                            pendingEditorAlarm = draft
                            cameraAlarm = draft.copy(
                                routine = listOf(draft.routine.first().copy(durationSeconds = 5)),
                                soundEnabled = false, vibrationEnabled = false,
                            )
                            onboardingPractice = true
                            onboardingPracticeComplete = false
                            onboardingPracticePose = draft.routine.first().pose
                            firedRoutine = false
                            fullRoutineTest = false
                            route = "camera"
                        },
                        practiceComplete = onboardingPracticeComplete && onboardingPracticePose == initial.routine.firstOrNull()?.pose,
                    )
                }
                "camera" -> {
                    val testAlarm = cameraAlarm ?: pendingEditorAlarm ?: AlarmConfig.create(editingAlarmId)
                    val routeToken = routineOccurrenceToken
                    val earnsStreak = firedRoutine || fullRoutineTest
                    CameraPermissionRoute(
                        alarm = testAlarm,
                        occurrenceToken = routeToken,
                        viewModel = routineViewModel,
                        onRoutineComplete = { token, completedAt ->
                            if (onboardingPractice) {
                                onboardingPracticeComplete = true
                            } else if (earnsStreak) {
                                val alarmToken = token?.takeIf { firedRoutine && it == routineOccurrenceToken }
                                val reviewStart = SystemClock.elapsedRealtime()
                                val pauseCount = reviewPauseCount
                                val reviewAllowedAtCompletion = resumed && !keyguard.isKeyguardLocked
                                var reviewSession: Int? = null
                                wakeProgress = withContext(NonCancellable + Dispatchers.IO) {
                                    val committed = alarmToken != null && trialStore.complete(alarmToken, completedAt,
                                        paid = { billingManager.state.value.entitlement != null },
                                        verifying = { billingManager.state.value.deferTrialConversion },
                                        onReviewSession = { reviewSession = it })
                                    val saved = wakeProgressStore.recordCompletion(completedAt, alarmToken)
                                    if (committed) {
                                        analytics.recordOnce("first_real_alarm_completed", "installation")
                                        analytics.recordOnce("alarm_day_completed", completedAt.toLocalDate().toString())
                                    }
                                    saved
                                }
                                today = LocalDate.now()
                                if (firedRoutine) {
                                    trial = trialStore.load()
                                    alarms = store.load()
                                }
                                val session = reviewSession
                                if (alarmToken != null && session != null && reviewAllowedAtCompletion && pauseCount == reviewPauseCount &&
                                    resumed && !keyguard.isKeyguardLocked && alarmToken == routineOccurrenceToken
                                ) {
                                    reviewPrompt = TrialReviewPrompt(alarmToken, session, reviewStart)
                                }
                            }
                        },
                        onCompletionPresentationFinished = { if (routeToken == routineOccurrenceToken && firedAlarmId == null) onAlarmPresentationFinished() },
                        isFiredAlarm = firedRoutine,
                        earnsStreak = earnsStreak,
                        cameraStartRequested = firedRoutine && cameraStartAlarmId == testAlarm.id && routeToken == firedOccurrenceToken,
                        onCameraStartHandled = { onCameraStartHandled(testAlarm.id) },
                        isOnboardingPractice = onboardingPractice,
                        remainingSnoozes = remainingSnoozes,
                        emergencyPassesRemaining = wakeProgress.emergencyPassesRemaining,
                        streakDays = wakeProgress.streakDays,
                        completedToday = wakeProgress.lastCompletionDate == java.time.LocalDate.now(),
                        onSnooze = {
                            val scheduled = AlarmScheduler.scheduleSnooze(
                                context = context,
                                alarmId = testAlarm.id,
                                minutes = testAlarm.snoozeMinutes,
                                remainingSnoozes = (remainingSnoozes - 1).coerceAtLeast(0),
                                occurrenceToken = routeToken,
                            )
                            if (scheduled) {
                                closeFiredAlarm(routeToken, preserveSnooze = true)
                            }
                        },
                        onBack = {
                            if (firedRoutine) {
                                closeFiredAlarm(routeToken)
                            } else {
                                if (onboardingPractice) {
                                    val complete = routineViewModel.uiState.value.phase == RoutinePhase.COMPLETE
                                    onboardingPracticeComplete = complete
                                    onboardingStep = if (complete) OnboardingStep.Save else OnboardingStep.Placement
                                    onboardingPractice = false
                                }
                                cameraAlarm = null
                                readinessRefresh += 1
                                route = if (pendingEditorAlarm == null) "home" else "editor"
                            }
                        },
                        onStopAlarm = {
                            if (routeToken == routineOccurrenceToken) {
                                wakeProgress = wakeProgressStore.recordStop(consumeEmergencyPass = false)
                                closeFiredAlarm(routeToken)
                            }
                        },
                        onEmergencyStopAlarm = {
                            if (routeToken == routineOccurrenceToken) {
                                wakeProgress = wakeProgressStore.recordStop(consumeEmergencyPass = true)
                                closeFiredAlarm(routeToken)
                            }
                        },
                        onTechnicalStopAlarm = { closeFiredAlarm(routeToken) },
                    )
                }
                else -> AlarmHomeScreen(
                    alarms = alarms,
                    schedulingIds = pendingSchedules.keys,
                    schedulingFailures = schedulingFailures.keys,
                    onRetrySchedule = { id ->
                        if (id !in pendingSchedules) {
                            val enabled = schedulingFailures[id]
                            scheduleAlarm(id, retry = enabled == null, enabled = enabled)
                        }
                    },
                    streakDays = wakeProgress.streakDays,
                    previousStreakDays = presentedStreakDays,
                    bestStreakDays = wakeProgress.bestStreakDays,
                    today = today,
                    completedDates = wakeProgress.completedDates,
                    pausedDates = wakeProgress.pausedDates(today),
                    scheduledDates = wakeProgress.scheduledDates,
                    weekStartsOnSunday = weekStartsOnSunday,
                    onStreakPresented = { presentedStreakDays = wakeProgress.streakDays },
                    savedAlarmId = savedAlarmId,
                    onSavedAlarmPresented = { if (savedAlarmId == it) savedAlarmId = null },
                    isPro = if (internalTestMode) internalTestPro else proEntitlement != null,
                    offlineAccessExpired = billingState.offlineAccessExpired && !internalTestMode,
                    onRestorePurchases = billingManager::restorePurchases,
                    trialDaysRemaining = trial.remaining.takeIf { trialEnabled && proEntitlement == null && (trial.active || trial.exhausted) },
                    onOpenPro = { if (onboardingStep == null) {
                        paywallEntry = "home"
                        paywallFeature = null
                        proPaywallOpen = true
                    } },
                    onOpenSettings = { if (onboardingStep == null) {
                        trial = trialStore.load()
                        settingsSheetOpen = true
                    } },
                    cameraReady = cameraReady,
                    notificationsReady = notificationsReady,
                    fullScreenReady = fullScreenReady,
                    exactAlarmsReady = exactAlarmsReady,
                    onFixCamera = fixCamera,
                    onFixNotifications = fixNotifications,
                    onFixFullScreen = fixFullScreen,
                    onFixExactAlarms = fixExactAlarms,
                    onAddAlarm = {
                        val draft = pendingEditorAlarm.takeIf { onboardingStep == OnboardingStep.Add }
                            ?: AlarmConfig.create(existingNames = alarms.map { it.name })
                        editingAlarmId = draft.id
                        editorBase = null
                        pendingEditorAlarm = draft
                        if (onboardingStep == OnboardingStep.Add) onboardingStep = OnboardingStep.Time
                        route = "editor"
                    },
                    onEditAlarm = {
                        if (onboardingStep == null) {
                            editingAlarmId = it
                            editorBase = alarms.firstOrNull { alarm -> alarm.id == it }
                            pendingEditorAlarm = null
                            route = "editor"
                        }
                    },
                    onToggleAlarm = { id, enabled ->
                        if (onboardingStep == null && id !in pendingSchedules) {
                            scheduleAlarm(id, enabled = enabled)
                        }
                    },
                    onDeleteAlarm = { id ->
                        if (onboardingStep == null) {
                            pendingSchedules = pendingSchedules - id
                            schedulingFailures = schedulingFailures - id
                            snackbarScope.launch {
                                val deleted = withContext(Dispatchers.IO) { store.delete(id) }
                                if (deleted) alarms = alarms.filterNot { it.id == id }
                                else snackbarScope.launch { snackbarHost.showSnackbar("Couldn’t delete alarm. It remains saved.") }
                                wakeProgress = withContext(Dispatchers.IO) { wakeProgressStore.load() }
                            }
                        }
                    },
                    onReorderAlarms = { reordered ->
                        if (onboardingStep == null) {
                            alarms = store.reorder(reordered.map { it.id })
                        }
                    },
                    reorderingEnabled = onboardingStep == null,
                    onboardingTargets = onboardingTargets,
                )
            }
        }
        if (route == "home" && firedAlarmId == null && !firedRoutine) {
            onboardingStep?.let { step ->
                val tourAlarm = onboardingSavedAlarm?.let { saved -> alarms.firstOrNull { it.id == saved.id } } ?: pendingEditorAlarm
                OnboardingOverlay(step, onboardingTargets, tourAlarm,
                    alarmReady = alarmReady && tourAlarm?.id !in pendingSchedules && tourAlarm?.id !in schedulingFailures,
                    trialActive = activeTrial && proEntitlement == null,
                    onCustomize = if (effectivePro) ({
                        val saved = onboardingSavedAlarm
                        finishOnboarding()
                        if (saved != null) {
                            editorBase = saved; editingAlarmId = saved.id; pendingEditorAlarm = null; route = "editor"
                        }
                    }) else null,
                    onStep = {
                        if (step == OnboardingStep.Permissions) {
                            onboardingPreferences.edit().putBoolean("permissions_introduced_v1", true).apply()
                        }
                        onboardingStep = it
                    }, onSkip = ::finishOnboarding, onPractice = {},
                    permissionContent = {
                        AlarmReadinessCard(cameraReady, notificationsReady, fullScreenReady, exactAlarmsReady,
                            fixCamera, fixNotifications, fixFullScreen, fixExactAlarms)
                    },
                    onTest = {
                        val saved = onboardingSavedAlarm
                        if (saved != null) {
                            finishOnboarding()
                            pendingEditorAlarm = null
                            cameraAlarm = saved
                            firedRoutine = false
                            fullRoutineTest = true
                            route = "camera"
                        }
                    },
                )
            }
        }
        SnackbarHost(snackbarHost, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
        if (navigation.isRunning && route == "editor" && navigation.currentState == "home") {
            Box(Modifier.matchParentSize().pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                }
            })
        }
    }

    if (onboardingInvitationOpen && canOfferOnboarding) {
        OnboardingInvitation(
            cardBounds = onboardingTargets.readinessBounds,
            onStart = {
                onboardingPending = false
                onboardingInvitationOpen = false
                onboardingStep = if (!alarmReady && !onboardingPreferences.getBoolean("permissions_introduced_v1", false)) {
                    OnboardingStep.Permissions
                } else OnboardingStep.Welcome
            },
            onLater = ::finishOnboarding,
        )
    }

    fun openLink(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    fun openRatingListing(params: Map<String, String>) {
        try {
            openLink("https://play.google.com/store/apps/details?id=com.lurremcfly.yogaalarm")
            if (!internalTestMode) analytics.record("trial_review_store_opened", params)
            snackbarScope.launch {
                withContext(NonCancellable + Dispatchers.IO) { trialStore.markReviewRequested() }
                trial = trialStore.load()
            }
        } catch (_: ActivityNotFoundException) {
            snackbarScope.launch { snackbarHost.showSnackbar("Couldn’t open Google Play.") }
        }
    }

    val prompt = reviewPrompt
    if (prompt != null && reviewDialogOpen && canShowReview && !keyguard.isKeyguardLocked) {
        val params = mapOf("session" to prompt.session.toString())
        val dismissReview: () -> Unit = {
            reviewPrompt = null
            reviewDialogOpen = false
            if (!internalTestMode) analytics.record("trial_review_later", params)
        }
        AlertDialog(
            onDismissRequest = dismissReview,
            title = { Text("Would you like to rate Yoga Alarm on Google Play?") },
            dismissButton = { TextButton(onClick = dismissReview) { Text("Maybe later") } },
            confirmButton = {
                TextButton(onClick = {
                    reviewPrompt = null
                    reviewDialogOpen = false
                    openRatingListing(params)
                }) { Text("Rate on Google Play") }
            },
        )
    }

    if (paywallVisible) {
        ProPaywallSheet(
            onOpenLink = ::openLink,
            entitlement = proEntitlement,
            subscriptionAutoRenewing = billingState.subscriptionAutoRenewing.takeUnless { internalTestMode },
            prices = billingState.offers.mapValues { it.value.formattedPrice },
            billingReady = billingState.connected,
            loadingPrices = billingState.loadingOffers,
            purchaseInProgress = billingState.purchasing,
            catalogSettled = billingState.catalogSettled,
            canPurchase = billingState.canPurchase && !internalTestPro && !internalTestTrial,
            internalPreviewOnly = internalTestTrial,
            offlineAccessExpired = billingState.offlineAccessExpired && !internalTestMode,
            verifyingPurchase = billingState.verifyingPurchases,
            pendingPayment = billingState.pendingPurchase,
            trialActive = activeTrial && proEntitlement == null,
            trialExhausted = trialEnabled && trial.exhausted && proEntitlement == null,
            entryFeature = paywallFeature,
            customizationSummary = if (trialEnabled && (trial.active || trial.exhausted)) {
                if (alarms.all { it.customization.isFree }) "Your current routine can continue free unchanged."
                else "Pro keeps your customized poses, timing and sounds. Your alarms and streak remain available free."
            } else null,
            onViewFreeSettings = { proPaywallOpen = false; freeSettingsOpen = true },
            onPlanSelected = { if (!internalTestMode) analytics.record("plan_selected", mapOf("plan" to it.name.lowercase(), "entry_point" to paywallEntry)) },
            billingMessage = billingState.message,
            onDismiss = { proPaywallOpen = false },
            onPurchase = { selectedPlan ->
                if (!internalTestTrial && (!internalTestMode || !internalTestPro)) billingManager.purchase(context as Activity, selectedPlan)
            },
            onRestorePurchases = billingManager::restorePurchases,
            onRetry = billingManager::start,
            onManageSubscription = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_SUBSCRIPTIONS_URL)))
            },
        )
    }

    if (settingsSheetOpen) {
        AppSettingsSheet(
            entitlement = proEntitlement,
            testAccessMode = internalTestMode && !internalTestTrial,
            testProAccess = internalTestPro,
            trialStatus = trialStatus,
            offlineAccessExpired = billingState.offlineAccessExpired && !internalTestMode,
            onRestorePurchases = billingManager::restorePurchases,
            subscriptionAutoRenewing = billingState.subscriptionAutoRenewing.takeUnless { internalTestMode },
            weekStartsOnSunday = weekStartsOnSunday,
            onWeekStartsOnSundayChange = {
                weekStartsOnSunday = it
                settingsPreferences.edit().putBoolean("week_starts_on_sunday", it).apply()
            },
            onDismiss = { settingsSheetOpen = false },
            onOpenPro = {
                settingsSheetOpen = false
                paywallEntry = "settings"
                paywallFeature = null
                proPaywallOpen = true
            },
            onManageSubscription = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_SUBSCRIPTIONS_URL)))
            },
            onRateApp = { openRatingListing(mapOf("entry_point" to "settings")) },
            onOpenPrivacy = {
                settingsSheetOpen = false
                privacySheetOpen = true
            },
            onOpenHelp = {
                settingsSheetOpen = false
                onboardingPending = false
                onboardingInvitationOpen = false
                pendingEditorAlarm = null
                onboardingSavedAlarm = null
                onboardingPracticeComplete = false
                onboardingStep = OnboardingStep.Welcome
                route = "home"
            },
            monetizationTesting = {
                if (BuildConfig.PAYMENT_FLOW_TESTING) MonetizationTestingSection(
                    testingMode = internalTestMode,
                    proAccess = internalTestPro,
                    trialDaysRemaining = trial.remaining.takeIf { internalTestTrial },
                    enabled = !testingBusy && !testingBlocked(),
                    onTestingModeChange = { enabled ->
                        changeTestingState { trialStore.setInternalTestingEnabled(enabled, ::testingBlocked) }
                    },
                    onProAccessChange = { enabled ->
                        changeTestingState { trialStore.setInternalTestProEnabled(enabled, ::testingBlocked) }
                    },
                    onTrialDaysRemainingChange = { remaining ->
                        changeTestingState { trialStore.setInternalTrialDaysRemaining(remaining, blocked = ::testingBlocked) }
                    },
                )
            },
        )
    }

    if (privacySheetOpen) {
        PrivacyInfoSheet(
            onDismiss = { privacySheetOpen = false },
            onOpenLink = ::openLink,
        )
    }

    if (freeSettingsOpen && !firedRoutine && firedAlarmId == null) AlertDialog(
        onDismissRequest = { freeSettingsOpen = false },
        title = { Text("Your free settings") },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) {
            Text("Only the first successful real alarm on each local date counts. After five, future alarms use these settings. Practice and stops use no allowance.")
            alarms.forEach { alarm ->
                val summary = alarm.suggestedFreeFallback().summary
                Text("${alarm.name}\n$summary")
                TextButton(onClick = {
                    freeSettingsOpen = false
                    editorBase = alarm; editingAlarmId = alarm.id; pendingEditorAlarm = null; route = "editor"
                }) { Text("Edit routine") }
            }
            if (alarms.isEmpty()) Text("Three free poses at 20 seconds each, with a free sound. Free settings apply automatically when the trial ends.")
        } },
        confirmButton = { TextButton(onClick = { freeSettingsOpen = false }) { Text("Done") } },
    )

}

internal fun openSettingsForDeniedCamera(context: Context): Boolean {
    val preferences = context.getSharedPreferences("alarm_readiness", Context.MODE_PRIVATE)
    if (preferences.getBoolean("camera_denied", false) &&
        (context as? Activity)?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == false
    ) {
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
        return true
    }
    return false
}

internal fun recordCameraPermissionResult(context: Context, granted: Boolean) {
    val preferences = context.getSharedPreferences("alarm_readiness", Context.MODE_PRIVATE)
    preferences.edit().putBoolean("camera_denied", !granted).apply()
}

private const val PLAY_SUBSCRIPTIONS_URL = "https://play.google.com/store/account/subscriptions?sku=yoga_alarm_pro&package=com.lurremcfly.yogaalarm"
