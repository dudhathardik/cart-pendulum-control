package prjgui;

import info.monitorenter.gui.chart.Chart2D;
import info.monitorenter.gui.chart.IAxis;
import info.monitorenter.gui.chart.ITrace2D;
import info.monitorenter.gui.chart.traces.Trace2DSimple;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JScrollPane;

import java.awt.BorderLayout;

import javax.swing.JTextPane;
import javax.swing.JPanel;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.SpringLayout;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

import java.awt.FlowLayout;import java.awt.GridBagLayout;
import java.io.*;
import java.text.DecimalFormat;
import java.util.Locale;

import javax.swing.border.EtchedBorder;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JComboBox;
import javax.swing.JRadioButton;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JToggleButton;

// import prjgui.SerialNetw;


public class FpgaCtrlF {

	private JFrame FG_frame;
	private JTextField cmd_textField;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
        SerialNetw.initSerialNetw();
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					FpgaCtrlF window = new FpgaCtrlF();
					window.FG_frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public FpgaCtrlF() {
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		FG_frame = new JFrame();
		FG_frame.setTitle("Cart-Pendulm Control");
		FG_frame.setBounds(100, 100, 1000, 600);
		FG_frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		SpringLayout springLayout = new SpringLayout();
		FG_frame.getContentPane().setLayout(springLayout);
		
		JPanel Cmd_panel = new JPanel();
		springLayout.putConstraint(SpringLayout.NORTH, Cmd_panel, -45, SpringLayout.SOUTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, Cmd_panel, 10, SpringLayout.WEST, FG_frame.getContentPane());
		Cmd_panel.setBorder(new EtchedBorder(EtchedBorder.LOWERED, null, null));
		FlowLayout flowLayout = (FlowLayout) Cmd_panel.getLayout();
		flowLayout.setHgap(10);
		flowLayout.setAlignment(FlowLayout.LEFT);
		springLayout.putConstraint(SpringLayout.SOUTH, Cmd_panel, -10, SpringLayout.SOUTH, FG_frame.getContentPane());
		FG_frame.getContentPane().add(Cmd_panel);
		
		JScrollPane scrollPane = new JScrollPane();
		springLayout.putConstraint(SpringLayout.NORTH, scrollPane, 143, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, scrollPane, 10, SpringLayout.WEST, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.SOUTH, scrollPane, -6, SpringLayout.NORTH, Cmd_panel);
		
		JLabel lblNewLabel = new JLabel("cmd>> ");
		lblNewLabel.setHorizontalAlignment(SwingConstants.LEFT);
		Cmd_panel.add(lblNewLabel);
		
		cmd_textField = new JTextField();
		cmd_textField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				CommandHandler(cmd_textField.getText());
				cmd_textField.setText("");
			}
		});
		Cmd_panel.add(cmd_textField);
		cmd_textField.setColumns(61);
		FG_frame.getContentPane().add(scrollPane);
		
		Gr_panel = new JPanel();
		springLayout.putConstraint(SpringLayout.NORTH, Gr_panel, 143, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, Gr_panel, 175, SpringLayout.WEST, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.SOUTH, Gr_panel, -10, SpringLayout.NORTH, Cmd_panel);
		springLayout.putConstraint(SpringLayout.EAST, scrollPane, -6, SpringLayout.WEST, Gr_panel);
		springLayout.putConstraint(SpringLayout.EAST, Cmd_panel, 0, SpringLayout.EAST, Gr_panel);
		
		JButton clcButton = new JButton("clc");
		Cmd_panel.add(clcButton);
		springLayout.putConstraint(SpringLayout.SOUTH, clcButton, -33, SpringLayout.SOUTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.EAST, clcButton, 0, SpringLayout.EAST, FG_frame.getContentPane());
		clcButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				CommandHandler("clc");
			}
		});
		
		
		springLayout.putConstraint(SpringLayout.EAST, Gr_panel, -159, SpringLayout.EAST, FG_frame.getContentPane());
