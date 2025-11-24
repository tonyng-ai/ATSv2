package com.xcompany.util;

import java.util.Hashtable;
import java.util.Random;

import com.xcompany.log.Log;

public class Timer extends Thread {

	private static TimerI[] _pool = new TimerI[2000];
	private static Hashtable<TimerI,Integer> _index = new Hashtable<TimerI, Integer>(4000); 
	private static Random _rand = new Random();
	
	public static void add(TimerI item) {
		if (_index.containsKey(item)) {
			// exist
			return;
		}
		synchronized (_rand) {
			int loc = _rand.nextInt(_pool.length);
			while (_pool[loc] != null) {
				loc = (loc + 1) % _pool.length;
			}
			_pool[loc] = item;
			_index.put(item, loc);
		}
	}
	
	public static void remove(TimerI item) {
		synchronized (item) {
			if (_index.containsKey(item)) {
				// exist
				_pool[_index.get(item)] = null;
				_index.remove(item);
			}
		}
	}
	
	private boolean go = true;
	public void quit() {
		go = false;
	}
	public void run() {
		setName("Timer");
		long ct;
		while (go) {
			try {
				sleep (11);
				ct = Clock.getTime();
				for (int i=0;i<_pool.length;i++) {
					if (_pool[i]!=null) {
						synchronized (_pool[i]) {
							if (_pool[i].checkTimer(ct)) {
								remove(_pool[i]);
							}
						}
					}
				}
			} catch (Exception e) {
				Log.logException(e, "Error in ExpireMgr");
			}
		}
		
	}
}
