/*
 * tradeunitinfo.cpp
 *
 *  Created on: Apr 19, 2020
 *      Author: JX
 */

#include "TradeUnitInfo.h"

namespace ATS {

TradeUnitInfo::TradeUnitInfo() :
		_regular{true},
		_zero{0},
		_quantity_rate{1},
		_Day{0}
{
}

void
TradeUnitInfo::set(std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
				std::int32_t direction,std::int32_t year,std::int32_t month,
				std::string name, std::string fix_acc, double maxsym_pos, double maxcur_pos,
				double sym_pos, double cur_pos, double minitick,std::int32_t underlying,
				std::string symbol)
{
	_StrategyID = strategyid;
	_SymbolID = symbolid;
	_AccountID = accountid;
	_Direction = direction;
	_Year = year;
	_Month = month;
	_Account_name = name;
	_fix_acc = fix_acc;
	_max_sym_pos = maxsym_pos;
	_max_cur_pos = maxcur_pos;
	_sym_pos = sym_pos;
	_cur_pos = cur_pos;
	_minitick = minitick;
	_underlying_type = underlying;
	_symbol = symbol;

}
void
TradeUnitInfo::	setOpt(bool regular,double zero, double quantity_rate, std::int32_t day)
{
	_regular = regular;
	_zero = zero;
	_quantity_rate = quantity_rate;
	_Day = day;

}

} /* namespace ATS */
