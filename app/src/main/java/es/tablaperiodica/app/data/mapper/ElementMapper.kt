/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.data.mapper

import es.tablaperiodica.app.data.dto.ElementDatasetDto
import es.tablaperiodica.app.data.dto.ElementDto
import es.tablaperiodica.app.domain.model.AbundancePercentValues
import es.tablaperiodica.app.domain.model.AtomicRadiiPm
import es.tablaperiodica.app.domain.model.ConductivityValues
import es.tablaperiodica.app.domain.model.DatasetMetadata
import es.tablaperiodica.app.domain.model.ElasticModuliGpa
import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.ElementBlock
import es.tablaperiodica.app.domain.model.ElementDataset
import es.tablaperiodica.app.domain.model.ElementSeries
import es.tablaperiodica.app.domain.model.HardnessValues
import es.tablaperiodica.app.domain.model.ScientificSource
import es.tablaperiodica.app.domain.model.ThermalHeatValues

object ElementMapper {

    fun toDomain(dto: ElementDatasetDto): ElementDataset {
        val metadata = DatasetMetadata(
            schemaVersion = dto.metadata.schemaVersion,
            generatedBy = dto.metadata.generatedBy,
            elementCount = dto.metadata.elementCount,
            nullPolicy = dto.metadata.nullPolicy,
            sources = dto.metadata.sources.map { src ->
                ScientificSource(
                    name = src.name,
                    license = src.license,
                    url = src.url,
                    fields = src.fields,
                )
            },
            author = dto.metadata.author,
        )
        return ElementDataset(
            metadata = metadata,
            elements = dto.elements.map(::toDomainElement).sortedBy { it.atomicNumber },
        )
    }

    private fun toDomainElement(dto: ElementDto): Element = Element(
        atomicNumber = dto.atomicNumber,
        symbol = dto.symbol,
        nameEs = dto.nameEs,
        nameEn = dto.nameEn,
        atomicMass = dto.atomicMass,
        period = dto.period,
        group = dto.group,
        block = ElementBlock.entries.firstOrNull { it.name.equals(dto.block, ignoreCase = true) }
            ?: ElementBlock.D,
        series = ElementSeries.entries.firstOrNull { it.name == dto.series }
            ?: ElementSeries.UNKNOWN,
        isRadioactive = dto.isRadioactive,
        electronConfiguration = dto.electronConfiguration,
        shells = dto.shells,
        oxidationStates = dto.oxidationStates,
        electronegativityPauling = dto.electronegativityPauling,
        electronAffinityKjMol = dto.electronAffinityKjMol,
        ionizationEnergiesKjMol = dto.ionizationEnergiesKjMol,
        meltingPointK = dto.meltingPointK,
        boilingPointK = dto.boilingPointK,
        densityGCm3 = dto.densityGCm3,
        radiiPm = AtomicRadiiPm(
            calculated = dto.radiiPm.calculated,
            empirical = dto.radiiPm.empirical,
            covalent = dto.radiiPm.covalent,
            vanDerWaals = dto.radiiPm.vanDerWaals,
        ),
        hardness = HardnessValues(
            brinellMpa = dto.hardness.brinellMpa,
            mohs = dto.hardness.mohs,
            vickersMpa = dto.hardness.vickersMpa,
        ),
        elasticModuliGpa = ElasticModuliGpa(
            bulk = dto.elasticModuliGpa.bulk,
            shear = dto.elasticModuliGpa.shear,
            young = dto.elasticModuliGpa.young,
        ),
        conductivity = ConductivityValues(
            thermalWMK = dto.conductivity.thermalWMK,
            electricalSM = dto.conductivity.electricalSM,
        ),
        thermalHeat = ThermalHeatValues(
            specificJKgK = dto.thermalHeat.specificJKgK,
            vaporizationKjMol = dto.thermalHeat.vaporizationKjMol,
            fusionKjMol = dto.thermalHeat.fusionKjMol,
        ),
        abundancesPercent = AbundancePercentValues(
            universe = dto.abundancesPercent.universe,
            solar = dto.abundancesPercent.solar,
            meteor = dto.abundancesPercent.meteor,
            crust = dto.abundancesPercent.crust,
            ocean = dto.abundancesPercent.ocean,
            human = dto.abundancesPercent.human,
        ),
        discoveryYear = dto.discoveryYear,
        discoveryEra = dto.discoveryEra,
        wikipediaEsUrl = dto.wikipediaEsUrl,
    )
}
