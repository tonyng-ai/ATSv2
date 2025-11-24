package com.xcompany.util;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

import com.xcompany.log.Log;
import com.xcompany.log.LogClient;

public class TCPServer {
    private static ArrayBlockingQueue<TCPSmsg> _msgs_ = new ArrayBlockingQueue<TCPSmsg>(512);
	private static boolean go = true;
  
    public static TCPSmsg get() { 
    	try {
			return _msgs_.poll(1234567890,TimeUnit.MINUTES);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
    	return null;
    }

    public static void main(String[] argv)  throws Exception {
		LogClient.setServer("127.0.0.1", 19713);
		LogClient.setClientID(5);
     	TCPServer s = new TCPServer();
     	Runnable server = new Runnable() {
    		public void run() {
    	   	    try {
					s.startServer("localhost", 19713);
				} catch (IOException e) {
					e.printStackTrace();
				}
    			
    		}
    	};
    	Runnable echo = new Runnable() {
    		public void run() {
    			while (true) {
    				TCPSmsg msg;
					try {
						msg = _msgs_.poll(1234567890,TimeUnit.MINUTES);
					} catch (InterruptedException e) {
						msg = null;
						e.printStackTrace();
					}
    				if (msg!=null) {
    					Log.log("send back",msg.clientid, msg.tcpmsg._num_);
    					Log.logNum(msg.tcpmsg._num_, msg.tcpmsg._items_);
    					s.send(msg.clientid,msg.tcpmsg);
    				}
    			}
    		}
    	};
    	(new Thread(server)).start();
    	(new Thread(echo)).start();
   }
    
    private Selector selector;
    private Map<SocketChannel,ByteBuffer> dataMapper = new HashMap<SocketChannel,ByteBuffer>();
    private Map<SocketChannel,ByteBuffer> clibbMapper = new HashMap<SocketChannel,ByteBuffer>();
    private Map<SocketChannel,TCPserial> seriMapper = new HashMap<SocketChannel,TCPserial>();
    private Map<SocketChannel,TCPserial> cliserMapper = new HashMap<SocketChannel,TCPserial>();
    private Map<SocketChannel,Integer> cidMapper = new HashMap<SocketChannel,Integer>();
    private Map<Integer,SocketChannel> recidMapper = new HashMap<Integer,SocketChannel>();
    private InetSocketAddress listenAddress;
   
    public  boolean isClientReady(Integer clientid) {
    	return recidMapper.containsKey(clientid);
    }
    
	private Object sendSync = new Object();
	public boolean send(int clientid, TCPmsg msg) {
		if (!isClientReady(clientid))
			return false;
		synchronized (sendSync) {
			try {
				while (true) {
					try {
						ByteBuffer buffer = clibbMapper.get(recidMapper.get(new Integer(clientid)));
						TCPserial seri = cliserMapper.get(recidMapper.get(new Integer(clientid)));
						buffer = seri.serial(msg._num_, msg._items_, msg._type_);
						buffer.flip();
						while (buffer.hasRemaining())
							recidMapper.get(new Integer(clientid)).write(buffer);
						break;
					} catch (Exception e) {
						Thread.sleep(1001);
					}
				}
			} catch (Exception e) {
				Log.logException(e, "TCPclient send error!");
				return false;
			}
		}
		return true;
	}
	
	public void quit() {
		go = false;
		_msgs_.offer(new TCPSmsg(0,new TCPmsg(0)));
	}

    public void startServer(String IP, int port) throws IOException {
        listenAddress = new InetSocketAddress(IP, port);
        selector = Selector.open();
        ServerSocketChannel serverChannel = ServerSocketChannel.open();
        serverChannel.configureBlocking(false);
 
        // retrieve server socket and bind to port
        serverChannel.socket().bind(listenAddress);
        serverChannel.register(selector, SelectionKey.OP_ACCEPT);
 
        while (go) {
            // wait for events
            selector.select();
 
            try {
				//work on selected keys
				Iterator keys = selector.selectedKeys().iterator();
				while (keys.hasNext()) {
				    SelectionKey key = (SelectionKey) keys.next();
 
				    // this is necessary to prevent the same key from coming up 
				    // again the next time around.
				    keys.remove();
 
				    if (!key.isValid()) {
				        continue;
				    }
 
				    if (key.isAcceptable()) {
				        accept(key);
				    }
				    else if (key.isReadable()) {
				        read(key);
				    }
				}
			} catch (Exception e) {
				Log.logException(e, "Error in socket processing.");
				e.printStackTrace();
			}
        }
    }
 
    //accept a connection made to this channel's socket
    private void accept(SelectionKey key) throws IOException {
  System.out.println("accept connection  ");
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel channel = serverChannel.accept();
        channel.configureBlocking(false);
        // register channel with selector for further IO
        dataMapper.put(channel, ByteBuffer.allocate(4096));		// read buffer
        dataMapper.get(channel).order(ByteOrder.nativeOrder());
        clibbMapper.put(channel, ByteBuffer.allocate(4096));	// send buffer
        clibbMapper.get(channel).order(ByteOrder.nativeOrder());
        seriMapper.put(channel, new TCPserial());		// serial for deseri of receive
        cliserMapper.put(channel, new TCPserial());		// serial for seri send
        
        channel.register(selector, SelectionKey.OP_READ);
    }
     
    //read from the socket channel
    private void read(SelectionKey key) throws IOException {
        SocketChannel channel = (SocketChannel) key.channel();
        ByteBuffer buffer = dataMapper.get(channel);
        TCPserial seri = seriMapper.get(channel);
        int numRead = -1;
        try {
			numRead = channel.read(buffer);
		} catch (Exception e) {
			e.printStackTrace();
		}
        if (numRead == -1) {
        	Log.log("TCP connection to client " , cidMapper.get(channel), "closed.");
            dataMapper.remove(channel);
            seriMapper.remove(channel);
            recidMapper.remove(cidMapper.get(channel));
            cidMapper.remove(channel);
            cliserMapper.remove(channel);
            channel.close();
            key.cancel();
            return;
        }
  
        if (buffer.position()>4) 
        {
        	int dlen = buffer.position();
        	int totlen = dlen;
        	short len = buffer.getShort(2);
        	if  (dlen>=len) {
				while (dlen>=len) {
					buffer.flip();
					seri.deSerial(buffer);
					Object[] data = seri.getItems();
					if (((Integer) data[0]).intValue() == 0) {
						// first msg from client, include client id
						cidMapper.put(channel, (Integer) data[1]);
						recidMapper.put((Integer) data[1], channel);
						Log.log("TCP client type", cidMapper.get(channel), "connected.");
						
					} 
						// regualre data
						TCPmsg msg = new TCPmsg(((Integer) data[0]).intValue());
						msg._num_ = seri.getNum() - 1;
						for (int i = 1; i <= msg._num_; i++) {
							msg._items_[i - 1] = data[i];
						}
						_msgs_.offer(new TCPSmsg(cidMapper.get(channel),msg));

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
   
    }
    
    
    
    
}
