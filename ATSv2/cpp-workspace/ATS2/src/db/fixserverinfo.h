/*
 * fixserverinfo.h
 *
 *  Created on: Apr 17, 2020
 *      Author: JX
 */

#ifndef SRC_DB_FIXSERVERINFO_H_
#define SRC_DB_FIXSERVERINFO_H_

#include <string>
#include <cstdint>

namespace ATS
{
	class FixServerInfo
	{
	    public:
		FixServerInfo();

		bool isNull();

		void set(std::int32_t sessionid, std::string sessionname, std::string provider,
				std::string serverip, std::int32_t serverport, std::string beginstring,
				std::string sender, std::string traget, std::string user, std::string pwd,
				std::string startday, std::string endday, std::string starttime,
				std::string endtime, std::int32_t heartbeat);
		void setOpt(bool useGMT, bool useMS, bool alwaysreset);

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

	    bool 			_UseGMTStartEnd;
	    std::string 	_StartDay;
	    std::string 	_EndDay;
	    std::string 	_StartTime;
	    std::string 	_EndTime;

	    bool 			_UseMS = true;
	    bool 			_AlwaysReset = false;
	    std::int32_t 	_HeartBeat;
	};

}
#endif /* SRC_DB_FIXSERVERINFO_H_ */
