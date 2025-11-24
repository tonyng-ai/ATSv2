/*
 * fixserverinfo.cpp
 *
 *  Created on: Apr 17, 2020
 *      Author: JX
 */
#include "fixserverinfo.h"

namespace ATS {

FixServerInfo::FixServerInfo() :
		_serverPort{0},
		_UseGMTStartEnd{false},
		_UseMS{true},
		_AlwaysReset{false}
{

}
bool
FixServerInfo::isNull()
{
	return _serverPort==0;
}
void
FixServerInfo::set(std::int32_t sessionid, std::string sessionname, std::string provider,
				std::string serverip, std::int32_t serverport, std::string beginstring,
				std::string sender, std::string target, std::string user, std::string pwd,
				std::string startday, std::string endday, std::string starttime,
				std::string endtime, std::int32_t heartbeat)
{
	_sessionID = sessionid;
	_sessionName = sessionname;
	_providerclass = provider;
	_serverIP = serverip;
	_serverPort = serverport;
	_BeginSstring = beginstring;
	_SenderCompID = sender;
	_TargetCompID = target;
	_LoginName = user;
	_LoginPWD = pwd;
	_StartDay = startday;
	_EndDay = endday;
	_StartTime = starttime;
	_EndTime = endtime;
	_HeartBeat = heartbeat;
}
void
FixServerInfo::setOpt(bool useGMT, bool useMS, bool alwaysreset)
{
	_UseGMTStartEnd = useGMT;
	_UseMS = useMS;
	_AlwaysReset = alwaysreset;
}


}
