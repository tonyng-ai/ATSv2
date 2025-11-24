/*
 * SysInfo.cpp
 *
 *  Created on: Apr 21, 2020
 *      Author: JX
 */

#include "SysInfo.h"

namespace ATS {

SysInfo::SysInfo() :
	_triggerPort{0}
{

}

bool
SysInfo::isNull()
{
	return _triggerPort==0;
}

void
SysInfo::set(std::string ip, std::int32_t port)
{
	_triggerIP = ip;
	_triggerPort = port;
}

} /* namespace ATS */
