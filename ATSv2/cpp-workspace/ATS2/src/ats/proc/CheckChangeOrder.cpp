/*
 * CheckChangeOrder.cpp
 *
 *  Created on: Oct 21, 2020
 *      Author: Jx
 */

#include "CheckChangeOrder.h"
#include "Cmd.h"
#include "../../Const.h"

namespace ATS {

CheckChangeOrder::CheckChangeOrder() {
	_cmd_ = (void *)this;
	_id_ = CHECK_CHANGE_ORDER;
}

} /* namespace ATS */
