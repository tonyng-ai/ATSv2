package com.xcompany.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.util.concurrent.ConcurrentHashMap;

import com.xcompany.log.Log;

public class NVHT {
	
	private ConcurrentHashMap<String,String> map = new ConcurrentHashMap<String,String>(25000);
	private FileOutputStream _Outstream=null;
	private String _filename;
	private StringBuilder _strbud = new StringBuilder(512);
	
	public NVHT(String filename, long lifetime) {
        BufferedReader lbr=null;
        long time, ct = Clock.getTime();
        String t,k,v;
        try {
            File lfile = new File(filename);
            if (lfile.exists() && lfile.isFile() && lfile.length()>0) {
                if (lfile.renameTo(new File(filename+".bak"))) {
	                _Outstream = new FileOutputStream(filename,false);
	                lbr = new BufferedReader(new FileReader(lfile));
	                while ((t = lbr.readLine())!=null) {
	                	k = lbr.readLine();
	                	v = lbr.readLine();
	                	time = Long.parseLong(t);
	                	if (time>0) {
							if (time + lifetime > ct) {
								map.put(k, v);
								log(time, k, v);
							} 
						}
	                	else {
	                		map.remove(k);
	                	}
	                }
	                lbr.close();
	                lfile.delete();
	            }
	            else {
	            	Log.log("Cannot reload file ",filename);
	                _Outstream = new FileOutputStream(filename,false);
	            }
            }
            else 
                _Outstream = new FileOutputStream(filename,false);
        } catch (Exception e) {
        	Log.logException(e,"Error to read file", _filename);
            try {
                if (lbr!=null) lbr.close();
            } catch (Exception e1) {
            }
        }
		_filename = filename;
 	
	}
	
	private void log(long time, String k, String v) {
        try {
        	_strbud.setLength(0);
        	_strbud.append(time);
        	_strbud.append("\r\n");
        	_strbud.append(k);
        	_strbud.append("\r\n");
        	_strbud.append(v);
        	_strbud.append("\r\n");
            _Outstream.write(_strbud.toString().getBytes());
        } catch (Exception e) {
        	Log.logException(e,"Error to write file", _filename);
        }
		
	}
	
	public void put(String k, String v) {
		log(Clock.getTime(),k,v);
		map.put(k, v);
	}
	
	public String get(String k) {
		return map.get(k);
	}
	
	public void delete(String k) {
		log(0,k,"Deleted");
		map.remove(k);
	}
}
