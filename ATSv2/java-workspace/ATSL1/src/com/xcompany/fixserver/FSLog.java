package com.xcompany.fixserver;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

public class FSLog {
	private static File logfile = new File("./FixServerLog.log");
	private static FileOutputStream _log;
	
	public static void set(String filename) {
		logfile = new File(filename);
	}
	public static boolean reset(boolean clear) {
		if (_log!=null) {
			try {
				_log.close();
			} catch (IOException e) {
			}
		}
		try {
			_log = new FileOutputStream(logfile,!clear);
		} catch (FileNotFoundException e) {
			return false;
		} 
		return true;
	}
	
	public static void log(String str) {
		try {
			_log.write(str.getBytes());
			_log.write('\n');
		} catch (IOException e) {
		}
	}
}
