package com.xcompany.ats;

import java.util.Hashtable;
import java.util.concurrent.ConcurrentHashMap;

import com.xcompany.ats.backend.MSGserver;
import com.xcompany.ats.backend.ToDB;
import com.xcompany.log.Log;
import com.xcompany.msg.C_BE_AddPending;
import com.xcompany.msg.C_BE_CancelOrder;
import com.xcompany.msg.C_SYS_CancelOrder;
import com.xcompany.msg.C_SYS_NewOrder;
import com.xcompany.msg.C_SYS_ReplaceOrder;
import com.xcompany.msg.MessageCode;
import com.xcompany.msg.Z_FixC_Order;
import com.xcompany.msg.Z_Sys_Error;
import com.xcompany.msg.Z_Sys_Order;
import com.xcompany.msg.Z_Sys_Warning;
import com.xcompany.util.Clock;
import com.xcompany.util.Queue;
import com.xcompany.util.Timer;
import com.xcompany.util.TimerI;

public class TUnit implements TimerI {
	public String _uID;
	public void setUID() {
		_uID = _StrategyID+"."+_SymbolID+"."+_AccountID+"."+(_Direction+1+4*(_Year*16+_Month));
	}
	
	public static String getUID(long StrategyID, long SymbolID, int AccountID, int Direction, int Year , int Month) {
		return StrategyID+"."+SymbolID+"."+AccountID+"."+(Direction+1+4*(Year*16+Month));
	}
	
	public long			_StrategyID = -1;
	public long  		_SymbolID = 0;
	public  int			_AccountID = 0;
	
	public int 			_Year;
	public int 			_Month;
	public int 			_Day;
	public int			_Direction = 0;
	
	public String 		_Account_name;				// for display propose 
	public String 		_fix_acc = null;		// fix tag 1

	public double		_sym_pos = 0;
	public double		_cur_pos = 0;
	
	public double		_max_sym_pos = 0;
	public double		_max_cur_pos = 0;

	public double		_minitick;
	public double		_quantity_rate;
	public double		_zero;
	public int			_underlying_type;
	public boolean		_regularPOS = true;
	
	public long			_stpID=0;	// last close STP system order id
	public double		_pending=0;
	
	public String		_exchangeName = null;
	
	public String		_symbol;
	
	public TUnit() {
		Timer.add(this);
	}
	
	public boolean isZero(double pos) {
		return Math.abs(pos)<=_zero;
	}
	
	public void updateExName(String newExchange) {
		if (_exchangeName==null) {
			_exchangeName = newExchange;
		}
		else if (_exchangeName.equals(newExchange)==false) {
			// error exchange name error
			Log.logErr(_uID,"two exchange name error:",_exchangeName,newExchange);
		}
	}
	
	
	// input command queue
	public Queue<TCmd> _cmdQueue = new Queue<TCmd>(256);
	
	// input fix msg queue
	public Queue<FCmd> _fixQueue = new Queue<FCmd>(512);;
	
	
	// input operation queue
	public Queue<SCmd> _sysQueue = new Queue<SCmd>(256);
	
	
	// active order set
	ConcurrentHashMap<String,Order> _activeOrder = new ConcurrentHashMap<String,Order>(100);
	
	// pending order set
	ConcurrentHashMap<String,Order> _pendingOrder = new ConcurrentHashMap<String,Order>(100);
	
	// parent/child order set
	ConcurrentHashMap<Long,Order> _pcOrder = new ConcurrentHashMap<Long,Order>(256);
	
	public void loadPendingOrder(C_BE_AddPending cmd) {
		Order nOrder = OrderSet.rent();
		nOrder._orderID = cmd._orderID ;
		nOrder._underlyingType = cmd._underlyingType ;
		nOrder._quantity = cmd._quantity ;
		nOrder._price = cmd._price ;
		nOrder._auxprice = cmd._auxprice ;
		nOrder._currency = cmd._currency ;
		nOrder._buysell = cmd._buysell ;
		nOrder._orderType = cmd._orderType ;
		nOrder._exchangeName = cmd._exchangeName ;
		nOrder._futureDay = cmd._futureDay ;
		nOrder._futureDay = cmd._futureDay ;
		nOrder._pcFlag = cmd._pcFlag ;
		nOrder._parentChildKey = cmd._parentChildKey ;
		nOrder._range = cmd._range ;
		nOrder._baseTime = cmd._baseTime ;
		nOrder._expireTime = cmd._expireTime ;
		nOrder._expiration_time = nOrder._expireTime==0?0:(nOrder._baseTime+nOrder._expireTime*1000) ;
		nOrder._avgprice = cmd._avgprice ;
		nOrder._cumquantity = cmd._cumquantity ;
		nOrder._status = cmd._status ;
		nOrder.extras = (Hashtable<String,String>)cmd.extras.clone();
		if (cmd._status == MessageCode.INIT ||
				cmd._status == MessageCode.PROCESSING) {
			// process it as a new order
			
			nOrder._status = MessageCode.INIT;
			newOrder_x(nOrder);
			
		}
		else {
			nOrder._Owner = this;
			_activeOrder.put(nOrder.getID(), nOrder);
		}
	}
	
