/*
 * Copyright (C) 2024 James Richardson
 *  - Originally Copyright (C) 2007 Amin Ahmad.
 * Licenced under GPL
 */
package dev.forkhandles.ropes4k.impl

import java.io.IOException
import java.io.Writer
import java.util.Objects

/**
 * Represents a lazily-evaluated substring of another rope. For performance
 * reasons, the target rope must be a `FlatRope`.
 */
internal class SubstringRope(val rope: FlatRope, val offset: Int, override val length: Int) : AbstractRope() {

    init {
        Objects.checkFromIndexSize(offset, length, rope.length)
    }

    override val depth = rope.depth

    override fun get(index: Int): Char {
        return rope[offset + Objects.checkIndex(index, length)]
    }

    override fun iterator(start: Int): Iterator<Char> {
        if (start < 0 || start > length) throw IndexOutOfBoundsException("Rope index out of range: $start")
        return object : Iterator<Char> {
            val u: Iterator<Char> = rope.iterator(offset + start)
            var position: Int = start

            override fun hasNext(): Boolean {
                return position < length
            }

            override fun next(): Char {
                if (!hasNext()) throw NoSuchElementException()
                ++position
                return u.next()
            }
        }
    }

    override fun reverse(): InternalRope {
        return ReverseRope(this)
    }

    override fun reverseIterator(start: Int): Iterator<Char> {
        if (start < 0 || start > length) throw IndexOutOfBoundsException("Rope index out of range: $start")
        return object : Iterator<Char> {
            val u: Iterator<Char> = rope.reverseIterator(rope.length - offset - length + start)
            var position: Int = length - start

            override fun hasNext(): Boolean {
                return position > 0
            }

            override fun next(): Char {
                if (!hasNext()) throw NoSuchElementException()
                --position
                return u.next()
            }
        }
    }

    override fun subSequence(startIndex: Int, endIndex: Int): InternalRope {
        Objects.checkFromToIndex(startIndex, endIndex, length)
        if (startIndex == 0 && endIndex == length) return this
        return SubstringRope(rope, offset + startIndex, endIndex - startIndex)
    }

    override fun toString(): String {
        return rope.toString(offset, length)
    }

    @Throws(IOException::class)
    override fun write(out: Writer) {
        rope.write(out, offset, length)
    }

    @Throws(IOException::class)
    override fun write(out: Writer, offset: Int, length: Int) {
        Objects.checkFromIndexSize(offset, length, this.length)
        rope.write(out, this.offset + offset, length)
    }
}
