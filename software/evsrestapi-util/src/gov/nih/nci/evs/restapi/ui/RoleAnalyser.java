package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.appl.*;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class RoleAnalyser {

	static String NCIT_OWL = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.owlfile; //"ThesaurusInferred_forTS.owl";
	static String PARENT_CHILD_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.hierfile; // "parent_child.txt";
	static String RESTRICTION_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.rolefile; //"roles.txt";
	static String AXIOM_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.axiomfile;
	static String A8_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.subsetfile;
	static String PROPERTY_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.propertyfile;
	static String ASSOCIATION_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.associationfile;

    static HashMap code2LabelMap = null;

	public static String getDisplayName(String line) {
		Vector u = StringUtils.parseData(line, '|');
		return (String) u.elementAt(0) + " (" + (String) u.elementAt(1) + ")";
	}

	public static String[] properties = null;
	public static String[] associations = null;
	public static String[] roles = null;

    static {
		code2LabelMap = new HashMap();
		//C1000|rdfs:label|Recombinant Amphiregulin
		Vector v = Utils.readFile(PROPERTY_FILE);
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String propCode = (String) u.elementAt(1);
			if (propCode.compareTo("rdfs:label") == 0) {
				code2LabelMap.put((String) u.elementAt(0), (String) u.elementAt(2));
			}
		}

		v = Utils.readFile("supportedProperties.txt");
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			String displayName = getDisplayName(line);
			w.add(displayName);
		}
		properties = new String[w.size()+1];
		properties[0] = "";
		for (int k=1; k<w.size(); k++) {
			properties[k] = (String) w.elementAt(k);
		}

		v = Utils.readFile("supportedRoles.txt");
		w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			String displayName = getDisplayName(line);
			w.add(displayName);
		}
		roles = new String[w.size()+1];
		roles[0] = "";
		for (int k=1; k<w.size(); k++) {
			roles[k] = (String) w.elementAt(k);
		}

		v = Utils.readFile("supportedAssociations.txt");
		w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			String displayName = getDisplayName(line);
			w.add(displayName);
		}
		associations = new String[w.size()+1];
		associations[0] = "";
		for (int k=1; k<w.size(); k++) {
			associations[k] = (String) w.elementAt(k);
		}
	}

	public static String getLabel(String code) {
		return (String) code2LabelMap.get(code);
	}

	public String[] getTableHeadings(String datafile) {
		char delim = '|';
	    Vector v = Utils.readFile(datafile);
	    int m = datafile.lastIndexOf(".");
	    //title = datafile.substring(0, m);
	    String firstLine = (String) v.elementAt(0);
	    if (firstLine.indexOf("\t") == -1) {
			delim = '|';
		}
	    Vector u = StringUtils.parseData(firstLine, delim);
	    String[] headings = new String[u.size()];
	    for (int i=0; i<u.size(); i++) {
			String heading = (String) u.elementAt(i);
			headings[i] = heading;
		}
		return headings;
	}

	public static String getCode(String selectedItem) {
		int n = selectedItem.lastIndexOf("(");
		return selectedItem.substring(n+1, selectedItem.length()-1);
	}

	public static String getName(String selectedItem) {
		int n = selectedItem.lastIndexOf("(");
		return selectedItem.substring(0, n-1);
	}

//C1000|rdfs:label|Recombinant Amphiregulin
	public static String extractProperties(String filename, String selectedItem) {
        String propName = getName(selectedItem);
        String propCode = getCode(selectedItem);
        Vector v = Utils.readFile(filename);
        Vector w0 = new Vector();
        Vector w = new Vector();
        String assoCode = null;
        w0.add("Source Label|Source Code|Property Value");
        for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String propertyCode = (String) u.elementAt(1);
			if (propertyCode.compareTo(propCode) == 0) {
				String srcCode = (String) u.elementAt(0);
				String srcLabel = getLabel(srcCode);
				String propertyValue = (String) u.elementAt(2);
				w.add(srcLabel + "|" + srcCode + "|" + propertyValue);
			}
		}
		w0.addAll(new SortUtils().quickSort(w));
		String outputfile = propCode + ".txt";
		Utils.saveToFile(outputfile, w0);
		return outputfile;
	}

	public static String extractAssociations(String filename, String selectedItem) {
        String propName = getName(selectedItem);
        String propCode = getCode(selectedItem);
        Vector v = Utils.readFile(filename);
        Vector w0 = new Vector();
        Vector w = new Vector();
        String assoCode = null;
        w0.add("Source Label|Source Code|Target Label|Target Code");
        for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String propertyCode = (String) u.elementAt(1);
			if (propertyCode.compareTo(propCode) == 0) {
				String srcCode = (String) u.elementAt(0);
				String targetCode = (String) u.elementAt(2);
				String srcLabel = getLabel(srcCode);
				String targetLabel = getLabel(targetCode);
				w.add(srcLabel + "|" + srcCode + "|" + targetLabel + "|" + targetCode);
			}
		}
		w0.addAll(new SortUtils().quickSort(w));
		String outputfile = propCode + ".txt";
		Utils.saveToFile(outputfile, w0);
		return outputfile;
	}

