package com.xcompany.msg;

import java.util.Hashtable;

public class MessageCode {
	
	public static final int build_version = 1004;

	
	public static final int STK = 1;
	public static final int FUT = 2;
	public static final int FX = 3;
	
	public static final int LMT = 11;
	public static final int STP = 12;
	public static final int MKT = 13;
	
	public static final int BUY = 21;
	public static final int SELL = 22;
	public static final int CLOSEBUY = 23;
	public static final int CLOSESELL = 24;
	
    public static final int PROCESSING = 30;
    public static final int SENT = 31;
    public static final int CONFIRMED = 32;
    public static final int PENDINGMODIFY = 33;
    public static final int PARTIALEXECUTED = 34;
    public static final int PENDINGCANCEL = 35;
    public static final int PARTIALEXECUTEDANDCANCELLED = 36;
    public static final int EXECUTED = 37;
    public static final int CANCELLED = 38;
    public static final int ERROR = 39;
    public static final int INIT = 40;
    public static final int OTHER = 41;
    
 
	public static final int		C_FixC_Start 		= 200;
	public static final int 	Z_FixC_Status		= 201;
	public static final int		Z_FixC_Order		= 202;
	public static final int		Z_FixC_OrderErr		= 203;
	public static final int		Z_FixC_Error		= 204;
	public static final int 	Z_FixC_Send			= 205;
	public static final int 	Z_FixC_Trade		= 206;
	
	public static final int 	C_BE_Config			= 502;
	public static final int 	C_BE_Add_TUint		= 503;
	public static final int 	C_BE_FixSession		= 504;
	public static final int 	C_BE_NewOrder		= 505;
	public static final int 	C_BE_ReplaceOrder	= 506;
	public static final int 	C_BE_CancelOrder	= 507;
	public static final int 	C_BE_Add_Pending	= 508;
	public static final int 	C_BE_Trade_Report	= 509;
	
	
	public static final int 	R_FixC_Start		= 1000;
	public static final int 	Z_Sys_Status		= 1001;
	public static final int 	C_SYS_NewOrder		= 1002;
	public static final int 	C_SYS_ReplaceOrder 	= 1003;
	public static final int 	C_SYS_CancelOrder	= 1004;
	public static final int 	Z_SYS_Order			= 1005;
	public static final int 	C_SYS_Hello			= 1006;
	public static final int		Z_SYS_Error			= 1007;
	public static final int 	C_SYS_TradeReport	= 1008;
	public static final int		Z_SYS_Warning		= 1009;

	public static final int 	I_NewOrder_to_FIX		= 2002;
	public static final int 	I_ReplaceOrder_to_FIX 	= 2003;
	public static final int 	I_CancelOrder_to_FIX	= 2004;
	public static final int 	I_Trade_to_FIX			= 2005;
	
	
	public static final int 	New_Order_Send 	= 3003;
	public static final int 	Change_Order_Send	= 3004;
	public static final int 	Cancel_Order_Send	= 3005;

	public static final int 	FixClient_DisConnect 	= 4003;
	public static final int 	FixClient_Logout	= 4004;
	public static final int 	FixClient_Login	=	 4005;
	public static final int 	FixClient_No_HB	=	 4006;

	public static final int 	Order_Error		= 50000;
	public static final int 	Sys_Order_Error	= 50001;
	public static final int 	Sys_Pos_error	= 50002;
	public static final int 	Sys_Quantity_Mis= 50003;
	public static final int 	Sys_General		= 50005;
	public static final int 	Sys_MaxPos_error	= 50006;
	
	
	public static final String Sys_TU_ID = new String("999999999.999999999.999999999.0");
	public static final int FIX50 = 1;
	public static final int FIX42 = 0;
	public static final String[] FIXVER = {"FIX.4.2","FIX.5.0"};
	
	private static int[] 	_underlyingtypes = {FX,STK,FUT};
	private static int[] 	_ordertypes = {LMT,STP,MKT};
	private static int[]   _buyselltypes = {BUY,SELL,CLOSEBUY,CLOSESELL};
	
	public static Hashtable<String,Integer> _code_map_ = new Hashtable<String,Integer>();
	
	static {
		_code_map_.put("FX", FX);
		_code_map_.put("STK",STK );
		_code_map_.put("FUT", FUT);
		_code_map_.put("LMT", LMT);
		_code_map_.put("STP", STP);
		_code_map_.put("MKT", MKT);
		_code_map_.put("BUY", BUY);
		_code_map_.put("SELL", SELL);
		_code_map_.put("CLOSEBUY", CLOSEBUY);
		_code_map_.put("CLOSESELL", CLOSESELL);
	}
}
