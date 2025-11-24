package com.xcompany.ats;

public class Config {
	public static int _SysID_;
	
	public static String _DataDir_ = "./";
	
	public static int _MaxUnitSize_ = 500;
	
	public static int _ThreadNum_ = 8;
	
	public static String _MSG_IP_ = "localhost";
	public static int _MSG_PORT_ = 19713;		// TCP
	
	public static int _BACKEND_TYPE_ = 1;
	public static int _FIX_C_TYPE_ = 2;
	public static int _FIX_S_TYPE_ = 3;
	
	// log system
	public static int _MaxLogMsgSize_ = 2000;
	public static int _MaxConcurrentLog_ = 64;
	public static int _LogPort_ = 19713;		// UDP
	public static String _LogIP_ = "localhost";
	
}
