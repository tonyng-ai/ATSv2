package com.xcompany.fixserver;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.File;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class Controller extends Thread implements  WindowListener, ActionListener {
	private static DatagramSocket socket_;
	private static DatagramPacket packet_;
    private static byte[] sendbuf_ = new byte[1500];
    private static int senddatalen = 0;
	private static int serverPort = 19713;
	private static InetAddress toIP_;
	
	
	static boolean gui=false;
	static boolean server=true;
	static String[] serverargs;
	static String logfilename = null;
	
	public static void main(String[] args) {
		if (args.length<2) {
			System.out.println("Control Only: \t\t<server_IP> <port>");
			System.out.println("Server Only:  \t\t<runtime-data-directory> <sessionn-cfg> [<ms-time(TRUE/false)>]");
			System.out.println("Control and Server:\t<server_IP> <port> <runtime-data-directory> <sessionn-cfg> [<ms-time(TRUE/false)>]");
			return;
		}
		try {
			serverPort = Integer.parseInt(args[1]);
			toIP_ = InetAddress.getByName(args[0]);
			gui=true;
			if (args.length==2) {
				// get here gui only
				server = false;
			}
			else {
				// gui and server
				serverargs = new String[args.length-2];
				for (int i=0;i<serverargs.length;i++)
					serverargs[i] = args[i+2];
				logfilename = serverargs[0]+File.separator+"FixServerLog.log";
			}
		} catch (Exception e) {
			// get here server only
			serverargs = new String[args.length];
			for (int i=0;i<serverargs.length;i++)
				serverargs[i] = args[i];
			logfilename = serverargs[0]+File.separator+"FixServerLog.log";
		}
		if (gui)
			(new Controller()).start();
		if (server) {
			FixS.main(serverargs);
		}
	}

	public static void send() {
		packet_.setAddress(toIP_);
		packet_.setPort(serverPort);
		packet_.setData(sendbuf_,0,senddatalen);
		packet_.setLength(senddatalen);
	    try {
			socket_.send(packet_);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// market  ask/bid  symbol price  volume 
	// set autocancel on/off
	// set autoreplace on/off
	// set autoack on/off
	// orderrej  tag37 cancel/replace text-reason
	// mesrej  RefSeqNum SessionRejectReason RefMsgType RefTagID text-reason
	// ack  tag11 
	//set order status X tag37 end/cont
	public void run() {
		try {
			socket_ = new DatagramSocket();
			packet_ = new DatagramPacket(sendbuf_,sendbuf_.length);
		} catch (Exception e) {
			e.printStackTrace();
			return;
		}
		
		win_ = new JFrame();
		win_.setTitle("FIX Server Controller");
		
		String s1[] = { "Ask", "Bid"}; 
		  
        askbid = new JComboBox(s1); 
 		symbolstr = new JTextField("GOOG");
 		pricestr = new JTextField("234.5");
 		volumestr = new JTextField("1234");
 		tag11 = new JTextField("");
 		tag37 = new JTextField("");
 		resendBeg = new JTextField("ReSend Begin Seq#");
 		resendEnd = new JTextField("ReSend End Seq#");
 		orderstatus = new JTextField("");
		String s2[] = { "Cancel", "Replace"}; 
        corr = new JComboBox(s2); 
		tag58 = new JTextField("");
		
		center_ = new JPanel();
		center_.setLayout(new GridLayout(12, 2));
		center_.add(new JLabel("Market    ",JLabel.RIGHT));
		center_.add(askbid);
		center_.add(new JLabel("Symbol    ",JLabel.RIGHT));
		center_.add( symbolstr);
		center_.add(new JLabel("Price    ",JLabel.RIGHT));
		center_.add( pricestr);
		center_.add(new JLabel("Volume    ",JLabel.RIGHT));
		center_.add( volumestr);
		
		autoMKT = new JButton("Turn on Auto Market Data");
		autoMKT.addActionListener(this);
		center_.add(autoMKT);
		center_.add(new JLabel("    ",JLabel.RIGHT));
		center_.add(new JLabel(logfilename==null?"   ":"Server Log at "+logfilename));
		center_.add(new JLabel("   "));
		
		center_.add(new JLabel("Reject type    ",JLabel.RIGHT));
		center_.add( corr);
		center_.add(new JLabel("Reason    ",JLabel.RIGHT));
		center_.add( tag58);
		center_.add(new JLabel("Tag37    ",JLabel.RIGHT));
		center_.add( tag37);
		center_.add(new JLabel("Order Status    ",JLabel.RIGHT));
		center_.add( orderstatus);
		center_.add(new JLabel("Tag 11    ",JLabel.RIGHT));
		center_.add( tag11);
		center_.add( resendBeg);
		center_.add( resendEnd);
	
		market_ = new JButton("Market Data");
		market_.addActionListener(this);
		
		east_ = new JPanel();
		east_.setLayout(new GridLayout(12, 1));
		east_.add(market_);

		autocancelon = new JButton("Set Auto Cancel ON");
		autocancelon.addActionListener(this);
		autocanceloff = new JButton("Set Auto Cancel OFF");
		autocanceloff.addActionListener(this);
		autoreplaceon = new JButton("Set Auto Replace ON");
		autoreplaceon.addActionListener(this);
		autoreplaceoff = new JButton("Set Auto Replace OFF");
		autoreplaceoff.addActionListener(this);
		autoackon = new JButton("Set Auto Confirm ON");
		autoackon.addActionListener(this);
		autoackoff = new JButton("Set Auto Confirm Off");
		autoackoff.addActionListener(this);
		east_.add(autocancelon);
		east_.add(autocanceloff);
		east_.add(autoreplaceon);
		east_.add(autoreplaceoff);
		east_.add(autoackon);
		east_.add(autoackoff);
		rejectorder = new JButton("Reject Order");
		rejectorder.addActionListener(this);
		east_.add(rejectorder);
		setorderstatus = new JButton("Set Order Status");
		setorderstatus.addActionListener(this);
		east_.add(setorderstatus);
		setorderstatusend = new JButton("Set Order Final Status");
		setorderstatusend.addActionListener(this);
		east_.add(setorderstatusend);
		ackorder = new JButton("Confirm an Order");
		ackorder.addActionListener(this);
		east_.add(ackorder);
		resend = new JButton("Require ReSend");
		resend.addActionListener(this);
		east_.add(resend);

		
		win_.setSize(800,600);
		win_.setLocation(50, 50);
		win_.setLayout(new BorderLayout());
	//	win_.add(pane_,BorderLayout.CENTER);
		win_.add(center_,BorderLayout.CENTER);
		win_.add(east_,BorderLayout.EAST);
		win_.setVisible(true);
				
		win_.addWindowListener(this);
		
		// for automktdata
		while (true) {
			try {
				if (automktdata) {
					String data = "market " + askbid.getSelectedItem().toString().toLowerCase() + " "
							+ symbolstr.getText().trim() + " " + pricestr.getText().trim() + " "
							+ volumestr.getText().trim();
					senddatalen = data.length();
					sendbuf_ = data.getBytes();
					send();
				}
				Thread.sleep(2000);
			} catch (InterruptedException e) {
			}
		}
	}
	
	boolean automktdata = false;
	
	JFrame win_;
	JButton autoMKT,market_,autocancelon,autocanceloff,autoreplaceon,autoreplaceoff,autoackon,autoackoff;
	JButton rejectorder,setorderstatus,setorderstatusend,ackorder,resend;
	JPanel center_,east_;
	JTextField symbolstr,pricestr,volumestr,orderstatus,tag37,tag11,tag58,resendBeg,resendEnd;
	JComboBox askbid,corr;
	
	@Override
	public void actionPerformed(ActionEvent arg0) {
		Object source = arg0.getSource();
		if (source==market_) {
			String data = "market "+askbid.getSelectedItem().toString().toLowerCase()+" "+
					symbolstr.getText().trim()+" "+pricestr.getText().trim()+" "+volumestr.getText().trim();
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==autoMKT) {
			if (automktdata) {
				automktdata = false;
				autoMKT.setText("Turn off Auto Market Data");
			}
			else {
				automktdata = true;
				autoMKT.setText("Turn on Auto Market Data");
			}
		}
		else if (source==autocancelon) {
			String data = "set autocancel on";
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==autocanceloff) {
			String data = "set autocancel off";
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==autoreplaceon) {
			String data = "set autoreplace on";
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==autoreplaceoff) {
			String data = "set autoreplace off";
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==autoackon) {
			String data = "set autoack on";
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==autoackoff) {
			String data = "set autoack off";
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==rejectorder) {
			String data = "orderrej "+tag37.getText().trim()+" "+corr.getSelectedItem().toString().toLowerCase()+" "+tag58.getText().trim();
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==setorderstatus) {
			String data = "set order status "+orderstatus.getText().trim()+" "+tag37.getText().trim()+" cont";
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==setorderstatusend) {
			String data = "set order status "+orderstatus.getText().trim()+" "+tag37.getText().trim()+" end";
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==ackorder) {
			String data = "ack "+tag11.getText().trim();
			senddatalen = data.length();
			sendbuf_ = data.getBytes();
			System.out.println(data);
			send();
		}
		else if (source==resend) {
			int beg=0;
			int end=0;
			try {
				beg = Integer.parseInt(resendBeg.getText().trim());
				end = Integer.parseInt(resendEnd.getText().trim());
				if (end>beg || end==0) {
					String data = "resend " + beg + " " + end;
					senddatalen = data.length();
					sendbuf_ = data.getBytes();
					System.out.println(data);
					send();
				}
			} catch (NumberFormatException e) {
				e.printStackTrace();
			}
		}
	}

	@Override
	public void windowActivated(WindowEvent arg0) {
		
	}

	@Override
	public void windowClosed(WindowEvent arg0) {
		
	}

	@Override
	public void windowClosing(WindowEvent arg0) {
		
	}

	@Override
	public void windowDeactivated(WindowEvent arg0) {
		
	}

	@Override
	public void windowDeiconified(WindowEvent arg0) {
		
	}

	@Override
	public void windowIconified(WindowEvent arg0) {
		
	}

	@Override
	public void windowOpened(WindowEvent arg0) {
		
	}

	
	
	
}
