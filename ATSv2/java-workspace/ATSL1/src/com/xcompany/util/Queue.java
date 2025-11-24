package com.xcompany.util;

import java.util.concurrent.atomic.AtomicLong;

public class Queue<T> {

	protected Object[] _queue;
	
	protected AtomicLong _head_ = new AtomicLong(0);
	protected AtomicLong _tail_ = new AtomicLong(0);
	protected int _len_;
    
    public Queue(int maxsize) {
    	_len_ = maxsize+10;
    	_queue = new Object[_len_];
    }
    
    public int size() {
    	return (int)(_tail_.get() - _head_.get());
    }
    
    public boolean push(T item) {
    	if ((_tail_.get()-_head_.get()) > _len_-10)	// we leave enough space for concurrent issue
    		return false;
    	
    	long tail = _tail_.get();
    	while (!_tail_.compareAndSet(tail, tail+1)) {
    		tail = _tail_.get();
    	}
     	_queue[(int)(tail%_len_)]=item;
    	return true;
    }
    
    public T pop() {
    	while (true) {
    		long head = _head_.get();
    		if (head==_tail_.get())	// no item in queue
    			return null;
    		if (_head_.compareAndSet(head, head+1)) {
        		return (T)_queue[(int)(head%_len_)];
    		}
    	}
    }
    
    
    
}
