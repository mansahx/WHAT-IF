package com.whatif.core.simulation.kernel

import com.whatif.core.model.SimulationParadigm

/**
 * Extensible simulation kernel contract.
 * MVP implements DiscreteTimeKernel in Stage D; V2.0 attaches AgentGridKernel here.
 */
interface SimulationKernel {
    val paradigm: SimulationParadigm
    val engineVersion: String
}

object EngineMetadata {
    const val ENGINE_VERSION = "1.0.0-alpha.1"
    const val EXPORT_SCHEMA_VERSION = 1
}

