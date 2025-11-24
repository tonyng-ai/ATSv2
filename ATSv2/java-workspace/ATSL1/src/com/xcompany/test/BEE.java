package com.xcompany.test;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.xcompany.msg.MessageCode;
import com.xcompany.util.Clock;


public class BEE extends Thread implements WindowListener, ActionListener{
	
	private BETest tester;
	private static Random random = new Random();
	
	public void setTester(BETest t) {
		tester = t;
	}
	
	public void run() {
		
	}
	
	
	public void readytoorder() {
		neword.setEnabled(true);
		changeord.setEnabled(true);
		cancelord.setEnabled(true);
	}

	public void actionPerformed(ActionEvent arg0) {
		Object source = arg0.getSource();
		if (source==settu) {
			int tui = Integer.parseInt(tuid.getText().trim());
			symbol.setText(tester.TUs.get(tui)._symbol);
		}
		else if (source==neword) {
			OD od = new OD();
			od._orderID = Long.parseLong(orderid.getText().trim());
			od._underlyingType = MessageCode._code_map_.get(underlaying.getText().trim());
			od._quantity = Double.parseDouble(quanitity.getText().trim());
			od._price = Double.parseDouble(price.getText().trim());
			od._auxprice = Double.parseDouble(auxprince.getText().trim());
			od._currency = currency.getText().trim();
			od._buysell = MessageCode._code_map_.get(buysell.getText().trim());
			od._orderType = MessageCode._code_map_.get(ordertype.getText().trim());
			od._futureDay = Integer.parseInt(futureday.getText().trim());
			od._exchangeName = exchange.getText().trim();
			od._pcFlag = Integer.parseInt(pcflag.getText().trim());
			od._parentChildKey = Long.parseLong(pckey.getText().trim());
			od._range = Double.parseDouble(range.getText().trim());
			od._baseTime= Clock.getTime();
			od._expireTime = Integer.parseInt(expire.getText().trim());
			if (tester.placeOrder(Integer.parseInt(tuid.getText().trim()), od)) {
				// successful order
				orderid.setText(""+random.nextInt(1000));
			}
			else {
				
			}
			
		}
		else if (source==changeord) {
			OD od = new OD();
			od._orderID = Long.parseLong(orderid.getText().trim());
			od._underlyingType = MessageCode._code_map_.get(underlaying.getText().trim());
			od._quantity = Double.parseDouble(quanitity.getText().trim());
			od._price = Double.parseDouble(price.getText().trim());
			od._auxprice = Double.parseDouble(auxprince.getText().trim());
			od._expireTime = Integer.parseInt(expire.getText().trim());
			if (tester.replaceOrder(Integer.parseInt(tuid.getText().trim()), od)) {
				// successfully change
			}
			else {
				
			}
		
		}
		else if (source==cancelord) {
			OD od = new OD();
			od._orderID = Long.parseLong(orderid.getText().trim());
			od._underlyingType = MessageCode._code_map_.get(underlaying.getText().trim());
			if (tester.cancelOrder(Integer.parseInt(tuid.getText().trim()), od)) {
				// successfully cancel
			}
			else {
				
			}
			
		}
		else if (source==checkorder) {
			
		}
		else if (source==saveorder) {
			BETest.saveOrderToFile();
		}
		else if (source==loadorder) {
			BETest.loadOrderFromFile();
			loadorder.setEnabled(false);
		}
		else if (source==startbe) {
			startbe.setEnabled(false);
			String ipp = ipport.getText().trim();
			String[] it = ipp.split(":");
			BETest.beestart(it[0], Integer.parseInt(it[1]), Integer.parseInt(selfid.getText().trim()),
					Integer.parseInt(sysid.getText().trim()),cfgdir.getText().trim());
		}
		else if (source==listtu) {
			StringBuffer sb = new StringBuffer();
			for (int i=0;i<BETest.TUs.size();i++) {
				sb.append(i+"> ");
				sb.append(BETest.TUs.get(i).toString());
				sb.append("\n");
				
			}
			tus.setText(sb.toString());
		}
		else if (source==listorder) {
			StringBuffer sb = new StringBuffer();
			for (int i=0;i<BETest.orders.size();i++) {
				sb.append(i+"> ");
				sb.append(BETest.orders.get(i).toListString());
				sb.append("\n");
				
			}
			orders.setText(sb.toString());
			
		}
		
	}
	
	
	JFrame win_;
	JTextArea tus,orders;
	JScrollPane pane_TU,pane_Order;
	JPanel north,east,west,center;
	JTextField sysid,selfid,ipport,cfgdir,checkoid,symbol;
	JTextField tuid,orderid,underlaying,quanitity,price,auxprince,currency;
	JTextField buysell,ordertype,exchange,futureday,pcflag,pckey,range,expire;
	JButton saveorder,listtu,listorder,neword,changeord,cancelord,checkorder;
	JButton startbe, loadorder,settu;

