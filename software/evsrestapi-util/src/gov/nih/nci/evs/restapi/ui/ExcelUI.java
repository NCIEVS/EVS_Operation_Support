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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ExcelUI {

    public static String run(String xlsfile) {
		int n = xlsfile.lastIndexOf(".");
		String xlsxfile = xlsfile.substring(0, n) + ".xlsx";
		try {
			XLS2XLSX.run(xlsfile, xlsxfile);
			return xlsxfile;
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return null;
	}


    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("ExcelUI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton btn_4 = new JButton("View");

//JLabel$Input File|JTextField|JButton$Browse|JButton$View
        JLabel label_1 = new JLabel("Input File (.xlsx)");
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

        JButton btn_2 = new JButton("View");
        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);

//JLabel$Sheets|ComboCheckBox$to be implemented
        JLabel label_2 = new JLabel("Sheets");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
        String valueStr = "";

        Vector<String> items = new Vector<>();
        items.add("");
        DefaultComboBoxModel model = new DefaultComboBoxModel(items);
        JComboBox combocheckbox_0 = new JComboBox(model);
        combocheckbox_0.setPreferredSize(new Dimension(600, 30));

        JPanel panel_1 = new JPanel();
        panel_1.add(combocheckbox_0);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(panel_1, gbc);

        JButton btn_3 = new JButton("Export");
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3, gbc);

//JLabel$Output File|JTextField|JButton$Export|JButton$View
        JLabel label_3 = new JLabel("Output File (.txt)");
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
        JButton btn_4a = new JButton("View");
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_4a, gbc);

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
						/*
						Vector sheetnames = ExcelExporter.getSheetNames(tf_1.getText());
						combocheckbox_0.removeAllItems();
						DefaultComboBoxModel mode = (DefaultComboBoxModel) combocheckbox_0.getModel();
						for (int i=0; i<sheetnames.size(); i++) {
							String sheetName = (String) sheetnames.elementAt(i);
							model.addElement(sheetName);
						}
						*/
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
						ApplicationLauncher.launch(tf_1.getText());
						Vector sheetnames = ExcelExporter.getSheetNames(tf_1.getText());
						combocheckbox_0.removeAllItems();
						DefaultComboBoxModel mode = (DefaultComboBoxModel) combocheckbox_0.getModel();
						for (int i=0; i<sheetnames.size(); i++) {
							String sheetName = (String) sheetnames.elementAt(i);
							model.addElement(sheetName);
						}

					} catch (Exception ex) {

					}
				}
			}
        });
        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Export")) {
					try {
						String excelfile = tf_1.getText();
						int sheetNum = combocheckbox_0.getSelectedIndex();
						String outputfile = ExcelExporter.export(excelfile, sheetNum);
						tf_2.setText(outputfile);
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_4a.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					try {
						ApplicationLauncher.launch(tf_2.getText());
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
