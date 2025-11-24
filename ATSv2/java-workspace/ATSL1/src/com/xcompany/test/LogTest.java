package com.xcompany.test;

import com.xcompany.log.LogClient;

public class LogTest extends Thread {
	
	public void run() {
		
		LogClient.log(2);;
		LogClient.add("this is a test!");
		LogClient.add(new Object(), new Integer(9));
		LogClient.add("more long long long ----------------------===============================-----------------------------------+++++++++++++++++++++++++++++++++++test!");
		LogClient.send();
		
		synchronized (lock) {
			try {
				lock.wait();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			System.out.println("wait test");
		}
		
		System.out.println("wait test over");

	}
	
	static Object lock = new Object();
	
	public static void main(String[] args) {
		LogClient.setServer("127.0.0.1", 19713);
		LogClient.setClientID(5);
		
		(new LogTest()).start();
		(new LogTest()).start();
		
		LogClient.log(2);;
		LogClient.add("this is a test!   main thread");
		LogClient.add((long)5555);
		LogClient.send();
		
		try {
			Thread.sleep(3000);
			synchronized (lock) {
				lock.notifyAll();
				System.out.println("notifyed");
			}
			
			Thread.sleep(3000);
			
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		System.exit(0);
	}

}
