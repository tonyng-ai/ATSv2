package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class Z_FixC_Status {

	public Z_FixC_Status() {
		_msg = new TCPmsg(MessageCode.Z_FixC_Status);
	}

	public TCPmsg _msg;

	public void code() {
		_msg.clear();
		_msg.add(_fixcID);
		_msg.add(_status);
		_msg.add(_memoryUsedM);
		_msg.add(_memoryAvaM);
		
	}
	
	public void decode() throws Exception  {
		_fixcID=   		(Integer)_msg._items_[0];
		_status=   		(Integer)_msg._items_[1];
		_memoryUsedM=   (Long)_msg._items_[2];
		_memoryAvaM=   	(Long)_msg._items_[3];
		
	}
	
	public int _fixcID = 0;
	public int _status = 0;
	public long _memoryUsedM = 0;
	public long _memoryAvaM = 0;
}
