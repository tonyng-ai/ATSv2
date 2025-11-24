/*
 * Order.h
 *
 *  Created on: Apr 18, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_ORDER_H_
#define SRC_ATS_ORDER_H_

#include <cstdint>
#include <string>

#include "../Const.h"

namespace ATS {

class Order {
public:
	Order();
	virtual ~Order();

	std::string getID();
	bool isNull();
	void copy(Order &ord);
	void newOrder(std::int64_t id, std::int32_t underlying, double quantity, double price, double auxprice,
					std::string currency, std::int32_t buysell, std::int32_t type, std::string exchange,
					std::int32_t pcflag, std::int64_t pckey,double range, std::int64_t basetime,
					std::int32_t expiretime,std::int32_t futureday, std::string fixacc);

	std::int64_t		_orderID;			// backend order ID
	std::int32_t		_underlyingType;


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

	std::string			_fix_acc;

private:
	std::string		_id;

};

} /* namespace ATS */

#endif /* SRC_ATS_ORDER_H_ */
