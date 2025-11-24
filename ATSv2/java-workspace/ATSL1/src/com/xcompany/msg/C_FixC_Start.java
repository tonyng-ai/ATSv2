package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

// cmd from FIX part asking for session info
public class C_FixC_Start {
	
	public C_FixC_Start() {
		_msg = new TCPmsg(MessageCode.C_FixC_Start);
	}

	public TCPmsg _msg;
	
	public void code() {
		// just a command, no coding
	}
	
	public void decode() {
		//just a command, no decoding 
	}
}
