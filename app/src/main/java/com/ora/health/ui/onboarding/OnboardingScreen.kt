package com.ora.health.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ora.health.domain.model.BirthControlType
import com.ora.health.domain.model.Condition
import com.ora.health.domain.model.CycleRegularity
import com.ora.health.domain.model.FertilityConfidence
import com.ora.health.domain.model.LifestyleFactor
import com.ora.health.domain.model.OnboardingSymptoms
import com.ora.health.domain.model.PartnerSupport
import com.ora.health.domain.model.PersonalizationPriority
import com.ora.health.domain.model.PregnancyTimeline
import com.ora.health.domain.model.SupportPreference
import com.ora.health.domain.model.TryingDuration
import com.ora.health.domain.model.UserGoal
import com.ora.health.ui.onboarding.components.BloomingFlower
import com.ora.health.ui.onboarding.components.GentleFloat
import com.ora.health.ui.onboarding.components.MoonPhaseRow
import com.ora.health.ui.onboarding.components.OnboardingScaffold
import com.ora.health.ui.onboarding.components.OraPrimaryButton
import com.ora.health.ui.onboarding.components.OraProgressBar
import com.ora.health.ui.onboarding.components.OraSecondaryButton
import com.ora.health.ui.onboarding.components.OraSelectableCard
import com.ora.health.ui.theme.CoralPrimary
import com.ora.health.ui.theme.CoralSoft
import com.ora.health.ui.theme.Ink
import com.ora.health.ui.theme.InkSoft
import com.ora.health.ui.theme.Lavender
import com.ora.health.ui.theme.LavenderSoft
import com.ora.health.ui.theme.Mint
import com.ora.health.ui.theme.MintSoft
import com.ora.health.ui.theme.OrchidPink
import com.ora.health.ui.theme.Peach
import com.ora.health.ui.theme.PillShape
import com.ora.health.ui.theme.oraButtonGradient
import com.ora.health.ui.theme.oraSoftBrandGradient
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val DATE_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isComplete) {
        if (state.isComplete) onFinished()
    }

    AnimatedContent(
        targetState = state.stepIndex,
        transitionSpec = {
            if (targetState > initialState) {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it } + fadeOut())
            } else {
                (slideInHorizontally { -it } + fadeIn()) togetherWith
                    (slideOutHorizontally { it } + fadeOut())
            }
        },
        label = "onboarding_step"
    ) { _ ->
        when (state.currentStep) {
            OnboardingStep.WELCOME -> WelcomeScreen(onNext = { viewModel.next() })

            OnboardingStep.GOAL -> GoalScreen(
                selected = state.goal,
                onSelect = { viewModel.selectGoal(it) },
                onNext = { viewModel.next() }
            )

            OnboardingStep.TRANSITION_1 -> TransitionScreen(
                progress = 0.10f,
                onDone = { viewModel.next() }
            )

            OnboardingStep.EMOTIONAL_CONNECTION -> EmotionalConnectionScreen(
                goal = state.goal,
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.CONDITION_SELECT -> ConditionSelectScreen(
                selected = state.conditions,
                onToggle = { viewModel.toggleCondition(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.TIMELINE -> TimelineScreen(
                selected = state.pregnancyTimeline,
                onSelect = { viewModel.setPregnancyTimeline(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.TRYING_DURATION -> TryingDurationScreen(
                selected = state.tryingDuration,
                onSelect = { viewModel.setTryingDuration(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.CYCLE_REGULARITY -> CycleRegularityScreen(
                selected = state.cycleRegularity,
                onSelect = { viewModel.setCycleRegularity(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.FERTILITY_CONFIDENCE -> FertilityConfidenceScreen(
                selected = state.fertilityConfidence,
                onSelect = { viewModel.setFertilityConfidence(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.EDUCATION_CARD -> EducationCardScreen(
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.BIRTH_CONTROL -> BirthControlScreen(
                selected = state.birthControlType,
                onSelect = { viewModel.setBirthControlType(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.PARTNER_SUPPORT -> PartnerSupportScreen(
                selected = state.partnerSupport,
                onSelect = { viewModel.setPartnerSupport(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.CYCLE_BASICS -> CycleBasicsScreen(
                lastPeriodDate = state.lastPeriodDate,
                typicalCycleLength = state.typicalCycleLength,
                onDateSelected = { viewModel.setLastPeriodDate(it) },
                onLengthSelected = { viewModel.setTypicalCycleLength(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.SYMPTOMS -> SymptomsScreen(
                selected = state.symptoms,
                onToggle = { viewModel.toggleSymptom(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.LIFESTYLE -> LifestyleScreen(
                selected = state.lifestyleFactors,
                onToggle = { viewModel.toggleLifestyleFactor(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.TRUST -> TrustScreen(
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.PERSONALIZATION_PRIORITIES -> PersonalizationScreen(
                selected = state.personalizationPriorities,
                onToggle = { viewModel.togglePersonalizationPriority(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.ANALYSIS -> AnalysisScreen(onDone = { viewModel.next() })

            OnboardingStep.SUPPORT_PREFERENCE -> SupportPreferenceScreen(
                selected = state.supportPreferences,
                onToggle = { viewModel.toggleSupportPreference(it) },
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.PERSONALIZED_OUTCOME -> PersonalizedOutcomeScreen(
                goal = state.goal,
                onBack = { viewModel.back() },
                stepIndex = state.stepIndex,
                totalSteps = state.steps.size,
                onNext = { viewModel.next() }
            )

            OnboardingStep.ACCOUNT_CREATION -> AccountCreationScreen(
                onBack = { viewModel.back() },
                onComplete = { viewModel.completeOnboarding() }
            )
        }
    }
}

// ── Screen 1: Welcome ─────────────────────────────────────────────────────────

@Composable
private fun WelcomeScreen(onNext: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(oraSoftBrandGradient())) {
        com.ora.health.ui.onboarding.components.FloatingPetals(
            modifier = Modifier.fillMaxSize(), count = 12
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GentleFloat {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CoralSoft.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    var bloomProgress by remember { mutableFloatStateOf(0f) }
                    val animated by animateFloatAsState(
                        targetValue = bloomProgress,
                        animationSpec = tween(1400),
                        label = "bloom"
                    )
                    LaunchedEffect(Unit) { bloomProgress = 1f }
                    BloomingFlower(progress = animated, modifier = Modifier.size(140.dp))
                }
            }
            Spacer(Modifier.height(40.dp))
            Text(
                "Every cycle\nhas a rhythm.",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Ora helps you understand your body, fertility,\nand reproductive health with confidence.",
                style = MaterialTheme.typography.bodyLarge,
                color = InkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            MoonPhaseRow()
            Spacer(Modifier.height(48.dp))
            OraPrimaryButton("Begin ✨", onClick = onNext)
        }
    }
}

// ── Screen 2: Goal Selection ───────────────────────────────────────────────────

private val GOAL_ORDER = listOf(
    UserGoal.UNDERSTAND_BODY,
    UserGoal.TTC,
    UserGoal.PREGNANCY_TRACKING,
    UserGoal.REPRODUCTIVE_HEALTH,
    UserGoal.INTIMACY,
    UserGoal.LEARN_BODY
)

@Composable
private fun GoalScreen(
    selected: UserGoal?,
    onSelect: (UserGoal) -> Unit,
    onNext: () -> Unit
) {
    OnboardingScaffold(showPetals = false) {
        Spacer(Modifier.height(32.dp))
        Text(
            "What brings you to Ora?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text(
            "You can change this any time.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft
        )
        Spacer(Modifier.height(24.dp))
        GOAL_ORDER.forEach { goal ->
            OraSelectableCard(
                title = goal.label,
                subtitle = goal.description,
                emoji = goal.emoji,
                selected = selected == goal,
                onClick = { onSelect(goal) }
            )
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext, enabled = selected != null)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 3: Transition ──────────────────────────────────────────────────────

@Composable
private fun TransitionScreen(progress: Float, onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1_500)
        onDone()
    }
    Box(
        modifier = Modifier.fillMaxSize().background(oraSoftBrandGradient()),
        contentAlignment = Alignment.Center
    ) {
        com.ora.health.ui.onboarding.components.FloatingPetals(modifier = Modifier.fillMaxSize(), count = 14)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            var bloom by remember { mutableFloatStateOf(0f) }
            val animated by animateFloatAsState(targetValue = bloom, animationSpec = tween(1200), label = "t1bloom")
            LaunchedEffect(Unit) { bloom = 1f }
            BloomingFlower(progress = animated, modifier = Modifier.size(120.dp))
            Spacer(Modifier.height(32.dp))
            Text(
                "Creating your\npersonalized experience...",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            OraProgressBar(
                progress = progress,
                modifier = Modifier.fillMaxWidth(0.6f)
            )
        }
    }
}

// ── Screen 4: Emotional Connection ────────────────────────────────────────────

@Composable
private fun EmotionalConnectionScreen(
    goal: UserGoal?,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    val headline = when (goal) {
        UserGoal.TTC -> "Trying for a baby can feel exciting,\nhopeful, and sometimes overwhelming."
        UserGoal.PREGNANCY_TRACKING -> "Pregnancy is a journey full of wonder,\nquestions, and new beginnings."
        UserGoal.REPRODUCTIVE_HEALTH -> "Managing your health takes courage.\nYou deserve real answers."
        else -> "Understanding your body is one of the\nmost empowering things you can do."
    }
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(48.dp))
        GentleFloat {
            Text("🌸", fontSize = 72.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(32.dp))
        Text(
            headline,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Ora is here to support you every step of the way.",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(48.dp))
        OraPrimaryButton("Continue", onClick = onNext)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 4b: Condition Select (REPRODUCTIVE_HEALTH goal only) ──────────────

@Composable
private fun ConditionSelectScreen(
    selected: Set<Condition>,
    onToggle: (Condition) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(24.dp))
        Text(
            "Which conditions apply to you?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text(
            "Ora tailors your tracking to each one. Select all that apply.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft
        )
        Spacer(Modifier.height(20.dp))
        Condition.entries.forEach { condition ->
            OraSelectableCard(
                title = condition.label,
                subtitle = condition.blurb,
                selected = condition in selected,
                onClick = { onToggle(condition) },
                multiSelect = true
            )
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext)
        Spacer(Modifier.height(8.dp))
        OraSecondaryButton("Skip for now", onClick = onNext)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 5: Timeline (TTC) ──────────────────────────────────────────────────

@Composable
private fun TimelineScreen(
    selected: PregnancyTimeline?,
    onSelect: (PregnancyTimeline) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(32.dp))
        Text(
            "How soon would you like to become pregnant?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(Modifier.height(24.dp))
        PregnancyTimeline.entries.forEach { option ->
            OraSelectableCard(
                title = option.label,
                selected = selected == option,
                onClick = { onSelect(option) }
            )
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext, enabled = selected != null)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 6: Trying Duration (TTC) ──────────────────────────────────────────

@Composable
private fun TryingDurationScreen(
    selected: TryingDuration?,
    onSelect: (TryingDuration) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(32.dp))
        Text(
            "How long have you been trying?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(Modifier.height(24.dp))
        TryingDuration.entries.forEach { option ->
            OraSelectableCard(
                title = option.label,
                selected = selected == option,
                onClick = { onSelect(option) }
            )
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext, enabled = selected != null)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 7: Cycle Regularity ────────────────────────────────────────────────

@Composable
private fun CycleRegularityScreen(
    selected: CycleRegularity?,
    onSelect: (CycleRegularity) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(24.dp))
        CalendarIllustration()
        Spacer(Modifier.height(24.dp))
        Text(
            "How predictable are your periods?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(Modifier.height(20.dp))
        CycleRegularity.entries.forEach { option ->
            OraSelectableCard(
                title = option.label,
                selected = selected == option,
                onClick = { onSelect(option) }
            )
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext, enabled = selected != null)
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun CalendarIllustration() {
    Canvas(modifier = Modifier.fillMaxWidth().height(100.dp)) {
        val w = size.width
        val h = size.height
        val days = listOf(CoralPrimary, OrchidPink, Lavender, Peach, Mint, CoralSoft, LavenderSoft)
        val cellSize = w / 8f
        val startX = (w - cellSize * 7) / 2
        repeat(7) { i ->
            val cx = startX + i * cellSize + cellSize / 2
            val cy = h / 2
            val isMarked = i in listOf(1, 3, 4)
            drawCircle(
                color = days[i].copy(alpha = if (isMarked) 0.85f else 0.25f),
                radius = if (isMarked) cellSize * 0.38f else cellSize * 0.28f,
                center = Offset(cx, cy)
            )
        }
    }
}

// ── Screen 8: Fertility Confidence (TTC) ──────────────────────────────────────

@Composable
private fun FertilityConfidenceScreen(
    selected: FertilityConfidence?,
    onSelect: (FertilityConfidence) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(32.dp))
        Text(
            "How confident are you about knowing your fertile days?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(Modifier.height(24.dp))
        FertilityConfidence.entries.forEach { option ->
            OraSelectableCard(
                title = option.label,
                selected = selected == option,
                onClick = { onSelect(option) }
            )
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext, enabled = selected != null)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 9: Education Card (TTC) ────────────────────────────────────────────

@Composable
private fun EducationCardScreen(
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(40.dp))
        var bloom by remember { mutableFloatStateOf(0f) }
        val animated by animateFloatAsState(targetValue = bloom, animationSpec = tween(1000), label = "edBloom")
        LaunchedEffect(Unit) { bloom = 1f }
        GentleFloat {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                BloomingFlower(progress = animated, modifier = Modifier.size(160.dp))
            }
        }
        Spacer(Modifier.height(32.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CoralSoft.copy(alpha = 0.35f))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    "Your fertile window is surprisingly short.",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Pregnancy is most likely during a few key days each cycle. Ora helps identify them using your patterns — not just averages.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkSoft
                )
            }
        }
        Spacer(Modifier.height(32.dp))
        OraPrimaryButton("Interesting! Continue →", onClick = onNext)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 10: Birth Control (TTC) ────────────────────────────────────────────

@Composable
private fun BirthControlScreen(
    selected: BirthControlType?,
    onSelect: (BirthControlType) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(32.dp))
        Text(
            "Have you used birth control in the last 6 months?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(Modifier.height(20.dp))
        BirthControlType.entries.forEach { option ->
            OraSelectableCard(
                title = option.label,
                selected = selected == option,
                onClick = { onSelect(option) }
            )
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext, enabled = selected != null)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 11: Partner Support (TTC) ──────────────────────────────────────────

@Composable
private fun PartnerSupportScreen(
    selected: PartnerSupport?,
    onSelect: (PartnerSupport) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(32.dp))
        Text(
            "Will your partner be part of this journey?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(Modifier.height(20.dp))
        PartnerSupport.entries.forEach { option ->
            OraSelectableCard(
                title = option.label,
                selected = selected == option,
                onClick = { onSelect(option) }
            )
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext, enabled = selected != null)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Cycle Basics (last period date + cycle length, all goals) ─────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CycleBasicsScreen(
    lastPeriodDate: LocalDate?,
    typicalCycleLength: Int,
    onDateSelected: (LocalDate?) -> Unit,
    onLengthSelected: (Int) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var sliderValue by remember { mutableFloatStateOf(typicalCycleLength.toFloat()) }
    var lengthKnown by remember { mutableStateOf(true) }

    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(24.dp))
        Text(
            "Let's set up your cycle",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text(
            "Gives Ora a head start on predictions. Skip and log manually anytime.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft
        )
        Spacer(Modifier.height(28.dp))
        Text("When did your last period start?", style = MaterialTheme.typography.titleSmall, color = Ink)
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(PillShape)
                .border(1.5.dp, OrchidPink.copy(alpha = 0.5f), PillShape)
                .clickable { showDatePicker = true }
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                lastPeriodDate?.format(DATE_FMT) ?: "Choose date",
                color = if (lastPeriodDate != null) Ink else InkSoft,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Spacer(Modifier.height(28.dp))
        Text("Typical cycle length", style = MaterialTheme.typography.titleSmall, color = Ink)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { lengthKnown = !lengthKnown }
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "I don't know my cycle length",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft
            )
            if (!lengthKnown) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(20.dp))
            }
        }
        if (lengthKnown) {
            Text(
                "${sliderValue.toInt()} days",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = CoralPrimary
            )
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it; onLengthSelected(it.toInt()) },
                valueRange = 21f..45f,
                steps = 23
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("21d", style = MaterialTheme.typography.labelSmall, color = InkSoft)
                Text("45d", style = MaterialTheme.typography.labelSmall, color = InkSoft)
            }
        }
        Spacer(Modifier.height(32.dp))
        OraPrimaryButton(
            text = if (lastPeriodDate != null) "Continue" else "Continue (I'll log later)",
            onClick = {
                if (!lengthKnown) onLengthSelected(28)
                onNext()
            }
        )
        Spacer(Modifier.height(32.dp))
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate())
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = pickerState, showModeToggle = false)
        }
    }
}

// ── Screen 12: Symptoms ───────────────────────────────────────────────────────

@Composable
private fun SymptomsScreen(
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(24.dp))
        Text(
            "Which of these do you experience?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text(
            "Select all that apply.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft
        )
        Spacer(Modifier.height(20.dp))
        val allOptions = OnboardingSymptoms.list + "None of these"
        allOptions.forEach { symptom ->
            OraSelectableCard(
                title = symptom,
                selected = symptom in selected,
                onClick = {
                    if (symptom == "None of these") {
                        OnboardingSymptoms.list.forEach { if (it in selected) onToggle(it) }
                    } else {
                        if ("None of these" in selected) onToggle("None of these")
                    }
                    onToggle(symptom)
                },
                multiSelect = true
            )
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 13: Lifestyle ──────────────────────────────────────────────────────

@Composable
private fun LifestyleScreen(
    selected: Set<LifestyleFactor>,
    onToggle: (LifestyleFactor) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(24.dp))
        Text(
            "Which factors describe your lifestyle?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text("Select all that apply.", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
        Spacer(Modifier.height(20.dp))
        LifestyleFactor.entries.forEach { factor ->
            OraSelectableCard(
                title = factor.label,
                selected = factor in selected,
                onClick = { onToggle(factor) },
                multiSelect = true
            )
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 14: Trust Screen ───────────────────────────────────────────────────

@Composable
private fun TrustScreen(
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            listOf("🩺", "🔬", "💊", "🌿").forEach { icon ->
                GentleFloat(amplitude = 4.dp, periodMs = 2000 + (icon.hashCode() and 0xFF) * 5) {
                    Text(icon, fontSize = 40.sp, modifier = Modifier.padding(horizontal = 8.dp))
                }
            }
        }
        Spacer(Modifier.height(32.dp))
        Text(
            "Built using evidence-based\nreproductive health guidance.",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        val bullets = listOf(
            "🌙 Cycle education — understand your body",
            "🌸 Fertility awareness — know your window",
            "📝 Symptom tracking — spot your patterns",
            "🤰 Pregnancy preparation — when you're ready",
            "🔒 Your data stays on your device. Always."
        )
        bullets.forEach { bullet ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CoralSoft.copy(alpha = 0.25f))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(bullet, style = MaterialTheme.typography.bodyLarge, color = Ink)
            }
        }
        Spacer(Modifier.height(32.dp))
        OraPrimaryButton("Continue", onClick = onNext)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 15: Personalization Priorities ─────────────────────────────────────

@Composable
private fun PersonalizationScreen(
    selected: Set<PersonalizationPriority>,
    onToggle: (PersonalizationPriority) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(24.dp))
        Text(
            "What would help you most right now?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text("Pick everything that matters.", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
        Spacer(Modifier.height(20.dp))
        PersonalizationPriority.entries.forEach { p ->
            OraSelectableCard(
                title = p.label,
                selected = p in selected,
                onClick = { onToggle(p) },
                multiSelect = true
            )
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext, enabled = selected.isNotEmpty())
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 16: Analysis ───────────────────────────────────────────────────────

private val ANALYSIS_MESSAGES = listOf(
    "Learning about your cycle...",
    "Understanding your goals...",
    "Preparing personalized insights...",
    "Building your fertility profile..."
)

@Composable
private fun AnalysisScreen(onDone: () -> Unit) {
    var progressTarget by remember { mutableFloatStateOf(0f) }
    val animated by animateFloatAsState(targetValue = progressTarget, animationSpec = tween(4200), label = "analysis")
    var messageIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        progressTarget = 1f
        repeat(ANALYSIS_MESSAGES.size) { i ->
            delay(1_100L * i)
            messageIndex = i
        }
        delay(4_500)
        onDone()
    }

    Box(modifier = Modifier.fillMaxSize().background(oraSoftBrandGradient()), contentAlignment = Alignment.Center) {
        OrbitingPetals()
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text("✨", fontSize = 64.sp)
            Spacer(Modifier.height(24.dp))
            AnimatedContent(targetState = messageIndex, label = "analysis_msg") { idx ->
                Text(
                    ANALYSIS_MESSAGES[idx],
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(32.dp))
            OraProgressBar(progress = animated, modifier = Modifier.fillMaxWidth(0.75f))
            Spacer(Modifier.height(12.dp))
            Text(
                "${(animated * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = CoralPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun OrbitingPetals() {
    val transition = rememberInfiniteTransition(label = "orbit")
    val angle by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6_000, easing = LinearEasing)),
        label = "orbitAngle"
    )
    val colors = listOf(CoralPrimary, OrchidPink, Lavender, Peach, Mint)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2
        val cy = size.height / 2
        val radius = size.minDimension * 0.38f
        colors.forEachIndexed { i, color ->
            val a = Math.toRadians((angle + i * 72.0)).toFloat()
            val px = cx + radius * kotlin.math.cos(a)
            val py = cy + radius * kotlin.math.sin(a)
            rotate(degrees = angle + i * 72f, pivot = Offset(px, py)) {
                drawOval(
                    color = color.copy(alpha = 0.35f),
                    topLeft = Offset(px - 14f, py - 24f),
                    size = androidx.compose.ui.geometry.Size(28f, 48f)
                )
            }
        }
    }
}

// ── Screen 16b: Support Preference ("Secret Sauce") ──────────────────────────

@Composable
private fun SupportPreferenceScreen(
    selected: Set<SupportPreference>,
    onToggle: (SupportPreference) -> Unit,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(32.dp))
        Text(
            "What kind of support do you prefer?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text(
            "Ora shapes your experience around how you like to learn.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft
        )
        Spacer(Modifier.height(24.dp))
        SupportPreference.entries.forEach { pref ->
            OraSelectableCard(
                title = pref.label,
                emoji = pref.emoji,
                selected = pref in selected,
                onClick = { onToggle(pref) },
                multiSelect = true
            )
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(24.dp))
        OraPrimaryButton("Continue", onClick = onNext, enabled = selected.isNotEmpty())
        Spacer(Modifier.height(8.dp))
        OraSecondaryButton("Skip for now", onClick = onNext)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 17: Personalized Outcome ──────────────────────────────────────────

@Composable
private fun PersonalizedOutcomeScreen(
    goal: UserGoal?,
    onBack: () -> Unit,
    stepIndex: Int,
    totalSteps: Int,
    onNext: () -> Unit
) {
    val bullets = when (goal) {
        UserGoal.TTC -> listOf(
            "Understand your fertile window",
            "Track cycle patterns",
            "Learn ovulation signs",
            "Build healthy conception habits"
        )
        UserGoal.PREGNANCY_TRACKING -> listOf(
            "Week-by-week pregnancy milestones",
            "Track symptoms and mood changes",
            "Understand what's normal",
            "Prepare for each trimester"
        )
        UserGoal.REPRODUCTIVE_HEALTH -> listOf(
            "Tailored tracking for your condition",
            "Spot patterns in your symptoms",
            "Evidence-based guidance",
            "Share reports with your doctor"
        )
        UserGoal.INTIMACY -> listOf(
            "Understand cycle-driven desire",
            "Track connection and intimacy",
            "Personalised cycle insights",
            "Feel more in tune with your body"
        )
        else -> listOf(
            "Understand your cycle patterns",
            "Track symptoms and mood",
            "Learn at your own pace",
            "Feel confident and informed"
        )
    }

    OnboardingScaffold(stepIndex = stepIndex, totalSteps = totalSteps, onBack = onBack) {
        Spacer(Modifier.height(32.dp))
        GentleFloat {
            Text("🌸", fontSize = 64.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Your Ora Journey",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Based on your answers, we'll help you:",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
        bullets.forEach { bullet ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(CoralSoft.copy(alpha = 0.3f), LavenderSoft.copy(alpha = 0.3f))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(bullet, style = MaterialTheme.typography.bodyLarge, color = Ink)
            }
        }
        Spacer(Modifier.height(32.dp))
        OraPrimaryButton("Let's go →", onClick = onNext)
        Spacer(Modifier.height(32.dp))
    }
}

// ── Screen 18: Account Creation ───────────────────────────────────────────────

@Composable
private fun AccountCreationScreen(
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    OnboardingScaffold(stepIndex = -1, totalSteps = 1, onBack = onBack) {
        Spacer(Modifier.height(32.dp))
        GentleFloat {
            Text("💖", fontSize = 72.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Save your personalized journey",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Create a free account to unlock everything.",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(28.dp))
        val benefits = listOf(
            "☁️ Sync across devices",
            "🔐 Protect your data",
            "📈 Keep your progress",
            "💡 Access personalized insights",
            "🔒 100% private — we never sell your data"
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CoralSoft.copy(alpha = 0.2f))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                benefits.forEach { b ->
                    Text(b, style = MaterialTheme.typography.bodyMedium, color = Ink)
                }
            }
        }
        Spacer(Modifier.height(32.dp))
        // Google (stub — not yet integrated)
        AuthButton(
            icon = "G",
            label = "Continue with Google",
            containerColor = Color.White,
            textColor = Ink,
            onClick = { onComplete() }
        )
        Spacer(Modifier.height(10.dp))
        // Apple (stub — not yet integrated)
        AuthButton(
            icon = "",
            label = "Continue with Apple",
            containerColor = Color(0xFF1C1C1E),
            textColor = Color.White,
            onClick = { onComplete() }
        )
        Spacer(Modifier.height(10.dp))
        OraPrimaryButton("Continue with Email", onClick = { onComplete() })
        Spacer(Modifier.height(16.dp))
        Text(
            "By continuing you agree to our Terms & Privacy Policy.",
            style = MaterialTheme.typography.labelSmall,
            color = InkSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun AuthButton(
    icon: String,
    label: String,
    containerColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(PillShape)
            .background(containerColor)
            .border(1.dp, InkSoft.copy(alpha = 0.2f), PillShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon.isNotEmpty()) {
                Text(
                    icon,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(end = 10.dp)
                )
            }
            Text(label, color = textColor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
        }
    }
}
