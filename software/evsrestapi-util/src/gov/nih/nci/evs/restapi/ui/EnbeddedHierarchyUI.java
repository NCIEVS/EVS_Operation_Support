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

public class EnbeddedHierarchyUI {
	static String NCIT_OWL = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.owlfile; //"ThesaurusInferred_forTS.owl";
	static String PARENT_CHILD_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.hierfile; // "parent_child.txt";

    public static void getConceptsInSTYReport() {
		File f = new File("sty_report.txt");
		if (!f.exists()) {
			System.out.println("File " + "sty_report.txt" + " does not exist.");
			return;
		}
		Vector v = Utils.readFile("sty_report.txt");
		Vector w = new Vector();
		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line,'\t');
			String parentCode = (String) u.elementAt(1);
			String childCode = (String) u.elementAt(3);
			if (!w.contains(parentCode)) {
				w.add(parentCode);
			}
			if (!w.contains(childCode)) {
				w.add(childCode);
			}
		}
		Utils.saveToFile("codes.txt", w);
	}

    public static void main(String[] args) {
        getConceptsInSTYReport();
        // Create the main frame
        JFrame frame = new JFrame("ConceptsInNCItHierarchy");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel label_1a = new JLabel("NCIt Hierarchy data File");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_1a, gbc);
        JTextField tf_1a = new JTextField();
        tf_1a.setText(PARENT_CHILD_FILE);
        tf_1a.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_1a, gbc);
        JButton btn_1a = SwingComponents.createFileChooserButton("Select File", "Text|txt", tf_1a);
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1a, gbc);

//JLabel$NCIt Root Concepts|JComboBox$to be populated
        JLabel label_2 = new JLabel("NCIt Root Concepts");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
		HierarchyHelper hh = new HierarchyHelper(Utils.readFile(tf_1a.getText()));
		String[] options = hh.get_roots();
        JComboBox<String> combobox_1 = new JComboBox<>(options);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(combobox_1, gbc);

//JLabel$Code Set|JTextField|JButton$Browse|JButton$Run
        JLabel label_3 = new JLabel("Code Set");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JTextField tf_2 = new JTextField();
        tf_2.setPreferredSize(new Dimension(600, 30));
        tf_2.setText("codes.txt");
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_2, gbc);
        JButton btn_2 = SwingComponents.createFileChooserButton("Select File", "OWL|owl;XML|xml;RDF|rdf;Text|txt;Java|java", tf_2);
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);
        JButton btn_3a = new JButton("View");
        gbc.gridx = 3;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3a, gbc);
        /*
        JButton btn_3 = new JButton("Run");
        gbc.gridx = 4;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3, gbc);
        */

        JLabel label_3a = new JLabel("Embedded Hierarhy Data File");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3a, gbc);
        JTextField tf_3 = new JTextField();
        tf_3.setPreferredSize(new Dimension(600, 30));
        tf_3.setEditable(false);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_3, gbc);
        JButton btn_3 = new JButton("Generate");
        JButton btn_3b = new JButton("View");
        JButton btn_3c = new JButton("Tree");
        /*
        JButton btn_3 = new JButton("Generate");
        gbc.gridx = 2;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3, gbc);
        JButton btn_3b = new JButton("View");
        btn_3b.setEnabled(false);
        gbc.gridx = 3;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3b, gbc);

        JButton btn_3c = new JButton("Tree");
        btn_3c.setEnabled(false);
        gbc.gridx = 4;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3c, gbc);
        */

        Vector<Component> components = new Vector();
        components.add(btn_3);
        components.add(btn_3b);
        components.add(btn_3c);
        JPanel buttonPanel = SwingComponents.createButtonPanel(components);
        gbc.gridx = 2;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(buttonPanel, gbc);

//JLabel$Status|JLabel$
        JLabel label_4 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);
        JLabel label_5 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_5, gbc);
        btn_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Browse")) {
					try {

					} catch (Exception ex) {

					}
				}
			}
        });
        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Generate")) {
					try {
						tf_3.setText("");
						//EmbeddedHierarchy eh = new EmbeddedHierarchy(hh.get_rel_vec());
						String item = (String) combobox_1.getSelectedItem();
						int n1 = item.lastIndexOf("(");
						int n2 = item.lastIndexOf(")");
						String root = item.substring(n1+1, n2);
						System.out.println(root);
						label_5.setText("Selected root: " + item);
						String codeFile = tf_2.getText();
						Vector v = Utils.readFile(codeFile);
						HashSet nodeSet = Utils.vector2HashSet(v);
						Vector w = hh.getEmbeddedHierarchyData(root, nodeSet);

						int index = combobox_1.getSelectedIndex();
						label_5.setText("Selected index: " + index);
						int n = codeFile.lastIndexOf(".");
						String outputfile = codeFile.substring(0, n) + "_" + n + ".txt";
						Utils.saveToFile(outputfile, w);
						tf_3.setText(outputfile);
						btn_3b.setEnabled(true);
						btn_3c.setEnabled(true);

					} catch (Exception ex) {

					}
				}
			}
        });
        btn_3a.addActionListener(new ActionListener() {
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
        btn_3b.addActionListener(new ActionListener() {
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
        btn_3c.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Tree")) {
					try {
						//ASCII tree
						String treedata = tf_3.getText();
						HierarchyHelper hh_1 = new HierarchyHelper(Utils.readFile(treedata));
						int n = treedata.lastIndexOf(".");
						String treefile = treedata.substring(0, n) + "_tree.txt";
						PrintWriter pw = null;
						try {
							pw = new PrintWriter(treefile, "UTF-8");
							hh_1.printTree(pw);
						} catch (Exception ex) {
                            ex.printStackTrace();
						} finally {
							try {
								pw.close();
								System.out.println("Output file " + treefile + " generated.");
							} catch (Exception ex) {
								ex.printStackTrace();
							}
						}
						//HTML tree
						String item = (String) combobox_1.getSelectedItem();
						int n1 = item.lastIndexOf("(");
						int n2 = item.lastIndexOf(")");
						String root = item.substring(n1+1, n2);
						TreeDrawer.run(root, false);
						ApplicationLauncher.launch(root + "_Hierarchy.html");
						label_5.setText(root + "_Hierarchy.html generated.");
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
