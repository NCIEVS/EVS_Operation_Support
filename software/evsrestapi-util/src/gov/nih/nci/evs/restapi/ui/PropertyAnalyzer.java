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

public class PropertyAnalyzer {
	static String PARENT_CHILD_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.hierfile; // "parent_child.txt";
	static String AXIOM_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.axiomfile;
	static String PROPERTY_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.propertyfile;
	static String RESTRICTION_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.rolefile; //"roles.txt";
	static String ASSOCIATION_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.associationfile;

	public static String getCode(String selectedItem) {
		int n = selectedItem.lastIndexOf("(");
		return selectedItem.substring(n+1, selectedItem.length()-1);
	}

	public static String getName(String selectedItem) {
		int n = selectedItem.lastIndexOf("(");
		return selectedItem.substring(0, n-1);
	}

    public static HashMap createNCIPTHashMap() {
		Vector patterns = new Vector();
		String pattern = "P90|P383$PT|P384$NCI";
		patterns.add(pattern);
		pattern = "P90|P383$HD|P384$NCI";
		patterns.add(pattern);
		pattern = "P90|P383$AQ|P384$NCI";
		patterns.add(pattern);
		return createAxiomHashMap(patterns);
	}

    public static HashMap createAxiomHashMap(String pattern) {
		//String pattern = "P90|P383$PT|P384$NCI";
		String outputfile = UIHelper.match(AXIOM_FILE, pattern, '|');
		Vector v = Utils.readFile(outputfile);
		HashMap hmap = Utils.createMultiValuedHashMap(v, '|', 0, 2, false);
		return hmap;
	}

    public static HashMap createAxiomHashMap(Vector patterns) {
		Vector v0 = new Vector();
        for (int i=0; i<patterns.size(); i++) {
			String pattern = (String) patterns.elementAt(i);
			String outputfile = UIHelper.match(AXIOM_FILE, pattern, '|');
			Vector v = Utils.readFile(outputfile);
			v0.addAll(v);
		}
		HashMap hmap = Utils.createMultiValuedHashMap(v0, '|', 0, 2, false);
		return hmap;
	}

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("PropertyAnalyzer");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel label_1a = new JLabel("Hierarchy Data File");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_1a, gbc);
        JTextField tf_H = new JTextField();
        tf_H.setPreferredSize(new Dimension(600, 30));
        tf_H.setText(PARENT_CHILD_FILE);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_H, gbc);
        JButton btn_1a = SwingComponents.createFileChooserButton("Select Hierarchy Data File", "Text|txt", tf_H);
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1a, gbc);


//JLabel$Axiom File|JTextField|JButton$Browse
        JLabel label_1 = new JLabel("Axiom File");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_1, gbc);
        JTextField tf_X = new JTextField();
        tf_X.setPreferredSize(new Dimension(600, 30));
        tf_X.setText(AXIOM_FILE);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_X, gbc);
        JButton btn_1 = SwingComponents.createFileChooserButton("Select Axiom File", "Text|txt", tf_X);
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);
//////////////////////////////////////////////////////////////////////////////////////////////////////////
        JLabel label_1b = new JLabel("Property File");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_1b, gbc);
        JTextField tf_P = new JTextField();
        tf_P.setPreferredSize(new Dimension(600, 30));
        tf_P.setText(PROPERTY_FILE);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_P, gbc);
        JButton btn_1b = SwingComponents.createFileChooserButton("Select Property File", "Text|txt", tf_P);
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1b, gbc);

/////////////////////////////////////////////////////////////////////////////////////
        JLabel label_A = new JLabel("Association File");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_A, gbc);
        JTextField tf_A = new JTextField();
        tf_A.setPreferredSize(new Dimension(600, 30));
        tf_A.setText(ASSOCIATION_FILE);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_A, gbc);
        JButton btn_A = SwingComponents.createFileChooserButton("Select Association File", "Text|txt", tf_A);
        gbc.gridx = 2;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_A, gbc);

/////////////////////////////////////////////////////////////////////////////////////
        JLabel label_R = new JLabel("Restriction File");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_R, gbc);
        JTextField tf_R = new JTextField();
        tf_R.setPreferredSize(new Dimension(600, 30));
        tf_R.setText(RESTRICTION_FILE);
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_R, gbc);
        JButton btn_R = SwingComponents.createFileChooserButton("Select Restriction File", "Text|txt", tf_R);
        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_R, gbc);

//JLabel$Match Pattern|JTextField|JLabel$(Example: P97$<qualifier>
        JLabel label_2 = new JLabel("Match Pattern");
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
        JTextField tf_2 = new JTextField();
        tf_2.setPreferredSize(new Dimension(600, 30));
        tf_2.setText("P97|P378$NCI");
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_2, gbc);
        JLabel label_3 = new JLabel("(Ex: P97|P378$NCI)");
        gbc.gridx = 2;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
