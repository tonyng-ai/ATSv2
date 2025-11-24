package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class Z_FixC_Error {

	public Z_FixC_Error() {
		_msg = new TCPmsg(MessageCode.Z_FixC_Error);
	}

	public TCPmsg _msg;

	public void code() {
		_msg.clear();
		_msg.add(_fixcID);
		_msg.add(_error);
		_msg.add(_error_type);
		_msg.add(_MsgType);
		_msg.add(_SeqNum);
		_msg.add(_fix_msg);
	}
	
	public void decode() throws Exception  {
		_fixcID=   		(Integer)_msg._items_[0];
		_error=   		(String)_msg._items_[1];
		_error_type=   	(Integer)_msg._items_[2];
		_MsgType=		(String)_msg._items_[3];
		_SeqNum=		(Long)_msg._items_[4];
		_fix_msg=		(String)_msg._items_[5];
	}
	
	public int _fixcID = 0;
	public String _error = null;
	public int	_error_type = 0; 	// zero is unknown
	public String _MsgType = null;
	public long _SeqNum = 0;
	public String _fix_msg = null;

}
