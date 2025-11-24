/*
 * cppmessage.cpp
 *
 *  Created on: Apr 9, 2020
 *      Author: JX
 */
#include "cppinterface.h"

// ======================== ATS::util::SysWarningMsg ==========================
ATS::util::SysWarningMsg::SysWarningMsg(int type) : Msg{Z_SYS_Warning}
{
}
ATS::util::SysWarningMsg::SysWarningMsg() : Msg{Z_SYS_Warning}
{
}
bool
ATS::util::SysWarningMsg::decode()
{
	std::uint8_t buffer[4096];
	std::uint8_t strbuf[4096];
	int len = getItemAt(1,buffer);
	memcpy((uint8_t *)(&_atsID),buffer,len);
	len = getItemAt(2,buffer);
	memcpy((uint8_t *)(&_symbolID),buffer,len);
	len = getItemAt(3,buffer);
	memcpy((uint8_t *)(&_strategyID),buffer,len);
	len = getItemAt(4,buffer);
	memcpy((uint8_t *)(&_accountID),buffer,len);
	len = getItemAt(5,buffer);
	memcpy((uint8_t *)(&_direction),buffer,len);
	len = getItemAt(6,buffer);
	memcpy((uint8_t *)(&_futureYear),buffer,len);
	len = getItemAt(7,buffer);
	memcpy((uint8_t *)(&_futureMonth),buffer,len);
	len = getItemAt(8,buffer);
	memcpy((uint8_t *)(&_orderID),buffer,len);
	len = getItemAt(9,buffer);
	memcpy((uint8_t *)(&_underlyingType),buffer,len);
	len = getItemAt(10,buffer);
	memcpy((uint8_t *)(&_errorCode),buffer,len);
	len = getItemAt(11,buffer);
	memcpy(strbuf,buffer,len);
	strbuf[len]='\0';
	_text = std::string((char *)strbuf);
	len = getItemAt(12,buffer);
	memcpy((uint8_t *)(&_quantity),buffer,len);
	len = getItemAt(13,buffer);
	memcpy((uint8_t *)(&_sPosition),buffer,len);
	len = getItemAt(14,buffer);
	memcpy((uint8_t *)(&_cPosition),buffer,len);
	return true;
}


// ======================== ATS::util::OrderErrorMsg ==========================
ATS::util::OrderErrorMsg::OrderErrorMsg(int type) : Msg{Z_SYS_Error}
{
}
ATS::util::OrderErrorMsg::OrderErrorMsg() : Msg{Z_SYS_Error}
{
}
bool
ATS::util::OrderErrorMsg::decode()
{
	std::uint8_t buffer[4096];
	std::uint8_t strbuf[4096];
	int len = getItemAt(1,buffer);
	memcpy((uint8_t *)(&_atsID),buffer,len);
	len = getItemAt(2,buffer);
	memcpy((uint8_t *)(&_symbolID),buffer,len);
	len = getItemAt(3,buffer);
	memcpy((uint8_t *)(&_strategyID),buffer,len);
	len = getItemAt(4,buffer);
	memcpy((uint8_t *)(&_accountID),buffer,len);
	len = getItemAt(5,buffer);
	memcpy((uint8_t *)(&_direction),buffer,len);
	len = getItemAt(6,buffer);
	memcpy((uint8_t *)(&_futureYear),buffer,len);
	len = getItemAt(7,buffer);
	memcpy((uint8_t *)(&_futureMonth),buffer,len);
	len = getItemAt(8,buffer);
	memcpy((uint8_t *)(&_orderID),buffer,len);
	len = getItemAt(9,buffer);
	memcpy((uint8_t *)(&_underlyingType),buffer,len);
	len = getItemAt(10,buffer);
	memcpy((uint8_t *)(&_errorCode),buffer,len);
	len = getItemAt(11,buffer);
	memcpy(strbuf,buffer,len);
	strbuf[len]='\0';
	_orderStatus = std::string((char *)strbuf);
	len = getItemAt(12,buffer);
	memcpy((uint8_t *)(&_quantity),buffer,len);
	len = getItemAt(13,buffer);
	memcpy((uint8_t *)(&_price),buffer,len);
	len = getItemAt(14,buffer);
	memcpy((uint8_t *)(&_auxprice),buffer,len);
	len = getItemAt(15,buffer);
	memcpy((uint8_t *)(&_execquantity),buffer,len);
	len = getItemAt(16,buffer);
	memcpy((uint8_t *)(&_execprice),buffer,len);
	len = getItemAt(17,buffer);
	memcpy((uint8_t *)(&_avgprice),buffer,len);
	len = getItemAt(18,buffer);
	memcpy((uint8_t *)(&_cumquantity),buffer,len);
	len = getItemAt(19,buffer);
	memcpy(strbuf,buffer,len);
	strbuf[len]='\0';
	_serverOrderID = std::string((char *)strbuf);
	len = getItemAt(20,buffer);
	memcpy(strbuf,buffer,len);
	strbuf[len]='\0';
	_execID = std::string((char *)strbuf);
	len = getItemAt(21,buffer);
	memcpy(strbuf,buffer,len);
	strbuf[len]='\0';
	_text = std::string((char *)strbuf);
	return true;
}


