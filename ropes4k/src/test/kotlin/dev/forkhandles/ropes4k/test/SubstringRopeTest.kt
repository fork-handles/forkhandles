/*
 * Copyright (C) 2024 James Richardson
 *  - Originally Copyright (C) 2007 Amin Ahmad.
 * Licenced under GPL
 */

package dev.forkhandles.ropes4k.test

import dev.forkhandles.ropes4k.Rope
import dev.forkhandles.ropes4k.impl.FlatCharSequenceRope
import dev.forkhandles.ropes4k.impl.SubstringRope
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.api.expectThrows
import strikt.assertions.isEqualTo
import java.io.StringWriter

class SubstringRopeTest : RopeContract() {
    private val slice = SubstringRope(FlatCharSequenceRope("abcde"), 1, 3)

    @Test
    fun `indices and nested slices stay inside the substring`() {
        expectThrows<IndexOutOfBoundsException> { slice[-1] }
        expectThrows<IndexOutOfBoundsException> { slice.subSequence(-1, 2) }
        expectThrows<IndexOutOfBoundsException> { slice.subSequence(0, 4) }
        expectThat(slice.subSequence(1, 3).toString()).isEqualTo("cd")
    }

    @Test
    fun `writes cannot include surrounding characters`() {
        val writer = StringWriter()
        expectThrows<IndexOutOfBoundsException> { slice.write(writer, 2, 2) }
        expectThrows<IndexOutOfBoundsException> { slice.write(writer, -1, 1) }
        slice.write(writer, 1, 2)
        expectThat(writer.toString()).isEqualTo("cd")
    }

    @Test
    fun `exhausted iterators stop at the substring boundary`() {
        val forward = slice.iterator(2)
        val backward = slice.reverseIterator(2)
        expectThat(forward.next()).isEqualTo('d')
        expectThat(backward.next()).isEqualTo('b')
        expectThrows<NoSuchElementException> { forward.next() }
        expectThrows<NoSuchElementException> { backward.next() }
    }

    override fun make(s: String): Rope {
        return SubstringRope(
            FlatCharSequenceRope(s),
            0,
            s.length
        )
    }
}