    public void receiveCmd(Object cmd) {
    	boolean gotone = true;
    	if (cmd instanceof SCmd) {
    		_sysQueue.push((SCmd)cmd);		// command from self such as timer action
    	}
    	else if (cmd instanceof TCmd) {		// message from backend
    		_cmdQueue.push((TCmd)cmd);
    	}
    	else if (cmd instanceof FCmd) {		// message from fix client-server
    		_fixQueue.push((FCmd)cmd);
    	}
    	else {
    		Log.log("Receive wrong command: "+cmd.toString());
    		gotone = false;
    	}
    	if (gotone && FProxy._Msg_to_process_num.getAndIncrement()==0) {
    		synchronized (FProxy._tulocker) {
    			FProxy._tulocker.notifyAll();
			}
    	}
    }
    
	// executed by tuThread
	public boolean process() {
		// fix queue is the highest priority queue
		FCmd fcmd = _fixQueue.pop();
		if (fcmd!=null) {
			Log.log("Processing Fix Message:",fcmd._cmd);
			switch (fcmd._cmd) {
			case MessageCode.Z_FixC_Order:	// fix order status
				processOrderReport(fcmd._orderreport);
				break;
			}
			
			return true;
		}
		// sys queue is the high priority queue
		SCmd scmd = _sysQueue.pop();
		if (scmd!=null) {
			Log.log("Processing task:",scmd._cmd);
			switch (scmd._cmd) {
			case MessageCode.I_NewOrder_to_FIX:
				// send new order to fix server
				sendNewOrder(scmd._order);
			break;
			case MessageCode.I_ReplaceOrder_to_FIX:
				// send new order to fix server
				sendChangeOrder(scmd._order);
			break;
			case MessageCode.I_CancelOrder_to_FIX:
				// send new order to fix server
				sendCancelOrder(scmd._order);
			break;
			}
			return true;
		}
		// command queue is the low priority queue
		TCmd tcmd = _cmdQueue.pop();
		if (tcmd!=null) {
			Log.log("Processing Layer2 cmd:",tcmd._cmd);
			switch (tcmd._cmd) {
			case MessageCode.C_BE_NewOrder:
				// handle the command and send order to fix client to send fix server
				newOrder(tcmd);
				break;
			case MessageCode.C_BE_ReplaceOrder:
				// handle the command and send order to fix client to send fix server
				changeOrder(tcmd);
				break;
			case MessageCode.C_BE_CancelOrder:
				// handle the command and send order to fix client to send fix server
				cancelOrder(tcmd);
				break;
			default:
				Log.logErr("Unknown command form BE",tcmd._cmd);
			}
			return true;
		}
		return false;
	}
	
	public void orderTimerFired(Order order) {
		switch (order.getTimerAction()) {
		case MessageCode.I_NewOrder_to_FIX:
			// send new order to fix server
			receiveCmd(SCmd.create(MessageCode.I_NewOrder_to_FIX, order));
		break;
		}
	}
	
	// -------------------------------- handle FIX message ---------------------
	
	private int getNewStatus(int oldStatus, String tag39) {
		int ret = oldStatus;
		switch (tag39.charAt(0)) {
		case '0':
		case 'A':
			ret = MessageCode.CONFIRMED;
			break;
		case '1':
			ret = MessageCode.PARTIALEXECUTED;
			break;
		case '2':
			ret = MessageCode.EXECUTED;
			break;
		case '8':
			ret = MessageCode.ERROR;
			break;
		case 'E':
			ret = MessageCode.PENDINGMODIFY;
			break;
		case '4':
			ret = oldStatus==MessageCode.PARTIALEXECUTED?
					MessageCode.PARTIALEXECUTEDANDCANCELLED:MessageCode.CANCELLED;
			break;
		}
		return ret;
	}
	
