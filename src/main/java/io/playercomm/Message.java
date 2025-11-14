package io.playercomm;

import java.io.Serializable;

/**
 * Immutable value object for messages exchanged between players.

 * Fields:
 * - seq: the sender-assigned sequence number for this send operation.
 * - payload: the text body of the message.

 */
public class Message implements Serializable {

    private final long seq;

    private final String payload;

    public Message(long seq, String payload) {
        this.seq = seq;
        this.payload = payload;
    }

    public long getSeq() {
        return seq;
    }

    public String getPayload() {
        return payload;
    }


    @Override
    public String toString() {
        return "Message{" +
                "seq=" + seq +
                ", payload='" + payload + '\'' +
                '}';
    }
}
