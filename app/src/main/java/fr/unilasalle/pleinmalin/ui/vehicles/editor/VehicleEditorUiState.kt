package fr.unilasalle.pleinmalin.ui.vehicles.editor

import fr.unilasalle.pleinmalin.ui.vehicles.form.VehicleFormState

/**
 * État de l'éditeur de véhicule.
 * @param isEditing vrai = modification d'un véhicule existant, faux = ajout
 * @param makeCurrent (ajout seulement) utiliser ce véhicule comme véhicule actuel
 */
data class VehicleEditorUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val form: VehicleFormState = VehicleFormState(),
    val makeCurrent: Boolean = false,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false
)

/** Événements à consommer une seule fois par l'écran. */
sealed interface VehicleEditorEvent {
    data object Saved : VehicleEditorEvent
    /** Véhicule à modifier introuvable (supprimé entre-temps) */
    data object NotFound : VehicleEditorEvent
}
