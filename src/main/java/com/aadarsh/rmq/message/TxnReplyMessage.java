package com.aadarsh.rmq.message;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import com.aadarsh.rmq.ActionType;

/**
 * Message representing a reply to a transaction.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor

public class TxnReplyMessage extends BaseRmqMessage {

    @NotEmpty
    private String txnId;
    @NotEmpty
    private String txnType;
    @NotEmpty
    private String txnAmount;
    private long elapsedTime;
    private boolean calledOut;

    public TxnReplyMessage() {
        super(ActionType.TXN_REPLY);
    }

    @Builder
    public TxnReplyMessage(final String clientId,
            final String txnId,
            final String txnType,
            final String txnAmount,
            final boolean calledOut) {
        super(ActionType.TXN_REPLY, clientId);
        this.calledOut = calledOut;
        this.txnId = txnId;
        this.txnType = txnType;
        this.txnAmount = txnAmount;
        this.elapsedTime = System.currentTimeMillis();

    }
}