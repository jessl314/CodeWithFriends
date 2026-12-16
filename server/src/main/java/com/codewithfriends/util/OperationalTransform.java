package com.codewithfriends.util;

import com.codewithfriends.dto.TextOp;

/**
 * handles collisions between multiple users micro-ops
 */

public final class OperationalTransform {
    
    private OperationalTransform () {}

    /**
     * router to handle collisions between micro-operations
     * @param incoming incoming micro-operation, using indexes from before against
     * @param against micro-operation that already happened
     * @return the chosen microoperation
     */
    public static TextOp transform(TextOp incoming, TextOp against) {
        if (incoming == null || against == null) {
            return incoming;
        }
        if (incoming.getType() == null || !incoming.getType().equals(against.getType())) {
            return incoming;
        }
        if ("insert".equals(incoming.getKind()) && "insert".equals(against.getKind())) {
            return transformInsertInsert(incoming, against);
        }
        if ("insert".equals(incoming.getKind()) && "delete".equals(against.getKind())) {
            return transformInsertDelete(incoming, against);
        }
        if ("delete".equals(incoming.getKind()) && "insert".equals(against.getKind())) {
            return transformDeleteInsert(incoming, against);
        }
        if ("delete".equals(incoming.getKind()) && "delete".equals(against.getKind())) {
            return transformDeleteDelete(incoming, against);
        }
        return incoming;
    }

    /**
     * given operation A insert index, shift incoming operation B's insert index if A has already inserted at or before
     * it, insert properly after the insert index of A
     * @param incoming incoming insert index 
     * @param against micro-operation that already occurred at or before index of incoming
     * @return new insert operation at the correct index to avoid overwriting
     */
    private static TextOp transformInsertInsert(TextOp incoming, TextOp against) {
        String againstText = against.getText() != null ? against.getText() : "";
        int newIndex = incoming.getIndex();
        if (against.getIndex() <= newIndex) {
            newIndex += againstText.length();
        }
        return TextOp.insert(
            incoming.getType(),
            newIndex,
            incoming.getText(),
            incoming.getSenderId()
        );
    }

    private static TextOp transformInsertDelete(TextOp incoming, TextOp against) {
        int d = against.getIndex();
        int length = Math.max(against.getLength(), 0);
        int i = incoming.getIndex();
        // insert index before delete index
        if (i <= d) {
            return incoming;
        }
        // insert index after end of string with delete applied
        if (i >= d + length) {
            return TextOp.insert(incoming.getType(), i - length, incoming.getText(), incoming.getSenderId());
        }
        // insert index = delete index span
        return TextOp.insert(incoming.getType(), d, incoming.getText(), incoming.getSenderId());
    }
    
    private static TextOp transformDeleteInsert(TextOp incoming, TextOp against) {
        String text = against.getText() != null ? against.getText() : "";
        int i = against.getIndex();
        int tlen = text.length();
        int d = incoming.getIndex();
        int length = Math.max(incoming.getLength(), 0);
        if (i <= d) {
            return TextOp.delete(incoming.getType(), d + tlen, length, incoming.getSenderId());
        }
        if (i >= d + length) {
            return incoming;
        }
        return TextOp.delete(incoming.getType(), d, length + tlen, incoming.getSenderId());
    }
    private static TextOp transformDeleteDelete(TextOp incoming, TextOp against) {
        int a = against.getIndex();
        int againstLength = Math.max(against.getLength(), 0);
        int i = incoming.getIndex();
        int incomingLength = Math.max(incoming.getLength(), 0);
        int incomingEnd = i + incomingLength;
        int againstEnd = a + againstLength;

        if (i >= againstEnd) {
            return TextOp.delete(incoming.getType(), i - againstLength, incomingLength, incoming.getSenderId());
        }
        if (incomingEnd <= a) {
            return incoming;
        }
        if (i < a) {
            if (incomingEnd <= againstEnd) {
                return TextOp.delete(incoming.getType(), i, a - i, incoming.getSenderId());
            }
            return TextOp.delete(incoming.getType(), i, incomingLength - againstLength, incoming.getSenderId());
        }
        if (incomingEnd <= againstEnd) {
            return TextOp.delete(incoming.getType(), a, 0, incoming.getSenderId());
        }
        return TextOp.delete(incoming.getType(), a, incomingEnd - againstEnd, incoming.getSenderId());
    }
}