export type InsertOp = {
    kind: "insert";
    type: string;
    index: number;
    text: string;
    senderId: string;
    baseRevision: number;
    revision?: number; 
};

export type DeleteOp = {
    kind: "delete";
    type: string;
    index: number;
    length: number;
    senderId: string;
    baseRevision: number;
    revision?: number; 
};

export type TextOp = InsertOp | DeleteOp;

 /**
  * apply insert or delete operation to the content requested. keep tab editor in sync, runs in browser
  * @param content file content as a string
  * @param op operation object to be applied to content
  * @return updated full content
*/
export function applyOp(content: string, op: TextOp): string {
    if (op.kind === "insert") {
        return content.slice(0, op.index) + op.text + content.slice(op.index);
    }
    return content.slice(0, op.index) + content.slice(op.index + op.length);
}

/**
 * handles insert-insert collision, mirroring TextOp transformInsertInsert(TextOp incoming, TextOp against) in 
 * server\src\main\java\com\codewithfriends\util\OperationalTransform.java
 * @param incoming incoming insert operation
 * @param against exisiting insert that occupies incoming's target index
 * @return updated insert operation for incoming character
 */

export function transformInsertInsert(incoming: TextOp, against: TextOp): TextOp {
    if (incoming.type != against.type) return incoming;
    if (incoming.kind === "insert" && against.kind === "insert") {
        const newIndex = against.index <= incoming.index ? incoming.index + against.text.length : incoming.index;
        return { ...incoming, index: newIndex };
    }
    return incoming;
}

export function transformInsertDelete(incoming: TextOp, against: TextOp): TextOp {
    if (incoming.kind !== "insert") return incoming;
    if (against.kind !== "delete") return incoming;
    const d = against.index;
    const length = Math.max(against.length, 0);
    const i = incoming.index;
    if (i <= d) return incoming;
    if (i >= d + length) return { ...incoming, index: i - length };
    return { ...incoming, index: d };
}

export function transformDeleteInsert(incoming: TextOp, against: TextOp): TextOp {
    if (incoming.kind !== "delete") return incoming;
    if (against.kind !== "insert") return incoming;
    const i = against.index;
    const tlen = against.text.length;
    const d = incoming.index;
    const length = Math.max(incoming.length, 0);
    if (i <= d) return {...incoming, index: d + tlen};
    if (i >= d + length) return incoming;
    return { ...incoming, length: length + tlen };

}

export function transformDeleteDelete(incoming: TextOp, against: TextOp): TextOp {
    if (incoming.kind !== "delete") return incoming;
    if (against.kind !== "delete") return incoming;
    const a = against.index;
    const againstLength = Math.max(against.length, 0);
    const i = incoming.index;
    const incomingLength = Math.max(incoming.length, 0);
    const incomingEnd = i + incomingLength;
    const againstEnd = a + againstLength;

    if (i >= againstEnd) {
        return { ...incoming, index: i - againstLength };
    }
    if (incomingEnd <= a) {
        return incoming;
    }
    if (i < a) {
        if (incomingEnd <= againstEnd) {
            return { ...incoming, length: a - i };
        }
        return { ...incoming, length: incomingLength - againstLength };
    }
    if (incomingEnd <= againstEnd) {
        return { ...incoming, index: a, length: 0 };
    }
    return { ...incoming, index: a, length: incomingEnd - againstEnd };
}

export function transform(incoming: TextOp, against: TextOp): TextOp {
    if (incoming == null || against == null) {
        return incoming;
    }
    if (incoming.type == null || incoming.type !== against.type) {
        return incoming;
    }
    if (incoming.kind === "insert" && against.kind === "insert") {
        return transformInsertInsert(incoming, against);
    }
    if (incoming.kind === "insert" && against.kind === "delete") {
        return transformInsertDelete(incoming, against);
    }
    if (incoming.kind === "delete" && against.kind === "insert") {
        return transformDeleteInsert(incoming, against);
    }
    if (incoming.kind === "delete" && against.kind === "delete") {
        return transformDeleteDelete(incoming, against);
    }
    return incoming;
}