/*
 * NewOrder.h
 *
 *  Created on: May 11, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_PROC_NEWORDER_H_
#define SRC_ATS_PROC_NEWORDER_H_

#include "Cmd.h"
#include "../../db/OrderInfo.h"

namespace ATS {

class NewOrder: public Cmd {
public:
	NewOrder();

	OrderInfo _orderInfo;
};

} /* namespace ATS */

#endif /* SRC_ATS_PROC_NEWORDER_H_ */
