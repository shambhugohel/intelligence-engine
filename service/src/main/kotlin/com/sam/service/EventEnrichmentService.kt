package com.sam.service

import com.sam.core.model.enrichment.DeviceReadingEnrichment
import com.sam.core.model.enrichment.TransactionEnrichment
import com.sam.core.model.enrichment.UserSignupEnrichment
import com.sam.core.model.events.DeviceReadingEvent
import com.sam.core.model.events.TransactionEvent
import com.sam.core.model.events.UserSignupEvent
import com.typesafe.config.ConfigFactory
import org.slf4j.LoggerFactory
import scala.Option
import scala.Some
import kotlin.math.absoluteValue
import kotlin.math.roundToLong

class EventEnrichmentService {

    private val logger = LoggerFactory.getLogger(EventEnrichmentService::class.java)
    private val config = ConfigFactory.load()

    /**
     * Enrich a user signup event with a risk score.
     */
    fun enrich(event: UserSignupEvent): UserSignupEvent {
        logger.info("🚀 [ENTRY] enrich(UserSignupEvent)")
        val email = event.email()
        val country = event.countryCode()

        val domainsConfig = config.getConfig("risk.domains")
        val countriesConfig = config.getConfig("risk.countries")

        // 1. Domain Risk
        var domainRisk = 0.05
        for (entry in domainsConfig.entrySet()) {
            val domainKey = entry.key
            // Handle HOCON unquoting if needed, though usually key is clean string
            if (email.endsWith(domainKey.replace("\"", ""))) {
                domainRisk = domainsConfig.getDouble(entry.key)
                break
            }
        }

        // 2. Country Risk
        val countryRisk = if (countriesConfig.hasPath(country)) {
            countriesConfig.getDouble(country)
        } else {
            0.1
        }

        // 3. Average
        val riskScore = (domainRisk + countryRisk) / 2.0

        val enrichment = UserSignupEnrichment(riskScore)
        val opt: Option<UserSignupEnrichment> = Some.apply(enrichment)

        val result = UserSignupEvent(
            event.signupId(),
            event.name(),
            event.email(),
            event.countryCode(),
            event.tsEpochMillis(),
            opt
        )
        logger.info("✅ [EXIT] enrich(UserSignupEvent)")
        return result
    }

    /**
     * Enrich a transaction event.
     */
    fun enrich(event: TransactionEvent): TransactionEvent {
        logger.info("🚀 [ENTRY] enrich(TransactionEvent)")
        val currency = event.currency()
        // Event uses 'amountCents' (Long/ValueClass)
        // Scala Value Class 'AmountCents' usually erases to 'long' in JVM signatures for case class fields
        // We cast to Long to be sure, assuming erasure.
        val cents = event.amountCents()

        // 1. Normalize Amount
        val absCents = cents.absoluteValue

        // 2. Currency Conversion
        val ratesConfig = config.getConfig("currency.rates")
        val rate = if (ratesConfig.hasPath(currency)) {
            ratesConfig.getDouble(currency)
        } else {
            1.0
        }

        // 3. Convert to USD Cents
        // cents is Long, rate is Double -> Long
        // Input is already cents, so just scale by rate.
        val amountInUsdCents = (absCents * rate).roundToLong()

        // 4. Merchant Category Lookup
        val merchant = event.merchant()
        val merchantConfig = config.getConfig("merchant.categories")
        val merchantCategory = if (merchantConfig.hasPath(merchant)) {
            merchantConfig.getString(merchant)
        } else {
            "General"
        }

        // 5. Risk Score Heuristic (Config Driven)
        // Check thresholds: amountInUsdCents vs configured limits
        val riskConfig = config.getConfig("transaction.risk.thresholds")
        var riskScore = riskConfig.getDouble("default")

        // Iterate sorted keys (numerical thresholds)
        // Since HOCON keys are strings, we need to parse them.
        // Simplified approach: explicit checks or sorted logic.
        // Let's iterate and find the first threshold that amount fits into.
        // Note: entrySet order isn't guaranteed sorted by numeric value.
        // Optimized for this specific structure:
        val thresholdKeys = riskConfig.entrySet()
            .map { it.key }
            .filter { it != "default" }
            .map { it.toLong() }
            .sorted()

        for (threshold in thresholdKeys) {
            if (amountInUsdCents <= threshold) {
                // If amount is within this threshold, use its score
                riskScore = riskConfig.getDouble(threshold.toString())
                break
            }
        }

        // 6. Create Scala Options
        val optAmount = Some.apply(amountInUsdCents) as Option<Object>
        val optCategory = Some.apply(merchantCategory) as Option<Object>
        val optScore = Some.apply(riskScore) as Option<Object>

        val enrichment = TransactionEnrichment(
            optAmount as Option<Any>,
            optCategory as Option<String>,
            optScore as Option<Any>
        )
        val opt = Some.apply(enrichment) as Option<TransactionEnrichment>

        // Using constructor
        val result = TransactionEvent(
            event.transactionId(),
            event.amountCents(), // Pass original AmountCents (erased long)
            event.currency(),
            event.merchant(),
            event.paymentMethod(),
            event.userId(),
            event.tsEpochMillis(),
            opt
        )
        logger.info("✅ [EXIT] enrich(TransactionEvent)")
        return result
    }

    /**
     * Enrich a device reading event.
     */
    fun enrich(event: DeviceReadingEvent): DeviceReadingEvent {
        logger.info("🚀 [ENTRY] enrich(DeviceReadingEvent)")
        val value = event.numericValue()

        // 1. Clamp Value
        val min = config.getDouble("device.min")
        val max = config.getDouble("device.max")
        var normalized = value
        if (normalized < min) normalized = min
        if (normalized > max) normalized = max

        // 2. Determine Status
        val thresholds = config.getConfig("device.thresholds")
        val critical = thresholds.getDouble("critical")
        val warning = thresholds.getDouble("warning")

        val status = when {
            normalized >= critical -> "Critical"
            normalized >= warning -> "Warning"
            else -> "Normal"
        }

        val optVal = Some.apply(normalized) as Option<Object>
        val optStatus = Some.apply(status) as Option<String>

        val enrichment = DeviceReadingEnrichment(
            optVal as Option<Any>,
            optStatus
        )
        val opt: Option<DeviceReadingEnrichment> = Some.apply(enrichment)

        val result = DeviceReadingEvent(
            event.deviceId(),
            event.readingType(),
            event.numericValue(),
            event.tsEpochMillis(),
            opt
        )
        logger.info("✅ [EXIT] enrich(DeviceReadingEvent)")
        return result
    }
}
