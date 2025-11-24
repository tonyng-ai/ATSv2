package com.xcompany.fixclient;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;

import com.xcompany.log.Log;
import com.xcompany.util.Clock;

public class SeqCache {

	private FileOutputStream _Outstream=null;
	private String _filename;
	private StringBuilder _strbud = new StringBuilder(512);
	
	private long nextOut = 1;
	private long confirmedIn = 0;
	private int started = 0;
	private int ended = 0;
	
	public SeqCache(String filename) {
        BufferedReader lbr=null;
        String t,k=null;
        try {
            File lfile = new File(filename);
            if (lfile.exists() && lfile.isFile() && lfile.length()>0) {
                lbr = new BufferedReader(new FileReader(lfile));
                while ((t = lbr.readLine())!=null) {
                	k = t;
                }
                lbr.close();
                lfile.delete();
                String[] v = k.split(" ");
                nextOut = Long.parseLong(v[0]);
                confirmedIn = Long.parseLong(v[1]);
                started = Integer.parseInt(v[2]);
                ended = Integer.parseInt(v[3]);
            }
            _Outstream = new FileOutputStream(filename,false);
            push();
        } catch (Exception e) {
        	Log.logException(e,"Error to read/write file", _filename);
            try {
                if (lbr!=null) lbr.close();
            } catch (Exception e1) {
            }
        }
		_filename = filename;
 	
	}
	
	public void setStartEnd(boolean s, boolean e) {
		started = s?1:0;
		ended = e?1:0;
	}
	public long getIn() {
		return confirmedIn;
	}
	public long getOut() {
		return nextOut;
	}
	public boolean isStated() {
		return started>0;
	}
	public boolean isEnded() {
		return ended>0;
	}
	
	
	public void setOut(long out) {
		nextOut = out;
		push();
	}
	public void setIn(long in) {
		confirmedIn = in;
		push();
	}
	
	
	
	private void push () {
        try {
        	_strbud.setLength(0);
        	_strbud.append(nextOut);
        	_strbud.append(" ");
        	_strbud.append(confirmedIn);
        	_strbud.append(" ");
        	_strbud.append(started);
        	_strbud.append(" ");
        	_strbud.append(ended);
        	_strbud.append("\r\n");
            _Outstream.write(_strbud.toString().getBytes());
        } catch (Exception e) {
        	Log.logException(e,"Error to write file", _filename);
        }
		
	}
}
