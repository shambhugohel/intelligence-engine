package com.sam.core.model.events

/**
 * Base trait for all event types.
 * Using Long epoch millis avoids Instant allocation overhead.
 */
trait Event {
  def tsEpochMillis: Long
}
