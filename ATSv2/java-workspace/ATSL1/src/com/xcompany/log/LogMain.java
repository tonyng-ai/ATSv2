package com.xcompany.log;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Vector;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class LogMain extends Thread  {
	private static int maxreceivesize = 2000;
	private static int maxbuffersize = 2000;

    private static int listenPort_ = 19713;
	private static DatagramSocket socket_;
	private static DatagramPacket packet_;
    private static byte[] procbuf_ = new byte[maxreceivesize];
    private static byte[] recvbuf_ = new byte[maxreceivesize];
    private static byte[][] msgBuf_ = new byte[maxbuffersize][maxreceivesize];
    private static int[] msglen_ = new int[maxreceivesize];
    private static AtomicInteger msghead_ = new AtomicInteger(0);
    private static AtomicInteger msgtail_ = new AtomicInteger(0);
    private static ArrayBlockingQueue<Object> block_ = new ArrayBlockingQueue<Object>(16);
    private static Object sync_ = new Object();
    
    private static Vector<LogViewI> views_;
    
    private static ByteBuffer buffer_long = ByteBuffer.allocate(Long.BYTES);    
    public static byte[] longToBytes(long x) {
    	buffer_long.clear();
        buffer_long.putLong(0, x);
        return buffer_long.array();
    }
    public static long bytesToLong(byte[] bytes, int start) {
    	buffer_long.clear();
        buffer_long.put(bytes, start, Long.BYTES);
        buffer_long.flip();
        return buffer_long.getLong();
    }

    private static ByteBuffer buffer_int = ByteBuffer.allocate(Integer.BYTES);    
    public static byte[] intToBytes(int x) {
    	buffer_int.clear();
        buffer_int.putInt(0, x);
        return buffer_int.array();
    }
    public static int bytesToInt(byte[] bytes, int start) {
    	buffer_int.clear();
        buffer_int.put(bytes, start, Integer.BYTES);
        buffer_int.flip();
        return buffer_int.getInt();
    }

    private static ByteBuffer buffer_doub = ByteBuffer.allocate(Double.BYTES);    
    public static byte[] doubleToBytes(double x) {
    	buffer_doub.clear();
        buffer_doub.putDouble(0, x);
        return buffer_doub.array();
    }
    public static double bytesToDouble(byte[] bytes, int start) {
    	buffer_doub.clear();
        buffer_doub.put(bytes, start, Double.BYTES);
        buffer_doub.flip();
        return buffer_doub.getDouble();
    }

    static {
    	buffer_long.order(ByteOrder.BIG_ENDIAN);
    	buffer_int.order(ByteOrder.BIG_ENDIAN);
    	buffer_doub.order(ByteOrder.BIG_ENDIAN);
    }
    public static char[] bytesToChars(byte[] bytes, int start, int len) {
    	try {
			return (new String(bytes,start,len,"ISO-859-1")).toCharArray();
		} catch (UnsupportedEncodingException e) {
		}
    	return (new String(bytes,start,len)).toCharArray();
    }
    
    private static StringBuilder strbuf_ = new StringBuilder();
    private void log(int totallen) {
		long ct = System.currentTimeMillis();
   	// log the content in procbuf
    	strbuf_.setLength(0);
    	byte clientID = procbuf_[0];
    	byte level = procbuf_[1];
    	long time = bytesToLong(procbuf_, 2);
    	long seq = bytesToLong(procbuf_,2+Long.BYTES);
    	int itemp =  Long.BYTES*2+2;
    	byte type;
    	int len;
    	strbuf_.append(clientID);
    	strbuf_.append(" ");
    	strbuf_.append(level);
    	strbuf_.append(" ");
    	strbuf_.append(time);
    	strbuf_.append(" (");
    	strbuf_.append(ct-time);
    	strbuf_.append(") ");
    	strbuf_.append(seq);
    	strbuf_.append(" ");
    	while (itemp<totallen) {
    		// process one item
    		type = procbuf_[itemp];
    		len = procbuf_[itemp+1]<0?(256+procbuf_[itemp+1]):procbuf_[itemp+1];
//    System.out.println("t "+type+"  len "+len);
    		switch (type) {
    		case 0:		// string
    			for (int i=0;i<len;i++)
    				strbuf_.append((char)procbuf_[itemp+2+i]);
    	    	strbuf_.append(" ");
    			itemp = itemp+2+len;
    			break;
    		case 1:		// int
    			strbuf_.append(bytesToInt(procbuf_,itemp+2));
    	    	strbuf_.append(" ");
    			itemp = itemp+2+len;
    			break;
    		case 2:		// long
    			strbuf_.append(bytesToLong(procbuf_,itemp+2));
    	    	strbuf_.append(" ");
    			itemp = itemp+2+len;
    			break;
    		case 3:		// double
    			strbuf_.append(bytesToDouble(procbuf_,itemp+2));
    	    	strbuf_.append(" ");
    			itemp = itemp+2+len;
    			break;
    		case 4:		// byte, boolean
    			strbuf_.append((int)(procbuf_[itemp+2]));
    	    	strbuf_.append(" ");
    			itemp = itemp+2+len;
    			break;
    		default:	// binary
    	    	strbuf_.append("<Binary ");
    	    	strbuf_.append(len);
    	    	strbuf_.append(" bytes> ");
    			
    			itemp = itemp+2+len;
    		}
    	}
    	
    	if (_filelog!=null) {
    		logtofile(strbuf_.toString());
    	}
    	else
    		System.out.println(strbuf_.toString());
    	for (int i=0;i<views_.size();i++)
    		if (views_.get(i)!=null)
    			views_.get(i).receive(strbuf_.toString());
    }
 
    public void run() {
		int head, tail, len;
    	while (true) {
    		head = msghead_.intValue();
    		tail = msgtail_.intValue();
    		while (head!=tail) {
    			// message in the queue
    			len = msglen_[head];
    			procbuf_ = Arrays.copyOf(msgBuf_[head], len);
    			if (head+1==maxbuffersize) {
    				msghead_.set(0);
    			}
    			else {
    				msghead_.incrementAndGet();
    			}
        		log(len);
        		head = msghead_.intValue();
        		tail = msgtail_.intValue();
    		}
    		if (!block_.isEmpty()) {
    			block_.clear();
        		head = msghead_.intValue();
        		tail = msgtail_.intValue();
        		if (head!=tail)
        			continue;
    		}
    		// wait for input
			try {
				block_.poll(12345, TimeUnit.SECONDS);
			} catch (InterruptedException e) {
			    System.out.println("process h="+head+" t="+tail);
				e.printStackTrace();
			}
    	}
    }
 
    private static FileOutputStream _filelog = null;
    
    private String format(String msg) {
    	return msg;
    }
    private void logtofile(String msg) {
    	try {
			_filelog.write(format(msg).getBytes());
	    	_filelog.write('\n');
		} catch (IOException e) {
		}
    }
    
	public static void main(String[] args) {
		boolean gui = false;
		if (args.length==0) {
			System.out.println("Usage: <listen-port(19713)> [<log-file>] [gui]");
		}
		if (args.length>0) {
			listenPort_ = Integer.parseInt(args[0]);
		}
		if (args.length>1) {
			if ((args.length==2 && args[1].trim().equalsIgnoreCase("gui")) || 
					(args.length==3 && args[1].trim().equalsIgnoreCase("gui")) ||
					(args.length==3 && args[2].trim().equalsIgnoreCase("gui")) ) {
				gui = true;
			}
			if ((args.length==2 && !args[1].trim().equalsIgnoreCase("gui")) ||
					(args.length==3 && !args[1].trim().equalsIgnoreCase("gui"))) {
				try {
					_filelog = new FileOutputStream(args[1],true);
				} catch (FileNotFoundException e) {
					e.printStackTrace();
					_filelog = null;
				}
			}
			else if (args.length==3 && !args[2].trim().equalsIgnoreCase("gui")) {
				try {
					_filelog = new FileOutputStream(args[2],true);
				} catch (FileNotFoundException e) {
					e.printStackTrace();
					_filelog = null;
				}
			}
		}
		packet_ = new DatagramPacket(recvbuf_,recvbuf_.length);
		try {
//			if (args.length>1) {
//				socket_ = new DatagramSocket(null);
//				InetSocketAddress addr = new InetSocketAddress(args[1],listenPort_);
//				socket_.bind(addr);
//			} 
//			else 
				socket_ = new DatagramSocket(listenPort_);
		} catch (SocketException e) {
			e.printStackTrace();
			return;
		}

		views_ = new Vector();
		if (gui) {
			(new LogView()).start();
		}
		
		
		(new LogMain()).start();
		
		int tail;
		while (true) {
			try {
				socket_.receive(packet_);
				tail = msgtail_.intValue();
				if (tail+1==maxbuffersize) {
					msgBuf_[tail] = Arrays.copyOf(packet_.getData(), packet_.getLength());
					msglen_[tail] = packet_.getLength();
					msgtail_.set(0);
				}
				else {
					msgBuf_[tail] = Arrays.copyOf(packet_.getData(), packet_.getLength());
					msglen_[tail] = packet_.getLength();
					msgtail_.incrementAndGet();
				}
				if (msgtail_.intValue()!=msghead_.intValue()) {
					if (block_.size()<5)
						block_.add(sync_);
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
			
		}
	}
	public static void register(LogViewI viewer) {
		views_.add(viewer);
	}
	public static void deregister(LogViewI viewer) {
		views_.remove(viewer);
	}
}
