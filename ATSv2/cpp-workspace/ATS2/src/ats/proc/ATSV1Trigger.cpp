/*
 * ATSV1Trigger.cpp
 *
 *  Created on: May 8, 2020
 *      Author: JX
 */

#include "ATSV1Trigger.h"
#include "../../Const.h"

namespace ATS {

ATSV1Trigger::ATSV1Trigger() :
		NEW_ORDER_TRIGGER{"New Order for ATS:"},
		MODIFY_ORDER_TRIGGER{"Modify Order:"},
		CANCEL_ORDER_TRIGGER{"Cancel Order:"},
		SET_ORDER_TRIGGER{"Set Order:"},
		SHUTDOWN_ATS{"Shutdown ATS:"},
		RELOAD_POSITION_ATS{"Reload POS ATS:"},
		FUTURE{"FUT"},
		STOCK{"STK"},
		FOREX{"CASH"}
{
	_cmd_ = (void *)this;
	_id_ = ATSv1_TRIGGER;

}

ATSV1Trigger::~ATSV1Trigger() {
}

}