//		Gr_panel.setBorder(new EtchedBorder(EtchedBorder.LOWERED, null, null));
		tout_textPane = new JTextPane();
		tout_textPane.setEditable(false);
		scrollPane.setViewportView(tout_textPane);
		FG_frame.getContentPane().add(Gr_panel);
		
		
		// com port selection label text
		JLabel comPortLbl = new JLabel("COM Port selection");
		springLayout.putConstraint(SpringLayout.NORTH, comPortLbl, 4, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, comPortLbl, 10, SpringLayout.WEST, FG_frame.getContentPane());
		FG_frame.getContentPane().add(comPortLbl);
		// com port selection text field
		JComboBox comPortField = new JComboBox();
		comPortField.setEditable(true);
		springLayout.putConstraint(SpringLayout.NORTH, comPortField, 20, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, comPortField, 10, SpringLayout.WEST, FG_frame.getContentPane());
		
		/*
		 * Combo box for selecting COM port of device 
		 */
		comPortField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JComboBox cb = (JComboBox)e.getSource();
				port = (String)cb.getSelectedItem();
		        //PrintTxtWin("Test Combo Box Selection Detected " + port, 4, true);
			}
		});
		comPortField.setModel(new DefaultComboBoxModel(new String[] {"Select COM port", "COM1", "COM5"}));	
   	
		
		FG_frame.getContentPane().add(comPortField);
		
		
		// connect radio button
		JRadioButton radioConnect = new JRadioButton("Connect");
		springLayout.putConstraint(SpringLayout.WEST, radioConnect, 123, SpringLayout.WEST, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.EAST, comPortField, -4, SpringLayout.WEST, radioConnect);
		springLayout.putConstraint(SpringLayout.NORTH, radioConnect, 0, SpringLayout.NORTH, comPortField);
		
		/*
		 * Radio button for connecting the device
		 */
		buttonGroup.add(radioConnect);
		radioConnect.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				if(port == "Select COM port" || port == null ) {
					PrintTxtWin("*** select COM port", 3, true);	
					buttonGroup.clearSelection();
				}
				else 
				{
					//Send command to connect device on selected com port
					PrintTxtWin("*** select port: " + port, 3, true);
					CommandHandler("conn " + port);
						
				}
			}
		});
		
		FG_frame.getContentPane().add(radioConnect);
		
		
		// dis-connect radio button
		JRadioButton radioDisConnect = new JRadioButton("Disconnect");
		springLayout.putConstraint(SpringLayout.NORTH, radioDisConnect, 0, SpringLayout.NORTH, comPortField);
		springLayout.putConstraint(SpringLayout.WEST, radioDisConnect, 6, SpringLayout.EAST, radioConnect);
		
		/*
		 * Radio button for disconnecting the device
		 */
		buttonGroup.add(radioDisConnect);
		radioDisConnect.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if(port == "Select COM port" || port == null ) {
					PrintTxtWin("*** COM port is not selected", 3, true);	
					buttonGroup.clearSelection();
					
				}
				else {
				PrintTxtWin("*** Disconnect: " + port, 3, true);
				CommandHandler("disconn");
				}
			}
		});
		
		FG_frame.getContentPane().add(radioDisConnect);
		

		// Initialization button (referencing button)
		JButton refBtn = new JButton("Referencing");
		springLayout.putConstraint(SpringLayout.NORTH, refBtn, 0, SpringLayout.NORTH, comPortField);
		springLayout.putConstraint(SpringLayout.WEST, refBtn, 19, SpringLayout.EAST, radioDisConnect);
		
		refBtn.addActionListener(new ActionListener() {
		    @Override
		    public void actionPerformed(ActionEvent arg0) {
		        PrintTxtWin("Referencing Initialization", 4, true);	
		        CommandHandler(".Ref");
		      
		     
		    }
		});
		
		FG_frame.getContentPane().add(refBtn);
		
		
		// start controlling button
		JButton startCtrlBtn = new JButton("Start Control");
		springLayout.putConstraint(SpringLayout.NORTH, startCtrlBtn, 0, SpringLayout.NORTH, comPortField);
		springLayout.putConstraint(SpringLayout.WEST, startCtrlBtn, 6, SpringLayout.EAST, refBtn);
		
		startCtrlBtn.addActionListener(new ActionListener() {
		public void actionPerformed(ActionEvent e) {
		}
		});
		startCtrlBtn.addActionListener(new ActionListener() {
		    @Override
		    public void actionPerformed(ActionEvent arg0) {
		        //PrintTxtWin("Test Start Control Mouse Click Detected", 4, true);
		        PrintTxtWin("command sent : .cntrl " + pos_scaled, 5, true);
		        CommandHandler(".cntrl " + pos_scaled);
		       // txtOperatingMode.setText("Controller On");
		       //Led.setBackground(Color.GREEN.darker());
		        refPosTextField.setEnabled(true);
		    }
		});
		FG_frame.getContentPane().add(startCtrlBtn);
		
		
		// stop controlling button
		JButton stopCtrlBtn = new JButton("Stop Control");
		
		springLayout.putConstraint(SpringLayout.NORTH, stopCtrlBtn, 0, SpringLayout.NORTH, comPortField);
		springLayout.putConstraint(SpringLayout.WEST, stopCtrlBtn, 6, SpringLayout.EAST, startCtrlBtn);
		stopCtrlBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				refPosTextField.setEnabled(false);
				CommandHandler(".stop");
//				 PrintTxtWin("command sent : stop ", 4, true);
			}
		});
		
		FG_frame.getContentPane().add(stopCtrlBtn);
		
		// reference position label text
		JLabel refPosLbl = new JLabel("Reference pos.:");
		springLayout.putConstraint(SpringLayout.NORTH, refPosLbl, 4, SpringLayout.NORTH, comPortField);
		springLayout.putConstraint(SpringLayout.WEST, refPosLbl, 33, SpringLayout.EAST, stopCtrlBtn);
		FG_frame.getContentPane().add(refPosLbl);
		// reference position text field
		refPosTextField = new JTextField();
		springLayout.putConstraint(SpringLayout.NORTH, refPosTextField, 0, SpringLayout.NORTH, comPortField);
		springLayout.putConstraint(SpringLayout.WEST, refPosTextField, 16, SpringLayout.EAST, refPosLbl);
		FG_frame.getContentPane().add(refPosTextField);
		refPosTextField.setColumns(10);
		
