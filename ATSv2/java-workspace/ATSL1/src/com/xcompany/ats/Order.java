package com.xcompany.ats;

import java.util.Hashtable;

import com.xcompany.util.Clock;
import com.xcompany.util.Timer;
import com.xcompany.util.TimerI;

public class Order implements TimerI {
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
	
	public Hashtable<String,String> extras = new Hashtable<String,String>();

	public String getID() {
		return _id!=null?_id:(_id=_orderID+"."+_underlyingType);
	}
	public static String getID(long orderID, int underlyingType) {
		return orderID+"."+underlyingType;
	}
	public static long getOID(String ID) {
		return Long.parseLong(ID.substring(0, ID.length()-2));
	}
	public static int getUnderlyingType(String ID) {
		return Integer.parseInt(ID.substring(ID.length()-1));
	}
	
	private String _id = null;
	
	protected long __notReady = 0;
	public boolean isValid() {
		return __notReady == 0;
	}
	
	public void reset() {
		_expiration_time = 0;
		_child_num = 0;
		_children = null;
		_next = null;
		_parent = null;
		_timer_time = 0;
		_timer_action = -1;
		_id = null;
		_Owner = null;
		_status = 0;
		__notReady = Clock.getTime()+10000;
		extras.clear();
	}
	
	
	public long _expiration_time = 0;
	private long _timer_time = 0;
	private int _timer_action = -1;
	
	public void killTimer() {
		if (_timer_action!=-1) {
			Timer.remove(this);
			_timer_time = 0;
			_timer_action = -1;
		}
	}
	public void setTimer(long time, int action) {
		_timer_action = action;
		_timer_time = time;
		Timer.add(this);
	}
	public int getTimerAction() {
		return _timer_action;
	}
	
	public TUnit _Owner = null;
	
	public void init() {
		
	}
	
	// non-change info
	
	
	// dynamic info
	public double	bk_quantity;
	public double	bk_price;
	public double	bk_auxprice;
	

	
	public double 	_avgprice;
	public double	_cumquantity;
	
	// history type info
	
	
	public int 	 _child_num = 0;
	public Order _children = null;
	
	public Order _next = null;
	
	public Order _parent = null;
	
	public int	_status = 0;
	public int	bk_status;
	
	public boolean isExpirated(long ct) {
		return _expiration_time!=0 && ct>=_expiration_time;
	}
	
	public boolean checkTimer(long ct) {
		if (_timer_time!=0 && _timer_time>ct)
			return false;
		_timer_time = 0;	// only do once
		_Owner.orderTimerFired(this);
		_timer_action = -1;
		return true;
	}
}
