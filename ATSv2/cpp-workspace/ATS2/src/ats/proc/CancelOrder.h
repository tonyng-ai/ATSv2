/*
 * CancelOrder.h
 *
 *  Created on: May 11, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_PROC_CANCELORDER_H_
#define SRC_ATS_PROC_CANCELORDER_H_

#include "Cmd.h"
#include "../../db/OrderInfo.h"

namespace ATS {

class CancelOrder: public Cmd {
public:
	CancelOrder();

	OrderInfo _orderInfo;
};

} /* namespace ATS */

#endif /* SRC_ATS_PROC_CANCELORDER_H_ */
