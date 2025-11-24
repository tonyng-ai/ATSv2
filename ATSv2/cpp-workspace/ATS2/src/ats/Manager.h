/*
 * Manager.h
 *
 *  Created on: Apr 22, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_MANAGER_H_
#define SRC_ATS_MANAGER_H_

#include "Order.h"
#include "../server/cppinterface.h"
#include "TradeUnit.h"
#include "proc/TaskQueue.h"
#include "../db/DBManager.h"

#include <unordered_map>

namespace ATS {

class Manager {
public:
	Manager();

	// get a task from task queue and process it, return true;
	// if no task in task queue, return false
	bool processTask();

	void postTask(Cmd * task);

	void add_mod_Order(ATS::Order &order);
	void add_mod_TradeUnit(ATS::TradeUnit *tu);

	void processATSL1MSG(ATS::util::Msg * msg);

	void processATSV1Trigger(Cmd * task);
	void processCheckNewOrder(Cmd * task);
	void processCheckChangeOrder(Cmd * task);
	void processCheckCancelOrder(Cmd * task);
	void processNewOrder(Cmd * task);
	void processChangeOrder(Cmd * task);
	void processCancelOrder(Cmd * task);

    void newOrder(std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
    		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
			std::int64_t orderID, std::int32_t underlyingType, double quantity,
			double price, double auxprice, std::string currency, std::int32_t buysell,
			std::int32_t orderType, std::string exchangeName, std::int32_t futureDay,
			std::int32_t pcFlag, std::int64_t parentChildKey, double range,
			std::int64_t baseTime, std::int32_t	 expireTime, std::string fixacc);
    void modifyOrder( std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
    		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
			std::int64_t orderID, std::int32_t underlyingType, double quantity,
			double price, double auxprice, std::int32_t	expireTime, std::string fixacc);
    void cancelOrder(std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
    		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
			std::int64_t orderID, std::int32_t underlyingType, std::string fixacc);

	DBManager _dbm;

private:
	TaskQueue	_task_queue;
	Order		_null_order;
	TradeUnit	_null_tradeunit;

	std::unordered_map<std::string, ATS::Order> 	_order_map;
	std::unordered_map<std::string, ATS::TradeUnit *> _tu_map;

};

} /* namespace ATS */

#endif /* SRC_ATS_MANAGER_H_ */
