package com.xcompany.log;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;


public class LogView extends Thread implements LogViewI, ComponentListener,WindowListener, ActionListener {

	JFrame win_;
	JTA area_;
	String[] logs_;
	int head_,tail_,maxsize_,view_,areaHeight_,textHeight_, maxView_;
	ArrayBlockingQueue<String> inputbuffer_;
	JTextField filterstr_,newFilterstr_,searchstr_;
	JScrollPane pane_;
	StringBuffer viewBuffer_ = new StringBuffer();
	JButton setfilter_,pause_,up_,down_,pageup_,pagedown_,newwin_,search_;
	JPanel north_,south_;
	
	String  filter_ = ".*";
	
	boolean live_ = true;
	String title_ = null;
	
	public LogView() {
		maxsize_ = 10000;
		view_ = head_ = tail_ = 0;
		inputbuffer_ = new ArrayBlockingQueue<String>(100);
	}
	
	public LogView(String title) {
		maxsize_ = 10000;
		view_ = head_ = tail_ = 0;
		inputbuffer_ = new ArrayBlockingQueue<String>(100);
		title_ = title;
	}
	
	public void run() {
		logs_ = new String[maxsize_];
		
		win_ = new JFrame();
		if (title_==null)
			win_.setTitle("*");
		else
			win_.setTitle(title_);
		area_ = new JTA();
		pane_ = new JScrollPane(area_);
		pane_.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
		pane_.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		pane_.getHorizontalScrollBar().setPreferredSize(new Dimension(2000,7));
		filterstr_ = new JTextField();
		newFilterstr_ = new JTextField();
		searchstr_ = new JTextField(".*");
		
		setfilter_ = new JButton("Apply");
		setfilter_.addActionListener(this);
		newwin_ = new JButton("New Window");
		newwin_.addActionListener(this);
		search_ = new JButton("Search");
		search_.addActionListener(this);
		up_ = new JButton("Up");
		up_.addActionListener(this);
		down_ = new JButton("Down");
		down_.addActionListener(this);
		pageup_ = new JButton("Page Up");
		pageup_.addActionListener(this);
		pagedown_ = new JButton("Page Down");
		pagedown_.addActionListener(this);
		pause_ = new JButton("View");
		pause_.addActionListener(this);
		
		north_ = new JPanel();
		north_.setLayout(new GridLayout(1, 5));
		north_.add(pause_);
		north_.add(filterstr_);
		north_.add(setfilter_);
		north_.add(newFilterstr_);
		north_.add(newwin_);

		south_ = new JPanel();
		south_.setLayout(new GridLayout(1, 4));
		south_.add(up_);
		south_.add(pageup_);
		south_.add(pagedown_);
		south_.add(down_);
		south_.add(searchstr_);
		south_.add(search_);
		south_.setVisible(false);

		win_.setSize(800,600);
		win_.setLocation(50, 50);
		win_.setLayout(new BorderLayout());
		win_.add(pane_,BorderLayout.CENTER);
		win_.add(north_,BorderLayout.NORTH);
		win_.add(south_,BorderLayout.SOUTH);
		win_.setVisible(true);
		
		win_.addComponentListener(this);
		
		LogMain.register(this);
		win_.addWindowListener(this);
		process();
	}
	
	public void actionPerformed(ActionEvent arg0) {
		Object source = arg0.getSource();
		if (source==pause_) {
			if (live_) {
				live_ = false;
				pause_.setText("@");
				south_.setVisible(true);
				resetsize();
				if (maxView_>2) maxView_ -= 2;
				go_down();
			}
			else {
				pause_.setText("View");
				south_.setVisible(false);
				// reset view_ value
				resetsize();
				if (head_!=tail_) {
					view_ = preidx(tail_);
					for (int i=0;i<maxView_;i++) {
						view_ = preidx(view_);
						if (head_==view_)
							break;
					}
					refresh();
				}
				live_ = true;
			}
		}
		else if (source == up_) {
			go_up();
			refresh();
		}
		else if (source == pageup_) {
			for (int i=0;i<maxView_;i++)
				go_up();
			refresh();
		}
		else if (source == pagedown_) {
			for (int i=0;i<maxView_;i++)
				go_down();
			refresh();
		}
		else if (source == down_) {
			go_down();
			refresh();
		}
		else if (source == search_) {
			String sf = searchstr_.getText();
			SearchResultWin sw = new SearchResultWin(sf);
			if (head_!=tail_) {
				int x = head_;
				while (x!=tail_) {
					if (logs_[x].matches(sf))
						sw.receive(logs_[x]);
					x = nextidx(x);
				}
			}
		}
		else if (source == newwin_) {
			(new LogView(newFilterstr_.getText().trim())).start();
		}
		else if (source == setfilter_) {
			String newfilter = filterstr_.getText().trim();
			if (newfilter.length()==0)
				filter_ = ".*";
			else
				filter_ = newfilter;
		}
		
	}

