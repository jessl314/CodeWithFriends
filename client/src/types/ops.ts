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