package com.whatif.core.database.di

import android.content.Context
import androidx.room.Room
import com.whatif.core.database.WhatIfDatabase
import com.whatif.core.database.dao.EventDao
import com.whatif.core.database.dao.RuleDao
import com.whatif.core.database.dao.ScenarioDao
import com.whatif.core.database.dao.SimulationRunDao
import com.whatif.core.database.dao.TimelineBranchDao
import com.whatif.core.database.dao.VariableDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideWhatIfDatabase(
        @ApplicationContext context: Context,
    ): WhatIfDatabase = Room.databaseBuilder(
        context = context,
        klass = WhatIfDatabase::class.java,
        name = WhatIfDatabase.DATABASE_NAME,
    ).build()

    @Provides
    fun provideScenarioDao(db: WhatIfDatabase): ScenarioDao = db.scenarioDao()

    @Provides
    fun provideVariableDao(db: WhatIfDatabase): VariableDao = db.variableDao()

    @Provides
    fun provideRuleDao(db: WhatIfDatabase): RuleDao = db.ruleDao()

    @Provides
    fun provideEventDao(db: WhatIfDatabase): EventDao = db.eventDao()

    @Provides
    fun provideTimelineBranchDao(db: WhatIfDatabase): TimelineBranchDao = db.timelineBranchDao()

    @Provides
    fun provideSimulationRunDao(db: WhatIfDatabase): SimulationRunDao = db.simulationRunDao()
}

