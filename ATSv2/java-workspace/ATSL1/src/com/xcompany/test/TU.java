package com.xcompany.test;

public class TU {

	public String _uID;
	public void setUID() {
		_uID = _StrategyID+"."+_SymbolID+"."+_AccountID+"."+(_Direction+1+4*(_Year*16+_Month));
	}
	
	public static String getUID(long StrategyID, long SymbolID, int AccountID, int Direction, int Year , int Month) {
		return StrategyID+"."+SymbolID+"."+AccountID+"."+(Direction+1+4*(Year*16+Month));
	}
	
	public long	_StrategyID = -1;
	public long  _SymbolID = 0;
	public  int	_AccountID = 0;
	
	public int _Year;
	public int _Month;
	public int _Day;
	public int	_Direction = 0;
	
	public String _Account_name;				// for display propose 
	public String _fix_acc = null;		// fix tag 1

	public double		_sym_pos = 0;
	public double		_cur_pos = 0;
	
	public double		_max_sym_pos = 0;
	public double		_max_cur_pos = 0;

	public double		_minitick;
	public boolean		_regularPOS;
	public double		_zero;
	public int			_underlying_type;
	
	public long			_stpID=0;
	public long			_cmktID=0;
	
	public int	 		_cmktCount = 0;
	public double		_pending=0;
	
	public String		_exchangeName = null;
	
	public String	_symbol;
	public double	_quantity_rate;
	
	public String toString() {
		 String str = _StrategyID+"."+_SymbolID+"."+_AccountID+"."+(_Direction+1+4*(_Year*16+_Month));
		 str = str+" "+_symbol+" "+_sym_pos+"/"+_max_sym_pos+" "+_exchangeName+" ("+_stpID+" "+_cmktID;
		 str = str+" "+_cmktCount+" "+_pending+") "+_fix_acc+" "+_minitick+" "+_underlying_type+" "+_quantity_rate;
		 return str;
	}
}