	private void processOrderReport(Z_FixC_Order report) {
		String msgtype = report._MsgType;
		Order order = _activeOrder.get(report._orderID);
		if (order==null) {
			// error
			Z_Sys_Error err = new Z_Sys_Error();
			err._errorCode = MessageCode.Order_Error;	// order not found
			err._sysID = Config._SysID_ ;
			err._symbolID = _SymbolID ;
			err._strategyID =  _StrategyID;
			err._accountID =  _AccountID;
			err._direction =  _Direction;
			err._futureYear = _Year;
			err._futureMonth = _Month;
			err._orderID = Order.getOID(report._orderID);
			err._underlyingType = Order.getUnderlyingType(report._orderID);
			err._orderStatus = report._orderStatus ;
			err._quantity = report._Rquantity ;
			err._price = report._price ;
			err._auxprice = report._auxprice ;
			err._execquantity = report._execquantity ;
			err._execprice = report._execprice ;
			err._avgprice = report._avgprice ;
			err._cumquantity = report._cumquantity ;
			err._serverOrderID = report._serverOrderID ;
			err._execID = report._execID ;
			err._text = report._text ;
			
			err.code();
			ToDB.reportError(err);
			return;
		}
		// order not null
		OrderExecInfo einfo = null;
		int rlevel = 0;
		if (msgtype.equals("8")) {
			// 1. execution cancel
			// 2. execution correction
			// 3. partial execution
			// 4. full execution
			// 5. order status
			String exectype = report._execType;
			if (report._execTransType.length()>0) {
				if (report._execTransType.equals("1"))
					exectype = "H";
				else if (report._execTransType.equals("2"))
					exectype = "G";
				else if (report._execTransType.equals("3"))
					exectype = "I";
			}
			if (exectype.equals("1") || exectype.equals("2")) {
				exectype = "F";
			}
			if (exectype.equals("G")) {  // Trade Correct
				rlevel = 1;
				String old = FProxy._nvExecTable.get(report._execRefID);
				if (old!=null) {
					OrderExecInfo oldExec = new OrderExecInfo();
					oldExec.fromString(old);
					if (order._buysell == MessageCode.BUY || order._buysell==MessageCode.CLOSESELL) {
						_sym_pos -= oldExec._execquantity;
						_cur_pos += oldExec._execquantity*oldExec._execprice;
						_sym_pos += report._execquantity;
						_cur_pos -= report._execquantity*report._execprice;
					}
					else {
						_sym_pos += oldExec._execquantity;
						_cur_pos -= oldExec._execquantity*oldExec._execprice;
						_sym_pos -= report._execquantity;
						_cur_pos += report._execquantity*report._execprice;
					}
					
					// update new execution info
					oldExec._execquantity = report._execquantity;
					oldExec._execprice = report._execprice;
					FProxy._nvExecTable.put(report._execRefID,oldExec.toString());

					order._avgprice = report._avgprice;
					order._cumquantity = report._cumquantity;
					order._status = mapFIXOrderStatus(report._orderStatus,report._cumquantity);
				}
				else {
					ToDB.reportWarning(createWarning(MessageCode.Sys_General,order.getID(), 
							"Cannot find old execution info Error! (Trade Correct)", order._quantity));
				}
				
			}
			else if (exectype.equals("H")) {  // Trade Cancel
				rlevel = 1;
				String old = FProxy._nvExecTable.get(report._execRefID);
				if (old!=null) {
					// remove execution info
					FProxy._nvExecTable.delete(report._execRefID);
					OrderExecInfo oldExec = new OrderExecInfo();
					oldExec.fromString(old);
					if (order._buysell == MessageCode.BUY || order._buysell==MessageCode.CLOSESELL) {
						_sym_pos -= oldExec._execquantity;
						_cur_pos += oldExec._execquantity*oldExec._execprice;
					}
					else {
						_sym_pos += oldExec._execquantity;
						_cur_pos -= oldExec._execquantity*oldExec._execprice;
					}
					order._avgprice = report._avgprice;
					order._cumquantity = report._cumquantity;
					order._status = mapFIXOrderStatus(report._orderStatus,report._cumquantity);
				}
				else {
					ToDB.reportWarning(createWarning(MessageCode.Sys_General,order.getID(), 
							"Cannot find old execution info Error! (Trade Cancel)", order._quantity));
				}
			}
			else if (exectype.equals("I")) {  // Order Status
				order._status = mapFIXOrderStatus(report._orderStatus,report._cumquantity);
			}
			else if (exectype.equals("F")) {  // Trade (partial fill or fill)
				if (order._quantity!=report._Rquantity) {
					rlevel = 1;
					ToDB.reportWarning(createWarning(MessageCode.Sys_Quantity_Mis,order.getID(), "Position Error!", order._quantity));
				}
				if (FProxy._nvExecTable.get(report._execID)==null) {
					einfo = new OrderExecInfo();
					einfo._quantity = report._Rquantity;
					einfo._price=  order._price;
					einfo._auxprice = order._auxprice;
					einfo._execquantity = report._execquantity;
					einfo._execprice = report._execprice;
					einfo._avgprice = report._avgprice;
					einfo._cumquantity = report._cumquantity;
					einfo._serverOrderID = report._serverOrderID;
					einfo._execID = report._execID;
					rlevel = 2;
					// calculate position
					if (order._buysell == MessageCode.BUY || order._buysell==MessageCode.CLOSESELL) {
						_sym_pos += einfo._execquantity;
						_cur_pos -= einfo._execquantity*einfo._execprice;
					}
					else {
						_sym_pos -= einfo._execquantity;
						_cur_pos += einfo._execquantity*einfo._execprice;
					}
					order._avgprice = report._avgprice;
					order._cumquantity = report._cumquantity;
					if (_regularPOS) {
						if ((_Direction>0 && _sym_pos<0 && !isZero(_sym_pos)) || (_Direction<0 && _sym_pos>0) && !isZero(_sym_pos)) {
							ToDB.reportWarning(createWarning(MessageCode.Sys_Pos_error,order.getID(), "Position Error!", order._quantity));
						}
					}
					else {
						if ((_Direction>0 && _cur_pos>0 && !isZero(_cur_pos)) || (_Direction<0 && _cur_pos<0) && !isZero(_cur_pos)) {
							ToDB.reportWarning(createWarning(MessageCode.Sys_Pos_error,order.getID(), "Position Error!", order._quantity));
						}
					}
					// save this exec info
					FProxy._nvExecTable.put(einfo._execID,einfo.toString());
					
					if (order._pcFlag>0 && order._status!=MessageCode.EXECUTED && order._status!=MessageCode.PARTIALEXECUTED) {
						// parent
						Order c = order._next;
						while (c!=null && c._pcFlag!=-1) c = c._next;
						if (c!=null) {
							c.setTimer(c._baseTime, MessageCode.I_NewOrder_to_FIX);
						}
					}
					else if (order._pcFlag<0 && order._status!=MessageCode.EXECUTED && order._status!=MessageCode.PARTIALEXECUTED) {
						// child
						Order c = order._parent._next;
						while (c!=null && c._pcFlag!=order._pcFlag-1) c = c._next;
						if (c!=null) {
							c.setTimer(c._baseTime, MessageCode.I_NewOrder_to_FIX);
						}
					}
					
					order._status = mapFIXOrderStatus(report._orderStatus,report._cumquantity);
				}
				else {	// already processed
					Log.log("Already processed:",FProxy._nvExecTable.get(report._execID));
				}
					
			}
			else if (exectype.equals("6")) {  // Pending Cancel 
				order.bk_status = order._status;
				order._status = MessageCode.PENDINGCANCEL;
			}
			else if (exectype.equals("5")) {  // Replaced
				order._status = MessageCode.CONFIRMED;
			}
			else  {
				if (report._auxprice!=0 && report._auxprice!=order._auxprice) {
					order._auxprice = report._auxprice;
					rlevel = 1;
				}
				if (report._price!=0 && report._price!=order._price) {
					order._price = report._price;
					rlevel = 1;
				}
				if (report._Rquantity!=0 && report._Rquantity!=order._quantity) {
					order._quantity = report._Rquantity;
					rlevel = 1;
				}
				order._status = mapFIXOrderStatus(report._orderStatus,report._cumquantity);
			}
			reportOrder(order, einfo, rlevel);
		
		}
		else if (msgtype.equals("9")) {	// order cancel reject
			order._quantity = report._Rquantity ; 
			order._price = report._price ; 
			order._auxprice = report._auxprice ; 
			order._status = getNewStatus(order._status, report._orderStatus) ; 
			// send update to BE (order status and correction only)
			reportOrder(order,null,1);
		}
		
		setLastSTP(order);
	}
	
