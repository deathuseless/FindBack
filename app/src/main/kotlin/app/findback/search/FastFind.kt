package app.findback.search

import app.findback.domain.Memory
import java.text.Normalizer

fun interface ObjectSearchEngine {
    fun search(query: String, records: List<Memory>): List<Memory>
}

object FastFind : ObjectSearchEngine {
    private val words = Regex("[\\p{L}\\p{N}]+")
    private val fillers = tokens(
        "where did i last put my find show me the was what is in a an with " +
            "it please have saved save left leave of photo can t cannot beside place recorded",
    ).toSet()

    override fun search(query: String, records: List<Memory>): List<Memory> {
        val raw = tokens(query.take(2048))
        val terms = raw.filterNot { it in fillers }.ifEmpty { raw }.distinct()
        if (terms.isEmpty()) return emptyList()

        return records.mapNotNull { memory ->
            val identity = memory.identity
            val name = tokens(identity.name)
            val primary = (name + tokens(identity.keywords.aliases)).toSet()
            val secondary = tokens(identity.description + " " + identity.keywords.tags).toSet()
            val evidence = memory.history.flatMap { tokens(it.place.label + " " + it.place.note) }.toSet()
            val score = terms.sumOf { term ->
                when (term) {
                    in primary -> 8L
                    in secondary -> 4L
                    in evidence -> 1L
                    else -> 0L
                }
            }
            if (score == 0L) null else Match(memory, name == terms || name == raw, score)
        }.sortedWith(
            compareByDescending<Match> { it.exact }
                .thenByDescending { it.score }
                .thenByDescending { it.memory.latest.time }
                .thenBy { it.memory.id },
        ).map { it.memory }
    }

    private fun tokens(text: String) =
        words.findAll(Normalizer.normalize(text, Normalizer.Form.NFKC).lowercase()).map { it.value }.toList()

    private data class Match(val memory: Memory, val exact: Boolean, val score: Long)
}
