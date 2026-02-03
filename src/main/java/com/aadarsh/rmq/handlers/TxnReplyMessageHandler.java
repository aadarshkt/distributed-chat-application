package com.aadarsh.rmq.handlers;

import com.aadarsh.rmq.MessageHandler;
import com.aadarsh.rmq.message.TxnReplyMessage;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Singleton;

/**
 * Handler for Transaction Reply messages.
 * Logs the received reply.
 */
@Slf4j
@Singleton
public class TxnReplyMessageHandler implements MessageHandler<TxnReplyMessage> {
    @Override
    public void handle(TxnReplyMessage message) {
        log.info("Received Txn Reply Message for message: {}", message);
    }

    @Override
    public Class<TxnReplyMessage> getMessageType() {
        return TxnReplyMessage.class;
    }
}
