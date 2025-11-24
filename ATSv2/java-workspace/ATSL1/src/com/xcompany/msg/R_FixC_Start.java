package com.xcompany.msg;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import com.paritytrading.philadelphia.FIXVersion;
import com.xcompany.util.Clock;
import com.xcompany.util.TCPmsg;

//report to FIX part providing for session info
public class R_FixC_Start {

	public R_FixC_Start() {
		_msg = new TCPmsg(MessageCode.R_FixC_Start);
	}

	public TCPmsg _msg;
	
	public void code() {
		_msg.clear();
		_msg.add(_providerclass==null?"":_providerclass);
		_msg.add(_serverIP==null?"":_serverIP);
		_msg.add(_serverPort);
		_msg.add(_BeginString==null?"":_BeginString);
		_msg.add(_SenderCompID==null?"":_SenderCompID);
		_msg.add(_TargetCompID==null?"":_TargetCompID);
		_msg.add(_LoginName==null?"":_LoginName);
		_msg.add(_LoginPWD==null?"":_LoginPWD);
		_msg.add(_UseGMTStartEnd);
		_msg.add(_StartDay==null?"":_StartDay);
		_msg.add(_EndDay==null?"":_EndDay);
		_msg.add(_StartTime==null?"":_StartTime);
		_msg.add(_EndTime==null?"":_EndTime);
		_msg.add(_UseMS);
		_msg.add(_AlwaysReset);
		_msg.add(_DaySession);
		_msg.add(_WeekSession);
		_msg.add(_HeartBeat);
	}
	
	public void decode() throws Exception  {
		// decode form tcp msg
		_providerclass= (String)_msg._items_[0];
		_serverIP=      (String)_msg._items_[1];
		_serverPort=   (Integer)_msg._items_[2];
		_BeginString=   (String)_msg._items_[3];
		_SenderCompID=  (String)_msg._items_[4];
		_TargetCompID=  (String)_msg._items_[5];
		_LoginName=     (String)_msg._items_[6];
		_LoginPWD=      (String)_msg._items_[7];
		_UseGMTStartEnd= (Boolean)_msg._items_[8];
		_StartDay=      (String)_msg._items_[9];
		_EndDay=        (String)_msg._items_[10];
		_StartTime=     (String)_msg._items_[11];
		_EndTime=       (String)_msg._items_[12];
		_UseMS=        (Boolean)_msg._items_[13];
		_AlwaysReset=  (Boolean)_msg._items_[14];
		_DaySession=   (Boolean)_msg._items_[15];
		_WeekSession=  (Boolean)_msg._items_[16];
		_HeartBeat=    (Integer)_msg._items_[17];
		
		// set 
		if (_StartDay!=null) {
			_StartDay = formatweekday(_StartDay);
		}
		if (_EndDay!=null) {
			_EndDay = formatweekday(_EndDay);
		}
		_DaySession = _StartDay==null || _EndDay==null;
		_WeekSession = _StartDay!=null && _EndDay!=null;
		long ct = Clock.getTime();
		if (_DaySession) {
			_StartDT = sdfday.parse(sdfymd.format(new Date())+_StartTime).getTime();
			_EndDT = sdfday.parse(sdfymd.format(new Date())+_EndTime).getTime();
			if (_UseGMTStartEnd) {
				Calendar c=Calendar.getInstance();
				long zoff=(c.get(Calendar.ZONE_OFFSET) +c.get(Calendar.DST_OFFSET));
				_StartDT += zoff;
				_EndDT += zoff;
			}
			if (_EndDT<_StartDT) 
				_EndDT += 24*3600*1000;
			if (_EndDT-ct>24*3600*1000) {
				_EndDT -= 24*3600*1000;
				_StartDT-= 24*3600*1000;
			}
		}
		if (_WeekSession) {
			_StartDT = sdfweek.parse(_StartDay+sdfyw.format(new Date())+_StartTime).getTime();
			_EndDT = sdfweek.parse(_EndDay+sdfyw.format(new Date())+_EndTime).getTime();
			if (_UseGMTStartEnd) {				
				Calendar c=Calendar.getInstance();
				long zoff=(c.get(Calendar.ZONE_OFFSET) +c.get(Calendar.DST_OFFSET));
				_StartDT += zoff;
				_EndDT += zoff;
			}
			if (_EndDT<_StartDT) 
				_EndDT += 24*3600*1000*7;
			if (_EndDT-ct>24*3600*1000*7) {
				_EndDT -= 24*3600*1000*7;
				_StartDT-= 24*3600*1000*7;
			}
		}
		
	}
	
	public  String _providerclass = null;
	
	public  String	_serverIP = "localhost";
	public  int		_serverPort = 55666;
	
	// TODO default test setting here
    public  String _BeginString = FIXVersion.FIX_4_2.getBeginString();
    public  String _SenderCompID  = "gfgroup";
    public  String _TargetCompID = "IB";
    public  String _LoginName = null;
    public  String _LoginPWD = null;

    public  boolean _UseGMTStartEnd = false;
    public  String _StartDay = null;
    public  String _EndDay = null;
    public  String _StartTime="03:00:00";
    public  String _EndTime = "02:57:00";

    public  boolean _UseMS = true;
    public  boolean _AlwaysReset = false;
    public  boolean _DaySession = false;
    public  boolean _WeekSession = false;
    public  int 	_HeartBeat = 30;
    
    public long _StartDT;
    public long _EndDT;
    
    private SimpleDateFormat sdfymd = new SimpleDateFormat("yyyyMMdd");
    private SimpleDateFormat sdfyw = new SimpleDateFormat("yyyyww");
    private SimpleDateFormat sdfday = new SimpleDateFormat("yyyyMMddHH:mm:ss");
    private SimpleDateFormat sdfweek = new SimpleDateFormat("EEEyyyywwHH:mm:ss");
    private SimpleDateFormat sdfgmt = new SimpleDateFormat("EEEyyyyMMddHH:mm:ss z");
    
    private String formatweekday(String day) {
    	if (day.toLowerCase().indexOf("mon")!=-1) return "Mon";
    	if (day.toLowerCase().indexOf("tue")!=-1) return "Tue";
    	if (day.toLowerCase().indexOf("wed")!=-1) return "Wed";
    	if (day.toLowerCase().indexOf("thu")!=-1) return "Thu";
    	if (day.toLowerCase().indexOf("fri")!=-1) return "Fri";
    	if (day.toLowerCase().indexOf("sat")!=-1) return "Sat";
    	if (day.toLowerCase().indexOf("sun")!=-1) return "Sun";
    	return null;
    }
}
