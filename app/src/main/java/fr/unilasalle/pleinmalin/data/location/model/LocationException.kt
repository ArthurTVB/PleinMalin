package fr.unilasalle.pleinmalin.data.location.model

/** L'utilisateur n'a pas (ou plus) autorisé l'accès à sa position. */
class LocationPermissionException : Exception("Permission de localisation refusée")

/** Position introuvable (GPS désactivé, pas de signal, émulateur sans position...). */
class LocationUnavailableException : Exception("Position indisponible")
