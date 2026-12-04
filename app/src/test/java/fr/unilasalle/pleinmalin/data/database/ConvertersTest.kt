package fr.unilasalle.pleinmalin.data.database

import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.station.local.CachedPrice
import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun fuelsRoundTrip() {
        val fuels = listOf(FuelType.SP98, FuelType.E10)
        assertEquals("SP98,E10", converters.fromFuelTypes(fuels))
        assertEquals(fuels, converters.toFuelTypes("SP98,E10"))
    }

    @Test
    fun unknownFuelIsIgnored() {
        assertEquals(listOf(FuelType.E10), converters.toFuelTypes("HYDROGENE,E10"))
        assertEquals(emptyList<FuelType>(), converters.toFuelTypes(""))
    }

    @Test
    fun pricesRoundTrip() {
        val prices = listOf(CachedPrice(FuelType.GAZOLE, 1.949, 1_000L))
        assertEquals(prices, converters.toPrices(converters.fromPrices(prices)))
        assertEquals(emptyList<CachedPrice>(), converters.toPrices("corrompu"))
    }

    @Test
    fun fuelTypeFromApiName() {
        assertEquals(FuelType.GPLC, FuelType.fromApiName("GPLc"))
        assertEquals(FuelType.GAZOLE, FuelType.fromApiName("gazole"))
        assertEquals(null, FuelType.fromApiName("Hydrogène"))
    }
}
