/*
 * sys_const.cpp
 *
 *  Created on: Apr 17, 2020
 *      Author: JX
 */
#ifndef SYS_STATIC_H_
#define SYS_STATIC_H_

#include <cstdint>
#include <string>

namespace ATS
{
// --------- const values -----------------------------

	const std::int32_t STK{1};
	const std::int32_t FUT{2};
	const std::int32_t FX{3};

	const std::int32_t LMT{11};
	const std::int32_t STP{12};
	const std::int32_t MKT{13};

	const std::int32_t BUY{21};
	const std::int32_t SELL{22};
	const std::int32_t CLOSEBUY{23};
	const std::int32_t CLOSESELL{24};

	const std::int32_t PROCESSING{30};
	const std::int32_t SENT{31};
	const std::int32_t CONFIRMED{32};
	const std::int32_t PENDINGMODIFY{33};
	const std::int32_t PARTIALEXECUTED{34};
	const std::int32_t PENDINGCANCEL{35};
	const std::int32_t PARTIALEXECUTEDANDCANCELLED{36};
	const std::int32_t EXECUTED{37};
	const std::int32_t CANCELLED{38};
	const std::int32_t ERROR_{39};
	const std::int32_t INIT{40};
	const std::int32_t OTHER{41};

	const std::int32_t CHECK_NEW_ORDER{100001};
	const std::int32_t ATSv1_TRIGGER{100002};
	const std::int32_t New_ORder{100003};
	const std::int32_t Change_ORder{100004};
	const std::int32_t Cancel_ORder{100005};
	const std::int32_t CHECK_CHANGE_ORDER{100006};
	const std::int32_t CHECK_CANCEL_ORDER{100007};

	const std::int32_t Order_Error{50000};
	const std::int32_t Sys_Order_Error{50001};
	const std::int32_t Sys_Pos_error{50002};
	const std::int32_t Sys_Quantity_Mis{50003};
	const std::int32_t Sys_General{50005};
	const std::int32_t Sys_MaxPos_error{50006};

	const std::int32_t ATSL1_STATUS_INIT{0};
	const std::int32_t ATSL1_STATUS_READY{10};

	// used for report Non-tU/unknown-TU events
	const std::string Sys_TU_ID{"999999999.999999999.999999999.0"};

}

#endif /* SYS_STATIC_H_ */

