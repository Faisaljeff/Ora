package com.ora.health.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Ora palette (rebrand, June 2026) — "safe, premium, feminine, modern."
 * Warm coral/orchid brand family on a cream base. Replaces the earlier
 * sage-teal direction; intentionally warmer and more colorful than that
 * first pass, closer to Duolingo's friendliness + Flo's trust + Headspace's warmth.
 */

// ── Neutrals (warm cream, not clinical white) ─────────────────────────────────
val Sand50  = Color(0xFFFFF9F7)   // app background — cream
val Sand100 = Color(0xFFFFF1ED)   // subtle fills
val Sand200 = Color(0xFFFADCD9)   // dividers
val Ink     = Color(0xFF3A2433)   // primary text (deep warm plum, not black)
val InkSoft = Color(0xFF8C7B86)   // secondary text (warm mauve-grey)
val Surface = Color(0xFFFFFFFF)

// ── Brand ─────────────────────────────────────────────────────────────────────
val CoralPrimary  = Color(0xFFFF6B8A)   // primary — warm coral
val CoralStrong   = Color(0xFFF0496D)   // primary, pressed/emphasis
val CoralSoft     = Color(0xFFFFE1E8)   // primary container (soft)
val OrchidPink    = Color(0xFFF48FB1)   // secondary brand color
val Lavender      = Color(0xFFB39DDB)   // tertiary — accent
val LavenderSoft  = Color(0xFFECE6F8)   // tertiary container
val Peach         = Color(0xFFFFDAB9)   // warm accent
val PeachSoft     = Color(0xFFFFF1E0)
val Mint          = Color(0xFFA8E6CF)   // positive / success accent
val MintSoft      = Color(0xFFE3F8EE)

// Legacy names kept as aliases so earlier-written screens repaint automatically.
val Sage700 = CoralPrimary
val Sage500 = OrchidPink
val Sage100 = CoralSoft
val Clay500 = Peach.let { Color(0xFFE8966B) } // warm clay-coral, distinct from primary
val Clay100 = PeachSoft
val Rose300 = Lavender

// ── Dark theme (deep warm plum, not pure black) ───────────────────────────────
val DarkBg       = Color(0xFF241420)
val DarkSurface  = Color(0xFF301B2B)
val DarkSurface2 = Color(0xFF3B2235)
val DarkInk      = Color(0xFFF6ECF1)
val DarkInkSoft  = Color(0xFFC7AFBE)
val SageDark     = Color(0xFFFF93AC)   // primary on dark — lighter coral for contrast

// ── Phase colours (harmonious, soft — used in the cycle ring) ─────────────────
val PhaseMenstrual  = Color(0xFFC2615C)   // warm rose-red
val PhaseFollicular = Color(0xFF5E9B8C)   // soft teal-green
val PhaseOvulation  = Color(0xFFE0A04D)   // warm gold
val PhaseLuteal     = Color(0xFF8E7AA8)   // soft plum
val PhaseLate       = Color(0xFFA89B8F)   // warm grey

// Soft tints for backgrounds (8% versions are derived in code via .copy(alpha))
val PhaseMenstrualSoft  = Color(0xFFF5E3E1)
val PhaseFollicularSoft = Color(0xFFE0EDE9)
val PhaseOvulationSoft  = Color(0xFFF8EAD5)
val PhaseLutealSoft     = Color(0xFFEBE5F0)

// ── Confidence ──────────────────────────────────────────────────────────────
val ConfHigh   = Color(0xFF3F8A6E)
val ConfMedium = Color(0xFFD89A3E)
val ConfLow    = Color(0xFFA89B8F)

// Aliases kept for backwards compatibility with earlier code
val CalmPrimary = CoralPrimary
val CalmBackground = Sand50
val CalmSurface = Surface
val CalmOnBackground = Ink
val CalmSubtle = InkSoft
val CalmDivider = Sand200
val CalmSecondary = OrchidPink
val CalmAccent = Clay500
val CalmOnPrimary = Color(0xFFFFFFFF)
