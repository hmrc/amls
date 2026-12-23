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

package connectors

import uk.gov.hmrc.http.HeaderCarrier
import utils.ApiRetryHelper

import scala.concurrent.{ExecutionContext, Future}

abstract class CrudConnector[Req, Res](apiRetryHelper: ApiRetryHelper) {

  def connect(
    amlsRegistrationNumber: String,
    requestBody: Option[Req] = None
  )(implicit
    ec: ExecutionContext,
    hc: HeaderCarrier
  ): Future[Res] =
    apiRetryHelper.doWithBackoff[Res](() => interact(amlsRegistrationNumber, requestBody))

  def interact(
    amlsRegistrationNumber: String,
    requestBody: Option[Req]
  )(implicit
    ec: ExecutionContext,
    hc: HeaderCarrier
  ): Future[Res]

}
