package com.sam.core.model.events

object EventToMap {

  def toMap(event: Event): Map[String, Any] = event match {
    case e: UserSignupEvent =>
      Map(
        "type" -> "user-signup",
        "signupId" -> e.signupId.value,
        "name" -> e.name,
        "email" -> e.email,
        "countryCode" -> e.countryCode,
        "tsEpochMillis" -> e.tsEpochMillis
      ) ++ e.enrichment.map(en => Map("signupRiskScore" -> en.signupRiskScore)).getOrElse(Map.empty)

    case e: TransactionEvent =>
      Map(
        "type" -> "transaction",
        "transactionId" -> e.transactionId.value,
        "amountCents" -> e.amountCents,
        "currency" -> e.currency,
        "merchant" -> e.merchant,
        "paymentMethod" -> e.paymentMethod,
        "userId" -> e.userId.value,
        "tsEpochMillis" -> e.tsEpochMillis
      ) ++ e.enrichment
        .map(en => Map(
          "amountInUsdCents" -> en.amountInUsdCents,
          "merchantCategory" -> en.merchantCategory,
          "transactionRiskScore" -> en.transactionRiskScore
        )).getOrElse(Map.empty)

    case e: DeviceReadingEvent =>
      Map(
        "type" -> "device-reading",
        "deviceId" -> e.deviceId.value,
        "readingType" -> e.readingType,
        "numericValue" -> e.numericValue,
        "tsEpochMillis" -> e.tsEpochMillis
      ) ++ e.enrichment
        .map(en => Map(
          "normalizedValue" -> en.normalizedValue,
          "deviceStatus" -> en.deviceStatus
        )).getOrElse(Map.empty)
  }
}
