/*
 * WarningInfo.h
 *
 *  Created on: Jun 21, 2020
 *      Author: Jx
 */

#ifndef SRC_DB_WARNINGINFO_H_
#define SRC_DB_WARNINGINFO_H_
#include <cstdint>
#include <string>

namespace ATS {

class WarningInfo {
public:
	WarningInfo();
	virtual ~WarningInfo();


	int32_t _atsID;

	std::int64_t		_symbolID;
	std::int64_t		_strategyID;
	std::int32_t		_accountID;
	std::int32_t		_direction;
	std::int32_t 		_futureYear;
	std::int32_t		_futureMonth;

	// Order ID
	std::int64_t		_orderID;			// backend order ID
	std::int32_t		_underlyingType;

	std::string			_text;				// fix tag 58
	double				_quantity;
	double				_sPosition;
	double 				_cPosition;
};

} /* namespace ATS */

#endif /* SRC_DB_WARNINGINFO_H_ */
