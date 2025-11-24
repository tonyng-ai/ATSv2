package com.xcompany.fixserver;


import java.io.IOException;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import com.paritytrading.philadelphia.FIXConnection;
import com.paritytrading.philadelphia.FIXMessage;
import com.paritytrading.philadelphia.FIXVersion;

class TestAcceptor extends Thread {

    public FIXConnection connection;
    public boolean sessionReady;
	ConcurrentHashMap<String,FOrder> _activeOrder11 = new ConcurrentHashMap<String,FOrder>(100);
	ConcurrentHashMap<String,FOrder> _activeOrder37 = new ConcurrentHashMap<String,FOrder>(100);
	ConcurrentHashMap<FOrder,FOrder> _activeOrder = new ConcurrentHashMap<FOrder,FOrder>(100);

	private Fix42 fix42;
	private Fix50 fix50;
	private Random random = new Random();
	
	private boolean autoReplace = true;
	private boolean autoCancel = true;
	private boolean autoAck = true;
	private boolean autoFill = false;
	
	public FOrder search(String tag37, String tag11) {
		return tag37==null?_activeOrder11.get(tag11):_activeOrder37.get(tag37);
	}
	
	public void addNewOrder(FOrder order) {
		_activeOrder37.put(order._tag37, order);
		_activeOrder11.put(order._tag11, order);
		_activeOrder.put(order, order);
	}
	
	public void updateOrder(FOrder order) {
		_activeOrder37.put(order._tag37, order);
		_activeOrder11.put(order._tag11, order);
	}
	