	private int mapFIXOrderStatus(String fixstatus, double cumquantity) {
		int ret = 0;
		switch (fixstatus.charAt(0)) {
		case '0':
		case '5':
		case 'A':
		case 'B':
			ret = MessageCode.CONFIRMED;
			break;
		case '1':
			ret = MessageCode.PARTIALEXECUTED;
			break;
		case '2':
			ret = MessageCode.EXECUTED;
			break;
		case '4':
			ret = cumquantity>0?MessageCode.PARTIALEXECUTEDANDCANCELLED:MessageCode.CANCELLED;
			break;
		case '6':
			ret = MessageCode.PENDINGCANCEL;
			break;
		case '8':
			ret = MessageCode.ERROR;
		}
		return ret; 
	}
	
	private void setLastSTP(Order order) {
		if (order != null) {
			if ((_Direction>0 && order._buysell==MessageCode.CLOSEBUY) ||
					(_Direction<0 &&  order._buysell==MessageCode.CLOSESELL)) {
				if (order._status== MessageCode.EXECUTED || order._status== MessageCode.CANCELLED || 
						order._status== MessageCode.PARTIALEXECUTEDANDCANCELLED)
					_stpID = 0;
				else
					_stpID = order._orderID;
			}			
		}
	}
	
	private Z_Sys_Warning createWarning(int code, String orderID, String warn, double quantity) {
		Z_Sys_Warning err = new Z_Sys_Warning();
		err._sysID = Config._SysID_ ;
		err._symbolID = _SymbolID ;
		err._strategyID =  _StrategyID;
		err._accountID =  _AccountID;
		err._direction =  _Direction;
		err._futureYear = _Year;
		err._futureMonth = _Month;
		if (orderID!=null)
		{
			err._orderID = Order.getOID(orderID);;
			err._underlyingType = Order.getUnderlyingType(orderID);
		}
		err._text = warn;
		err._quantity = quantity;
		err._sym_pos = _sym_pos ;
		err._cur_pos = _cur_pos;
		
		err._errorCode = code;
		err.code();
		return err;
	}
	
