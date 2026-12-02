package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.appl.*;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class WindowsBatchFileGeneratorUI {

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("WindowsBatchFileGeneratorUI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Batch File|JTextField|JButton$Browse|JButton$View
        JLabel label_1 = new JLabel("Batch File");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_1, gbc);
        JTextField tf_1 = new JTextField();
        tf_1.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_1, gbc);
        JButton btn_1 = SwingComponents.createFileChooserButton("Select File", "Batch File|bat", tf_1);
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);
        JButton btn_2 = new JButton("View");
        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);
//JLabel$Batch File|JScrollPane|JButton$Open|JButton$Save
        JLabel label_2 = new JLabel("Batch File Content");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
        JTextPane tp_1 = new JTextPane();
        tp_1.setPreferredSize(new Dimension(600, 400));
        JScrollPane scrollpan_1 = SwingComponents.createJScrollPane(tp_1, 12, Color.BLUE);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_1, gbc);

        JButton btn_4 = new JButton("Save");
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_4, gbc);
//JLabel$Java Source|JTextField|JButton$Browse|JButton$View
        JLabel label_3 = new JLabel("Java Source");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JTextField tf_2 = new JTextField();
        tf_2.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_2, gbc);
        JButton btn_5 = SwingComponents.createFileChooserButton("Select File", "Java|java", tf_2);

        JButton btn_6 = new JButton("View");

        JButton btn_7 = new JButton("Apply");
        Vector<JButton> btn_vec = new Vector();
        btn_vec.add(btn_5);
        btn_vec.add(btn_6);
        btn_vec.add(btn_7);
        boolean vertical = true;
        JPanel btnPanel = SwingComponents.createButtonGroupPanel(btn_vec, vertical);
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btnPanel, gbc);

//JLabel$Status|JLabel$
        JLabel label_4 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);
        JLabel label_5 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_5, gbc);
        btn_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Browse")) {
					try {

					} catch (Exception ex) {

					}
				}
			}
        });
        btn_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					try {
						String batchfle = tf_1.getText();
						Vector v = Utils.readFile(batchfle);
						for (int i=0; i<v.size(); i++) {
							String line = (String) v.elementAt(i);
							SwingComponents.appendLine(tp_1, line);
						}

					} catch (Exception ex) {

					}
				}
			}
        });

        btn_4.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Save")) {
					try {
						String t = tp_1.getText();
						Vector w = new Vector();
						w.add(t);
						String batchfile = tf_1.getText();
						int n = batchfile.lastIndexOf(".");
						String outputfile = batchfile.substring(0, n) + "_mod.bat";
						Utils.saveToFile(outputfile, w);
						label_5.setText("File saved as " + outputfile);

					} catch (Exception ex) {

					}
				}
			}
        });
        btn_5.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Browse")) {
					try {

					} catch (Exception ex) {

					}
				}
			}
        });
        btn_6.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					try {
						String javafile = tf_2.getText();
						ApplicationLauncher.launchTextPad(javafile);
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_7.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Apply")) {
					try {
						tp_1.setText("");
						String batchfile = tf_1.getText();
						String javafile = tf_2.getText();
						Vector v = BatchFileUtils.run(batchfile, javafile);
						for (int i=0; i<v.size(); i++) {
							String line = (String) v.elementAt(i);
							SwingComponents.appendLine(tp_1, line);
						}

					} catch (Exception ex) {

					}
				}
			}
        });
        frame.add(panel);
        // Make the frame visible
        frame.setVisible(true);
    }
}
