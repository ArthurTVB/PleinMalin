package fr.unilasalle.pleinmalin.ui.vehicles.form

import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.data.vehicle.model.VehicleDraft

/**
 * État du formulaire véhicule (partagé par l'onboarding et l'éditeur de véhicule).
 * Les nombres restent du texte tant que l'utilisateur tape : "6," est une saisie valide en cours.
 * @param showErrors les erreurs ne s'affichent qu'après une première tentative d'enregistrement
 */
data class VehicleFormState(
    val name: String = "",
    val fuels: List<FuelType> = emptyList(),
    val tankCapacity: String = "50",
    val consumption: String = "6,0",
    val showErrors: Boolean = false
) {
    /** Erreurs actuelles, recalculées à chaque modification. */
    val errors: Set<VehicleFormError> get() = buildSet {
        if (name.isBlank()) add(VehicleFormError.NAME_EMPTY)
        if (name.trim().length > MAX_NAME_LENGTH) add(VehicleFormError.NAME_TOO_LONG)
        if (fuels.isEmpty()) add(VehicleFormError.NO_FUEL)
        if (tankCapacityLiters == null) add(VehicleFormError.TANK_INVALID)
        if (consumptionPer100Km == null) add(VehicleFormError.CONSUMPTION_INVALID)
    }

    val tankCapacityLiters: Int?
        get() = tankCapacity.trim().toIntOrNull()?.takeIf { it in VehicleDraft.TANK_RANGE }

    /** Accepte la virgule française comme séparateur décimal. */
    val consumptionPer100Km: Double?
        get() = consumption.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in VehicleDraft.CONSUMPTION_RANGE }

    /** Autonomie estimée, affichée pendant la saisie (null si un champ est invalide). */
    val rangeKm: Int?
        get() {
            val tank = tankCapacityLiters ?: return null
            val consumption = consumptionPer100Km ?: return null
            return (tank / consumption * 100).toInt()
        }

    /** Formulaire → données à enregistrer, ou null s'il reste des erreurs. */
    fun toDraftOrNull(): VehicleDraft? {
        if (errors.isNotEmpty()) return null
        return VehicleDraft(name.trim(), fuels, tankCapacityLiters!!, consumptionPer100Km!!)
    }

    // --- Transformations (pures : faciles à tester, appelées par les ViewModels) ---

    fun withName(value: String) = copy(name = value.take(MAX_NAME_LENGTH + 10))

    /** Ajoute le carburant en fin de liste (= préférence la plus basse) ou le retire. */
    fun toggleFuel(fuel: FuelType) = copy(fuels = if (fuel in fuels) fuels - fuel else fuels + fuel)

    /** Seuls les chiffres sont gardés (le clavier numérique peut laisser passer d'autres signes). */
    fun withTankCapacity(value: String) = copy(tankCapacity = value.filter { it.isDigit() }.take(3))

    fun withConsumption(value: String) = copy(consumption = value.filter { it.isDigit() || it == ',' || it == '.' }.take(5))

    companion object {
        const val MAX_NAME_LENGTH = 30

        /** Pré-remplit le formulaire avec un véhicule existant (modification). */
        fun from(vehicle: Vehicle) = VehicleFormState(
            name = vehicle.name,
            fuels = vehicle.fuels,
            tankCapacity = vehicle.tankCapacityLiters.toString(),
            consumption = vehicle.consumptionLitersPer100Km.toString().replace('.', ',')
        )
    }
}

enum class VehicleFormError { NAME_EMPTY, NAME_TOO_LONG, NO_FUEL, TANK_INVALID, CONSUMPTION_INVALID }
