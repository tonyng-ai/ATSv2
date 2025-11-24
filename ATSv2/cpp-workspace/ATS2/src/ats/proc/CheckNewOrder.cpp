/*
 * CheckNewOrder.cpp
 *
 *  Created on: Apr 27, 2020
 *      Author: JX
 */

#include "CheckNewOrder.h"
#include "../../Const.h"

namespace ATS {

CheckNewOrder::CheckNewOrder() {
	_cmd_ = (void *)this;
	_id_ = CHECK_NEW_ORDER;
}

} /* namespace ATS */
