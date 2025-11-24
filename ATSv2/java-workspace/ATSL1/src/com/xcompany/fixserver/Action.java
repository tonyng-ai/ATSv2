package com.xcompany.fixserver;

public class Action {

	// action code number. zero means no action.
	public int action = 0;
	// time to next action in ms
	public int count = 1;
	
	public String reason = null;
	
	// execid for the action (tag 17)
	public String execid = null;
	
	// quantity and price for the action
	public double quantity = 0;
	public double price = 0;
	
	// return tags for the action
	public char tag150;
	public String tag41;
		
	
}
