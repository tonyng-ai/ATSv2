package com.xcompany.fixprovider;

import java.util.Hashtable;

import com.paritytrading.philadelphia.FIXMessage;
import com.xcompany.fixclient.FixOrder;

public interface ProviderI {
	
	public String createTag11(int sysid, String extra);
	
	public void addExtraPara(Hashtable<String,String> ht, Hashtable<String,String> source);
	
	public boolean convertNewOrder(FIXMessage msg, 
			FixOrder fOrder, Hashtable<String,String> ht, int version);
	public boolean convertChangeOrder(FIXMessage msg, 
			FixOrder fOrder, Hashtable<String,String> ht, int version);
	public boolean convertCancelOrder(FIXMessage msg, 
			FixOrder fOrder, Hashtable<String,String> ht, int version);
	
	public boolean isExecCancel(int version, String tag20, String tag150);
	public boolean isExecCorrect(int version, String tag20, String tag150);
	public boolean isExecNot(int version, String tag20, String tag150);
	public boolean isPossibleDup(int version, String  tag43);
	public boolean isPossibleResend(int version, String  tag97);
	
	public void convertToOrder(FixOrder fOrder, int version, FIXMessage fmsg);
	
	
}