	private void go_down() {
		if (view_!=tail_ && nextidx(view_)!=tail_) {
			int t = view_;
			for (int i=0;i<maxView_;i++) {
				t = nextidx(t);
				if (t==tail_)
					return;
			}
			view_ = nextidx(view_);
		}
	}

	private void go_up() {
		if (head_!=view_) {
			view_ = preidx(view_);
			refresh();
		}
	}

	private void refresh() {
		int old=area_.getLineCount();
		if (live_) {
			if (head_==tail_ && tail_==view_ && area_.getLineCount()==0) return;
			if (area_.getLineCount()-1 < maxView_) {
				area_.append(logs_[preidx(tail_)]);
				area_.append("\n");
			} else {
				viewBuffer_.setLength(0);
				int loc = view_;
				for (int i = 0; i < maxView_; i++) {
					loc = nextidx(loc);
					viewBuffer_.append(logs_[loc]);
					viewBuffer_.append("\n");
				}
				view_ = nextidx(view_);
				area_.setText(viewBuffer_.toString());
			} 
		}
		else {
			viewBuffer_.setLength(0);
			int loc = view_;
			for (int i = 0; i < maxView_; i++) {
				loc = nextidx(loc);
				if (loc!=tail_) {
					viewBuffer_.append(logs_[loc]);
					viewBuffer_.append("\n");
				}
				else break;
			}
			area_.setText(viewBuffer_.toString());
		}
	}

	private boolean filter(String log) {
		return log.matches(filter_);
	}
	
	private void process() {
		int next=0;
		while(true) {
			try {
				String log;
				try {
					log = inputbuffer_.poll(987654321,TimeUnit.DAYS);
				} catch (Exception e) {
					log = null;
				}
				if (log!=null && filter(log)) {
					next = nextidx(tail_);
					if (next==head_) {
						// full
						if (head_ == view_)
							view_ = nextidx(view_);
						head_ = nextidx(head_);
					}
					logs_[tail_] = log;
					tail_ = next;
					refresh();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
	
	private int nextidx(int a) {
		return (a+1)%maxsize_;
	}
	private int preidx(int a) {
		return (a+maxsize_-1)%maxsize_;
	}
	
	public synchronized void receive(String log) {
		inputbuffer_.add(log);
		
	}

	
	// main window changed
	public void componentHidden(ComponentEvent arg0) {
		
	}

	public void componentMoved(ComponentEvent arg0) {
		
	}

	public void componentResized(ComponentEvent arg0) {
		resetsize();
	}

	private void resetsize() {
		areaHeight_ = area_.getSize().height;
		textHeight_ = area_.getRowHeightX();
		int maxView = areaHeight_/textHeight_;
		if (maxView<maxView_) {
			int red = maxView_ - maxView;
			if (area_.getLineCount()>0) {
				int sk = maxView_ - (area_.getLineCount()-1);
				if (sk<red) {
					for (int i=0;i<red-sk;i++)
						view_ = nextidx(view_);
				}
			}
		}
		maxView_ = maxView;
	}

	public void componentShown(ComponentEvent arg0) {
		
	}

	public void windowActivated(WindowEvent arg0) {
		
	}

	public void windowClosed(WindowEvent arg0) {
		
	}

	public void windowClosing(WindowEvent arg0) {
		LogMain.deregister(this);
	}

	public void windowDeactivated(WindowEvent arg0) {
		
	}

	public void windowDeiconified(WindowEvent arg0) {
		
	}

	public void windowIconified(WindowEvent arg0) {
		
	}

	public void windowOpened(WindowEvent arg0) {
	}

}
