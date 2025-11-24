/*
 * ChangeOrder.h
 *
 *  Created on: May 11, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_PROC_CHANGEORDER_H_
#define SRC_ATS_PROC_CHANGEORDER_H_

#include "Cmd.h"
#include "../../db/OrderInfo.h"

namespace ATS {

class ChangeOrder: public Cmd {
public:
	ChangeOrder();

	OrderInfo _orderInfo;
};

} /* namespace ATS */

#endif /* SRC_ATS_PROC_CHANGEORDER_H_ */
