package com.xcompany.util;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

import com.xcompany.log.Log;

public class TCPclient {
    private static ArrayBlockingQueue<TCPmsg> _msgs_ = new ArrayBlockingQueue<TCPmsg>(512);
    
    public static TCPmsg get() {
    	try {
			return _msgs_.poll(1234567890,TimeUnit.MINUTES);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
    	return null;
    }
	
	private SocketChannel _client;
	private ByteBuffer _buffer;
	private TCPserial _serial = new TCPserial();
	
	private Object sendSync = new Object();
	private boolean remain = true;
	public boolean send(TCPmsg msg) { 
		synchronized (sendSync) {
			try {
				_buffer = _serial.serial(msg._num_, msg._items_, msg._type_);
//System.out.println("send a message "+_buffer.position());				
				_buffer.flip();
				remain = true;
				while (remain) 
				{
					if (_client!=null) {
						_client.write(_buffer);
					}
					else {
						// connection not ready
						return false;
					}
					remain = _buffer.hasRemaining();
					_buffer.compact();
				}
			} catch (Exception e) {
				e.printStackTrace();
				Log.logException(e, "TCPclient send error!");
				return false;
			}
		}
		return true;
	}

	// clientType
	// 1 Backend
	// 2 fix client
	// 3 fix server
    public boolean startClient(String IP, int port, int clientType) {
  
        try {
			InetSocketAddress hostAddress = new InetSocketAddress(IP, port);
			_client = SocketChannel.open(hostAddress);
			
			TCPmsg msg = new TCPmsg(0);
			msg.add(new Integer(clientType));
			if (!send(msg))
				throw new Exception("send TCP msg type 0 failed");
		} catch (Exception e) {
//			Log.logException(e, "TCP connection failed!");
//			e.printStackTrace();
			return false;
		}
        return true;
      }
    
    public boolean read(ByteBuffer bb) {
    	try {
    		int r=-1;
    		try {
				r = _client.read(bb);
			} catch (Exception e) {
			}
			if (r==-1) {
				Log.log("TCP connection lost.");
				return false;
			}
			readProcess(bb);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			Log.logException(e, "TCPclient read error!");
		}
    	return false;
    }
    
	private TCPserial _serialR = new TCPserial();
    private ByteBuffer readProcess(ByteBuffer buffer) {
        if (buffer.position()>4) 
        {
        	int dlen = buffer.position();
        	int totlen = dlen;
        	short len = buffer.getShort(2);
        	if  (dlen>=len) {
				while (dlen>=len) {
					buffer.flip();
					_serialR.deSerial(buffer);
					Object[] data = _serialR.getItems();
					if (((Integer) data[0]).intValue() == 0) {
						// first msg from client, include client id
						Log.log("TCP client get message type 0. ERROR!");
					} else {
						// regualre data
						TCPmsg msg = new TCPmsg(((Integer) data[0]).intValue());
						msg._num_ = _serialR.getNum() - 1;
						for (int i = 1; i <= msg._num_; i++) {
							msg._items_[i - 1] = data[i];
						}
						_msgs_.offer(msg);
					}
					buffer.compact();
					totlen -= len;
					if (totlen>4) {
					// more messages
						dlen = buffer.position();
						len = buffer.getShort(2);
					}
					else break;
				}
			}
        }
        return buffer;
    	
    }
    

    public void quit() {
    	try {
			_client.close();
		} catch (IOException e) {
		}
    }

}
