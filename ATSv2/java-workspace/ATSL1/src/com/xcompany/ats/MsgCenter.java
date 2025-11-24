package com.xcompany.ats;

import com.xcompany.ats.backend.FromDB;
import com.xcompany.ats.backend.MSGserver;
import com.xcompany.log.Log;
import com.xcompany.msg.C_BE_AddPending;
import com.xcompany.msg.C_BE_Add_TUnit;
import com.xcompany.msg.C_BE_CancelOrder;
import com.xcompany.msg.C_BE_ChangeOrder;
import com.xcompany.msg.C_BE_Config;
import com.xcompany.msg.C_BE_FixSession;
import com.xcompany.msg.C_BE_NewOrder;
import com.xcompany.msg.C_SYS_Hello;
import com.xcompany.msg.MessageCode;
import com.xcompany.msg.R_FixC_Start;
import com.xcompany.msg.Z_FixC_Order;
import com.xcompany.msg.Z_Sys_Status;
import com.xcompany.util.Clock;
import com.xcompany.util.TCPSmsg;
import com.xcompany.util.TCPmsg;
import com.xcompany.util.Timer;
import com.xcompany.util.TimerI;

public class MsgCenter  extends Thread implements TimerI {

	public static MSGserver _server;
	private static boolean go = true;
	
	public static boolean BackendReady = false;
	public static boolean FIXClientReady = false;
	public static boolean FIXServerReady = false;
	
	public void run() {
		_server = new MSGserver();
		_server.start();
		TCPSmsg msg ;
		while (go) {
			msg = _server.get();
			if (msg!=null && msg.clientid>0) {
				if (msg.clientid==Config._BACKEND_TYPE_) {
					processMsgFromBE(msg.tcpmsg);
				}
				else if (msg.clientid == Config._FIX_C_TYPE_) {
					processMsgFromFixClient(msg.tcpmsg);
				}
				else if (msg.clientid == Config._FIX_S_TYPE_) {
					// TODO: communication with broker simulator
				}
 			}
		}
	}
	
	public void quit() {
		go = false;
		_server.quit();
	}
	
