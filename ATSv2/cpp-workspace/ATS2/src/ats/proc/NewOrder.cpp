/*
 * NewOrder.cpp
 *
 *  Created on: May 11, 2020
 *      Author: JX
 */

#include "NewOrder.h"
#include "../../Const.h"

namespace ATS {

NewOrder::NewOrder() {
	_cmd_ = (void *)this;
	_id_ = New_ORder;
}

} /* namespace ATS */
