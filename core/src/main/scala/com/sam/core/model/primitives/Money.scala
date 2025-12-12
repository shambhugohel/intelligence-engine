package com.sam.core.model.primitives

/** Money related primitives grouped in one file. Useful if you prefer grouping small value classes. */
final case class AmountCents(value: Long) extends AnyVal

final case class MoneyCurrency(code: String)

object Money {
  def fromRupees(rupees: Long): AmountCents = AmountCents(rupees * 100)
}
