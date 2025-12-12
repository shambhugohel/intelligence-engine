package com.sam.core.model.enrichment

final case class DeviceReadingEnrichment(
                                          normalizedValue: Option[Double],
                                          deviceStatus: Option[String]
                                        )
