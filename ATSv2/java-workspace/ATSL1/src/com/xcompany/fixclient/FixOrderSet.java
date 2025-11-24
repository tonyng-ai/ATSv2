package com.xcompany.fixclient;

import java.util.HashSet;

import com.xcompany.util.Queue;

public class FixOrderSet {

	private static HashSet<FixOrder> _Active = new HashSet<FixOrder>();
	private static Queue<FixOrder> _Idle = new Queue<FixOrder>(20);
	
	public static FixOrder rent() {
		FixOrder order = _Idle.pop();
		if (order == null) {
			order = new FixOrder();
		}
		_Active.add(order);
		return order;
	}
	
	public static void cash(FixOrder order) {
		order.reset();
		_Active.remove(order);
		_Idle.push(order);
	}
}
