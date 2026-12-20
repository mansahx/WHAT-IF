package com.whatif.data.repository

import com.whatif.core.model.ScenarioMode
import com.whatif.core.model.ScenarioTemplateOverview
import com.whatif.core.model.TemplateDifficulty
import com.whatif.domain.repository.TemplateCatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline curated catalog of the 8 canonical scenarios specified in FR-09.
 * Full runnable Room cloning attaches in Stage B/D.
 */
@Singleton
class OfflineTemplateCatalogRepository @Inject constructor() : TemplateCatalogRepository {

    override fun observeTemplateOverviews(): Flow<List<ScenarioTemplateOverview>> = flowOf(TEMPLATES)

    companion object {
        private val TEMPLATES = listOf(
            ScenarioTemplateOverview(
                id = "tpl_iw_200yr_lifespan",
                title = "200-Year Human Lifespan",
                mode = ScenarioMode.INFINITE_WORLDS,
                difficulty = TemplateDifficulty.INTERMEDIATE,
                premise = "Explore how doubling average human longevity reshapes pension strain, housing supply, and cumulative scientific output over a century.",
                assumptionsSummary = "Illustrative macro system assuming fixed fertility decline, delayed retirement reforms, and compounding knowledge retention.",
                timeUnitLabel = "Years",
                defaultTicks = 100,
                variableCount = 7,
                ruleCount = 11,
                eventCount = 3,
                sampleVariables = listOf("Population", "Pension Strain %", "Housing Index", "Knowledge Stock"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_iw_gravity_shift",
                title = "Gravity Shift (+15% / -15%)",
                mode = ScenarioMode.INFINITE_WORLDS,
                difficulty = TemplateDifficulty.BEGINNER,
                premise = "Model infrastructure stress, transport energy costs, and gradual physiological adaptation after a sudden shift in surface gravity.",
                assumptionsSummary = "Simplified energy-cost multiplier proportional to gravity delta with bounded infrastructure resilience.",
                timeUnitLabel = "Years",
                defaultTicks = 50,
                variableCount = 6,
                ruleCount = 9,
                eventCount = 2,
                sampleVariables = listOf("Surface Gravity (g)", "Energy Cost Index", "Infrastructure Health %"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_iw_no_internet",
                title = "World Without the Internet",
                mode = ScenarioMode.INFINITE_WORLDS,
                difficulty = TemplateDifficulty.INTERMEDIATE,
                premise = "Trace alternate paths for information velocity, local retail resilience, print/telecom networks, and personal privacy without packet-switched global networks.",
                assumptionsSummary = "Assumes regional telecom networks expand linearly while local community commerce retains higher share.",
                timeUnitLabel = "Years",
                defaultTicks = 60,
                variableCount = 6,
                ruleCount = 10,
                eventCount = 3,
                sampleVariables = listOf("Information Velocity", "Local Commerce %", "Privacy Index"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_iw_ai_governance",
                title = "Algorithmic Governance State",
                mode = ScenarioMode.INFINITE_WORLDS,
                difficulty = TemplateDifficulty.ADVANCED,
                premise = "Examine trade-offs between fiscal efficiency, public trust, inequality, and civic compliance shocks when policy optimization is automated.",
                assumptionsSummary = "Exploratory feedback loop between efficiency gains, transparency perception, and threshold-triggered trust erosion.",
                timeUnitLabel = "Years",
                defaultTicks = 50,
                variableCount = 8,
                ruleCount = 14,
                eventCount = 4,
                sampleVariables = listOf("Fiscal Efficiency %", "Public Trust %", "Inequality Index", "Regime State"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_pp_masters_abroad",
                title = "Master's Degree Abroad",
                mode = ScenarioMode.PERSONAL_POSSIBILITIES,
                difficulty = TemplateDifficulty.BEGINNER,
                premise = "Test conditional assumptions around tuition outlay, scholarship odds, living burn rate, skill growth, and post-graduation salary recovery over 60 months.",
                assumptionsSummary = "Conditional exploration only — all tuition, scholarship probability, and salary assumptions are user-editable and non-predictive.",
                timeUnitLabel = "Months",
                defaultTicks = 60,
                variableCount = 7,
                ruleCount = 10,
                eventCount = 3,
                sampleVariables = listOf("Liquid Savings", "Debt Balance", "Skill Capital", "Career Stage"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_pp_startup_leap",
                title = "18-Month Startup Leap",
                mode = ScenarioMode.PERSONAL_POSSIBILITIES,
                difficulty = TemplateDifficulty.INTERMEDIATE,
                premise = "Compare personal cash runway, product traction milestones, burnout risk, and fallback career paths under stochastic market events.",
                assumptionsSummary = "Conditional exploration only — traction growth rates and funding probabilities represent user-authored hypotheses.",
                timeUnitLabel = "Months",
                defaultTicks = 36,
                variableCount = 7,
                ruleCount = 12,
                eventCount = 4,
                sampleVariables = listOf("Personal Runway", "Monthly Revenue", "Burnout Risk %", "Venture State"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_pp_career_pivot",
                title = "Career Pivot Trajectory",
                mode = ScenarioMode.PERSONAL_POSSIBILITIES,
                difficulty = TemplateDifficulty.BEGINNER,
                premise = "Model the temporary income dip, skill ramp-up period, and long-term satisfaction/ceiling trade-offs of changing domains.",
                assumptionsSummary = "Conditional exploration only — ramp-up duration and domain compensation assumptions must be calibrated by the user.",
                timeUnitLabel = "Months",
                defaultTicks = 48,
                variableCount = 6,
                ruleCount = 8,
                eventCount = 2,
                sampleVariables = listOf("Monthly Income", "Domain Mastery %", "Job Satisfaction %"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_pp_relocation",
                title = "International Relocation",
                mode = ScenarioMode.PERSONAL_POSSIBILITIES,
                difficulty = TemplateDifficulty.INTERMEDIATE,
                premise = "Explore cost-of-living shifts, upfront moving shock, visa renewal uncertainty, savings rate, and social network rebuilding over 5 years.",
                assumptionsSummary = "Conditional exploration only — currency, rent, and visa assumptions reflect user inputs rather than forecasts.",
                timeUnitLabel = "Months",
                defaultTicks = 60,
                variableCount = 7,
                ruleCount = 11,
                eventCount = 3,
                sampleVariables = listOf("Net Savings", "Living Cost Index", "Local Network %", "Visa Status"),
            ),
        )
    }
}

