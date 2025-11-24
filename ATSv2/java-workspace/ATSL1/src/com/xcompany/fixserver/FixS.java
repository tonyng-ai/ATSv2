package com.xcompany.fixserver;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.util.LinkedList;

public class FixS extends Thread {

	// market  ask/bid  symbol price  volume 
	// set autocancel on/off
	// set autoreplace on/off
	// set autoack on/off
	// orderrej  tag37 cancel/replace text-reason
	// mesrej  RefSeqNum SessionRejectReason RefMsgType RefTagID text-reason
	// ack  tag11 
	// resend begin end
	// quit
	// list
	//set order status X tag37 end/cont
	
	private static DatagramSocket socket_;
	private static DatagramPacket packet_;
    private static byte[] recvbuf_ = new byte[1500];
    
    public static FixS _server_ = null;
    private String forMarketData = null;
    
    public FixS() {}
    
    public FixS(String md) {
    	forMarketData = md;
    }
    
    
    public static void sendMarketData(String data) {
    	(new FixS(data)).start();
    }
	
	public void run() {
		if (forMarketData!=null) {
			try {
				_server_.marketdata(forMarketData);
			} catch (IOException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}
			return;
		}
		
		try {
			socket_ = new DatagramSocket(Session._serverPort );
			packet_ = new DatagramPacket(recvbuf_,recvbuf_.length);
		} catch (Exception e) {
			e.printStackTrace();
			return;
		}
		try {
			while (true) {
				socket_.receive(packet_);
				if (packet_.getLength() > 0) {
					marketdata(new String(packet_.getData(), 0, packet_.getLength()));
				} 
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		// read system.in
//        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
//	    try {
//			while (true) {
//				System.out.print(": ");
//				String name = reader.readLine();
//				if (name.isEmpty() == false) {
//					marketdata(name);
//				} 
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		System.exit(0);
    }

	private void marketdata(String name) throws IOException, Exception {
		String[] ps = name.trim().split(" ");
		System.err.println("Control info>>> "+name);
		if (ps[0].equalsIgnoreCase("market")) {			// market  ask/bid  symbol price  volume 
			if (ps.length==5) {
				try {
					if (ps[1].equalsIgnoreCase("ask")) {
						Session._manager.marketDataIn(ps[2], Double.parseDouble(ps[3]), Double.parseDouble(ps[4]), true);
					}
					else if (ps[1].equalsIgnoreCase("bid")) {
						Session._manager.marketDataIn(ps[2], Double.parseDouble(ps[3]), Double.parseDouble(ps[4]), false);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		else if (ps[0].equalsIgnoreCase("list")) {		// list
			Session._manager.printAllOrder();
		}
		else if (ps[0].equalsIgnoreCase("orderrej")) {	// orderrej  tag37 cancel/replace text-reason
			if (ps.length>=4) 
				Session._manager.cancelReject(ps[1],ps[3],ps[2].equalsIgnoreCase("cancel")); 
		}
		else if (ps[0].equalsIgnoreCase("mesrej")) {	// mesrej  RefSeqNum SessionRejectReason RefMsgType RefTagID text-reason
			if (ps.length>=6) 
				Session._manager.doReject(Long.parseLong(ps[1]),Integer.parseInt(ps[2]),ps[5],ps[3],Integer.parseInt(ps[4])); 
		}
		else if (ps[0].equalsIgnoreCase("ack")) {	// ack  tag11  
			if (ps.length==2) 
				Session._manager.ackOrder(ps[1]); 
		}
		else if (ps[0].equalsIgnoreCase("quit")) {		// quit
			FixS.saveCfg();
			System.exit(0);
		}
		else if (ps[0].equalsIgnoreCase("set")) {
			if (ps.length==3) {
				if (ps[1].equalsIgnoreCase("autocancel")) {		// set autocancel on/off
					Session._manager.setAutoCancel(ps[2].equalsIgnoreCase("on"));
				}
				else if (ps[1].equalsIgnoreCase("autoreplace")) {	// set autoreplace on/off
					Session._manager.setAutoReplace(ps[2].equalsIgnoreCase("on"));					
				}
				else if (ps[1].equalsIgnoreCase("autoack")) {	// set autoack on/off
					Session._manager.setAutoAck(ps[2].equalsIgnoreCase("on"));					
				}
			}
			else if (ps.length>5) {
				if (ps[1].equalsIgnoreCase("order")) {		// set order status X tag37 end/cont
					if (ps[2].equalsIgnoreCase("status")) {
						Session._manager.setOrderStatus(ps[5], ps[4].charAt(0), ps[6].equalsIgnoreCase("end"));
					}
				}
			}
		}
		else if  (ps[0].equalsIgnoreCase("resend")) {
			if (ps.length==3) {
				Session._manager.requireResend(Integer.parseInt(ps[1]),Integer.parseInt(ps[2]));
			}
		}
		else if (ps[0].equalsIgnoreCase("test")) {
			if (ps.length==3) {
				Session._manager.testCmd(ps[1], Double.parseDouble(ps[2]));
			}
		}
		else if (ps[0].equalsIgnoreCase("help")) {
			// print help message
		}
	}
	
	
	
//==================================== static part ============================
	private static boolean seqReset = true;
	private static String  cfgpathfn = null;
	public static boolean useMS = true;
	
    public static void main(String[] args) {
    	try {
    		if (args.length<2) {
    			System.out.println("Usage: <runtime-data-directory> <sessionn-cfg> [<ms-time(TRUE/false)>]");
    			System.exit(1);
    		}
			cfgpathfn = args[0]+File.separator+args[1];
    		if (args.length>2) {
    			useMS = args[2].trim().equalsIgnoreCase("true");
    		}
    		// setup log
    		FSLog.set(args[0]+File.separator+"FixServerLog.log");
    		FSLog.reset(true);
    		
    		// read fix session configuration
			LinkedList<String> lines = loadFile(cfgpathfn);
    		if (lines!=null) {
     			while (lines.size()>0) {
    				String str = lines.removeFirst().trim();
    				if (str.startsWith("#")==false) {
    					{
    							if (str.startsWith("serverPort")) {
    								Session._serverPort = Integer.parseInt(getValue(str));
    							}
    							if (str.startsWith("BeginString")) {
    								Session._BeginString = getValue(str);
    							}
    							else if (str.startsWith("SenderCompID")) {
    								Session._SenderCompID = getValue(str);
    							}
    							else if (str.startsWith("TargetCompID")) {
    								Session._TargetCompID = getValue(str);
    							}
    							else if (str.startsWith("AlwaysReset")) {
    								FixS.seqReset = Boolean.parseBoolean(getValue(str));
    							}
    							else if (str.startsWith("HeartBeat")) {
    								Session._HeartBeat = Integer.parseInt(getValue(str));
    							}
    							else if (str.startsWith("InSeq")) {
    								Session.in_seq = Integer.parseInt(getValue(str));
    							}
    							else if (str.startsWith("OutSeq")) {
    								Session.out_seq = Integer.parseInt(getValue(str));
    							}
    					}
    				}
    			}
    		}
    		if (FixS.seqReset) {
    			Session.in_seq = 0;
    			Session.out_seq = 1;
    		}
    		Runtime.getRuntime().addShutdownHook(new Thread(new ShutDownHook()));
    		try {
				mainFix(Session._serverPort);
			} catch (Exception e) {
				FixS.saveCfg();
				e.printStackTrace();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
     }

    private static void mainFix(int port) throws IOException {
        Acceptor acceptor = Acceptor.open(new InetSocketAddress(port));
        Session.setFixConfig();
        Session._manager = new TestAcceptor();
        Session._manager.start();
        _server_ = (new FixS());
        _server_.start();

        while (true) {
			try {
				FSLog.log("Session waiting for connection");
				Session session = acceptor.accept();
				Session._manager.sessionReady = true;
				FSLog.log("Session connected.");
				Session._manager.init(session.getConnection());
				while (true) {
					if (session.getConnection().receive() < 0)
						break;

				}
				Session._manager.sessionReady = false;
				session.getConnection().close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
    }
    
    protected static void saveCfg() throws Exception {
    	FileOutputStream _Outstream=null;
    	if (FixS.cfgpathfn!=null) {
    		_Outstream = new FileOutputStream(FixS.cfgpathfn,false);
    		StringBuilder _strbud = new StringBuilder(1024);
    		_strbud.append("serverPort="+Session._serverPort+"\n");
    		_strbud.append("BeginString="+Session._BeginString +"\n");
    		_strbud.append("SenderCompID="+Session._SenderCompID+"\n");
    		_strbud.append("TargetCompID="+Session._TargetCompID+"\n");
    		_strbud.append("AlwaysReset="+FixS.seqReset+"\n");
    		_strbud.append("HeartBeat="+Session._HeartBeat+"\n");
    		_strbud.append("InSeq="+Session.in_seq+"\n");
    		_strbud.append("OutSeq="+Session.out_seq+"\n");
    		_Outstream.write(_strbud.toString().getBytes());
    		_Outstream.close();
    	}
    	
    }

	private static String getValue(String line) {
		return line.substring(line.indexOf('=')+1).trim();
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
				FSLog.log("File: "+fileName+"   "+text.size()+" lines");
				return text;
			} catch (IOException e) {
				FSLog.log(e+"\nload file fail!");
			}
	    }
	    return null;
	}
}
