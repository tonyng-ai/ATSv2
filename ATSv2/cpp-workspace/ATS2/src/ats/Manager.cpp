/*
 * Manager.cpp
 *
 *  Created on: Apr 22, 2020
 *      Author: JX
 */
#ifdef _WIN32
#define _CRT_SECURE_NO_WARNINGS
#include <Windows.h>
#endif
#include "../server/cppinterface.h"
#include "Manager.h"
#include "proc/Cmd.h"
#include "proc/CheckNewOrder.h"
#include "proc/CheckChangeOrder.h"
#include "proc/CheckCancelOrder.h"
#include "proc/ATSV1Trigger.h"
#include "../Logger.h"
#include "../db/OrderInfo.h"
#include "proc/NewOrder.h"
#include "proc/ChangeOrder.h"
#include "proc/CancelOrder.h"
#include "../db/ErrorInfo.h"
#include "../db/WarningInfo.h"

extern ATS::Logger	* _log_;
extern	ATS::util::IClient * _atsL1_;
extern std::int32_t _atsID_;
extern std::int32_t _SysID_;	// be-id

namespace ATS {

Manager::Manager() :
	_task_queue{},
	_null_order{},
	_null_tradeunit{},
	_order_map{},
	_tu_map{}
{

}

void
Manager::postTask(Cmd * task)
{
	_task_queue.pushTask(task);
}

bool
Manager::processTask()
{
	Cmd * task = _task_queue.popTask();
	if (task->isNull())
		return false;
	// process the task here
printf("process task id: %d\n",task->_id_);
	switch (task->_id_) {
	case New_ORder:
	{
		try {
			processNewOrder(task);
		} catch (...) { /* */ }

		delete task;
	}
		break;
	case Change_ORder:
	{
		try {
			processChangeOrder(task);
		} catch (...) { /* */ }

		delete task;
	}
		break;
	case Cancel_ORder:
	{
		try {
			processCancelOrder(task);
		} catch (...) { /* */ }

		delete task;
	}
		break;
	case CHECK_NEW_ORDER:
	{
		try {
			processCheckNewOrder(task);
		} catch (...) { /* */ }

		delete task;
	}
		break;
	case CHECK_CHANGE_ORDER:
	{
		try {
			processCheckChangeOrder(task);
		} catch (...) { /* */ }

		delete task;
	}
		break;
	case CHECK_CANCEL_ORDER:
	{
		try {
			processCheckCancelOrder(task);
		} catch (...) { /* */ }

		delete task;
	}
		break;
	case ATSv1_TRIGGER:
	{
		try {
			processATSV1Trigger(task);
		} catch (...) {  }

		delete task;
	}
		break;
	}


	return true;
}

void
Manager::add_mod_Order(ATS::Order &ord)
{
	try {
		// if order exists, change order
		_order_map.at(ord.getID()).copy(ord);
	} catch (...) {
		// add new order
		_order_map[ord.getID()] = ord;
    }

}
void
Manager::add_mod_TradeUnit(ATS::TradeUnit *tu)
{
	try {
		// if tu exists, change it
		_tu_map.at(tu->getID())->copy(*tu);
	} catch (...) {
		// add new tu
		_tu_map[tu->getID()] = tu;
    }

}

void
Manager::processATSL1MSG(ATS::util::Msg * msg) // TODO
{
	switch (msg->getMsgType()) {
	case Z_Sys_Status:
	    {
		ATS::util::SysStatusMsg *ss = (ATS::util::SysStatusMsg *)msg;
		try {
			if (ss->_sys_build/1000 != SYS_API_VER) {
				char buf[1024];
				sprintf(buf,"STOP! System API version mismatch! %d <> %d",ss->_sys_build/1000,SYS_API_VER);
				_log_->error(buf);
	    	}
			if (ss->_memoryUsedM+ss->_memoryAvaM==0) {
				_dbm.handleSystemStatus(ss->_sysID,ss->_report_intv,(ss->_status==10?1:0),ss->_tu_queue_size,0,0,0);
			}
			else {
				_dbm.handleSystemStatus(ss->_sysID,ss->_report_intv,(ss->_status==10?1:0),ss->_tu_queue_size,
							(std::int32_t)ss->_memoryUsedM,(std::int32_t)(ss->_memoryUsedM*100/(ss->_memoryUsedM+ss->_memoryAvaM)),
							(std::int32_t)ss->_fix_status);
			}
		} catch (...) { /* */ }
		delete ss;
	    }
	break;
	case Z_SYS_Order:
	    {
		ATS::util::OrderStatusMsg *ss = (ATS::util::OrderStatusMsg *)msg;
		try {
			TradeUnit tu{};
			tu.setID(ss->_strategyID,ss->_symbolID,ss->_accountID,ss->_direction,ss->_futureYear,ss->_futureMonth);
			try {
				_tu_map.at(tu.getID())->isNull();
				Order ord{};
				ord._orderID = ss->_orderID;
				ord._underlyingType = ss->_underlyingType;
				TradeUnit *t = _tu_map.at(tu.getID());

				char buf[1024];
				sprintf(buf,"Process order update message: %s %s level %d status %d",tu.getID().c_str(),
						ord.getID().c_str(),ss->_reportLevel,ss->_status);
				_log_->info(buf);
				// process order update message
				if (ss->_reportLevel>0) {
					// values changed
					// we noly need update value here, problem will be reported by sys_waring message
					_tu_map[tu.getID()]->_sym_pos = ss->_sPosition;
					_tu_map[tu.getID()]->_cur_pos = ss->_cPosition;
					try {
						_order_map.at(ord.getID()).isNull();	// test order exist or not

						_order_map[ord.getID()]._quantity = ss->_quantity;
						_order_map[ord.getID()]._price = ss->_price;
						_order_map[ord.getID()]._auxprice = ss->_auxprice;
						_order_map[ord.getID()]._avgprice = ss->_avgprice;
						_order_map[ord.getID()]._cumquantity = ss->_cumquantity;
						_dbm.updateOrder(ss->_underlyingType,ss->_orderID,ss->_quantity,ss->_price,
								ss->_auxprice,ss->_avgprice,ss->_cumquantity);

						if (ss->_reportLevel>1) {
							// order execution (recording only, position already calculated at layer 1)
							_dbm.updateOrderExec(ss->_underlyingType,ss->_orderID,ss->_strategyID,
									ss->_symbolID,ss->_accountID,ss->_direction,ss->_futureYear,ss->_futureMonth,
									ss->_execquantity,ss->_execprice,ss->_serverOrderID,ss->_execID,
									ss->_sPosition,ss->_cPosition);
						}

					} catch (...) {
						sprintf(buf,"(OrderErrorMsg) order does not exist: %s. Ignored!",tu.getID().c_str());
						_log_->error(buf);
				    }

				}

				if (ss->_status!=ord._status) {
					// status change
					_dbm.updateOrderStatus(ss->_underlyingType,ss->_orderID,ss->_status);
				}
				if (ss->_lastSTP!=t->_lastSTP) {
					// lastSTP changed
					_dbm.updateLastSTP(ss->_underlyingType,ss->_orderID,ss->_strategyID,
							ss->_symbolID,ss->_accountID,ss->_direction,ss->_futureYear,ss->_futureMonth,ss->_lastSTP);
				}

			} catch (...) {
				char buf[1024];
				sprintf(buf,"(OrderErrorMsg) Trade unit does not exist: %s. Ignored!",tu.getID().c_str());
				_log_->error(buf);
		    }
		} catch (...) { /* */ }
		delete ss;
	    }
	break;
	case Z_SYS_Error:
	    {
		ATS::util::OrderErrorMsg *ss = (ATS::util::OrderErrorMsg *)msg;
		try {
				TradeUnit tu{};
				tu.setID(ss->_strategyID,ss->_symbolID,ss->_accountID,ss->_direction,ss->_futureYear,ss->_futureMonth);
				try {
					_tu_map.at(tu.getID())->isNull();
				} catch (...) {
					char buf[1024];
					sprintf(buf,"(OrderErrorMsg) Trade unit does not exist: %s. Ignored!",tu.getID().c_str());
					_log_->error(buf);
			    }
				Order ord{};
				ord._orderID = ss->_orderID;
				ord._underlyingType = ss->_underlyingType;

				switch (ss->_errorCode) {
				case Order_Error:
					// happens when order not found in atslayer1 order table
					// process order error message
					ErrorInfo einfo;
					einfo._atsID = ss->_atsID;
					einfo._symbolID = ss->_symbolID;
					einfo._strategyID = ss->_strategyID;
					einfo._accountID = ss->_accountID;
					einfo._direction = ss->_direction;
					einfo._futureYear = ss->_futureYear;
					einfo._futureMonth = ss->_futureMonth;
					einfo._orderID = ss->_orderID;
					einfo._underlyingType = ss->_underlyingType;
					einfo._orderStatus = ss->_orderStatus;
					einfo._quantity = ss->_quantity;
					einfo._price = ss->_price;
					einfo._auxprice = ss->_auxprice;
					einfo._execquantity = ss->_execquantity;
					einfo._execprice = ss->_execprice;
					einfo._avgprice = ss->_avgprice;
					einfo._cumquantity = ss->_cumquantity;
					einfo._serverOrderID = ss->_serverOrderID;
					einfo._execID = ss->_execID;
					einfo._text = ss->_text;
					_dbm.handleOrderError(einfo);
					break;
				}

		} catch (...) { /* */ }
		delete ss;
	    }
	break;
	case Z_SYS_Warning:
	    {
		ATS::util::SysWarningMsg *ss = (ATS::util::SysWarningMsg *)msg;
		try {
			TradeUnit tu{};
			Order ord{};
			tu.setID(ss->_strategyID,ss->_symbolID,ss->_accountID,ss->_direction,ss->_futureYear,ss->_futureMonth);
			if (tu.getID().compare(Sys_TU_ID)!=0) {
				try {
					_tu_map.at(tu.getID())->isNull();
				} catch (...) {
					char buf[1024];
					sprintf(buf,"(Z_SYS_Warning) Trade unit does not exist: %s. Ignored!",tu.getID().c_str());
					_log_->error(buf);
			    }
				ord._orderID = ss->_orderID;
				ord._underlyingType = ss->_underlyingType;
			}

			WarningInfo winfo;
			winfo._atsID = ss->_atsID;
			winfo._symbolID = ss->_symbolID;
			winfo._strategyID = ss->_strategyID;
			winfo._accountID = ss->_accountID;
			winfo._direction = ss->_direction;
			winfo._futureYear = ss->_futureYear;
			winfo._futureMonth = ss->_futureMonth;
			winfo._orderID = ss->_orderID;
			winfo._underlyingType = ss->_underlyingType;
			winfo._text = ss->_text;
			winfo._quantity = ss->_quantity;
			winfo._sPosition = ss->_sPosition;
			winfo._cPosition = ss->_cPosition;

			switch (ss->_errorCode) {		// TODO
			case Sys_MaxPos_error:
				_dbm.handleMaxPosition(winfo);
				break;
			case Sys_Order_Error:
				_dbm.handleBadOrder(winfo);
				break;
			case Sys_Quantity_Mis:
				_dbm.handleOrderMismatch(winfo);
				break;
			case Sys_Pos_error:
				_dbm.handleNePosition(winfo);
				break;
			case Sys_General:
				_dbm.handleGeneralError(winfo);
				break;
			}

		} catch (...) { /* */ }
		delete ss;
	    }
	break;
	default:
		// unknown message
		delete msg;
	}

}

void
Manager::processNewOrder(Cmd * task)
{
	OrderInfo oi = ((ATS::NewOrder *)task)->_orderInfo;
	Order ord{};
	ord.newOrder(oi._orderID,oi._underlyingType,oi._quantity,oi._price,oi._auxprice,oi._currency,
			oi._buysell,oi._orderType,oi._exchangeName,oi._pcFlag,oi._parentChildKey,oi._range,
			oi._baseTime,oi._expireTime,oi._futureDay,oi._account);
	TradeUnit tu{};
	tu.setID(oi._StrategyID,oi._SymbolID,oi._AccountID,oi._Direction,oi._Year,oi._Month);
	try {
		_tu_map.at(tu.getID())->isNull();
	} catch (...) {
		char buf[1024];
		sprintf(buf,"(new order) Trade unit does not exist for order: %s. Ignored!",ord.getID().c_str());
		_log_->error(buf);
		return;
    }
	try {
		_order_map.at(ord.getID()).isNull();
		// order exist already
		char buf[1024];
		sprintf(buf,"(new order) Order already exist: %s. Ignored!",ord.getID().c_str());
		_log_->error(buf);
		return;
	} catch (...) {
		// add new order in order map
		_order_map[ord.getID()] = ord;
    }
	// send order to layer 1
	_atsL1_->newOrder(_SysID_,tu._SymbolID,tu._StrategyID,tu._AccountID,tu._Direction,tu._Year,tu._Month,
			ord._orderID,ord._underlyingType,ord._quantity,ord._price,ord._auxprice,ord._currency,
			ord._buysell,ord._orderType,ord._exchangeName,ord._futureDay,ord._pcFlag,ord._parentChildKey,
			ord._range,ord._baseTime,ord._expireTime,ord._fix_acc,oi._customize);
	ord._status = PROCESSING;
	_dbm.updateOrderStatus(ord._underlyingType,ord._orderID,ord._status);
}
void
Manager::processChangeOrder(Cmd * task)
{
	OrderInfo oi = ((ATS::NewOrder *)task)->_orderInfo;
	Order ord{};
	ord._orderID = oi._orderID;
	ord._underlyingType = oi._underlyingType;
	TradeUnit tu{};
	tu.setID(oi._StrategyID,oi._SymbolID,oi._AccountID,oi._Direction,oi._Year,oi._Month);
	try {
		_tu_map.at(tu.getID())->isNull();
	} catch (...) {
		char buf[1024];
		sprintf(buf,"(change order) Trade unit does not exist for order: %s. Ignored!",ord.getID().c_str());
		_log_->error(buf);
		return;
    }
	try {
		_order_map.at(ord.getID()).isNull();
		// we do not change order in following cases
		std::int32_t ostatus = _order_map[ord.getID()]._status;
		if (ostatus==PENDINGMODIFY) {
			// try again later

			// TODO change order) Order pending modify: retry

			char buf[1024];
			sprintf(buf,"(change order) Order pending modify: %s status %d. retry!",ord.getID().c_str(),ostatus);
			_log_->info(buf);
			return;
		}
		if (ostatus>=PARTIALEXECUTED and ostatus<=CANCELLED) {
			char buf[1024];
			sprintf(buf,"(change order) Order completed: %s status %d. Ignored!",ord.getID().c_str(),ostatus);
			_log_->error(buf);
			return;
		}
		_order_map[ord.getID()]._quantity = oi._quantity;
		_order_map[ord.getID()]._price = oi._price;
		_order_map[ord.getID()]._auxprice = oi._auxprice;
		_order_map[ord.getID()]._expireTime= oi._expireTime;
	} catch (...) {
		// order does not exist
		char buf[1024];
		sprintf(buf,"(change order) Order not exist: %s. Ignored!",ord.getID().c_str());
		_log_->error(buf);
		return;
    }
	// send order to layer 1
	_atsL1_->modifyOrder(_SysID_,tu._SymbolID,tu._StrategyID,tu._AccountID,tu._Direction,tu._Year,tu._Month,
			ord._orderID,ord._underlyingType,ord._quantity,ord._price,ord._auxprice,ord._expireTime,ord._fix_acc,oi._customize);

	ord._status = PENDINGMODIFY;
	_dbm.updateOrderStatus(ord._underlyingType,ord._orderID,ord._status);
}
void
Manager::processCancelOrder(Cmd * task)
{
	OrderInfo oi = ((ATS::NewOrder *)task)->_orderInfo;
	Order ord{};
	ord._orderID = oi._orderID;
	ord._underlyingType = oi._underlyingType;
	TradeUnit tu{};
	tu.setID(oi._StrategyID,oi._SymbolID,oi._AccountID,oi._Direction,oi._Year,oi._Month);
	try {
		_tu_map.at(tu.getID())->isNull();
	} catch (...) {
		char buf[1024];
		sprintf(buf,"(cancel order) Trade unit does not exist for order: %s. Ignored!",ord.getID().c_str());
		_log_->error(buf);
		return;
    }
	try {
		_order_map.at(ord.getID()).isNull();
		// we do not cancel order in following cases
		std::int32_t ostatus = _order_map[ord.getID()]._status;
		if (ostatus>=PENDINGCANCEL and ostatus<=CANCELLED) {
			char buf[1024];
			sprintf(buf,"(change order) Order completed: %s status %d. Ignored!",ord.getID().c_str(),ostatus);
			_log_->error(buf);
			return;
		}
	} catch (...) {
		// order does not exist
		char buf[1024];
		sprintf(buf,"(cancel order) Order not exist: %s. Ignored!",ord.getID().c_str());
		_log_->error(buf);
		return;
    }
	// send order to layer 1
	_atsL1_->cancelOrder(_SysID_,tu._SymbolID,tu._StrategyID,tu._AccountID,tu._Direction,tu._Year,tu._Month,
			ord._orderID,ord._underlyingType,ord._fix_acc,oi._customize);

	ord._status = PENDINGCANCEL;
	_dbm.updateOrderStatus(ord._underlyingType,ord._orderID,ord._status);
}


//----------------------------- trigger handler ---------------------------------
void
Manager::processCheckNewOrder(Cmd * task)
{
	ATS::CheckNewOrder * check = (ATS::CheckNewOrder *)task;
	std::vector<OrderInfo>  newOrders = _dbm.queryNewOrder(_atsID_,check->_underlyingtype );
	size_t i;
	for (i=0;i<newOrders.size();i++) {
		ATS::NewOrder * order = new ATS::NewOrder();
		order->_orderInfo = newOrders[i];
		postTask((ATS::Cmd *)order);
	}
}
void
Manager::processCheckChangeOrder(Cmd * task)
{
	ATS::CheckChangeOrder * check = (ATS::CheckChangeOrder *)task;
	std::vector<OrderInfo>  newOrders = _dbm.queryChangeOrder(_atsID_,check->_underlyingtype ,check->_order_id);
	size_t i;
	for (i=0;i<newOrders.size();i++) {
		ATS::ChangeOrder * order = new ATS::ChangeOrder();
		order->_orderInfo = newOrders[i];
		postTask((ATS::Cmd *)order);
	}
}
void
Manager::processCheckCancelOrder(Cmd * task)
{
	ATS::CheckCancelOrder * check = (ATS::CheckCancelOrder *)task;
	std::vector<OrderInfo>  newOrders = _dbm.queryCancelOrder(_atsID_,check->_underlyingtype ,check->_order_id );
	size_t i;
	for (i=0;i<newOrders.size();i++) {
		ATS::CancelOrder * order = new ATS::CancelOrder();
		order->_orderInfo = newOrders[i];
		postTask((ATS::Cmd *)order);
	}
}
//----------------------------- trigger handler ---------------------------------

// ------------------- interface to allow dbmanager to operate on orders -----------------
void
Manager::newOrder(std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
		std::int64_t orderID, std::int32_t underlyingType, double quantity,
		double price, double auxprice, std::string currency, std::int32_t buysell,
		std::int32_t orderType, std::string exchangeName, std::int32_t futureDay,
		std::int32_t pcFlag, std::int64_t parentChildKey, double range,
		std::int64_t baseTime, std::int32_t	 expireTime, std::string fixacc,
		std::unordered_map<std::string, std::string> _customize)
{

	ATS::NewOrder * order = new ATS::NewOrder();
	OrderInfo newOrder;
	newOrder.setTU(strategyID,symbolID,accountID,direction,futureYear,futureMonth);
	newOrder.set(orderID,underlyingType,quantity,price,auxprice,currency,buysell,
			orderType,exchangeName,pcFlag,parentChildKey,range,baseTime,expireTime,futureDay,0,0,INIT);
	newOrder.setExt(fixacc);
	newOrder._customize = _customize;
	order->_orderInfo = newOrder;
	postTask((ATS::Cmd *)order);
}
void
Manager::modifyOrder(std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
		std::int64_t orderID, std::int32_t underlyingType, double quantity,
		double price, double auxprice, std::int32_t	expireTime, std::string fixacc,
		std::unordered_map<std::string, std::string> _customize)
{
	ATS::ChangeOrder * order = new ATS::ChangeOrder();
	OrderInfo changeOrder;
	changeOrder.setTU(strategyID,symbolID,accountID,direction,futureYear,futureMonth);
	changeOrder.set(orderID,underlyingType,quantity,price,auxprice,"NA",0,0,"NA",0,0,0,0,expireTime,0,0,0,INIT);
	changeOrder.setExt(fixacc);
	changeOrder._customize = _customize;
	order->_orderInfo = changeOrder;
	postTask((ATS::Cmd *)order);
}
void
Manager::cancelOrder(std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
		std::int64_t orderID, std::int32_t underlyingType, std::string fixacc,
		std::unordered_map<std::string, std::string> _customize)
{
	ATS::CancelOrder * order = new ATS::CancelOrder();
	OrderInfo cancelOrder;
	cancelOrder.setTU(strategyID,symbolID,accountID,direction,futureYear,futureMonth);
	cancelOrder.set(orderID,underlyingType,0,0,0,"NA",0,0,"NA",0,0,0,0,0,0,0,0,INIT);
	cancelOrder.setExt(fixacc);
	cancelOrder._customize = _customize;
	order->_orderInfo = cancelOrder;
	postTask((ATS::Cmd *)order);
}
// ------------------- innterface to allow dbmanager to operate on orders -----------------


void
Manager::processATSV1Trigger(Cmd * task)
{
//	char buf[1024];
	ATS::ATSV1Trigger * trigger = (ATS::ATSV1Trigger *)task;
//	sprintf(buf,"=%s=  %d\n",trigger->_trigger_str.c_str(),trigger->_trigger_str.find(trigger->NEW_ORDER_TRIGGER));
//	_log_->info(buf);
	if (trigger->_trigger_str.find(trigger->NEW_ORDER_TRIGGER)==0) {
		std::string underlying = trigger->_trigger_str.substr(trigger->NEW_ORDER_TRIGGER.length()+1); // STK CASH FUT
		ATS::CheckNewOrder * check = new ATS::CheckNewOrder();
		if (underlying.compare(trigger->STOCK)==0) {
			check->_underlyingtype = STK;
    		postTask((ATS::Cmd *)check);
		}
		else if (underlying.compare(trigger->FUTURE)==0) {
			check->_underlyingtype = FUT;
    		postTask((ATS::Cmd *)check);
		}
		else if (underlying.compare(trigger->FOREX)==0) {
			check->_underlyingtype = FX;
    		postTask((ATS::Cmd *)check);
		}
		else delete check;
	}
	else if (trigger->_trigger_str.find(trigger->MODIFY_ORDER_TRIGGER)==0) {
		std::string str = trigger->_trigger_str.substr(trigger->MODIFY_ORDER_TRIGGER.length()+1); // STK/CASH/FUT orderID
		std::string underlying = str.substr(0,3); // STK CASH FUT
		std::string orderid = str.substr(4);
		ATS::CheckChangeOrder * check = new ATS::CheckChangeOrder();
		if (underlying.compare(trigger->STOCK)==0) {
			check->_underlyingtype = STK;
			check->_order_id = std::stoll(orderid);
			postTask((ATS::Cmd *)check);
		}
		else if (underlying.compare(trigger->FUTURE)==0) {
			check->_underlyingtype = FUT;
			check->_order_id = std::stoll(orderid);
			postTask((ATS::Cmd *)check);
		}
		else if (underlying.compare(trigger->FOREX)==0) {
			check->_underlyingtype = FX;
			check->_order_id = std::stoll(orderid);
			postTask((ATS::Cmd *)check);
		}
		else delete check;
	}
	else if (trigger->_trigger_str.find(trigger->CANCEL_ORDER_TRIGGER)==0) {
		std::string str = trigger->_trigger_str.substr(trigger->CANCEL_ORDER_TRIGGER.length()+1); // STK/CASH/FUT orderID
		std::string underlying = str.substr(0,3); // STK CASH FUT
		std::string orderid = str.substr(4);
		ATS::CheckCancelOrder * check = new ATS::CheckCancelOrder();
		if (underlying.compare(trigger->STOCK)==0) {
			check->_underlyingtype = STK;
			check->_order_id = std::stoll(orderid);
			postTask((ATS::Cmd *)check);
		}
		else if (underlying.compare(trigger->FUTURE)==0) {
			check->_underlyingtype = FUT;
			check->_order_id = std::stoll(orderid);
			postTask((ATS::Cmd *)check);
		}
		else if (underlying.compare(trigger->FOREX)==0) {
			check->_underlyingtype = FX;
			check->_order_id = std::stoll(orderid);
			postTask((ATS::Cmd *)check);
		}
		else delete check;
	}
	else if (trigger->_trigger_str.find(trigger->SET_ORDER_TRIGGER)==0) {
		std::string str = trigger->_trigger_str.substr(trigger->SET_ORDER_TRIGGER.length()+1); // orderID and status
	}
	else if (trigger->_trigger_str.find(trigger->SHUTDOWN_ATS)==0) {

	}
	else if (trigger->_trigger_str.find(trigger->RELOAD_POSITION_ATS)==0) {
		// STK/CASH/FUT accountDBID symbolID [year month]
		std::string str = trigger->_trigger_str.substr(trigger->RELOAD_POSITION_ATS.length()+1);
	}
}


} /* namespace ATS */
