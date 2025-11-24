package com.xcompany.test;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import com.xcompany.log.Log;
import com.xcompany.log.LogClient;
import com.xcompany.util.TCPclient;
import com.xcompany.util.TCPmsg;

public class TCPtest {

	static TCPclient c = new TCPclient();
	public static void main (String argv[]) throws Exception {
		LogClient.setServer("127.0.0.1", 19713);
		LogClient.setClientID(7);

		c.startClient("localhost",19713,5);
		TCPmsg msg = new TCPmsg(8);
		msg.add(new String("tcp test"));
		c.send(msg);
		
		Thread.sleep(2000);
		
		msg.add(2000);
		c.send(msg);
		
		ByteBuffer bb = ByteBuffer.allocate(1023);
		bb.order(ByteOrder.nativeOrder());
		c.read(bb);
		
		while (true) {
			msg = c.get();
			if (msg!=null) {
				Log.logNum(msg._num_, msg._items_);
			}
			msg = c.get();
			if (msg!=null) {
				Log.logNum(msg._num_, msg._items_);
			}
			else break;
		}
	}
}
