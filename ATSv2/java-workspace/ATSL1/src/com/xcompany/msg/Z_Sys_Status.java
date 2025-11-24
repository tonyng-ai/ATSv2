package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class Z_Sys_Status {
	
	public Z_Sys_Status() {
		_msg = new TCPmsg(MessageCode.Z_Sys_Status);
	}

	public TCPmsg _msg;

	public void code() {
		_msg.clear();
		_msg.add(_sysID);
		_msg.add(_status);
		_msg.add(_report_intv);
		_msg.add(_tu_queue_size);
		_msg.add(_memoryUsedM);
		_msg.add(_memoryAvaM);
		_msg.add(_sys_build);
		_msg.add(_fix_status);
		
	}
	
	public void decode() throws Exception  {
		_sysID=   		(Integer)_msg._items_[0];
		_status=   		(Integer)_msg._items_[1];
		_report_intv=   (Integer)_msg._items_[2];
		_tu_queue_size=   	(Integer)_msg._items_[3];
		_memoryUsedM=   (Long)_msg._items_[4];
		_memoryAvaM=   	(Long)_msg._items_[5];
		_sys_build=   (Integer)_msg._items_[6];
		_fix_status=   	(Integer)_msg._items_[7];
		
	}
	
	public int _sysID = 0;
	public int _status = 0;
	public int _report_intv = 0;
	public int _tu_queue_size = 0;
	public long _memoryUsedM = 0;
	public long _memoryAvaM = 0;
	public int _sys_build = 0;
	public int _fix_status = 0;

}
