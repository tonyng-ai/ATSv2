package com.xcompany.ats;

import java.util.HashSet;

import com.xcompany.util.Clock;
import com.xcompany.util.Queue;

public class OrderSet {
	private static HashSet<Order> _Active = new HashSet<Order>();
	private static Queue<Order> _Idle = new Queue<Order>(2000);
	
	public static Order rent() {
		Order order = _Idle.pop();
		if (order == null) {
			order = new Order();
		}
		else if (order.__notReady>Clock.getTime()) {
			_Idle.push(order);
			order = new Order();
		}
		else
			order.__notReady = 0;
		
		_Active.add(order);
		return order;
	}
	
	public static void cash(Order order) {
		order.reset();
		_Active.remove(order);
		_Idle.push(order);
	}
	
}
