package fr.unilasalle.pleinmalin.ui.vehicles

import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.vehicles.form.VehicleFormError
import fr.unilasalle.pleinmalin.ui.vehicles.form.VehicleFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleFormStateTest {

    private val valid = VehicleFormState(name = "Megane", fuels = listOf(FuelType.GAZOLE), tankCapacity = "60", consumption = "5,0")

    @Test
    fun emptyFormHasNameAndFuelErrors() {
        assertEquals(setOf(VehicleFormError.NAME_EMPTY, VehicleFormError.NO_FUEL), VehicleFormState().errors)
        assertNull(VehicleFormState().toDraftOrNull())
    }

    @Test
    fun validFormGivesADraft() {
        val draft = valid.toDraftOrNull()
        assertNotNull(draft)
        assertEquals(60, draft!!.tankCapacityLiters)
        assertEquals(5.0, draft.consumptionLitersPer100Km, 0.0001)
        assertEquals(1200, valid.rangeKm)
    }

    @Test
    fun fuelsKeepTheOrderOfSelection() {
        val form = VehicleFormState().toggleFuel(FuelType.SP98).toggleFuel(FuelType.E10).toggleFuel(FuelType.E85)
        assertEquals(listOf(FuelType.SP98, FuelType.E10, FuelType.E85), form.fuels)
        // Retirer le 1er fait remonter les suivants
        assertEquals(listOf(FuelType.E10, FuelType.E85), form.toggleFuel(FuelType.SP98).fuels)
    }

    @Test
    fun consumptionAcceptsCommaAndDot() {
        assertEquals(6.5, valid.withConsumption("6,5").consumptionPer100Km!!, 0.0001)
        assertEquals(6.5, valid.withConsumption("6.5").consumptionPer100Km!!, 0.0001)
        assertTrue(VehicleFormError.CONSUMPTION_INVALID in valid.withConsumption("0,5").errors)
    }

    @Test
    fun numericFieldsIgnoreOtherCharacters() {
        assertEquals("60", valid.withTankCapacity("6-0 L").tankCapacity)
        assertTrue(VehicleFormError.TANK_INVALID in valid.withTankCapacity("5").errors)
        assertTrue(VehicleFormError.TANK_INVALID in valid.withTankCapacity("").errors)
    }

    @Test
    fun formIsPrefilledFromAVehicle() {
        val form = VehicleFormState.from(Vehicle(1, "SUV", listOf(FuelType.E10), 45, 7.5, isCurrent = true))
        assertEquals("SUV", form.name)
        assertEquals("45", form.tankCapacity)
        assertEquals("7,5", form.consumption)
        assertTrue(form.errors.isEmpty())
    }
}
