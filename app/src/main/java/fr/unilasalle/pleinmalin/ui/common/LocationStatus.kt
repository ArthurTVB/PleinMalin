package fr.unilasalle.pleinmalin.ui.common

/** Où en est la recherche de la position de l'utilisateur (partagé par l'accueil et la liste). */
enum class LocationStatus { LOADING, AVAILABLE, PERMISSION_DENIED, UNAVAILABLE }
