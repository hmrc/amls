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

import audit.DeregisterSubscriptionEvent
import config.ApplicationConfig
import connectors.CrudConnector
import exceptions.HttpStatusException
import metrics.{API10, Metrics}
import models.des.{DeregisterSubscriptionRequest, DeregisterSubscriptionResponse}
import models.hip.HipDeregisterSubscriptionResponse
import play.api.http.Status.{INTERNAL_SERVER_ERROR, OK}
import play.api.libs.json.{JsSuccess, Json}
import play.api.libs.ws.JsonBodyWritables.writeableOf_JsValue
import uk.gov.hmrc.http.{HeaderCarrier, HttpResponse, StringContextOps}
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.play.audit.http.connector.AuditConnector
import uk.gov.hmrc.play.audit.model.Audit
import utils.{ApiRetryHelper, AuditHelper}

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class HipDeregisterSubscriptionConnector @Inject() (
  val ac: AuditConnector,
  val httpClientV2: HttpClientV2,
  val appConfig: ApplicationConfig,
  val metrics: Metrics,
  apiRetryHelper: ApiRetryHelper
) extends CrudConnector[DeregisterSubscriptionRequest, DeregisterSubscriptionResponse](apiRetryHelper)
    with HipConnector {

  override def interact(
    amlsRegistrationNumber: String,
    requestBody: Option[DeregisterSubscriptionRequest]
  )(implicit
    ec: ExecutionContext,
    hc: HeaderCarrier
  ): Future[DeregisterSubscriptionResponse] = {

    val body       = requestBody.getOrElse(throw new IllegalStateException(s"empty option DeregisterSubscriptionRequest"))
    val prefix     = "[HipDeregisterSubscriptionConnector][interact]"
    val bodyParser = JsonParsed[HipDeregisterSubscriptionResponse] // <- note Hip related type
    val timer      = metrics.timer(API10)
    logger.debug(s"$prefix - Request body: ${Json.toJson(requestBody)}")

    val audit: Audit = new Audit(AuditHelper.appName, ac)

    val url = s"$fullUrl/deregistration/$amlsRegistrationNumber"
    httpClientV2
      .post(url"$url")
      .setHeader(hipHeaders: _*)
      .withBody(Json.toJson(body))
      .execute[HttpResponse]
      .map { response =>
        timer.stop()
        logHttpResponse(prefix, response, success = true)
        response
      }
      .flatMap {
        case r @ status(OK) & bodyParser(JsSuccess(json: HipDeregisterSubscriptionResponse, _)) =>
          metrics.success(API10)
          audit.sendDataEvent(DeregisterSubscriptionEvent(amlsRegistrationNumber, body, json.success))
          logHttpResponse(prefix, r, success = true)
          Future.successful(json.success)
        case r @ status(s)                                                                      =>
          metrics.failed(API10)
          logHttpResponse(prefix, r, success = false)
          Future.failed(HttpStatusException(s, Option(r.body)))
      }
      .recoverWith {
        case e: HttpStatusException =>
          logHttpStatusException(prefix, e.status, e)
          Future.failed(e)
        case e                      =>
          timer.stop()
          metrics.failed(API10)
          logUnexpectedException(prefix, e)
          Future.failed(HttpStatusException(INTERNAL_SERVER_ERROR, Some(e.getMessage)))
      }
  }
}
