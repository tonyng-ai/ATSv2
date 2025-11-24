package com.xcompany.ats.backend;

import com.xcompany.log.Log;
import com.xcompany.msg.Z_Sys_Error;
import com.xcompany.msg.Z_Sys_Order;
import com.xcompany.msg.Z_Sys_Warning;

public class ToDB {
	// report order status
	public static void reportOrder(Z_Sys_Order rep ) {
		MSGserver.sendBackend(rep._msg,true);
		Log.log("Report Order",rep._orderID,":",rep._underlyingType,"report-level",rep._reportLevel,"order status",rep._status);
	}
	
	// report order status
	public static void reportError(Z_Sys_Error rep ) {
		MSGserver.sendBackend(rep._msg,true);
		Log.log("Report Order error",rep._orderID,":",rep._underlyingType);
	}
	
	// report warning
	public static void reportWarning(Z_Sys_Warning rep ) {
		MSGserver.sendBackend(rep._msg,true);
		Log.log("Report Order warning",rep._orderID,":",rep._underlyingType);
	}
	
	// query current unit and position

}
