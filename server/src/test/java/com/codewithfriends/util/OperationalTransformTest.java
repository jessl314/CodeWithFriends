package com.codewithfriends.util;

import com.codewithfriends.dto.TextOp;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class OperationalTransformTest {

    @Test
    void insertAfterEarlierInsertShiftsRight() {
        TextOp incoming = TextOp.insert("html", 5, "B", "b");
        TextOp against = TextOp.insert("html", 2, "AA", "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertEquals("insert", out.getKind());
        assertEquals(7, out.getIndex());
        assertEquals("B", out.getText());
    }

    @Test
    void insertBeforeEarlierInsertUnchanged() {
        TextOp incoming = TextOp.insert("html", 1, "B", "b");
        TextOp against = TextOp.insert("html", 4, "AA", "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertEquals(1, out.getIndex());
    }

    @Test
    void insertAfterDeleteShiftsLeft() {
        // against deleted 2 chars at 1; incoming insert was at 4
        TextOp incoming = TextOp.insert("html", 4, "X", "b");
        TextOp against = TextOp.delete("html", 1, 2, "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertEquals(2, out.getIndex());
        assertEquals("X", out.getText());
    }

    @Test
    void insertBeforeDeleteUnchanged() {
        TextOp incoming = TextOp.insert("html", 1, "X", "b");
        TextOp against = TextOp.delete("html", 3, 2, "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertEquals(1, out.getIndex());
    }

    @Test
    void insertInsideDeleteClampsToDeleteStart() {
        TextOp incoming = TextOp.insert("html", 3, "X", "b");
        TextOp against = TextOp.delete("html", 2, 4, "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertEquals(2, out.getIndex());
    }

    @Test
    void deleteAfterInsertShiftsRight() {
        TextOp incoming = TextOp.delete("html", 3, 1, "b");
        TextOp against = TextOp.insert("html", 0, "XY", "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertEquals(5, out.getIndex());
        assertEquals(1, out.getLength());
    }

    @Test
    void deleteBeforeInsertUnchanged() {
        TextOp incoming = TextOp.delete("html", 0, 2, "b");
        TextOp against = TextOp.insert("html", 5, "XY", "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertEquals(0, out.getIndex());
        assertEquals(2, out.getLength());
    }

    @Test
    void deleteGrowsWhenInsertLandsInside() {
        TextOp incoming = TextOp.delete("html", 1, 4, "b");
        TextOp against = TextOp.insert("html", 3, "ZZ", "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertEquals(1, out.getIndex());
        assertEquals(6, out.getLength());
    }

    @Test
    void twoDeletesOfSameLetterBecomeNoOp() {
        TextOp incoming = TextOp.delete("html", 1, 1, "b");
        TextOp against = TextOp.delete("html", 1, 1, "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertEquals(1, out.getIndex());
        assertEquals(0, out.getLength());
    }

    @Test
    void overlappingDeletesTrimIncoming() {
        // against deleted [2, 6); incoming wanted [0, 5)
        TextOp incoming = TextOp.delete("html", 0, 5, "b");
        TextOp against = TextOp.delete("html", 2, 4, "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertEquals(0, out.getIndex());
        assertEquals(2, out.getLength());
    }

    @Test
    void differentFilesDoNotTransform() {
        TextOp incoming = TextOp.insert("html", 5, "B", "b");
        TextOp against = TextOp.insert("css", 0, "AA", "a");
        TextOp out = OperationalTransform.transform(incoming, against);
        assertSame(incoming, out);
    }
}