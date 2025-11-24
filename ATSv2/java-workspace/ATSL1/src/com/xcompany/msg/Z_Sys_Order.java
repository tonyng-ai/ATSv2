package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class Z_Sys_Order {

	public Z_Sys_Order() {
		_msg = new TCPmsg(MessageCode.Z_SYS_Order);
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
		_msg.add(_reportLevel);
		_msg.add(_status);
		_msg.add(_lastSTP);
		_msg.add(_quantity);
		_msg.add(_price);
		_msg.add(_auxprice);
		_msg.add(_execquantity);
		_msg.add(_execprice);
		_msg.add(_avgprice);
		_msg.add(_cumquantity);
		_msg.add(_serverOrderID);
		_msg.add(_execID);
		_msg.add(_sPosition);
		_msg.add(_cPosition);
		_msg.add(_text);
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
		_reportLevel =   (Integer)_msg._items_[9];
		_status =   	 (Integer)_msg._items_[10];
		_lastSTP =   		(Long)_msg._items_[11];
		_quantity =   	  (Double)_msg._items_[12];
		_price=   		  (Double)_msg._items_[13];
		_auxprice =   	  (Double)_msg._items_[14];
		_execquantity=    (Double)_msg._items_[15];
		_execprice=   	  (Double)_msg._items_[16];
		_avgprice=   	  (Double)_msg._items_[17];
		_cumquantity=   	(Double)_msg._items_[18];
		_serverOrderID=   	(String)_msg._items_[19];
		_execID=   			(String)_msg._items_[20];
		_sPosition=    (Double)_msg._items_[21];
		_cPosition=   	  (Double)_msg._items_[22];
		_text=   (String)_msg._items_[23];
		
	}
	
	public int 		_sysID = 0;
	public long		_symbolID;
	public long		_strategyID;
	public int		_accountID;
	public int		_direction;
	public int 		_futureYear = 0;
	public int		_futureMonth = 0;
	
	// Order ID
	public long		_orderID;			// backend order ID
	public int		_underlyingType;
	
	public int 		_reportLevel;		// 0 status only
										// 1 order correction
										// 2 exec report
										// 3
		
	public int		 _status = 0;
	public long		_lastSTP = 0;

	// Order info
	public double	_quantity;
	public double	_price;
	public double	_auxprice;
	
	public double	_execquantity;
	public double	_execprice;
	
	public double 	_avgprice;
	public double	_cumquantity;
	
	public String	_serverOrderID="";
	
	public String	_execID="";
	
	public double	_sPosition;
	public double 	_cPosition;

	public String	_text = null;			// fix tag 58
}
