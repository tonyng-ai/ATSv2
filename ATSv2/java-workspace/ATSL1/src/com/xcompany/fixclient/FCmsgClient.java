package com.xcompany.fixclient;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import com.xcompany.log.Log;
import com.xcompany.util.TCPclient;
import com.xcompany.util.TCPmsg;

public class FCmsgClient extends Thread  {

	private String _ip;
	private int _port;
	private int _id;
	
	public FCmsgClient (String ip, int port, int id) {
		_ip = ip; _port = port; _id = id;
	}

	public static TCPmsg get() {
		return TCPclient.get();
	}
	
	public static boolean sendFS(TCPmsg msg, boolean retry) {
		if (_ready) {
			do {
				if ( _client.send(msg))
					return true;
				if (retry) {
					FixC._sys_ready = false;
					do {
						try {
							Thread.sleep(2134);
						} catch (InterruptedException e) {
							return false;
						}
					} while (!FixC._sys_ready);
				}
			} while (retry);
		}
		return false;
	}

	public static boolean _ready = false;
	private static TCPclient _client = new TCPclient();
	
	public void run() {
		ByteBuffer buffer = ByteBuffer.allocateDirect(4096);
		buffer.order(ByteOrder.nativeOrder());
		while (true) {
			if (_client.startClient(_ip, _port, _id)) {
				_ready = true;
				Log.log("to",(_ip+":"+_port),"type",_id,"connected");
				while (_client.read(buffer))
					;
				FixC._sys_ready = false;
			}
			_ready = false;
			// retry later
			try {
				Thread.sleep(1357);
			} catch (InterruptedException e) {
				break;
			}
		}
	}
	
}
