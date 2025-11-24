package com.xcompany.fixclient;

import java.util.Hashtable;

public class FixOrder {
	private String _id = null;
	public String getID() {
		return _id!=null?_id:(_id=_orderID+"."+_underlyingType);
	}

	public String 	_tuID = null;
	
	// Order ID
	public long		_orderID;			// backend order ID
	public int		_underlyingType;
	
	public boolean	_fixReport = false;
	
	// ------------------- from system ----------------------
	
	public int 		_futureYear = 0;
	public int		_futureMonth = 0;
	public int		_Direction = 0;
	
	public String 	_fix_acc = null;		// fix tag 1
	

	// Order info
	public double	_quantity;
	public double	_price;				// fix tag 44
	public double	_auxprice;			// fix tag 99
	
	public String	_currency;
	public int		_buysell;
	public int		_orderType;
	public String	_exchangeName;
	
	public int		_futureDay;
		
	public long		_expireDT;
	
	
	public String 	_lastClientID;

	public String	_symbol;
	public double	_quantity_rate;
	public long		_basetime;
	
	// ---------------------- from server ------------------------
	
	public double	_execquantity;	// fix tag 32
	public double	_execprice;		// fix tag 31
	
	public double	_Rquantity;		// fix tag 38
	
	public double 	_avgprice;		// fix tag 6
	public double	_cumquantity;		// fix tag 14
	
	public String	_serverOrderID;	// fix tag 37
	
	public String	_origClientID;
	
	public String	_execID;			// fix tag 17
	
	public char		_orderStatus;	// fix tag 39
	public char 	_side;
	public double  	_leaveQuantity;	// fix tag 151
	
	public String   _execType = null;		// fix tag 150
	public String	_execRefID = null;		// fix tag 19
	
	public String   _execTransType = null;	// fix tag 20
	public String	_text = null;		// fix tag 58
	
	public Hashtable<String,String> extras = new Hashtable<String,String>();
	
	public void reset() {
		_id = _tuID = _currency = _exchangeName = _lastClientID = _symbol = _serverOrderID = null;
		_origClientID = _execID = _execType = _execRefID = _execTransType = _text = null;
		extras.clear();
		_side = _orderStatus = 0;
		_orderID = _underlyingType  = _futureYear  = _futureMonth  = _Direction  =  0;
		_quantity = _price  = _auxprice  = _execquantity =  _execprice = _Rquantity  = 0;
		_avgprice  =_cumquantity   = _leaveQuantity  = _quantity_rate =  0;
		_expireDT = _basetime  =  _buysell  =  _orderType = _futureDay   = 0;
		
		extras.clear();
	}
}

