package com.aadarsh.rmq;

import lombok.AllArgsConstructor;

/**
 * Enum representing different types of actions/messages.
 */
@AllArgsConstructor
public enum ActionType {
    TXN(1),
    TXN_REPLY(1);

    private int qos;

    public int getQos() {
        return qos;
    }

    public final static String TXN_TEXT = "TXN";
    public final static String TXN_REPLY_TEXT = "TXN_REPLY";

}
