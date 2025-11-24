/*
 * TradeUnit.cpp
 *
 *  Created on: Apr 8, 2020
 *      Author: JX
 */

#include "TradeUnit.h"

namespace ATS {

TradeUnit::TradeUnit() :
	_lastSTP{0},
	_lock{},
	_lock_{_lock,std::defer_lock},
	_id{""}
{

}

TradeUnit::~TradeUnit() {
}

std::string
TradeUnit::getID()
{
	if (_id.length()>0)
		return _id;
	_id = std::to_string(_StrategyID)+"."+std::to_string(_SymbolID)+"."+
			std::to_string(_AccountID)+"."+std::to_string(_Direction+1+4*(_Year*16+_Month));
	return _id;
}

bool
TradeUnit::isNull()
{
	return (_StrategyID==0 && _SymbolID==0 && _AccountID==0);
}

void
TradeUnit::copy(TradeUnit &tu)
{
	_StrategyID = tu._StrategyID;
	_SymbolID = tu._SymbolID;
	_AccountID = tu._AccountID;
	_Direction = tu._Direction;
	_Year = tu._Year;
	_Month = tu._Month;
	_Account_name = tu._Account_name;
	_fix_acc = tu._fix_acc;
	_max_sym_pos = tu._max_sym_pos;
	_max_cur_pos = tu._max_cur_pos;
	_sym_pos = tu._sym_pos;
	_cur_pos = tu._cur_pos;
	_minitick = tu._minitick;
	_regular = tu._regular;
	_zero = tu._zero;
	_underlying_type = tu._underlying_type;
	_symbol = tu._symbol;
	_quantity_rate = tu._quantity_rate;
	_Day = tu._Day;
	_lastSTP = tu._lastSTP;
}

void
TradeUnit::setID(std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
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
TradeUnit::setAccount(std::string name, std::string fix_acc)
{
	_Account_name = name;
	_fix_acc = fix_acc;
}
void
TradeUnit::setMaxPos(double sym_pos, double cur_pos)
{
	_max_sym_pos = sym_pos;
	_max_cur_pos = cur_pos;
}
void
TradeUnit::setPos(double sym_pos, double cur_pos)
{
	_sym_pos = sym_pos;
	_cur_pos = cur_pos;
}
void
TradeUnit::setPara(double minitick,bool regular,double zero, std::int32_t underlying,
						std::string symbol,double quantity_rate, std::int32_t day)
{
	_minitick = minitick;
	_regular = regular;
	_zero = zero;
	_underlying_type = underlying;
	_symbol = symbol;
	_quantity_rate = quantity_rate;
	_Day = day;
}

} /* namespace ATS */