	// -------------------------------- handle FIX message ---------------------
	
	// -------------------------------- handle self command ---------------------
    private double roundPrice(double price) {
    	if (price<_minitick || price<0.01){
	    	return 0.0;
    	}
    	double rate = price/_minitick;
    	int ratei = (int)rate;
    	double returnvalue = price;
    	//need to do change
		if ((rate-ratei)<0.5) {
			// round down
			returnvalue = _minitick*100000*ratei/100000;
		}
		else {
			// round up
			returnvalue =  _minitick*100000*(ratei+1)/100000;
		}
    	// no change required
    	return returnvalue;    
    }

	private void sendNewOrder(Order order) {
		if (order.isValid()==false)
			return;	// order not valid
		
		Log.log("send new order "+order.getID()+" to fix client");
		C_SYS_NewOrder nOrder = new C_SYS_NewOrder();
		
		nOrder._tuID = _uID ;
		nOrder._sysID = Config._SysID_ ;
		nOrder._fix_acc = _fix_acc ;
		nOrder._direction = _Direction ;
		nOrder._futureYear = _Year ;
		nOrder._futureMonth = _Month ;
		
		nOrder._orderID = order._orderID ;
		nOrder._underlyingType = order._underlyingType ;
		nOrder._quantity = order._quantity ;
		nOrder._price = roundPrice(order._price) ;
		nOrder._auxprice = roundPrice(order._auxprice) ;
		nOrder._currency = order._currency ;
		nOrder._buysell = order._buysell ;
		nOrder._orderType = order._orderType ;
		nOrder._exchangeName = order._exchangeName ;
		nOrder._futureDay = order._futureDay ;
		nOrder._futureDay = order._futureDay ;
		nOrder._expireDT = order._expireTime==0?0:(order._baseTime+order._expireTime*1000) ;
		nOrder. _symbol	=	_symbol;
		nOrder._quantity_rate 	=_quantity_rate;
		nOrder._basetime 	=	order._baseTime;

		FProxy._provider.addExtraPara(nOrder.extras, order.extras);

		nOrder.code();
		MSGserver.sendFC(nOrder._msg,true);
		
		order._status = MessageCode.SENT;
		_activeOrder.put(order.getID(), order);
		reportOrder(order, null, 0);
		_pendingOrder.remove(order.getID());	// remove order from pending list
	}
	
	private void sendChangeOrder(Order order) {
		if (order.isValid()==false)
			return;	// order not valid
		Log.log("send replace order "+order.getID()+" to fix client");
		
		C_SYS_ReplaceOrder nOrder = new C_SYS_ReplaceOrder();
		
		nOrder._tuID = _uID ;
		nOrder._sysID = Config._SysID_ ;
		nOrder._fix_acc = _fix_acc ;
		nOrder._direction = _Direction ;
		nOrder._futureYear = _Year ;
		nOrder._futureMonth = _Month ;
		
		nOrder._orderID = order._orderID ;
		nOrder._underlyingType = order._underlyingType ;
		nOrder._quantity = order._quantity ;
		nOrder._price = roundPrice(order._price) ;
		nOrder._auxprice = roundPrice(order._auxprice) ;
		nOrder._currency = order._currency ;
		nOrder._buysell = order._buysell ;
		nOrder._orderType = order._orderType ;
		nOrder._exchangeName = order._exchangeName ;
		nOrder._futureDay = order._futureDay ;
		nOrder._futureDay = order._futureDay ;
		nOrder._expireDT = order._expireTime==0?0:(order._baseTime+order._expireTime*1000) ;
		nOrder. _symbol	=	_symbol;
		nOrder._quantity_rate 	=_quantity_rate;
		nOrder._basetime 	=	order._baseTime;
	
		FProxy._provider.addExtraPara(nOrder.extras, order.extras);

		nOrder.code();
		MSGserver.sendFC(nOrder._msg,true);
		
		order._status = MessageCode.PENDINGMODIFY;
		reportOrder(order, null, 0);
		
	}
	
