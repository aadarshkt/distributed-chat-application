package com.aadarsh.rmq.message;

import com.aadarsh.rmq.ActionType;
import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Message representing a transaction.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxnMessage extends BaseRmqMessage {

    @NotEmpty
    private String txnId;
    @NotEmpty
    private String txnType;
    @NotEmpty
    private String txnAmount;

    public TxnMessage() {
        super(ActionType.TXN);
    }

    @Builder
    public TxnMessage(final String clientId, final String txnId,
            final String txnType, final String txnAmount) {
        super(ActionType.TXN, clientId);
        this.txnId = txnId;
        this.txnAmount = txnAmount;
        this.txnType = txnType;
    }

}