	private void processMsgFromFixClient(TCPmsg msg) {
//System.out.println("get message from FC "+msg._type_+" session "+(FProxy._session_info_ready?"yes":"no"));
		switch (msg._type_) {
		case 0:	// first connection
		{
			break;
		}
		case MessageCode.Z_FixC_Order:	// fix order status 
			Z_FixC_Order report = new Z_FixC_Order();
			report._msg = msg;
			try {
				report.decode();
			} catch (Exception e) {
				e.printStackTrace();
			}
			TUnit tu = FProxy._TradeUnit.get(report._tuID);
			if (tu == null) {
				//error
			}
			else {
				tu.receiveCmd(FCmd.create(MessageCode.Z_FixC_Order, report));
			}
			break;
		case MessageCode.Z_FixC_Status:	// fix client status
			FProxy._fix_client_status._msg = msg;
			try {
				FProxy._fix_client_status.decode();
				FIXClientReady = true;
				if (FProxy._fix_client_status._status == MessageCode.FixClient_Login) {
					FromDB.pendingOrderGo();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			Log.log("Fix Client",FProxy._fix_client_status._fixcID,"status is",FProxy._fix_client_status._status+" Memeory: "+
					FProxy._fix_client_status._memoryAvaM+"M - "+FProxy._fix_client_status._memoryUsedM+"M");
			break;
		case MessageCode.C_FixC_Start:	// fix client request fix session info
			if (FProxy._session_info_ready) {
				R_FixC_Start reply = new R_FixC_Start();
				reply._providerclass = FProxy._providerClass;
				reply._serverIP = FProxy._serverIP;
				reply._serverPort = FProxy._serverPort;
				reply._BeginString = FProxy._BeginString;
				reply._SenderCompID = FProxy._SenderCompID;
				reply._TargetCompID = FProxy._TargetCompID;
				reply._LoginName = FProxy._LoginName;
				reply._LoginPWD = FProxy._LoginPWD;
				reply._UseGMTStartEnd = FProxy._UseGMTStartEnd;
				reply._StartDay = FProxy._StartDay;
				reply._EndDay = FProxy._EndDay;
				reply._StartTime = FProxy._StartTime;
				reply._EndTime = FProxy._EndTime;
				reply._UseMS = FProxy._UseMS;
				reply._AlwaysReset = FProxy._AlwaysReset;
				reply._HeartBeat = FProxy._HeartBeat;

				reply.code();
				MSGserver.sendFC(reply._msg,false);
				Log.log("Send fix info to fix client");
			}
			// else fix client will send request again
			break;
		}
	}
	private void processMsgFromBE(TCPmsg msg) {
		TUnit tu;
System.out.println("get message from BE "+msg._type_);
		switch (msg._type_) {
		case 0:	// first connection
		{
			Z_Sys_Status reply = FProxy.getStatus();
			reply.code();
			MSGserver.sendBackend(reply._msg,false);
			break;
		}
		case MessageCode.C_BE_NewOrder:		// new order
		{
			C_BE_NewOrder cmd = new C_BE_NewOrder();
			cmd._msg = msg;
			cmd.decode();
			Log.log("new order extra",cmd.extras.toString());
			FromDB.newOrder(cmd);
			break;
		}
		case MessageCode.C_BE_ReplaceOrder:		// modify order
		{
			C_BE_ChangeOrder cmd = new C_BE_ChangeOrder();
			cmd._msg = msg;
			cmd.decode();
			FromDB.replaceOrder(cmd);
			break;
		}
		case MessageCode.C_BE_CancelOrder:		// cancel order
		{
			C_BE_CancelOrder cmd = new C_BE_CancelOrder();
			cmd._msg = msg;
			cmd.decode();
			FromDB.cancelOrder(cmd);
			break;
		}
		case MessageCode.C_BE_Add_Pending:	// add tunit
			if (Main._sys_state_<10) {
				C_BE_AddPending cmd = new C_BE_AddPending();
				cmd._msg = msg;
				cmd.decode();
				if (cmd._beID==Main._BE_code_) {
					FromDB.loadPendingOrder(cmd);
				}
			}
			break;
			
		case MessageCode.C_BE_Add_TUint:	// add tunit
			if (Main._sys_state_<10) {
				C_BE_Add_TUnit cmd = new C_BE_Add_TUnit();
				cmd._msg = msg;
				cmd.decode();
				if (cmd._beID==Main._BE_code_) {
					tu = new TUnit();
					tu._Account_name = cmd._Account_name;
					tu._AccountID = cmd._AccountID;
					tu._Day = cmd._Day;
					tu._Direction = cmd._Direction;
					tu._fix_acc =cmd._fix_acc;
					tu._minitick = cmd._minitick;
					tu._Month = cmd._Month;
					tu._StrategyID = cmd._StrategyID;
					tu._SymbolID = cmd._SymbolID;
					tu._underlying_type = cmd._underlying_type;
					tu._Year = cmd._Year;
					tu._zero = cmd._zero;
					tu._symbol = cmd._symbol;
					tu._quantity_rate = cmd._quantity_rate;
					tu._regularPOS = cmd._regular;
					tu._max_sym_pos = cmd._max_sym_pos;
					tu._max_cur_pos = cmd._max_cur_pos;
					if (FromDB.loadTUnit(tu)) {
						Log.log("Add TUnit",tu._uID);
					}
					else
						Log.logErr("Adding TUint",tu._uID,"Failed!");
				}
			}
			break;
			
		case MessageCode.C_BE_FixSession:	// set fix session
			if (Main._sys_state_<10) {
				C_BE_FixSession cmd = new C_BE_FixSession();
				cmd._msg = msg;
				cmd.decode();
				if (cmd._beID==Main._BE_code_) {
					FromDB.loadSession(cmd._sessionID, cmd._sessionName,cmd._providerclass,
							cmd._serverIP, cmd._serverPort, cmd._BeginString,
							cmd._SenderCompID, cmd._TargetCompID, cmd._LoginName, 
							cmd._LoginPWD, cmd._StartDay, cmd._EndDay, cmd._StartTime,
							cmd._EndTime, cmd._UseMS, cmd._HeartBeat, cmd._UseGMTStartEnd, cmd._AlwaysReset);
					Main._sys_state_ = 10;		// system configuration completed
					Log.log("Get fix info",cmd._serverIP,cmd._serverPort,
							cmd._BeginString,cmd._SenderCompID,cmd._TargetCompID);
					Main.startup();
					BackendReady = true;
				}
			}
			break;
			
		case MessageCode.C_BE_Config:	// config info
			C_BE_Config cmd = new C_BE_Config();
			cmd._msg = msg;
			cmd.decode();
//System.out.println("???? "+cmd._status_report_intv+" "+Main._BE_code_+" "+cmd._be_code+" ");
			if (cmd._status_report_intv==0) {
				// frist wakeup cmd
				// always send a status msg back
				Z_Sys_Status reply = FProxy.getStatus();
				reply.code();
				MSGserver.sendBackend(reply._msg,false);
			}
			else if (Main._BE_code_==-1 || Main._BE_code_ == cmd._be_code){
				FProxy._next_report_time = Clock.getTime()+cmd._status_report_intv*1000;
				if (FProxy._status_report_intv==0) {
					FProxy._status_report_intv = cmd._status_report_intv*1000;
					Timer.add(this);
				}
				FProxy._status_report_intv = cmd._status_report_intv*1000;
				Main._BE_code_ = cmd._be_code;
			}
			
			break;
		default:
			System.out.println("unknown cmd "+msg._type_);
		}
	
	}

	public boolean checkTimer(long currentTime) {
		if (currentTime>=FProxy._next_report_time) {
			FProxy._next_report_time = Clock.getTime()+FProxy._status_report_intv;
			
			Z_Sys_Status reply = FProxy.getStatus();
			reply.code();
			MSGserver.sendBackend(reply._msg,false);
			
			C_SYS_Hello hello = new C_SYS_Hello();
			hello.code();
			MSGserver.sendFC(hello._msg, false);
		}
		return false;
	}
}
