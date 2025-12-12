package com.sam.app.service;

import clojure.java.api.Clojure;
import clojure.lang.IFn;
import com.sam.core.model.events.DeviceReadingEvent;
import com.sam.core.model.events.TransactionEvent;
import com.sam.core.model.events.UserSignupEvent;
import com.sam.service.EventEnrichmentService;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EventOrchestrator {

  private static final Logger LOGGER = LoggerFactory.getLogger(EventOrchestrator.class);

  private final EventEnrichmentService enrichmentService;
  private final IFn evaluateRules;

  public EventOrchestrator() {
    this.enrichmentService = new EventEnrichmentService();
    // Initialize Clojure engine
    IFn require = Clojure.var("clojure.core", "require");
    require.invoke(Clojure.read("com.sam.rules.core"));
    this.evaluateRules = Clojure.var("com.sam.rules.core", "evaluate-rules");
  }

  public List<String> processSignup(UserSignupEvent event) {
    LOGGER.info("🚀 [ENTRY] processSignup");
    try {
      UserSignupEvent enriched = enrichmentService.enrich(event);
      List<String> result = (List<String>) evaluateRules.invoke(enriched);
      LOGGER.info("✅ [EXIT] processSignup");
      return new ArrayList<>(result);
    } catch (Exception e) {
      LOGGER.error("❌ [ERROR] processSignup", e);
      throw e;
    }
  }

  public List<String> processTransaction(TransactionEvent event) {
    LOGGER.info("🚀 [ENTRY] processTransaction");
    try {
      TransactionEvent enriched = enrichmentService.enrich(event);
      List<String> result = (List<String>) evaluateRules.invoke(enriched);
      LOGGER.info("✅ [EXIT] processTransaction");
      return new ArrayList<>(result);
    } catch (Exception e) {
      LOGGER.error("❌ [ERROR] processTransaction", e);
      throw e;
    }
  }

  public List<String> processDeviceReading(DeviceReadingEvent event) {
    LOGGER.info("🚀 [ENTRY] processDeviceReading");
    try {
      DeviceReadingEvent enriched = enrichmentService.enrich(event);
      List<String> result = (List<String>) evaluateRules.invoke(enriched);
      LOGGER.info("✅ [EXIT] processDeviceReading");
      return new ArrayList<>(result);
    } catch (Exception e) {
      LOGGER.error("❌ [ERROR] processDeviceReading", e);
      throw e;
    }
  }
}
