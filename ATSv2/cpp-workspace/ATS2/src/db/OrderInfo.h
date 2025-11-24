/*
 * OrderInfo.h
 *
 *  Created on: Apr 21, 2020
 *      Author: JX
 */

#ifndef SRC_DB_ORDERINFO_H_
#define SRC_DB_ORDERINFO_H_

#include <cstdint>
#include <string>

namespace ATS {

class OrderInfo {
public:
	OrderInfo();

	std::int64_t		_orderID;			// backend order ID
	std::int32_t		_underlyingType;

	bool isNull();
	void 	setTU(std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
					std::int32_t direction,std::int32_t year,std::int32_t month);
	void set(std::int64_t id, std::int32_t underlying, double quantity, double price, double auxprice,
				std::string currency, std::int32_t buysell, std::int32_t type, std::string exchange,
				std::int32_t pcflag, std::int64_t pckey,double range, std::int64_t basetime,
				std::int32_t expiretime,std::int32_t futureday, double avgprice, double cumquantity,
				std::int32_t status);
	void setExt(std::string account);

	std::int64_t	_StrategyID;
	std::int64_t  	_SymbolID;
	std::int32_t	_AccountID;

	std::int32_t 	_Year;
	std::int32_t 	_Month;
	std::int32_t 	_Day;
	std::int32_t	_Direction;

	// Order info
	double				_quantity;
	double				_price;
	double				_auxprice;

	std::string			_currency;
	std::int32_t		_buysell;
	std::int32_t		_orderType;
	std::string			_exchangeName;

	std::int32_t		_futureDay;

	// Order control
	std::int32_t		_pcFlag;
	std::int64_t		_parentChildKey;
	double				_range;
	std::int64_t		_baseTime;
	std::int32_t		_expireTime;

	double 				_avgprice;
	double				_cumquantity;

	std::int32_t		_status;

	std::string			_account;	// tag 1, 440

};

} /* namespace ATS */

#endif /* SRC_DB_ORDERINFO_H_ */
