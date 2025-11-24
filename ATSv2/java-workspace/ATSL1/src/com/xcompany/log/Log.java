package com.xcompany.log;

public class Log {

	public static void logException(Exception e, String ...msg) {
		LogClient.log(3);
		for (int i=0;i<msg.length;i++)
			LogClient.add(msg[i]);
		LogClient.add(e.toString());
		LogClient.send();
	}
	 
	public static void log(Object ...str) {
		if (str.length==0) return;
		LogClient.log(2);
		for (int i=0;i<str.length;i++)
			LogClient.add(str[i]);
		LogClient.send();
	}

	public static void logErr(Object ...str) {
		if (str.length==0) return;
		LogClient.log(3);
		for (int i=0;i<str.length;i++)
			LogClient.add(str[i]);
		LogClient.send();
	}

	public static void logNum(int num, Object ...str) {
		if (str.length==0) return;
		LogClient.log(2);
		for (int i=0;i<num;i++)
			LogClient.add(str[i]);
		LogClient.send();
	}

	public static void logNum(String msg, int num, Object ...str) {
		if (str.length==0) return;
		LogClient.log(2);
		LogClient.add(msg);
		for (int i=0;i<num;i++)
			LogClient.add(str[i]);
		LogClient.send();
	}

	public static void logNumErr(String msg, int num, Object ...str) {
		if (str.length==0) return;
		LogClient.log(3);
		LogClient.add(msg);
		for (int i=0;i<num;i++)
			LogClient.add(str[i]);
		LogClient.send();
	}

}
