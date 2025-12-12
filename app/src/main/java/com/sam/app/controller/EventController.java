package com.sam.app.controller;

import com.sam.app.dto.DeviceRequest;
import com.sam.app.dto.SignupRequest;
import com.sam.app.dto.TransactionRequest;
import com.sam.app.service.EventOrchestrator;
import com.sam.core.model.events.DeviceReadingEvent;
import com.sam.core.model.events.TransactionEvent;
import com.sam.core.model.events.UserSignupEvent;
import java.time.Instant;
import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/events")
public class EventController {

  private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(
      EventController.class);
  private final EventOrchestrator orchestrator;

  public EventController(EventOrchestrator orchestrator) {
    this.orchestrator = orchestrator;
  }

  @PostMapping("/signup")
  public List<String> handleSignup(@RequestBody SignupRequest request) {
    LOGGER.info("🚀 [ENTRY] handleSignup");
    try {
      UserSignupEvent event = new UserSignupEvent(
          request.signupId(),
          request.name(),
          request.email(),
          request.country(),
          Instant.now().getEpochSecond(),
          scala.Option.empty());
      List<String> result = orchestrator.processSignup(event);
      LOGGER.info("✅ [EXIT] handleSignup");
      return result;
    } catch (Exception e) {
      LOGGER.error("❌ [ERROR] handleSignup", e);
      throw e;
    }
  }

  @PostMapping("/transaction")
  public List<String> handleTransaction(@RequestBody TransactionRequest request) {
    LOGGER.info("🚀 [ENTRY] handleTransaction");
    try {
      TransactionEvent event = new TransactionEvent(
          request.transactionId(),
          request.amount().longValue(),
          request.currency(),
          request.merchant(),
          request.paymentMethod(),
          request.userId(),
          Instant.now().getEpochSecond(),
          scala.Option.empty());
      List<String> result = orchestrator.processTransaction(event);
      LOGGER.info("✅ [EXIT] handleTransaction");
      return result;
    } catch (Exception e) {
      LOGGER.error("❌ [ERROR] handleTransaction", e);
      throw e;
    }
  }

  @PostMapping("/device")
  public List<String> handleDevice(@RequestBody DeviceRequest request) {
    LOGGER.info("🚀 [ENTRY] handleDevice");
    try {
      DeviceReadingEvent event = new DeviceReadingEvent(
          request.deviceId(),
          request.readingType(),
          request.numericValue(),
          Instant.now().getEpochSecond(),
          scala.Option.empty());
      List<String> result = orchestrator.processDeviceReading(event);
      LOGGER.info("✅ [EXIT] handleDevice");
      return result;
    } catch (Exception e) {
      LOGGER.error("❌ [ERROR] handleDevice", e);
      throw e;
    }
  }

}
