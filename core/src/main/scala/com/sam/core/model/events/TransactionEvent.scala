package com.sam.core.model.events

import com.sam.core.model.enrichment.TransactionEnrichment
import com.sam.core.model.primitives.{AmountCents, TransactionId, UserId}

final case class TransactionEvent(
                                   transactionId: TransactionId,
                                   amountCents: AmountCents,
                                   currency: String,
                                   merchant: String,
                                   paymentMethod: String,
                                   userId: UserId,
                                   tsEpochMillis: Long,
                                   enrichment: Option[TransactionEnrichment] = None
                                 ) extends Event
