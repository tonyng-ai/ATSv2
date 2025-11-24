/*
 * SysInfo.h
 *
 *  Created on: Apr 21, 2020
 *      Author: JX
 */

#ifndef SRC_DB_SYSINFO_H_
#define SRC_DB_SYSINFO_H_

#include <cstdint>
#include <string>

namespace ATS {

class SysInfo {
public:
	SysInfo();

	bool isNull();
	void set(std::string ip, std::int32_t port);

	std::string		_triggerIP;
	std::int32_t	_triggerPort;

};

} /* namespace ATS */

#endif /* SRC_DB_SYSINFO_H_ */
