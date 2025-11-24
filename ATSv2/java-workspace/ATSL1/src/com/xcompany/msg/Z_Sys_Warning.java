package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class Z_Sys_Warning {

	public Z_Sys_Warning() {
		_msg = new TCPmsg(MessageCode.Z_SYS_Warning);
	}

	public TCPmsg _msg;

	public void code() {
		_msg.clear();
		_msg.add(_sysID);
		_msg.add(_symbolID);
		_msg.add(_strategyID);
		_msg.add(_accountID);
		_msg.add(_direction);
		_msg.add(_futureYear);
		_msg.add(_futureMonth);
		_msg.add(_orderID);
		_msg.add(_underlyingType);
		_msg.add(_errorCode);
		_msg.add(_text);
		_msg.add(_quantity);
		_msg.add(_sym_pos);
		_msg.add(_cur_pos);
		
	}
	
	public void decode() throws Exception  {
		_sysID=   		(Integer)_msg._items_[0];
		_symbolID =   		(Long)_msg._items_[1];
		_strategyID =   	(Long)_msg._items_[2];
		_accountID=   	 (Integer)_msg._items_[3];
		_direction=   	 (Integer)_msg._items_[4];
		_futureYear=   	 (Integer)_msg._items_[5];
		_futureMonth=    (Integer)_msg._items_[6];
		_orderID =   		(Long)_msg._items_[7];
		_underlyingType= (Integer)_msg._items_[8];
		_errorCode =   (Integer)_msg._items_[9];
		_text =   	 (String)_msg._items_[10];
		_quantity =   	  (Double)_msg._items_[11];
		_sym_pos=   		  (Double)_msg._items_[12];
		_cur_pos =   	  (Double)_msg._items_[13];
	}
	
	public int _sysID = 0;
	public long		_symbolID;
	public long		_strategyID;
	public int		_accountID;
	public int		_direction;
	public int 		_futureYear = 0;
	public int		_futureMonth = 0;
	
	// Order ID
	public long		_orderID;			// backend order ID
	public int		_underlyingType;
	
	public int 		_errorCode;		

	public String	 _text = null;
	
	// other info
	public double	_quantity;
	public double	_sym_pos;
	public double	_cur_pos;
	
}
