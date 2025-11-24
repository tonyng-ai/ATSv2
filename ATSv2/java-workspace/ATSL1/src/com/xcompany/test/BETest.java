package com.xcompany.test;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.LinkedList;
import java.util.Vector;

import com.xcompany.log.Log;
import com.xcompany.log.LogClient;
import com.xcompany.msg.C_BE_Add_TUnit;
import com.xcompany.msg.C_BE_CancelOrder;
import com.xcompany.msg.C_BE_ChangeOrder;
import com.xcompany.msg.C_BE_Config;
import com.xcompany.msg.C_BE_FixSession;
import com.xcompany.msg.C_BE_NewOrder;
import com.xcompany.msg.MessageCode;
import com.xcompany.msg.Z_Sys_Order;
import com.xcompany.msg.Z_Sys_Status;
import com.xcompany.util.TCPclient;
import com.xcompany.util.TCPmsg;

public class BETest extends Thread  {
	
	public static BEE bee;
	public static String order_file = "BE.order.db";

	public static Vector<TU> TUs = new Vector<TU>();
	public static Vector<OD> orders = new Vector<OD>();
	public static Object sync = new Object();
	
	public static void main(String[] args) {
		bee = new BEE();
		if (args.length>1)
			bee.cGUI("BE Ver 0.2",args[0],args[1]);
		else if (args.length>0)
			bee.cGUI("BE Ver 0.2",args[0],"0");
		else bee.cGUI("BE Ver 0.2","127.0.0.1","0");
		bee.start();
		try {
			synchronized (sync) {
				sync.wait();
			}
			BEmain();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	public static void beestart(String ip, int port, int selfid, int sysid, String cfgDir) {
		_entity_id = selfid;
		_serverIP = ip;
		_serverPort = port;
		_sysID = sysid;
		_cfgDir = cfgDir;
		proxyMain();
		Log.log("BE Ver 0.2");
		
		bee.setTester(proxy);
		synchronized (sync) {
			sync.notifyAll();
		}
	}

	private static LinkedList<String> loadFile(String fileName) {
        File lfile = new File(fileName);
        String line;
        if (lfile.exists() && lfile.isFile() && lfile.length()>0) {
            LinkedList<String> text = new LinkedList<String>();
            try {
            	BufferedReader lbr = new BufferedReader(new FileReader(fileName));
				while ((line = lbr.readLine())!=null) {
					text.addLast(line.trim());
				}
				lbr.close();
				Log.log("File: "+fileName+"   "+text.size()+" lines");
				return text;
			} catch (IOException e) {
				Log.logException(e,"load file fail!");
			}
        }
        return null;
	}
	
	public static void loadOrderFromFile() {
		LinkedList<String> ords = loadFile("BE.order.db");
		while (ords!=null && ords.size()>0) {
			OD ord = new OD();
			ord.fromString(ords.removeFirst());
			orders.add(ord);
		}
	}
	
	public static void saveOrderToFile() {
		File outf = new File("BE.order.db");
			try {
				FileOutputStream fout = new FileOutputStream(outf);
				for (int i=0;i<orders.size();i++) {
						fout.write(orders.get(i).toString().getBytes());
				}
				fout.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
	}
	
	private static void initSys(boolean initAts) {
		// send configuration
		C_BE_Config cmd = new C_BE_Config();
		// set configure
		cmd._sysID = _sysID;
		cmd._status_report_intv = 10;	
		cmd._be_code = _beID;
	
		cmd.code();
		if (!_client.send(cmd._msg))
			return;
		Log.log("send system configuration to ATS");
		
		// send TUinfo
		LinkedList<String> lines = loadFile(_cfgDir+File.separator+"tunit.db");
		String str;
		if (lines!=null) {
			while (lines.size()>0) {
				str = lines.removeFirst();
				if (str.startsWith("#")==false) {
					String[] ss = str.split(",");
					if (ss.length==19) {
						C_BE_Add_TUnit sym = new C_BE_Add_TUnit();
						try {
							sym._beID = _beID;
							sym._StrategyID = Long.parseLong(ss[0].trim());
							sym._SymbolID = Long.parseLong(ss[1].trim());
							sym._AccountID = Integer.parseInt(ss[2].trim());
							sym._Year = Integer.parseInt(ss[3].trim());
							sym._Month = Integer.parseInt(ss[4].trim());
							sym._Day = Integer.parseInt(ss[5].trim());
							sym._Direction = Integer.parseInt(ss[6].trim());
							sym._Account_name = ss[7].trim();
							sym._fix_acc = ss[8].trim();
							sym._sym_pos = Double.parseDouble(ss[9]);
							sym._cur_pos = Double.parseDouble(ss[10]);
							sym._max_sym_pos = Double.parseDouble(ss[11]);
							sym._max_cur_pos = Double.parseDouble(ss[12]);
				
							sym._minitick = Double.parseDouble(ss[13]);
							sym._zero = Double.parseDouble(ss[14]);
							sym._regular = Integer.parseInt(ss[15].trim())!=0;
							sym._underlying_type = Integer.parseInt(ss[16].trim());
							sym._symbol = ss[17].trim();
							sym._quantity_rate = Double.parseDouble(ss[18]);
							
							TU tu = new TU();
							tu._Account_name = sym._Account_name;
							tu._AccountID = sym._AccountID;
							tu._Day = sym._Day;
							tu._Direction = sym._Direction;
							tu._fix_acc =sym._fix_acc;
							tu._minitick = sym._minitick;
							tu._Month = sym._Month;
							tu._StrategyID = sym._StrategyID;
							tu._SymbolID = sym._SymbolID;
							tu._underlying_type = sym._underlying_type;
							tu._Year = sym._Year;
							tu._zero = sym._zero;
							tu._symbol = sym._symbol;
							tu._quantity_rate = sym._quantity_rate;
							tu._regularPOS = sym._regular;
							tu._sym_pos =  sym._sym_pos;
							tu._max_sym_pos = sym._sym_pos;
							tu._cur_pos =  sym._cur_pos;
							tu._max_cur_pos = sym._max_cur_pos;
							TUs.add(tu);

						} catch (Exception e) {
							Log.logErr(e.toString(),"Error in tunit file ");
						}
						if (initAts) {
							sym.code();
							if (!_client.send(sym._msg))
								return;
							Log.log("send TU info", sym._StrategyID, sym._SymbolID, sym._AccountID, "to ATS");
						}
					}
				}
			}
		}
		
		// send pending order info
		if (order_file != null) {
			loadOrderFromFile();
			// send pending order to 
			if (initAts) {
				
			}
		}
		
		// send FIX info
		
		lines = loadFile(_cfgDir+File.separator+"fixcfg.db");
		if (lines!=null) {
			C_BE_FixSession fixcfg = new C_BE_FixSession();
			fixcfg._beID = _beID;
			while (lines.size()>0) {
				str = lines.removeFirst().trim();
				if (str.startsWith("#")==false) {
					{
						try {
							if (str.startsWith("provideID")) {
								fixcfg._sessionID = Integer.parseInt(getValue(str));
							}
							else if (str.startsWith("ProvideName")) {
								fixcfg._sessionName = getValue(str);
							}
							else if (str.startsWith("serverIP")) {
								fixcfg._serverIP = getValue(str);
							}
							else if (str.startsWith("serverPort")) {
								fixcfg._serverPort = Integer.parseInt(getValue(str));
							}
							else if (str.startsWith("providerClass")) {
								fixcfg._providerclass = getValue(str);
							}
							if (str.startsWith("BeginString")) {
								fixcfg._BeginString = getValue(str);
							}
							else if (str.startsWith("SenderCompID")) {
								fixcfg._SenderCompID = getValue(str);
							}
							else if (str.startsWith("TargetCompID")) {
								fixcfg._TargetCompID = getValue(str);
							}
							else if (str.startsWith("LoginName")) {
								fixcfg._LoginName = getValue(str);
							}
							else if (str.startsWith("LoginPWD")) {
								fixcfg._LoginPWD = getValue(str);
							}
							else if (str.startsWith("StartDay")) {
								fixcfg._StartDay = getValue(str);
							}
							else if (str.startsWith("EndDay")) {
								fixcfg._EndDay = getValue(str);
							}
							else if (str.startsWith("StartTime")) {
								fixcfg._StartTime = getValue(str);
							}
							else if (str.startsWith("EndTime")) {
								fixcfg._EndTime = getValue(str);
							}
							else if (str.startsWith("UseMS")) {
								fixcfg._UseMS = Boolean.parseBoolean(getValue(str));
							}
							else if (str.startsWith("UseGMTStartEnd")) {
								fixcfg._UseGMTStartEnd = Boolean.parseBoolean(getValue(str));
							}
							else if (str.startsWith("AlwaysReset")) {
								fixcfg._AlwaysReset = Boolean.parseBoolean(getValue(str));
							}
							else if (str.startsWith("HeartBeat")) {
								fixcfg._HeartBeat = Integer.parseInt(getValue(str));
							}
						} catch (Exception e) {
							Log.logErr(e,"Error in fixcfg file ");
						}
					}
				}
			}
			if (initAts) {
				fixcfg.code();
				if (!_client.send(fixcfg._msg))
					return;
				Log.log("send fix info", fixcfg._serverIP, fixcfg._serverPort, fixcfg._BeginString,
						fixcfg._SenderCompID, fixcfg._TargetCompID, "to ATS");
			}
		}
		
	}
	
	private static String getValue(String line) {
		return line.substring(line.indexOf('=')+1).trim();
	}
	
	public static int _sysID = 0;
	public static int _beID = 0;
	public static String _cfgDir = ".";

	public static void BEmain() {
		try {
			Thread.sleep(500);
		} catch (InterruptedException e) {
			e.printStackTrace();
			return;
		}
		(new Thread(new OP())).start();
		
		//
		while (!_sys_Inited) {
			// wait till system ready to order
			C_BE_Config cmd = new C_BE_Config();
			// set configure
			cmd._sysID = _sysID;
			cmd._status_report_intv = 0;	// first cfg cmd
			cmd._be_code = _beID;
			cmd.code();
			
			while (!_client.send(cmd._msg)) {
				// connection not ready
				System.out.println("connect to ats failed!");
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					e.printStackTrace();
					return;
				}
			}
			processMsg();  // never return
		}
	}
	
	// =============================== timed test functions ==============================
	
	public boolean placeOrder(int tuid, OD od) {
		TU tu = TUs.get(tuid);
		boolean res = neworder(tu, tu._SymbolID, tu._StrategyID, tu._AccountID, tu._Direction, tu._Year, 
				tu._Month, od._orderID, od._underlyingType, od._quantity, od._price, od._auxprice,
				od._currency, od._buysell, od._orderType, od._exchangeName, od._futureDay,
				od._pcFlag, od._parentChildKey, od._range, od._baseTime, od._expireTime
				);
		if (res) {
			orders.add(od);
		}
		return res;
	}
	
	public boolean replaceOrder(int tuid, OD od) {
		TU tu = TUs.get(tuid);
		boolean res = changeorder(tu, tu._SymbolID, tu._StrategyID, tu._AccountID, tu._Direction, tu._Year, 
				tu._Month, od._orderID, od._underlyingType, od._quantity, od._price, od._auxprice,
				od._currency, od._buysell, od._orderType, od._exchangeName, od._futureDay,
				od._pcFlag, od._parentChildKey, od._range, od._baseTime, od._expireTime
				);
		return res;
	}
	public boolean cancelOrder(int tuid, OD od) {
		TU tu = TUs.get(tuid);
		boolean res = cancelorder(tu, tu._SymbolID, tu._StrategyID, tu._AccountID, tu._Direction, tu._Year, 
				tu._Month, od._orderID, od._underlyingType
				);
		return res;
	}
	
	
	private static boolean go = false;
	
    private static class OP implements Runnable {

        @Override
        public void run() {
//        	System.out.println("OP is on ...");
//			while (!go) {
//					try {
//						Thread.sleep(100);
//					} catch (InterruptedException e) {
//						break;
//					}
//			}
//			try {
//				Thread.sleep(10000);
//			} catch (InterruptedException e) {
//				return;
//			}
//			canceltestorder();
        }

    }
	// =============================== timed test functions ==============================
	
   
    
    // ================================ BE Proxy functions ==============================
    
	public static String _serverIP = "localhost";
	public static int _serverPort = 19713;	// TCP
	public static String _logIP = "localhost";
	public static int _logPort = 19713;		// UDP
	
	public static int _entity_id = 120;
	
	public static void proxyMain() {
		LogClient.setServer(_logIP, _logPort);
		LogClient.setClientID(_entity_id);
		
		proxy =  new BETest(_serverIP,_serverPort);
		proxy.start();
	}

	public static BETest proxy;
	
	private static Z_Sys_Status _sysStatus= new Z_Sys_Status();
	private static Z_Sys_Order _ordStatus= new Z_Sys_Order();
	
	private static boolean _sysStatusReady = false;
	private static boolean _sys_Inited = false;
	
	private String _ip;
	private int _port;
		
	public BETest (String ip, int port) {
		_ip = ip; _port = port; 
	}

   
	public static boolean neworder(TU tu,
			long _symbolID ,
			long _strategyID,
			int _accountID,
			int _direction,
			int _futureYear,
			int _futureMonth,
			long _orderID,
			int _underlyingType,
			double _quantity,
			double _price,
			double _auxprice,
			String _currency,
			int _buysell,
			int _orderType ,
			String _exchangeName,
			int _futureDay,
			int _pcFlag,
			long _parentChildKey,
			double _range,
			long _baseTime,
			int _expireTime 
			) {
		C_BE_NewOrder ord = new C_BE_NewOrder();
		ord._symbolID = _symbolID;
		ord._strategyID= _strategyID;
		ord._accountID = _accountID;
		ord._direction = _direction;
		ord._futureYear = _futureYear;
		ord._futureMonth = _futureMonth;
		ord._orderID = _orderID;
		ord._underlyingType = _underlyingType;
		ord._quantity= _quantity;
		ord._price = _price;
		ord._auxprice = _auxprice;
		ord._currency = _currency;
		ord._buysell = _buysell;
		ord._orderType =_orderType ;
		ord._exchangeName = _exchangeName;
		ord._futureDay = _futureDay;
		ord._pcFlag = _pcFlag;
		ord._parentChildKey =_parentChildKey ;
		ord._range =_range;
		ord._baseTime = _baseTime;
		ord._expireTime = _expireTime;
		ord.extras.put("1", tu._fix_acc);
		ord.code();
		if (!_client.send(ord._msg)) {
			Log.logErr("connect to ats lost! For new order ",ord._underlyingType,"-",ord._orderID);
			return false;
		}
		Log.log("new order ",ord._underlyingType,"-",ord._orderID);
		return true;
	}
	public static boolean changeorder(TU tu,
			long _symbolID ,
			long _strategyID,
			int _accountID,
			int _direction,
			int _futureYear,
			int _futureMonth,
			long _orderID,
			int _underlyingType,
			double _quantity,
			double _price,
			double _auxprice,
			String _currency,
			int _buysell,
			int _orderType ,
			String _exchangeName,
			int _futureDay,
			int _pcFlag,
			long _parentChildKey,
			double _range,
			long _baseTime,
			int _expireTime 
			) {
		C_BE_ChangeOrder ord = new C_BE_ChangeOrder();
		ord._symbolID = _symbolID;
		ord._strategyID= _strategyID;
		ord._accountID = _accountID;
		ord._direction = _direction;
		ord._futureYear = _futureYear;
		ord._futureMonth = _futureMonth;
		ord._orderID = _orderID;
		ord._underlyingType = _underlyingType;
		ord._quantity= _quantity;
		ord._price = _price;
		ord._auxprice = _auxprice;
		ord._expireTime = _expireTime;
		ord.extras.put("1", tu._fix_acc);
		
		ord.code();
		if (!_client.send(ord._msg)) {
			Log.logErr("connect to ats lost! For changing order ",ord._underlyingType,"-",ord._orderID);
			return false;
		}
		Log.log("change order ",ord._underlyingType,"-",ord._orderID);
		return true;
	}
	public static boolean cancelorder(TU tu,
			long _symbolID ,
			long _strategyID,
			int _accountID,
			int _direction,
			int _futureYear,
			int _futureMonth,
			long _orderID,
			int _underlyingType
			) {
		C_BE_CancelOrder ord = new C_BE_CancelOrder();
		ord._symbolID = _symbolID;
		ord._strategyID= _strategyID;
		ord._accountID = _accountID;
		ord._direction = _direction;
		ord._futureYear = _futureYear;
		ord._futureMonth = _futureMonth;
		ord._orderID = _orderID;
		ord._underlyingType = _underlyingType;
		ord.extras.put("1", tu._fix_acc);
		ord.code();
		if (!_client.send(ord._msg)) {
			Log.logErr("connect to ats lost! For canceling order ",ord._underlyingType,"-",ord._orderID);
			return false;
		}
		Log.log("cancel order ",ord._underlyingType,"-",ord._orderID);
		return true;
	}
	
    
	public static TCPmsg get() {
		return TCPclient.get();
	}
	
	public static boolean _ready = false;
	private static TCPclient _client = new TCPclient();
	
	public void run() {
		ByteBuffer buffer = ByteBuffer.allocateDirect(4096);
		buffer.order(ByteOrder.nativeOrder());
		while (true) {
			if (_client.startClient(_ip, _port, 1)) {
				_ready = true;
				while (_client.read(buffer))
					;
				_sys_Inited = false;
				_sysStatusReady = false;
System.out.println("connect to ats lost!!!!");
			}
			_ready = false;
			// retry later
			
		}
	} 
	
	public static void processMsg() {
		TCPmsg msg;
		while ((msg  = BETest.get()) != null) { // it blocks thread so never return null
			switch (msg._type_) {
			
			case MessageCode.Z_SYS_Order:	// order status
				_ordStatus._msg = msg;
				try {
					_ordStatus.decode();
				} catch (Exception e) {
					e.printStackTrace();
				}
				System.out.println("order "+_ordStatus._symbolID+"-"+_ordStatus._strategyID+
						"-"+_ordStatus._accountID+" "+_ordStatus._orderID+
						"."+_ordStatus._underlyingType+" status "+_ordStatus._status);
				if (_ordStatus._reportLevel>0)
					System.out.println("   "+_ordStatus._quantity+"-"+_ordStatus._price+
							"-"+_ordStatus._auxprice+"-"+_ordStatus._lastSTP);
				if (_ordStatus._reportLevel>1)
					System.out.println("   "+_ordStatus._execquantity+"-"+_ordStatus._execprice+
							"-"+_ordStatus._avgprice+"-"+_ordStatus._cumquantity+
							"-"+_ordStatus._execID+"-"+_ordStatus._sPosition);
			break;
			
			case MessageCode.Z_Sys_Status:	// system status
				_sysStatus._msg = msg;
				try {
					_sysStatus.decode();
				} catch (Exception e) {
					e.printStackTrace();
				}
				if (_sysStatus._sysID!=_sysID) {
					//connect to wrong system
					Log.logErr("Connect to wrong system: "+_sysStatus._sysID);
					System.exit(1);
				}
				if (_sysStatus._status==10) {
					if (!_sysStatusReady) {
						initSys(false);
					}
					_sysStatusReady = _sys_Inited = true;
					bee.readytoorder();
					
				}
				if (!_sys_Inited) {
					// check do we need initialize system
					if (_sysStatus._status==0) {
						// just started, initialize it
						if (!_sysStatusReady) {
							// only initialize once
							_sysStatusReady = true;
							initSys(true);
						}
					}
				}
				// display system status
				
				Log.log("sys status "+_sysStatus._status+"  tuqueue: "+_sysStatus._tu_queue_size +" Memory: "+
						_sysStatus._memoryAvaM+"M - "+_sysStatus._memoryUsedM+"M build verion: "+_sysStatus._sys_build+" fix status: "+
						_sysStatus._fix_status);
				break;	
			default:
				Log.logErr("Unknown MSG: "+msg._type_);
			}
			
		}
	}
	
}
