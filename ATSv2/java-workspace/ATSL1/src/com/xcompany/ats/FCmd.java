package com.xcompany.ats;

import com.xcompany.msg.Z_FixC_Order;

// FIX client order report command
public class FCmd {

	public int _cmd;
	public Z_FixC_Order _orderreport;
	
	public static FCmd create(int action, Z_FixC_Order orderreport) {
		FCmd cmd = new FCmd();
		cmd._orderreport = orderreport;	
		cmd._cmd = action;
		return cmd;
	}
}
