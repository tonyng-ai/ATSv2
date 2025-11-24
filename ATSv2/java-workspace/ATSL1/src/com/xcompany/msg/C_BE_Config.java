package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class C_BE_Config {

	public C_BE_Config() {
		_msg = new TCPmsg(MessageCode.C_BE_Config);
	}

	public TCPmsg _msg;
	
	public void code() {
		_msg.clear();
		_msg.add(_sysID);
		_msg.add(_status_report_intv);
		_msg.add(_be_code);
	}
	
	public void decode() {
		_sysID=   (Integer)_msg._items_[0];
		_status_report_intv =   (Integer)_msg._items_[1];
		_be_code =   (Integer)_msg._items_[2];
	}
	
	public int _sysID = 0;
	public int _status_report_intv;
	public int _be_code = 0;
}
