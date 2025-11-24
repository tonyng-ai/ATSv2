package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class Z_FixC_OrderErr {

	public Z_FixC_OrderErr() {
		_msg = new TCPmsg(MessageCode.Z_FixC_OrderErr);
	}

	public TCPmsg _msg;

	public void code() {
		_msg.clear();
		_msg.add(_fixcID);
		_msg.add(_tuID);
		_msg.add(_orderID);
		_msg.add(_MsgType);
		_msg.add(_error);
		_msg.add(_error_type);
		
	}
	
	public void decode() throws Exception  {
		_fixcID=   		(Integer)_msg._items_[0];
		_tuID=   		(String)_msg._items_[1];
		_orderID=   	(String)_msg._items_[2];
		_MsgType=   		(String)_msg._items_[3];
		_error=   		(String)_msg._items_[4];
		_error_type=   		(Integer)_msg._items_[5];
	}
	
	public int _fixcID = 0;
	public String _tuID = null;
	public String _orderID = null;
	public String _MsgType = null;
	public String _error = null;
	public int _error_type = 0;
}
