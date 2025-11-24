/*
 * Logger.h
 *
 *  Created on: May 8, 2020
 *      Author: JX
 */

#ifndef SRC_LOGGER_H_
#define SRC_LOGGER_H_

#include <string>
#include <iostream>
#include <fstream>

namespace ATS {

class Logger {
public:
	Logger();
	~Logger();


	void error(std::string errStr);
	void info(std::string errStr);

	void error(char * errStr);
	void error(const char * errStr);
	void info(char * errStr);
	void info(const char * errStr);

private:
	  std::ofstream logfile;
};

}
#endif /* SRC_LOGGER_H_ */
