package com.xcompany.fixclient;

import java.util.HashSet;

import com.paritytrading.philadelphia.FIXMessage;
import com.xcompany.util.Queue;

public class FixMsgSet {
	private static HashSet<FIXMessage> _Active = new HashSet<FIXMessage>();
	private static Queue<FIXMessage> _Idle = new Queue<FIXMessage>(20);
	
	public static FIXMessage rent() {
		FIXMessage order = _Idle.pop();
		if (order == null) {
			order = new FIXMessage(FixC.MAXFILEDCOUNT,FixC.MACFILEDCAP);
		}
		_Active.add(order);
		return order;
	}
	
	public static void cash(FIXMessage order) {
		order.reset();
		_Active.remove(order);
		_Idle.push(order);
	}
}
