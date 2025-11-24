package com.xcompany.fixserver;
import static com.paritytrading.philadelphia.fix42.FIX42Enumerations.*;
import static com.paritytrading.philadelphia.fix42.FIX42MsgTypes.*;
import static com.paritytrading.philadelphia.fix42.FIX42Tags.*;

import java.io.IOException;

import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.joda.time.MutableDateTime;

import com.paritytrading.philadelphia.FIXConnection;
import com.paritytrading.philadelphia.FIXMessage;
import com.paritytrading.philadelphia.FIXTimestamps;
import com.paritytrading.philadelphia.FIXValue;

public class Fix42 {

    protected FIXValue orderId;
    protected FIXValue clOrdId;
    protected FIXValue execId;
    protected FIXValue symbol;
    protected FIXValue side;
    protected FIXValue orderQty;
    protected FIXValue price;
    protected FIXValue leavesQty;
    protected FIXValue execType;
    protected FIXValue ordStatus;
    protected FIXValue execTransType;
    protected FIXValue currency;
    protected FIXValue cumQty;
    protected FIXValue avgPx;
    protected FIXValue exchange;
    protected FIXValue maturityMonthYear;
    protected FIXValue orderType;
    protected FIXValue maturityDay;
    protected FIXValue stopPx;
    protected FIXValue  origClOrdID;
    protected FIXValue timeInForce;
    protected FIXValue expireTime;
//  protected FIXValue ;
       
    protected MutableDateTime currentTime;
    protected StringBuilder currentTimestamp;

    public void init(FIXConnection connection) {
        this.currentTime = new MutableDateTime(System.currentTimeMillis(), DateTimeZone.UTC);
        this.currentTimestamp = new StringBuilder(64);

    }

    private FIXMessage tagReset(FIXConnection connection) {
    	FIXMessage ret = connection.create();

    	ret.addField(49);
    	ret.addField(56);
    	ret.valueOf(49).setString(Session._SenderCompID);
    	ret.valueOf(56).setString(Session._TargetCompID);

        connection.prepare(ret, ExecutionReport);

        clOrdId   = ret.addField(ClOrdID);
        execId    = ret.addField(ExecID);
        execTransType =  ret.addField(ExecTransType);
        execType =  ret.addField(ExecType);

        orderId   = ret.addField(OrderID);
        ordStatus = ret.addField(OrdStatus);
        symbol    = ret.addField(Symbol);
        side      = ret.addField(Side);
        orderQty  = ret.addField(OrderQty);
        currency = ret.addField(Currency);
        orderType = ret.addField(OrdType);
        timeInForce = ret.addField(TimeInForce);
        return ret;
    }
    
    private void setOrder(FOrder order, FIXMessage msg) {
    	clOrdId.setString(order._tag11);
    	orderId.setString(order._tag37);
        ordStatus.setChar(order._status);
        symbol.setString(order._symbol);
        side.setChar(order._side);
        orderQty.setFloat(order._quantity,6);
        currency.setString(order._currency);
        orderType.setChar(order._ordertype);
        timeInForce.setChar(order._timeinforce);
        if (order._timeinforce=='6') {
        	expireTime = msg.addField(ExpireTime);
            currentTime.setMillis(order._expireTime);
            currentTimestamp.setLength(0);
            FIXTimestamps.append(currentTime, currentTimestamp, FixS.useMS);
            msg.addField(126).setString(currentTimestamp);
        }
        
        if (order._price>0) {
            price     = msg.addField(Price);
        	price.setFloat(order._price, 6);
        }
        if (order._auxprice>0) {
            stopPx     = msg.addField(StopPx);
        	stopPx.setFloat(order._auxprice, 6);
        }
        if (order._cumquantity>0) {
            leavesQty = msg.addField(LeavesQty);
            cumQty = msg.addField(CumQty);
            avgPx = msg.addField(AvgPx);
	        leavesQty.setFloat(order._quantity-order._cumquantity,6);
	        cumQty.setFloat(order._cumquantity,6);
	        avgPx.setFloat(order._avgprice, 6);
        }
        if (order._tag41 !=null) {
        	origClOrdID = msg.addField(OrigClOrdID);
        	origClOrdID.setString(order._tag41);
        }
    	
    }
    
    public FIXMessage requireResend(TestAcceptor sys, long begin, long end) {
    	FIXMessage ret = sys.connection.create();
    	ret.addField(35).setChar(ResendRequest);
    	ret.addField(49).setString(Session._SenderCompID);
    	ret.addField(56).setString(Session._TargetCompID);
    	ret.addField(7).setInt(begin);
    	ret.addField(16).setInt(end);
   	
    	return ret;
    }
    
