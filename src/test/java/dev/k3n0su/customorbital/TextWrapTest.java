package dev.k3n0su.customorbital;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextWrapTest {

    @Test
    void wrapsOnWordBoundaries() {
        assertEquals(List.of("one two", "three four"), TextWrap.wrap("one two three four", 10));
    }

    @Test
    void neverExceedsWidthUnlessASingleWordDoes() {
        String text = "Layered carpet bombardment in concentric rings, capped by an expanding shockwave.";
        for (String line : TextWrap.wrap(text, 38)) {
            assertTrue(line.length() <= 38, line);
        }
        assertEquals(List.of("supercalifragilistic", "x"), TextWrap.wrap("supercalifragilistic x", 5));
    }

    @Test
    void collapsesRepeatedSpacesAndHandlesEmptyInput() {
        assertEquals(List.of("a b"), TextWrap.wrap("a   b", 10));
        assertEquals(List.of(), TextWrap.wrap("", 10));
    }
}
