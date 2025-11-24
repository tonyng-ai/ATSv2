package com.xcompany.ats;

import com.xcompany.msg.C_BE_CancelOrder;
import com.xcompany.msg.C_BE_ChangeOrder;
import com.xcompany.msg.C_BE_NewOrder;
import com.xcompany.msg.MessageCode;

// command from upper layer
public class TCmd {

	public int _cmd;
	public C_BE_NewOrder _neworder;
	public C_BE_ChangeOrder _changeorder;
	public C_BE_CancelOrder _cancelorder;
	
	public static TCmd create(C_BE_NewOrder neworder) {
		TCmd tcmd = new TCmd();
		tcmd._neworder = neworder;	
		tcmd._cmd = MessageCode.C_BE_NewOrder;
		return tcmd;
	}
	public static TCmd create(C_BE_ChangeOrder chgorder) {
		TCmd tcmd = new TCmd();
		tcmd._changeorder = chgorder;	
		tcmd._cmd = MessageCode.C_BE_ReplaceOrder;
		return tcmd;
	}
	public static TCmd create(C_BE_CancelOrder canorder) {
		TCmd tcmd = new TCmd();
		tcmd._cancelorder = canorder;	
		tcmd._cmd = MessageCode.C_BE_CancelOrder;
		return tcmd;
	}
}