////Severe Cardiac Valve Regurgitation|C100012|Disease_Has_Associated_Anatomic_Site|R100|Cardiovascular System|C12686
//C10001|R123|C405

	public static String extractRestrictions(String filename, String selectedItem) {
		HierarchyHelper hh = new HierarchyHelper(Utils.readFile(PARENT_CHILD_FILE));

        String associationName = getName(selectedItem);
        String associationCode = getCode(selectedItem);
        Vector v = Utils.readFile(filename);
        Vector w0 = new Vector();
        Vector w = new Vector();
        String assoCode = null;
        w0.add("Source Label|Source Code|Target Label|Target Code");
        for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			assoCode = (String) u.elementAt(1);
			if (assoCode.compareTo(associationCode) == 0) {
				String srcCode = (String) u.elementAt(0);
				String targetCode = (String) u.elementAt(2);
				String srcLabel = hh.getLabel(srcCode);
				String targetLabel = hh.getLabel(targetCode);
				w.add(srcLabel + "|" + srcCode + "|" + targetLabel + "|" + targetCode);
			}
		}
		w0.addAll(new SortUtils().quickSort(w));
		String outputfile = assoCode + ".txt";
		Utils.saveToFile(outputfile, w0);
		return outputfile;
	}

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("Role Analyzer");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300, 200);
        frame.setLayout(new FlowLayout());
        JLabel label_4 = new JLabel("Status");
        JLabel label_5 = new JLabel("");
        JLabel label_u = new JLabel("Output File");
        JTextField tf_u = new JTextField();
        tf_u.setPreferredSize(new Dimension(600, 30));

        JButton btn3c = new JButton("Preview");
        JButton btn3d = new JButton("Generate");
        JTextField tf_u2 = new JTextField();
        tf_u2.setPreferredSize(new Dimension(600, 30));

        JComboBox<String> comboBox1 = new JComboBox<>(properties);
        // Optional: make the combo box not editable
        comboBox1.setEditable(false);
        // Create a label to display the selected item
        JLabel label1 = new JLabel("Properties: ");
        // Add an ActionListener to handle selection changes

        comboBox1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selected = (String) comboBox1.getSelectedItem();
                //selectionLabel1.setText("Selected property: " + selected);
            }
        });

        JButton btn1 = new JButton("Table");
        btn1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Table")) {
					String title = (String) comboBox1.getSelectedItem();
					String selectedItem = (String) comboBox1.getSelectedItem();
					String datafile = extractProperties(PROPERTY_FILE, selectedItem);
					//TableDialog d = new TableDialog(frame, title, datafile);
					TableDialog tableDialog = new TableDialog(datafile, title, true);
					tableDialog.setSize(400, 300);
					tableDialog.setVisible(true);
					tf_u2.setText(datafile);
				}
			}
        });


         JComboBox<String> comboBox2 = new JComboBox<>(roles);
        // Optional: make the combo box not editable
        comboBox2.setEditable(false);
        // Create a label to display the selected item
        JLabel label2 = new JLabel("Roles: ");
        // Add an ActionListener to handle selection changes
        comboBox2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selected = (String) comboBox2.getSelectedItem();
                //selectionLabel.setText("Selected role: " + selected);
            }
        });

        JButton btn2 = new JButton("Table");
        btn2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Table")) {
					String title = (String) comboBox2.getSelectedItem();
					String selectedItem = (String) comboBox2.getSelectedItem();
					System.out.println(selectedItem);
					String datafile = extractRestrictions(RESTRICTION_FILE, selectedItem);

					//TableDialog d = new TableDialog(frame, title, datafile);
					TableDialog tableDialog = new TableDialog(datafile, title, true);
					tableDialog.setSize(400, 300);
					tableDialog.setVisible(true);
					tf_u2.setText(datafile);
				}
			}
        });

        JComboBox<String> comboBox3 = new JComboBox<>(associations);
        // Optional: make the combo box not editable
        comboBox3.setEditable(false);
        // Create a label to display the selected item
        JLabel label3 = new JLabel("Associations: ");
        // Add an ActionListener to handle selection changes
        comboBox3.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selected = (String) comboBox3.getSelectedItem();
                //selectionLabel.setText("Selected role: " + selected);
            }
        });

        JButton btn3 = new JButton("Table");
        btn3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Table")) {
					String title = (String) comboBox3.getSelectedItem();
					String selectedItem = (String) comboBox3.getSelectedItem();
					String datafile = extractAssociations(ASSOCIATION_FILE, selectedItem);
					//TableDialog d = new TableDialog(frame, title, datafile);
					TableDialog tableDialog = new TableDialog(datafile, title, true);
					tableDialog.setSize(400, 300);
					tableDialog.setVisible(true);
					tf_u2.setText(datafile);
				}
			}
        });

        btn3c.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Preview")) {
					ApplicationLauncher.launch(tf_u2.getText());
				}
			}
        });


        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        // Put constraints on different buttons
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(label1, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(comboBox1, gbc);

        gbc.gridx = 2;
        gbc.gridy = 0;
        panel.add(btn1, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(label2, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(comboBox2, gbc);

        gbc.gridx = 2;
        gbc.gridy = 1;
        panel.add(btn2, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(label3, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(comboBox3, gbc);

        gbc.gridx = 2;
        gbc.gridy = 2;
        panel.add(btn3, gbc);

        JLabel label11 = new JLabel("NCI Thesaurus Roots");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label11, gbc);

        JComboBox rootComboBox = SwingComponents.createNCItRootComboBox();
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(rootComboBox, gbc);

        JLabel label12 = new JLabel("User Specified Root");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label12, gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_u, gbc);

        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn3d, gbc);

        JButton btn1a = new JButton("Append Root(s)");

        btn3d.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Generate")) {
					label_5.setText("");
					HierarchyHelper hh = new HierarchyHelper(Utils.readFile(PARENT_CHILD_FILE));
					String root = tf_u.getText();
					root = root.trim();
					if (root.length() == 0) {
						String displayName = (String) rootComboBox.getSelectedItem();
						System.out.println(displayName);
						int rootIndex = rootComboBox.getSelectedIndex();
						String rootName = getName(displayName);
						root = getCode(displayName);
				    }
					System.out.println(root);
					Vector w = hh.get_transitive_closure_v2(root);
					int propType = 0;
					String selectedItem = (String) comboBox1.getSelectedItem();
					if (selectedItem.length() > 0) {
						propType = 1;
					}
					if (propType == 0) {
						selectedItem = (String) comboBox2.getSelectedItem();
						if (selectedItem.length() > 0) {
							propType = 2;
						}
					}
					if (propType == 0) {
						selectedItem = (String) comboBox3.getSelectedItem();
						if (selectedItem.length() > 0) {
							propType = 3;
						}
					}
					if (propType == 1) {
						String propCode = getCode(selectedItem);
						String datafile = extractProperties(PROPERTY_FILE, selectedItem);
						HashMap hmap = Utils.createMultiValuedHashMap(Utils.readFile(datafile), '|', 1, 2, false);
						System.out.println("createMultiValuedHashMap: " + hmap.keySet().size());
						Vector w0 = new Vector();
						for (int i=0; i<w.size(); i++) {
							String line = (String) w.elementAt(i);
							Vector u = StringUtils.parseData(line, '|');
							String code = (String) u.elementAt(1);
							Vector values = (Vector) hmap.get(code);
							String delimitedLn = Utils.vector2DelimitedString(values, ';');
							w0.add(line + "|" + delimitedLn);
						}
						int selectedIdx = comboBox1.getSelectedIndex();
						String outputfile = root + "_" + propType + "_" + selectedIdx + ".txt";
						Utils.saveToFile(outputfile, w0);
						label_5.setText("Output file generated as " + outputfile + ".");
					} else if (propType == 2) {
						String propCode = getCode(selectedItem);
						String datafile = extractProperties(RESTRICTION_FILE, selectedItem);
						HashMap hmap = Utils.createMultiValuedHashMap(Utils.readFile(datafile), '|', 1, 2, false);
						System.out.println("createMultiValuedHashMap: " + hmap.keySet().size());
						Vector w0 = new Vector();
						for (int i=0; i<w.size(); i++) {
							String line = (String) w.elementAt(i);
							Vector u = StringUtils.parseData(line, '|');
							String code = (String) u.elementAt(1);
							Vector values = (Vector) hmap.get(code);
							String delimitedLn = Utils.vector2DelimitedString(values, ';');
							w0.add(line + "|" + delimitedLn);
						}
						int selectedIdx = comboBox2.getSelectedIndex();
						String outputfile = root + "_" + propType + "_" + selectedIdx + ".txt";
						Utils.saveToFile(outputfile, w0);
						label_5.setText("Output file generated as " + outputfile + ".");
					} else if (propType == 3) {
						String propCode = getCode(selectedItem);
						String datafile = extractProperties(ASSOCIATION_FILE, selectedItem);
						HashMap hmap = Utils.createMultiValuedHashMap(Utils.readFile(datafile), '|', 1, 2, false);
						System.out.println("createMultiValuedHashMap: " + hmap.keySet().size());
						Vector w0 = new Vector();
						for (int i=0; i<w.size(); i++) {
							String line = (String) w.elementAt(i);
							Vector u = StringUtils.parseData(line, '|');
							String code = (String) u.elementAt(1);
							Vector values = (Vector) hmap.get(code);
							String delimitedLn = Utils.vector2DelimitedString(values, ';');
							w0.add(line + "|" + delimitedLn);
						}
						int selectedIdx = comboBox3.getSelectedIndex();
						String outputfile = root + "_" + propType + "_" + selectedIdx + ".txt";
						Utils.saveToFile(outputfile, w0);
						label_5.setText("Output file generated as " + outputfile + ".");
						tf_u2.setText(outputfile);
					}
				}
			}
        });

        JButton btn3b = new JButton("View");
        btn3b.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					ApplicationLauncher.launch(tf_u2.getText());
					/*
					String root = tf_u.getText();
					root = root.trim();
					if (root.length() == 0) {
						String displayName = (String) rootComboBox.getSelectedItem();
						System.out.println(displayName);
						int rootIndex = rootComboBox.getSelectedIndex();
						String rootName = getName(displayName);
						root = getCode(displayName);
				    }

					//int rootIndex = rootComboBox.getSelectedIndex();
					//String root = getCode(displayName);

					int propType = 0;
					String selectedItem = (String) comboBox1.getSelectedItem();
					int selectedIndex = comboBox1.getSelectedIndex();
					if (selectedItem.length() > 0) {
						propType = 1;
					}
					if (propType == 0) {
						selectedItem = (String) comboBox2.getSelectedItem();
						selectedIndex = comboBox2.getSelectedIndex();
						if (selectedItem.length() > 0) {
							propType = 2;
						}
					}
					if (propType == 0) {
						selectedItem = (String) comboBox3.getSelectedItem();
						selectedIndex = comboBox3.getSelectedIndex();
						if (selectedItem.length() > 0) {
							propType = 3;
						}
					}
					if (propType != 0) {
						String outputfile = root + "_" + propType + "_" + selectedIndex + ".txt";
						ApplicationLauncher.launch(outputfile);
					}
					*/
				}
			}
        });


        btn1a.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				Vector w = new Vector();
				if (s.equals("Append Root(s)")) {
					HierarchyHelper hh = new HierarchyHelper(Utils.readFile(PARENT_CHILD_FILE));
					Vector roots = hh.getRoots();
					Utils.dumpVector(PARENT_CHILD_FILE, roots);
					String inputfile = tf_u2.getText();
					Vector v = Utils.readFile(inputfile);
					w.add((String) v.elementAt(0) + "|Root(s)");

					for (int i=1; i<v.size(); i++) {
						String line = (String) v.elementAt(i);
						Vector u = StringUtils.parseData(line, '|');
						String code = (String) u.elementAt(u.size()-1);
						Vector ancestors = hh.getAncestorCodes(code);
						if (ancestors != null && ancestors.size() > 0) {
							StringBuffer buf = new StringBuffer();
							for (int j=0; j<ancestors.size(); j++) {
								String t = (String) ancestors.elementAt(j);
							    if (roots.contains(t)) {
									buf.append(hh.getLabel(t) + " (" + t + ")").append("$");
								}
							}
							String s2 = buf.toString();
							if (s2.length()> 0) {
								s2 = s2.substring(0, s2.length()-1);
							}
							w.add(line + "|" + s2);
						} else {
							w.add(line + "|");
						}
					}

					System.out.println("w: " + w.size());
					int n = inputfile.lastIndexOf(".");
					String outputfile = inputfile.substring(0, n) + "a.txt";
					Utils.saveToFile(outputfile, w);
					tf_u2.setText(outputfile);
					label_5.setText("Output file " + outputfile + " generate.");
				}
			}
        });


        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_u, gbc);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_u2, gbc);

        Vector<Component> components = new Vector();
        components.add(btn3c);
        components.add(btn1a);
        components.add(btn3b);
        JPanel btnPanel = SwingComponents.createButtonPanel(components);
        gbc.gridx = 2;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btnPanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);

        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_5, gbc);

        frame.add(panel);

        // Make the frame visible
        frame.setVisible(true);
    }
}
