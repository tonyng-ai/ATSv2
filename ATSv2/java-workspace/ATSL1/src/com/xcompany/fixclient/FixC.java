package com.xcompany.fixclient;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import com.paritytrading.philadelphia.FIXConfig;
import com.paritytrading.philadelphia.FIXConnection;
import com.paritytrading.philadelphia.FIXConnectionStatusListener;
import com.paritytrading.philadelphia.FIXMessage;
import com.paritytrading.philadelphia.FIXMessageListener;
import com.paritytrading.philadelphia.FIXValue;
import com.paritytrading.philadelphia.FIXVersion;
import com.xcompany.fixprovider.ProviderI;
import com.xcompany.log.Log;
import com.xcompany.log.LogClient;
import com.xcompany.msg.C_FixC_Start;
import com.xcompany.msg.MessageCode;
import com.xcompany.msg.R_FixC_Start;
import com.xcompany.msg.Z_FixC_Error;
import com.xcompany.msg.Z_FixC_Order;
import com.xcompany.msg.Z_FixC_OrderErr;
import com.xcompany.msg.Z_FixC_Status;
import com.xcompany.util.Clock;
import com.xcompany.util.NVHT;
import com.xcompany.util.Queue;
import com.xcompany.util.TCPmsg;
import com.xcompany.util.Timer;
import com.xcompany.util.TimerI;

public class FixC extends Thread  implements FIXMessageListener, FIXConnectionStatusListener, TimerI {
	public static final int MAXFILEDCOUNT = 128;
	public static final int MACFILEDCAP = 512;		// MAX 1024

	
	public static final String[] FIXVERSTR = {"FIX_4_2","FIX_5_0"};
	
	public static int _FixVersion;
	
	// ----vvv---------------- session local control -------------------------
	// ------------ runtime values ---------------
	public static AtomicInteger _SequenceNum_S;		// next send out
	public static AtomicInteger _SequenceNum_R;		// except to receive
	
	public static NVHT _nvOIdTable;		// tag11 to order and order to last tag11
	public static NVHT _nvTuTable;		// order to TU
	public static NVHT _nvBOIdTable_;	// tag11 to tag37
	public static ProviderI _provider;
	
    public static boolean loadNVHT(String dataDir) {
    	_nvOIdTable = new NVHT(dataDir+File.separator+"fix.nvdb",7*24*3600*1000);
    	_nvTuTable = new NVHT(dataDir+File.separator+"tu.nvdb",7*24*3600*1000);
    	_nvBOIdTable_ = new NVHT(dataDir+File.separator+"fixB.nvdb",7*24*3600*1000);
   	return true;
    }
 	
	public static SessionData _sessionData = null;
	private static Queue<Message> _fixMsg;
    private static ArrayBlockingQueue<Integer> _block = new ArrayBlockingQueue<Integer>(16);

    private static String _localStorage = ".";
    public static Session _session;
    
	// -------------------- session control -------------------
	
	public boolean checkTimer(long currentTime) {
		if (_sessionData.toStart(currentTime)==0) {
			try {
				_sessionData.setStarted();
				_session.getConnection().sendLogon(true);
			} catch (IOException e) {
			}
			
		}
		else if (_sessionData.toEnd(currentTime)==0) {
			try {
				_sessionData.setEnded();
				_session.getConnection().sendLogout();
			} catch (IOException e) {
			}
			
		}
		return false;
	}
		