//JLabel$Property File|JTextField|JButton$View
        JLabel label_4 = new JLabel("Outputfile File");
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);
        JTextField tf_3 = new JTextField();
        tf_3.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_3, gbc);

        JButton btn_2 = new JButton("Generate");
        JButton btn_2a = new JButton("View");
        JButton btn_2b = new JButton("Append Label");
        Vector components = new Vector();
        components.add(btn_2);
        components.add(btn_2a);
        components.add(btn_2b);
        JPanel btnPanel = SwingComponents.createGroupPanel(components);

        gbc.gridx = 2;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btnPanel, gbc);

///////////////////////////////////////////////////////////////////////////////////////////////////
        JLabel label11 = new JLabel("NCI Thesaurus Roots");
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label11, gbc);

        JComboBox rootComboBox = SwingComponents.createNCItRootComboBox();
        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(rootComboBox, gbc);

        JButton btn_2c = new JButton("Filter");
        JButton btn_2d = new JButton("View");
        components = new Vector();
        components.add(btn_2c);
        components.add(btn_2d);
        JPanel btnPanel2 = SwingComponents.createGroupPanel(components);
        gbc.gridx = 2;
        gbc.gridy = 7;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btnPanel2, gbc);

//JLabel$Status|JLabel$
        JLabel label_5 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_5, gbc);
        JLabel label_6 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 8;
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
				if (s.equals("Generate")) {
					try {
						Vector w = new Vector();
						btn_2a.setEnabled(false);
						label_6.setText("");
						char delim = '|';
						String pattern = tf_2.getText();

						if (pattern.startsWith("H")) {
							String hierdatafile = tf_H.getText();
							HierarchyHelper hh = new HierarchyHelper(Utils.readFile(hierdatafile));
							String displayName = (String) rootComboBox.getSelectedItem();
							String root = getCode(displayName);
							Vector data = hh.get_transitive_closure_v4(root);
							String outputfile = root + "_hier_data.txt";
							Utils.saveToFile(outputfile, data);
							tf_3.setText(outputfile);
							label_6.setText("Output file generated as " + outputfile + ".");
							btn_2a.setEnabled(true);
							btn_2c.setEnabled(false);
							return;
						}

						Vector u = StringUtils.parseData(pattern, '|');
						String filename = null;
						if (pattern.startsWith("A")) {
							filename = tf_A.getText();
						} else if (pattern.startsWith("R")) {
							filename = tf_R.getText();
						} else if (u.size() == 1) {
							filename = tf_P.getText();
						} else {
							filename = tf_X.getText();
						}
						Vector v = Utils.readFile(filename);
						for (int i=0; i<v.size(); i++) {
							String line = (String) v.elementAt(i);
							Vector u2 = StringUtils.parseData(line, delim);
							String s2 = (String) u2.elementAt(0);
							if (StringUtils.isNCItCode(s2)) {
								boolean match = DelimitedDataExtractor.contains(line, pattern, delim);
								if (match) {
									w.add(line);
								}
							}
						}
						String outputfile = (String) u.elementAt(0) + ".txt";
						Utils.saveToFile(outputfile, w);
						tf_3.setText(outputfile);
						label_6.setText("Output file generated as " + outputfile + ".");
						btn_2a.setEnabled(true);
						btn_2c.setEnabled(true);
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_2a.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					try {
						ApplicationLauncher.launch(tf_3.getText());
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_2c.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Filter")) {
					try {
						String hierdatafile = tf_H.getText();
						HierarchyHelper hh = new HierarchyHelper(Utils.readFile(hierdatafile));
						String displayName = (String) rootComboBox.getSelectedItem();
						String root = getCode(displayName);
						Vector codes = hh.get_transitive_closure_v3(root);
						Vector w = new Vector();
						String filename = tf_3.getText();
						Vector v = Utils.readFile(filename);
						System.out.println("v: " + v.size());
						for (int i=0; i<v.size(); i++) {
							String line = (String) v.elementAt(i);
							Vector u = StringUtils.parseData(line, '|');
							String code = (String) u.elementAt(1);
							if (codes.contains(code)) {
								w.add(line);
							}
						}
						int n = filename.lastIndexOf(".");
						String outputfile = filename.substring(0, n) + "_" + rootComboBox.getSelectedIndex() + ".txt";
						Utils.saveToFile(outputfile, w);
						label_6.setText("Output file generated as " + outputfile + " (count: " + w.size() + ").");
						tf_3.setText(outputfile);
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_2d.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					ApplicationLauncher.launch(tf_3.getText());
				}
			}
        });

        btn_2b.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Append Label")) {
					Vector w = new Vector();
					try {
						String hierdatafile = tf_H.getText();
						HierarchyHelper hh = new HierarchyHelper(Utils.readFile(hierdatafile));
						String filename = tf_3.getText();
						Vector v = Utils.readFile(filename);
						w = hh.appendLabel(v, '|');
						w = new SortUtils().quickSort(w);
						Utils.saveToFile(filename, w);
						label_6.setText("File generated as " + filename + ".");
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
