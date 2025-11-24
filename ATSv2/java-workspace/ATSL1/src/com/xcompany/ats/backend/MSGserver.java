package com.xcompany.ats.backend;

import java.io.IOException;

import com.xcompany.ats.Config;
import com.xcompany.log.Log;
import com.xcompany.util.TCPServer;
import com.xcompany.util.TCPSmsg;
import com.xcompany.util.TCPmsg;

public class MSGserver extends Thread { 

	private static TCPServer _server = new TCPServer();
	private static boolean _ready = false;
	private static boolean go = true;

	public static TCPSmsg get() {
		return TCPServer.get();
	}
	
	public static boolean isFCready() {
		return _server.isClientReady(Config._FIX_C_TYPE_);
	}
	public static boolean sendFC(TCPmsg msg, boolean retry) {
		if (_ready && isFCready()) {
			do {
				if (!_server.send(Config._FIX_C_TYPE_, msg)) {
					try {
						Thread.sleep(1234);
					} catch (InterruptedException e) {
						break;
					}
				}
				else return true;
			} while (retry);
		}
		return false;
	}
	
	public static boolean isBackendReady() {
		return _server.isClientReady(Config._BACKEND_TYPE_);
	}
	public static boolean sendBackend(TCPmsg msg, boolean retry) {
		if (_ready && isBackendReady()) {
			do {
				if (!_server.send(Config._BACKEND_TYPE_, msg)) {
					try {
						Thread.sleep(1234);
					} catch (InterruptedException e) {
						break;
					}
				}
				else return true;
			} while (retry);
		}
		return false;
	}

	public static boolean isFSready() {
		return _server.isClientReady(Config._FIX_S_TYPE_);
	}
	public static boolean sendFS(TCPmsg msg, boolean retry) {
		if (_ready && isFSready()) {
			do {
				if (!_server.send(Config._FIX_S_TYPE_, msg)) {
					try {
						Thread.sleep(1234);
					} catch (InterruptedException e) {
						break;
					}
				}
				else return true;
			} while (retry);
		}
		return false;
	}

	public void run() {
		try {
			_ready = true;
			_server.startServer(Config._MSG_IP_, Config._MSG_PORT_);
		} catch (IOException e) {
			Log.logException(e, "Cannot start Message Server!!!");
			e.printStackTrace();
			_ready = false;
		}
	}
	
	public void quit() {
		_server.quit();
	}
}
