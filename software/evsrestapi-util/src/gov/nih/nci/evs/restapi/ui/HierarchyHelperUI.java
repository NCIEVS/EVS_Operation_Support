package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class HierarchyHelperUI {

    public static void main(String[] args) {

        // Create the main frame
        JFrame frame = new JFrame("HierarchyHelper UI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Hierarchy Data File|JTextField|JButton$Browse
        JLabel label_1 = new JLabel("Hierarchy Data File");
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
//JLabel$Root Concept Code|JTextField
        JLabel label_2 = new JLabel("Root Concept Code");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
        JTextField tf_2 = new JTextField();
        tf_2.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_2, gbc);
//JLabel$Output Options|JComboBox$Code;Label and Code;Parent-Child Relationships;ASCII Tree|JButton$Generate
        JLabel label_3 = new JLabel("Output Options");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        String valueStr = "Code;Label and Code;Parent-Child Relationships;ASCII Tree";
        Vector values = StringUtils.parseData(valueStr, ';');
        String[] options = new String[values.size()];
        for (int k=0; k<values.size(); k++) {
        	options[k] = (String) values.elementAt(k);
        }
        JComboBox<String> combobox_1 = new JComboBox<>(options);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(combobox_1, gbc);
        JButton btn_2 = new JButton("Generate");
        btn_2.setEnabled(false);
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);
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
						tf_1.setText("");
						JFileChooser fileChooser = new JFileChooser();
						fileChooser.setDialogTitle("Select Hierarchy Data File");
						int userSelection = fileChooser.showOpenDialog(null);
						if (userSelection == JFileChooser.APPROVE_OPTION) {
							File fileToOpen = fileChooser.getSelectedFile();
							String inputfile = fileToOpen.getAbsolutePath();

							tf_1.setText(inputfile);
							btn_2.setEnabled(true);
						}
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Generate")) {
					try {
						String hierarchyDataFile = tf_1.getText();
						HierarchyHelper hh = null;
						hh = new HierarchyHelper(Utils.readFile(hierarchyDataFile));
						String option = (String) combobox_1.getSelectedItem();
						String root = tf_2.getText();
						String outputfile = null;
						if (option.compareTo("Code") == 0) {
							Vector v = hh.get_transitive_closure_v3(root);
							outputfile = root + "_v3.txt";
							Utils.saveToFile(outputfile, v);

						} else if (option.compareTo("Label and Code") == 0) {
							Vector v = hh.get_transitive_closure_v2(root);
							outputfile = root + "_v2.txt";
							Utils.saveToFile(outputfile, v);

						} else if (option.compareTo("Parent-Child Relationships") == 0) {
							Vector v = hh.get_transitive_closure_v4(root);
							outputfile = root + "_v4.txt";
							Utils.saveToFile(outputfile, v);

						} else if (option.compareTo("ASCII Tree") == 0) {
							hh.printTree(root);
							outputfile = root + "_tree.txt";
						}
						label_5.setText(outputfile + " generated.");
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
