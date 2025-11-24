/*
 * Logger.cpp
 *
 *  Created on: May 8, 2020
 *      Author: JX
 */

#include "Logger.h"

ATS::Logger::Logger() {
	  logfile.open ("ATSL2.log",std::ios::app);

}
ATS::Logger::~Logger() {
	logfile.close();
}

void
ATS::Logger::error(std::string errStr)
{
	printf("ERROR: %s\n",errStr.c_str());
	logfile << "ERROR: " << errStr << "\n";
	logfile.flush();
}
void
ATS::Logger::info(std::string str)
{
	printf("INFO: %s\n",str.c_str());
	logfile << "INFO: " << str << "\n";
	logfile.flush();
}

void
ATS::Logger::error(char * errStr)
{
	printf("ERROR: %s\n",errStr);
	logfile << "ERROR: " << errStr << "\n";
	logfile.flush();
}
void
ATS::Logger::info(char * str)
{
	printf("INFO: %s\n",str);
	logfile << "INFO: " << str << "\n";
	logfile.flush();
}

void
ATS::Logger::error(const char * errStr)
{
	printf("ERROR: %s\n",errStr);
	logfile << "ERROR: " << errStr << "\n";
	logfile.flush();
}
void
ATS::Logger::info(const char * str)
{
	printf("INFO: %s\n",str);
	logfile << "INFO: " << str << "\n";
	logfile.flush();
}

