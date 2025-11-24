/*
 * NullCmd.h
 *
 *  Created on: Apr 18, 2020
 *      Author: JX
 */

#ifndef SRC_ATS_PROC_NULLCMD_H_
#define SRC_ATS_PROC_NULLCMD_H_

#include "Cmd.h"

namespace ATS {

class NullCmd: public Cmd {
public:
	NullCmd();
	virtual ~NullCmd();
};

} /* namespace ATS */

#endif /* SRC_ATS_PROC_NULLCMD_H_ */
