/*
 * ATSV1Trigger.h
 *
 *  Created on: May 8, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_PROC_ATSV1TRIGGER_H_
#define SRC_ATS_PROC_ATSV1TRIGGER_H_

#include "Cmd.h"
#include <cstdint>
#include <string>

namespace ATS {

class ATSV1Trigger: public ATS::Cmd {
public:
	ATSV1Trigger();
	virtual ~ATSV1Trigger();

	std::int32_t	_triggerID;
	std::string		_trigger_str;

	std::string NEW_ORDER_TRIGGER;
	std::string MODIFY_ORDER_TRIGGER;
	std::string CANCEL_ORDER_TRIGGER;
	std::string SET_ORDER_TRIGGER;
	std::string SHUTDOWN_ATS;
	std::string RELOAD_POSITION_ATS;

	std::string FUTURE = "FUT";
	std::string STOCK = "STK";
	std::string FOREX = "CASH";

};
}
#endif /* SRC_ATS_PROC_ATSV1TRIGGER_H_ */
