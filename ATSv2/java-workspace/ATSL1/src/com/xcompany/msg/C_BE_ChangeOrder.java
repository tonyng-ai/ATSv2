package com.xcompany.msg;

import java.util.Hashtable;

import com.xcompany.util.TCPmsg;

public class C_BE_ChangeOrder {

	public C_BE_ChangeOrder() {
		_msg = new TCPmsg(MessageCode.C_BE_ReplaceOrder);
	}
	
	public TCPmsg _msg;
	
	public void code() {
		_msg.clear();
		_msg.add(_beID);
		_msg.add(_symbolID);
		_msg.add(_strategyID);
		_msg.add(_accountID);
		_msg.add(_direction);
		_msg.add(_futureYear);
		_msg.add(_futureMonth);
		_msg.add(_orderID);
		_msg.add(_underlyingType);
		_msg.add(_quantity);
		_msg.add(_price);
		_msg.add(_auxprice);
		_msg.add(_expireTime);
		_msg.add(extras.size());
		for ( String key : extras.keySet()) {
			_msg.add(key);
			_msg.add(extras.get(key));
		}
	}
	
	public void decode() {
		_beID=   (Integer)_msg._items_[0];
		_symbolID =   		(Long)_msg._items_[1];
		_strategyID =   	(Long)_msg._items_[2];
		_accountID=   	 (Integer)_msg._items_[3];
		_direction=   	 (Integer)_msg._items_[4];
		_futureYear=   	 (Integer)_msg._items_[5];
		_futureMonth=    (Integer)_msg._items_[6];
		_orderID =   		(Long)_msg._items_[7];
		_underlyingType= (Integer)_msg._items_[8];
		_quantity =   	  (Double)_msg._items_[9];
		_price=   		  (Double)_msg._items_[10];
		_auxprice =   	  (Double)_msg._items_[11];
		_expireTime=     (Integer)_msg._items_[12];
		int i = (Integer)_msg._items_[13];
		for (int k=0;k<i;k++) {
			extras.put((String)_msg._items_[14+k*2], (String)_msg._items_[14+k*2+1]);
		}
	}
	
	public int _beID = 0;
	// TUnit ID
	public long		_symbolID;
	public long		_strategyID;
	public int		_accountID;
	public int		_direction;
	public int 		_futureYear = 0;
	public int		_futureMonth = 0;
	
	// Order ID
	public long		_orderID;			// backend order ID
	public int		_underlyingType;
	
	
	// Order info
	public double	_quantity;
	public double	_price;
	public double	_auxprice;
	
	public int		_expireTime;

	public Hashtable<String,String> extras = new Hashtable<String,String>();
}
