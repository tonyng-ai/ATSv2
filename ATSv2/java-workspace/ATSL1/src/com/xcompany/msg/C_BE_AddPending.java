package com.xcompany.msg;

import java.util.Hashtable;

import com.xcompany.util.TCPmsg;

public class C_BE_AddPending {
	public C_BE_AddPending() {
		_msg = new TCPmsg(MessageCode.C_BE_Add_Pending);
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
		_msg.add(_currency);
		_msg.add(_buysell);
		_msg.add(_orderType);
		_msg.add(_exchangeName);
		_msg.add(_futureDay);
		_msg.add(_pcFlag);
		_msg.add(_parentChildKey);
		_msg.add(_range);
		_msg.add(_baseTime);
		_msg.add(_expireTime);
		_msg.add(_avgprice);
		_msg.add(_cumquantity);
		_msg.add(_status);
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
		_currency =   	  (String)_msg._items_[12];
		_buysell=   	 (Integer)_msg._items_[13];
		_orderType=      (Integer)_msg._items_[14];
		_exchangeName =   (String)_msg._items_[15];
		_futureDay=      (Integer)_msg._items_[16];
		_pcFlag=    	 (Integer)_msg._items_[17];
		_parentChildKey =   (Long)_msg._items_[18];
		_range =  		  (Double)_msg._items_[19];
		_baseTime =   		(Long)_msg._items_[20];
		_expireTime=     (Integer)_msg._items_[21];
		_avgprice=     (Double)_msg._items_[22];
		_cumquantity=     (Double)_msg._items_[23];
		_status=    	 (Integer)_msg._items_[24];
		int i = (Integer)_msg._items_[25];
		for (int k=0;k<i;k++) {
			extras.put((String)_msg._items_[26+k*2], (String)_msg._items_[26+k*2+1]);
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
	
	public String	_currency;
	public int		_buysell;
	public int		_orderType;
	public String	_exchangeName;
	
	public int		_futureDay;
	
	// Order control
	public int		_pcFlag;
	public long		_parentChildKey;
	public double	_range;
	public long		_baseTime;
	public int		_expireTime;
	
	public double 	_avgprice;
	public double	_cumquantity;
	public int 		_status;
	
	public Hashtable<String,String> extras = new Hashtable<String,String>();

}