// ======================== ATS::util::OrderStatusMsg ==========================
ATS::util::OrderStatusMsg::OrderStatusMsg(int type) : Msg{Z_SYS_Order}
{
}
ATS::util::OrderStatusMsg::OrderStatusMsg() : Msg{Z_SYS_Order}
{
}
bool
ATS::util::OrderStatusMsg::decode()
{
	std::uint8_t buffer[4096];
	std::uint8_t strbuf[4096];
	int len = getItemAt(1,buffer);
	memcpy((uint8_t *)(&_atsID),buffer,len);
	len = getItemAt(2,buffer);
	memcpy((uint8_t *)(&_symbolID),buffer,len);
	len = getItemAt(3,buffer);
	memcpy((uint8_t *)(&_strategyID),buffer,len);
	len = getItemAt(4,buffer);
	memcpy((uint8_t *)(&_accountID),buffer,len);
	len = getItemAt(5,buffer);
	memcpy((uint8_t *)(&_direction),buffer,len);
	len = getItemAt(6,buffer);
	memcpy((uint8_t *)(&_futureYear),buffer,len);
	len = getItemAt(7,buffer);
	memcpy((uint8_t *)(&_futureMonth),buffer,len);
	len = getItemAt(8,buffer);
	memcpy((uint8_t *)(&_orderID),buffer,len);
	len = getItemAt(9,buffer);
	memcpy((uint8_t *)(&_underlyingType),buffer,len);
	len = getItemAt(10,buffer);
	memcpy((uint8_t *)(&_reportLevel),buffer,len);
	len = getItemAt(11,buffer);
	memcpy((uint8_t *)(&_status),buffer,len);
	len = getItemAt(12,buffer);
	memcpy((uint8_t *)(&_lastSTP),buffer,len);
	len = getItemAt(13,buffer);
	memcpy((uint8_t *)(&_quantity),buffer,len);
	len = getItemAt(14,buffer);
	memcpy((uint8_t *)(&_price),buffer,len);
	len = getItemAt(15,buffer);
	memcpy((uint8_t *)(&_auxprice),buffer,len);
	len = getItemAt(16,buffer);
	memcpy((uint8_t *)(&_execquantity),buffer,len);
	len = getItemAt(17,buffer);
	memcpy((uint8_t *)(&_execprice),buffer,len);
	len = getItemAt(18,buffer);
	memcpy((uint8_t *)(&_avgprice),buffer,len);
	len = getItemAt(19,buffer);
	memcpy((uint8_t *)(&_cumquantity),buffer,len);
	len = getItemAt(20,buffer);
	memcpy(strbuf,buffer,len);
	strbuf[len]='\0';
	_serverOrderID = std::string((char *)strbuf);
	len = getItemAt(21,buffer);
	memcpy(strbuf,buffer,len);
	strbuf[len]='\0';
	_execID = std::string((char *)strbuf);
	len = getItemAt(22,buffer);
	memcpy((uint8_t *)(&_sPosition),buffer,len);
	len = getItemAt(23,buffer);
	memcpy((uint8_t *)(&_cPosition),buffer,len);
	len = getItemAt(24,buffer);
	memcpy(strbuf,buffer,len);
	strbuf[len]='\0';
	_text = std::string((char *)strbuf);
	return true;
}


