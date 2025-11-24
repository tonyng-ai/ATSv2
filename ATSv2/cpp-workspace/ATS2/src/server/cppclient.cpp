/*
 * cppclient.cpp
 *
 *  Created on: Apr 9, 2020
 *      Author: JX
 */
#ifdef _WIN32
#define _CRT_SECURE_NO_WARNINGS
#include <Windows.h>
#endif

#include "../Const.h"
#include "../ATSL2.h"
#include "cppinterface.h"

#include "../Logger.h"
extern ATS::Logger	* _log_;

bool sendAtsData(std::uint8_t * data, int datalen);

extern std::mutex 		atsL2_main_lock;
extern std::condition_variable atsL2_main_cv;


ATS::util::IClient::IClient(int self, int ats) :
   msg_queue{},
   r_msg(0),
   r_buf_end(0),
   readyToOrder(false),
   sysStatusReady(false),
   sys_Inited(false),
   atsReadyToInit(false),
   managedAtsID(ats),
   selfID(self)
{
	   _log_->info("Start to connect ATSLayer1...");
}

bool
ATS::util::IClient::initClient(std::int32_t atsid, std::int32_t sysid)
{
	ATS::util::ClientInitMsg msg{};
	msg.code();
	std::uint8_t	buffer[4096];
	int len = msg.getMsgBytes(buffer);
	bool ret = sendAtsData(buffer,len);
	if (ret) {
		ATS::util::BEConfigMsg bec{};
		bec._sysID = atsid;
		bec._report_intv = 0;	// first must be zero
		bec._be_code = sysid;
		bec.code();
		len = bec.getMsgBytes(buffer);
		ret = sendAtsData(buffer,len);
		_log_->info("Send request to ATSLayer1");
	}
	return ret;
}

bool
ATS::util::IClient::newOrder(std::int32_t sysid, std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
		std::int64_t orderID, std::int32_t underlyingType, double quantity,
		double price, double auxprice, std::string currency, std::int32_t buysell,
		std::int32_t orderType, std::string exchangeName, std::int32_t futureDay,
		std::int32_t pcFlag, std::int64_t parentChildKey, double range,
		std::int64_t baseTime, std::int32_t	 expireTime, std::string fixacc)
{
	ATS::util::NewOrderMsg po;
	po._be_code = sysid;
	po._strategyID = strategyID;
	po._symbolID = symbolID;
	po._accountID = accountID;
	po._direction = direction;
	po._futureYear = futureYear;
	po._futureMonth = futureMonth;
	po._orderID = orderID;
	po._underlyingType = underlyingType;
	po._quantity = quantity;
	po._price = price;
	po._auxprice = auxprice;
	po._currency = currency;
	po._buysell = buysell;
	po._orderType = orderType;
	po._exchangeName = exchangeName;
	po._pcFlag = pcFlag;
	po._parentChildKey = parentChildKey;
	po._range = range;
	po._baseTime = baseTime;
	po._expireTime = expireTime;
	po._futureDay = futureDay;
	po._extra["1"] = fixacc;
	po.code();
	std::uint8_t	buffer[4096];
	int len = po.getMsgBytes(buffer);
	return sendAtsData(buffer,len);

}
bool
ATS::util::IClient::modifyOrder(std::int32_t sysid, std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
		std::int64_t orderID, std::int32_t underlyingType, double quantity,
		double price, double auxprice, std::int32_t	expireTime, std::string fixacc)
{
	ATS::util::ModifyOrderMsg po;
	po._be_code = sysid;
	po._strategyID = strategyID;
	po._symbolID = symbolID;
	po._accountID = accountID;
	po._direction = direction;
	po._futureYear = futureYear;
	po._futureMonth = futureMonth;
	po._orderID = orderID;
	po._underlyingType = underlyingType;
	po._quantity = quantity;
	po._price = price;
	po._auxprice = auxprice;
	po._expireTime = expireTime;
	po._extra["1"] = fixacc;
	po.code();
	std::uint8_t	buffer[4096];
	int len = po.getMsgBytes(buffer);
	return sendAtsData(buffer,len);

}
bool
ATS::util::IClient::cancelOrder(std::int32_t sysid, std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
		std::int64_t orderID, std::int32_t underlyingType, std::string fixacc)
{
	ATS::util::CancelOrderMsg po;
	po._be_code = sysid;
	po._strategyID = strategyID;
	po._symbolID = symbolID;
	po._accountID = accountID;
	po._direction = direction;
	po._futureYear = futureYear;
	po._futureMonth = futureMonth;
	po._orderID = orderID;
	po._underlyingType = underlyingType;
	po._extra["1"] = fixacc;
	po.code();
	std::uint8_t	buffer[4096];
	int len = po.getMsgBytes(buffer);
	return sendAtsData(buffer,len);

}



