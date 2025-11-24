package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class Z_FixC_Send {

	public Z_FixC_Send() {
		_msg = new TCPmsg(MessageCode.Z_FixC_Send);
	}

	public TCPmsg _msg;

	public void code() {
		_msg.clear();
		_msg.add(_fixcID);
		_msg.add(_tuID);
		_msg.add(_orderID);
		_msg.add(_request_type);
		
	}
	
	public void decode() throws Exception  {
		_fixcID=   		(Integer)_msg._items_[0];
		_tuID=   		(String)_msg._items_[1];
		_orderID=   	(String)_msg._items_[2];
		_request_type=   (Integer)_msg._items_[3];
	}
	
	public int _fixcID = 0;
	public String _tuID = null;
	public String _orderID = null;
	public int	_request_type = 0; 	
}