	private void sendCancelOrder(Order order) {
		if (order.isValid()==false)
			return;	// order not valid
		
		Log.log("send cancel order "+order.getID()+" to fix client");
		C_SYS_CancelOrder nOrder = new C_SYS_CancelOrder();
		
		nOrder._tuID = _uID ;
		nOrder._sysID = Config._SysID_ ;
		nOrder._fix_acc = _fix_acc ;
		nOrder._direction = _Direction ;
		nOrder._futureYear = _Year ;
		nOrder._futureMonth = _Month ;
		
		nOrder._orderID = order._orderID ;
		nOrder._underlyingType = order._underlyingType ;
		nOrder._quantity = order._quantity ;
		nOrder._price = roundPrice(order._price) ;
		nOrder._auxprice = roundPrice(order._auxprice) ;
		nOrder._currency = order._currency ;
		nOrder._buysell = order._buysell ;
		nOrder._orderType = order._orderType ;
		nOrder._exchangeName = order._exchangeName ;
		nOrder._futureDay = order._futureDay ;
		nOrder._futureDay = order._futureDay ;
		nOrder._expireDT = order._expireTime==0?0:(order._baseTime+order._expireTime*1000) ;
		nOrder. _symbol	=	_symbol;
		nOrder._quantity_rate 	=_quantity_rate;
		nOrder._basetime 	=	order._baseTime;
		
		FProxy._provider.addExtraPara(nOrder.extras, order.extras);
		
		nOrder.code();
		MSGserver.sendFC(nOrder._msg,true);

	}
	
	// -------------------------------- handle self command ---------------------
	
	// -------------------------------- handle order command ---------------------
	private void calculatePendingSize() {
		Order ord;
		_pending = 0;
		for (String key : _activeOrder.keySet()) {
			ord = _activeOrder.get(key);
			if (ord!=null && ord.isValid()) {
				if (ord._status== MessageCode.EXECUTED || ord._status== MessageCode.CANCELLED || 
						ord._status== MessageCode.PARTIALEXECUTEDANDCANCELLED) {
					if (ord._buysell==MessageCode.BUY)  
						_pending += ord._quantity - ord._cumquantity;
					else if (ord._buysell==MessageCode.SELL) 
						_pending -= ord._quantity - ord._cumquantity;
				}			
			}
		}
	}
	
	private String newOrderCheck(Order order) {
		String oid = order.getID();
		if (_pendingOrder.get(oid)!=null || _activeOrder.get(oid)!=null)
			return "Order already exist!! "+oid;
		// check max pos
		calculatePendingSize();
		if (Math.abs(_pending+_sym_pos)+order._quantity>_max_sym_pos) {
			// over max pos
			return "Order "+order.getID()+" Over max pos:"+Math.abs(_pending+_sym_pos)+"+"+order._quantity +">"+_max_sym_pos;
		}
		return null;
	}
	
	public void newOrder(TCmd tcmd) {
		Order order = OrderSet.rent();
		order._orderID = tcmd._neworder._orderID ;
		order._underlyingType = tcmd._neworder._underlyingType ;
		order._quantity = tcmd._neworder._quantity ;
		order._price = tcmd._neworder._price ;
		order._auxprice = tcmd._neworder._auxprice ;
		order._currency = tcmd._neworder._currency ;
		order._buysell = tcmd._neworder._buysell ;
		order._orderType = tcmd._neworder._orderType ;
		order._exchangeName = tcmd._neworder._exchangeName ;
		order._futureDay = tcmd._neworder._futureDay ;
		
		order._pcFlag = tcmd._neworder._pcFlag ;
		order._parentChildKey = tcmd._neworder._parentChildKey ;
		order._range = tcmd._neworder._range ;
		order._baseTime = tcmd._neworder._baseTime ;
		order._expireTime = tcmd._neworder._expireTime ;
		order._expiration_time = order._expireTime==0?0:(order._baseTime+order._expireTime*1000) ;
System.out.println("== customize == "+tcmd._neworder.extras);
		order.extras = tcmd._neworder.extras;
		
		newOrder_x(order);
	}

