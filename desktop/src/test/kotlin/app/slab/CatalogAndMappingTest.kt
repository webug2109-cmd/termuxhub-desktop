package app.slab

import app.slab.data.local.SlabDatabase
import app.slab.data.mapper.toRecord
import app.slab.data.remote.dto.CommandMappingsDto
import app.slab.data.remote.dto.MetadataDto
import app.slab.data.remote.dto.ToolDto
import app.slab.install.CommandSuggestions
import app.slab.platform.LaunchArgs
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CatalogAndMappingTest {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    @Test
    fun parsesBundledMetadataSnapshot() {
        val json = javaClass.classLoader.getResource("metadata/metadata.json")!!.readText()
        val dto = moshi.adapter(MetadataDto::class.java).fromJson(json)
        assertNotNull(dto)
        assertTrue(dto!!.tools.size >= 179)
        assertEquals("0001", dto.tools.first().id)
        val slab = app.slab.data.SlabCatalog()
        assertEquals(184, slab.file.tools.size)
        assertEquals(184, slab.file.toolCount)
    }

    @Test
    fun mergePreservesFavoritesAcrossCatalogReplace() {
        val dir = Files.createTempDirectory("slab-db")
        val db = SlabDatabase(dir.resolve("slab.db"))
        val first = ToolDto(id = "0001", name = "seeker", description = "d", category = "Social Engineering").toRecord()!!
        db.replaceCatalog(listOf(first))
        db.setFavorite("0001", true)
        val refreshed = ToolDto(id = "0001", name = "seeker", description = "updated", category = "Social Engineering").toRecord()!!
        db.replaceCatalog(listOf(refreshed))
        val tool = db.getToolById("0001")
        assertNotNull(tool)
        assertTrue(tool!!.isFavorite)
        assertEquals("updated", tool.description)
        assertEquals(1, db.schemaVersion())
    }

    @Test
    fun snapshotFallbackRecordsAreReadable() {
        val json = javaClass.classLoader.getResource("metadata/metadata.json")!!.readText()
        val dto = moshi.adapter(MetadataDto::class.java).fromJson(json)!!
        val records = dto.tools.mapNotNull { it.toRecord() }
        assertEquals(dto.tools.size, records.size)
    }

    @Test
    fun reviewedMappingsStayCopyOnlyAndUnverifiedOtherwise() {
        val json = javaClass.classLoader.getResource("mappings/desktop-commands.json")!!.readText()
        val mappings = moshi.adapter(CommandMappingsDto::class.java).fromJson(json)!!
        val suggestions = CommandSuggestions(mappings)
        val htop = suggestions.present("0141", "TUI Apps", "pkg install htop", Brand.WSL_SETUP)
        assertEquals(listOf("sudo apt install htop"), htop.debian?.commands)
        assertEquals(listOf("sudo apt install htop"), htop.kali?.commands)
        assertFalse(htop.unverified)
        val seeker = suggestions.present("0001", "Social Engineering", "git clone https://example.invalid/seeker.git", Brand.WSL_SETUP)
        assertTrue(seeker.unverified)
        assertNull(seeker.debian)
        val api = suggestions.present("0112", "Utilities & Dev", "pkg install termux-api -y", Brand.WSL_SETUP)
        assertTrue(api.androidSpecific)
    }

    @Test
    fun launchArgsValidateToolIdsAndUpstreamUrls() {
        assertEquals("0001", LaunchArgs.parse(arrayOf("--tool", "0001")).toolId)
        assertEquals("0001", LaunchArgs.parseToolUrl("https://maazm7d.github.io/termuxhub/tool/0001"))
        assertNull(LaunchArgs.parseToolUrl("https://evil.example/termuxhub/tool/0001"))
        assertNull(LaunchArgs.sanitizeToolId("../etc/passwd"))
        assertNull(LaunchArgs.parse(arrayOf("--tool", "bad id")).toolId)
    }

    @Test
    fun cardCommandsUseCatalogDataAndReviewedMappings() {
        val json = javaClass.classLoader.getResource("mappings/desktop-commands.json")!!.readText()
        val mappings = moshi.adapter(app.slab.data.remote.dto.CommandMappingsDto::class.java).fromJson(json)!!
        val suggestions = app.slab.install.CommandSuggestions(mappings)
        val presentation = suggestions.present("0141", "TUI Apps", "pkg install htop", Brand.WSL_SETUP)
        val commands = app.slab.install.CardCommands.fromCatalog("pkg install htop", presentation)
        assertEquals("pkg install htop", commands.install)
        assertEquals("sudo apt install htop", commands.config)
        assertEquals("sudo apt install htop", commands.debian)
        assertEquals("sudo apt install htop", commands.kali)
    }

    @Test
    fun everySlabToolHasAMatchingSetBImage() {
        val slab = app.slab.data.SlabCatalog()
        val matched = slab.file.tools.count { tool ->
            javaClass.classLoader.getResource("cards/${tool.id}.png") != null
        }
        assertEquals(184, slab.file.tools.size)
        assertEquals(184, matched)
        assertEquals(0, slab.file.tools.size - matched)
    }

    @Test
    fun ptyRunsTheUserShellAndEchoesOutput() {
        val session = app.slab.ui.components.PtySession(useWsl = false)
        session.start()
        session.write("echo SLAB_PTY_OK\n")
        val deadline = System.currentTimeMillis() + 8000
        val out = StringBuilder()
        val buf = ByteArray(512)
        while (System.currentTimeMillis() < deadline && !out.contains("SLAB_PTY_OK")) {
            val n = session.read(buf)
            if (n > 0) out.append(String(buf, 0, n))
        }
        session.close()
        assertTrue(out.contains("SLAB_PTY_OK"), out.toString())
    }
}
