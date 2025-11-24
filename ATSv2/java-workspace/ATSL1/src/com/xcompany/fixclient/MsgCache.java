package com.xcompany.fixclient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.util.concurrent.atomic.AtomicLong;

import com.xcompany.log.Log;

public class MsgCache {
	
	private long getSeq(byte[] msg) {
		long ret = 0;
		for (int i=0;i<msg.length-4;i++) {
			if (msg[i] == '|' && msg[i+1] == '3' && msg[i+2] == '4' && msg[i+3] == '=') {
				i = i+4;
		        while (i < msg.length && msg[i]!='|') {
		            byte b = msg[i++];
		            ret = 10 * ret + b - '0';
		        }
			
				break;
			}
		}
		return ret;
	}

    ByteBuffer _buffer = ByteBuffer.allocate(2048);
	public MsgCache(String filename, int maxsize, boolean reset) {
		_len_ = maxsize;
    	_queue = new Object[_len_];
    	_seq_queue = new long[_len_];
    	_buffer.order(ByteOrder.nativeOrder());
    	
        RandomAccessFile fin=null;
        FileChannel fch=null;
        try {
        	if (reset) {
                _Outstream = new FileOutputStream(filename,false);
        	}
        	else {
                File lfile = new File(filename);
                if (lfile.exists() && lfile.isFile() && lfile.length()>0) {
    	                fin = new RandomAccessFile(filename,"r");
    	                fch = fin.getChannel();
    	                int r;
    	                while (fch.read(_buffer)>0) {
    	                    if (_buffer.position()>2) 
    	                    {
    	                    	int dlen = _buffer.position();
    	                    	int totlen = dlen;
    	                    	short a = _buffer.get();
    	                    	short b = _buffer.get();
    	                    	short len = (short)(a*128+b);
    	                    	if  (dlen>=len) {
    	            				while (dlen>=len) {
    	            					_buffer.flip();
    	            					byte[] msg = new byte[len];
    	            					_buffer.get(msg);
    	            					
    	            					long head = _head_.getAndIncrement();
    	            					_queue[(int)(head%_len_)] = msg;
    	            					_seq_queue[(int)(head%_len_)] = getSeq(msg);
    	            					
    	            					_buffer.compact();
    	            					totlen -= (len+2);
    	            					if (totlen>2) {
    	            					// more messages
    	            						dlen = _buffer.position();
    	           	                    	a = _buffer.get();
    	        	                    	b = _buffer.get();
    	        	                    	len = (short)(a*128+b);
    	            					}
    	            					else break;
    	            				}
    	            			}
    	                    }
    	                }
    	                fch.close();
    	                fin.close();
                }
                _Outstream = new FileOutputStream(filename,true);
        	}
        } catch (Exception e) {
        	Log.logException(e,"Error to create cache", _filename);
            try {
                if (fin!=null) fin.close();
                if (fch!=null) fch.close();
            } catch (Exception e1) {
            }
        }
		_filename = filename;
 	
	}

	protected Object[] _queue;
	protected long[] _seq_queue;
	
	protected AtomicLong _head_ = new AtomicLong(0);
	protected int _len_;
	
	public void push(byte[] item) {
		long head = _head_.getAndIncrement();
		_queue[(int)(head%_len_)] = item;
		_seq_queue[(int)(head%_len_)] = getSeq(item);
		try {
			int a = item.length/128;
			int b = item.length%128;
			_Outstream.write(a);
			_Outstream.write(b);
			_Outstream.write(item);
			_Outstream.flush();
		} catch (IOException e) {
        	Log.logException(e,"Error to write file", _filename);
			e.printStackTrace();
		}
	}
    
	public byte[] getBySeq(long seq) {
		long tail = _head_.get();
		for (int i=0;i<_len_/2;i++) {
			if (tail-i<0)
				return null;
			if (_seq_queue[(int)(tail-i)%_len_]==seq) {
				return (byte[])_queue[(int)(tail-i)%_len_];
			}
		}
		return null;
	}
	
	public byte[] get(long idx) {
		long tail = _head_.get();
		if (tail-idx>=_len_ || idx>tail)
			return null;
		return (byte[])_queue[(int)((tail-idx)%_len_)];
	}
	
	private FileOutputStream _Outstream=null;
	private String _filename;

}
