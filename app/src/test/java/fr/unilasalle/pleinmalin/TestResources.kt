package fr.unilasalle.pleinmalin

/** Lit un fichier de src/test/resources (réponses réelles des API enregistrées). */
fun readResource(name: String): String =
    requireNotNull(object {}.javaClass.classLoader?.getResource(name)) { "Ressource introuvable : $name" }
        .readText(Charsets.UTF_8)
