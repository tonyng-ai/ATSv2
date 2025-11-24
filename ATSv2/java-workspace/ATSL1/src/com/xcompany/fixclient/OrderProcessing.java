package com.xcompany.fixclient;

import com.paritytrading.philadelphia.FIXMessage;
import com.xcompany.ats.Order;
import com.xcompany.log.Log;
import com.xcompany.msg.C_SYS_CancelOrder;
import com.xcompany.msg.C_SYS_NewOrder;
import com.xcompany.msg.C_SYS_ReplaceOrder;
import com.xcompany.msg.MessageCode;
import com.xcompany.msg.Z_FixC_Send;
import com.xcompany.util.TCPmsg;

public class OrderProcessing {
	
	public static void sendACK(int type, String tuid, String orderid) {
		Z_FixC_Send ack = new Z_FixC_Send();
		ack._fixcID = FixC._entity_id;
		ack._tuID = tuid;
		ack._orderID = orderid;
		ack._request_type = type;
		ack.code();
		FCmsgClient.sendFS(ack._msg,false);
	}

	public static void sendNewOrder(TCPmsg msg) {
		C_SYS_NewOrder nOrder = new C_SYS_NewOrder();
		nOrder._msg = msg;
		nOrder.decode();
		
		// check order existing or not
		String oID = Order.getID(nOrder._orderID, nOrder._underlyingType);
		String tuID = FixC._nvTuTable.get(oID);
		if (tuID!=null) {
			// order existing, error
			Log.logErr("order",oID,"already existing. new order dropped.");
			return;
		}
		
		Log.logNum("New order from ATS",7
				,nOrder._tuID,nOrder._quantity,nOrder._price,nOrder._auxprice,nOrder._buysell,nOrder._orderType,nOrder._exchangeName);
		FixOrder fOrder = FixOrderSet.rent();
		fOrder._tuID = nOrder._tuID;
		fOrder._orderID = nOrder._orderID;
		fOrder._underlyingType = nOrder._underlyingType;
		
		fOrder._Direction =	nOrder._direction;
		fOrder._futureYear 	=	nOrder._futureYear;
		fOrder._futureMonth 	=	nOrder._futureMonth;
		
		fOrder._quantity	=	nOrder._quantity;
		fOrder._price 	=	nOrder._price;
		fOrder._auxprice 	=	nOrder._auxprice;
		
		fOrder._currency 	=	nOrder._currency;
		fOrder._buysell 	=	nOrder._buysell;
		fOrder._orderType 	=	nOrder._orderType;
		fOrder._exchangeName 	=	nOrder._exchangeName;
		
		fOrder._futureDay 	=	nOrder._futureDay;
		fOrder._expireDT 	=	nOrder._expireDT;
		fOrder. _symbol	=	nOrder._symbol;
		fOrder._quantity_rate 	=	nOrder._quantity_rate;
		fOrder._basetime 	=	nOrder._basetime;
		
		fOrder._lastClientID = FixC._provider.createTag11(nOrder._sysID,null);
		
		FixC._nvOIdTable.put(fOrder._lastClientID, fOrder.getID());
		FixC._nvOIdTable.put(fOrder.getID(),fOrder._lastClientID);
		FixC._nvTuTable.put(fOrder.getID(),fOrder._tuID);
		
		Message fixmsg = null;
		// create new order fix message
		FIXMessage fmsg = FixMsgSet.rent();
		if (FixC._provider.convertNewOrder(fmsg, fOrder, nOrder.extras, FixC._FixVersion)) {
			// convert successfully
			fixmsg = Message.get(fmsg);
			FixMsgSet.cash(fmsg);
		}
		else {
			// error
			FixMsgSet.cash(fmsg);
		}
		FixOrderSet.cash(fOrder);
		
		while (true) {
			try {
				if (FixC._status==MessageCode.FixClient_Login) {
					FixC._session.send(fixmsg);
					break;
				}
			} catch (Exception e) {
				Log.logErr("Send: Connect to FIX server lost! (Write error)");
			}
			try {
				Thread.sleep(345);
			} catch (InterruptedException e) {
				break;
			}
		}
		// send send confirmation to system
		sendACK(MessageCode.New_Order_Send, tuID, oID);
		
	}
	public static void sendReplaceOrder(TCPmsg msg) {
		C_SYS_ReplaceOrder nOrder = new C_SYS_ReplaceOrder();
		nOrder._msg = msg;
		nOrder.decode();
		
		// check order existing or not
		String oID = Order.getID(nOrder._orderID, nOrder._underlyingType);
		String tuID = FixC._nvTuTable.get(oID);
		if (tuID==null) {
			// order existing, error
			Log.logErr("order",oID,"not existing. replace order dropped.");
			return;
		}
		
		Log.logNum("Change order from ATS",7
				,nOrder._tuID,nOrder._quantity,nOrder._price,nOrder._auxprice,nOrder._buysell,nOrder._orderType,nOrder._exchangeName);
		FixOrder fOrder = FixOrderSet.rent();
		fOrder._tuID = nOrder._tuID;
		fOrder._orderID = nOrder._orderID;
		fOrder._underlyingType = nOrder._underlyingType;
		
		fOrder._Direction =	nOrder._direction;
		fOrder._futureYear 	=	nOrder._futureYear;
		fOrder._futureMonth 	=	nOrder._futureMonth;
		
		fOrder._quantity	=	nOrder._quantity;
		fOrder._price 	=	nOrder._price;
		fOrder._auxprice 	=	nOrder._auxprice;
		
		fOrder._currency 	=	nOrder._currency;
		fOrder._buysell 	=	nOrder._buysell;
		fOrder._orderType 	=	nOrder._orderType;
		fOrder._exchangeName 	=	nOrder._exchangeName;
		
		fOrder._futureDay 	=	nOrder._futureDay;
		fOrder._expireDT 	=	nOrder._expireDT;
		fOrder. _symbol	=	nOrder._symbol;
		fOrder._quantity_rate 	=	nOrder._quantity_rate;
		fOrder._basetime 	=	nOrder._basetime;
		
		fOrder._origClientID = FixC._nvOIdTable.get(fOrder.getID());
		fOrder._lastClientID = FixC._provider.createTag11(nOrder._sysID,fOrder._origClientID);
		
		FixC._nvOIdTable.put(fOrder._lastClientID, fOrder.getID());
		FixC._nvOIdTable.put(fOrder.getID(),fOrder._lastClientID);
		
		fOrder._serverOrderID = FixC._nvBOIdTable_.get(fOrder._lastClientID);
		
		Message fixmsg = null;
		// create new order fix message
		FIXMessage fmsg = FixMsgSet.rent();
		if (FixC._provider.convertChangeOrder(fmsg, fOrder, nOrder.extras, FixC._FixVersion)) {
			// convert successfully
			fixmsg = Message.get(fmsg);
			FixMsgSet.cash(fmsg);
		}
		else {
			// error
			FixMsgSet.cash(fmsg);
		}
		FixOrderSet.cash(fOrder);
		
		while (true) {
			try {
				if (FixC._status==MessageCode.FixClient_Login) {
					FixC._session.send(fixmsg);
					break;
				}
			} catch (Exception e) {
				Log.logErr("Send: Connect to FIX server lost! (Write error)");
			}
			try {
				Thread.sleep(345);
			} catch (InterruptedException e) {
				break;
			}
		}
		
		// send send confirmation to system
		sendACK(MessageCode.Change_Order_Send, tuID, oID);
		
	}
	public static void sendCancelOrder(TCPmsg msg) {
		C_SYS_CancelOrder nOrder = new C_SYS_CancelOrder();
		nOrder._msg = msg;
		nOrder.decode();
		
		// check order existing or not
		String oID = Order.getID(nOrder._orderID, nOrder._underlyingType);
		String tuID = FixC._nvTuTable.get(oID);
		if (tuID==null) {
			// order existing, error
			Log.logErr("order",oID,"not existing. cancel order dropped.");
			return;
		}
		
		Log.logNum("Cancel order from ATS",7
				,nOrder._tuID,nOrder._quantity,nOrder._price,nOrder._auxprice,nOrder._buysell,nOrder._orderType,nOrder._exchangeName);
		FixOrder fOrder = FixOrderSet.rent();
		fOrder._tuID = nOrder._tuID;
		fOrder._orderID = nOrder._orderID;
		fOrder._underlyingType = nOrder._underlyingType;
		
		fOrder._Direction =	nOrder._direction;
		fOrder._futureYear 	=	nOrder._futureYear;
		fOrder._futureMonth 	=	nOrder._futureMonth;
		
		fOrder._quantity	=	nOrder._quantity;
		fOrder._price 	=	nOrder._price;
		fOrder._auxprice 	=	nOrder._auxprice;
		
		fOrder._currency 	=	nOrder._currency;
		fOrder._buysell 	=	nOrder._buysell;
		fOrder._orderType 	=	nOrder._orderType;
		fOrder._exchangeName 	=	nOrder._exchangeName;
		
		fOrder._futureDay 	=	nOrder._futureDay;
		fOrder._expireDT 	=	nOrder._expireDT;
		fOrder. _symbol	=	nOrder._symbol;
		fOrder._quantity_rate 	=	nOrder._quantity_rate;
		fOrder._basetime 	=	nOrder._basetime;
				
		fOrder._origClientID = FixC._nvOIdTable.get(fOrder.getID());
		fOrder._lastClientID = FixC._provider.createTag11(nOrder._sysID,fOrder._origClientID);
		
		FixC._nvOIdTable.put(fOrder._lastClientID, fOrder.getID());
		FixC._nvOIdTable.put(fOrder.getID(),fOrder._lastClientID);
		
		fOrder._serverOrderID = FixC._nvBOIdTable_.get(fOrder._lastClientID);
		
		Message fixmsg = null;
		// create new order fix message
		FIXMessage fmsg = FixMsgSet.rent();
		if (FixC._provider.convertCancelOrder(fmsg, fOrder, nOrder.extras, FixC._FixVersion)) {
			// convert successfully
			fixmsg = Message.get(fmsg);
			FixMsgSet.cash(fmsg);
		}
		else {
			// error
			FixMsgSet.cash(fmsg);
		}
		FixOrderSet.cash(fOrder);
		
		while (true) {
			try {
				if (FixC._status==MessageCode.FixClient_Login) {
					FixC._session.send(fixmsg);
					break;
				}
			} catch (Exception e) {
				Log.logErr("Send: Connect to FIX server lost! (Write error)");
			}
			try {
				Thread.sleep(345);
			} catch (InterruptedException e) {
				break;
			}
		}
		
		// send send confirmation to system
		sendACK(MessageCode.Cancel_Order_Send, tuID, oID);
		
	}
}