//		/*
//		 * Input Text Box for reference position input
//		 */
		refPosTextField.setEnabled(false);
		refPosTextField.addActionListener(new ActionListener() {
		public void actionPerformed(ActionEvent arg0) {
		try {
		pos = Integer.parseInt(refPosTextField.getText());
		//Restrict input reference position value from -56 to +56
		if(pos<-56 || pos > 56) {
		PrintTxtWin("*** insert integer value between -56 to +56", 3, true);
		refPosTextField.setText("");
		} else {
//		slider.setValue(pos);
		//Scale the input reference position according to controller fixed-point requirement
		pos_scaled = (short) (pos*(Math.pow(2, 14))/100);
		PrintTxtWin("*** pos_scaled : " + pos_scaled, 3, true);
		}
		} catch (Exception e) {
		//Catch exception such as if anything apart from integer is entered
		PrintTxtWin("*** insert integer value between -56 to +56", 3, true);
		refPosTextField.setText("");
		}
		}
		});
		
		
		// cart velocity label text
		JLabel cartVelLbl = new JLabel("Cart Velocity(m/s)");
		springLayout.putConstraint(SpringLayout.NORTH, cartVelLbl, 55, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, cartVelLbl, 140, SpringLayout.NORTH, FG_frame.getContentPane());
		FG_frame.getContentPane().add(cartVelLbl);
		// cart velocity text field
		cartVelTextField = new JTextField();
		springLayout.putConstraint(SpringLayout.NORTH, cartVelTextField, 75, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, cartVelTextField, 140, SpringLayout.NORTH, FG_frame.getContentPane());
		FG_frame.getContentPane().add(cartVelTextField);
		cartVelTextField.setEditable(false);
		cartVelTextField.setColumns(10);
		
	
		// cart position text field
		cartPosTextField = new JTextField();
		springLayout.putConstraint(SpringLayout.NORTH, cartPosTextField, 75, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, cartPosTextField, 10, SpringLayout.NORTH, FG_frame.getContentPane());
		cartPosTextField.setColumns(10);
		cartPosTextField.setEditable(false);
		FG_frame.getContentPane().add(cartPosTextField);
		// cart position label text
		JLabel cartPosLbl = new JLabel("Cart Position(m)");
		springLayout.putConstraint(SpringLayout.NORTH, cartPosLbl, 55, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, cartPosLbl, 10, SpringLayout.NORTH, FG_frame.getContentPane());
		FG_frame.getContentPane().add(cartPosLbl);
		
		
		// pendulum angle text field
		pendAngTextField = new JTextField();
		springLayout.putConstraint(SpringLayout.NORTH, pendAngTextField, 75, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, pendAngTextField, 270, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.EAST, pendAngTextField, 0, SpringLayout.EAST, refBtn);
		pendAngTextField.setColumns(10);
		pendAngTextField.setEditable(false);
		FG_frame.getContentPane().add(pendAngTextField);
		// pendulum angle text
		JLabel pendAngLbl = new JLabel("Pendulum  Angel(deg)");
		springLayout.putConstraint(SpringLayout.NORTH, pendAngLbl, 55, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, pendAngLbl, 270, SpringLayout.NORTH, FG_frame.getContentPane());
		FG_frame.getContentPane().add(pendAngLbl);
		
		
		// pendulum velocity text field
		pendVelTextField = new JTextField();
		springLayout.putConstraint(SpringLayout.NORTH, pendVelTextField, 75, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, pendVelTextField, 430, SpringLayout.NORTH, FG_frame.getContentPane());
		pendVelTextField.setColumns(10);
		pendVelTextField.setEditable(false);
		FG_frame.getContentPane().add(pendVelTextField);
		// pendulum velocity label text
		JLabel pendVelLbl = new JLabel("Pendulum Velocity(deg/s)");
		springLayout.putConstraint(SpringLayout.EAST, pendVelTextField, 0, SpringLayout.EAST, pendVelLbl);
		springLayout.putConstraint(SpringLayout.NORTH, pendVelLbl, 55, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, pendVelLbl, 430, SpringLayout.NORTH, FG_frame.getContentPane());
		FG_frame.getContentPane().add(pendVelLbl);
		
		
		JLabel forceLbl = new JLabel("Force");
		springLayout.putConstraint(SpringLayout.NORTH, forceLbl, 12, SpringLayout.SOUTH, stopCtrlBtn);
		springLayout.putConstraint(SpringLayout.WEST, forceLbl, 14, SpringLayout.EAST, pendVelLbl);
		FG_frame.getContentPane().add(forceLbl);
		forceTextField = new JTextField();
		springLayout.putConstraint(SpringLayout.NORTH, forceTextField, 75, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, forceTextField, 585, SpringLayout.NORTH, FG_frame.getContentPane());
		forceTextField.setColumns(10);
		forceTextField.setEditable(false);
		FG_frame.getContentPane().add(forceTextField);
		

		JToggleButton tglRecordOnOff = new JToggleButton("Record on/off");
		 springLayout.putConstraint(SpringLayout.NORTH, tglRecordOnOff, 110, SpringLayout.NORTH, FG_frame.getContentPane());
		 springLayout.putConstraint(SpringLayout.WEST, tglRecordOnOff, 10, SpringLayout.NORTH, FG_frame.getContentPane());

		 	tglRecordOnOff.addActionListener(new ActionListener() {
		 	public void actionPerformed(ActionEvent e) {
		 	if (tglRecordOnOff.isSelected()) {
		 	if (SerialNetw.getConName() != null) {
			Downl_Cnt = 0;
			Pb_NValues = 0;
		 	Pb_Ready = false;
			
		 	} else {
			PrintTxtWin("*** no connected device", 3, true);
		 	}
		 	CommandHandler(".Recordon");
		 	}else{
		 	CommandHandler(".Recordoff");
		 	}}
		 	});
		 	FG_frame.getContentPane().add(tglRecordOnOff);

		
		JButton GraphBtn = new JButton("Graph");
		springLayout.putConstraint(SpringLayout.NORTH, GraphBtn, 110, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, GraphBtn, 130, SpringLayout.NORTH, FG_frame.getContentPane());
		FG_frame.getContentPane().add(GraphBtn);
		
		GraphBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
			PrintTxtWin("Graph Plot", 4, true);
				//Plot sin wave test
				ClearChart();

				
				CommandHandler("plot");
			}
		});
		
		
		JButton clcGraphBtn = new JButton("Clear Graph");
		springLayout.putConstraint(SpringLayout.NORTH, clcGraphBtn, 110, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, clcGraphBtn, 210, SpringLayout.NORTH, FG_frame.getContentPane());
		FG_frame.getContentPane().add(clcGraphBtn);
		
		clcGraphBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				CommandHandler("clg");
				PrintTxtWin("clear Graph", 3, true);
			}
		});
		
		JButton DownloadBtn = new JButton("Download");
		springLayout.putConstraint(SpringLayout.NORTH, DownloadBtn, 110, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, DownloadBtn, 325, SpringLayout.NORTH, FG_frame.getContentPane());
		FG_frame.getContentPane().add(DownloadBtn);
		
		DownloadBtn.addActionListener(new ActionListener() {
		    @Override
		    public void actionPerformed(ActionEvent arg0) {
//		        PrintTxtWin("Graph Download", 14, true);
		        CommandHandler("downl");
		    }
		});
		
		JButton exitBtn = new JButton("Exit");
		springLayout.putConstraint(SpringLayout.NORTH, exitBtn, 110, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, exitBtn, 430, SpringLayout.NORTH, FG_frame.getContentPane());
		
		exitBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String dev_name;
				dev_name = SerialNetw.getConName();
				if (dev_name != null) {
					SerialNetw.spDisconn(dev_name);
				}
		        DispUpdate_Timer.stop();
		        System.exit(0);
			}
		});
		FG_frame.getContentPane().add(exitBtn);
		
		
		
		// CHECK BOX SECTION
		// check Box for cart velocity
		JCheckBox graphCartVel = new JCheckBox("Cart Velocity");
		springLayout.putConstraint(SpringLayout.NORTH, graphCartVel, 200, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, graphCartVel, 6, SpringLayout.EAST, Gr_panel);
		graphCartVel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
			checkBoxCartVel = graphCartVel.isSelected();
			}
			});
		FG_frame.getContentPane().add(graphCartVel);
		
		
		// check Box for Cart Position
		JCheckBox graphCartPos = new JCheckBox("Cart Position");
		springLayout.putConstraint(SpringLayout.WEST, graphCartPos, 6, SpringLayout.EAST, Gr_panel);
		springLayout.putConstraint(SpringLayout.SOUTH, graphCartPos, -6, SpringLayout.NORTH, graphCartVel);
		springLayout.putConstraint(SpringLayout.EAST, graphCartPos, -43, SpringLayout.EAST, FG_frame.getContentPane());
		graphCartPos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				checkBoxCartPos = graphCartPos.isSelected();
			}
			});
		FG_frame.getContentPane().add(graphCartPos);
		
		
		// check Box for Pendulum  Angel
		JCheckBox graphPendAng = new JCheckBox("Pendulum  Angel");
		springLayout.putConstraint(SpringLayout.SOUTH, graphCartVel, -6, SpringLayout.NORTH, graphPendAng);
		springLayout.putConstraint(SpringLayout.NORTH, graphPendAng, 225, SpringLayout.NORTH, FG_frame.getContentPane());
		springLayout.putConstraint(SpringLayout.WEST, graphPendAng, 6, SpringLayout.EAST, Gr_panel);
		graphPendAng.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				checkBoxPendAng = graphPendAng.isSelected();
			}
			});
		FG_frame.getContentPane().add(graphPendAng);
		
		
		// check Box for Pendulum Velocity
		JCheckBox graphPendVel = new JCheckBox("Pendulum Velocity");
		springLayout.putConstraint(SpringLayout.NORTH, graphPendVel, 6, SpringLayout.SOUTH, graphPendAng);
		springLayout.putConstraint(SpringLayout.WEST, graphPendVel, 6, SpringLayout.EAST, Gr_panel);
		graphPendVel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				checkBoxPendVel = graphPendVel.isSelected();
			}
			});
		FG_frame.getContentPane().add(graphPendVel);
		
		
		// check Box for Force
		JCheckBox forceCB = new JCheckBox("Force");
		springLayout.putConstraint(SpringLayout.NORTH, forceCB, 6, SpringLayout.SOUTH, graphPendVel);
		springLayout.putConstraint(SpringLayout.WEST, forceCB, 6, SpringLayout.EAST, Gr_panel);
		forceCB.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				checkBoxForce = forceCB.isSelected();
			}
			});
		FG_frame.getContentPane().add(forceCB);
		
		
		JCheckBox graphRefPos = new JCheckBox("Ref Position");
		springLayout.putConstraint(SpringLayout.NORTH, graphRefPos, 0, SpringLayout.NORTH, scrollPane);
		springLayout.putConstraint(SpringLayout.WEST, graphRefPos, 6, SpringLayout.EAST, Gr_panel);
		forceCB.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				checkBoxRefPos = graphRefPos.isSelected();
			}
			});
		FG_frame.getContentPane().add(graphRefPos);
		


		// added at left top corner file and exit (professor code)
		JMenuBar menuBar = new JMenuBar();
		FG_frame.setJMenuBar(menuBar);
		
		JMenu mnNewMenu = new JMenu("File");
		menuBar.add(mnNewMenu);
		
		JMenuItem mntmNewMenuItem = new JMenuItem("Exit");
		mntmNewMenuItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String dev_name;
				dev_name = SerialNetw.getConName();
				if (dev_name != null) {
					SerialNetw.spDisconn(dev_name);
				}
		        DispUpdate_Timer.stop();
		        System.exit(0);
			}
		});
		mnNewMenu.add(mntmNewMenuItem);
		




		CreateChart();
        DispUpdate_Timer = new Timer(250, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                UpdateDynamic();
                DispUpdate_Timer.restart();
            }
        });
        DispUpdate_Timer.start();
        Downl_Cnt = 0;
        Pb_NValues = 0;
        Pb_Ready = false;
	}


	private void CommandHandler(String cmds) {
		String command = cmds, dev_name;
		int  k, q, stat;
		//Writer out = null;

		if (command.equals("clc")) {
			tout_textPane.setText("");
		} else if (command.equals("clg")) {
			ClearChart();
		} else if (command.equals("help")) {
			PrintTxtWin("FPGA Control Help:", 1, true);
			PrintTxtWin("    clc - clear text window", 1, true);	
			PrintTxtWin("    clg - clear chart window", 1, true);	
			PrintTxtWin("    .downl - Download data in .txt format", 1, true);
			PrintTxtWin("    dev - list avaliable devices", 1, true);			
			PrintTxtWin("    conn {comX} - connect", 1, true);			
			PrintTxtWin("    disconn - disconnect", 1, true);			
			PrintTxtWin("    .{sendstring}", 1, true);
			PrintTxtWin("   .Ref - Start referencing", 1, true);	
			PrintTxtWin("   .cntrl - Start control", 1, true);
			PrintTxtWin("   .stop - Stop control", 1, true);
			PrintTxtWin("   .exit - Terminate ", 1, true);
			PrintTxtWin("   .dacoff - Shutdown DAC", 1, true);
			PrintTxtWin("   .dacon - Enable DAC", 1, true);
			PrintTxtWin("   .dac {dacchan} {idata} - DacSet", 1, true);
			PrintTxtWin("   .adc - Read ADC", 1, true);
			PrintTxtWin("   .pclr - Clear position count", 1, true);
			PrintTxtWin("   .pos {value} - Display cart position", 1, true);
			PrintTxtWin("   .r - Read registers", 1, true);
			PrintTxtWin("   .w {regn} {xdata} - Write register", 1, true);
			PrintTxtWin(" .Recordon - Start recording", 1, true);
			PrintTxtWin(" .Recordoff - Stop recording", 1, true);
		} else if (command.equals("dev")) {
			PrintTxtWin("dev...", 0, true);
			for (k = 0; k < SerialNetw.getNDev(); k++) {
				dev_name = SerialNetw.getDevName(k);
				stat = SerialNetw.getDevStat(dev_name);
				if (stat == 2) {
					PrintTxtWin("  " + dev_name + " [connected]", 4, true);									
				} else {
					PrintTxtWin("  " + dev_name + " [avail]", 4, true);																
				}
			}
		} else if (command.startsWith("conn ")) {
			dev_name = command.substring(5).toUpperCase();
			if (SerialNetw.getDevStat(dev_name) != 1) {
				PrintTxtWin("*** device unavailable", 3, true);				
			} else {
                (new SerialNetw()).spConnect(dev_name);
				PrintTxtWin("Device disconnected", 1, true);				
			}
		} else if (command.equals("disconn")) {
			dev_name = SerialNetw.getConName();
			if (dev_name != null) {
				SerialNetw.spDisconn(dev_name);
				PrintTxtWin("Device disconnected", 1, true);				
			} else {
				PrintTxtWin("*** no device connected", 3, true);								
			}
		} else if (command.equals("exit")) {
			dev_name = SerialNetw.getConName();
			if (dev_name != null) {
				SerialNetw.spDisconn(dev_name);
			}
	        DispUpdate_Timer.stop();
	        System.exit(0);
		} else if (command.equals("downl")) {
			if (SerialNetw.getConName() != null) {
//				Downl_Cnt = 0;
//				Pb_NValues = 0;
//		        Pb_Ready = false;
				SerialNetw.SendString("p\n");
				
				PrintTxtWin(" => starting download:\n ", 1, false);
				//Download data to file
				try {
				//Get current date and time
				GetDateTime();
				//Create a unique name for log file using current date and time
				String Filename = "LogData_"+DateTime+".txt";
				//Create file writer for the file
				FileWriter File_Write = new FileWriter(Filename); 
				//Write headings to file
				File_Write.write("CartRefPos(m)   CartPos(m)      CartVel(m/s)   PendAng(deg)   PendAngVel(deg/s)       Force(N)\n");
				for (k = 0; k < Pb_NValues; k++) {
				if (Pb_NValues < NROWS) {
				for (q = 0; q < NTRACES; q++) {
				//Write all the data from plot buffer to the file sequentially
				File_Write.write(String.valueOf(fbb.format(Plot_Buffer[k][q])) + "\t\t");
				}
				File_Write.write("\n");
				}
				}
				//Close the file writer
				File_Write.close();
				} catch (IOException e) {
				System.out.println("An error occurred.");
				e.printStackTrace();
				}
//				PrintTxtWin(" =>downloading finish:\n ", 1, false);
			} else {
				PrintTxtWin("*** no connected device", 3, true);				
			}
		} else if (command.startsWith("plot")) {
			if (!Pb_Ready) {
				PrintTxtWin("*** no plot data available", 3, true);
			} else if (Pb_NValues < 2) {
				System.out.printf("pb_nvalue: %d\n",Pb_NValues);
				PrintTxtWin("*** no data points", 3, true);
			} 
			else {
				if (command.equals("plot")) {
					ClearChart();
					for (k = 0; k < Pb_NValues; k++) {
						if (Pb_NValues < NROWS) {
							for (q = 0; q < NTRACES; q++) {
								
								//Plot Reference Position if it's check box is selected
								if ((q==0) && checkBoxRefPos) {
								mtraces[0].addPoint((double)k*SamplingTime, Plot_Buffer[k][q]);
								}
								//Plot cart Position if it's check box is selected
								if ((q==1) && checkBoxCartPos) {
								mtraces[1].addPoint((double)k*SamplingTime, Plot_Buffer[k][q]);
								}
								//Plot cart velocity if it's check box is selected
								if ((q==2) && checkBoxCartVel) {
								mtraces[2].addPoint((double)k*SamplingTime, Plot_Buffer[k][q]);
								}
								//Plot pendulum Angle if it's check box is selected
								if ((q==3) && checkBoxPendAng) {
								mtraces[3].addPoint((double)k*SamplingTime, Plot_Buffer[k][q]);
								}
								//Plot Pendulum velocity if it's check box is selected
								if ((q==4) && checkBoxPendVel) {
								mtraces[4].addPoint((double)k*SamplingTime, Plot_Buffer[k][q]);
								}
								//Plot force if it's check box is selected
								if ((q==5) && checkBoxForce) {
								mtraces[5].addPoint((double)k*SamplingTime, Plot_Buffer[k][q]);
								}
//								System.out.printf("plot_buffer:%s", Plot_Buffer[k][q] );
								
								
							}						
						}
					}					
				} 
			}
		} else if (command.startsWith(".")) {
			if (SerialNetw.getConName() != null) {
				SerialNetw.SendString(command.substring(1) + "\n");
				System.out.printf("Send to Hardware(ZYNQ): [%s]\n", command.substring(1));
			} else {
				PrintTxtWin("*** no connected device", 3, true);				
			}
		} else if (command.length() > 0) {
			PrintTxtWin("*** command???: \"" + command + "\"", 3, true);
		}
	}
    private void PrintTxtWin(String twstr, int twstyle, boolean newline) {
        try {
            Document doc = tout_textPane.getStyledDocument();
            StyleConstants.setItalic(TextSet, false);
            StyleConstants.setBold(TextSet, false);
            StyleConstants.setForeground(TextSet, Color.BLACK);
            switch (twstyle) {
                case 0:
                    StyleConstants.setBold(TextSet, true);
                    StyleConstants.setForeground(TextSet, Color.DARK_GRAY);
                    break;
                case 1: StyleConstants.setForeground(TextSet, Color.BLUE);
                    break;
                case 2: StyleConstants.setForeground(TextSet, Color.BLACK);
                    break;
                case 3: StyleConstants.setForeground(TextSet, Color.RED);
                	break;
                case 4: StyleConstants.setForeground(TextSet, Color.GREEN);
                	break;
                default:
                    doc.remove(0, doc.getLength());
            }
            if (twstyle >= 0) {
            	tout_textPane.setCharacterAttributes(TextSet, true);
            	if (newline) {
                    doc.insertString(doc.getLength(), twstr+"\n", TextSet);            		
            	} else {
                    doc.insertString(doc.getLength(), twstr, TextSet);
            	}
            }
        } catch (BadLocationException ex) {
            System.out.println(ex.toString());
        }
    }

	// Clear plot
	private void ClearChart()
	{
		int  k;
		for (k = 0; k < NTRACES; k++) {
			mtraces[k].removeAllPoints();
			mtraces[k].addPoint(0.0, 0.0);
		}
	}


	// Create graph window
	private void CreateChart()
	{
		int  k;

		chart = new Chart2D();
		for (k = 0; k < NTRACES; k++) {
			mtraces[k] = new Trace2DSimple();
	        chart.addTrace(mtraces[k]);
		}
		mtraces[0].setColor(Color.BLUE);     			mtraces[0].setName("Ref Position");
        mtraces[1].setColor(Color.PINK.darker());     	mtraces[1].setName("Cart Position");
        mtraces[2].setColor(Color.BLACK);    			mtraces[2].setName("Cart Velocity");
        mtraces[3].setColor(Color.RED);      			mtraces[3].setName("Pendulum Angle");
        mtraces[4].setColor(Color.GREEN);    			mtraces[4].setName("Pendulum Velocity");
        mtraces[5].setColor(Color.YELLOW.darker());     mtraces[5].setName("Force");
        Gr_panel.setLayout(new BorderLayout(0, 0));
		Gr_panel.add(chart,BorderLayout.CENTER);
		//Display grid lines on graph window
        GridBagLayout gbl_chart = new GridBagLayout();
        gbl_chart.columnWidths = new int[]{0};
        gbl_chart.rowHeights = new int[]{0};
        gbl_chart.columnWeights = new double[]{};
        gbl_chart.rowWeights = new double[]{};
        chart.setLayout(gbl_chart);
        SpringLayout sl_chart = new SpringLayout();
        chart.setLayout(sl_chart);
		chart.setGridColor(Color.lightGray);
		IAxis axisX = chart.getAxisX();
		axisX.setPaintGrid(true);
		IAxis axisY = chart.getAxisY();
		axisY.setPaintGrid(true);
        Gr_panel.add(chart);
        Gr_panel.setSize(100,200);
        chart.setVisible(true);
        Gr_panel.setVisible(true);
        Gr_panel.repaint();	
	}


	

	 private void UpdateDynamic() 
	    {
	    	String  recv_s, num_str;
	    	String  splitLine[];
	    	String  splitsValue[];
	    	int  s_LineNo, k, p;
	    	
                     
	    	while ((recv_s = SerialNetw.ReadString()) != null) 
	    	{
			//System.out.println("["+ recv_s +"]");
				splitLine = recv_s.split("\n");
				s_LineNo = splitLine.length;
			//System.out.println("["+ s_LineNo +"]");
				if (!splitLine[s_LineNo-1].endsWith("\n")) {
					s_LineNo--;
				}
				for (k = 0; k < s_LineNo; k++) 
				{
					//System.out.printf("==> %3d: [%s]\n", k, splits[k]);

					if (splitLine[k].startsWith("$") || splitLine[k].startsWith("~"))
					{
		        		PrintTxtWin("+", 1, true);
		    			Downl_Cnt++;
		    			if (Downl_Cnt >= 25) {
		    				Downl_Cnt = 0;
		    				PrintTxtWin("\n   ", 1, false);
		    			}
		    			PrintTxtWin("\n data recording started 1", 1, false);
		    			if (Pb_NValues < NROWS) 
		    				{
		    				splitsValue = splitLine[k].split(" ");
		    				try {
									//System.out.printf("Data(~): [%s]\n", splits[k]);
				    					
				    					for (p = 1; p < splitsValue.length; p++)
				    					{
				    						// System.out.printf("n: %d  [[%s]]\n", splitsValue.length, splitsValue[p]);
											if (splitsValue[p].contains("\r")) {
												num_str = splitsValue[p].substring(0, splitsValue[p].length()-1);
												// System.out.printf("nn> %d %d %s\n", p, splitsValue[p].length(), "["+num_str+"]");
											} else {
												num_str = splitsValue[p];
												// System.out.printf("xx> %d %d %s\n", p, splitsValue[p].length(), "["+num_str+"]");
											}
											// System.out.printf("%3d: [%s]\n", p, num_str);
											Received_data = (double)Integer.parseInt(num_str);
				        					//System.out.printf("Received_data: %f\n",Received_data );
				        					Plot_Buffer[Pb_NValues][p-1] = Received_data * ScalingArray[p-1];
				        					//System.out.printf("plot_buffer: %f\n",Plot_Buffer[Pb_NValues][p+1] );
										}
				        				
				        				Pb_NValues++;
		    					} catch  (NumberFormatException e) 
		    						{
		    							System.out.println(e.toString());
		    						}
		    			}
		    				
		    			if (splitLine[k].startsWith("~")) {
						//SerialNetw.SendString("p");	
		        			CommandHandler(".p");
						//System.out.printf("k~: [%s]\n", splits[k]);
		    			} 
		        			
		    		} 
					
					if(splitLine[k].startsWith("@")) 
					{
							splitsValue = splitLine[k].split(" ");
							try {
									//System.out.printf("Data(@): [%s]\n", splits[k]);
									for (p = 1; p < splitsValue.length; p++) 
									{
										//System.out.printf("%3d: [%s]\n", p, splitsValue[p]);							
									}
									RefPosition =  (double)Integer.parseInt(splitsValue[1]) * RefScaling;
									CartPosition = (double)Integer.parseInt(splitsValue[2]) * CartPosScaling;
									CartVelocity = (double)Integer.parseInt(splitsValue[3]) * CartVelScaling;
									PendulmAngle = (double)Integer.parseInt(splitsValue[4]) * PendAngScaling;
									PendulmAngulerVelocity = (double)Integer.parseInt(splitsValue[5]) * PendAngVelScaling;

									if (splitsValue[6].contains("\r")) {
										num_str = splitsValue[6].substring(0, splitsValue[6].length()-1);
									} else {
										num_str = splitsValue[6];
										
									}

									Force = (double)Integer.parseInt(num_str) * ForceScaling;
									refPosTextField.setText(String.valueOf(fbb.format(RefPosition)));
									forceTextField.setText(String.valueOf(fbb.format(Force)));
									cartPosTextField.setText(String.valueOf(fbb.format(CartPosition)));
									cartVelTextField.setText(String.valueOf(fbb.format(CartVelocity)));
									pendAngTextField.setText(String.valueOf(fbb.format(PendulmAngle)));
									pendVelTextField.setText(String.valueOf(fbb.format(PendulmAngulerVelocity)));					
							} catch(NumberFormatException e) 
								{
									System.out.println(e.toString());
								}
					}  
					
					if (splitLine[k].startsWith("#")) 
					{
						PrintTxtWin("\nDownload finished.", 1, true);
			    		Pb_Ready = true;
			    		//System.out.printf("\n pb_ready is true ",1,true);
			    		//System.out.printf("splits(k)#:[%s]\n",splits[k]);
					} else {
			    		PrintTxtWin(splitLine[k], 0, true);
			    		//System.out.printf("splits(k)!#:[%s]\n",splits[k]);
							}
				}
	    	}
	    }


    /*
     * Get current date and time
     */
    private void GetDateTime() {
        LocalDateTime localDateTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
        String formattedDateTime = localDateTime.format(formatter);
        DateTime = formattedDateTime.replaceAll(":", "").replaceAll("T", "_").replaceAll("-", "").substring(0, formattedDateTime.length() - 4);
        DateTime = DateTime.replaceAll("\\.", "");
    }
    
    
    private static DecimalFormat fbb = new DecimalFormat("0.0000");
    String DateTime;
    static int Downl_Cnt;
    static boolean Pb_Ready;
    static int pos;
    private String port;
    private final ButtonGroup buttonGroup = new ButtonGroup();
    static int pos_scaled;
    static final int NROWS = 2048, NCOLS = 6;
    static double Plot_Buffer[][] = new double[NROWS][NCOLS];
    static int Pb_NValues;
    static Chart2D chart;
    static final int NTRACES = 6;
    static ITrace2D mtraces[] = new ITrace2D[6];
    // static ITrace2D trace_1 = new Trace2DLtd(20);
    private SimpleAttributeSet TextSet = new SimpleAttributeSet();
    private Timer DispUpdate_Timer;
    private JPanel Gr_panel;
    private JTextField cartVelTextField;
    private JTextField cartPosTextField;
    private JTextField pendAngTextField;
    private JTextField pendVelTextField;
    private JTextPane tout_textPane;
    private JTextField refPosTextField;
    private JTextField forceTextField;
    
	static boolean checkBoxRefPos;
    static boolean checkBoxCartPos;
    static boolean checkBoxCartVel;
    static boolean checkBoxPendAng;
    static boolean checkBoxPendVel;
    static boolean checkBoxForce;
 
    
    
    
    double RefScaling = 1.0 / 16384.0;
    double CartPosScaling = 1.0 / 57147.0;
    double CartVelScaling = 1.0 / 571.47;
    double PendAngScaling = 360.0 / 4095.0;
    double PendAngVelScaling = 360.0 / 40.95;
	double ForceScaling = 20.0 / 200.0;
	double ScalingArray[] = {RefScaling, CartPosScaling, CartVelScaling, PendAngScaling, PendAngVelScaling, ForceScaling};
	
	double Received_data = 0;
	double RefPosition = 0;
	double CartPosition = 0;
    double CartVelocity = 0;
    double PendulmAngle = 0;
    double PendulmAngulerVelocity = 0;
	double Force = 0;
	
	double SamplingTime = 0.01;
}
