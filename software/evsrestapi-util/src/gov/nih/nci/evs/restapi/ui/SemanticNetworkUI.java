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

public class SemanticNetworkUI {
	static String NCIT_OWL = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.owlfile; //"ThesaurusInferred_forTS.owl";
	static String HIERARCHY_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.hierfile; //"ThesaurusInferred_forTS.owl";
	static String PROPERTY_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.propertyfile; //"ThesaurusInferred_forTS.owl";

    static String SEMANTIC_TYPE_EXCEL_FILE = "v3Semantic_Types.xlsx";
    static String SEMANTIC_TYPE_DATA_FILE = "STY_Model.txt";

	static String ncit_parent_child = HIERARCHY_FILE;
	static String sty_hier_data = "sty_hier_data.txt";
	static String ncit_sty_file = ConfigurationController.reportGenerationDirectory + File.separator + "parent_child_w_prop.txt";

	public static void postProcessing(String sty_report_v2_file) { //"sty_report_v2.txt"
		Vector v = Utils.readFile(sty_report_v2_file);
		int knt = 0;
		String curr_sty = null;
		Vector output_vec = new Vector();
		Vector outputVec = new Vector();
		String heading = "STY\tSTY Label\tConcept Label\tConcept Code\tConcept Definition\tParent Concept Label\tParent Concept Code\tParent Concept Definition\tParent STY Label\tParent STY\tParent STY Definition";
        HashSet sty_hset = new HashSet();
        Vector sty_vec = new Vector();
        for (int i=1; i<v.size(); i++) {
			String t = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(t, '\t');
			String sty = (String) u.elementAt(0);
			if (!sty_hset.contains(sty)) {
				sty_hset.add(sty);
				sty_vec.add(sty);
			}
		}

        for (int i=0; i<sty_vec.size(); i++) {
			String next_sty = (String) sty_vec.elementAt(i);
			System.out.println("next_sty: " + next_sty);

			outputVec = new Vector();
			for (int j=1; j<v.size(); j++) {
				String line = (String) v.elementAt(j);
				Vector u = StringUtils.parseData(line, '\t');
				String sty = (String) u.elementAt(0);
				if (sty.compareTo(next_sty) == 0) {
					outputVec.add(line);
				}
			}
			output_vec = new Vector();
			output_vec.add(heading);
			output_vec.addAll(outputVec);
			Utils.saveToFile("report_" + next_sty + ".txt", output_vec);
			System.out.println("report_" + next_sty + ".txt" + " generated.");
		}
    }

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("SemanticNetworkUI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Semantic Network Version|JTextField
        JLabel label_1 = new JLabel("Semantic Network Version");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_1, gbc);
        JTextField tf_1 = new JTextField();
        tf_1.setPreferredSize(new Dimension(600, 30));
        tf_1.setText("Semantic Network (2023AA)");
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_1, gbc);

        JButton btn_0 = new JButton("View");
        btn_0.setEnabled(false);
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_0, gbc);

//JLabel$STY Data File (from Excel)|JTextField|JButton$Browse
        JLabel label_2 = new JLabel("STY Excel File (xlsx)");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
        JTextField tf_2 = new JTextField();
        tf_2.setText(SEMANTIC_TYPE_EXCEL_FILE);
        tf_2.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_2, gbc);
        JButton btn_1 = SwingComponents.createFileChooserButton("Select Excel File", "Excel|xlsx", tf_2);
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);
        JButton btn_1a = new JButton("View");
        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1a, gbc);

//JLabel$NCIt Hierarchy File|JTextField|JButton$Browse
        JLabel label_3 = new JLabel("NCIt Hierarchy File");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JTextField tf_3 = new JTextField();
        tf_3.setPreferredSize(new Dimension(600, 30));
        tf_3.setText(HIERARCHY_FILE);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_3, gbc);
        JButton btn_2 = SwingComponents.createFileChooserButton("Select File", "OWL|owl;XML|xml;RDF|rdf;Text|txt;Java|java", tf_3);
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);

        JButton btn_2a = new JButton("View");
        gbc.gridx = 3;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2a, gbc);

//JLabel$NCIt Property File|JTextField|JButton$Browse
        JLabel label_4 = new JLabel("NCIt Property File");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);
        JTextField tf_4 = new JTextField();
        tf_4.setText(PROPERTY_FILE);
        tf_4.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_4, gbc);
        JButton btn_3 = SwingComponents.createFileChooserButton("Select File", "OWL|owl;XML|xml;RDF|rdf;Text|txt;Java|java", tf_4);
        gbc.gridx = 2;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3, gbc);

        JButton btn_3a = new JButton("View");
        gbc.gridx = 3;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3a, gbc);

//JLabel$NCIt Property File|JTextField|JButton$Browse
        JLabel label_4a = new JLabel("Output File");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4a, gbc);
        JTextField tf_5 = new JTextField();
        tf_5.setText("");
        tf_5.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_5, gbc);
        /*
        JButton btn_3b = SwingComponents.createFileChooserButton("Select File", "OWL|owl;XML|xml;RDF|rdf;Text|txt;Java|java", tf_4);
        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3b, gbc);
        */

        JButton btn_3c = new JButton("Generate");
        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3c, gbc);

        JButton btn_3d = new JButton("View");
        btn_3d.setEnabled(false);
        gbc.gridx = 3;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3d, gbc);

//JLabel$Status|JLabel$
        JLabel label_5 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_5, gbc);
        JLabel label_6 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 5;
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
        btn_1a.addActionListener(new ActionListener() {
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
         btn_2a.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					try {
						ApplicationLauncher.launchTextPad(tf_3.getText());
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Browse")) {
					try {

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
						ApplicationLauncher.launchTextPad(tf_4.getText());
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_3c.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Generate")) {
					try {
						SemanticNetwork.preprocessSTY();
						String outputfile = SemanticNetwork.qa(Utils.readFile(HIERARCHY_FILE), Utils.readFile(ncit_sty_file), Utils.readFile(sty_hier_data));
						String outputfile2 = SemanticNetwork.generateSTYGroupingTable();
						label_6.setText("Output file " + outputfile + " and " + outputfile2 + " generated.");
						tf_5.setText(outputfile);
						btn_3d.setEnabled(true);
						btn_0.setEnabled(true);
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_3d.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					try {
						ApplicationLauncher.launchTextPad(tf_5.getText());
					} catch (Exception ex) {

					}
				}
			}
        });
        btn_0.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					try {
						ApplicationLauncher.launchTextPad("sty_2023aa.txt");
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
