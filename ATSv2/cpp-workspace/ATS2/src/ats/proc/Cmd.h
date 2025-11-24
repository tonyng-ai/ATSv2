/*
 * Cmd.h
 *
 *  Created on: Apr 8, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_PROC_CMD_H_
#define SRC_ATS_PROC_CMD_H_

#include <cstdint>

namespace ATS {

class Cmd {
public:
	Cmd();
	virtual ~Cmd();

	bool		isNull();

	std::uint32_t	_id_;
	void *			_cmd_;
};

} /* namespace ATS */

#endif /* SRC_ATS_PROC_CMD_H_ */
