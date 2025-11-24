/*
 * ATSL2.cpp
 *
 *  Created on: Apr 21, 2020
 *      Author: JX
 */

#include "server/cppinterface.h"
#include "ATSL2.h"
#include "db/TradeUnitInfo.h"
#include "db/OrderInfo.h"
#include "db/fixserverinfo.h"
#include "ats/TradeUnit.h"
#include "ats/Order.h"
#include "Logger.h"

#include <vector>

extern	ATS::util::IClient * _atsL1_;
extern std::int32_t _atsID_;
extern std::int32_t _SysID_;	// be-id
extern ATS::Logger	* _log_;

namespace ATS {

ATSL2::ATSL2() :
	_reportIntv{30}
	,_dbm{}
	,_dm{}
{
	_dm._dbm = _dbm;
	_dm._dbm.atsL2manager = &_dm;
}

void
ATSL2::init_atsL1()
{
    _log_->info("========= init atsl1 -----------");
	_atsL1_->configure(_atsID_,_reportIntv,_SysID_);
    _log_->info("query tradeunit info ...");
	std::vector<TradeUnitInfo> tuinfos = _dbm.queryTradeUnit(_atsID_);
	if (!tuinfos.empty()) {
		char buf[1024];
		for (TradeUnitInfo tu : tuinfos) {
			_atsL1_->addTU(_SysID_,tu._StrategyID,tu._SymbolID,tu._AccountID,tu._Direction,
					tu._Year,tu._Month,tu._Account_name,tu._fix_acc,tu._max_sym_pos,tu._max_cur_pos,
					tu._sym_pos,tu._cur_pos,tu._minitick,tu._underlying_type,tu._symbol,tu._regular,
					tu._zero,tu._quantity_rate,tu._Day);
			// once TU created, it cannot be deleted or copied
			TradeUnit * tdu = new TradeUnit();
			tdu->setID(tu._StrategyID,tu._SymbolID,tu._AccountID,tu._Direction,tu._Year,tu._Month);
			tdu->setAccount(tu._Account_name,tu._fix_acc);
			tdu->setMaxPos(tu._max_sym_pos,tu._max_cur_pos);
			tdu->setPos(tu._sym_pos,tu._cur_pos);
			tdu->setPara(tu._minitick,tu._regular,tu._zero,tu._underlying_type,tu._symbol,tu._quantity_rate,tu._Day);
			_dm.add_mod_TradeUnit(tdu);
#ifdef _WIN32
			sprintf_s(buf,1024,"TrandUnit: strategy %ju symbol %ju account %d direction %d",tu._StrategyID,tu._SymbolID,tu._AccountID,tu._Direction);
#else
			sprintf(buf, "TrandUnit: strategy %ju symbol %ju account %d direction %d", tu._StrategyID, tu._SymbolID, tu._AccountID, tu._Direction);
#endif
			_log_->info(buf);
		}
	}
	else {
		_log_->error("cannot get tradeunit info. exiting...");
		exit(100);
	}
    _log_->info("query pending order info ...");
	std::vector<OrderInfo> pendings = _dbm.queryPendingOrder(_atsID_);
	if (!pendings.empty()) {
		char buf[1024];
		for (OrderInfo ord : pendings) {
			_atsL1_->addPendingOrder(_SysID_,ord._StrategyID,ord._SymbolID,ord._AccountID,ord._Direction,
					ord._Year,ord._Month,ord._orderID,ord._underlyingType,ord._quantity,ord._price,ord._auxprice,
					ord._currency,ord._buysell,ord._orderType,ord._exchangeName,ord._pcFlag,ord._parentChildKey,
					ord._range,ord._baseTime,ord._expireTime,ord._futureDay,ord._avgprice,ord._cumquantity,
					ord._status,ord._account);
			Order order;
			order.newOrder(ord._orderID,ord._underlyingType,ord._quantity,ord._price,ord._auxprice,
					ord._currency,ord._buysell,ord._orderType,ord._exchangeName,ord._pcFlag,ord._parentChildKey,
					ord._range,ord._baseTime,ord._expireTime,ord._futureDay,ord._account);
			order._avgprice = ord._avgprice;
			order._cumquantity = ord._cumquantity;
			order._status = ord._status;
			_dm.add_mod_Order(order);
#ifdef _WIN32
			sprintf_s(buf,1024,"Pending: strategy %ju symbol %ju account %d direction %d OrderID %ju Underlying %d",
					ord._StrategyID,ord._SymbolID,ord._AccountID,ord._Direction,ord._orderID,ord._underlyingType);
#else
			sprintf(buf, "Pending: strategy %ju symbol %ju account %d direction %d OrderID %ju Underlying %d",
					ord._StrategyID,ord._SymbolID,ord._AccountID,ord._Direction,ord._orderID,ord._underlyingType);
#endif
			_log_->info(buf);
		}
	}
	else {
	    _log_->info("no pending orders.");
	}
    _log_->info("query FIX session info ...");
	FixServerInfo fixinfo = _dbm.queryFixServerInfo(_atsID_);
	if (!fixinfo.isNull() ) {
		_atsL1_->fixSession(_SysID_,fixinfo._sessionID,fixinfo._sessionName,fixinfo._providerclass,
				fixinfo._serverIP,fixinfo._serverPort,fixinfo._BeginSstring,fixinfo._SenderCompID,
				fixinfo._TargetCompID,fixinfo._LoginName,fixinfo._LoginPWD,fixinfo._StartDay,
				fixinfo._EndDay,fixinfo._StartTime,fixinfo._EndTime,fixinfo._HeartBeat,fixinfo._AlwaysReset);
	}
	else {
		_log_->error("cannot get FIX session info. exiting...");
		exit(101);
	}
}
/*bool addPendingOrder(std::int32_t sysid, std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
		std::int32_t direction,std::int32_t year,std::int32_t month,
		std::int64_t id, std::int32_t underlying, double quantity, double price, double auxprice,
		std::string currency, std::int32_t buysell, std::int32_t type, std::string exchange,
		std::int32_t pcflag, std::int64_t pckey,double range, std::int64_t basetime,
		std::int32_t expiretime,std::int32_t futureday, double avgprice, double cumquantity,
		std::int32_t status, std::string fixacc);
*/

} /* namespace ATS */
