/*
 * TradeUnit.h
 *
 *  Created on: Apr 8, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_TRADEUNIT_H_
#define SRC_ATS_TRADEUNIT_H_

#include <cstdint>
#include <string>
#include <mutex>

namespace ATS {

class TradeUnit {
public:
	TradeUnit();
	virtual ~TradeUnit();

	std::string		getID();
	bool			isNull();

	void 			copy(TradeUnit &tu);

	void 			setID(std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
							std::int32_t direction,std::int32_t year,std::int32_t month);
	void 			setAccount(std::string name, std::string fix_acc);
	void			setMaxPos(double sym_pos, double cur_pos);
	void 			setPos(double sym_pos, double cur_pos);
	void			setPara(double minitick,bool regular,double zero, std::int32_t underlying,
							std::string symbol,double quantity_rate, std::int32_t day);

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

	std::int64_t	_lastSTP;


    std::mutex 		_lock;
    std::unique_lock<std::mutex> _lock_;

private:
    std::string		_id;

};

} /* namespace ATS */

#endif /* SRC_ATS_TRADEUNIT_H_ */
