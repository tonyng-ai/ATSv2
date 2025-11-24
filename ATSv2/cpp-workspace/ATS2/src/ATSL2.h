/*
 * ATSL2.h
 *
 *  Created on: Apr 21, 2020
 *      Author: JX
 */

#ifndef SRC_ATSL2_H_
#define SRC_ATSL2_H_

#include "db/DBManager.h"
#include "ats/Manager.h"

namespace ATS {

class ATSL2 {
public:
	ATSL2();

	std::int32_t _reportIntv;

	void init_atsL1();

	DBManager _dbm;
	Manager _dm;

};

} /* namespace ATS */

#endif /* SRC_ATSL2_H_ */
