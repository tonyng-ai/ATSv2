package com.xcompany.msg;

import com.xcompany.util.TCPmsg;

public class C_BE_Add_TUnit {

	public C_BE_Add_TUnit() {
		_msg = new TCPmsg(MessageCode.C_BE_Add_TUint);
	}

	public TCPmsg _msg;
	
	public void code() {
		_msg.clear();
		_msg.add(_beID);
		_msg.add(_StrategyID);
		_msg.add(_SymbolID);
		_msg.add(_AccountID);
		_msg.add(_Year);
		_msg.add(_Month);
		_msg.add(_Day);
		_msg.add(_Direction);
		_msg.add(_Account_name);
		_msg.add(_fix_acc);
		_msg.add(_sym_pos);
		_msg.add(_cur_pos);
		_msg.add(_max_sym_pos);
		_msg.add(_max_cur_pos);
		_msg.add(_minitick);
		_msg.add(_regular);
		_msg.add(_zero);
		_msg.add(_underlying_type);
		_msg.add(_symbol);
		_msg.add(_quantity_rate);
	}
	
	public void decode() {
		_beID=   (Integer)_msg._items_[0];
		_StrategyID =   (Long)_msg._items_[1];
		_SymbolID =   (Long)_msg._items_[2];
		_AccountID =   (Integer)_msg._items_[3];
		_Year		 =   (Integer)_msg._items_[4];
		_Month		 =   (Integer)_msg._items_[5];
		_Day =   (Integer)_msg._items_[6];
		_Direction =   (Integer)_msg._items_[7];
		_Account_name =   (String)_msg._items_[8];
		_fix_acc =   (String)_msg._items_[9];
		_sym_pos =   (Double)_msg._items_[10];
		_cur_pos =   (Double)_msg._items_[11];
		_max_sym_pos =   (Double)_msg._items_[12];
		_max_cur_pos =   (Double)_msg._items_[13];
		_minitick =   (Double)_msg._items_[14];
		_regular =   (Boolean)_msg._items_[15];
		_zero =   (Double)_msg._items_[16];
		_underlying_type =   (Integer)_msg._items_[17];
		_symbol =   	  (String)_msg._items_[18];
		_quantity_rate=      (Double)_msg._items_[19];
	}
	
	public int _beID = 0;
	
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
	public boolean		_regular;
	public double		_zero;
	public int			_underlying_type;
	
	public String	_symbol;
	public double	_quantity_rate;

}