	public void newOrder_x(Order order) {
		
		order._Owner = this;
		String oid = order.getID();
		
		long ct = Clock.getTime();
		
		Log.log("new order ",oid," time",(ct-order._baseTime));
		
		String error = newOrderCheck(order);
		if (error!=null) {
			// error
			ToDB.reportWarning(createWarning(MessageCode.Sys_Order_Error,order.getID(), 
					error, order._quantity));
			Log.logErr("ErroR ",error);
		}
		else {
			// parent/child or too early check 
			if (order._pcFlag>0) {
				// parent
				Order pc = _pcOrder.get(order._parentChildKey);
				if (pc==null) {
					_pcOrder.put(order._parentChildKey, order);
					addOrder(order);
				}
				else {
					// child arrive first
					order._next = pc;
					order._child_num = pc._child_num;
					Order p = order._next;
					while (p!=null) {
						p._parent = order;
						p = p._next;
					}
					_pcOrder.put(order._parentChildKey, order);
					if (order._child_num == order._pcFlag) {
						// alll children arrived, send parent
						// parent ready to go
						if (order._baseTime<ct) {
							receiveCmd(SCmd.create(MessageCode.I_NewOrder_to_FIX, order));
						}
						else {
								// put order in pending status
								order.setTimer(order._baseTime, MessageCode.I_NewOrder_to_FIX);
								addOrder(order);
						}
					}
					else
						addOrder(order);
				}
			}
			else if (order._pcFlag<0) {
				// child		
				Order pc = _pcOrder.get(order._parentChildKey);
				if (pc==null) {
					order._child_num = 1;	// this is the first child
					_pcOrder.put(order._parentChildKey, order);
					addOrder(order);
				}
				else {
					// parent/other child arrive first
					if (pc._pcFlag>0) {
						// parent exist
						order._parent = pc;
						order._next = pc._next;
						pc._next = order;
						pc._child_num++;
						addOrder(order);
						if (pc._child_num == pc._pcFlag) {
							// alll children arrived, send parent
							// parent ready to go
							if (pc._baseTime<ct) {
								receiveCmd(SCmd.create(MessageCode.I_NewOrder_to_FIX, pc));
							}
							else {
									// put order in pending status
									pc.setTimer(pc._baseTime, MessageCode.I_NewOrder_to_FIX);
							}
						}
					}
					else {
						// no parent yet
						order._next = pc._next;
						pc._next = order;
						pc._child_num++;
						addOrder(order);
					}
				}
				
			}
			else {
				// regular
				if (order._baseTime<ct) {
					// ready to go
					receiveCmd(SCmd.create(MessageCode.I_NewOrder_to_FIX, order));
					
				}
				else {
					// put order in pending status
					order.setTimer(order._baseTime, MessageCode.I_NewOrder_to_FIX);
					addOrder(order);
				}
			}
		}
	}

	private void addOrder(Order order) {
		order._status = MessageCode.PROCESSING;
		_pendingOrder.put(order.getID(), order);	// check order expiration
		reportOrder(order, null, 0);
	}

	public void changeOrder(TCmd tcmd) {
		String orderID = Order.getID(tcmd._changeorder._orderID, tcmd._changeorder._underlyingType);
		Order order = _pendingOrder.get(orderID);
		if (order!=null) {
			// order not send out yet, local change only
			if (order.isValid()) {
				order._quantity = tcmd._changeorder._quantity;
				order._price = tcmd._changeorder._price;
				order._auxprice = tcmd._changeorder._auxprice;
				if (order._expireTime!=tcmd._changeorder._expireTime) {
					order._expireTime = tcmd._changeorder._expireTime ;
					order._expiration_time = order._expireTime==0?0:(order._baseTime+order._expireTime*1000) ;
				}
			}
		}
		else {
			order = _activeOrder.get(orderID);
			if (order!=null) {
				// order stay in server, update to server also
				if (order.isValid()) {
					if (order._quantity==tcmd._changeorder._quantity &&
							order._price==tcmd._changeorder._price && 
							order._auxprice==tcmd._changeorder._auxprice) {
						// local change only
						if (order._expireTime!=tcmd._changeorder._expireTime) {
							order._expireTime = tcmd._changeorder._expireTime ;
							order._expiration_time = order._expireTime==0?0:(order._baseTime+order._expireTime*1000) ;
						}
					}
					else {
						if (order._expireTime!=tcmd._changeorder._expireTime) {
							order._expireTime = tcmd._changeorder._expireTime ;
							order._expiration_time = order._expireTime==0?0:(order._baseTime+order._expireTime*1000) ;
						}
						if (order._status==MessageCode.CONFIRMED || order._status==MessageCode.SENT) {
							order.bk_quantity = order._quantity;
							order.bk_price = order._price;
							order.bk_auxprice = order._auxprice;
							order._quantity = tcmd._changeorder._quantity;
							order._price = tcmd._changeorder._price;
							order._auxprice = tcmd._changeorder._auxprice;
							
							calculatePendingSize();
							
							if (Math.abs(_pending+_sym_pos)>_max_sym_pos) {
								// over max pos
								ToDB.reportWarning(createWarning(MessageCode.Sys_MaxPos_error,order.getID(), 
										"Change order. Over maxPOS.", order._quantity));
								Log.logErr("Order ",order.getID()," Over max pos:",Math.abs(_pending+_sym_pos),">",_max_sym_pos);
								// cancel the change
								order._quantity = order.bk_quantity;
								order._price = order.bk_price;
								order._auxprice = order.bk_auxprice;
								
							}
							else {
								order._status = MessageCode.PENDINGMODIFY;
								receiveCmd(SCmd.create(MessageCode.I_ReplaceOrder_to_FIX, order));
								reportOrder(order, null, 0);
							}
						}
						else {
							Log.logErr("Order",_uID,orderID,"cannot be changed because it is not in CONFIRMED state!");
							
						}
					}
				}
			}
			else 
				Log.logErr("Cannot find order",_uID,orderID,"to change!");
		}
		
	}