	public void log_message_in(long seq, String message, int messagetype) {
System.out.println("receive <<<"+message.toString());
		_sessionData.messageIn(seq, message);
		if (messagetype>0) {
			if (messagetype=='0') {
				// receive heartbeat message
				_last_HB_time = Clock.getTime();
			}
		}
	}
	public void log_message_out(long seq, String message) {
System.out.println("send >>>>>"+message.toString());
		_sessionData.messageOut(seq, message);
	}
	public boolean resend_message(long msgSeqNumB, long msgSeqNumE, long currentSeqNum) {
		// return false if we do not do resend message
		
        // step1: get a list of messages to resend
		byte[][] messageToResend = new byte[(int)(msgSeqNumE-msgSeqNumB)][];
		for (int i=0;i<messageToResend.length;i++) {
			messageToResend[i] = _sessionData.getSendMsg(msgSeqNumB+i);
		}
        
        // step2: create FIX messages to resend each message
        FIXMessage fmsg;
        for (int i=0;i<messageToResend.length;i++) {
        	if (messageToResend[i]!=null) {
        		// restore message
        		fmsg = FIXMessage.fromString(new String(messageToResend[i]),1,0);
                FIXValue msgType = fmsg.getMsgType();
                if (msgType.length() == 1 && 
                		(msgType.asChar() == 'D' || msgType.asChar() == 'F' || msgType.asChar() == 'G')) {
                	// resend message
                	fmsg.addField(43).setBoolean(true);
                    Message fixmsg = Message.get(fmsg);
                    sendFixMsgToServer(fixmsg,fmsg.valueOf(34).asInt());
                }
        	}
        }
        if (msgSeqNumE>currentSeqNum) {
        	sendGapFill(msgSeqNumB,msgSeqNumE);
        }

		return true;
	}
	private void sendGapFill(long s, long e) {
		FIXMessage message = FixMsgSet.rent();
        message.addField(35).setChar('4');
        message.addField(34).setInt(s);
        message.addField(123).setBoolean(true);
        message.addField(36).setInt(e);
        Message fixmsg = Message.get(message);
        FixMsgSet.cash(message);
        sendFixMsgToServer(fixmsg,0);
	}
	private void sendFixMsgToServer(Message fixmsg, long seqNum) {
		while (true) {
			try {
				if (FixC._status==MessageCode.FixClient_Login) {
					if (seqNum==0)
						FixC._session.send(fixmsg);
					else 
						FixC._session.resend(fixmsg, seqNum);
					break;
				}
			} catch (Exception e) {
				Log.logErr("ReSend: Connect to FIX server lost! (Write error)");
			}
			try {
				Thread.sleep(345);
			} catch (InterruptedException e) {
				break;
			}
		}
	}

	
	public static boolean startSession(R_FixC_Start session) {
		try {
			session.decode();
		} catch (Exception e1) {
			Log.logException(e1, "Error in decode session info");
			return false;
		}
		
        try {
            Class<?> lClass = Class.forName(session._providerclass);
            _provider = (ProviderI) lClass.newInstance();
        } catch (Exception e) {
        	Log.logErr("cannot find FIX provider",session._providerclass);
        	return false;
        }
        
        while (true) {
			try {
				SocketChannel channel = SocketChannel.open();
				channel.connect(new InetSocketAddress(_sessionR._serverIP, _sessionR._serverPort));
				channel.close();
				break;
			} catch (IOException e1) {
//System.out.println("FIX server not ready ");
				try {
					Thread.sleep(1213);
				} catch (InterruptedException e) {
					break;
				}
			} 
		}
        
		// 1. create sessionData
		_sessionData = new SessionData(_localStorage,
				session._SenderCompID,session._TargetCompID,session._BeginString);
		long sDT = session._StartDT;
		long eDT = session._EndDT;
		boolean reset = session._AlwaysReset;
		
		if (_sessionData.init(sDT, eDT, reset)) {
			// session storage ready
			Log.log("session data initialized");
		}
		else {
			// initialization session data failed
			Log.logErr("Cannot load session data!!!");
			return false;
		}
		
		// 2. create FixConfig
		_FixVersion = session._BeginString.equals(MessageCode.FIXVER[0])?0:1;
		
        FIXConfig.Builder builder = new FIXConfig.Builder()
                .setVersion(Enum.valueOf(FIXVersion.class, FIXVERSTR[_FixVersion]))
                .setSenderCompID(session._SenderCompID)
                .setTargetCompID(session._TargetCompID)
                .setHeartBtInt(session._HeartBeat)
                .setMaxFieldCount(MAXFILEDCOUNT)
                .setFieldCapacity(MACFILEDCAP)
                .setRxBufferCapacity(MAXFILEDCOUNT * MACFILEDCAP)
                .setTxBufferCapacity(MAXFILEDCOUNT * MACFILEDCAP)
                .setIncomingMsgSeqNum(_sessionData.getSeqIn()+1)	// sessiondata has confirmed in seq
                .setOutgoingMsgSeqNum(_sessionData.getSeqOut());
		
		
		// 3. create fix message queue
		_fixMsg = new Queue<Message>(2020);
		
		// 4. create message listener
		_listerner = new FixC();
		_listerner.start();
		_TimerI = _listerner;
		
		// 5. connect to fix server
		try {
			_session = Session.open((new InetSocketAddress(session._serverIP, session._serverPort)), 
					builder.build(), _listerner, _listerner);
			Log.log("session",session._serverIP,session._serverPort,"connected!");
			_status = MessageCode.FixClient_Logout;
			reportStatus();
			Timer.add(_TimerI);
		} catch (IOException e) {
			Log.logException(e, "Error in connecting FIX server "+session._serverIP+":"+session._serverPort);
			return false;
		}
		return true;
	}
	
	
	public static void reconnect() {
		_session.close();
		_status = MessageCode.FixClient_DisConnect;
		reportStatus();
        FIXConfig.Builder builder = new FIXConfig.Builder()
                .setVersion(Enum.valueOf(FIXVersion.class, FIXVERSTR[_FixVersion]))
                .setSenderCompID(_sessionR._SenderCompID)
                .setTargetCompID(_sessionR._TargetCompID)
                .setHeartBtInt(_sessionR._HeartBeat)
                .setMaxFieldCount(MAXFILEDCOUNT)
                .setFieldCapacity(MACFILEDCAP)
                .setRxBufferCapacity(MAXFILEDCOUNT * MACFILEDCAP)
                .setTxBufferCapacity(MAXFILEDCOUNT * MACFILEDCAP)
                .setIncomingMsgSeqNum(_sessionData.getSeqIn()+1)	// sessiondata has confirmed in seq
                .setOutgoingMsgSeqNum(_sessionData.getSeqOut());
		
		while (true) {
			try {
			try {
				_session = Session.open((new InetSocketAddress(_sessionR._serverIP, _sessionR._serverPort)),
						builder.build(), _listerner, _listerner);
				if (_sessionData.isStarted())
					_session.getConnection().sendLogon(false);
				Log.log("session", _sessionR._serverIP, _sessionR._serverPort, "connected!");
				_status = MessageCode.FixClient_Login;
				reportStatus();
				break;
			} catch (IOException e) {
				Log.logException(e, "Error in connecting FIX server " + _sessionR._serverIP + ":" + _sessionR._serverPort);
					Thread.sleep(1000);
			} 
			} catch (InterruptedException e1) {
				break;
			}
		}
	}
	
	
	public static boolean stopSession() {
		_session.close();
		_status = MessageCode.FixClient_DisConnect;
		reportStatus();
		quit();
		return true;
	}
	
