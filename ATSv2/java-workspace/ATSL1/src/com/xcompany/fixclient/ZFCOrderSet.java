package com.xcompany.fixclient;

import java.util.HashSet;

import com.xcompany.msg.Z_FixC_Order;
import com.xcompany.util.Queue;

public class ZFCOrderSet {

	private static HashSet<Z_FixC_Order> _Active = new HashSet<Z_FixC_Order>();
	private static Queue<Z_FixC_Order> _Idle = new Queue<Z_FixC_Order>(20);
	
	public static Z_FixC_Order rent() {
		Z_FixC_Order order = _Idle.pop();
		if (order == null) {
			order = new Z_FixC_Order();
		}
		_Active.add(order);
		return order;
	}
	
	public static void cash(Z_FixC_Order order) {
		order.reset();
		_Active.remove(order);
		_Idle.push(order);
	}
}
