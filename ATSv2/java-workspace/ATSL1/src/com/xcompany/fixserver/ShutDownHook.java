package com.xcompany.fixserver;

public class ShutDownHook implements Runnable {

    public void run() {
        try {
        	System.out.println("Shutdown FIX Server!!");
			FixS.saveCfg();
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
}
