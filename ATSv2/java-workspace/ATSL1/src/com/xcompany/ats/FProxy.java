package com.xcompany.ats;

import java.io.File;
import java.util.Hashtable;
import java.util.concurrent.atomic.AtomicInteger;

import com.xcompany.fixprovider.ProviderI;
import com.xcompany.log.Log;
import com.xcompany.msg.MessageCode;
import com.xcompany.msg.Z_FixC_Status;
import com.xcompany.msg.Z_Sys_Status;
import com.xcompany.util.NVHT;
import com.xcompany.util.Queue;

public class FProxy {
	
	public static int 	 _status_report_intv = 0; 
	public static long	_next_report_time = 0;
	
	private static Z_Sys_Status _status_= new Z_Sys_Status();
	public static  Z_FixC_Status _fix_client_status = new Z_FixC_Status();
	
	public static ProviderI _provider = null;
	
	public static int _FixVersion;

	// ------------ configuration ----------------
	public static boolean _session_info_ready = false;
	public static int 		_sessionID;
	public static String 	_sessionName;
	public static String 	_providerClass;
	public static String	_serverIP;
	public static int		_serverPort;
	
    public static String _BeginString;
    public static String _SenderCompID ;
    public static String _TargetCompID;
    public static String _LoginName;
    public static String _LoginPWD;

    public static String _StartDay = null;
    public static String _EndDay = null;
    public static String _StartTime="06:00:00";
    public static String _EndTime = "05:57:00";

    public static boolean _UseMS = true;
    public static boolean _DaySession = false;
    public static boolean _WeekSession = false;
    public static int 		_HeartBeat;
    
    public static boolean _UseGMTStartEnd = false;
    public static boolean _AlwaysReset = false;

    // number of message need to process (from backend and fix server)
    public static AtomicInteger _Msg_to_process_num = new AtomicInteger(0);
    public static Object _tulocker = new Object(); 
    public  static Hashtable<String,TUnit> _TradeUnit;
    public  static Queue<TUnit> _TUprocessQueue;
    public  static TUthread _tuThread[];
    
	public static NVHT _nvExecTable;	// tag17 to execinfo
   
    public static boolean loadNVHT(String dataDir) {
    	_nvExecTable = new NVHT(dataDir+File.separator+"exec.nvdb",7*24*3600*1000);
   	return true;
    }

    public static TUnit addTradeUnit(TUnit t) {
    	t.setUID();
    	if (_TradeUnit.containsKey(t._uID)) {
    		Log.log("ADD failed! TradeUnit",t._uID,"exist!");
    		return null;
    	}
    	_TradeUnit.put(t._uID, t);
    	return t;
    }
   
   
    
    public static Z_Sys_Status getStatus() {
    	long tot = Runtime.getRuntime().totalMemory();
    	long fre = Runtime.getRuntime().freeMemory();
    	// set status here
    	_status_._sysID = Config._SysID_;
    	_status_._status = Main._sys_state_;
    	_status_._report_intv = _status_report_intv;
    	_status_._tu_queue_size = _Msg_to_process_num.get();
    	_status_._memoryAvaM = fre/1000000;
    	_status_._memoryUsedM = (tot-fre)/1000000;
    	_status_._sys_build = MessageCode.build_version;
    	_status_._fix_status = FProxy._fix_client_status._status;
    	return _status_;
    }
}
