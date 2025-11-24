/*
 * CancelOrder.cpp
 *
 *  Created on: May 11, 2020
 *      Author: JX
 */

#include "CancelOrder.h"
#include "../../Const.h"

namespace ATS {

CancelOrder::CancelOrder() {
	_cmd_ = (void *)this;
	_id_ = Cancel_ORder;

}

} /* namespace ATS */
