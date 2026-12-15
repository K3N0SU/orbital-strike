package dev.k3n0su.customorbital;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CommandArgsTest {

    @Test
    void prefixMatchingIsCaseInsensitiveAndKeepsOrder() {
        List<String> ids = List.of("nuke", "stab", "sonic_boom", "sculk_bloom", "skull_halo");
        assertEquals(List.of("sonic_boom", "sculk_bloom", "skull_halo"), CommandArgs.prefixed(ids, "S").subList(1, 4));
        assertEquals(List.of("sculk_bloom"), CommandArgs.prefixed(ids, "SC"));
        assertEquals(ids, CommandArgs.prefixed(ids, ""));
        assertEquals(List.of(), CommandArgs.prefixed(ids, "x"));
    }

    @Test
    void parsesPlainCoordinates() {
        assertArrayEquals(new double[]{10.5, 64, -200}, CommandArgs.parseCoordinates("10.5", "64", "-200"));
    }

    @Test
    void rejectsGarbageNonFiniteAndOutOfWorldValues() {
        assertNull(CommandArgs.parseCoordinates("ten", "64", "0"));
        assertNull(CommandArgs.parseCoordinates("NaN", "64", "0"));
        assertNull(CommandArgs.parseCoordinates("0", "Infinity", "0"));
        assertNull(CommandArgs.parseCoordinates("30000000", "64", "0"));
        assertNull(CommandArgs.parseCoordinates("0", "64", "-30000000"));
        assertNull(CommandArgs.parseCoordinates("0", "100000", "0"));
    }
}