	public void cancelOrder(TCmd tcmd) {
		String orderID = Order.getID(tcmd._cancelorder._orderID, tcmd._cancelorder._underlyingType);
		
		Order order = _pendingOrder.get(orderID);
		if (order!=null) {
			_pendingOrder.remove(orderID);
			// order not send out yet, local change only
			if (order.isValid()) {
				// update order status
				order._status = MessageCode.CANCELLED;
				reportOrder(order, null, 0);
				
				Log.log("Order",_uID,orderID,"cancelled.");
				// do cancel order and release order
				order.killTimer();
				OrderSet.cash(order);
			}
		}
		else {
			order = _activeOrder.get(orderID);
			if (order!=null) {
				// order stay in server, update to server also
				if (order.isValid()) {
					order._status = MessageCode.PENDINGCANCEL;
					reportOrder(order, null, 0);
					receiveCmd(SCmd.create(MessageCode.I_CancelOrder_to_FIX, order));
				}
			}
			else 
				Log.logErr("Cannot find order",_uID,orderID,"to cancel!");
		}
	}
	// -------------------------------- handle order command ---------------------

	private void reportOrder(Order order, OrderExecInfo exec, int level) {
		Z_Sys_Order rep = new Z_Sys_Order();
		rep._sysID = Config._SysID_ ;
		rep._symbolID = _SymbolID ;
		rep._strategyID =_StrategyID ;
		rep._accountID = _AccountID ;
		rep._direction = _Direction ;
		rep._futureYear =  _Year;
		rep._futureMonth = _Month ;
		rep._orderID = order._orderID ;
		rep._underlyingType = order._underlyingType ;
		rep._reportLevel = level ;
		rep._status = order._status ;
		rep._lastSTP = _stpID;
		
		if (level>0) {
			rep._quantity = order._quantity ;
			rep._price = order._price ;
			rep._auxprice = order._auxprice ;
			rep._avgprice = exec._avgprice ;
			rep._cumquantity = exec._cumquantity ;
			rep._sPosition =  _sym_pos;
			rep._cPosition = _cur_pos ;
		}
		if (level>1) {
			rep._execquantity = exec._execquantity ;
			rep._execprice = exec._execprice ;
			rep._serverOrderID = exec._serverOrderID ;
			rep._execID = exec._execID ;
		}
		rep.code();
		ToDB.reportOrder(rep);
	}
	
	public boolean checkTimer(long currentTime) {
		Order ord;
		for (String key : _activeOrder.keySet()) {
			ord = _activeOrder.get(key);
			if (ord!=null && ord.isValid()) {
				if (ord.isExpirated(currentTime)) {
					// cancel the order
					C_BE_CancelOrder cmd = new C_BE_CancelOrder();
					cmd._symbolID = _SymbolID;
					cmd._strategyID = _StrategyID;
					cmd._accountID = _AccountID;
					cmd._direction = _Direction;
					cmd._futureMonth = _Year;
					cmd._futureMonth = _Month;
					cmd._orderID = ord._orderID;
					cmd._underlyingType = ord._underlyingType;
					cmd.extras = (Hashtable<String,String>)ord.extras.clone();
					_activeOrder.remove(key);
					
					receiveCmd(TCmd.create(cmd));
				}
			}
		}
		for (String key : _pendingOrder.keySet()) {
			ord = _pendingOrder.get(key);
			if (ord!=null) {
				if (ord.isExpirated(currentTime)) {
					// cancel the order
					C_BE_CancelOrder cmd = new C_BE_CancelOrder();
					cmd._symbolID = _SymbolID;
					cmd._strategyID = _StrategyID;
					cmd._accountID = _AccountID;
					cmd._direction = _Direction;
					cmd._futureMonth = _Year;
					cmd._futureMonth = _Month;
					cmd._orderID = ord._orderID;
					cmd._underlyingType = ord._underlyingType;
					cmd.extras = (Hashtable<String,String>)ord.extras.clone();
					_pendingOrder.remove(key);
					
					receiveCmd(TCmd.create(cmd));
				}
			}
		}
		return false;
	}
}
