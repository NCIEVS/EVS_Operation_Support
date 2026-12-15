package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.appl.*;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class FlatFileDataExtractor {

	public static Vector extract(Vector data_vec, String delim_columns, char delim) {
		System.out.println(data_vec.size());
		System.out.println(delim_columns);
		System.out.println(delim);

		Vector<Integer> columns = DelimitedDataExtractor.delimitedInt2integers(delim_columns, '|');

		return extract(data_vec, columns, delim);
	}

	public static Vector extract(Vector w, Vector<Integer> columns, char delim) {

		System.out.println("********** Vector<Integer> columns" + columns.size());

		Vector v = new Vector();

		System.out.println("********** w: " + w.size());
		System.out.println(delim);

		int lcv = 1;
		int increment = 1000;
		int knt = -1;
		int total = w.size();

		for (int i=0; i<w.size(); i++) {
			if (lcv == increment) {
				knt++;
				int k1 = knt*increment;
				System.out.println("" + k1 + " out of " + total + " completed.");
				lcv = 0;
			}
			lcv++;

			String line = (String) w.elementAt(i);
			Vector u = StringUtils.parseData(line, delim);
			StringBuffer buf = new StringBuffer();
			for (int k=0; k<columns.size(); k++) {
				Integer column_obj = (Integer) columns.elementAt(k);
				int column_int = Integer.parseInt(column_obj.toString());
				String t = (String) u.elementAt(column_int);
				buf.append(t).append(delim);
			}
			String s = buf.toString();
			s = s.substring(0, s.length()-1);
			v.add(s);
		}
		System.out.println("" + total + " out of " + total + " completed.");
		return v;
	}


	public static String vector2DelimitedStr(Vector u) {
		StringBuffer buf = new StringBuffer();
		for (int i=0; i<u.size(); i++) {
			String label = (String) u.elementAt(i);
			buf.append(label).append(";");
		}
		String s = buf.toString();
		return s.substring(0, s.length()-1);
	}

    public static void main(String[] args) {
		String filename = args[0];
		Vector v = Utils.readFile(filename);
		String header = (String) v.elementAt(0);

        // Create the main frame
        JFrame frame = new JFrame("FlatFileDataExtractor");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Input File|JTextField
        JLabel label_1 = new JLabel("Input File");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_1, gbc);
        JTextField tf_1 = new JTextField();
        tf_1.setPreferredSize(new Dimension(600, 30));
        tf_1.setText(filename);
        tf_1.setEditable(false);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_1, gbc);


//JLabel$Output File|JTextField|JButton$Extract
        JLabel label_3 = new JLabel("Output File");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);

        JTextField tf_2 = new JTextField();
        tf_2.setPreferredSize(new Dimension(600, 30));

        String inputfile = tf_1.getText();
        int n = inputfile.lastIndexOf(".");
        String outputfile = inputfile.substring(0, n) + "_v2.txt";
        tf_2.setText(outputfile);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_2, gbc);

        JButton btn_1 = SwingComponents.createFileChooserButton("Select File", "OWL|owl;XML|xml;RDF|rdf;Text|txt;Java|java", tf_2);
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);

//JLabel$Columns|ComboCheckBox$to be implemented
        JLabel label_2 = new JLabel("Columns");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);

        String valueStr = header.replace("\t", ";");
        JCheckBox[] checkBoxes  = ComboCheckBox.createComboCheckBox(valueStr, ';');
        JComboBox<JCheckBox> combocheckbox_0 = ComboCheckBox.createComboCheckBox(checkBoxes);
        combocheckbox_0.setPreferredSize(new Dimension(600, 30));
        JPanel panel_1 = new JPanel();
        panel_1.add(combocheckbox_0);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(panel_1, gbc);

        JButton btn_2 = new JButton("Extract");
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);

        JButton btn_2a = new JButton("View");
        btn_2a.setEnabled(false);
        gbc.gridx = 3;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2a, gbc);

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

        btn_2a.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					ApplicationLauncher.launch(tf_2.getText());
				}
			}
		});

        btn_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Extract")) {
					try {
						btn_2a.setEnabled(false);
						StringBuffer buf = new StringBuffer();
						for (int i=0; i<checkBoxes.length; i++) {
							JCheckBox checkBox = checkBoxes[i];
							if (checkBox.isSelected()) {
								buf.append("" + i).append("|");
							}
						}
						String s1 = buf.toString();
						if (s1.length() > 0) {
							s1 = s1.substring(0, s1.length()-1);
							Vector v = Utils.readFile(tf_1.getText());
							try {
								v = extract(v, s1, '\t');
								Utils.saveToFile(tf_2.getText(), v);
								label_5.setText("File saved as " + tf_2.getText());
								btn_2a.setEnabled(true);
							} catch (Exception ex) {
								ex.printStackTrace();
							}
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

