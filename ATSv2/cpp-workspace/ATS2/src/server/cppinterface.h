/*
 * cppinterface.h
 *
 *  Created on: Apr 9, 2020
 *      Author: JX
 */

#ifndef SRC_SERVER_CPPINTERFACE_H_
#define SRC_SERVER_CPPINTERFACE_H_


#include <queue>
#include <mutex>
#include <condition_variable>
#include <cstdint>
#include <string>
#include <cstring>
#include <unordered_map>

 const std::uint32_t SYS_API_VER{1};

 const std::uint8_t STRING{0};
 const std::uint8_t INTEGER{1};
 const std::uint8_t LONG_t{2};
 const std::uint8_t DOUBLE_t{3};
 const std::uint8_t BOOL_t{4};
 const std::uint8_t BYTEARR{5};
 const std::uint8_t _TypeSize[6] = {0,4,8,8,1,0};

 const int 	C_BE_Config{502};
 const int 	C_BE_Add_TUint{503};
 const int 	C_BE_FixSession{504};
 const int 	C_BE_NewOrder{505};
 const int 	C_BE_ReplaceOrder{506};
 const int 	C_BE_CancelOrder{507};
 const int 	C_BE_Add_Pending{508};
 const int 	Z_Sys_Status{1001};
 const int 	Z_SYS_Order{1005};
 const int 	Z_SYS_Error{1007};
 const int 	Z_SYS_Warning{1009};

 const int 	FixClient_DisConnect{4003};
 const int 	FixClient_Logout{4004};
 const int 	FixClient_Login{4005};

//	_TypeSize[STRING] = 0;	// string
//	_TypeSize[INTEGER] = 4;	// int
//	_TypeSize[LONG] = 8;	// long
//	_TypeSize[DOUBLE] = 8;	// double
//	_TypeSize[BOOL] = 1;	// boolean
//	_TypeSize[BYTEARR] = 0;	// byte[]

struct atsmessage_t {
    int item_num;
    std::uint8_t item_type[128];
    std::uint16_t item_ptr[128];
    std::uint8_t item_data[4096];
};

namespace ATS
{
    namespace util
    {

	class Msg
	{
	    public:
		Msg(int msgtype);

		bool addInteger(std::int32_t intval);
		bool addString(std::string strval);
		bool addLong(std::int64_t longval);
		bool addDobule(double doubval);
		bool addBool(bool bollval);
		bool addByteArray(std::uint8_t * arr, int len);

		// get a message from buffer
		// return new buffer size when a message get from buffer successfuly and message removed from buffer
		// return -1 else
	    int deSerial(int datalen, std::uint8_t *r_buffer);
		int getMsgType();
		void copyMsg(Msg &msg);

	    int getMsgBytes(std::uint8_t data[]);

		int getItemAt(int idx, std::uint8_t *buffer);

	    protected:
		bool add( std::uint8_t type, std::uint8_t item[], int len);

		int msgType;

		std::uint16_t idx_;
		atsmessage_t msg_;
	};


	// ======================== ATS::util::NewOrderMsg ==========================
	class NewOrderMsg : public Msg
	{
	    public:
		NewOrderMsg(int type);
		NewOrderMsg();

		bool code();

		int32_t _be_code;

		std::int64_t		_symbolID;
		std::int64_t		_strategyID;
		std::int32_t		_accountID;
		std::int32_t		_direction;
		std::int32_t 		_futureYear;
		std::int32_t		_futureMonth;
		std::int64_t		_orderID;			// backend order ID
		std::int32_t		_underlyingType;
		double				_quantity;
		double				_price;
		double				_auxprice;
		std::string			_currency;
		std::int32_t		_buysell;
		std::int32_t		_orderType;
		std::string			_exchangeName;
		std::int32_t		_futureDay;
		std::int32_t		_pcFlag;
		std::int64_t		_parentChildKey;
		double				_range;
		std::int64_t		_baseTime;
		std::int32_t		_expireTime;
		std::unordered_map<std::string, std::string> 	_extra;
	};
	// ======================== ATS::util::NewOrderMsg ==========================


