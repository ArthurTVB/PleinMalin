package fr.unilasalle.pleinmalin.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Toutes les destinations de l'application (routes typées de Navigation Compose).
 * Les arguments sont des propriétés : le compilateur vérifie leur type à chaque navigation.
 */
sealed interface Destination {

    @Serializable
    data object Home : Destination

    /**
     * Carte des stations.
     * @param stationId station à ouvrir directement (ex. depuis la liste), null = carte seule.
     */
    @Serializable
    data class Map(val stationId: Long? = null) : Destination

    @Serializable
    data object StationList : Destination

    @Serializable
    data object Vehicles : Destination

    /**
     * Ajout ou modification d'un véhicule.
     * @param vehicleId véhicule à modifier, null = nouveau véhicule
     */
    @Serializable
    data class VehicleEditor(val vehicleId: Long? = null) : Destination

    @Serializable
    data object Settings : Destination
}
