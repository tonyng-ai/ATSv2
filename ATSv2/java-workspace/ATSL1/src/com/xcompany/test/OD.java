package com.xcompany.test;

public class OD { 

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
	
	public String toListString() {
		return _orderID+"-"+_underlyingType+" ("+_quantity+" "+_price+" "+_auxprice+")"+
				_currency+" BS:"+_buysell+" T:"+_orderType+" "+_exchangeName+" "+_futureDay+"["+
				_pcFlag+"-"+_parentChildKey+"]"+_range+"^"+_baseTime+"^"+_expireTime+"\n";
	}
	public String toString() {
		return _orderID+"^"+_underlyingType+"^"+_quantity+"^"+_price+"^"+_auxprice+"^"+
				_currency+"^"+_buysell+"^"+_orderType+"^"+_exchangeName+"^"+_futureDay+"^"+
				_pcFlag+"^"+_parentChildKey+"^"+_range+"^"+_baseTime+"^"+_expireTime+"\n";
	}
	public void fromString(String str) {
		String[] data = str.split("\\^");
		_orderID = Long.parseLong(data[0]);
		_underlyingType = Integer.parseInt(data[1]);
		_quantity = Double.parseDouble(data[2]);
		_price = Double.parseDouble(data[3]);
		_auxprice = Double.parseDouble(data[4]);
		_currency = data[5];
		_buysell = Integer.parseInt(data[6]);
		_orderType = Integer.parseInt(data[7]);
		_exchangeName = data[8];
		_futureDay = Integer.parseInt(data[9]);
		_pcFlag = Integer.parseInt(data[10]);
		_parentChildKey = Long.parseLong(data[11]);
		_range = Double.parseDouble(data[12]);
		_baseTime = Long.parseLong(data[13]);
		_expireTime= Integer.parseInt(data[14]);
	}
}
