package app.findback.domain

interface VisualEmbeddingEngine {
    val modelId: String
    val preprocessingVersion: String
    suspend fun embedImage(sighting: Sighting): FloatArray
    suspend fun embedText(query: String): FloatArray
}

data class Answer(val text: String, val sightingIds: List<String>)

interface ChatEngine {
    suspend fun respond(query: String, evidence: List<Memory>): Answer
}

data class PhoneFix(val latitude: Double, val longitude: Double, val accuracyMeters: Float?)

interface LocationProvider {
    suspend fun currentFix(): Result<PhoneFix>
}

interface ProximityGuard {
    suspend fun arm(objectId: String, sightingId: String): Result<Unit>
    suspend fun disarm(objectId: String)
}