// ======================== ATS::util::BEConfigMsg ==========================

ATS::util::BEConfigMsg::BEConfigMsg(int type) : Msg{C_BE_Config}
{
}
ATS::util::BEConfigMsg::BEConfigMsg() : Msg{C_BE_Config}
{
}
bool
ATS::util::BEConfigMsg::code()
{
	addInteger(_sysID);
	addInteger(_report_intv);
	addInteger(_be_code);
	return true;
}

// ======================== ATS::util::SetFixSessionMsg ==========================
ATS::util::SetFixSessionMsg::SetFixSessionMsg(int type) : Msg{C_BE_FixSession}
{
}
ATS::util::SetFixSessionMsg::SetFixSessionMsg() : Msg{C_BE_FixSession}
{
}
bool
ATS::util::SetFixSessionMsg::code()
{
	// add sequence must match other end decode sequence
	addInteger(_be_code);
	addInteger(_sessionID);
	addString(_sessionName);
	addString(_providerclass);
	addString(_serverIP);
	addInteger(_serverPort);
	addString(_BeginSstring);
	addString(_SenderCompID);
	addString(_TargetCompID);
	addString(_LoginName);
	addString(_LoginPWD);
	addBool(_UseGMTStartEnd);
	addString(_StartDay);
	addString(_EndDay);
	addString(_StartTime);
	addString(_EndTime);
	addBool(_UseMS);
	addBool(_AlwaysReset);
	addInteger(_HeartBeat);
	return true;
}


// ======================== ATS::util::AddTUMsg ==========================
ATS::util::AddTUMsg::AddTUMsg(int type) : Msg{C_BE_Add_TUint}
{
}
ATS::util::AddTUMsg::AddTUMsg() : Msg{C_BE_Add_TUint}
{
}
bool
ATS::util::AddTUMsg::code()
{
	// add sequence must match other end decode sequence
	addInteger(_be_code);
	addLong(_StrategyID);
	addLong(_SymbolID);
	addInteger(_AccountID);
	addInteger(_Year);
	addInteger(_Month);
	addInteger(_Day);
	addInteger(_Direction);
	addString(_Account_name);
	addString(_fix_acc);
	addDobule(_sym_pos);
	addDobule(_cur_pos);
	addDobule(_max_sym_pos);
	addDobule(_max_cur_pos);
	addDobule(_minitick);
	addBool(_regular);
	addDobule(_zero);
	addInteger(_underlying_type);
	addString(_symbol);
	addDobule(_quantity_rate);
	return true;
}

// ======================== ATS::util::AddPendingMsg ==========================

ATS::util::AddPendingMsg::AddPendingMsg(int type) : Msg{C_BE_Add_Pending}
{
}
ATS::util::AddPendingMsg::AddPendingMsg() : Msg{C_BE_Add_Pending}
{
}
bool
ATS::util::AddPendingMsg::code()
{
	// add sequence must match other end decode sequence
	addInteger(_be_code);
	addLong(_symbolID);
	addLong(_strategyID);
	addInteger(_accountID);
	addInteger(_direction);
	addInteger(_futureYear);
	addInteger(_futureMonth);
	addLong(_orderID);
	addInteger(_underlyingType);
	addDobule(_quantity);
	addDobule(_price);
	addDobule(_auxprice);
	addString(_currency);
	addInteger(_buysell);
	addInteger(_orderType);
	addString(_exchangeName);
	addInteger(_futureDay);
	addInteger(_pcFlag);
	addLong(_parentChildKey);
	addDobule(_range);
	addLong(_baseTime);
	addInteger(_expireTime);
	addDobule(_avgprice);
	addDobule(_cumquantity);
	addInteger(_status);
	return true;
}

