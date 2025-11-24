package com.xcompany.msg;

import java.util.Hashtable;

import com.xcompany.util.TCPmsg;

public class Z_FixC_Order {

	public Z_FixC_Order() {
		_msg = new TCPmsg(MessageCode.Z_FixC_Order);
	}

	public TCPmsg _msg;

	public void code() {
		_msg.clear();
		_msg.add(_fixcID);
		_msg.add(_tuID);
		_msg.add(_orderID);
		_msg.add(_MsgType);
		_msg.add(_fix_acc);
		_msg.add(_price);
		_msg.add(_auxprice);
		_msg.add(_execquantity);
		_msg.add(_execprice);
		_msg.add(_Rquantity);
		_msg.add(_leaveQuantity);
		_msg.add(_avgprice);
		_msg.add(_cumquantity);
		_msg.add(_serverOrderID);
		_msg.add(_execID);
		_msg.add(_orderStatus);
		_msg.add(_execType);
		_msg.add(_execRefID);
		_msg.add(_execTransType);
		_msg.add(_text);
		//_msg.add();
		_msg.add(extras.size());
		for ( String key : extras.keySet()) {
			_msg.add(key);
			_msg.add(extras.get(key));
		}
		
	}
	
	public void decode() throws Exception  {
		_fixcID=   		(Integer)_msg._items_[0];
		_tuID=   		(String)_msg._items_[1];
		_orderID=   	(String)_msg._items_[2];
		_MsgType=   	(String)_msg._items_[3];
		_fix_acc=   	(String)_msg._items_[4];
		_price=   		(Double)_msg._items_[5];
		_auxprice=		(Double)_msg._items_[6];
		_execquantity=  (Double)_msg._items_[7];
		_execprice=   	(Double)_msg._items_[8];
		_Rquantity=   	(Double)_msg._items_[9];
		_leaveQuantity= (Double)_msg._items_[10];
		_avgprice=   	(Double)_msg._items_[11];
		_cumquantity=   (Double)_msg._items_[12];
		_serverOrderID= (String)_msg._items_[13];
		_execID=   		(String)_msg._items_[14];
		_orderStatus=   (String)_msg._items_[15];
		_execType=   (String)_msg._items_[16];
		_execRefID=   (String)_msg._items_[17];
		_execTransType=   (String)_msg._items_[18];
		_text=   (String)_msg._items_[19];
		
		int i = (Integer)_msg._items_[20];
		for (int k=0;k<i;k++) {
			extras.put((String)_msg._items_[21+k*2], (String)_msg._items_[21+k*2+1]);
		}
	}
	
	public int _fixcID = 0;
	public String _tuID = null;
	public String _orderID = null;
	public String _MsgType = null;
	
	public String 	_fix_acc = null;		// fix tag 1
	public double	_price = 0;				// fix tag 44
	public double	_auxprice = 0;			// fix tag 99
	
	public double	_execquantity = 0;		// fix tag 32
	public double	_execprice = 0;			// fix tag 31
	
	public double	_Rquantity = 0;			// fix tag 38
	public double  	_leaveQuantity = 0;		// fix tag 151
	public double 	_avgprice = 0;			// fix tag 6
	public double	_cumquantity = 0;		// fix tag 14
	
	public String	_serverOrderID = null;	// fix tag 37
	public String	_execID= null;			// fix tag 17
	
	public String	_orderStatus= null;		// fix tag 39
	
	public String   _execType = null;		// fix tag 150
	public String	_execRefID = null;		// fix tag 19
	
	public String	_execTransType = null;	// fix tag 20
	
	public String	_text = null;			// fix tag 58
	
	public Hashtable<String,String> extras = new Hashtable<String,String>();
	
	public void cpExtra(Hashtable<String,String> ext) {
		for (String key : ext.keySet()) {
			extras.put(key, ext.get(key));
		}
	}
	
	public void reset() {
		_fixcID = 0;
		_tuID = _orderID = _MsgType = _fix_acc = _serverOrderID = _execID = _text = null;
		_orderStatus = _execType = _execRefID = _execTransType = null ;
		_price = _auxprice = _execquantity = _execprice = _Rquantity = _leaveQuantity = 0;
		_avgprice = _cumquantity = 0 ;
		extras.clear();
	}
}