	// ======================== ATS::util::ModifyOrderMsg ==========================
	class ModifyOrderMsg : public Msg
	{
	    public:
		ModifyOrderMsg(int type);
		ModifyOrderMsg();

		bool code();

		int32_t _be_code;
		std::int64_t		_symbolID;
		std::int64_t		_strategyID;
		std::int32_t		_accountID;
		std::int32_t		_direction;
		std::int32_t 		_futureYear;
		std::int32_t		_futureMonth;
		std::int64_t		_orderID;			// backend order ID
		std::int32_t		_underlyingType;
		double				_quantity;
		double				_price;
		double				_auxprice;
		std::int32_t		_expireTime;
		std::unordered_map<std::string, std::string> 	_extra;
	};
	// ======================== ATS::util::ModifyOrderMsg ==========================


	// ======================== ATS::util::CancelOrderMsg ==========================
	class CancelOrderMsg : public Msg
	{
	    public:
		CancelOrderMsg(int type);
		CancelOrderMsg();

		bool code();

		int32_t _be_code;

		std::int64_t		_symbolID;
		std::int64_t		_strategyID;
		std::int32_t		_accountID;
		std::int32_t		_direction;
		std::int32_t 		_futureYear;
		std::int32_t		_futureMonth;
		std::int64_t		_orderID;			// backend order ID
		std::int32_t		_underlyingType;
		std::unordered_map<std::string, std::string> 	_extra;
	};
	// ======================== ATS::util::CancelOrderMsg ==========================


	// ======================== ATS::util::AddPendingMsg ==========================
	class AddPendingMsg : public Msg
	{
	    public:
		AddPendingMsg(int type);
		AddPendingMsg();

		bool code();

		int32_t _be_code;

		std::int64_t		_symbolID;
		std::int64_t		_strategyID;
		std::int32_t		_accountID;
		std::int32_t		_direction;
		std::int32_t 		_futureYear;
		std::int32_t		_futureMonth;
		std::int64_t		_orderID;			// backend order ID
		std::int32_t		_underlyingType;
		double				_quantity;
		double				_price;
		double				_auxprice;
		std::string			_currency;
		std::int32_t		_buysell;
		std::int32_t		_orderType;
		std::string			_exchangeName;
		std::int32_t		_futureDay;
		std::int32_t		_pcFlag;
		std::int64_t		_parentChildKey;
		double				_range;
		std::int64_t		_baseTime;
		std::int32_t		_expireTime;
		double 				_avgprice;
		double				_cumquantity;
		std::int32_t 		_status;
		std::unordered_map<std::string, std::string> 	_extra;
	};
	// ======================== ATS::util::AddPendingMsg ==========================


	// ======================== ATS::util::SetFixSessionMsg ==========================
	class SetFixSessionMsg : public Msg
	{
	    public:
		SetFixSessionMsg(int type);
		SetFixSessionMsg();

		bool code();

		int32_t _be_code;

		std::int32_t 	_sessionID;
		std::string 	_sessionName;
		std::string 	_providerclass;

		std::string		_serverIP;
		std::int32_t	_serverPort;

	    std::string 	_BeginSstring;
	    std::string 	_SenderCompID ;
	    std::string 	_TargetCompID;
	    std::string 	_LoginName;
	    std::string 	_LoginPWD;

	    bool 			_UseGMTStartEnd = false;
	    std::string 	_StartDay;
	    std::string 	_EndDay;
	    std::string 	_StartTime="03:00:00";
	    std::string 	_EndTime = "02:57:00";

	    bool 			_UseMS = true;
	    bool 			_AlwaysReset = false;
	    std::int32_t 	_HeartBeat;
	};
	// ======================== ATS::util::SetFixSessionMsg ==========================


	// ======================== ATS::util::AddTUMsg ==========================
	class AddTUMsg : public Msg
	{
	    public:
		AddTUMsg(int type);
		AddTUMsg();

		bool code();