bool
ATS::util::IClient::configure(std::int32_t atsid, std::int32_t reportinterval, std::int32_t sysid)
{
	ATS::util::BEConfigMsg bec{};
	bec._sysID = atsid;
	bec._report_intv = reportinterval;
	bec._be_code = sysid;
	bec.code();
	std::uint8_t	buffer[4096];
	int len = bec.getMsgBytes(buffer);
	return sendAtsData(buffer,len);
}

bool
ATS::util::IClient::addTU(std::int32_t sysid, std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
		std::int32_t direction,std::int32_t year,std::int32_t month,
		std::string name, std::string fix_acc, double maxsym_pos, double maxcur_pos,
		double sym_pos, double cur_pos, double minitick,std::int32_t underlying,
		std::string symbol,bool regular,double zero, double quantity_rate, std::int32_t day)
{
	ATS::util::AddTUMsg atu{};
	atu._be_code = sysid;
	atu._StrategyID = strategyid;
	atu._SymbolID = symbolid;
	atu._AccountID = accountid;
	atu._Direction = direction;
	atu._Year = year;
	atu._Month = month;
	atu._Account_name = name;
	atu._fix_acc = fix_acc;
	atu._max_sym_pos = maxsym_pos;
	atu._max_cur_pos = maxcur_pos;
	atu._sym_pos = sym_pos;
	atu._cur_pos = cur_pos;
	atu._minitick = minitick;
	atu._underlying_type = underlying;
	atu._symbol = symbol;
	atu._zero = zero;
	atu._quantity_rate = quantity_rate;
	atu._Day = day;
	atu.code();
	std::uint8_t	buffer[4096];
	int len = atu.getMsgBytes(buffer);
	return sendAtsData(buffer,len);
}

bool
ATS::util::IClient::addPendingOrder(std::int32_t sysid,
		std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
		std::int32_t direction,std::int32_t year,std::int32_t month,
		std::int64_t id, std::int32_t underlying, double quantity, double price, double auxprice,
		std::string currency, std::int32_t buysell, std::int32_t type, std::string exchange,
		std::int32_t pcflag, std::int64_t pckey,double range, std::int64_t basetime,
		std::int32_t expiretime,std::int32_t futureday, double avgprice, double cumquantity,
		std::int32_t status, std::string fixacc)
{
	ATS::util::AddPendingMsg po;
	po._be_code = sysid;
	po._strategyID = strategyid;
	po._symbolID = symbolid;
	po._accountID = accountid;
	po._direction = direction;
	po._futureYear = year;
	po._futureMonth = month;
	po._orderID = id;
	po._underlyingType = underlying;
	po._quantity = quantity;
	po._price = price;
	po._auxprice = auxprice;
	po._currency = currency;
	po._buysell = buysell;
	po._orderType = type;
	po._exchangeName = exchange;
	po._pcFlag = pcflag;
	po._parentChildKey = pckey;
	po._range = range;
	po._baseTime = basetime;
	po._expireTime = expiretime;
	po._futureDay = futureday;
	po._avgprice = avgprice;
	po._cumquantity = cumquantity;
	po._status = status;
	po._extra["1"] = fixacc;
	po.code();
	std::uint8_t	buffer[4096];
	int len = po.getMsgBytes(buffer);
	return sendAtsData(buffer,len);

}

bool
ATS::util::IClient::fixSession(std::int32_t sysid, std::int32_t sessionid, std::string sessionname, std::string provider,
		std::string serverip, std::int32_t serverport, std::string beginstring,
		std::string sender, std::string target, std::string user, std::string pwd,
		std::string startday, std::string endday, std::string starttime,
		std::string endtime, std::int32_t heartbeat, bool reset)
{
	ATS::util::SetFixSessionMsg setfix{};
	setfix._be_code = sysid;
	setfix._sessionID = sessionid;
	setfix._sessionName = sessionname;
	setfix._providerclass = provider;
	setfix._serverIP = serverip;
	setfix._serverPort = serverport;
	setfix._BeginSstring = beginstring;
	setfix._SenderCompID = sender;
	setfix._TargetCompID = target;
	setfix._LoginName = user;
	setfix._LoginPWD = pwd;
	setfix._StartDay = startday;
	setfix._EndDay = endday;
	setfix._StartTime = starttime;
	setfix._EndTime = endtime;
	setfix._AlwaysReset = reset;
	setfix._HeartBeat = heartbeat;
	setfix.code();
	std::uint8_t	buffer[4096];
	int len = setfix.getMsgBytes(buffer);
	return sendAtsData(buffer,len);
}


