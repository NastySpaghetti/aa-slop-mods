package uk.noammm.aamods.compat

import org.junit.Assert.*
import org.junit.Test

class RailViewOwnershipTest {
    @Test fun oldViewDetachCannotClearReplacementOnSameFragment() {
        val state = RailViewOwnership<Any>()
        val fragment = Any()
        val old = state.created(fragment)
        val replacement = state.created(fragment)
        state.detached(old)
        assertSame(replacement, state.current)
    }

    @Test fun oldViewAttachCannotReclaimReplacedFragment() {
        val state = RailViewOwnership<Any>()
        val old = state.created(Any())
        val replacement = state.created(Any())
        state.attached(old)
        assertSame(replacement, state.current)
    }

    @Test fun currentViewCanDetachAndReattachWithoutBeingRecreated() {
        val state = RailViewOwnership<Any>()
        val view = state.created(Any())
        state.detached(view)
        assertNull(state.current)
        state.attached(view)
        assertSame(view, state.current)
    }

    @Test fun queuedRefreshIdentityExpiresEvenWhenFragmentIsReused() {
        val state = RailViewOwnership<Any>()
        val fragment = Any()
        val queued = state.created(fragment)
        val replacement = state.created(fragment)
        assertSame(queued.owner, replacement.owner)
        assertNotSame(queued, state.current)
        state.detached(replacement)
        state.attached(queued)
        assertNull(state.current)
    }
}
