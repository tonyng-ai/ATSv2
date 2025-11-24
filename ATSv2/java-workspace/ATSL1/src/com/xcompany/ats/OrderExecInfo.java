package com.xcompany.ats;

public class OrderExecInfo {

//	public int		 _status = 0;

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
	
	public String toString() {
		return _execID+"!"+_quantity+"!"+_price+"!"+_auxprice+"!"+_execquantity+"!"+
				"!"+_execprice+"!"+_avgprice+"!"+_cumquantity+"!"+_serverOrderID;
	}
	
	public void fromString(String str) {
		String [] sarr = str.split("\\!");
		_execID = sarr[0];
		_quantity = Double.parseDouble(sarr[1]);
		_price = Double.parseDouble(sarr[2]);
		_auxprice = Double.parseDouble(sarr[3]);
		_execquantity = Double.parseDouble(sarr[4]);
		_execprice = Double.parseDouble(sarr[5]);
		_avgprice = Double.parseDouble(sarr[6]);
		_cumquantity = Double.parseDouble(sarr[7]);
		 _serverOrderID = sarr[8];
	}
}