// ======================== ATS::util::NewOrderMsg ==========================
ATS::util::NewOrderMsg::NewOrderMsg(int type) : Msg{C_BE_NewOrder}
	,_extra{}
{
}
ATS::util::NewOrderMsg::NewOrderMsg() : Msg{C_BE_NewOrder}
{
}
bool
ATS::util::NewOrderMsg::code()
{
	// add sequence must match other end decode sequence
	addInteger(_be_code);
	addLong(_symbolID);
	addLong(_strategyID);
	addInteger(_accountID);
	addInteger(_direction);
	addInteger(_futureYear);
	addInteger(_futureMonth);
	addLong(_orderID);
	addInteger(_underlyingType);
	addDobule(_quantity);
	addDobule(_price);
	addDobule(_auxprice);
	addString(_currency);
	addInteger(_buysell);
	addInteger(_orderType);
	addString(_exchangeName);
	addInteger(_futureDay);
	addInteger(_pcFlag);
	addLong(_parentChildKey);
	addDobule(_range);
	addLong(_baseTime);
	addInteger(_expireTime);
	addInteger(_extra.size());
	for (std::pair<std::string, std::string> element : _extra)
	{
		addString(element.first);
		addString(element.second);
	}

	return true;
}

// ======================== ATS::util::ModifyOrderMsg ==========================
ATS::util::ModifyOrderMsg::ModifyOrderMsg(int type) : Msg{C_BE_ReplaceOrder}
{
}
ATS::util::ModifyOrderMsg::ModifyOrderMsg() : Msg{C_BE_ReplaceOrder}
{
}
bool
ATS::util::ModifyOrderMsg::code()
{
	// add sequence must match other end decode sequence
	addInteger(_be_code);
	addLong(_symbolID);
	addLong(_strategyID);
	addInteger(_accountID);
	addInteger(_direction);
	addInteger(_futureYear);
	addInteger(_futureMonth);
	addLong(_orderID);
	addInteger(_underlyingType);
	addDobule(_quantity);
	addDobule(_price);
	addDobule(_auxprice);
	addInteger(_expireTime);
	addInteger(_extra.size());
	for (std::pair<std::string, std::string> element : _extra)
	{
		addString(element.first);
		addString(element.second);
	}
	return true;
}

// ======================== ATS::util::CancelOrderMsg ==========================
ATS::util::CancelOrderMsg::CancelOrderMsg(int type) : Msg{C_BE_CancelOrder}
{
}
ATS::util::CancelOrderMsg::CancelOrderMsg() : Msg{C_BE_CancelOrder}
{
}
bool
ATS::util::CancelOrderMsg::code()
{
	// add sequence must match other end decode sequence
	addInteger(_be_code);
	addLong(_symbolID);
	addLong(_strategyID);
	addInteger(_accountID);
	addInteger(_direction);
	addInteger(_futureYear);
	addInteger(_futureMonth);
	addLong(_orderID);
	addInteger(_underlyingType);
	addInteger(_extra.size());
	for (std::pair<std::string, std::string> element : _extra)
	{
		addString(element.first);
		addString(element.second);
	}
	return true;
}

// ======================== ATS::util::SysStatusMsg ==========================

ATS::util::SysStatusMsg::SysStatusMsg(int type) : Msg{Z_Sys_Status}
{
}
ATS::util::SysStatusMsg::SysStatusMsg() : Msg{Z_Sys_Status}
{
}
bool
ATS::util::SysStatusMsg::decode()
{
	std::uint8_t buffer[4096];
	int len = getItemAt(1,buffer);
	memcpy((uint8_t *)(&_sysID),buffer,len);
	len = getItemAt(2,buffer);
	memcpy((uint8_t *)(&_status),buffer,len);
	len = getItemAt(3,buffer);
	memcpy((uint8_t *)(&_report_intv),buffer,len);
	len = getItemAt(4,buffer);
	memcpy((uint8_t *)(&_tu_queue_size),buffer,len);
	len = getItemAt(5,buffer);
	memcpy((uint8_t *)(&_memoryUsedM),buffer,len);
	len = getItemAt(6,buffer);
	memcpy((uint8_t *)(&_memoryAvaM),buffer,len);
//printf("%d %d %d %d %ld %ld \n",_sysID,_status,_report_intv,_tu_queue_size,_memoryUsedM,_memoryAvaM);
	return true;
}


