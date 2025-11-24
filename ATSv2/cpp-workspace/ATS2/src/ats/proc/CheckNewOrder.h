/*
 * CheckNewOrder.h
 *
 *  Created on: Apr 27, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_PROC_CHECKNEWORDER_H_
#define SRC_ATS_PROC_CHECKNEWORDER_H_

#include "Cmd.h"

namespace ATS {

class CheckNewOrder: public Cmd {
public:
	CheckNewOrder();

	std::int32_t	_underlyingtype;
};

} /* namespace ATS */

#endif /* SRC_ATS_PROC_CHECKNEWORDER_H_ */
