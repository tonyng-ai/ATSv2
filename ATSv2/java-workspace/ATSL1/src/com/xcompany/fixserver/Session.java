/*
 * Copyright 2015 Philadelphia authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.xcompany.fixserver;

import com.paritytrading.philadelphia.FIXConfig;
import com.paritytrading.philadelphia.FIXConnection;
import com.paritytrading.philadelphia.FIXConnectionStatusListener;
import com.paritytrading.philadelphia.FIXMessage;
import com.paritytrading.philadelphia.FIXMessageListener;
import com.paritytrading.philadelphia.FIXValue;
import com.paritytrading.philadelphia.FIXVersion;
import com.xcompany.msg.MessageCode;

import java.io.IOException;
import java.nio.channels.SocketChannel;

class Session implements FIXMessageListener {

	public static final int MAXFILEDCOUNT = 128;
	public static final int MACFILEDCAP = 512;		// MAX 1024
	public static final String[] FIXVERSTR = {"FIX_4_2","FIXT_1_1"};

	public static int _FixVersion;
	public static  int	_serverPort = 4004;
	public static TestAcceptor _manager;
	
	public static long in_seq = 0;
	public static long out_seq = 1;
	
	// Default setting
    public  static String _BeginString = FIXVersion.FIX_4_2.getBeginString();
    public  static String _SenderCompID  = "FIXSIM";
    public  static String _TargetCompID = "F42Tester";
    public  static int 	_HeartBeat = 30;
    
    public static FIXConfig CONFIG ;
    
    public static void setFixConfig() {
		_FixVersion = _BeginString.equals(MessageCode.FIXVER[0])?0:1;
        FIXConfig.Builder builder = new FIXConfig.Builder()
                .setVersion(Enum.valueOf(FIXVersion.class, FIXVERSTR[_FixVersion]))
                .setSenderCompID(_SenderCompID)
                .setTargetCompID(_TargetCompID)
                .setHeartBtInt(_HeartBeat)
                .setMaxFieldCount(128)
                .setFieldCapacity(512)
                .setRxBufferCapacity(MAXFILEDCOUNT * MACFILEDCAP)
                .setTxBufferCapacity(MAXFILEDCOUNT * MACFILEDCAP)
                .setIncomingMsgSeqNum(in_seq+1)	// sessiondata has confirmed in seq
                .setOutgoingMsgSeqNum(out_seq);
        CONFIG = builder.build();
    }

    private final FIXConnection connection;


    Session(SocketChannel channel) {
        connection = new FIXConnection(channel, CONFIG, this, new FIXConnectionStatusListener() {

            @Override
            public void close(FIXConnection connection, String message) throws IOException {
                connection.close();
            }

            @Override
            public void sequenceReset(FIXConnection connection) {
            	Session.in_seq=0;
            	Session.out_seq=1;
            }

            @Override
            public void tooLowMsgSeqNum(FIXConnection connection, long receivedMsgSeqNum, long expectedMsgSeqNum) {
            }

            @Override
            public void heartbeatTimeout(FIXConnection connection) throws IOException {
                connection.close();
            }

            @Override
            public void reject(FIXConnection connection, FIXMessage message) throws IOException {
            }

            @Override
            public void logon(FIXConnection connection, FIXMessage message) throws IOException {
            	FIXValue reset = message.valueOf(141 );
            	if (reset!=null && reset.asBoolean()) {
                	Session.in_seq=0;
                	Session.out_seq=1;
            	}
                connection.sendLogon(true);
            }

            @Override
            public void logout(FIXConnection connection, FIXMessage message) throws IOException {
                connection.sendLogout();
            }

        });

        _manager.connection = connection;
        
    }

    @Override
    public void message(FIXMessage message) throws IOException {
    	_manager.message(message);
    	
    }

    FIXConnection getConnection() {
        return connection;
    }

	public void log_message_in(long seq, String message, int messagetype) {
		if (in_seq+1==seq) {
			in_seq++;
		}
		else
			FSLog.log("Except in "+(in_seq+1)+"  Got "+seq);
	}

	public void log_message_out(long seq, String message) {
		if (out_seq==seq) {
			out_seq++;
		}
		else {
			FSLog.log("Except out "+(out_seq-1)+"  used "+seq);
			out_seq = seq+1;
		}
	}
	
	public boolean resend_message(long msgSeqNumB, long msgSeqNumE, long currentSeqNum) {
		FSLog.log("gap fill from "+msgSeqNumB+" to "+msgSeqNumE);
		return false;
	}

}
