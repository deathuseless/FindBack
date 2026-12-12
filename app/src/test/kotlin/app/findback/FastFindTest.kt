package app.findback

import app.findback.domain.Evidence
import app.findback.domain.Identity
import app.findback.domain.Keywords
import app.findback.domain.Memory
import app.findback.domain.Place
import app.findback.domain.Sighting
import app.findback.domain.Source
import app.findback.search.FastFind
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FastFindTest {
    private val calculator = memory("a", Identity("Black Calculator"), 5)
    private val bag = memory("b", Identity("Black Bag"), 6, Place("Hall", "SOG sticker beside it"))
    private val records = listOf(bag, calculator)

    @Test
    fun conversationalSearch() {
        assertEquals(listOf(calculator), FastFind.search("Where did I last put my CALCULATOR?", records))
        assertEquals(listOf(bag), FastFind.search("bag with SOG sticker", records))
        assertEquals(listOf(bag), FastFind.search("show my hall", records))
        assertEquals(records, FastFind.search("black", records))
    }

    @Test
    fun ranksExactAliasDescriptionTagsAndNotes() {
        val exact = memory("e", Identity("Sticker"), 1)
        val alias = memory("a", Identity("Book", keywords = Keywords("sticker")), 2)
        val description = memory("d", Identity("Case", "sticker"), 3)
        val tag = memory("t", Identity("Folder", keywords = Keywords(tags = "sticker")), 3)
        val order = listOf(exact, alias, description, tag, bag)
        assertEquals(order, FastFind.search("show my sticker", order.reversed()))
    }

    @Test
    fun unrelatedAndLongInput() {
        assertTrue(FastFind.search("charger", records).isEmpty())
        assertTrue(FastFind.search("?!".repeat(100000), records).isEmpty())
        assertTrue(FastFind.search("where did I last put my", records).isEmpty())
    }

    private fun memory(id: String, identity: Identity, time: Long, place: Place = Place("Desk")) =
        Memory(id, identity, listOf(Sighting(id, time, place, Evidence(File(id), Source.CAMERA))))
}
