package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class OWLBasedApplRunner {
	public static String HIER_FILE = "parent_child.txt";
	public static String ROLE_FILE = "roles.txt";
	public static String PROPERTY_FILE = "properties.txt";
	public static String OBJECT_PROPERTY_FILE = "objectProperies.txt";

	public static String ANNOTATION_PROPERTIES_FILE = "supported_properties.txt";

	public static String SEMANTIC_TYPE_FILE = "P106.txt";
	public static String AXIOM_FILE = "axioms.txt";
	public static String ASSOCIATION_FILE = "associations.txt";
	public static String VS_FILE = "A8.txt";
	public static String DATATYPE_FILE = "datatypes.txt";

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("OWLBasedApplRunner");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$NCIt OWL|JTextField|JButton$Browse
        JLabel label_1 = new JLabel("NCIt OWL");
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
        JButton btn_1 = SwingComponents.createFileChooserButton("Select File", "OWL|owl", tf_1);
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);
//JLabel$Data Files|ComboCheckBox$Hierarchy;Axiom;Subset;Association;Property|JButton$Generate
        JLabel label_2 = new JLabel("Data Files");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
        String valueStr = "Hierarchy;Axiom;Restriction;Subset;Association;Property;Object Property;Annotation Property;Datatype Property;";
        JCheckBox[] checkBoxes  = ComboCheckBox.createComboCheckBox(valueStr, ';');
        for (int i=0; i<checkBoxes.length; i++) {
			JCheckBox checkbox = checkBoxes[i];
			checkbox.setSelected(true);
		}

        JComboBox<JCheckBox> combocheckbox_0 = ComboCheckBox.createComboCheckBox(checkBoxes);
        combocheckbox_0.setPreferredSize(new Dimension(600, 30));
        JLabel label_a = new JLabel();

        JPanel panel_1 = new JPanel();
        panel_1.add(combocheckbox_0);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(panel_1, gbc);
        JButton btn_2 = new JButton("Generate");
        ComboCheckBox.addComboCheckBoxActionListener(frame, btn_2, checkBoxes, label_a);

        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);

        //////////////////////////////////////////////////////////////////
        JLabel label_3a = new JLabel("Java Class");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3a, gbc);
        JTextField tf_2 = new JTextField();
        tf_2.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_2, gbc);
        JButton btn_1a = SwingComponents.createFileChooserButton("Select File", "Java|java", tf_2);
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1a, gbc);
        JButton btn_3 = new JButton("Execute");
        gbc.gridx = 3;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3, gbc);

//JLabel$Status|JLabel$|JButton$Execute
        JLabel label_3 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JLabel label_4 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);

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
                        String selected = label_a.getText();
                        System.out.println(selected);
					} catch (Exception ex) {

					}
				}
			}

			public void generateDataFiles(String owlfile) {
				long ms = System.currentTimeMillis();
				String outputDir = System.getProperty("user.dir");
				OWLScanner owlscanner = new OWLScanner(owlfile);
				// Axiom file
				Vector w = ScannerUtils.extractAxioms(owlscanner.get_owl_vec());
				String outputfile = outputDir + File.separator + AXIOM_FILE;
				Utils.saveToFile(outputfile, w);
				HTMLDecoder.run(outputfile);
				long size = NCItUtils.getFileSize(outputfile);
				System.out.println(outputfile + " generated. (Number of lines: " + w.size() + ", File size: " + size + ")");

				// Hierarchy file
				w = owlscanner.extractHierarchicalRelationships(owlscanner.get_owl_vec());
				outputfile = outputDir + File.separator + HIER_FILE;
				Utils.saveToFile(outputfile, w);
				HTMLDecoder.run(outputfile);
				size = NCItUtils.getFileSize(outputfile);
				System.out.println(outputfile + " generated. (Number of lines: " + w.size() + ", File size: " + size + ")");

				// Role file
				w = owlscanner.extractOWLRestrictions(owlscanner.get_owl_vec());
				outputfile = outputDir + File.separator + ROLE_FILE;
				Utils.saveToFile(outputfile, w);
				size = NCItUtils.getFileSize(outputfile);
				System.out.println(outputfile + " generated. (Number of lines: " + w.size() + ", File size: " + size + ")");

				// Value set file
				w = owlscanner.extractAssociations(owlscanner.get_owl_vec(), "A8");
				outputfile = outputDir + File.separator + VS_FILE;
				Utils.saveToFile(outputfile, w);
				size = NCItUtils.getFileSize(outputfile);
				System.out.println(outputfile + " generated. (Number of lines: " + w.size() + ", File size: " + size + ")");

				// Association file
				w = owlscanner.extractAssociations(owlscanner.get_owl_vec());
				outputfile = outputDir + File.separator + ASSOCIATION_FILE;
				Utils.saveToFile(outputfile, w);
				size = NCItUtils.getFileSize(outputfile);
				System.out.println(outputfile + " generated. (Number of lines: " + w.size() + ", File size: " + size + ")");

				// Properety file
				w = owlscanner.extractProperties(owlscanner.get_owl_vec());
				outputfile = outputDir + File.separator + PROPERTY_FILE;
				Utils.saveToFile(outputfile, w);
				HTMLDecoder.run(outputfile);
				size = NCItUtils.getFileSize(outputfile);
				System.out.println(outputfile + " generated. (Number of lines: " + w.size() + ", File size: " + size + ")");

				// Object property file
				w = owlscanner.extractObjectProperties(owlscanner.get_owl_vec());
				outputfile = outputDir + File.separator + OBJECT_PROPERTY_FILE;
				Utils.saveToFile(outputfile, w);
				HTMLDecoder.run(outputfile);
				size = NCItUtils.getFileSize(outputfile);
				System.out.println(outputfile + " generated. (Number of lines: " + w.size() + ", File size: " + size + ")");

				// Annotation properties file
				w = owlscanner.getSupportedProperties();
				outputfile = outputDir + File.separator + ANNOTATION_PROPERTIES_FILE;
				Utils.saveToFile(outputfile, w);
				HTMLDecoder.run(outputfile);
				size = NCItUtils.getFileSize(outputfile);
				System.out.println(outputfile + " generated. (Number of lines: " + w.size() + ", File size: " + size + ")");

				// Datatype file
				w = owlscanner.extractEnumDataTypes(owlscanner.get_owl_vec());
				outputfile = outputDir + File.separator + DATATYPE_FILE;
				Utils.saveToFile(outputfile, w);
				size = NCItUtils.getFileSize(outputfile);
				System.out.println(outputfile + " generated. (Number of lines: " + w.size() + ", File size: " + size + ")");

				w.clear();
				owlscanner.get_owl_vec().clear();
				System.out.println("\tTotal run time (ms): " + (System.currentTimeMillis() - ms));
			}
        });
        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Execute")) {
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
