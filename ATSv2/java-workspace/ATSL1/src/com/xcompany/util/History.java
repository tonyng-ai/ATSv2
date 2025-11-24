package com.xcompany.util;

import java.util.concurrent.atomic.AtomicLong;

public class History<T> {

	private Object[] _queue;
	private AtomicLong _tail_ = new AtomicLong(0);
    private int _len_;
    private int _count = 0;
    
    public History(int maxsize) {
    	_len_ = maxsize+10;
    	_queue = new Object[_len_];
    }
    
    public void push(T item) {
    	long tail = _tail_.get();
    	while (!_tail_.compareAndSet(tail, tail+1)) {
    		tail = _tail_.get();
    	}
     	_queue[(int)(tail%_len_)]=item;
     	_count++;
    }
    
    public T get() {
    	if (_count>0)
    		return (T)_queue[(int)((_tail_.get()-1)%_len_)];
    	return null;
    }
    
    public boolean contains(T his) {
    	if (_count>_len_) {
    		for (int i=0;i<_len_;i++)
    			if (_queue[i].equals(his))
    				return true;
    	}
    	else {
    		for (int i=0;i<_count;i++)
    			if (_queue[i].equals(his))
    				return true;
    	}
    	return false;
    }
}
