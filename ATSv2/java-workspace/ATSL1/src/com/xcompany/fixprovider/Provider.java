package com.xcompany.fixprovider;

import java.util.Hashtable;

import org.joda.time.DateTimeZone;
import org.joda.time.MutableDateTime;

import com.paritytrading.philadelphia.FIXMessage;
import com.paritytrading.philadelphia.FIXTimestamps;
import com.paritytrading.philadelphia.FIXValue;
import com.xcompany.fixclient.FixOrder;
import com.xcompany.msg.MessageCode;
import com.xcompany.util.Clock;

public abstract class Provider implements ProviderI {
	
	protected boolean _useMS = true;
    protected final MutableDateTime currentTime;
    protected final StringBuilder currentTimestamp;
   
    public Provider() {
        this.currentTime = new MutableDateTime(System.currentTimeMillis(), DateTimeZone.UTC);
        this.currentTimestamp = new StringBuilder(64);
   }

	public String createTag11(int sysid, String extra) {
		long ct = Clock.getTime();
		return sysid+"A"+ct;
	}

	protected boolean convertNewOrderBase(FIXMessage msg,FixOrder fOrder, int version) {
		msg.addField(35).setString("D");
		msg.addField(11).setString(fOrder._lastClientID);
        currentTime.setMillis(fOrder._expireDT);
        currentTimestamp.setLength(0);
        FIXTimestamps.append(currentTime, currentTimestamp, _useMS);
        msg.addField(126).setString(currentTimestamp);
        if (fOrder._buysell== MessageCode.CLOSEBUY || fOrder._buysell == MessageCode.CLOSESELL) {
            msg.addField(59).setChar('1');
        }
        else {
            msg.addField(59).setChar('6');
        }
        if (fOrder._symbol!=null)msg.addField(55).setString(fOrder._symbol);
        if (fOrder._currency!=null)msg.addField(15).setString(fOrder._currency);
        currentTime.setMillis(fOrder._basetime);
        currentTimestamp.setLength(0);
        FIXTimestamps.append(currentTime, currentTimestamp, _useMS);
        msg.addField(60).setString(currentTimestamp);
        if (fOrder._buysell== MessageCode.BUY || fOrder._buysell == MessageCode.CLOSESELL) {
        	 msg.addField(54).setChar('1');
        }
        else {
        	 msg.addField(54).setChar('2');
        }
        if (fOrder._exchangeName!=null)msg.addField(100).setString(fOrder._exchangeName);
        msg.addField(44).setFloat(fOrder._price, 6);
        if (fOrder._orderType==MessageCode.STP) {
        	msg.addField(99).setFloat(fOrder._auxprice, 6);
        }
        else {
        	msg.addField(99).setFloat(0, 6);
        }
        if (fOrder._orderType == MessageCode.LMT) msg.addField(40).setChar('2'); 
        else if (fOrder._orderType == MessageCode.STP) msg.addField(40).setChar('3'); 
        else if (fOrder._orderType == MessageCode.MKT) msg.addField(40).setChar('1'); 
		msg.addField(38).setFloat(fOrder._quantity/fOrder._quantity_rate, 6);
        
		if (fOrder._underlyingType==MessageCode.FUT) {
			msg.addField(200).setString(""+(fOrder._futureYear*100+fOrder._futureMonth));
			if (fOrder._futureDay>0) msg.addField(205).setInt(fOrder._futureDay);
		}
        
        return true;
	}
	

	protected boolean convertChangeOrderBase(FIXMessage msg,FixOrder fOrder, int version) {
		msg.addField(35).setString("G");
		msg.addField(11).setString(fOrder._lastClientID);
		msg.addField(41).setString(fOrder._origClientID);
		if (fOrder._serverOrderID!=null)
			msg.addField(37).setString(fOrder._serverOrderID);
        currentTime.setMillis(fOrder._expireDT);
        currentTimestamp.setLength(0);
        FIXTimestamps.append(currentTime, currentTimestamp, _useMS);
        msg.addField(126).setString(currentTimestamp);
        if (fOrder._buysell== MessageCode.CLOSEBUY || fOrder._buysell == MessageCode.CLOSESELL) {
            msg.addField(59).setChar('1');
        }
        else {
            msg.addField(59).setChar('6');
        }
        if (fOrder._symbol!=null)msg.addField(55).setString(fOrder._symbol);
        if (fOrder._currency!=null)msg.addField(15).setString(fOrder._currency);
        currentTime.setMillis(fOrder._basetime);
        currentTimestamp.setLength(0);
        FIXTimestamps.append(currentTime, currentTimestamp, _useMS);
        msg.addField(60).setString(currentTimestamp);
        if (fOrder._buysell== MessageCode.BUY || fOrder._buysell == MessageCode.SELL) {
        	 msg.addField(54).setChar('1');
        }
        else {
        	 msg.addField(54).setChar('2');
        }
        if (fOrder._exchangeName!=null)msg.addField(100).setString(fOrder._exchangeName);
        msg.addField(44).setFloat(fOrder._price, 6);
        if (fOrder._orderType==MessageCode.STP) {
        	msg.addField(99).setFloat(fOrder._auxprice, 6);
        }
        else {
        	msg.addField(99).setFloat(0, 6);
        }
        if (fOrder._orderType == MessageCode.LMT) msg.addField(40).setChar('2'); 
        else if (fOrder._orderType == MessageCode.STP) msg.addField(40).setChar('3'); 
        else if (fOrder._orderType == MessageCode.MKT) msg.addField(40).setChar('1'); 
		msg.addField(38).setFloat(fOrder._quantity/fOrder._quantity_rate, 6);
        
		if (fOrder._underlyingType==MessageCode.FUT) {
			msg.addField(200).setString(""+(fOrder._futureYear*100+fOrder._futureMonth));
			if (fOrder._futureDay>0) msg.addField(205).setInt(fOrder._futureDay);
		}
        
		return true;
	}

