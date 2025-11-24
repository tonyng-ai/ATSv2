package com.xcompany.ats;

import com.xcompany.log.Log;

public class TUthread extends Thread {

	public TUthread(int id) {
		setName("TUT-"+id);
	}
	
	private boolean go = true;
	
	public void run() {
		
		TUnit tu;
		while (go) {
			try {
				if (FProxy._TUprocessQueue.size()==0) {
					// more thread than TU number
					break;
				}
				tu = FProxy._TUprocessQueue.pop(); // get one tu
				if (tu==null)
					continue;
				if (tu.process()) {
					// processed one msg
					FProxy._Msg_to_process_num.decrementAndGet();
					
				}
				else {
					// no msg processed
					// nothing need to do
				}
				FProxy._TUprocessQueue.push(tu);   // put tu back
				if (FProxy._Msg_to_process_num.get()==0) {
					// no msg to process
					// block and wait
					synchronized (FProxy._tulocker) {
						FProxy._tulocker.wait();
					}
				}
			}
			catch (Exception e) {
				Log.logException(e, "Error in TUthread processing!!");
				e.printStackTrace();
			}
		}
	}
	
	public void quit() {
		go = false;
	}
}