	public void message(FIXMessage message) throws IOException {
		if (connection==null) return;
		
		synchronized (connection) {
			FIXMessage result;
			if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
				result = fix42.message42(message, this);
			} else {
				result = fix50.message50(message, this);

			}
			if (result!=null) {
		        connection.update(result);
		        connection.send(result);
			}
		}
	}
	
	
	public void init(FIXConnection connection) {
		this.connection = connection;
		fix42 = new Fix42();
		fix50 = new Fix50();
		
		fix42.init(connection);
		fix50.init(connection);
		
        nextOrderId = Math.abs(random.nextInt());
        nextExecId  = Math.abs(random.nextInt());

	}
	

    protected long nextOrderId;
    protected long nextExecId;

    private void process(FOrder order) throws IOException {
		FIXMessage result=null;
		synchronized (connection) {
			switch (order._act.action) {
			case 1:		// cancel order
				// if order already cancelled
				if (order._status=='4') {
					FSLog.log(order._tag11+" Order already canceled... "+order._status);
				}
				else {
					order._status='4';
					result = fix42.report42(this, order._act.tag150,  order) ;
					FSLog.log(order._tag11+" Order canceled... "+order._status);
					order.done = true;
				}
				order._expireTime = order._expireTime*2;
				order._act.action = 0;	// no next action
				order._act.count = 99000;
				break;
			case 2:		// pending new
				if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
						result = fix42.report42(this, order._act.tag150,  order) ;
				} else {
						result = fix50.report50(this, order._act.tag150,  order) ;
				}
				// market data sim proc
				if (order._ordertype =='2' || order._ordertype =='3') {
					if (order._side == '1') {	// buy
						// send ask
						String data = "market ask "+order._symbol+" "+
								(order._ordertype =='2'?order._price:order._auxprice)+" "+order._quantity;
						FixS.sendMarketData(data);
					}
					if (order._side == '2') {	// sell
						// send bid
						String data = "market bid "+order._symbol+" "+
								(order._ordertype =='2'?order._price:order._auxprice)+" "+order._quantity;
						FixS.sendMarketData(data);
					}
				}
				
				if (autoAck) {
					order._act.tag150 = 'A';
					order._act.count = random.nextInt(13) + 1;
					order._act.action = 5; // pending
				}
				else {
					// check auto fill
					if (autoFill && (order._ordertype =='2' || order._ordertype =='3')) {
						if (order._side == '1' || order._side == '2') {	// buy or sell
							execOrder(order, true, order._quantity-order._cumquantity, order._ordertype =='2'?order._price:order._auxprice);
						}	
						else {
							order._act.action = 0;	// no next action
							order._act.count = 99000;
						}
					}
					else {
						order._act.action = 0;	// no next action
						order._act.count = 99000;
					}
				}
				break;
			case 3:		// pending cancel
				if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
					result = fix42.report42(this, order._act.tag150,  order) ;
				} else {
					result = fix50.report50(this, order._act.tag150,  order) ;
				}
				if (autoCancel) {
					order._act.action = 1; // 
					order._act.tag150 = '4';
					order._act.count = random.nextInt(13) + 1;
				}
				else {
					order._act.action = 0;	// no next action
					order._act.count = 99000;
				}
				break;
			case 4:		// pending replace
				if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
					result = fix42.report42(this, order._act.tag150,  order) ;
				} else {
					result = fix50.report50(this, order._act.tag150,  order) ;
				}
				if (autoReplace) {
					order._act.action = 6; // replaced
					order._act.tag150 = '5';
					order._act.count = random.nextInt(13)+1;
				}
				else {
					order._act.action = 0;	// no next action
					order._act.count = 99000;
				}
				break;
			case 5:		// pending 
			case 6:		// replaced 
				if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
					result = fix42.report42(this, order._act.tag150,  order) ;
				} else {
					result = fix50.report50(this, order._act.tag150,  order) ;
				}
				order._act.action = 0;	// no next action
				order._act.count = 99000;
				break;
			}
			if (result!=null) {
		        connection.update(result);
		        connection.send(result);
		        FSLog.log("SEND: "+result.toString());
		        order.outMsg.add(result);
			}

		}  	
    }
    
    public void requireResend(long begin, long end)  throws IOException {
		FIXMessage result=null;
		synchronized (connection) {
			if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
				result = fix42.requireResend(this, begin, end);
			} else {
				//result = fix50.requireResend(this, begin, end);
			}
		}  	
		if (result!=null) {
			result.addField(34);
			result.addField(52);
	        connection.update(result);
	        connection.send(result);
	        FSLog.log("SEND: "+result.toString());
		}
    }

    	
    private void execOrder(FOrder order, boolean full, double size, double price)  throws IOException {
		FIXMessage result=null;
		synchronized (connection) {
			order._status = full?'2':'1';
			order._avgprice = ((order._avgprice*order._cumquantity)+(size*price))/(order._cumquantity+size);
			order._lastPx = price;
			order._lastqty = size;
			order._cumquantity += size;
			if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
				result = fix42.doExce(this, order, full);
				order._act.action = 0;	// no next action
				order._act.count = 99000;
			} else {
				result = fix50.doExce(this, order, full);
				order._act.action = 0;	// no next action
				order._act.count = 99000;
			}
		}  	
		if (result!=null) {
	        connection.update(result);
	        connection.send(result);
	        FSLog.log("SEND: "+result.toString());
	        order.outMsg.add(result);
		}
    }
    
    public void printAllOrder() {
    	System.out.println("=========================================================");
    	for (FOrder order : _activeOrder37.values()) {
    		System.out.println(">\t37="+order._tag37+" 11="+order._tag11+" 39="+order._status);
    		for (int i=0;i<order.inMsg.size();i++) {
    			System.out.println(">  ==> "+order.inMsg.get(i).toString());
    		}
    		for (int i=0;i<order.outMsg.size();i++) {
    			System.out.println(">  <== "+order.outMsg.get(i).toString());
    		}
    	}
       	System.out.println("=========================================================");
   }
    
    public void setOrderStatus(String tag37, char status, boolean end) {
    	FOrder order = _activeOrder37.get(tag37);
    	if (order!=null) {
    		order._status = status;
    		if (end) {
    			order.done = true;
				order._act.action = 0;	// no next action
				order._act.count = 99000;
    		}
    	}
    }

    public void cancelAOrder(String tag37)  throws IOException {
    	FOrder order = _activeOrder37.get(tag37);
    	if (order!=null) {
    		FIXMessage result=null;
    		synchronized (connection) {
	    		order._act.tag150 = '6';
	    		if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
	    			result = fix42.report42(this, order._act.tag150,  order) ;
	    		}
	    		else {
	    			result = fix50.report50(this, order._act.tag150,  order) ;
	    		}
				order._act.action = 1; // replaced
				order._act.count = random.nextInt(13)+1;
    		}
			if (result!=null) {
		        connection.update(result);
		        connection.send(result);
		        FSLog.log("SEND: "+result.toString());
		        order.outMsg.add(result);
			}
    	}
    	
    }
    public void cancelExec(String tag37) {
    	
    }
    public void correctExec() {
    	
    }
    public void doReject(long refseqnum, int reason, String text, String refmsgtype, int refmsgtag)  throws IOException {
		FIXMessage result=null;
		synchronized (connection) {
			if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
				result = fix42.rejectmsg(this, refseqnum,reason,text,refmsgtype,refmsgtag) ;
			}
			else {
				result = fix50.rejectmsg(this, refseqnum,reason,text,refmsgtype,refmsgtag) ;
			}
		}
		if (result!=null) {
	        connection.update(result);
	        connection.send(result);
	        FSLog.log("SEND: "+result.toString());
		}
   	
    }
    public void cancelReject(String tag37, String text58, boolean isCancel)  throws IOException {
    	FOrder order = _activeOrder37.get(tag37);
    	if (order!=null) {
    		FIXMessage result=null;
    		synchronized (connection) {
    			if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
    				result = fix42.cancelmodifyreject(this, order, text58, isCancel) ;
    			}
    			else {
    				result = fix50.cancelmodifyreject(this, order, text58, isCancel) ;
    			}
    		}
			if (result!=null) {
		        connection.update(result);
		        connection.send(result);
		        FSLog.log("SEND: "+result.toString());
		        order.outMsg.add(result);
			}
    	}
   	
    }
    public void ackOrder(String tag11)  throws IOException {
    	FOrder order = _activeOrder11.get(tag11);
    	if (order!=null) {
    		FIXMessage result=null;
    		synchronized (connection) {
	    		order._act.tag150 = '0';
	    		if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
	    			result = fix42.report42(this, order._act.tag150,  order) ;
	    		}
	    		else {
	    			result = fix50.report50(this, order._act.tag150,  order) ;
	    		}
				order._act.tag150 = '5';
				order._act.count = random.nextInt(13)+1;
    		}
			if (result!=null) {
		        connection.update(result);
		        connection.send(result);
		        FSLog.log("SEND: "+result.toString());
		        order.outMsg.add(result);
			}
    	}
    }
    public void confirmReplace(String tag37)  throws IOException {
    	FOrder order = _activeOrder37.get(tag37);
    	if (order!=null) {
    		FIXMessage result=null;
    		synchronized (connection) {
	    		order._act.tag150 = 'E';
	    		if (Session._BeginString.equals(FIXVersion.FIX_4_2.getBeginString())) {
	    			result = fix42.report42(this, order._act.tag150,  order) ;
	    		}
	    		else {
	    			result = fix50.report50(this, order._act.tag150,  order) ;
	    		}
				
				order._act.tag150 = '5';
				order._act.count = random.nextInt(13)+1;
    		}
			if (result!=null) {
		        connection.update(result);
		        connection.send(result);
		        FSLog.log("SEND: "+result.toString());
		        order.outMsg.add(result);
			}
    	}
    }
    public void setAutoReplace(boolean b) {
    	autoReplace = b;
        FSLog.log("Set auto replace to : "+b);
    }
    public void setAutoCancel(boolean b) {
    	autoCancel = b;
        FSLog.log("Set auto cancel to : "+b);
    }
    public void setAutoAck(boolean b) {
    	autoAck = b;
        FSLog.log("Set auto ack to : "+b);
    }
    public void testCmd(String type, double price)throws IOException {
    	for (FOrder order : _activeOrder37.values()) {
    		if (order._ordertype==type.charAt(0)) {
				double size = order._quantity - order._cumquantity;
    			if (!order.done && size > 0) {
					execOrder(order, true, size, price);
					break;
    			}
    		}
    	}
   	
    }
    public void marketDataIn(String symbol, double price, double volum, boolean ask)  throws IOException{
    	double v = volum;
    	for (FOrder order : _activeOrder37.values()) {
    		if (order._symbol.equals(symbol) && order.inited) {
    			if (order._side=='1' && ask) {			// ask is min want to sell
    				boolean buy = false;
    				if (order._ordertype=='1') { //market
    					buy = true;
    				}
    				else if (order._ordertype=='2') { //lmt
    					if (price == order._price)
    						buy = true;
    				}
    				else if (order._ordertype=='3') { //stp
    					if (price <= order._auxprice)
    						buy = true;
    				}
    				if (buy) {
    					double size = order._quantity - order._cumquantity;
    					if (!order.done && size > 0) {
							if (size <= v) { // full exec
								execOrder(order, true, size, price);
								v -= size;
							} else { // paritial exec
								execOrder(order, false, v, price);
								v = 0;
							} 
						}
    				}
    			}
    			else if (order._side=='2' && !ask) {		// bid is max want to buy
    				boolean sell = false;
    				if (order._ordertype=='1') { //market
       					sell = true;
    				}
    				else if (order._ordertype=='2') { //lmt
    					if (price == order._price)
    						sell = true;
    				}
    				else if (order._ordertype=='3') { //stp
    					if (price >= order._auxprice)
    						sell = true;
    				}
    				if (sell) {
    					double size = order._quantity - order._cumquantity;
    					if (!order.done && size > 0) {
							if (size <= v) { // full exec
								v -= size;
								execOrder(order, true, size, price);
							} else { // paritial exec
								execOrder(order, false, v, price);
								v = 0;
							} 
						}
    				}
  				
    			}
    		}
    	}
   	
    }
    
	public void run() {
		int ms;
		FOrder order=null;
		long currTime;
		while (true) {
			ms = 100;
			if (sessionReady) {
				try {
					connection.updateCurrentTimestamp();
					try {
						connection.keepAlive();
					} catch (IOException e) {
						sessionReady = false;
					}
					// check order expiration
					currTime = System.currentTimeMillis();
					for (FOrder oid : _activeOrder.keySet()) {
						order = _activeOrder.get(oid);
						if (order.inited) {
							if (order._act.action > 0) {
								FSLog.log(order._tag11+"  before: " + order._act.action + "   count(ms) " + order._act.count);
								process(order);
								FSLog.log(order._tag11+"  after: " + order._act.action + "   count(ms) " + order._act.count);
								if (order._act.action > 0) {
									if (order._act.count < ms)
										ms = order._act.count;
								}
							}
							if (currTime >= order._expireTime) {
								// cancel order
								if (order._expireTime == 0) {
									FSLog.log("Expiration time is zero..." + order._tag11);
									order._expireTime = System.currentTimeMillis();
								}
								order._expireTime = order._expireTime * 2;
								order._act.tag150 = '4';
								ms = 1;
								order._act.action = 1; // cancel order
								order._act.count = 1;
							} 
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			try {
				sleep((ms>5||ms<1)?5:ms);
			} catch (InterruptedException e) {
				break;
			}
		}
				
	}
	

}
