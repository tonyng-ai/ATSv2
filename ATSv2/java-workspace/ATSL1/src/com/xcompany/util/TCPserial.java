package com.xcompany.util;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import com.xcompany.log.Log;

public class TCPserial {

	private ByteBuffer _buffer = ByteBuffer.allocateDirect(4096);
	private Object[] _item = new Object[128];
	private int _num = 0;
	
	public int getNum() { return _num; }
	public Object[] getItems() { return _item; }
	
	public TCPserial() {
		_buffer.order(ByteOrder.nativeOrder());
	}
	
	public void deSerial (ByteBuffer bb) {
		byte f1 = bb.get();
		byte f2 = bb.get();
		
		if (f1==(byte)'J' && f2==(byte)'X') {
			_num = 0;
			short len, totallen = bb.getShort();
			byte t;
			while (bb.position()<totallen) {
				t =bb.get();
				switch (t) {
				case 0:
					len = bb.getShort();
					byte[] ba = new byte[len];
					bb.get(ba);
					_item[_num++] = new String(ba);
					break;
				case 1:
					len = bb.get();
					_item[_num++] = Integer.valueOf(bb.getInt());
					break;
				case 2:
					len = bb.get();
					_item[_num++] = Long.valueOf(bb.getLong());
					break;
				case 3:
					len = bb.get();
					_item[_num++] = Double.valueOf(bb.getDouble());
					break;
				case 4:
					len = bb.get();
					_item[_num++] = Boolean.valueOf(bb.get()>0);
					break;
				case 5:
					len = bb.getShort();
					_item[_num++] = new byte[len];
					bb.get((byte[])_item[_num-1]);
					break;
				}
			}
		}
	}
	
	public ByteBuffer serial(int num, Object[] items, int msgtype) {
		_buffer.clear();
		_buffer.put((byte)'J');
		_buffer.put((byte)'X');
		_buffer.put((byte)'H');
		_buffer.put((byte)'U');
		_buffer.put((byte)1);
        _buffer.put((byte)(Integer.BYTES));
		_buffer.putInt(msgtype);
		for (int i=0;i<num;i++) {
			if (items[i] instanceof String) {
				String str = (String)items[i];
				_buffer.put((byte)0);
				_buffer.putShort((short)str.length());
				_buffer.put(str.getBytes());
			}
			else if (items[i] instanceof Integer) {
				_buffer.put((byte)1);
		        _buffer.put((byte)(Integer.BYTES));
				_buffer.putInt(((Integer)items[i]).intValue());
			}
			else if (items[i] instanceof Long) {
				_buffer.put((byte)2);
		        _buffer.put((byte)(Long.BYTES));
				_buffer.putLong(((Long)items[i]).longValue());
			}
			else if (items[i] instanceof Double) {
				_buffer.put((byte)3);
		        _buffer.put((byte)(Double.BYTES));
				_buffer.putDouble(((Double)items[i]).doubleValue());
			}
			else if (items[i] instanceof Boolean) {
				_buffer.put((byte)4);
				_buffer.put((byte)1);
				_buffer.put(((Boolean)items[i]).booleanValue()?(byte)1:(byte)0);
			}
			else if (items[i] instanceof byte[]) {
				_buffer.put((byte)5);
				_buffer.putShort((short)((byte[])items[i]).length);
				_buffer.put((byte[])items[i]);
			}
			else {
				Log.log("Unsupported data type: ",items[i].toString());
			}
			
		}
		_buffer.putShort(2,(short)_buffer.position());
		return _buffer;
	}
	
}
