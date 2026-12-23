package com.whatif.data.repository

import com.whatif.core.model.ActionNode
import com.whatif.core.model.ActionOperator
import com.whatif.core.model.ComparisonOperator
import com.whatif.core.model.ConditionGroup
import com.whatif.core.model.EventDef
import com.whatif.core.model.EventTriggerConfig
import com.whatif.core.model.EventTriggerType
import com.whatif.core.model.InitialDistribution
import com.whatif.core.model.LogicalCombinator
import com.whatif.core.model.OperandRef
import com.whatif.core.model.Predicate
import com.whatif.core.model.RuleDef
import com.whatif.core.model.Scenario
import com.whatif.core.model.ScenarioBundle
import com.whatif.core.model.ScenarioMode
import com.whatif.core.model.StateTransitionConfig
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType
import com.whatif.core.model.VariableValue
import com.whatif.domain.repository.TemplateBundleProvider
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generates fresh, self-contained ScenarioBundles with unique UUIDs and valid
 * variable/rule/event ASTs for all 8 curated offline templates (FR-09).
 */
@Singleton
class CuratedTemplateBundleProvider @Inject constructor() : TemplateBundleProvider {

    override fun buildCloneableBundle(templateId: String, nowEpochMs: Long): ScenarioBundle? =
        when (templateId) {
            "tpl_iw_200yr_lifespan" -> buildLifespan200(nowEpochMs)
            "tpl_iw_gravity_shift" -> buildGravityShift(nowEpochMs)
            "tpl_iw_no_internet" -> buildNoInternet(nowEpochMs)
            "tpl_iw_ai_governance" -> buildAiGovernance(nowEpochMs)
            "tpl_pp_masters_abroad" -> buildMastersAbroad(nowEpochMs)
            "tpl_pp_startup_leap" -> buildStartupLeap(nowEpochMs)
            "tpl_pp_career_pivot" -> buildCareerPivot(nowEpochMs)
            "tpl_pp_relocation" -> buildRelocation(nowEpochMs)
            else -> null
        }

    private fun uuid(): String = UUID.randomUUID().toString()

