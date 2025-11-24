package com.xcompany.ats;

// internal self command
public class SCmd {
	public int _cmd;
	public Order _order;
	
	public static SCmd create(int action, Order order) {
		SCmd cmd = new SCmd();
		cmd._order = order;	
		cmd._cmd = action;
		return cmd;
	}

}
