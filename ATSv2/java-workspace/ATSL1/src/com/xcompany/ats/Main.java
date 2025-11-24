package com.xcompany.ats;

import java.io.File;
import java.util.Hashtable;

import com.xcompany.log.Log;
import com.xcompany.log.LogClient;
import com.xcompany.msg.MessageCode;
import com.xcompany.util.Queue;
import com.xcompany.util.Timer;

public class Main {
	public static final String Version = "0.1.0";
	public static void main(String[] args) {
		sysmain(args);
		initStatic();
	}

	// ------------------ System Data ----------------------------------------
	
	public static int _sys_state_ = 0;
	public static int _BE_code_ = -1;
	
	// ------------------ static part ----------------------------------------
	
	private static Timer _Timer = new Timer();
	private static MsgCenter _msgCenter = new MsgCenter();
	
	
	private static void initStatic() {
		// init log 
		LogClient.setServer(Config._LogIP_, Config._LogPort_, 
				Config._MaxLogMsgSize_, Config._MaxConcurrentLog_);
		LogClient.setClientID(Config._SysID_);
		Log.log("Ver",Version);
		
		FProxy.loadNVHT(Config._DataDir_);
		
		FProxy._TradeUnit = new Hashtable<String,TUnit>(Config._MaxUnitSize_);
		FProxy._TUprocessQueue = new Queue<TUnit>(Config._MaxUnitSize_);
		
		// this special TU process all non-TU related messages like trade report 
		TUnit tu = new TUnit();
		tu._Account_name = "SystemTU";
		tu._Direction = -1;
		tu._Month = 0;
		tu._StrategyID = 999999999;
		tu._SymbolID = 999999999;
		tu._AccountID = 999999999;
		tu._Year = 0;
    	tu.setUID();
    	if (MessageCode.Sys_TU_ID.equals(tu._uID)==false) 
    		System.out.println("System TU ID error!!!!!!");
    	FProxy._TradeUnit.put(tu._uID, tu);
   	
		_msgCenter.start();
		
		// start order timer
		_Timer.start();
	}
	
	public static void stopStatic() {
		_msgCenter.quit();
		_Timer.quit();
		
		for (int i=0;i<Config._ThreadNum_;i++) {
			FProxy._tuThread[i].quit();
		}
		
		_sys_state_ = 2;
	}
	// ------------------ static part ----------------------------------------
	
	// ------------------ startup of system ----------------------------------
	
	public static void startup() {
		if (FProxy._tuThread==null) {
			FProxy._tuThread = new TUthread[Config._ThreadNum_];
			for (int i = 0; i < Config._ThreadNum_; i++) {
				FProxy._tuThread[i] = new TUthread(i);
				FProxy._tuThread[i].start();
			}
		}
	}
	
	public static void sysmain(String[] aPara) {
		String id = getFromCMDLine(aPara,"sys.id");
		String dir = getFromCMDLine(aPara,"data.dir");
		if (dir!=null) {
			File f = new File(dir);
			if (f.exists()&&f.isDirectory())
				Config._DataDir_ = dir;
			else
				if (!f.mkdirs()) {
					Log.logErr("Cannot find or create data directory!!");	
					System.exit(111);
				}
				else Config._DataDir_ = dir;
		}
		if (id!=null) {
			Config._SysID_ = Integer.parseInt(id.trim());
		}
		
		String cl = getFromCMDLine(aPara,"log.ip");
		String clp = getFromCMDLine(aPara,"log.port");
	   	if (cl!=null) Config._LogIP_ = cl;
	   	if (clp!=null) {
	   		Config._LogPort_ = Integer.parseInt(clp);
	   	}
		String cIP = getFromCMDLine(aPara,"sys.ip");
		String cPort = getFromCMDLine(aPara,"sys.port");
	   	if (cIP!=null) Config._MSG_IP_ = cIP;
	   	if (cPort!=null) {
	   		Config._MSG_PORT_ = Integer.parseInt(cPort);
	   	}

	}
	
    private static String getFromCMDLine(String[] aPara, String aKey) {
        String lKey;
        int lSep;
        for (int i=0;i<aPara.length;i++) {
            lSep = aPara[i].indexOf('=');
            if (lSep!=-1) {
                lKey = aPara[i].substring(0,lSep).trim();
                if (aKey.equalsIgnoreCase(lKey)) {
                    return aPara[i].substring(lSep+1);
                }
            }
        }
        return null;
    }

}
