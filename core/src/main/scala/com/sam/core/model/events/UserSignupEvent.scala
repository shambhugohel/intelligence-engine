package com.sam.core.model.events

import com.sam.core.model.enrichment.UserSignupEnrichment
import com.sam.core.model.primitives.SignupId

final case class UserSignupEvent(
                                  signupId: SignupId,
                                  name: String,
                                  email: String,
                                  countryCode: String,
                                  tsEpochMillis: Long,
                                  enrichment: Option[UserSignupEnrichment] = None
                                ) extends Event
