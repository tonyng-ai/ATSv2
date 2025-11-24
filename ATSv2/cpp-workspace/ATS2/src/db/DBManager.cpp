/*
 * DBManager.cpp
 *
 *  Created on: Apr 21, 2020
 *      Author: JX
 */
#ifdef _WIN32
#define _CRT_SECURE_NO_WARNINGS
#include <Windows.h>
#endif

#include "DBManager.h"

#include <string>
#include <cstdint>
#include "../Const.h"
#include "ErrorInfo.h"
#include "WarningInfo.h"

#include "../ats/manager.h"
#include "../Logger.h"
#include "ats1/ATSTOMapping.h"
extern ATS::Logger	* _log_;
extern ATS::ATSTOMapping  _ats1_mapping_;

#define LocalHost "192.168.5.5"

std::int64_t getTime_ms();

namespace ATS {

DBManager::DBManager() {

}

void
DBManager::initDB(std::int32_t atsL2ID)
{
	// the thread (caller) is for DB only, you can use this thread to do multi-thread task
	// no return required
	// can pass more parameters if required such as DB username/password

	_log_->info("init DB ....");
}

SysInfo
DBManager::querySysInfo(std::int32_t atsID)
{
	SysInfo sys{};
	//



	sys.set(std::string(LocalHost),7000);

	return sys;
}
FixServerInfo
DBManager::queryFixServerInfo(std::int32_t atsID)
{
	FixServerInfo fixserverinfo{};
	//



	fixserverinfo.set(1010,"TestSession","com.xcompany.fixprovider.IB",
			LocalHost,4004,"FIX.4.2","gfgroup","IB","","",
			"","","07:00:00","05:58:00",30);
	fixserverinfo.setOpt(false,true,true);

	return fixserverinfo;
}
std::vector<TradeUnitInfo>
DBManager::queryTradeUnit(std::int32_t atsID)
{
	std::vector<TradeUnitInfo> tulist{};
	//



	TradeUnitInfo tuinfo{};
	tuinfo.set(1,10,100,0,0,0,"testAcc","test",1000,-1000,0,0,0.01,STK,"GOOG");
	tuinfo.setOpt(true,0,1,0);
	tulist.push_back(tuinfo);

	return tulist;
}
std::vector<OrderInfo>
DBManager::queryPendingOrder(std::int32_t atsID)
{
	std::vector<OrderInfo> pendingorders{};
	//



	OrderInfo oif{};
	oif.setTU(1,10,100,0,0,0);
	oif.set(rand()%10000,STK,13.5,220.4,0,"USD",BUY,MKT,"Any",0,0,0.01,getTime_ms(),600,0,	// required for new order
			0,0,40);
	oif.setExt("testAcc");
	oif.addCustomize("8190","ooooooooooooooooppppppppppppppppp");
	pendingorders.push_back(oif);


	return pendingorders;
}

// ATSV2 order status, order type, buysell type code is different to ATSV1
// use _ats1_mapping_.map_order_status[<ATSV1_Order_status>] map to ATSV2 order status
// use _ats1_mapping_.map_order_type[<ATSV1_Order_type>] map to ATSV2 order type
// use _ats1_mapping_.map_buysell_type[<ATSV1_buysell_type>] map to ATSV2 buysell type

std::vector<OrderInfo>
DBManager::queryNewOrder(std::int32_t atsID, std::int32_t underlying_type)
{
	std::vector<OrderInfo> pendingorders{};
	//






	OrderInfo oif{};
	oif.setTU(1,10,100,0,0,0);
	oif.set(rand()%10000,STK,13.5,220.4,0,"USD",BUY,MKT,"Any",0,0,0.01,getTime_ms(),600,0,	// required for new order
			0,0,0);	// always zeros
	oif.setExt("testAcc");
	oif.addCustomize("8190","abcdtest");
	pendingorders.push_back(oif);

	return pendingorders;
}

std::vector<OrderInfo>
DBManager::queryChangeOrder(std::int32_t atsID, std::int32_t underlying_type, std::int64_t orderid)
{
	std::vector<OrderInfo> pendingorders{};
	//






	OrderInfo oif{};
	oif.setTU(1,10,100,0,0,0);
	oif.set(rand()%10000,STK,13.5,220.4,0,"USD",BUY,MKT,"Any",0,0,0.01,getTime_ms(),600,0,	// required for new order
			0,0,0);	// always zeros
	oif.setExt("testAcc");
	pendingorders.push_back(oif);

	return pendingorders;
}

std::vector<OrderInfo>
DBManager::queryCancelOrder(std::int32_t atsID, std::int32_t underlying_type, std::int64_t orderid)
{
	std::vector<OrderInfo> pendingorders{};
	//






	OrderInfo oif{};
	oif.setTU(1,10,100,0,0,0);
	oif.set(rand()%10000,STK,13.5,220.4,0,"USD",BUY,MKT,"Any",0,0,0.01,getTime_ms(),600,0,	// required for new order
			0,0,0);	// always zeros
	oif.setExt("testAcc");
	pendingorders.push_back(oif);

	return pendingorders;
}


void
DBManager::updateOrderStatus( std::int32_t underlying_type, std::int64_t order_id, std::int32_t status)
{
	char buf[1024];
	sprintf(buf,"order %ld status changed to %d    ATS1 status %d\n",order_id,status, _ats1_mapping_.map_2_1[status]);
	_log_->info(buf);
}

void
DBManager::updateLastSTP( std::int32_t underlying_type, std::int64_t stp_order_id,
		std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
		std::int32_t direction,std::int32_t year,std::int32_t month, std::int64_t laststp)
{
	char buf[1024];
	sprintf(buf,"lastSTP changed to %ld for strategyid %ld symbolid %ld accountid %d\n",laststp,strategyid,symbolid,accountid);
	_log_->info(buf);

}

void
DBManager::updateOrder( std::int32_t underlying_type, std::int64_t order_id,
		double quantity,double price,double auxprice,double avgprice, double cumquantity)
{
	char buf[1024];
	sprintf(buf,"order %ld-%d changed quantity %f price %f auxprice %f averageprice %f cumquantity %f \n",
			order_id,underlying_type,quantity,price,auxprice,avgprice,cumquantity);
	_log_->info(buf);
}

void
DBManager::updateOrderExec( std::int32_t underlying_type, std::int64_t order_id,
		std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
		std::int32_t direction,std::int32_t year,std::int32_t month,
		double quantity, double price, std::string serverorderid, std::string execid,
		double sym_pos, double cur_pos)
{
	char buf[1024];
	sprintf(buf,"order %ld-%d executed size %f price %f execid %s  serverorderid %s pos %f/%f\n",order_id,underlying_type,
			quantity,price,execid.c_str(),serverorderid.c_str(),sym_pos,cur_pos);
	_log_->info(buf);

}

// ATSV2 order status, order type, buysell type code is different to ATSV1
// use _ats1_mapping_.map_2_1[<ATSV2_code>] map to code

void
DBManager::handleOrderError(ErrorInfo ordererrorinfo)
{
	// when ats layer1 receive an order FIX message but cannot find related order in memory DB
	// this function is triggered
	char buf[1024];
	sprintf(buf,"order error\n");
	_log_->info(buf);
}
void
DBManager::handleNePosition(WarningInfo neposinfo)
{
	// this function is triggered when a ne position is detected
	char buf[1024];
	sprintf(buf,"order error\n");
	_log_->info(buf);
}
void
DBManager::handleGeneralError(WarningInfo uknown)
{
	//
	char buf[1024];
	sprintf(buf,"general error\n");
	_log_->info(buf);
}
void
DBManager::handleMaxPosition(WarningInfo maxposinfo)
{
	// when ats layer1 find a new order may cause over max position allowed
	// this function is triggered
	char buf[1024];
	sprintf(buf,"maxpos error\n");
	_log_->info(buf);
}

void
DBManager::handleOrderMismatch(WarningInfo misinfo)
{
	// when ats layter1 find FIX server return mismatch info about an order
	// such as quantity size different to memory db, this function is triggered
	char buf[1024];
	sprintf(buf,"mismatch error\n");
	_log_->info(buf);
}
void
DBManager::handleBadOrder(WarningInfo badinfo)
{
	// when ats layer1 detect an error in new order, this function is triggered.
	char buf[1024];
	sprintf(buf,"order %ld-%d has problem %s\n",badinfo._orderID,badinfo._underlyingType,badinfo._text.c_str());
	_log_->info(buf);
}

void
DBManager::handleSystemStatus(std::int32_t atsid,std::int32_t reportintv,std::int32_t status,
		std::int32_t messagequeuelen,std::int32_t memoryused,std::int32_t memoryusedprecent,
		std::int32_t fixClientStatus)
{
	// ATSLayer1 report to Layer2 periodically for
	// status: 0 (ready to configure) 		1 (ready to order)
	// queue len: message queue length (queue of received from Layer2)
	// memory usage (MB)

}

} /* namespace ATS */
