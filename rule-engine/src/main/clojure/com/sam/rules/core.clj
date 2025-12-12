(ns com.sam.rules.core
  (:import [com.sam.core.model.events
            UserSignupEvent
            TransactionEvent
            DeviceReadingEvent]
           [org.slf4j LoggerFactory]))

(def logger (LoggerFactory/getLogger "com.sam.rules.core"))

(defn opt->val [opt]
  (when (and opt (.isDefined opt))
    (.get opt)))

(defn check-signup-rules [^UserSignupEvent event]
  (.info logger "🚀 [ENTRY] check-signup-rules")
  (let [enr        (opt->val (.enrichment event))
        ;; signupRiskScore is Double, not Option
        risk-score (or (some-> enr (.signupRiskScore)) 0.0)
        ts-ms      (.tsEpochMillis event)
        hour       (mod (quot ts-ms 3600000) 24)
        result     (cond-> []
                     (> risk-score 0.7) (conj "HighRiskSignup")
                     (even? hour)       (conj "SuspiciousHour"))]
    (.info logger "✅ [EXIT] check-signup-rules")
    result))

(defn check-transaction-rules [^TransactionEvent event]
  (.info logger "🚀 [ENTRY] check-transaction-rules")
  (let [enr          (opt->val (.enrichment event))
        ;; amountInUsdCents is Option[Long]
        amount-cents (or (some-> enr .amountInUsdCents opt->val) 0)
        ;; transactionRiskScore is Option[Double]
        risk-score   (or (some-> enr .transactionRiskScore opt->val) 0.0)
        ;; merchantCategory is Option[String]
        category     (or (some-> enr .merchantCategory opt->val) "Unknown")
        result       (cond-> []
                       (> amount-cents 10000)   (conj "HighValueTransaction")
                       (> risk-score 0.5)       (conj "RiskyTransaction"))]
    (.info logger "✅ [EXIT] check-transaction-rules")
    result))

(defn check-device-rules [^DeviceReadingEvent event]
  (.info logger "🚀 [ENTRY] check-device-rules")
  (let [enr    (opt->val (.enrichment event))
        ;; normalizedValue is Option[Double]
        val    (or (some-> enr .normalizedValue opt->val) 0.0)
        ;; deviceStatus is Option[String]
        status (or (some-> enr .deviceStatus opt->val) "Unknown")
        result (cond-> []
                 (= status "Critical") (conj "DeviceCriticalStatus")
                 (> val 90.0)          (conj "HighReadingAnomaly"))]
    (.info logger "✅ [EXIT] check-device-rules")
    result))

(defn evaluate-rules [event]
  (.info logger "🚀 [ENTRY] evaluate-rules")
  (let [result (cond
                 (instance? UserSignupEvent event)    (check-signup-rules event)
                 (instance? TransactionEvent event)   (check-transaction-rules event)
                 (instance? DeviceReadingEvent event) (check-device-rules event)
                 :else                                [])]
    (.info logger "✅ [EXIT] evaluate-rules")
    result))
