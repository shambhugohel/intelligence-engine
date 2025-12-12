package com.sam.tests

import com.sam.core.model.events.TransactionEvent
import com.sam.core.model.events.UserSignupEvent
import com.sam.service.EventEnrichmentService
import scala.Option
import spock.lang.Specification

import java.time.Instant

class IntegrationSpec extends Specification {

    def "should enrich signup event based on config (PASSING)"() {
        given:
        def service = new EventEnrichmentService()
        long ts = Instant.now().toEpochMilli()
        // freemail.com -> 0.8 test@freemail.com -> 0.8
        // HighRiskLand -> 0.9
        // Avg = (0.8 + 0.9) / 2 = 0.85
        def event = new UserSignupEvent(
                "id1",
                "Sam",
                "test@freemail.com",
                "HighRiskLand",
                ts,
                Option.empty()
        )

        when:
        def result = service.enrich(event)

        then:
        result.enrichment().isDefined()
        // freemail.com (0.5) + HighRiskLand (0.9) = 1.4 / 2 = 0.7
        Math.abs(result.enrichment().get().signupRiskScore() - 0.7d) < 0.0001d
    }

    def "should enrich transaction event with currency conversion (PASSING)"() {
        given:
        def service = new EventEnrichmentService()
        long ts = Instant.now().toEpochMilli()
        // 10000 cents (100.00 EUR) -> rate 1.1 -> 11000 cents (110.00 USD)
        // Pass UNWRAPPED primitives for Value Classes (Scala 3 erasure)
        // TransactionId(String), AmountCents(Long), ..., UserId(String)
        def event = new TransactionEvent(
                "tx1",
                10000L,
                "EUR",
                "Uber", // Should map to Transport
                "CC",
                "u1",
                ts,
                Option.empty()
        )

        when:
        def result = service.enrich(event)

        then:
        result.enrichment().isDefined()
        // amountInUsdCents should be 11000
        result.enrichment().get().amountInUsdCents().get() == 11000L
        // Verify Merchant Category
        result.enrichment().get().merchantCategory().get() == "Transport"
        // Verify Risk Score logic: 11000 <= 100000 -> 0.3
        Math.abs(result.enrichment().get().transactionRiskScore().get() - 0.3d) < 0.0001d
    }


}