	private static boolean go = true;
	
	private static void quit() {
		go = false;
		_block.offer(Integer.valueOf(100));
	}
	
	// ----^^^---------------- session local control -------------------------
	
	
	// ========vvv==========- process fix messages received from server ===========
	
	private void processFixMsg(Message msg) {
		FIXMessage fmsg = FixMsgSet.rent();
		msg.put(fmsg);
		FIXValue tag11 = fmsg.valueOf(11);
		FIXValue tag35 = fmsg.valueOf(35);
		if (tag11==null) {
			// not order related
			// check 35='3'
			if (tag35!=null) {
				if (tag35.asString().equals("3") ){
					// handled already
				}
				else if (tag35.asString().equals("A") ){
					// handle logon if need
					// do not check login u/p now
				}
			}
			else
				Log.log("Nonn order related message: ",msg.toString());
		}
		else {
//System.out.println("tag11="+tag11.asString());
			// order related message
			String sysOrdID = _nvOIdTable.get(tag11.asString());
//System.out.println("orderID="+sysOrdID);
			if (sysOrdID == null) {
				// error: cannot find system order ID
				Log.log("Unknown order from server!",msg.toString());
				reportError(20010,null, fmsg, "Unknown order from server!");
			}
			else {
				FIXValue tag37 = fmsg.valueOf(37);
				if (tag37!=null) {
					_nvBOIdTable_.put(tag11.asString(), tag37.asString());
				}
				String tuID = _nvTuTable.get(sysOrdID);
//System.out.println("tuID"+tuID);

				FixOrder forder = FixOrderSet.rent();
				
				FixC._provider.convertToOrder(forder,_FixVersion, fmsg);
				Z_FixC_Order report = ZFCOrderSet.rent();
				report._fixcID = _entity_id;
				report._tuID = tuID;
				report._orderID = sysOrdID;
				report._MsgType = msg.getMsgType();
				report._fix_acc = forder._fix_acc;
				report._price= forder._price;
				report._auxprice= forder._auxprice;
				report._execquantity= forder._execquantity;
				report._execprice= forder._execprice;
				report._Rquantity= forder._Rquantity;
				report._leaveQuantity= forder._leaveQuantity;
				report._avgprice= forder._avgprice;
				report._cumquantity = forder._cumquantity;
				report._serverOrderID = forder._serverOrderID;
				report._execID = forder._execID;
				report._orderStatus = ""+forder._orderStatus;
				report._execType = forder._execType;
				report._execRefID= forder._execRefID;
				report._execTransType= forder._execTransType;
//				report.= ;
				
				report.cpExtra(forder.extras);
				report.code();
		    	FCmsgClient.sendFS(report._msg,true);
		    	
		    	ZFCOrderSet.cash(report);

				Log.log("FIX msg",msg.getMsgType(),tuID,sysOrdID,forder._fix_acc,"(",forder._price,forder._auxprice,")",
						forder._cumquantity,forder._avgprice,"[",forder._execquantity,forder._execprice,forder._Rquantity,"]",
						forder._serverOrderID,forder._execID,""+forder._orderStatus,forder._execType,forder._execTransType);
		    	FixOrderSet.cash(forder);
			}
		}
		
		FixMsgSet.cash(fmsg);
	}
	
