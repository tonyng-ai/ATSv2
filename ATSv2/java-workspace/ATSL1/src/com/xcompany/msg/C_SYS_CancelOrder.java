package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class C_SYS_CancelOrder  extends C_SYS_Order {

	public C_SYS_CancelOrder() {
		_msg = new TCPmsg(MessageCode.C_SYS_CancelOrder);
	}

}
