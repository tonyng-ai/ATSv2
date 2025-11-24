package com.xcompany.msg;

import java.util.Hashtable;

import com.xcompany.util.TCPmsg;

public abstract class C_SYS_Order {
	public C_SYS_Order() {
	}

	public TCPmsg _msg;
	
	public void code() {
		_msg.clear();
		_msg.add(_tuID);
		_msg.add(_sysID);
		_msg.add(_fix_acc);
		_msg.add(_direction);
		_msg.add(_futureYear);
		_msg.add(_futureMonth);
		_msg.add(_orderID);
		_msg.add(_underlyingType);
		_msg.add(_quantity);
		_msg.add(_price);
		_msg.add(_auxprice);
		_msg.add(_currency);
		_msg.add(_buysell);
		_msg.add(_orderType);
		_msg.add(_exchangeName);
		_msg.add(_futureDay);
		_msg.add(_expireDT);
		_msg.add(_symbol);
		_msg.add(_quantity_rate);
		_msg.add(_basetime);
		_msg.add(_num_digit);
		_msg.add(extras.size());
		for ( String key : extras.keySet()) {
			_msg.add(key);
			_msg.add(extras.get(key));
		}
	}
	
	public void decode() {
		_tuID =   		(String)_msg._items_[0];
		_sysID =   		(Integer)_msg._items_[1];
		_fix_acc=  	 (String)_msg._items_[2];
		_direction=   	 (Integer)_msg._items_[3];
		_futureYear=   	 (Integer)_msg._items_[4];
		_futureMonth=    (Integer)_msg._items_[5];
		_orderID =   		(Long)_msg._items_[6];
		_underlyingType= (Integer)_msg._items_[7];
		_quantity =   	  (Double)_msg._items_[8];
		_price=   		  (Double)_msg._items_[9];
		_auxprice =   	  (Double)_msg._items_[10];
		_currency =   	  (String)_msg._items_[11];
		_buysell=   	 (Integer)_msg._items_[12];
		_orderType=      (Integer)_msg._items_[13];
		_exchangeName =   (String)_msg._items_[14];
		_futureDay=      (Integer)_msg._items_[15];
		_expireDT =   		(Long)_msg._items_[16];
		_symbol =   	  (String)_msg._items_[17];
		_quantity_rate=      (Double)_msg._items_[18];
		_basetime =   		(Long)_msg._items_[19];
		_num_digit =   		(Integer)_msg._items_[20];
		
		int i = (Integer)_msg._items_[21];
		for (int k=0;k<i;k++) {
			extras.put((String)_msg._items_[22+k*2], (String)_msg._items_[22+k*2+1]);
		}
	}
	
	// TUnit ID
	public String	_tuID;
	public int		_sysID;
	public String 	_fix_acc = null;		// fix tag 1
	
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
	
	public String	_currency;
	public int		_buysell;
	public int		_orderType;
	public String	_exchangeName;
	
	public int		_futureDay;
	public long		_expireDT;
	
	public String	_symbol;
	public double	_quantity_rate;
	public long		_basetime;
	public int		_num_digit=4;
	
	public Hashtable<String,String> extras = new Hashtable<String,String>();
	
}