	// thread processes messages from FIX server
	public void run() {
		Message msg;
		while (go) {
			if (_fix_started) {
				do {
					msg = _fixMsg.pop(); // this is a non-block call
					if (msg != null) {
						// process this message
						processFixMsg(msg);
					} 
				} while (msg!=null);
				
			}
			try {
				_block.poll(987654321,TimeUnit.DAYS);
			} catch (InterruptedException e) {
				break;
			}
		}
	}
	
    @Override
    public void message(FIXMessage message) {
        add(message);
    }

    @Override
    public void close(FIXConnection connection, String message) {
    	// receive wrong format message
    	// message will be ignored
    	reportError(10000,connection, null, "Receive wrong format message: "+message);
    	Log.log("Receive wrong format message:",message);
    }

    @Override
    public void sequenceReset(FIXConnection connection) {
    	// receive reset sequence request
    	// As a FIX client, we do not accept reset seqnum, we can only do manual seqnum reset
    	reportError(10001,connection, null, "Sequence reset request received!!");
    }

    @Override
    public void tooLowMsgSeqNum(FIXConnection connection, long receivedMsgSeqNum, long expectedMsgSeqNum) {
    	try {
			connection.sendLogout("MsgSeqNum too low, expecting "+expectedMsgSeqNum+" but received "+receivedMsgSeqNum);
		} catch (IOException e) {
		}
    	reportError(10002,connection, null, 
    			"Received MsgSeqNum too low, expecting "+expectedMsgSeqNum+" but received "+receivedMsgSeqNum);
   }

    @Override
    public void heartbeatTimeout(FIXConnection connection) {
       	// test message timeout
    	// TODO ignore for now
    }

    @Override
    public void reject(FIXConnection connection, FIXMessage message) {
    	FIXValue tag45 = message.valueOf(45);
    	FIXValue tag58 = message.valueOf(58);
    	FIXValue tag371 = message.valueOf(371);
    	
    	if (tag45==null) {
    		reportError(20000,connection, message,"unknow error!!");
    	}
    	else {
	    	byte[] origMsg = _sessionData.getSendMsg(tag45.asInt());
	    	if (origMsg!=null) {
	    		FIXMessage msg = FIXMessage.fromString(new String(origMsg));
	    		FIXValue tag11 = msg.valueOf(11);
	    		if (tag11!=null) {
	    			// order related reject
	    			String sysOrdID = _nvOIdTable.get(tag11.asString());
					String tuID = _nvTuTable.get(sysOrdID);
					reportOrderError(30000, connection, message, "Tag "+tag371.asString()+" : "+
									tag58.asString(), tuID, sysOrdID);
	    		}
	    		else {
		    		reportError(20000,connection, message, tag58+" ("+tag371+") "+(new String(origMsg)));
	    		}
	    	}
	    	else {
	    		reportError(20000,connection, message,"unknow error!!");
	    	}
    	}
        add(message);
    }