	protected boolean convertCancelOrderBase(FIXMessage msg,FixOrder fOrder, int version) {
		msg.addField(35).setString("F");
		msg.addField(11).setString(fOrder._lastClientID);
		msg.addField(41).setString(fOrder._origClientID);
		if (fOrder._serverOrderID!=null)
			msg.addField(37).setString(fOrder._serverOrderID);
		return true;
	}

	public void convertToOrder(FixOrder ord, int version, FIXMessage fmsg) {
		FIXValue tag;
		
		tag = fmsg.valueOf(1);
		if (tag!=null) ord._fix_acc = tag.asString() ;
		tag = fmsg.valueOf(6);
		if (tag!=null) ord._avgprice = tag.asFloat(); ;
		tag = fmsg.valueOf(11);
		if (tag!=null) ord._lastClientID = tag.asString() ;
		tag = fmsg.valueOf(14);
		if (tag!=null) ord._cumquantity = tag.asFloat() ;
		tag = fmsg.valueOf(37);
		if (tag!=null) ord._serverOrderID = tag.asString() ;
		tag = fmsg.valueOf(38);
		if (tag!=null) ord._Rquantity = tag.asFloat() ;
		tag = fmsg.valueOf(39);
		if (tag!=null) ord._orderStatus = tag.asChar() ;
		tag = fmsg.valueOf(41);
		if (tag!=null) ord._origClientID = tag.asString() ;
		tag = fmsg.valueOf(54);
		if (tag!=null) ord._side = tag.asChar() ;
		tag = fmsg.valueOf(55);
		if (tag!=null) ord._symbol = tag.asString() ;
		tag = fmsg.valueOf(151);
		if (tag!=null) ord._leaveQuantity = tag.asFloat() ;
		tag = fmsg.valueOf(44);
		if (tag!=null) ord._price = tag.asFloat() ;
		tag = fmsg.valueOf(99);
		if (tag!=null) ord._auxprice = tag.asFloat() ;
		tag = fmsg.valueOf(150);
		if (tag!=null) ord._execType = tag.asString() ;
		tag = fmsg.valueOf(200);
		if (tag!=null) {
			ord._futureYear = (int)tag.asInt()/100 ;
			ord._futureMonth = (int)tag.asInt()%100 ;
		}
		tag = fmsg.valueOf(205);
		if (tag!=null) ord._futureDay = (int)tag.asInt() ;
		tag = fmsg.valueOf(58);
		if (tag!=null) ord._text = tag.asString() ;
		
		
		
		tag = fmsg.valueOf(19);
		if (tag!=null) ord._execRefID = tag.asString() ;
		
		
		
		tag = fmsg.valueOf(17);
		if (tag!=null) ord._execID = tag.asString() ;
		tag = fmsg.valueOf(31);
		if (tag!=null) ord._execprice = tag.asFloat() ;
		tag = fmsg.valueOf(32);
		if (tag!=null) ord._execquantity = tag.asFloat() ;
		
		
		
		if (version == MessageCode.FIX42) {
			tag = fmsg.valueOf(20);
			if (tag!=null) ord._execTransType = tag.asString() ;
			
		}
		if (version == MessageCode.FIX50) {
			
		}
	}
	

	
	
	public boolean isExecCancel (int version, String tag20, String tag150) {
		if (tag20!=null && tag20.length()>0) 
			return tag20.charAt(0)=='1';
		if (version == MessageCode.FIX50) {
			if (tag150!=null && tag150.length()>0) 
				return tag150.charAt(0)=='H';
		}
		return false;
	}
	public boolean isExecCorrect(int version, String tag20, String tag150) {
		if (tag20!=null && tag20.length()>0) 
			return tag20.charAt(0)=='2';
		if (version == MessageCode.FIX50) {
			if (tag150!=null && tag150.length()>0) 
				return tag150.charAt(0)=='G';
		}
		return false;
	}
	public boolean isExecNot(int version, String tag20, String tag150) {
		if (tag20!=null && tag20.length()>0) 
			return tag20.charAt(0)=='3';
		if (version == MessageCode.FIX50) {
			if (tag150!=null && tag150.length()>0) 
				return tag150.charAt(0)=='I';
		}
		return false;
	}
	public boolean isPossibleDup(int version, String  tag43) {
		if (tag43!=null && tag43.length()>0) 
			return tag43.charAt(0)=='Y' || tag43.charAt(0)=='y';
		return false;
	}
	public boolean isPossibleResend(int version, String  tag97) {
		if (tag97!=null && tag97.length()>0) 
			return tag97.charAt(0)=='Y' || tag97.charAt(0)=='y';
		return false;
	}
	
	
}