	public void cGUI(String title, String ip, String sysidx) {
		win_ = new JFrame();
		win_.setTitle(title);
		win_.setSize(1000,600);
		win_.setLocation(50, 500);
		win_.setLayout(new BorderLayout());
		
		tus = new JTextArea();
		pane_TU = new JScrollPane(tus);
		pane_TU.setPreferredSize(new Dimension(1000,100));
		orders = new JTextArea();
		pane_Order = new JScrollPane(orders);
		center = new JPanel();
		center.setLayout(new BorderLayout());
		//center = cPanel(2, 1);
		center.add(pane_TU,BorderLayout.NORTH);
		center.add(pane_Order,BorderLayout.CENTER);
		win_.add(center,BorderLayout.CENTER);
		
		north = new JPanel();
		north.setLayout(new GridLayout(1,10));
		selfid = cTF("120",north,"Self ID");
		sysid = cTF(sysidx,north,"SYS ID");
		ipport = cTF(ip+":19713",north,"IP:Port");
		cfgdir = cTF(".",north,"Configure");
		loadorder = cB(north,"Load");
		startbe = cB(north,"Start");
		win_.add(north,BorderLayout.NORTH);
		
		orderpan();
		functionpan();
		
		win_.addWindowListener(this);
		win_.setVisible(true);
	}
	
	private void orderpan() {
		JPanel op = cPanel(16,2);
		tuid = cTF("0");
		op.add(tuid);
		settu = cB(op,"Get TU Info");
		symbol = cTF("",op,"Symbol");
		orderid = cTF(""+random.nextInt(1000),op,"Order ID");
		underlaying = cTF("STK",op,"Underlying");
		quanitity = cTF("2.5",op,"Quantity");
		price = cTF("12.5",op,"Price");
		auxprince = cTF("0",op,"Aux price");
		currency = cTF("USD",op,"Currency");
		buysell = cTF("BUY",op,"BuySell");
		ordertype = cTF("MKT",op,"Order Type");
		exchange = cTF("ANY",op,"Exchange");
		futureday = cTF("1",op,"Future Day");
		pcflag = cTF("0",op,"Parent Child");
		pckey = cTF("0",op,"PC Key");
		range = cTF("0.01",op,"Range");
		expire = cTF("600",op,"Expriation");
		win_.add(op,BorderLayout.WEST);
	}
	
	private void functionpan() { 
		JPanel fun = cPanel(10,1);
		listtu = cB(fun,"List TU");
		listorder = cB(fun,"List Order");
		neword = cB(fun,"New Order");
		neword.setEnabled(false);
		changeord = cB(fun,"Change Order");
		changeord.setEnabled(false);
		cancelord = cB(fun,"Cancel Order");
		cancelord.setEnabled(false);
		checkoid = cTF("");
		fun.add(checkoid);
		checkorder = cB(fun,"Set Order");
		saveorder = cB(fun,"Save Order");
		win_.add(fun,BorderLayout.EAST);
	}
	
	public void windowActivated(WindowEvent arg0) {
		
	}

	public void windowClosed(WindowEvent arg0) {
		
	}

	public void windowClosing(WindowEvent arg0) {
		
	}

	public void windowDeactivated(WindowEvent arg0) {
		
	}

	public void windowDeiconified(WindowEvent arg0) {
		
	}

	public void windowIconified(WindowEvent arg0) {
		
	}

	public void windowOpened(WindowEvent arg0) {
		
	}
	
	private JButton cB(JPanel own, String label) {
		JButton jb = new JButton(label);
		own.add(jb);
		jb.addActionListener(this);
		return jb;
	}
	
	private JTextField cTF(String defaultstr, JPanel own, String label) {
		JLabel lab = new JLabel(label+"  ", SwingConstants.RIGHT);
		own.add(lab);
		JTextField tf = new JTextField(defaultstr);
		own.add(tf);
		return tf;
	}
	private JTextField cTF(String defaultstr) {
		JTextField tf = new JTextField(defaultstr);
		return tf;
	}
	
	private JPanel cPanel(int row, int col) {
		JPanel p = new JPanel();
		p.setLayout(new GridLayout(row,col));
		return p;
	}

}