    private fun buildLifespan200(now: Long): ScenarioBundle {
        val sid = uuid()
        val vPop = uuid()
        val vPension = uuid()
        val vHousing = uuid()
        val vKnowledge = uuid()

        val scenario = Scenario(
            id = sid,
            title = "200-Year Human Lifespan",
            description = "Explore how doubling average human longevity reshapes pension strain, housing demand, and cumulative knowledge over a century.",
            mode = ScenarioMode.INFINITE_WORLDS,
            tags = listOf("demographics", "longevity", "macro"),
            timeUnitLabel = "Years",
            maxTicks = 100,
            defaultSeed = 2001L,
            assumptionsNotes = "Exploratory macro rules assuming compounding population retention, rising pension load without reform, and linear knowledge accumulation.",
            sourceTemplateId = "tpl_iw_200yr_lifespan",
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )

        val vars = listOf(
            VariableDef(vPop, sid, "Population Index", "Baseline = 100", VariableType.DECIMAL, "idx", VariableValue.DecimalValue(100.0), 10.0, 500.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_blue", 0),
            VariableDef(vPension, sid, "Pension Strain", "Fiscal stress percentage", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(25.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Uniform(20.0, 32.0), true, "viz_amber", 1),
            VariableDef(vHousing, sid, "Housing Pressure", "Urban housing scarcity", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(35.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_violet", 2),
            VariableDef(vKnowledge, sid, "Knowledge Stock", "Cumulative expertise index", VariableType.DECIMAL, "idx", VariableValue.DecimalValue(100.0), 0.0, 2000.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_teal", 3),
        )

        val rules = listOf(
            RuleDef(uuid(), sid, "Longevity Population Retention", "Lower mortality expands population steadily", 10, 0, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vPop, ActionOperator.ADD_PERCENT, OperandRef.Literal(VariableValue.DecimalValue(1.1))))),
            RuleDef(uuid(), sid, "Pension Load Growth", "Longer retirement increases fiscal strain", 20, 1, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vPension, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(0.85))))),
            RuleDef(uuid(), sid, "Multi-Generational Housing Demand", "High population tightens housing supply", 30, 2, true, false, null, ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant(vPop, ComparisonOperator.GREATER_THAN, VariableValue.DecimalValue(130.0)))), listOf(ActionNode(vHousing, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(0.9))))),
            RuleDef(uuid(), sid, "Compounding Scientific Expertise", "Experienced researchers stay active longer", 40, 3, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vKnowledge, ActionOperator.ADD_PERCENT, OperandRef.Literal(VariableValue.DecimalValue(2.4))))),
        )

        val events = listOf(
            EventDef(uuid(), sid, "Retirement Age Reform", "Policy raises retirement age to relieve pension load", EventTriggerType.SCHEDULED, 10, true, true, 0, 1, EventTriggerConfig.Scheduled(triggerTick = 20), listOf(ActionNode(vPension, ActionOperator.SUBTRACT, OperandRef.Literal(VariableValue.DecimalValue(18.0))))),
            EventDef(uuid(), sid, "Biotech Productivity Breakthrough", "Random healthspan innovation boosts expertise", EventTriggerType.PROBABILISTIC, 20, true, false, 15, 2, EventTriggerConfig.Probabilistic(0.06), listOf(ActionNode(vKnowledge, ActionOperator.ADD_PERCENT, OperandRef.Literal(VariableValue.DecimalValue(12.0))))),
        )

        return ScenarioBundle(scenario, vars, rules, events)
    }

    private fun buildGravityShift(now: Long): ScenarioBundle {
        val sid = uuid()
        val vGrav = uuid()
        val vEnergy = uuid()
        val vInfra = uuid()

        val scenario = Scenario(
            id = sid,
            title = "Gravity Shift (+15% / -15%)",
            description = "Model infrastructure stress, transport energy costs, and adaptation after a sudden shift in surface gravity.",
            mode = ScenarioMode.INFINITE_WORLDS,
            tags = listOf("physics", "infrastructure"),
            timeUnitLabel = "Years",
            maxTicks = 50,
            defaultSeed = 981L,
            assumptionsNotes = "Exploratory systems model testing energy cost sensitivity and structural wear under altered surface gravity.",
            sourceTemplateId = "tpl_iw_gravity_shift",
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )

        val vars = listOf(
            VariableDef(vGrav, sid, "Surface Gravity", "Relative to 1.0g Earth baseline", VariableType.DECIMAL, "g", VariableValue.DecimalValue(1.15), 0.5, 2.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_blue", 0),
            VariableDef(vEnergy, sid, "Transport Energy Cost", "Index (100 = baseline)", VariableType.DECIMAL, "idx", VariableValue.DecimalValue(100.0), 20.0, 500.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_amber", 1),
            VariableDef(vInfra, sid, "Infrastructure Health", "Structural integrity score", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(92.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_violet", 2),
        )

        val rules = listOf(
            RuleDef(uuid(), sid, "High-Gravity Structural Wear", "Elevated gravity degrades legacy bridges and buildings", 10, 0, true, false, null, ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant(vGrav, ComparisonOperator.GREATER_THAN, VariableValue.DecimalValue(1.05)))), listOf(ActionNode(vInfra, ActionOperator.SUBTRACT, OperandRef.Literal(VariableValue.DecimalValue(1.6))), ActionNode(vEnergy, ActionOperator.ADD_PERCENT, OperandRef.Literal(VariableValue.DecimalValue(1.4))))),
            RuleDef(uuid(), sid, "Engineering Retrofit Recovery", "Gradual reinforcement stabilizes infrastructure after Year 10", 20, 1, true, false, null, ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.TickComparison(ComparisonOperator.GREATER_OR_EQUAL, 10))), listOf(ActionNode(vInfra, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(1.1))))),
        )

        val events = listOf(
            EventDef(uuid(), sid, "Global Structural Retrofit Program", "Scheduled engineering overhaul", EventTriggerType.SCHEDULED, 10, true, true, 0, 1, EventTriggerConfig.Scheduled(triggerTick = 12), listOf(ActionNode(vInfra, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(15.0))))),
        )

        return ScenarioBundle(scenario, vars, rules, events)
    }

    private fun buildNoInternet(now: Long): ScenarioBundle {
        val sid = uuid()
        val vInfo = uuid()
        val vLocal = uuid()
        val vPrivacy = uuid()

        val scenario = Scenario(
            id = sid,
            title = "World Without the Internet",
            description = "Trace alternate paths for information velocity, local retail resilience, and personal privacy without packet-switched global networks.",
            mode = ScenarioMode.INFINITE_WORLDS,
            tags = listOf("alt-history", "technology", "society"),
            timeUnitLabel = "Years",
            maxTicks = 60,
            defaultSeed = 1989L,
            assumptionsNotes = "Assumes regional broadcast/telecom evolves gradually while local physical commerce retains stronger baseline share.",
            sourceTemplateId = "tpl_iw_no_internet",
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )

        val vars = listOf(
            VariableDef(vInfo, sid, "Information Velocity", "Speed of cross-region knowledge diffusion", VariableType.DECIMAL, "idx", VariableValue.DecimalValue(35.0), 0.0, 200.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_blue", 0),
            VariableDef(vLocal, sid, "Local Commerce Share", "Share of neighborhood/regional retail", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(78.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_teal", 1),
            VariableDef(vPrivacy, sid, "Personal Privacy Index", "Resistance to automated behavioral tracking", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(85.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_violet", 2),
        )

        val rules = listOf(
            RuleDef(uuid(), sid, "Broadcast & Print Expansion", "Regional telecom and satellite media gradually improve reach", 10, 0, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vInfo, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(1.2))))),
            RuleDef(uuid(), sid, "Local Market Stability", "Physical retail stays resilient with mild consolidation", 20, 1, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vLocal, ActionOperator.SUBTRACT, OperandRef.Literal(VariableValue.DecimalValue(0.15))))),
        )

        val events = listOf(
            EventDef(uuid(), sid, "Satellite Teletext Standard", "One-way high-bandwidth broadcast rollout", EventTriggerType.SCHEDULED, 10, true, true, 0, 1, EventTriggerConfig.Scheduled(triggerTick = 18), listOf(ActionNode(vInfo, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(22.0))))),
        )

        return ScenarioBundle(scenario, vars, rules, events)
    }

    private fun buildAiGovernance(now: Long): ScenarioBundle {
        val sid = uuid()
        val vEff = uuid()
        val vTrust = uuid()
        val vRegime = uuid()

        val scenario = Scenario(
            id = sid,
            title = "Algorithmic Governance State",
            description = "Examine trade-offs between fiscal efficiency, public trust, and civic regime stability under automated policy management.",
            mode = ScenarioMode.INFINITE_WORLDS,
            tags = listOf("governance", "systems", "policy"),
            timeUnitLabel = "Years",
            maxTicks = 50,
            defaultSeed = 2045L,
            assumptionsNotes = "Exploratory feedback loop between efficiency improvements, perceived opacity, and civic regime transitions.",
            sourceTemplateId = "tpl_iw_ai_governance",
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )

        val vars = listOf(
            VariableDef(vEff, sid, "Fiscal Efficiency", "Public budget optimization score", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(55.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_blue", 0),
            VariableDef(vTrust, sid, "Public Trust", "Citizen confidence in algorithmic decisions", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(62.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Triangular(50.0, 62.0, 75.0), true, "viz_amber", 1),
            VariableDef(vRegime, sid, "Civic Regime", "Governance legitimacy stage", VariableType.CATEGORY, "", VariableValue.CategoryValue("CONSENSUS"), null, null, false, listOf("CONSENSUS", "CONTESTED", "REFORMED"), InitialDistribution.Fixed, true, "viz_violet", 2),
        )

        val rules = listOf(
            RuleDef(uuid(), sid, "Optimization Dividend", "Automated procurement increases efficiency", 10, 0, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vEff, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(1.1))))),
            RuleDef(uuid(), sid, "Opacity Drift", "Unexplained decisions gradually erode trust", 20, 1, true, false, null, ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant(vEff, ComparisonOperator.GREATER_THAN, VariableValue.DecimalValue(65.0)))), listOf(ActionNode(vTrust, ActionOperator.SUBTRACT, OperandRef.Literal(VariableValue.DecimalValue(1.4))))),
            RuleDef(uuid(), sid, "Trust Breakdown Transition", "Low public trust shifts regime to CONTESTED", 30, 2, true, true, StateTransitionConfig(vRegime, "CONSENSUS", "CONTESTED", minDwellTicks = 3), ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant(vTrust, ComparisonOperator.LESS_THAN, VariableValue.DecimalValue(40.0)))), emptyList()),
        )

        val events = listOf(
            EventDef(uuid(), sid, "Algorithmic Audit Controversy", "Stochastic transparency shock", EventTriggerType.PROBABILISTIC, 10, true, false, 8, 2, EventTriggerConfig.Probabilistic(0.10), listOf(ActionNode(vTrust, ActionOperator.SUBTRACT, OperandRef.Literal(VariableValue.DecimalValue(12.0))))),
        )

        return ScenarioBundle(scenario, vars, rules, events)
    }

    private fun buildMastersAbroad(now: Long): ScenarioBundle {
        val sid = uuid()
        val vSavings = uuid()
        val vIncome = uuid()
        val vSkill = uuid()
        val vStage = uuid()

        val scenario = Scenario(
            id = sid,
            title = "Master's Degree Abroad",
            description = "Explore conditional assumptions for savings burn during study, graduation transition, skill growth, and post-grad earnings recovery.",
            mode = ScenarioMode.PERSONAL_POSSIBILITIES,
            tags = listOf("education", "finance", "career"),
            timeUnitLabel = "Months",
            maxTicks = 60,
            defaultSeed = 101L,
            assumptionsNotes = "Conditional scenario only — edit your own tuition, living costs, and post-graduation salary assumptions. Not financial advice.",
            sourceTemplateId = "tpl_pp_masters_abroad",
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )

        val vars = listOf(
            VariableDef(vSavings, sid, "Liquid Savings", "Personal cash buffer", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(32_000.0), -50_000.0, 500_000.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_blue", 0),
            VariableDef(vIncome, sid, "Monthly Net Cashflow", "Income minus living expenses", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(-1_150.0), -10_000.0, 20_000.0, true, emptyList(), InitialDistribution.Uniform(-1_350.0, -950.0), true, "viz_teal", 1),
            VariableDef(vSkill, sid, "Skill Capital", "Domain & credential strength", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(45.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_violet", 2),
            VariableDef(vStage, sid, "Career Stage", "Current study/work phase", VariableType.CATEGORY, "", VariableValue.CategoryValue("STUDYING"), null, null, false, listOf("STUDYING", "JOB_SEARCH", "EMPLOYED"), InitialDistribution.Fixed, true, "viz_amber", 3),
        )

        val rules = listOf(
            RuleDef(uuid(), sid, "Monthly Cashflow Accumulation", "Adds net monthly cashflow into liquid savings", 10, 0, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vSavings, ActionOperator.ADD, OperandRef.ScaledVariable(vIncome, 1.0)))),
            RuleDef(uuid(), sid, "Graduate Skill Acquisition", "Coursework & thesis build skill capital while studying", 20, 1, true, false, null, ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant(vStage, ComparisonOperator.EQUALS, VariableValue.CategoryValue("STUDYING")))), listOf(ActionNode(vSkill, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(1.5))))),
            RuleDef(uuid(), sid, "Graduation After 24 Months", "Transitions from STUDYING to EMPLOYED with positive net cashflow", 30, 2, true, true, StateTransitionConfig(vStage, "STUDYING", "EMPLOYED", minDwellTicks = 24), ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vIncome, ActionOperator.SET, OperandRef.Literal(VariableValue.DecimalValue(2_400.0))))),
        )

        val events = listOf(
            EventDef(uuid(), sid, "Partial Research Assistantship", "Stochastic funding offset during study", EventTriggerType.PROBABILISTIC, 10, true, true, 0, 1, EventTriggerConfig.Probabilistic(0.12, ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant(vStage, ComparisonOperator.EQUALS, VariableValue.CategoryValue("STUDYING"))))), listOf(ActionNode(vSavings, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(6_000.0))))),
        )

        return ScenarioBundle(scenario, vars, rules, events)
    }

    private fun buildStartupLeap(now: Long): ScenarioBundle {
        val sid = uuid()
        val vRunway = uuid()
        val vMrr = uuid()
        val vBurnout = uuid()

        val scenario = Scenario(
            id = sid,
            title = "18-Month Startup Leap",
            description = "Compare personal cash runway, recurring revenue traction, and burnout risk under uncertain market shocks.",
            mode = ScenarioMode.PERSONAL_POSSIBILITIES,
            tags = listOf("startup", "entrepreneurship", "runway"),
            timeUnitLabel = "Months",
            maxTicks = 36,
            defaultSeed = 303L,
            assumptionsNotes = "Conditional exploration only — revenue growth and market shock odds represent user hypotheses, not business forecasts.",
            sourceTemplateId = "tpl_pp_startup_leap",
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )

        val vars = listOf(
            VariableDef(vRunway, sid, "Personal Runway", "Remaining liquid savings", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(27_000.0), 0.0, 1_000_000.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_blue", 0),
            VariableDef(vMrr, sid, "Monthly Revenue", "Founder net monthly revenue", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(250.0), 0.0, 250_000.0, true, emptyList(), InitialDistribution.Uniform(100.0, 500.0), true, "viz_teal", 1),
            VariableDef(vBurnout, sid, "Burnout Risk", "Cumulative founder fatigue", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(20.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_amber", 2),
        )

        val rules = listOf(
            RuleDef(uuid(), sid, "Monthly Personal Burn & Revenue", "Applies $1,500 personal burn offset by monthly revenue", 10, 0, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vRunway, ActionOperator.SUBTRACT, OperandRef.Literal(VariableValue.DecimalValue(1_500.0))), ActionNode(vRunway, ActionOperator.ADD, OperandRef.ScaledVariable(vMrr, 1.0)))),
            RuleDef(uuid(), sid, "Early Product Traction", "Compounds monthly revenue while burnout stays below 80%", 20, 1, true, false, null, ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant(vBurnout, ComparisonOperator.LESS_THAN, VariableValue.DecimalValue(80.0)))), listOf(ActionNode(vMrr, ActionOperator.ADD_PERCENT, OperandRef.Literal(VariableValue.DecimalValue(11.0))), ActionNode(vBurnout, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(2.2))))),
        )

        val events = listOf(
            EventDef(uuid(), sid, "Key Customer Churn Shock", "Random 8% monthly risk of losing a major client", EventTriggerType.PROBABILISTIC, 10, true, false, 6, 3, EventTriggerConfig.Probabilistic(0.08), listOf(ActionNode(vMrr, ActionOperator.MULTIPLY, OperandRef.Literal(VariableValue.DecimalValue(0.75))))),
        )

        return ScenarioBundle(scenario, vars, rules, events)
    }

    private fun buildCareerPivot(now: Long): ScenarioBundle {
        val sid = uuid()
        val vIncome = uuid()
        val vMastery = uuid()
        val vSat = uuid()

        val scenario = Scenario(
            id = sid,
            title = "Career Pivot Trajectory",
            description = "Model the temporary income dip, learning curve, and long-term satisfaction ceiling of transitioning into a new domain.",
            mode = ScenarioMode.PERSONAL_POSSIBILITIES,
            tags = listOf("career", "learning"),
            timeUnitLabel = "Months",
            maxTicks = 48,
            defaultSeed = 404L,
            assumptionsNotes = "Conditional exploration only — calibrate starting salary, ramp speed, and satisfaction assumptions to your context.",
            sourceTemplateId = "tpl_pp_career_pivot",
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )

        val vars = listOf(
            VariableDef(vIncome, sid, "Monthly Income", "Net monthly take-home", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(2_800.0), 0.0, 50_000.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_blue", 0),
            VariableDef(vMastery, sid, "Domain Mastery", "Proficiency in target discipline", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(25.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_violet", 1),
            VariableDef(vSat, sid, "Job Satisfaction", "Subjective fulfillment index", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(55.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_teal", 2),
        )

        val rules = listOf(
            RuleDef(uuid(), sid, "Skill Ramp-Up", "Deliberate practice increases domain mastery monthly", 10, 0, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vMastery, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(2.0))))),
            RuleDef(uuid(), sid, "Compensation Growth Above 60% Mastery", "Income scales once core competency is established", 20, 1, true, false, null, ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant(vMastery, ComparisonOperator.GREATER_OR_EQUAL, VariableValue.DecimalValue(60.0)))), listOf(ActionNode(vIncome, ActionOperator.ADD_PERCENT, OperandRef.Literal(VariableValue.DecimalValue(2.5))), ActionNode(vSat, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(0.8))))),
        )

        val events = listOf(
            EventDef(uuid(), sid, "Senior Promotion Milestone", "Scheduled annual performance review boost", EventTriggerType.SCHEDULED, 10, true, true, 0, 1, EventTriggerConfig.Scheduled(triggerTick = 24), listOf(ActionNode(vIncome, ActionOperator.ADD_PERCENT, OperandRef.Literal(VariableValue.DecimalValue(18.0))))),
        )

        return ScenarioBundle(scenario, vars, rules, events)
    }

    private fun buildRelocation(now: Long): ScenarioBundle {
        val sid = uuid()
        val vSavings = uuid()
        val vNetwork = uuid()
        val vCost = uuid()

        val scenario = Scenario(
            id = sid,
            title = "International Relocation",
            description = "Explore moving cost shocks, living-cost inflation, savings accumulation, and rebuilding a local support network over 5 years.",
            mode = ScenarioMode.PERSONAL_POSSIBILITIES,
            tags = listOf("relocation", "expat", "lifestyle"),
            timeUnitLabel = "Months",
            maxTicks = 60,
            defaultSeed = 505L,
            assumptionsNotes = "Conditional exploration only — currency, rent, and visa renewal risks reflect your own entered assumptions.",
            sourceTemplateId = "tpl_pp_relocation",
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )

        val vars = listOf(
            VariableDef(vSavings, sid, "Net Savings", "Liquid reserves after relocation", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(18_000.0), -20_000.0, 500_000.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_blue", 0),
            VariableDef(vNetwork, sid, "Local Support Network", "Social & professional integration", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(12.0), 0.0, 100.0, true, emptyList(), InitialDistribution.Fixed, true, "viz_teal", 1),
            VariableDef(vCost, sid, "Monthly Living Cost", "Housing + essentials baseline", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(2_400.0), 500.0, 15_000.0, true, emptyList(), InitialDistribution.Uniform(2_200.0, 2_700.0), true, "viz_amber", 2),
        )

        val rules = listOf(
            RuleDef(uuid(), sid, "Monthly Savings Balance", "Assumes $3,600 net income minus local living cost", 10, 0, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vSavings, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(3_600.0))), ActionNode(vSavings, ActionOperator.SUBTRACT, OperandRef.ScaledVariable(vCost, 1.0)))),
            RuleDef(uuid(), sid, "Community Integration", "Network strengthens steadily over time", 20, 1, true, false, null, ConditionGroup(LogicalCombinator.ALWAYS), listOf(ActionNode(vNetwork, ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(1.6))))),
        )

        val events = listOf(
            EventDef(uuid(), sid, "Upfront Relocation & Deposit Shock", "Initial flight, visa, and housing deposit outlay", EventTriggerType.SCHEDULED, 10, true, true, 0, 1, EventTriggerConfig.Scheduled(triggerTick = 1), listOf(ActionNode(vSavings, ActionOperator.SUBTRACT, OperandRef.Literal(VariableValue.DecimalValue(6_500.0))))),
        )

        return ScenarioBundle(scenario, vars, rules, events)
    }
}

