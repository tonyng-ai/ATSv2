/*
 * Globle.cpp
 *
 *  Created on: Apr 22, 2020
 *      Author: JX
 */
#include "server/cppinterface.h"
#include "ATSL2.h"
#include "Logger.h"
#include "db/ats1/ATSTOMapping.h"

	// --------- system values -----------------------------
	std::int32_t _atsID_;
	std::int32_t _SysID_;

	ATS::Logger	* _log_;

	ATS::util::IClient * _atsL1_;
	ATS::ATSTOMapping  _ats1_mapping_;

	ATS::ATSL2  _atsL2_;

	std::mutex 		atsL2_main_lock;
	std::condition_variable atsL2_main_cv;



	// ------------------------------------
	std::int64_t getTime_ms() {
#ifdef _WIN32
		std::chrono::system_clock::time_point now = std::chrono::system_clock::now();
		std::chrono::system_clock::time_point now2 = std::chrono::system_clock::from_time_t(0);
		auto ms = std::chrono::duration_cast<std::chrono::milliseconds>(now - now2);
		return ms.count();
#else
	    std::chrono::microseconds now =
		std::chrono::duration_cast<std::chrono::microseconds>(
			std::chrono::high_resolution_clock::now() -std::chrono::high_resolution_clock::from_time_t(0) ) ;
	    return now.count()/1000;
#endif
	}
