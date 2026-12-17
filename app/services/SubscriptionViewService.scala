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

package services

import config.ApplicationConfig
import connectors.ViewSubscriptionsConnector
import connectors.des.ViewSubscriptionDESConnector
import connectors.hip.ViewHipConnector
import models.des.SubscriptionView
import uk.gov.hmrc.http.HeaderCarrier
import utils.ApiRetryHelper

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class SubscriptionViewService @Inject() (
  private[services] val viewSubscriptionDesConnector: ViewSubscriptionDESConnector,
  private[services] val viewHipConnector: ViewHipConnector,
  private[services] val config: ApplicationConfig
) {

  private[services] lazy val connector: ViewSubscriptionsConnector =
    if (config.hipSubscriptions) viewHipConnector else viewSubscriptionDesConnector

  def view(
    amlsRegistrationNumber: String
  )(implicit ec: ExecutionContext, hc: HeaderCarrier, apiRetryHelper: ApiRetryHelper): Future[SubscriptionView] =
    connector.view(amlsRegistrationNumber)

}