// ======================== ATS::util::ClientInitMsg ==========================

ATS::util::ClientInitMsg::ClientInitMsg(int type) : Msg{0},clientType{1}
{
}
ATS::util::ClientInitMsg::ClientInitMsg() : Msg{0},clientType{1}
{
}
bool
ATS::util::ClientInitMsg::code()
{
	addInteger(clientType);
	return true;
}




// ======================== ATS::util::Msg ==========================

ATS::util::Msg::Msg(int msgtype) :
   msgType{msgtype},
   idx_{10}
{
	*(msg_.item_data+0) = 'J';
	*(msg_.item_data+1) = 'X';
	*(msg_.item_data+2) = 'H';
	*(msg_.item_data+3) = 'U';
	*(msg_.item_data+4) = INTEGER;
	*(msg_.item_data+5) = _TypeSize[INTEGER];
	memcpy(msg_.item_data+6,(std::uint8_t *)(&msgtype),_TypeSize[INTEGER]);
}

int
ATS::util::Msg::getMsgType()
{
	return msgType;
}
int
ATS::util::Msg::getMsgBytes(std::uint8_t data[])
{
	memcpy(data,msg_.item_data,idx_);
	return idx_;
}
int
ATS::util::Msg::getItemAt(int idx, std::uint8_t *buffer)
{
	int len = (idx==msg_.item_num-1)?(idx_-msg_.item_ptr[idx]):(msg_.item_ptr[idx+1]-msg_.item_ptr[idx]);
	memcpy(buffer,msg_.item_data+msg_.item_ptr[idx],len);
	if (msg_.item_type[idx]==STRING) {
		len--;
	}
	return len;
}
void ATS::util::Msg::copyMsg(Msg &msg)
{
	idx_ = msg.idx_;
	memcpy((uint8_t *)(&msg_),(uint8_t *)(&(msg.msg_)), sizeof(msg_));
}


// max item number is 128
// max itembuffer size is 4096
// return size of raw a message decoded
int
ATS::util::Msg::deSerial (int datalen, std::uint8_t *r_buffer) {
	std::uint16_t idx = 0;
	std::uint8_t f1 = *(r_buffer+idx);	idx++;
	std::uint8_t f2 = *(r_buffer+idx);	idx++;
	std::uint8_t * res = msg_.item_data;
	if (f1=='J' && f2=='X') {
		msg_.item_num = 0;
		std::uint16_t len, totallen = *((std::uint16_t *)(r_buffer+idx));	idx += 2;
		std::uint8_t t;
		while (idx<totallen) {
			t =*(r_buffer+idx);	idx++;
			switch (t) {
			case STRING:
				len = *((std::uint16_t *)(r_buffer+idx));	idx += 2;
				memcpy(res,(r_buffer+idx),len);		idx += len;
				*(res+len) = '\0';
				msg_.item_type[msg_.item_num] = STRING;
				msg_.item_ptr[msg_.item_num] = res-msg_.item_data;
				res += (len+1);
				msg_.item_num = msg_.item_num + 1;
				break;
			case INTEGER:
			case LONG_t:
			case DOUBLE_t:
			case BOOL_t:
				len = *(r_buffer+idx);	idx++;
				memcpy(res,(r_buffer+idx),len);		idx += len;
				msg_.item_type[msg_.item_num] = t;
				msg_.item_ptr[msg_.item_num] = res-msg_.item_data;
				res += len;
				msg_.item_num = msg_.item_num + 1;
				break;
			case BYTEARR:
				len = *((std::uint16_t *)(r_buffer+idx));	idx += 2;
				memcpy(res,(r_buffer+idx),len);			idx += len;
				msg_.item_type[msg_.item_num] = BYTEARR;
				msg_.item_ptr[msg_.item_num] = res-msg_.item_data;
				res += len;
				msg_.item_num = msg_.item_num + 1;
				break;
			}
		}
// printf("total data len %d  decode len %d  item num %d\n",datalen,idx,msg_.item_num);
		// set message type
		memcpy((uint8_t *)(&msgType),msg_.item_data,_TypeSize[INTEGER]);
		idx_ = res-msg_.item_data;

		for (int i=0;i<(datalen-idx);i++)
			*(r_buffer+i) = *(r_buffer+i+idx);
		return  datalen - idx;

	}
	return -1;
}


