package com.whatif.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.whatif.core.database.converter.StringListConverter
import com.whatif.core.database.dao.EventDao
import com.whatif.core.database.dao.RuleDao
import com.whatif.core.database.dao.ScenarioDao
import com.whatif.core.database.dao.SimulationRunDao
import com.whatif.core.database.dao.TimelineBranchDao
import com.whatif.core.database.dao.VariableDao
import com.whatif.core.database.entity.EventEntity
import com.whatif.core.database.entity.RuleEntity
import com.whatif.core.database.entity.ScenarioBranchEntity
import com.whatif.core.database.entity.ScenarioEntity
import com.whatif.core.database.entity.SimulationResultEntity
import com.whatif.core.database.entity.SimulationRunEntity
import com.whatif.core.database.entity.TimelineEntity
import com.whatif.core.database.entity.VariableEntity

@Database(
    entities = [
        ScenarioEntity::class,
        VariableEntity::class,
        RuleEntity::class,
        EventEntity::class,
        TimelineEntity::class,
        ScenarioBranchEntity::class,
        SimulationRunEntity::class,
        SimulationResultEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(StringListConverter::class)
abstract class WhatIfDatabase : RoomDatabase() {
    abstract fun scenarioDao(): ScenarioDao
    abstract fun variableDao(): VariableDao
    abstract fun ruleDao(): RuleDao
    abstract fun eventDao(): EventDao
    abstract fun timelineBranchDao(): TimelineBranchDao
    abstract fun simulationRunDao(): SimulationRunDao

    companion object {
        const val DATABASE_NAME = "whatif_possibility_engine.db"
    }
}

