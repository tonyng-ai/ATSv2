package com.xcompany.fixserver;

import java.util.Vector;

import com.paritytrading.philadelphia.FIXMessage;

public class FOrder {
	
	// no more action for this order if done
	public boolean done = false; 
	
	public boolean inited = false;

	// save all received messages for this order
	public Vector<FIXMessage> inMsg = new Vector<FIXMessage>();
	// save all sent messages for this order
	public Vector<FIXMessage> outMsg = new Vector<FIXMessage>();

	public String  _symbol;				// 55
	public String _currency;			// 15
	public String _exchange;			// 100
	public char _side;					// 54
	public char _ordertype;				// 40
	
	public int _futureym=0;				// 200
	public int _futureday=  0;			// 205
	
	
	public double	_quantity = -1;		// 38
	public double	_price;				// 44
	public double	_auxprice;			// 99
	
	public double 	_avgprice;			// 6
	public double	_cumquantity; 		// 14

	public char _status;				// 39
	
	public double _lastPx;				// 31
	public double _lastqty;				// 32
	
	public long _expireTime;			// 126
	public char _timeinforce;			//59
	
	public String _tag37;
	public String _tag11 = null;
	public String _tag41 = null;
		
	// next action and when it will happen
	public Action _act = new Action();
}
