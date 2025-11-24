/*
 * CheckCancelOrder.h
 *
 *  Created on: Oct 21, 2020
 *      Author: Jx
 */

#ifndef SRC_ATS_PROC_CHECKCANCELORDER_H_
#define SRC_ATS_PROC_CHECKCANCELORDER_H_

#include "Cmd.h"

namespace ATS {

class CheckCancelOrder: public Cmd {
public:
	CheckCancelOrder();

	std::int32_t	_underlyingtype;
	std::int64_t	_order_id;
};

} /* namespace ATS */

#endif /* SRC_ATS_PROC_CHECKCANCELORDER_H_ */