    public FIXMessage doExce(TestAcceptor sys, FOrder order, boolean full) {
    	FIXMessage ret = tagReset(sys.connection);
        setOrder(order,ret);
        execTransType.setChar(ExecTransTypeValues.New);
        execId.setInt(sys.nextExecId++);
        if (full) execType.setChar(ExecTypeValues.Fill);
        else execType.setChar(ExecTypeValues.PartialFill);
        ret.addField(LastPx).setFloat(order._lastPx, 6);
        ret.addField(LastShares).setFloat(order._lastqty, 6);
        return ret;
    }

    public FIXMessage cancelmodifyreject(TestAcceptor sys, FOrder order, String reason, boolean iscancel) {
    	FIXMessage ret = sys.connection.create();

    	ret.addField(49);
    	ret.addField(56);
    	ret.valueOf(49).setString(Session._SenderCompID);
    	ret.valueOf(56).setString(Session._TargetCompID);

        sys.connection.prepare(ret, OrderCancelReject);

        orderId   = ret.addField(OrderID);
    	orderId.setString(order._tag37);
        clOrdId   = ret.addField(ClOrdID);
    	clOrdId.setString(order._tag11);
        if (order._tag41 !=null) {
        	origClOrdID = ret.addField(OrigClOrdID);
        	origClOrdID.setString(order._tag41);
        }
        ordStatus = ret.addField(OrdStatus);
        ordStatus.setChar(order._status);

        ret.addField(CxlRejResponseTo).setChar(iscancel?'1':'2');
        ret.addField(Text).setString(reason);
        return ret;
    }

    public FIXMessage rejectmsg(TestAcceptor sys, long refseqnum, int reason, String text, String refmsgtype, int refmsgtag) {
    	FIXMessage ret = sys.connection.create();

    	ret.addField(49);
    	ret.addField(56);
    	ret.valueOf(49).setString(Session._SenderCompID);
    	ret.valueOf(56).setString(Session._TargetCompID);

        sys.connection.prepare(ret, Reject );

        ret.addField(RefSeqNum).setInt(refseqnum);;
        ret.addField(SessionRejectReason).setInt(reason);;
        ret.addField(Text).setString(text);
        if (refmsgtype!=null) 
        	ret.addField(RefMsgType).setString(refmsgtype);
        if (refmsgtag>0)
        	ret.addField(RefTagID).setInt(refmsgtag);
        return ret;
    }


    public FIXMessage report42(TestAcceptor sys, char tag150, FOrder order) {
     	FIXMessage ret = tagReset(sys.connection);
  	
    	if (tag150=='I')
    		execId.setInt(0);
    	else 
            execId.setInt(sys.nextExecId++);

	
    	switch (tag150) {
    	case '0':
	        execType.setChar(ExecTypeValues.New);
	        order._status = (OrdStatusValues.New);
	        execTransType.setChar(ExecTransTypeValues.New);
	        setOrder(order,ret);
   		break;
    	case 'A':
	        execType.setChar(ExecTypeValues.PendingNew);
	        order._status = (OrdStatusValues.PendingNew);
	        execTransType.setChar(ExecTransTypeValues.New);
	        setOrder(order,ret);
   		break;
    	case 'E':
	        execType.setChar(ExecTypeValues.PendingReplace);
	        execTransType.setChar(ExecTransTypeValues.New);
	        setOrder(order,ret);
   		break;
    	case '5':
	        execType.setChar(ExecTypeValues.Replaced);
	        order._status = (OrdStatusValues.Replaced);
	        execTransType.setChar(ExecTransTypeValues.New);
	        setOrder(order,ret);
   		break;
    	case '4':
	        execType.setChar(ExecTypeValues.Canceled);
	        order._status = (OrdStatusValues.Canceled);
	        execTransType.setChar(ExecTransTypeValues.New);
	        setOrder(order,ret);
   		break;
    	case '6':
	        execType.setChar(ExecTypeValues.PendingCancel);
	        execTransType.setChar(ExecTransTypeValues.New);
	        setOrder(order,ret);
   		break;
    	}
    	
    	return ret;
    }
    
