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

public class LinguisticAnalyzerUI {

	public static String findNewWarnings(String inputfile) {
		long ms = System.currentTimeMillis();
		File f = new File(LinguisticAnalyzer.FALSE_ALARM_FILE);
		if (!f.exists()) {
			return null;
		}
        Vector v1 = Utils.readFile(LinguisticAnalyzer.FALSE_ALARM_FILE);
        v1 = new SortUtils().quickSort(v1);
        Utils.saveToFile(LinguisticAnalyzer.FALSE_ALARM_FILE, v1);

        Vector v2 = Utils.readFile(inputfile);
        Vector w = new Vector();
        for (int i=0; i<v2.size(); i++) {
			String line = (String) v2.elementAt(i);
			if (!v1.contains(line)) {
				w.add(line);
			}
		}
		int n = inputfile.lastIndexOf(".");
		String outputfile = inputfile.substring(0, n) + "_additional.txt";
		Utils.saveToFile(outputfile, w);
		System.out.println("Total run time (ms): " + (System.currentTimeMillis() - ms));
		return outputfile;
	}

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("LinguisticAnalyzer UI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$NCI Thesaurus OWL|JTextField|JButton$Browse
        JLabel label_1 = new JLabel("Data Directory");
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
        JButton btn_1 = SwingComponents.createFileChooserButton("Select data directory", tf_1, true);
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);
//JLabel$Cancer Types|JScrollPane|JButton$Search|JButton$Save
        JLabel label_2 = new JLabel("Cancer Types");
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
        JButton btn_2 = new JButton("Search");
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);
        /*
        JButton btn_3 = new JButton("Save");
        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3, gbc);
        */
//JLabel$Neoplasm Brancb Root|JTextField$C3262|JButton$Execute
        JLabel label_3 = new JLabel("Neoplasm Branch Root");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JTextField tf_2 = new JTextField();
        tf_2.setPreferredSize(new Dimension(600, 30));
        tf_2.setText("C3262");
        tf_2.setEditable(false);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_2, gbc);
        JButton btn_4 = new JButton("Execute");
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_4, gbc);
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
				if (s.equals("Search")) {
					try {
						new LinguisticAnalyzer(tf_1.getText()).generateCancerTypes();
						Vector v = Utils.readFile("cancer_types.txt");
						for (int i=0; i<v.size(); i++) {
							String line = (String) v.elementAt(i);
						    SwingComponents.appendLine(tp_1, line);
						}

					} catch (Exception ex) {

					}
				}
			}
        });
        /*
        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Save")) {
					try {

					} catch (Exception ex) {

					}
				}
			}
        });
        */
        btn_4.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Execute")) {
					try {
						new LinguisticAnalyzer(tf_1.getText()).run();
						String output_1 = "warnings_" + StringUtils.getToday() + ".txt";
						String output_2 = "primitive_" + StringUtils.getToday() + ".txt";
						String output_3 = findNewWarnings(output_1);
						if (output_3 == null) {
							label_5.setText(output_1 + " and " + output_2 + " generated.");
						} else {
							label_5.setText(output_1 + ", " + output_2 + ", " + output_3 + " generated.");
						}
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
			}
        });

        frame.add(panel);
        // Make the frame visible
        frame.setVisible(true);
    }
}

/*
	public static void main(String[] args) {
		long ms = System.currentTimeMillis();
        Vector v1 = readFile("false_alarm.txt");
        v1 = new SortUtils().quickSort(v1);
        Utils.saveToFile("false_alarm.txt", v1);
        Vector v2 = readFile(args[0]);
        Vector w = new Vector();
        for (int i=0; i<v2.size(); i++) {
			String line = (String) v2.elementAt(i);
			if (!v1.contains(line)) {
				w.add(line);
			}
		}
		Utils.saveToFile("additional_" + args[0], w);
		Utils.dumpVector("additional_" + args[0], w);
		System.out.println("Total run time (ms): " + (System.currentTimeMillis() - ms));
	}
*/