		int32_t _be_code;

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
	// ======================== ATS::util::AddTUMsg ==========================


	// ======================== ATS::util::BEConfigMsg ==========================
	class BEConfigMsg : public Msg
	{
	    public:
		BEConfigMsg(int type);
		BEConfigMsg();

		bool code();

		int32_t _sysID;
		int32_t _report_intv;
		int32_t _be_code;
	};
	// ======================== ATS::util::BEConfigMsg ==========================

	// ======================== ATS::util::SysWarningMsg ==========================
	class SysWarningMsg : public Msg
	{
	    public:
		SysWarningMsg(int type);
		SysWarningMsg();

		bool decode();

		int32_t _atsID;

		std::int64_t		_symbolID;
		std::int64_t		_strategyID;
		std::int32_t		_accountID;
		std::int32_t		_direction;
		std::int32_t 		_futureYear;
		std::int32_t		_futureMonth;

		// Order ID
		std::int64_t		_orderID;			// backend order ID
		std::int32_t		_underlyingType;

		std::int32_t 		_errorCode;
		std::string			_text;			// fix tag 58
		double				_quantity;
		double				_sPosition;
		double 				_cPosition;
	};
	// ======================== ATS::util::SysWarningMsg ==========================

	// ======================== ATS::util::OrderErrorMsg ==========================
	class OrderErrorMsg : public Msg
	{
	    public:
		OrderErrorMsg(int type);
		OrderErrorMsg();

		bool decode();

		int32_t _atsID;

		std::int64_t		_symbolID;
		std::int64_t		_strategyID;
		std::int32_t		_accountID;
		std::int32_t		_direction;
		std::int32_t 		_futureYear;
		std::int32_t		_futureMonth;

		// Order ID
		std::int64_t		_orderID;			// backend order ID
		std::int32_t		_underlyingType;

		std::int32_t 		_errorCode;
		std::string			 _orderStatus;	// fix tag 39

		// Order info
		double				_quantity;
		double				_price;
		double				_auxprice;

		double				_execquantity;
		double				_execprice;

		double 				_avgprice;
		double				_cumquantity;

		std::string			_serverOrderID;
		std::string			_execID;
		std::string			_text;			// fix tag 58
	};
	// ======================== ATS::util::OrderErrorMsg ==========================

	// ======================== ATS::util::OrderStatusMsg ==========================
	class OrderStatusMsg : public Msg
	{
	    public:
		OrderStatusMsg(int type);
		OrderStatusMsg();

		bool decode();

		int32_t _atsID;

		std::int64_t		_symbolID;
		std::int64_t		_strategyID;
		std::int32_t		_accountID;
		std::int32_t		_direction;
		std::int32_t 		_futureYear;
		std::int32_t		_futureMonth;

		// Order ID
		std::int64_t		_orderID;			// backend order ID
		std::int32_t		_underlyingType;

		std::int32_t 		_reportLevel;		// 0 status only
											// 1 order correction
											// 2 exec report
											// 3

		std::int32_t		 _status;
		std::int64_t		_lastSTP;

		// Order info
		double				_quantity;
		double				_price;
		double				_auxprice;

		double				_execquantity;
		double				_execprice;

		double 				_avgprice;
		double				_cumquantity;

		std::string			_serverOrderID;

		std::string			_execID;

		double				_sPosition;
		double 				_cPosition;

		std::string			_text;			// fix tag 58
	};
	// ======================== ATS::util::OrderStatusMsg ==========================


	// ======================== ATS::util::SysStatusMsg ==========================
	class SysStatusMsg : public Msg
	{
	    public:
		SysStatusMsg(int type);
		SysStatusMsg();

		bool decode();

		int32_t _sysID;
		int32_t _status;
		int32_t _report_intv;
		int32_t _tu_queue_size;
		int64_t _memoryUsedM;
		int64_t _memoryAvaM;
		int32_t _sys_build;
		int32_t _fix_status;

	};
	// ======================== ATS::util::SysStatusMsg ==========================