    @Override
    public void logon(FIXConnection connection, FIXMessage message) {
    	// check user/pwd if required
    	// we are client side so we do not do user/pwd check now
       	connection.set_session_status(true);
        add(message);
        _status = MessageCode.FixClient_Login;
        reportStatus();
    }

    @Override
    public void logout(FIXConnection connection, FIXMessage message) {
    	connection.set_session_status(false);
        add(message);
        _status = MessageCode.FixClient_Logout;
        reportStatus();
    }

    private void add(FIXMessage message) {
		// we handle gap fill message here
		FIXValue tag35 = message.getMsgType();
		if (tag35.asString().charAt(0)=='4') {	// gap fill message
			long seqNum = message.getMsgSeqNum();
			FIXValue tag36 = message.valueOf(36);
			FIXValue tag123 = message.valueOf(123);
			if (tag36!=null && tag123!=null && tag123.asBoolean())
				_sessionData.seqInSet(seqNum, tag36.asInt(), message.toString());
			
			return;	// gap fill message processed
		}

        add(Message.get(message));
    }

    private synchronized void add(Message message) {
    	_fixMsg.push(message);
    	if (_block.size()<2) 
    		_block.offer(_block.size());
    }
	// ========^^^==========- process fix messasges received from server ===========

	
	// =====vvv========== communication with Trading System ======================
    
    public static void reportStatus() {
    	Z_FixC_Status cmd = new Z_FixC_Status();
    	long tot = Runtime.getRuntime().totalMemory();
    	long fre = Runtime.getRuntime().freeMemory();
    	cmd._fixcID = _entity_id;
    	cmd._status = _status; 
    	
    	if (_status == MessageCode.FixClient_Login) {
        	long ct = Clock.getTime();
        	if (ct > _last_HB_time) {
        		long intv = ct - _last_HB_time;
        		if (intv > 60000 && intv < 600000) {
        			cmd._status =  MessageCode.FixClient_No_HB;
        		}
        	}
    	}
    	
    	cmd._memoryAvaM = fre/1000000;
    	cmd._memoryUsedM = (tot-fre)/1000000;
    	cmd.code();
    	FCmsgClient.sendFS(cmd._msg,false);
    }
	
    public static void reportError(int type, FIXConnection connection, FIXMessage message, String err) {
    	Z_FixC_Error cmd = new Z_FixC_Error();
    	cmd._fixcID = _entity_id;
    	cmd._error = err; 
    	cmd._error_type = type;
    	if (message!=null) {
			FIXValue tag35 = message.getMsgType();
			if (tag35!=null) cmd._MsgType = tag35.asString();
			cmd._SeqNum = message.getMsgSeqNum();
			cmd._fix_msg = message.toString();
    		
    	}
    	cmd.code();
    	FCmsgClient.sendFS(cmd._msg,false);
    }

    public static void reportOrderError(int type, FIXConnection connection, FIXMessage message, String err,
    				String tuid, String orderid) {
    	Z_FixC_OrderErr cmd = new Z_FixC_OrderErr();
    	cmd._fixcID = _entity_id;
    	cmd._error = err; 
    	cmd._error_type = type;
    	cmd._tuID = tuid;
    	cmd._orderID = orderid;
    	cmd.code();
    	FCmsgClient.sendFS(cmd._msg,false);
    }

    
    
    public static String _serverIP = "localhost";
	public static int _serverPort = 19713;
	private static int _fixClientType = 2;
	public static int _entity_id = 60;
	
	public static int _status = 0;
	
	public static long _last_HB_time = 0;

	public static boolean _sys_ready = false;
	
	public static boolean _infoReady = false;
	public static boolean _fix_started = false;
	
	public static R_FixC_Start _sessionR = new R_FixC_Start();
	
	// main thread processes communication messages from ATS
	private static Timer _Timer = new Timer();
	private static TimerI _TimerI = null;
	
