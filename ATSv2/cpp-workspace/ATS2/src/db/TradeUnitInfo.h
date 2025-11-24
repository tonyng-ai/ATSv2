/*
 * tradeunitinfo.h
 *
 *  Created on: Apr 19, 2020
 *      Author: JX
 */

#ifndef SRC_DB_TRADEUNITINFO_H_
#define SRC_DB_TRADEUNITINFO_H_

#include <string>
#include <cstdint>


namespace ATS {

class TradeUnitInfo {
public:
	TradeUnitInfo();


	void 	set(std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
					std::int32_t direction,std::int32_t year,std::int32_t month,
					std::string name, std::string fix_acc, double maxsym_pos, double maxcur_pos,
					double sym_pos, double cur_pos, double minitick,std::int32_t underlying,
					std::string symbol);
	void			setOpt(bool regular,double zero, double quantity_rate, std::int32_t day);

	std::int64_t	_StrategyID;
	std::int64_t  	_SymbolID;
	std::int32_t	_AccountID;

	std::int32_t 	_Year;
	std::int32_t 	_Month;
	std::int32_t 	_Day;
	std::int32_t	_Direction;

	std::string 	_Account_name;	// for display propose
	std::string 	_fix_acc;		// fix tag 1

	double			_sym_pos;
	double			_cur_pos;

	double			_max_sym_pos;
	double			_max_cur_pos;

	double			_minitick;
	bool			_regular;
	double			_zero;
	std::int32_t	_underlying_type;

	std::string		_symbol;
	double			_quantity_rate;



};

} /* namespace ATS */

#endif /* SRC_DB_TRADEUNITINFO_H_ */
