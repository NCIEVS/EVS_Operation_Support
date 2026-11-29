package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class JScrollPaneDemo {
    public static void main(String[] args) {
		Vector u = null;
		String inputStr = "Title|Input #1|Input #2|Input #3";
		if (args.length == 1) {
			inputStr = (args[0]);
		}
		u = StringUtils.parseData(args[0], '|');
		run((String) u.elementAt(0),
		    (String) u.elementAt(1),
		    (String) u.elementAt(2),
		    (String) u.elementAt(3));
	}

    public static void run(String title, String label1, String label2, String label3) {
        // Create the main frame
        JFrame frame = new JFrame(title);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Output File|JTextField|JButton$Browse
        JLabel label_1 = new JLabel("Output File");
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
        JButton btn_1 = SwingComponents.createFileChooserButton("Select File", "OWL|owl;XML|xml;RDF|rdf;Text|txt;Java|java", tf_1);
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);
//JLabel$Scenario|JScrollPane
        JLabel label_2 = new JLabel(label1);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
        JTextPane tp_1 = new JTextPane();
        tp_1.setPreferredSize(new Dimension(600, 200));
        JScrollPane scrollpan_1 = SwingComponents.createJScrollPane(tp_1, 12, Color.BLUE);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_1, gbc);
//JLabel$Action|JScrollPane
        JLabel label_3 = new JLabel(label2);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JTextPane tp_2 = new JTextPane();
        tp_2.setPreferredSize(new Dimension(600, 200));
        JScrollPane scrollpan_2 = SwingComponents.createJScrollPane(tp_2, 12, Color.BLUE);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_2, gbc);
//JLabel$Impact|JScrollPane|JButton$Save|JButton$Reset
        JLabel label_4 = new JLabel(label3);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);
        JTextPane tp_3 = new JTextPane();
        tp_3.setPreferredSize(new Dimension(600, 200));
        JScrollPane scrollpan_3 = SwingComponents.createJScrollPane(tp_3, 12, Color.BLUE);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_3, gbc);
        JButton btn_2 = new JButton("Save");
        gbc.gridx = 2;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);
        JButton btn_3 = new JButton("Reset");
        gbc.gridx = 3;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3, gbc);
//JLabel$Status|JLabel$
        JLabel label_5 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_5, gbc);
        JLabel label_6 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_6, gbc);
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
				if (s.equals("Save")) {
					try {
						String text = tp_1.getText() + "\n" +
						              tp_2.getText() + "\n" +
						              tp_3.getText();
						String filename = tf_1.getText();
						File f = new File(filename);
						Vector w = new Vector();
						if (f.exists()) {
							w = Utils.readFile(filename);
						}
						w.add(text);
						Utils.saveToFile(filename, w);
						label_6.setText("Content saved as " + tf_1.getText() + ".");
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Reset")) {
					try {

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
