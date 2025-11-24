package com.xcompany.util;

public class TCPmsg {

	public final int _type_;
	
	public TCPmsg(int type) {
		_type_ = type;
	}
	
	public int _num_ = 0;
	public Object[] _items_ = new Object[128];
	
	public void add(Object ...items) {
		for (int i=0;i<items.length;i++) {
			if (items[i]==null) {
				_items_[_num_++] = "";
			}
			else
				_items_[_num_++] = items[i];
		}
	}
	
	public void addNum(int num, Object[] items) {
		for (int i=0;i<num;i++) {
			if (items[i]==null) {
				_items_[_num_++] = "";
			}
			else
				_items_[_num_++] = items[i];
		}
	}
	public void clear() {
		for (;_num_>0;_num_--) {
			_items_[_num_] = null;
		}
		_items_[_num_] = null;
	}
}
