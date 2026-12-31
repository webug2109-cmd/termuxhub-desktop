package app.slab.ui.catalog

import androidx.compose.ui.graphics.Color

data class SlabCategory(
    val id: String,
    val name: String,
    val color: Color,
    val avatar: String,
    val shout: String,
)

object Categories {
    val all = SlabCategory("all", "All", Color.White, "brand/cat-all.png", "Full deck. Pick a card.")

    val items = listOf(
        SlabCategory("essentials", "Essentials", Color(0xFFFFFFFF), "brand/cat-essentials.png", "Start with the basics."),
        SlabCategory("osint", "OSINT & Recon", Color(0xFF22E0FF), "brand/cat-osint.png", "Look first. Then move."),
        SlabCategory("util", "Utilities & Dev", Color(0xFFF4F4F6), "brand/cat-util.png", "Tools that earn their keep."),
        SlabCategory("web", "Web Security", Color(0xFF3D8BFF), "brand/cat-web.png", "Map the surface."),
        SlabCategory("social", "Social Engineering", Color(0xFFFFB020), "brand/cat-social.png", "Read the room."),
        SlabCategory("exploit", "Exploitation Tools", Color(0xFFFF2A3A), "brand/cat-exploit.png", "Handle with care."),
        SlabCategory("brute", "Brute Force", Color(0xFFFF4FD8), "brand/cat-brute.png", "Patience is a tool."),
        SlabCategory("net", "Network Security", Color(0xFF39FF6A), "brand/cat-net.png", "Watch the wire."),
        SlabCategory("tui", "TUI Apps", Color(0xFFC44DFF), "brand/cat-tui.png", "Stay in the terminal."),
        SlabCategory("mod", "Android Modding", Color(0xFFFF7A18), "brand/cat-mod.png", "Phone work stays labeled."),
        SlabCategory("games", "Games", Color(0xFFD6FF4A), "brand/cat-games.png", "A break still counts."),
        SlabCategory("android", "Android Security", Color(0xFF7DFFE1), "brand/cat-android.png", "Mobile, not desktop."),
        SlabCategory("crypto", "Cryptography Tools", Color(0xFFFFE14A), "brand/cat-crypto.png", "Keys stay yours."),
        SlabCategory("privacy", "Privacy & Anonymity", Color(0xFF9AA7FF), "brand/cat-privacy.png", "Leave less behind."),
    )

    fun byCatalogName(name: String): SlabCategory =
        items.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: all

    fun byId(id: String): SlabCategory =
        if (id == "all") all else items.firstOrNull { it.id == id } ?: all
}
