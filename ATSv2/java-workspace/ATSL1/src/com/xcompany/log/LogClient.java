package com.xcompany.log;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class LogClient {
	private static int maxbufsize = 2000;
	private static int concurrentlog = 64;
	private static DatagramSocket socket_;
	private static DatagramPacket packet_;
	private static byte clientID = 0;
	private static int serverPort = 19713;
	private static InetAddress toIP_;
	private static byte level;
	private static AtomicLong sequence = new AtomicLong(0);
	
    private static ByteBuffer[] buffer_ = new ByteBuffer[concurrentlog];    
    private static ByteBuffer[] buffer_long = new ByteBuffer[concurrentlog];    
    private static ByteBuffer[] buffer_int = new ByteBuffer[concurrentlog];    
    private static ByteBuffer[] buffer_doub = new ByteBuffer[concurrentlog];    
    
    private static ConcurrentHashMap<Long,Integer> map = new ConcurrentHashMap<Long,Integer>(128);
    private static ConcurrentHashMap<Integer,Long> owner = new ConcurrentHashMap<Integer,Long>(128);
    private static Object sync = new Object();
    
    private static Random rand = new Random();
    private static byte[] sendbuf_ = new byte[maxbufsize];

	public static void setClientID(int c) { clientID = (byte)c; }
	
	// call once at the program starts
	public static boolean setServer(String ip, int ...port_bs_con ) {
		serverPort = port_bs_con[0];
		if (port_bs_con.length>1) maxbufsize = port_bs_con[1];
		if (port_bs_con.length>2) concurrentlog = port_bs_con[2];
		try {
			toIP_ = InetAddress.getByName(ip);
			socket_ = new DatagramSocket();
			packet_ = new DatagramPacket(sendbuf_,sendbuf_.length);
			for (int i=0;i<buffer_.length;i++) {
				buffer_[i] = ByteBuffer.allocate(2560);
				buffer_[i].order(ByteOrder.BIG_ENDIAN);
				buffer_long[i] = ByteBuffer.allocate(Long.BYTES);
				buffer_long[i].order(ByteOrder.BIG_ENDIAN);
				buffer_int[i] = ByteBuffer.allocate(Integer.BYTES);
				buffer_int[i].order(ByteOrder.BIG_ENDIAN);
				buffer_doub[i] = ByteBuffer.allocate(Double.BYTES); 
				buffer_doub[i].order(ByteOrder.BIG_ENDIAN);
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}
	
	private static int getBufID() {
		long threadid = Thread.currentThread().getId();
		Integer bufidx = map.get(threadid);
		if (bufidx==null) {
			// not own any buf, found a free buffer
			while (true) {
				bufidx = rand.nextInt(concurrentlog);
				if (owner.containsKey(bufidx)) {
					bufidx = (bufidx+1)%concurrentlog;
				}
				else {
					synchronized (sync) {
						if (owner.containsKey(bufidx)) {
							bufidx = (bufidx+1)%concurrentlog;
						}
						else {
							owner.put(bufidx,threadid);
							map.put(threadid, bufidx);
							break;
						}
					}
				}
			}
			return bufidx;
		}
		else {
			Long ownidx =  owner.get(bufidx);
			if (ownidx==null) {
				// unusual, error
				owner.put(bufidx, threadid);
				return bufidx;
			}
			if (ownidx!=null && ownidx==threadid) {
				// find the right buffer
				return  bufidx;
			}
			else {
				// owner is another thread, find a new free buffer
				while (true) {
					bufidx = rand.nextInt(concurrentlog);
					if (owner.containsKey(bufidx)) {
						bufidx = (bufidx+1)%concurrentlog;
					}
					else {
						synchronized (sync) {
							if (owner.containsKey(bufidx)) {
								bufidx = (bufidx+1)%concurrentlog;
							}
							else {
								owner.put(bufidx,threadid);
								map.put(threadid, bufidx);
								break;
							}
						}
					}
				}
				return bufidx;
			}
		}
	}
	private static void releaseBuf(int id) {
		long threadid = Thread.currentThread().getId();
		Integer bufidx = map.get(threadid);
		Long ownid = owner.get(id);
		if (bufidx==null) {
			// something wrong, should equal to id
			if (ownid==threadid) {
				owner.remove(id);
			}
		}
		else if (bufidx==id) {
			map.remove(threadid);
			if (ownid == threadid) {
				owner.remove(id);
			}
		}
	}
	
	// -------------------------- start a log item here --------------
	public static void log(int logLevel) {
		level = (byte)logLevel;
		int bufid = getBufID();
		buffer_[bufid].clear();
		buffer_[bufid].put(clientID);
		buffer_[bufid].put(level);
		buffer_[bufid].putLong(System.currentTimeMillis());
		buffer_[bufid].putLong(sequence.getAndIncrement());
	}
	public static void add(int i) {
		int bufid = getBufID();
		add(bufid,i);
	}
	private static void add(int bufid, int i) {
		buffer_[bufid].put((byte)1);
        buffer_[bufid].put((byte)(Integer.BYTES));
		buffer_[bufid].putInt( i);
	}
	public static void add(long i) {
		int bufid = getBufID();
		add(bufid,i);
	}
	private static void add(int bufid, long l) {
		buffer_[bufid].put((byte)2);
        buffer_[bufid].put((byte)(Long.BYTES));
		buffer_[bufid].putLong(l);
	}
	public static void add(float i) {
		int bufid = getBufID();
		add(bufid,i);
	}
	private static void add(int bufid, float f) {
		buffer_[bufid].put((byte)3);
        buffer_[bufid].put((byte)(Double.BYTES));
		buffer_[bufid].putDouble((double)f);
	}
	public static void add(double i) {
		int bufid = getBufID();
		add(bufid,i);
	}
	private static void add(int bufid, double d) {
		buffer_[bufid].put((byte)3);
        buffer_[bufid].put((byte)(Double.BYTES));
		buffer_[bufid].putDouble(d);
	}
	public static void add(boolean i) {
		int bufid = getBufID();
		add(bufid,i);
	}
	private static void add(int bufid, boolean b) {
		buffer_[bufid].put((byte)4);
        buffer_[bufid].put((byte)1);
		buffer_[bufid].put(b?(byte)1:(byte)0);
	}
	public static void add(byte i) {
		int bufid = getBufID();
		add(bufid,i);
	}
	private static void add(int bufid, byte b) {
		buffer_[bufid].put((byte)4);
        buffer_[bufid].put((byte)1);
		buffer_[bufid].put(b);
	}
	private static void addX(int bufid, Object obj) {
		if (obj==null || obj instanceof String) {
			String str = (String)obj;
			if (str==null) str = "null";
			buffer_[bufid].put((byte)0);
			int len = str.length()>255?255:str.length();
			byte blen = len>127?(byte)(len-256):(byte)len;
			buffer_[bufid].put(blen);
			buffer_[bufid].put(str.getBytes(),0,len);
		}
		else if (obj instanceof Integer) {
			add(bufid,((Integer)obj).intValue());
		}
		else if (obj instanceof Long) {
			add(bufid,((Long)obj).longValue());
		}
		else if (obj instanceof Double) {
			add(bufid,((Double)obj).doubleValue());
		}
		else if (obj instanceof Boolean) {
			add(bufid,((Boolean)obj).booleanValue());
		}
		else if (obj instanceof byte[]) {
			String str = "[byte array : "+((byte[])obj).length+"]";
			buffer_[bufid].put((byte)0);
			int len = str.length()>255?255:str.length();
			byte blen = len>127?(byte)(len-256):(byte)len;
			buffer_[bufid].put(blen);
			buffer_[bufid].put(str.getBytes(),0,len);
			
		}
		else {
			String str = obj.toString();
			buffer_[bufid].put((byte)99);
			int len = str.length()>255?255:str.length();
			byte blen = len>127?(byte)(len-256):(byte)len;
			buffer_[bufid].put(blen);
			buffer_[bufid].put(str.getBytes(),0,len);
			
		}
		
	}
	
	public static void add(Object ... objects ) {
		if (objects.length>0) {
			int bufid = getBufID();
			for (int i=0;i<objects.length;i++) {
				addX(bufid,objects[i]);
			}
		}
 	}
	
	// --------------------------- end a log item by send it ----------
	public static void send() {
		int bufid = getBufID();
		int len = buffer_[bufid].position();
		buffer_[bufid].flip();
		packet_.setAddress(toIP_);
		packet_.setPort(serverPort);
		packet_.setData(buffer_[bufid].array(),0,len);
		packet_.setLength(len);
	    try {
			socket_.send(packet_);
		} catch (Exception e) {
			e.printStackTrace();
		}
	    releaseBuf(bufid);
	}
	
    public static byte[] longToBytes(int idx, long x) {
    	buffer_long[idx].clear();
        buffer_long[idx].putLong(0, x);
        return buffer_long[idx].array();
    }
    public static long bytesToLong(int idx, byte[] bytes, int start) {
    	buffer_long[idx].clear();
        buffer_long[idx].put(bytes, start, Long.BYTES);
        buffer_long[idx].flip();
        return buffer_long[idx].getLong();
    }

    public static byte[] intToBytes(int idx, int x) {
    	buffer_int[idx].clear();
        buffer_int[idx].putInt(0, x);
        return buffer_int[idx].array();
    }
    public static int bytesToInt(int idx, byte[] bytes, int start) {
    	buffer_int[idx].clear();
        buffer_int[idx].put(bytes, start, Integer.BYTES);
        buffer_int[idx].flip();
        return buffer_int[idx].getInt();
    }

    public static byte[] doubleToBytes(int idx, double x) {
    	buffer_doub[idx].clear();
        buffer_doub[idx].putDouble(0, x);
        return buffer_doub[idx].array();
    }
    public static double bytesToDouble(int idx, byte[] bytes, int start) {
    	buffer_doub[idx].clear();
        buffer_doub[idx].put(bytes, start, Double.BYTES);
        buffer_doub[idx].flip();
        return buffer_doub[idx].getDouble();
    }

    

}
