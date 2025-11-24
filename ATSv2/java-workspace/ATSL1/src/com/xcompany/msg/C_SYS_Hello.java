package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class C_SYS_Hello {

	public C_SYS_Hello() {
		_msg = new TCPmsg(MessageCode.C_SYS_Hello);
	}

	public TCPmsg _msg;
	
	public void code() {
		_msg.clear();
		_msg.add(_sysID);

	}
	
	public void decode() throws Exception  {
		_sysID=   		(Integer)_msg._items_[0];
		
	}
	
	
	
	public int _sysID = 0;
}
