/*
 * ErrorInfo.h
 *
 *  Created on: Jun 21, 2020
 *      Author: Jx
 */

#ifndef SRC_DB_ERRORINFO_H_
#define SRC_DB_ERRORINFO_H_
#include <cstdint>
#include <string>

namespace ATS {

class ErrorInfo {
public:
	ErrorInfo();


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

	std::string			 _orderStatus;		// fix tag 39

	// Order info
	double				_quantity;			// fix tag 38
	double				_price;				// fix tag 44
	double				_auxprice;			// fix tag 99

	double				_execquantity;		// fix tag 32
	double				_execprice;			// fix tag 31

	double 				_avgprice;			// fix tag 6
	double				_cumquantity;		// fix tag 14

	std::string			_serverOrderID;		// fix tag 37
	std::string			_execID;			// fix tag 17
	std::string			_text;				// fix tag 58
};

} /* namespace ATS */

#endif /* SRC_DB_ERRORINFO_H_ */
