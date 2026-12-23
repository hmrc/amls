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
import play.api.Logging
import play.mvc.Http.{HeaderNames, MimeTypes}
import uk.gov.hmrc.http.HttpResponse
import utils.HttpResponseHelper

import java.time.Instant
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.UUID

trait HipConnector extends HttpResponseHelper with Logging {

  private[connectors] val appConfig: ApplicationConfig

  private[connectors] val baseUrl: String = appConfig.hipUrl
  private[connectors] val requestUrl      = "anti-money-laundering/subscription"
  private[connectors] val fullUrl: String = s"$baseUrl/$requestUrl"

  protected def hipHeaders: Seq[(String, String)] =
    Seq(
      HeaderNames.ACCEPT      -> MimeTypes.JSON,
      "correlationid"         -> UUID.randomUUID().toString,
      "X-Originating-System"  -> "MDTP",
      "X-Receipt-Date"        -> DateTimeFormatter.ISO_INSTANT.format(Instant.now().truncatedTo(ChronoUnit.SECONDS)),
      "X-Transmitting-System" -> "HIP",
      "Authorization"         -> s"Basic ${appConfig.hipAuthorizationToken}"
    )

  // TODO AD - Consider moving to a trait above this as it's replicated in HipConnector and DESConnector
  // $COVERAGE-OFF$
  def logHttpResponse(prefix: String, response: HttpResponse, success: Boolean): Unit = {
    val details =
      s"status: ${response.status}, CorrelationId: ${response.header("CorrelationId").getOrElse("")}, body: ${response.body}"
    if (success) {
      logger.info(
        s"$prefix - DES response received - status: ${response.status}, CorrelationId: ${response.header("CorrelationId").getOrElse("")}"
      )
    } else logger.warn(s"$prefix - Non-OK status or invalid JSON from DES - $details")
  }

  def logHttpStatusException(prefix: String, status: Int, e: Throwable): Unit =
    logger.warn(s"$prefix - HttpStatusException from DES response - status: $status", e)

  def logUnexpectedException(prefix: String, e: Throwable): Unit =
    logger.warn(s"$prefix - Unexpected exception calling DES, returning 500", e)
  // $COVERAGE-ON$

}
