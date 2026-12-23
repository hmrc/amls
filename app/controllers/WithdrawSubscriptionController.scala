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

package controllers

import cats.syntax.option.*
import config.ApplicationConfig
import connectors.des.WithdrawSubscriptionDESConnector
import connectors.hip.HipWithdrawSubscriptionConnector
import domain.AmlsRegistrationNumber
import models.des.{WithdrawSubscriptionRequest, WithdrawSubscriptionResponse}
import play.api.libs.json.*
import play.api.mvc.{Action, ControllerComponents, PlayBodyParsers}
import uk.gov.hmrc.play.bootstrap.backend.controller.BackendController
import utils.{ApiRetryHelper, AuthAction, ControllerHelper}

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class WithdrawSubscriptionController @Inject() (
  desConnector: WithdrawSubscriptionDESConnector,
  hipConnector: HipWithdrawSubscriptionConnector,
  authAction: AuthAction,
  bodyParsers: PlayBodyParsers,
  config: ApplicationConfig,
  val cc: ControllerComponents
)(implicit val apiRetryHelper: ApiRetryHelper, executionContext: ExecutionContext)
    extends BackendController(cc)
    with ControllerHelper {

  private val connector =
    if (config.hipSubscriptions) hipConnector else desConnector

  def withdrawal(accountType: String, ref: String, amlsRegistrationNumber: String): Action[JsValue] =
    authAction.async(bodyParsers.json) { implicit request =>
      AmlsRegistrationNumber.fromString(amlsRegistrationNumber) match {
        case Right(amlsRegistrationNumber) =>
          Json.fromJson[WithdrawSubscriptionRequest](request.body) match {
            case JsSuccess(body, _) =>
              connector.connect(amlsRegistrationNumber.regNum, body.some) map { response =>
                Ok(Json.toJson(response))
              }
            case JsError(errors)    =>
              Future.successful(BadRequest(toError(errors)))
          }
        case Left(_)                       =>
          Future.successful {
            BadRequest(toError("Invalid amlsRegistrationNumber"))
          }
      }
    }
}