    private static class InitConn implements Runnable {

        @Override
        public void run() {
			while (!_infoReady) {
				// send request to server
				C_FixC_Start cmd = new C_FixC_Start();
				while (!FCmsgClient.sendFS(cmd._msg,false)) {
					// connection not ready
//System.out.println("connect to ats failed!");
					try {
						Thread.sleep(1000);
					} catch (InterruptedException e) {
						e.printStackTrace();
						return;
					}
				}
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					e.printStackTrace();
					return;
				}
//System.out.println("ats connected!"+"  inforeday "+(_infoReady?"yes":"no"));
			}
        }

    }
    
	public static void fixCmain() {
		// start order timer
		_Timer.start();
		
		FCmsgClient toserver =  new FCmsgClient(_serverIP,_serverPort,_fixClientType);
		toserver.start();
		
		// get fix connection info and process message from ATS
		(new Thread(new InitConn())).start();
		
		processMsg();  // never return
	}
	
	public static void processMsg() {
		TCPmsg msg;
		while ((msg  = FCmsgClient.get()) != null) { // it blocks thread so never return null
			switch (msg._type_) {
			
			case MessageCode.C_SYS_NewOrder:	// send new order to server
			{
				OrderProcessing.sendNewOrder(msg);
				break;
			}
			case MessageCode.C_SYS_CancelOrder:	// send new order to server
			{
				OrderProcessing.sendCancelOrder(msg);
				break;
			}
			case MessageCode.C_SYS_ReplaceOrder:	// send new order to server
			{
				OrderProcessing.sendReplaceOrder(msg);
				break;
			}
			case MessageCode.C_SYS_Hello:	// 
			{
				//Log.log("Receive C_SYS_Hello message from ATS.");
				reportStatus();
				break;
			}
			case MessageCode.R_FixC_Start:	// fix start up info
				_infoReady = true;
				if (!_fix_started) {
					Log.log("Receive R_FixC_Start message from ATS.");
					_fix_started = true;	// only first reply message used
					_status = MessageCode.FixClient_DisConnect;
					reportStatus();
					_sessionR._msg = msg;
					if (!startSession(_sessionR)) {
						_fix_started = false;
						_infoReady = false;
						try {
							Thread.sleep(12345);
						} catch (InterruptedException e) {
							e.printStackTrace();
							return;
						}
						return;
					}
				}
				_sys_ready = true;
				break;
			default:
				Log.logNum("Unknown message: "+msg._type_,_sessionR._msg._num_,_sessionR._msg._items_);
			}
			
		}
	}
	// =====^^^========== communication with Trading System ======================
	
    
   // =====vvv============- main ========================================
	public static int _MaxLogMsgSize_ = 2000;
	public static int _MaxConcurrentLog_ = 64;
	public static int _LogPort_ = 19713;
	public static String _LogIP_ = "localhost";
    private static FixC _listerner;
	
    public static void main(String[] args) {
   	// initialization
		String dd = getFromCMDLine(args,"data.dir");
		if (dd!=null) _localStorage = dd;
		
		String cl = getFromCMDLine(args,"log.ip");
		String clp = getFromCMDLine(args,"log.port");
	   	if (cl!=null) _LogIP_ = cl;
	   	if (clp!=null) {
	   		_LogPort_ = Integer.parseInt(clp);
	   	}
		String cIP = getFromCMDLine(args,"sys.ip");
		String cPort = getFromCMDLine(args,"sys.port");
		String id = getFromCMDLine(args,"self.id");
	   	if (cIP!=null) _serverIP = cIP;
	   	if (cPort!=null) {
	   		_serverPort = Integer.parseInt(cPort);
	   	}
	   	if (id!=null) {
	   		_entity_id = Integer.parseInt(id);
	   	}
		LogClient.setServer(_LogIP_, _LogPort_, 
				_MaxLogMsgSize_, _MaxConcurrentLog_);
		LogClient.setClientID(_entity_id);

		File f = new File(_localStorage);
		if (!f.exists() || f.isFile()) {
			if (!f.mkdirs()) {
				Log.logErr("Cannot find or create data directory!!");	
				System.exit(112);
			}
		}
		
		// tell system ready to start
		loadNVHT(_localStorage);
		fixCmain();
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
