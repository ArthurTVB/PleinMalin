package fr.unilasalle.pleinmalin.data.brand

import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KnownBrandTest {

    @Test
    fun osmNamesAreMatchedToKnownBrands() {
        assertEquals(KnownBrand.TOTALENERGIES, KnownBrand.fromName("Total Access"))
        assertEquals(KnownBrand.TOTALENERGIES, KnownBrand.fromName("TotalEnergies"))
        assertEquals(KnownBrand.ESSO, KnownBrand.fromName("Esso Express"))
        assertEquals(KnownBrand.CARREFOUR, KnownBrand.fromName("Carrefour Market"))
        assertEquals(KnownBrand.INTERMARCHE, KnownBrand.fromName("Intermarché Super"))
        assertEquals(KnownBrand.SYSTEME_U, KnownBrand.fromName("Super U"))
        assertEquals(KnownBrand.LECLERC, KnownBrand.fromName("E.Leclerc"))
        assertEquals(KnownBrand.ENI, KnownBrand.fromName("Agip"))
        assertEquals(KnownBrand.BP, KnownBrand.fromName("BP"))
    }

    @Test
    fun shortKeywordsMustBeWholeWords() {
        assertNull(KnownBrand.fromName("Benito Carburants"))   // ne doit pas devenir "Eni"
        assertNull(KnownBrand.fromName("Station du Centre"))
        assertNull(KnownBrand.fromName(null))
    }

    @Test
    fun storedNameRoundTrip() {
        assertEquals(KnownBrand.AVIA, KnownBrand.fromStoredName(KnownBrand.AVIA.name))
        assertNull(KnownBrand.fromStoredName("MARQUE_SUPPRIMEE"))
    }
}
