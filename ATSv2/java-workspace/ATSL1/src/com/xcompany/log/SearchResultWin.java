package com.xcompany.log;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class SearchResultWin extends JFrame {

	JTextArea text_;
	
	public SearchResultWin(String title) {
		setTitle(title);
		setSize(800,600);
		setLayout(new BorderLayout());
		text_ = new JTextArea();
		add(new JScrollPane(text_),BorderLayout.CENTER);
		setVisible(true);
	}
	
	public void receive(String str) {
		text_.append(str);
		text_.append("\n");
	}
}
