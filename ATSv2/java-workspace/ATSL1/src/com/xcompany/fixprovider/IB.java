package com.xcompany.fixprovider;

import java.util.Hashtable;
import java.util.concurrent.ConcurrentHashMap;

import com.paritytrading.philadelphia.FIXMessage;
import com.paritytrading.philadelphia.FIXValue;
import com.xcompany.fixclient.FixOrder;
import com.xcompany.msg.MessageCode;
import com.xcompany.util.Clock;

public class IB extends Provider {
	
	private long _ClOrdIDBase = -1;
	private Hashtable<Integer,String> _tag167map = new Hashtable<Integer,String>();
	
	public IB() {
		_useMS = true;
		_tag167map.put(MessageCode.STK, "CS");
		_tag167map.put(MessageCode.FUT, "FUT");
		_tag167map.put(MessageCode.FX, "CASH");
	}

	public boolean convertNewOrder(FIXMessage msg,FixOrder fOrder, Hashtable<String, String> ht, int version) {
		if (convertNewOrderBase(msg, fOrder, version)) {
			// proccess customized tags
			fOrder._fix_acc = ht.get("1");
			System.out.println("=============================="+ht.toString());
			// TODO customization
			//msg.addField(8190).setString(ht.get("8190"));

			if (fOrder._fix_acc!=null) msg.addField(1).setString(fOrder._fix_acc);
			msg.addField(21).setChar('2');
			msg.addField(204).setInt(0);
			msg.addField(167).setString(_tag167map.get(fOrder._underlyingType));
			msg.addField(440).setString(fOrder._fix_acc);
		}
		else {
			return false;
		}
		return true;
	}

	public boolean convertChangeOrder(FIXMessage msg,FixOrder fOrder, Hashtable<String, String> ht, int version) {
		if (convertChangeOrderBase(msg, fOrder, version)) {
			// proccess customized tags
			fOrder._fix_acc = ht.get("1");
			// TODO customization
			
			if (fOrder._fix_acc!=null) msg.addField(1).setString(fOrder._fix_acc);
			msg.addField(21).setChar('2');
			msg.addField(204).setInt(0);
			msg.addField(167).setString(_tag167map.get(fOrder._underlyingType));;
			msg.addField(440).setString(fOrder._fix_acc);
		}
		else {
			return false;
		}
		return true;
	}

	public boolean convertCancelOrder(FIXMessage msg,FixOrder fOrder, Hashtable<String, String> ht, int version) {
		if (convertCancelOrderBase(msg, fOrder, version)) {
			// proccess customized tags
			fOrder._fix_acc = ht.get("1");
			// TODO customization

			msg.addField(204).setInt(0);
			msg.addField(167).setString(_tag167map.get(fOrder._underlyingType));;

			if (fOrder._buysell== MessageCode.BUY || fOrder._buysell == MessageCode.SELL) {
	        	 msg.addField(54).setChar('1');
	        }
	        else {
	        	 msg.addField(54).setChar('2');
	        }
	        if (fOrder._symbol!=null)msg.addField(55).setString(fOrder._symbol);
	        if (fOrder._currency!=null)msg.addField(15).setString(fOrder._currency);
		}
		else {
			return false;
		}
		return true;
	}

	public void  convertToOrder(FixOrder fOrder, int version, FIXMessage fmsg) {
		FIXValue tag;
		super.convertToOrder(fOrder, version, fmsg);
		
		tag = fmsg.valueOf(52);
		if (tag!=null) fOrder.extras.put(""+52, tag.asString() );
		tag = fmsg.valueOf(60);
		if (tag!=null) fOrder.extras.put(""+60, tag.asString() );

		// handle customized tags  TODO

		return;
	}

    private ConcurrentHashMap<String, Integer> ClordIDHistory = new ConcurrentHashMap<String, Integer>();
	@Override
	public String createTag11(int sysid, String oldid) {
		long base = Clock.getTime();
        int hc = (int)(base%1000000);
        long day = (base/1000 - 1288300000)/86400;      // day
        _ClOrdIDBase = (day%2000)*1000000;
        _ClOrdIDBase += hc;
        String tail = ".0";
        if (oldid!=null && oldid.trim().length()>0) {
            try {
                int k = oldid.indexOf('.')+1;
                String oid = oldid.substring(0,k);
                Integer oldTail = ClordIDHistory.get(oid);
            	int it = Integer.parseInt(oldid.substring(k));
                if (oldTail==null || oldTail<it) {
                	ClordIDHistory.put(oid, (it+1));
                	return oid+(it+1);
                }
            	ClordIDHistory.put(oid, (oldTail+1));
            	return oid+(oldTail+1);
            } catch (NumberFormatException e) {
                return _ClOrdIDBase+tail;
            }
        }
        else  return _ClOrdIDBase+tail;
	}

	@Override
	public void addExtraPara(Hashtable<String, String> ht, Hashtable<String, String> source) {
		for (String key : source.keySet()) {
			ht.put(key,source.get(key));
		}
		
	}
}
