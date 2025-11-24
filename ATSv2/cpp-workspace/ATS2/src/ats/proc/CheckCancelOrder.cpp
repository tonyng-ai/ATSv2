/*
 * CheckCancelOrder.cpp
 *
 *  Created on: Oct 21, 2020
 *      Author: Jx
 */

#include "CheckCancelOrder.h"
#include "Cmd.h"
#include "../../Const.h"


namespace ATS {

CheckCancelOrder::CheckCancelOrder() {
	_cmd_ = (void *)this;
	_id_ = CHECK_CANCEL_ORDER;
}

} /* namespace ATS */
