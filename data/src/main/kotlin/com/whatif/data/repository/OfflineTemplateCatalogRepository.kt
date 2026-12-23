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
 * Offline curated catalog of the 8 canonical scenarios specified in FR-09,
 * synchronized 1:1 with CuratedTemplateBundleProvider starter variables, rules, and events.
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
                premise = "Explore how doubling average human longevity reshapes pension strain, housing demand, and cumulative knowledge over a century.",
                assumptionsSummary = "Exploratory macro rules assuming compounding population retention, rising pension load without reform, and linear knowledge accumulation.",
                timeUnitLabel = "Years",
                defaultTicks = 100,
                variableCount = 4,
                ruleCount = 4,
                eventCount = 2,
                sampleVariables = listOf("Population Index", "Pension Strain", "Housing Pressure", "Knowledge Stock"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_iw_gravity_shift",
                title = "Gravity Shift (+15% / -15%)",
                mode = ScenarioMode.INFINITE_WORLDS,
                difficulty = TemplateDifficulty.BEGINNER,
                premise = "Model infrastructure stress, transport energy costs, and adaptation after a sudden shift in surface gravity.",
                assumptionsSummary = "Exploratory systems model testing energy cost sensitivity and structural wear under altered surface gravity.",
                timeUnitLabel = "Years",
                defaultTicks = 50,
                variableCount = 3,
                ruleCount = 2,
                eventCount = 1,
                sampleVariables = listOf("Surface Gravity", "Transport Energy Cost", "Infrastructure Health"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_iw_no_internet",
                title = "World Without the Internet",
                mode = ScenarioMode.INFINITE_WORLDS,
                difficulty = TemplateDifficulty.INTERMEDIATE,
                premise = "Trace alternate paths for information velocity, local retail resilience, and personal privacy without packet-switched global networks.",
                assumptionsSummary = "Assumes regional broadcast/telecom evolves gradually while local physical commerce retains stronger baseline share.",
                timeUnitLabel = "Years",
                defaultTicks = 60,
                variableCount = 3,
                ruleCount = 2,
                eventCount = 1,
                sampleVariables = listOf("Information Velocity", "Local Commerce Share", "Personal Privacy Index"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_iw_ai_governance",
                title = "Algorithmic Governance State",
                mode = ScenarioMode.INFINITE_WORLDS,
                difficulty = TemplateDifficulty.ADVANCED,
                premise = "Examine trade-offs between fiscal efficiency, public trust, and civic regime stability under automated policy management.",
                assumptionsSummary = "Exploratory feedback loop between efficiency improvements, perceived opacity, and civic regime transitions.",
                timeUnitLabel = "Years",
                defaultTicks = 50,
                variableCount = 3,
                ruleCount = 3,
                eventCount = 1,
                sampleVariables = listOf("Fiscal Efficiency", "Public Trust", "Civic Regime"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_pp_masters_abroad",
                title = "Master's Degree Abroad",
                mode = ScenarioMode.PERSONAL_POSSIBILITIES,
                difficulty = TemplateDifficulty.BEGINNER,
                premise = "Explore conditional assumptions for savings burn during study, graduation transition, skill growth, and post-grad earnings recovery.",
                assumptionsSummary = "Conditional scenario only — edit your own tuition, living costs, and post-graduation salary assumptions. Not financial advice.",
                timeUnitLabel = "Months",
                defaultTicks = 60,
                variableCount = 4,
                ruleCount = 3,
                eventCount = 1,
                sampleVariables = listOf("Liquid Savings", "Monthly Net Cashflow", "Skill Capital", "Career Stage"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_pp_startup_leap",
                title = "18-Month Startup Leap",
                mode = ScenarioMode.PERSONAL_POSSIBILITIES,
                difficulty = TemplateDifficulty.INTERMEDIATE,
                premise = "Compare personal cash runway, recurring revenue traction, and burnout risk under uncertain market shocks.",
                assumptionsSummary = "Conditional exploration only — revenue growth and market shock odds represent user hypotheses, not business forecasts.",
                timeUnitLabel = "Months",
                defaultTicks = 36,
                variableCount = 3,
                ruleCount = 2,
                eventCount = 1,
                sampleVariables = listOf("Personal Runway", "Monthly Revenue", "Burnout Risk"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_pp_career_pivot",
                title = "Career Pivot Trajectory",
                mode = ScenarioMode.PERSONAL_POSSIBILITIES,
                difficulty = TemplateDifficulty.BEGINNER,
                premise = "Model the temporary income dip, learning curve, and long-term satisfaction ceiling of transitioning into a new domain.",
                assumptionsSummary = "Conditional exploration only — calibrate starting salary, ramp speed, and satisfaction assumptions to your context.",
                timeUnitLabel = "Months",
                defaultTicks = 48,
                variableCount = 3,
                ruleCount = 2,
                eventCount = 1,
                sampleVariables = listOf("Monthly Income", "Domain Mastery", "Job Satisfaction"),
            ),
            ScenarioTemplateOverview(
                id = "tpl_pp_relocation",
                title = "International Relocation",
                mode = ScenarioMode.PERSONAL_POSSIBILITIES,
                difficulty = TemplateDifficulty.INTERMEDIATE,
                premise = "Explore moving cost shocks, living-cost inflation, savings accumulation, and rebuilding a local support network over 5 years.",
                assumptionsSummary = "Conditional exploration only — currency, rent, and visa renewal risks reflect your own entered assumptions.",
                timeUnitLabel = "Months",
                defaultTicks = 60,
                variableCount = 3,
                ruleCount = 2,
                eventCount = 1,
                sampleVariables = listOf("Net Savings", "Local Support Network", "Monthly Living Cost"),
            ),
        )
    }
}
