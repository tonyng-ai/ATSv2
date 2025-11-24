/*
 * Cmd.cpp
 *
 *  Created on: Apr 8, 2020
 *      Author: JX
 */

#include "Cmd.h"

namespace ATS {

Cmd::Cmd() {

}

Cmd::~Cmd() {
}


bool
Cmd::isNull(){
	return _id_==0;
}

} /* namespace ATS */