	// ======================== ATS::util::ClientInitMsg ==========================
	class ClientInitMsg : public Msg
	{
	    public:
		ClientInitMsg(int type);
		ClientInitMsg();

		bool code();

		int32_t clientType;
	};
	// ======================== ATS::util::ClientInitMsg ==========================



	class IClient
	{
	public:
	    IClient(int self, int ats);

	    bool initClient(std::int32_t atsid, std::int32_t sysid);

	    // may block if queue is empty
	    ATS::util::Msg * pollMsg();

	    // process received data
	    void readProcess(uint8_t *data, int datalen);

	    // let IClient know Ats initilized
	    void ats_go();			// called when ats status is 10
	    void lost_ats();		// called when lost connect to ats

	    bool isReadyToOrder();


	    // --------- init functions -------------
	    bool configure(std::int32_t atsid, std::int32_t reportinterval, std::int32_t sysid);
	    bool addTU(std::int32_t sysid, std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
				std::int32_t direction,std::int32_t year,std::int32_t month,
				std::string name, std::string fix_acc, double maxsym_pos, double maxcur_pos,
				double sym_pos, double cur_pos, double minitick,std::int32_t underlying,
				std::string symbol,bool regular,double zero, double quantity_rate, std::int32_t day);
	    bool addPendingOrder(std::int32_t sysid, std::int64_t strategyid ,std::int64_t symbolid,std::int32_t accountid,
				std::int32_t direction,std::int32_t year,std::int32_t month,
				std::int64_t id, std::int32_t underlying, double quantity, double price, double auxprice,
				std::string currency, std::int32_t buysell, std::int32_t type, std::string exchange,
				std::int32_t pcflag, std::int64_t pckey,double range, std::int64_t basetime,
				std::int32_t expiretime,std::int32_t futureday, double avgprice, double cumquantity,
				std::int32_t status, std::string fixacc,std::unordered_map<std::string, std::string> customize);
	    bool fixSession(std::int32_t sysid, std::int32_t sessionid, std::string sessionname, std::string provider,
				std::string serverip, std::int32_t serverport, std::string beginstring,
				std::string sender, std::string target, std::string user, std::string pwd,
				std::string startday, std::string endday, std::string starttime,
				std::string endtime, std::int32_t heartbeat, bool reset);
	    // --------- init functions -------------

	    // --------- operation functions -------------
	    bool newOrder(std::int32_t sysid, std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
	    		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
				std::int64_t orderID, std::int32_t underlyingType, double quantity,
				double price, double auxprice, std::string currency, std::int32_t buysell,
				std::int32_t orderType, std::string exchangeName, std::int32_t futureDay,
				std::int32_t pcFlag, std::int64_t parentChildKey, double range,
				std::int64_t baseTime, std::int32_t	 expireTime, std::string fixacc,
				std::unordered_map<std::string, std::string> customize);
	    bool modifyOrder(std::int32_t sysid, std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
	    		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
				std::int64_t orderID, std::int32_t underlyingType, double quantity,
				double price, double auxprice, std::int32_t	expireTime, std::string fixacc,
				std::unordered_map<std::string, std::string> customize);
	    bool cancelOrder(std::int32_t sysid, std::int64_t symbolID, std::int64_t strategyID, std::int32_t accountID,
	    		std::int32_t direction, std::int32_t futureYear, std::int32_t futureMonth,
				std::int64_t orderID, std::int32_t underlyingType, std::string fixacc,
				std::unordered_map<std::string, std::string> customize);
	    // --------- operation functions -------------


	private:
	    std::queue<void *> msg_queue;
	    ATS::util::Msg 	r_msg;
	    std::uint8_t	r_buffer[4096];
	    std::uint16_t	r_buf_end;

	    std::mutex 		poll_lock;
	    std::condition_variable cv;

	    bool	readyToOrder;
	    bool	sysStatusReady;
	    bool	sys_Inited;
	    bool	atsReadyToInit;

	    int 	managedAtsID;
	    int		selfID;

	};
    }
}




#endif /* SRC_SERVER_CPPINTERFACE_H_ */
