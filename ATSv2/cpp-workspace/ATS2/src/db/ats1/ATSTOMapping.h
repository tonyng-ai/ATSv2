/*
 * ATSTOMapping.h
 *
 *  Created on: Jun. 17, 2020
 *      Author: jx
 */

#ifndef SRC_DB_ATS1_ATSTOMAPPING_H_
#define SRC_DB_ATS1_ATSTOMAPPING_H_

#include <cstdint>

namespace ATS {

class ATSTOMapping {
public:
	ATSTOMapping();

	std::int32_t map_2_1[50];

	std::int32_t map_order_type[3];
	std::int32_t map_buysell_type[4];
	std::int32_t map_order_status[12];

};

}
#endif /* SRC_DB_ATS1_ATSTOMAPPING_H_ */
