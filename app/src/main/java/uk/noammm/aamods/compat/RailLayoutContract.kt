package uk.noammm.aamods.compat

data class RailBounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width get() = right - left
    val height get() = bottom - top
    fun contains(other: RailBounds) = other.left >= left && other.top >= top && other.right <= right && other.bottom <= bottom
    fun overlaps(other: RailBounds) = left < other.right && right > other.left && top < other.bottom && bottom > other.top
}

data class RailIcon(val width: Int, val height: Int, val left: Int, val top: Int,
    val gravity: Int, val padding: List<Int>)

// Used by debug runtime probes as well as JVM regression fixtures. All dimensions
// come from the laid-out native controls, never a hard-coded screen density.
object RailLayoutContract {
    fun violations(rail: RailBounds, controls: List<RailBounds>, native: RailIcon?, recents: RailIcon?): List<String> = buildList {
        if (controls.size != 3) add("missing-control")
        controls.forEachIndexed { index, control ->
            if (control.width <= 0 || control.height <= 0 || !rail.contains(control)) add("clipped-control-$index")
            for (other in 0 until index) if (control.overlaps(controls[other])) add("overlap-$other-$index")
        }
        if (native == null || recents == null) add("missing-icon") else {
            if (recents.width <= 0 || recents.height <= 0 || kotlin.math.abs(native.width - recents.width) > 2 ||
                kotlin.math.abs(native.height - recents.height) > 2) add("icon-size")
            if (kotlin.math.abs(native.left - recents.left) > 2 || kotlin.math.abs(native.top - recents.top) > 2 ||
                native.gravity != recents.gravity || native.padding != recents.padding) add("icon-alignment")
        }
    }
}