// six data types supported
// integer 4 bytes
// long 8 bytes
// double 8 bytes
// string
// boolean 1 byte
// byte array

// for byte[], first two bytes are length
bool
ATS::util::Msg::add( std::uint8_t type, std::uint8_t item[], int len) {

	if (type == STRING) {
			*(msg_.item_data+idx_) = STRING;	idx_++;
			std::uint8_t * str = item;
			std::uint16_t len = strlen((char *)str);
			memcpy(msg_.item_data+idx_,(std::uint8_t *)(&len),2); idx_ += 2;
			memcpy(msg_.item_data+idx_,str,len);	idx_ += len;
	}
	else if (type == INTEGER) {
			*(msg_.item_data+idx_) = INTEGER;	idx_++;
			*(msg_.item_data+idx_) = _TypeSize[INTEGER];	idx_++;
			std::uint8_t * intval = item;
			memcpy(msg_.item_data+idx_,intval,_TypeSize[INTEGER]); idx_ += _TypeSize[INTEGER];
	}
	else if (type == LONG_t) {
			*(msg_.item_data+idx_) = LONG_t;	idx_++;
			*(msg_.item_data+idx_) = _TypeSize[LONG_t];	idx_++;
			std::uint8_t * longval = item;
			memcpy(msg_.item_data+idx_,longval,_TypeSize[LONG_t]); idx_ += _TypeSize[LONG_t];
	}
	else if (type == DOUBLE_t) {
			*(msg_.item_data+idx_) = DOUBLE_t;	idx_++;
			*(msg_.item_data+idx_) = _TypeSize[DOUBLE_t];	idx_++;
			std::uint8_t * douval = item;
			memcpy(msg_.item_data+idx_,douval,_TypeSize[DOUBLE_t]); idx_ += _TypeSize[DOUBLE_t];
	}
	else if (type == BOOL_t) {
			*(msg_.item_data+idx_) = BOOL_t;	idx_++;
			*(msg_.item_data+idx_) = _TypeSize[BOOL_t];	idx_++;
			std::uint8_t * bval = item;
			memcpy(msg_.item_data+idx_,bval,_TypeSize[BOOL_t]); idx_ += _TypeSize[BOOL_t];
	}
	else if (type == BYTEARR) {
			*(msg_.item_data+idx_) = BYTEARR;	idx_++;
			*(msg_.item_data+idx_) = _TypeSize[BYTEARR];	idx_++;
			memcpy(msg_.item_data+idx_,(std::uint8_t *)(&len),2); idx_ += 2;
			memcpy(msg_.item_data+idx_,item,len); idx_ += len;
	}
	else {
			return false;
	}

	memcpy(msg_.item_data+2,(std::uint8_t *)(&idx_),2);
	return true;
}

bool
ATS::util::Msg::addInteger(std::int32_t intval){
	return add(INTEGER,(std::uint8_t *)(&intval), _TypeSize[INTEGER]);
}
bool
ATS::util::Msg::addString(std::string strval){
	return add(STRING,(std::uint8_t *)(strval.c_str()), strval.length());
}
bool
ATS::util::Msg::addLong(std::int64_t longval){
	return add(LONG_t,(std::uint8_t *)(&longval), _TypeSize[LONG_t]);
}
bool
ATS::util::Msg::addDobule(double doubval){
	return add(DOUBLE_t,(std::uint8_t *)(&doubval), _TypeSize[DOUBLE_t]);
}
bool
ATS::util::Msg::addBool(bool bollval)
{
	return add(BOOL_t,(std::uint8_t *)(&bollval), _TypeSize[BOOL_t]);
}
bool
ATS::util::Msg::addByteArray(std::uint8_t * arr, int len)
{
	return add(BYTEARR,arr,len);
}





