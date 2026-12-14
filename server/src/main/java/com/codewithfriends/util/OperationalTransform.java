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
}