package com.xcompany.ats;

public class ShutDownHook implements Runnable {
    public void run() {
        Main.stopStatic();
    }

}
