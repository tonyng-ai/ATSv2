package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class C_BE_FixSession {

	public C_BE_FixSession() {
		_msg = new TCPmsg(MessageCode.C_BE_FixSession);
	}

	public TCPmsg _msg;
	
	public void code() {
		_msg.clear();
		_msg.add(_beID);
		_msg.add(_sessionID);
		_msg.add(_sessionName);
		_msg.add(_providerclass);
		_msg.add(_serverIP);
		_msg.add(_serverPort);
		_msg.add(_BeginString);
		_msg.add(_SenderCompID);
		_msg.add(_TargetCompID);
		_msg.add(_LoginName);
		_msg.add(_LoginPWD);
		_msg.add(_UseGMTStartEnd);
		_msg.add(_StartDay);
		_msg.add(_EndDay);
		_msg.add(_StartTime);
		_msg.add(_EndTime);
		_msg.add(_UseMS);
		_msg.add(_AlwaysReset);
		_msg.add(_HeartBeat);
	}
	
	public void decode() {
		_beID=   (Integer)_msg._items_[0];
		_sessionID =   (Integer)_msg._items_[1];
		_sessionName =   (String)_msg._items_[2];
		_providerclass =   (String)_msg._items_[3];
		_serverIP =   (String)_msg._items_[4];
		_serverPort =   (Integer)_msg._items_[5];
		_BeginString =   (String)_msg._items_[6];
		_SenderCompID =   (String)_msg._items_[7];
		_TargetCompID =   (String)_msg._items_[8];
		_LoginName	 =   (String)_msg._items_[9];
		_LoginPWD =   (String)_msg._items_[10];
		_UseGMTStartEnd =   (Boolean)_msg._items_[11];
		_StartDay =   (String)_msg._items_[12];
		if (_StartDay.length()==0) _StartDay = null;
		_EndDay =   (String)_msg._items_[13];
		if (_EndDay.length()==0) _EndDay = null;
		_StartTime =   (String)_msg._items_[14];
		_EndTime =   (String)_msg._items_[15];
		_UseMS =   (Boolean)_msg._items_[16];
		_AlwaysReset =   (Boolean)_msg._items_[17];
		_HeartBeat=   (Integer)_msg._items_[18];
	}
	
	public int _beID = 0;
	public  int 	_sessionID;
	public  String 	_sessionName;
	public  String _providerclass = null;

	public  String	_serverIP;
	public  int		_serverPort;
	
    public  String _BeginString;
    public  String _SenderCompID ;
    public  String _TargetCompID;
    public  String _LoginName = null;
    public  String _LoginPWD = null;

    public  boolean _UseGMTStartEnd = false;
    public  String _StartDay = null;
    public  String _EndDay = null;
    public  String _StartTime="03:00:00";
    public  String _EndTime = "02:57:00";

    public  boolean _UseMS = true;
    public  boolean _AlwaysReset = false;
    public  int 	_HeartBeat;
}
