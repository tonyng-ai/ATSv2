/*
 * Order.cpp
 *
 *  Created on: Apr 18, 2020
 *      Author: JX
 */

#include "Order.h"

namespace ATS {

Order::Order() :
	_orderID{0},
	_underlyingType{0}
{
}

Order::~Order() {
}

std::string
Order::getID()
{
	if (_id.length()>0)
		return _id;
	_id = std::to_string(_orderID)+"."+std::to_string(_underlyingType);
	return _id;
}

bool
Order::isNull() {
	return (_orderID==0 && _underlyingType==0);
}

void
Order::newOrder(std::int64_t id, std::int32_t underlying, double quantity, double price, double auxprice,
				std::string currency, std::int32_t buysell, std::int32_t type, std::string exchange,
				std::int32_t pcflag, std::int64_t pckey,double range, std::int64_t basetime,
				std::int32_t expiretime,std::int32_t futureday, std::string fixacc)
{
	_orderID = id;
	_underlyingType = underlying;
	_quantity = quantity;
	_price = price;
	_auxprice = auxprice;
	_currency = currency;
	_buysell = buysell;
	_orderType = type;
	_exchangeName = exchange;
	_pcFlag = pcflag;
	_parentChildKey = pckey;
	_range = range;
	_baseTime = basetime;
	_expireTime = expiretime;
	_futureDay = futureday;
	_fix_acc = fixacc;
}

void
Order::copy(Order &ord)
{
	_orderID = ord._orderID;
	_underlyingType = ord._underlyingType;
	_quantity = ord._quantity;
	_price = ord._price;
	_auxprice = ord._auxprice;
	_currency = ord._currency;
	_buysell = ord._buysell;
	_orderType = ord._orderType;
	_exchangeName = ord._exchangeName;
	_pcFlag = ord._pcFlag;
	_parentChildKey = ord._parentChildKey;
	_range = ord._range;
	_baseTime = ord._baseTime;
	_expireTime = ord._expireTime;
	_futureDay = ord._futureDay;
	_avgprice = ord._avgprice ;
	_cumquantity = ord._cumquantity ;
	_status = ord._status ;
	_fix_acc = ord._fix_acc;

}

} /* namespace ATS */
