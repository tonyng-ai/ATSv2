package com.xcompany.util;

public class TCPSmsg {

	public final Integer clientid;
	public final TCPmsg  tcpmsg;
	
	public TCPSmsg(Integer i, TCPmsg m) {
		clientid = i;
		tcpmsg = m;
	}
}
