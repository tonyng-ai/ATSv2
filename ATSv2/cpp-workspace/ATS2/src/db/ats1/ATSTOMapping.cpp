/*
 * ATSTOMapping.cpp
 *
 *  Created on: Jun. 17, 2020
 *      Author: jx
 */

#include "ATSTOMapping.h"

namespace ATS {

ATSTOMapping::ATSTOMapping() {
	map_2_1[11]=0;		// forex
	map_2_1[12]=1;		// stk
	map_2_1[13]=2;		// fut

	map_2_1[21]=0;		// buy
	map_2_1[22]=1;		// sell
	map_2_1[23]=2;		// closebuy
	map_2_1[24]=3;		// closesell

	map_2_1[30]=1;		// processing		processing
	map_2_1[31]=3;		// sendto			sendTWS
	map_2_1[32]=4;		// confirmed		confirmed
	map_2_1[33]=4;		// pendingmodify   	confirmed
	map_2_1[34]=5;		// partialexec		partialexec
	map_2_1[35]=10;		// pendingcancel	pendingcancel
	map_2_1[36]=11;		// partialexecutedcancelled		...
	map_2_1[37]=6;		// executed			executed
	map_2_1[38]=7;		// cancelled		cancelled
	map_2_1[39]=8;		// error			error
	map_2_1[40]=0;		// initlized		new
	map_2_1[41]=10;		// other			other

	map_order_type[0]=11;
	map_order_type[1]=12;
	map_order_type[2]=13;

	map_buysell_type[0]=21;
	map_buysell_type[1]=22;
	map_buysell_type[2]=23;
	map_buysell_type[3]=24;

	map_order_status[0]=40;
	map_order_status[1]=30;
	map_order_status[2]=30;
	map_order_status[3]=31;
	map_order_status[4]=32;
	map_order_status[5]=34;
	map_order_status[6]=37;
	map_order_status[7]=38;
	map_order_status[8]=39;
	map_order_status[9]=41;
	map_order_status[10]=35;
	map_order_status[11]=36;
}


}
