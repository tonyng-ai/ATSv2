/*
 * OrderInfo.cpp
 *
 *  Created on: Apr 21, 2020
 *      Author: JX
 */

#include "OrderInfo.h"

namespace ATS {

OrderInfo::OrderInfo() {
}

bool
OrderInfo::isNull() {
	return (_orderID==0 && _underlyingType==0);
}

void
OrderInfo::setTU(std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
				std::int32_t direction,std::int32_t year,std::int32_t month)
{
	_StrategyID = strategyid;
	_SymbolID = symbolid;
	_AccountID = accountid;
	_Direction = direction;
	_Year = year;
	_Month = month;
}

void
OrderInfo::set(std::int64_t id, std::int32_t underlying, double quantity, double price, double auxprice,
			std::string currency, std::int32_t buysell, std::int32_t type, std::string exchange,
			std::int32_t pcflag, std::int64_t pckey,double range, std::int64_t basetime,
			std::int32_t expiretime,std::int32_t futureday, double avgprice, double cumquantity,
			std::int32_t status)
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
	_avgprice = avgprice;
	_cumquantity = cumquantity;
	_status = status;
}

void
OrderInfo::setExt(std::string account)
{
	_account = account;
}

} /* namespace ATS */
