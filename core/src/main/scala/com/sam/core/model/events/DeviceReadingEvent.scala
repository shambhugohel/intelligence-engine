package com.sam.core.model.events

import com.sam.core.model.enrichment.DeviceReadingEnrichment
import com.sam.core.model.primitives.DeviceId

final case class DeviceReadingEvent(
                                     deviceId: DeviceId,
                                     readingType: String,
                                     numericValue: Double,
                                     tsEpochMillis: Long,
                                     enrichment: Option[DeviceReadingEnrichment] = None
                                   ) extends Event
