package com.xcompany.ats.backend;

import java.util.LinkedList;

import com.xcompany.ats.FProxy;
import com.xcompany.ats.TCmd;
import com.xcompany.ats.TUnit;
import com.xcompany.fixprovider.ProviderI;
import com.xcompany.log.Log;
import com.xcompany.msg.C_BE_AddPending;
import com.xcompany.msg.C_BE_CancelOrder;
import com.xcompany.msg.C_BE_ChangeOrder;
import com.xcompany.msg.C_BE_NewOrder;
import com.xcompany.msg.MessageCode;

public class FromDB {

	// ---------------------------- special operations ------------
	// cancel all pending orders
	public static void cancelAllPending() {
		
	}
	
	
	///------------------------------ config ----------------
	// add a session
	public static  boolean loadSession(
			int 	sessionID,
			String 	sessionName,
			String  ProviderClass,
			String	serverIP,
			int		serverPort,
			String  BeginString,
			String  SenderCompID,
			String  TargetCompID,
			String  LoginName,
			String  LoginPWD,
			String  StartDay ,
			String  EndDay ,
			String  StartTime,
			String  EndTime ,
			boolean UseMS,
			int 	HeartBeat,
			boolean UseGMTStartEnd,
			boolean AlwaysReset
			) {
		// do error check here
		
		FProxy._sessionID = sessionID;
		FProxy._sessionName = sessionName;
		FProxy._providerClass = ProviderClass;
		FProxy._serverIP = serverIP;
		FProxy._serverPort = serverPort;
		FProxy. _BeginString= BeginString;
		FProxy._SenderCompID = SenderCompID;
		FProxy._TargetCompID = TargetCompID;
		FProxy._LoginName = LoginName;
		FProxy._LoginPWD = LoginPWD;
		FProxy._StartDay = StartDay;
		FProxy._EndDay = EndDay;
		FProxy._StartTime = StartTime;
		FProxy._EndTime = EndTime;
		FProxy._UseMS = UseMS;
		FProxy._HeartBeat = HeartBeat;
		FProxy._UseGMTStartEnd = UseGMTStartEnd;
		FProxy._AlwaysReset = AlwaysReset;
		
		if (StartDay==null && EndDay==null)
			FProxy._DaySession = true;
		else
			FProxy._WeekSession = true;
		
        try {
            Class<?> lClass = Class.forName(ProviderClass);
            FProxy._provider = (ProviderI) lClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
        	Log.logErr("cannot find FIX provider",ProviderClass);
        	return false;
        }
		
        FProxy._FixVersion = BeginString.equals(MessageCode.FIXVER[0])?0:1;
        
		FProxy._session_info_ready = true;		// tell system send session info to fix client
												// fix client will send request every second
		Log.log("Receive fix session:",BeginString,SenderCompID,TargetCompID,(FProxy._AlwaysReset?"AlwaysReset":"NoReset"));
		return true;
	}
	
	// add a unit with it's position
	public static  boolean loadTUnit(TUnit unit) {
		TUnit u = FProxy.addTradeUnit(unit);
		if (u!=null) {
			FProxy._TUprocessQueue.push(u);
			Log.log("Receive TU:",u._uID);
			return true;
		}
		return false;
	}
	
	private static LinkedList<C_BE_AddPending > pendingOrders = new LinkedList<C_BE_AddPending>();
	
	public static void  loadPendingOrder(C_BE_AddPending cmd) {
		TUnit tu;
		String tuid = TUnit.getUID(cmd._strategyID, cmd._symbolID, cmd._accountID, 
				cmd._direction, cmd._futureYear, cmd._futureMonth);
		tu = FProxy._TradeUnit.get(tuid);
		if (tu!=null) {

			pendingOrders.addLast(cmd);
			Log.log("Receive pending order:",tuid,cmd._orderID,":",cmd._underlyingType);
		
		}
		else {
			// error, cannot find tu info
			Log.logErr("Cannot find trading uint:",cmd._strategyID, cmd._symbolID, cmd._accountID, 
					cmd._direction, cmd._futureYear, cmd._futureMonth," - ","Order dropped:",
					cmd._orderID,cmd._underlyingType);
		}
	}
	
	public static void pendingOrderGo() {
		while (pendingOrders.size()>0) {
			C_BE_AddPending cmd = pendingOrders.removeFirst();
			TUnit tu;
			String tuid = TUnit.getUID(cmd._strategyID, cmd._symbolID, cmd._accountID, 
					cmd._direction, cmd._futureYear, cmd._futureMonth);
			tu = FProxy._TradeUnit.get(tuid);
			if (tu!=null) {

				Log.log("Processing pending order:",tuid,cmd._orderID,":",cmd._underlyingType);
				tu.loadPendingOrder(cmd);
			
			}
		}
	}
	
	
	// ----------------------- general operations ----------------
	// requre trade capture report
	public  static void tradeReportReq()
	{
		
	}
	
	
	// add an order
	public static void newOrder(C_BE_NewOrder cmd) {
		TUnit tu;
		String tuid = TUnit.getUID(cmd._strategyID, cmd._symbolID, cmd._accountID, 
				cmd._direction, cmd._futureYear, cmd._futureMonth);
		tu = FProxy._TradeUnit.get(tuid);
		if (tu!=null) {
			tu.receiveCmd(TCmd.create(cmd));	// add to tu task queue
			Log.log("Receive new order:",tuid,cmd._orderID,":",cmd._underlyingType,
					(new java.util.Date(cmd._baseTime)).toString(),cmd._expireTime);
		}
		else {
			// error, cannot find tu info
			Log.logErr("Cannot find trading uint:",cmd._strategyID, cmd._symbolID, cmd._accountID, 
					cmd._direction, cmd._futureYear, cmd._futureMonth," - ","Order dropped:",
					cmd._orderID,cmd._underlyingType);
		}
	}
	
	// modify an order
	public static void replaceOrder(C_BE_ChangeOrder cmd) {
		TUnit tu;
		String tuid = TUnit.getUID(cmd._strategyID, cmd._symbolID, cmd._accountID, 
				cmd._direction, cmd._futureYear, cmd._futureMonth);
		tu = FProxy._TradeUnit.get(tuid);
		if (tu!=null) {
			tu.receiveCmd(TCmd.create(cmd));	// add to tu task queue
			Log.log("Receive modify order:",tuid,cmd._orderID,":",cmd._underlyingType);
		}
		else {
			// error, cannot find tu info
			Log.logErr("Cannot find trading uint:",cmd._strategyID, cmd._symbolID, cmd._accountID, 
					cmd._direction, cmd._futureYear, cmd._futureMonth," - ","Order dropped:",
					cmd._orderID,cmd._underlyingType);
		}
		
	}
	
	// cancel an order
	public static void cancelOrder(C_BE_CancelOrder cmd) {
		TUnit tu;
		String tuid = TUnit.getUID(cmd._strategyID, cmd._symbolID, cmd._accountID, 
				cmd._direction, cmd._futureYear, cmd._futureMonth);
		tu = FProxy._TradeUnit.get(tuid);
		if (tu!=null) {
			tu.receiveCmd(TCmd.create(cmd));	// add to tu task queue
			Log.log("Receive cancel order:",tuid,cmd._orderID,":",cmd._underlyingType);
		}
		else {
			// error, cannot find tu info
			Log.logErr("Cannot find trading uint:",cmd._strategyID, cmd._symbolID, cmd._accountID, 
					cmd._direction, cmd._futureYear, cmd._futureMonth," - ","Order dropped:",
					cmd._orderID,cmd._underlyingType);
		}
	}
	
	// close all positions
	
	
}