void
ATS::util::IClient::ats_go()
{
	readyToOrder = true;
	sysStatusReady = true;
}

void
ATS::util::IClient::lost_ats()
{
	sysStatusReady = false;
	sys_Inited = false;
	atsReadyToInit = false;
	readyToOrder = false;
}

bool
ATS::util::IClient::isReadyToOrder()
{
	return readyToOrder;
}

ATS::util::Msg *
ATS::util::IClient::pollMsg()
{
    ATS::util::Msg * ret;
    {
	std::unique_lock<std::mutex> lck(poll_lock);
	if (msg_queue.empty())
		cv.wait(lck);
	ret = (ATS::util::Msg *)msg_queue.front();
	msg_queue.pop();
    }
    if (ret->getMsgType() == Z_Sys_Status) {
	ATS::util::SysStatusMsg *ss = (ATS::util::SysStatusMsg *)ret;
	if (ss->_sysID != managedAtsID) {
		_log_->error("connect to wrong ATS!!!");
		exit(1);
	}
	if (ss->_status==ATSL1_STATUS_READY) {
		if (!sysStatusReady) {
			// load local info
			{ // important (used to auto unlock)
				std::unique_lock<std::mutex> lck(atsL2_main_lock);
				atsL2_main_cv.notify_all();
			}
		}
		sysStatusReady = sys_Inited =true;
		ats_go();
	}
	if (!sys_Inited) {
		if (ss->_status==ATSL1_STATUS_INIT) {
			// just started, initialize it
			if (!sysStatusReady) {
				// load local info
				{ // important (used to auto unlock)
					std::unique_lock<std::mutex> lck(atsL2_main_lock);
					atsL2_main_cv.notify_all();
				}
				atsReadyToInit = true;
			}
		}
	}
    }
	return ret;
}

void
ATS::util::IClient::readProcess(uint8_t *data, int datalen)
{
	memcpy(r_buffer+r_buf_end,data,datalen);
	r_buf_end += datalen;
       	int dlen = r_buf_end;
	int newlen;

        if (dlen>4)
        {
        	short len = *((uint16_t *)(r_buffer+2));
        	if  (dlen>=len) {

			while (dlen>=len) {
				newlen = r_msg. deSerial(r_buf_end,r_buffer);
				if (newlen>=0) {
					r_buf_end = newlen;
// ======================================= decode message ========================================
					switch (r_msg.getMsgType()) {
					case 0: //ERROR!"message type cannot be zero
						  char buf[1024];
						  sprintf(buf,"Ignore wrong format message");
						  _log_->info(buf);
					break;
					case Z_Sys_Status:
					{
						ATS::util::SysStatusMsg * sys_status = new ATS::util::SysStatusMsg();
						sys_status->copyMsg(r_msg);
						sys_status->decode();
						{ // important (used to auto unlock)
							std::unique_lock<std::mutex> lck(poll_lock);
							msg_queue.push(sys_status);
							cv.notify_all();
						}
					}
					break;
					case Z_SYS_Order:
					{
						ATS::util::OrderStatusMsg * order_status = new ATS::util::OrderStatusMsg();
						order_status->copyMsg(r_msg);
						order_status->decode();
						{ // important (used to auto unlock)
							std::unique_lock<std::mutex> lck(poll_lock);
							msg_queue.push(order_status);
							cv.notify_all();
						}
					}
					break;
					case Z_SYS_Error:
					{
						ATS::util::OrderErrorMsg * sys_err = new ATS::util::OrderErrorMsg();
						sys_err->copyMsg(r_msg);
						sys_err->decode();
						{ // important (used to auto unlock)
							std::unique_lock<std::mutex> lck(poll_lock);
							msg_queue.push(sys_err);
							cv.notify_all();
						}
					}
					break;
					case Z_SYS_Warning:
					{
						ATS::util::SysWarningMsg * sys_warning = new ATS::util::SysWarningMsg();
						sys_warning->copyMsg(r_msg);
						sys_warning->decode();
						{ // important (used to auto unlock)
							std::unique_lock<std::mutex> lck(poll_lock);
							msg_queue.push(sys_warning);
							cv.notify_all();
						}
					}
					break;
					//case :
					//break;
					default: // unknown message
					{
						  char buf[1024];
						  sprintf(buf,"Receive unknown message: %d",r_msg.getMsgType());
						  _log_->info(buf);

					}

					}
// ======================================= decode message ========================================
				}
				dlen = r_buf_end;
				if (dlen>4) {
				// more messages
					len = *((uint16_t *)(r_buffer+2));
				}
				else break;
			}
		}
        }
        return;

    }




