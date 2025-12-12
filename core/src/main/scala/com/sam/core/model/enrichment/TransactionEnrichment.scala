package com.sam.core.model.enrichment

final case class TransactionEnrichment(
                                        amountInUsdCents: Option[Long],
                                        merchantCategory: Option[String],
                                        transactionRiskScore: Option[Double]
                                      )