	public FIXMessage message42(FIXMessage message, TestAcceptor sys) throws IOException {
		
        FIXValue msgType = message.getMsgType();
        FOrder order = null;
        FIXValue f37 = message.valueOf(37);
        FIXValue f11 = message.valueOf(11);
        FIXValue f41 = message.valueOf(41);
        FIXValue f43 = message.valueOf(43);
        
        if (f43!=null && f43.asBoolean()) {
        	FSLog.log("Dup message: "+message.toString());
        	return null;
        }

        int req = 0;
        if (msgType.length() == 1 && msgType.asChar() == OrderSingle) {
        	req = 1;
        	order = new FOrder();
            order._tag37 = ""+sys.nextOrderId;
            sys.nextOrderId++;
            if (f11==null) {
                sys.connection.sendReject(message.getMsgSeqNum(), 1, "ClOrdID(11) not found");
                return null;
            }
            order._tag11 = f11.asString();
            sys.addNewOrder(order);
        }
            
        else if (msgType.length() == 1 && msgType.asChar() == OrderCancelRequest) {
        	req = 2;
            if (f11==null) {
                sys.connection.sendReject(message.getMsgSeqNum(), 1, "ClOrdID(11) not found");
                return null;
            }
             if (f41==null) {
                sys.connection.sendReject(message.getMsgSeqNum(), 1, "OrigClOrdID(41) not found");
                return null;
            }
    		order= sys.search(f37==null?null:f37.asString(),f41==null?null:f41.asString());
       		if (order==null) {
        			System.err.println("cannot find roder for "+f37+"  "+f41);
        			return null;
        	}
       		order._tag11 = f11.asString();
       		order._tag41 = f41.asString();
            sys.updateOrder(order);
       }
            
        else if (msgType.length() == 1 && msgType.asChar() == OrderCancelReplaceRequest) {
        	req = 3;
            if (f11==null) {
                sys.connection.sendReject(message.getMsgSeqNum(), 1, "ClOrdID(11) not found");
                return null;
            }
             if (f41==null) {
                sys.connection.sendReject(message.getMsgSeqNum(), 1, "OrigClOrdID(41) not found");
                return null;
            }
    		order= sys.search(f37==null?null:f37.asString(),f41==null?null:f41.asString());
       		if (order==null) {
        			System.err.println("cannot find roder for "+f37+"  "+f11);
        			return null;
        	}
       		order._tag11 = f11.asString();
       		order._tag41 = f41.asString();
            orderId.setInt(sys.nextOrderId++);
            order._tag37 = orderId.asString();;
            order._quantity = -1;
            order._symbol = null;
            sys.updateOrder(order);
       }
        
        else {
        	FSLog.log("UNexcepted message: "+message.toString());
        	return null;
        }

        order.inMsg.add(message);
        
        if (req==1 || req== 3) {
        	// copy info
	        for (int i = 0; i < message.getFieldCount(); i++) {
	            switch (message.tagAt(i)) {
	            case ClOrdID:
	                order._tag11 = message.valueAt(i).asString();
	                break;
	            case Symbol:
	                order._symbol = message.valueAt(i).asString();
	                break;
	            case Side:
	                order._side = message.valueAt(i).asChar();
	                break;
	            case OrderQty:
	                order._quantity = message.valueAt(i).asFloat();
	                break;
	            case Currency:
	                order._currency = message.valueAt(i).asString();
	                break;
	            case StopPx:
	                order._auxprice = message.valueAt(i).asFloat();
	                break;
		       case MaturityMonthYear:
	                order._futureym = (int)message.valueAt(i).asInt();
	                break;
		        case MaturityDay:
	                order._futureday = (int)message.valueAt(i).asInt();
	                break;
	            case OrdType:
	                order._ordertype = message.valueAt(i).asChar();
	                break;
	            case TimeInForce:
	                order._timeinforce = message.valueAt(i).asChar();
	                break;
	            case ExpireTime://20200312-23:27:10.502
	            {
	            	int y,m,d,h,mn,s,ms=0;
	            	String str = message.valueAt(i).asString();
	            	if (str.indexOf('.')!=-1) {
	            		ms = Integer.parseInt(str.substring(str.indexOf('.')+1));
	            		str = str.substring(0,str.indexOf('.'));
	            	}
	            	y = Integer.parseInt(str.substring(0,4));
	            	m = Integer.parseInt(str.substring(4,6));
	            	d = Integer.parseInt(str.substring(6,8));
	            	h = Integer.parseInt(str.substring(9,11));
	            	mn = Integer.parseInt(str.substring(12,14));
	            	s = Integer.parseInt(str.substring(15,17));
	            	DateTime dt = new DateTime(y,m,d,h,mn,s,ms,DateTimeZone.UTC);
	                order._expireTime = dt.getMillis();
	            }
	                break;
	            }
	        }
	        if (order._timeinforce=='1') {
	        	order._expireTime = System.currentTimeMillis()*2;
	        }
	        
	        if (req==1) {
		        order._act.tag150='0';
		        order._act.tag41 = null;
		        
		        order._act.count = 1;
		        order._act.action = 2;	// new pending order
		        
	        }
	        else if (req==3) {
		        order._act.tag150='E';
		        
		        order._act.count = 1;
		        order._act.action = 4;	//  pending replace order
	        	
	        }
        }
        else { // req==2
	        order._act.tag150='6';
	        
	        order._act.count = 1;
	        order._act.action = 3;	//  pending cancel order
        	
        }
        order.inited = true;

        if (order._tag11 == null) {
            sys.connection.sendReject(message.getMsgSeqNum(), 1, "ClOrdID(11) not found");
            return null;
        }

        if (req==1 || req== 3) {
	        if (order._symbol == null) {
	            sys.connection.sendReject(message.getMsgSeqNum(), 1, "Symbol(55) not found");
	            return null;
	        }
	
	        if (order._quantity < 0) {
	        	sys.connection.sendReject(message.getMsgSeqNum(), 1, "OrderQty(38) not found");
	            return null;
	        }
        }

        return null;
	}
}
