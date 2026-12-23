/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package connectors.hip

import config.ApplicationConfig
import connectors.CrudConnector
import models.des.{DeregisterSubscriptionRequest, DeregisterSubscriptionResponse}
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.http.client.HttpClientV2
import utils.ApiRetryHelper

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class HipDeregisterSubscriptionConnector @Inject() (
  http: HttpClientV2,
  val appConfig: ApplicationConfig,
  apiRetryHelper: ApiRetryHelper
) extends CrudConnector[DeregisterSubscriptionRequest, DeregisterSubscriptionResponse](apiRetryHelper)
    with HipConnector {

  override def interact(
    amlsRegistrationNumber: String,
    requestBody: Option[DeregisterSubscriptionRequest]
  )(implicit
    ec: ExecutionContext,
    hc: HeaderCarrier
  ): Future[DeregisterSubscriptionResponse] = ???

}
