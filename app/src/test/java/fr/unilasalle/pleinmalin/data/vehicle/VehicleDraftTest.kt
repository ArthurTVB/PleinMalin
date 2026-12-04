package fr.unilasalle.pleinmalin.data.vehicle

import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.mapper.toEntity
import fr.unilasalle.pleinmalin.data.vehicle.model.VehicleDraft
import org.junit.Assert.assertEquals
import org.junit.Test

class VehicleDraftTest {

    @Test
    fun draftIsCleanedWhenSaved() {
        val entity = VehicleDraft("  Megane ", listOf(FuelType.E10, FuelType.E10, FuelType.SP98), 50, 6.5)
            .toEntity(createdAt = 1L)
        assertEquals("Megane", entity.name)
        assertEquals(listOf(FuelType.E10, FuelType.SP98), entity.fuels)   // doublon retiré, ordre gardé
    }

    @Test(expected = IllegalArgumentException::class)
    fun nameIsMandatory() {
        VehicleDraft(" ", listOf(FuelType.E10), 50, 6.5)
    }

    @Test(expected = IllegalArgumentException::class)
    fun atLeastOneFuel() {
        VehicleDraft("Clio", emptyList(), 50, 6.5)
    }

    @Test(expected = IllegalArgumentException::class)
    fun tankMustBeRealistic() {
        VehicleDraft("Clio", listOf(FuelType.E10), 1000, 6.5)
    }
}
