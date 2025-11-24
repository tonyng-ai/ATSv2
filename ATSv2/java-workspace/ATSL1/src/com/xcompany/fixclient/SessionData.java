package com.xcompany.fixclient;

import java.io.File;
import java.util.concurrent.atomic.AtomicLong;

import com.xcompany.log.Log;
import com.xcompany.util.Clock;

public class SessionData {
	
	public long getSeqIn() {
//System.out.println("seq in --------- "+inSeq_confirmed);
		return inSeq_confirmed;
	}
	
	public long getSeqOut() {
//System.out.println("seq out              --------- "+outSeq.get());
		return outSeq.get();
	}
	

	private String dataDir;
	
	private long inSeq_confirmed = 0;
	private AtomicLong outSeq = new AtomicLong(1);
	
	private long start;
	private long end;
	
	private boolean started;
	private boolean ended;
	
	private MsgCache inMsg;
	private MsgCache outMsg;
	
	private SeqCache sequence;
	
	private boolean reset;
	
	private boolean error;
	
	public void seqInSet(long seq, long newSeq, String msg) {
		if (inSeq_confirmed+1==seq) {
			inSeq_confirmed = newSeq-1;
			sequence.setIn(inSeq_confirmed);
			inMsg.push(msg.getBytes());
		}
	}
	
	public void messageIn(long seq, String msg) {
		// system will make sure receive all messages
		// if seqnum lower than excepted, system  will send error back
		// if seqnum higher than excepted, system will ask resend missing messages
		if (inSeq_confirmed+1==seq) {
			inSeq_confirmed++;
			sequence.setIn(inSeq_confirmed);
			inMsg.push(msg.getBytes());
		}
	}
	
	public void messageOut(long seq, String msg) {
		// do not log gap fill message or resend message
		if (msg.indexOf("|43=Y|")!=-1)
			return;
		
		if (outSeq.get()==seq) {
			outSeq.incrementAndGet();
			sequence.setOut(outSeq.get());
			outMsg.push(msg.getBytes());
		}
		else {
			// currently we do not resend any message
			// we fill the gap directly
//			if (msg.indexOf("|43=Y|")==-1)  // error
//				System.out.println(outSeq.get()+" - "+seq);
//			else {
//				// possible re-send
//				outMsg.push(msg.getBytes());
//			}
		}
		
	}
	
	public boolean getLogonReset() {
		return !started && reset;
	}
	
	public boolean isStarted() {
		return started;
	}
	
	public void setStarted() {
		started = true;
		sequence.setStartEnd(started, ended);
	}
	public void setEnded() {
		ended = true;
		sequence.setStartEnd(started, ended);
	}
	
	public long toStart(long ct) {
		if (started || ended)
			return -1;
		if (ct<=start)
			return start-ct;
		return 0;
	}
	
	public long toEnd(long ct) {
		if (ended || !started)
			return -1;
		if (ct>=start && ct<=end)
			return end-ct;
		return 0;
	}
	
	public byte[] getSendMsg(long seqnum) {
		return outMsg.getBySeq(seqnum);
	}
	
	public SessionData(String dir, String sender, String target, String protocol) {
		dataDir = dir+File.separator+sender+"-"+target+"-"+protocol+File.separator;
		Log.log("session dir at",dataDir);
		File f = new File(dataDir);
		if (!f.exists()) {
			error = !f.mkdirs();
		}
		if (error || !f.isDirectory())
			error = true;
	}
	
	public boolean init(long startDT, long endDT , boolean reset) {
		Log.log("init:",startDT, endDT, (reset?"reset":"no reset"));
		start = startDT;
		end = endDT;
		
		if (error) return false;
		
		sequence = new SeqCache(dataDir+File.separator+"sequence");
		started = sequence.isStated();
		ended = sequence.isEnded();

		long ct = Clock.getTime();
		
		if (ct<start || !started) {
			reset = true;
		}
		if (!reset) {
			inSeq_confirmed = sequence.getIn();
			outSeq.set(sequence.getOut());
		}
		else {
			started = ended = false;
			sequence.setStartEnd(started, ended);
			sequence.setIn(inSeq_confirmed);
			sequence.setOut(outSeq.get());
			Log.log("Reset seq#  in:",inSeq_confirmed,"out:",outSeq.get());
		}
		this.reset = reset;

		inMsg = new MsgCache(dataDir+File.separator+"msg_in",50000,reset);
		outMsg = new MsgCache(dataDir+File.separator+"msg_out",50000,reset);
		
		
//		System.out.println(start+" "+end+" "+(end-start)+"    "+(end-ct));
		return true;
	}
}
