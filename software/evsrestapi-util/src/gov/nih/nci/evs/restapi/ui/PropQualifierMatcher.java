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

public class PropQualifierMatcher {
	static String NCIT_OWL = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.owlfile;
	static String AXIOM_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.axiomfile;

	static String EOL = "\n";

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("PropQualifierUI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel label1 = new JLabel("Select Axiom File");
        JTextField tf1 = new JTextField();
        tf1.setPreferredSize(new Dimension(600, 30));
        tf1.setText(AXIOM_FILE);

        String title = "Select Axiom File";
        Vector extensionFilters = new Vector();
        //extensionFilters.add("OWL|owl");
        //extensionFilters.add("XML|xml");
        //extensionFilters.add("RDF|rdf");
        extensionFilters.add("Text|txt");
	    JButton btn1 = SwingComponents.createFileChooserButton(title, extensionFilters, tf1);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label1, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf1, gbc);

        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn1, gbc);


//JLabel$Property|JComboBox$to be modified
        JLabel label_1 = new JLabel("Property");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_1, gbc);
        String[] options = PropertyQualifier.get_PROPERTY_LIST();
        JComboBox<String> combobox_1 = new JComboBox<>(options);
        combobox_1.setPreferredSize(new Dimension(600, 30));
        combobox_1.setSelectedIndex(0);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(combobox_1, gbc);
//JLabel$Qualifier|JComboBox$to be modified


        JLabel label_2 = new JLabel("Qualifier");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);

        options = PropertyQualifier.get_QUALIFIER_LIST(options[0]);
        JComboBox<String> combobox_2 = new JComboBox<>(options);
        combobox_2.setPreferredSize(new Dimension(600, 30));

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(combobox_2, gbc);

        JButton valueBtn = new JButton("Values");
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(valueBtn, gbc);

        JLabel label_2a = new JLabel("Select Qualifier Value");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2a, gbc);

        JTextPane tp_1 = new JTextPane();
        JScrollPane scrollPane = SwingComponents.createJScrollPane4JTextPane(tp_1);

        tp_1.setPreferredSize(new Dimension(600, 300));
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollPane, gbc);
		//JLabel$Status|JLabel$
		JButton viewBtn = new JButton("View");
		JButton selectBtn = new JButton("Select");
        Vector btn_vec = new Vector();
        //btn_vec.add(viewBtn);
        btn_vec.add(selectBtn);
        boolean vertical = true;
        JPanel btnPanel = SwingComponents.createButtonGroupPanel(btn_vec, vertical);
        gbc.gridx = 2;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btnPanel, gbc);

        JLabel label_a = new JLabel("Qualifier Values");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_a, gbc);

        JTextField tf_3 = new JTextField("");
        tf_3.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_3, gbc);

        JButton clearBtn = new JButton("Clear");
        JButton generateBtn = new JButton("Generate");
        btn_vec = new Vector();
        btn_vec.add(generateBtn);
        //btn_vec.add(viewBtn);
        //btn_vec.add(clearBtn);
        vertical = true;
        JPanel btnPanel2 = SwingComponents.createButtonGroupPanel(btn_vec, vertical);

        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btnPanel2, gbc);

        JLabel label_2b = new JLabel("Output File");
        JTextField tf2 = new JTextField();
        //tf1.setPreferredSize(new Dimension(600, 30));
        tf2.setText("");
        tf2.setPreferredSize(new Dimension(600, 30));

        title = "Select Output File";
        extensionFilters = new Vector();
        extensionFilters.add("Text|txt");
	    //JButton btn1a = SwingComponents.createFileChooserButton(title, extensionFilters, tf2);
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2b, gbc);
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf2, gbc);

        JButton btn1b = new JButton("View");
        JButton btn1c = new JButton("Removed Retired");
        btn_vec = new Vector();
        btn_vec.add(btn1b);
        btn_vec.add(btn1c);
        vertical = true;
        JPanel btnPanela = SwingComponents.createButtonGroupPanel(btn_vec, vertical);
        gbc.gridx = 2;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btnPanela, gbc);

/////////////////////////////////////////////////
        title = "Select Term File";
        extensionFilters = new Vector();
        extensionFilters.add("Text|txt");
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2b, gbc);

        JTextField tf3 = new JTextField();
        tf3.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf3, gbc);

        JButton btn1d = new JButton("Match");
        JButton btn1e = new JButton("View");
        btn_vec = new Vector();
        btn_vec.add(btn1d);
        btn_vec.add(btn1e);
        vertical = true;
        JPanel btnPanelb = SwingComponents.createButtonGroupPanel(btn_vec, vertical);
        gbc.gridx = 2;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btnPanelb, gbc);

/////////////////////////////////////////////////

        JLabel label_3 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JLabel label_4 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);
        JLabel label_5 = new JLabel("");

		combobox_1.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String selected = (String) combobox_1.getSelectedItem();
				Vector values = PropertyQualifier.get_QUALIFIERs(selected);
				SwingComponents.resetComboBox(combobox_2, values);
				combobox_2.setSelectedIndex(0);
				//populateQualifierValues();
			}
		});

		valueBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String selected = (String) combobox_2.getSelectedItem();
				HashSet hset = new HashSet();
				tp_1.setText("");
				Vector w2 = new Vector();
				label_4.setText("");
				String prop = (String) combobox_1.getSelectedItem();
				String prop_code = Utils.getCode(prop);
				String qual = (String) combobox_2.getSelectedItem();
				String qual_code = Utils.getCode(qual);
				Vector v = Utils.readFile(tf1.getText());
				for (int i=0; i<v.size(); i++) {
					String line = (String) v.elementAt(i);
					Vector u = StringUtils.parseData(line, '|');
	//A1|P97|An association that specifies the parent of the branch encompassing a role's domain.|P378$NCI
					String t0 = (String) u.elementAt(0);
					if (StringUtils.isNCItCode(t0)) {
						String t1 = (String) u.elementAt(1);
						if (t1.compareTo(prop_code) == 0) {
							if (line.indexOf("|" + qual_code + "$") != -1) {
								for (int j=3; j<u.size(); j++) {
									String s2 = (String) u.elementAt(j);
									if (s2.startsWith(qual_code + "$")) {
										Vector u2 = StringUtils.parseData(s2, '$');
										String value = (String) u2.elementAt(1);
										if (!hset.contains(value)) {
											hset.add(value);
										}
									}
								}
								w2.add(line);
							}
						}
					}
				}
				Vector w = Utils.hashSet2Vector(hset);
				w = new SortUtils().quickSort(w);
				for (int k=0; k<w.size(); k++) {
					String text = (String) w.elementAt(k);
					SwingComponents.writeToTextPane(tp_1, text + EOL);
				}
			}
		});

        clearBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				HashSet hset = new HashSet();
				if (s.equals("Clear")) {
					tf_3.setText("");
				}
			}
		});

        generateBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				HashSet hset = new HashSet();
				if (s.equals("Generate")) {
					String t = tf_3.getText();
					JFileChooser fileChooser = new JFileChooser();
					fileChooser.setDialogTitle("Select output file");
					File defaultDirectory = new File(System.getProperty("user.dir"));
					fileChooser.setCurrentDirectory(defaultDirectory);
					int userSelection = fileChooser.showSaveDialog(null);
					if (userSelection == JFileChooser.APPROVE_OPTION) {
						File fileToSave = fileChooser.getSelectedFile();
						String outputfile = fileToSave.getAbsolutePath();
						System.out.println(outputfile);
						String prop = (String) combobox_1.getSelectedItem();
						String prop_code = Utils.getCode(prop);
						Vector w = new Vector();
						String qualifiers = tf_3.getText();
						Vector u2 = StringUtils.parseData(qualifiers, '|');
						Utils.dumpVector(qualifiers, u2);
						System.out.println("prop_code: " + prop_code);
						Vector v = Utils.readFile(tf1.getText());
						for (int i=0; i<v.size(); i++) {
							String line = (String) v.elementAt(i);
							Vector u = StringUtils.parseData(line, '|');
							String t0 = (String) u.elementAt(0);
							if (StringUtils.isNCItCode(t0)) {
								String t1 = (String) u.elementAt(1);
								if (t1.compareTo(prop_code) == 0) {
									boolean matched = true;
									for (int j=0; j<u2.size(); j++) {
										String t3 = (String) u2.elementAt(j);
										if (!u.contains(t3)) {
											matched = false;
											break;
										}
									}
									if (matched) {
										w.add(line);
									}
								}
							}
						}
						Utils.saveToFile(outputfile, w);
						tf2.setText(outputfile);
						label_4.setText("File generated as " + outputfile);
						label_5.setText(outputfile);
					}
				}
			}
		});

        viewBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				HashSet hset = new HashSet();
				if (s.equals("View")) {
					ApplicationLauncher.launch(label_5.getText());
				}
			}
		});

        selectBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				HashSet hset = new HashSet();
				if (s.equals("Select")) {
					String text = tp_1.getSelectedText();
					String prop = (String) combobox_1.getSelectedItem();
					String prop_code = Utils.getCode(prop);
					String qual = (String) combobox_2.getSelectedItem();
					String qual_code = Utils.getCode(qual);
					String s1 = qual_code + "$" + text;
					System.out.println(s1);
					String t = tf_3.getText();
					if (t.length() == 0) {
						t = s1;
					} else {
						t = t + "|" + s1;
					}
					tf_3.setText(t);
				}
			}
		});

        btn1b.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				HashSet hset = new HashSet();
				if (s.equals("View")) {
					ApplicationLauncher.launch(tf2.getText());
				}
			}
		});
        btn1c.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				HashSet hset = new HashSet();
				if (s.equals("Removed Retired")) {
					RetiredConcept retiredConcept = new RetiredConcept(NCIT_OWL);
					Vector v = Utils.readFile(tf2.getText());
					Vector w = new Vector();
					int retired_knt = 0;
					for (int i=0; i<v.size(); i++) {
						String line = (String) v.elementAt(i);
						Vector u = StringUtils.parseData(line, '|');
						String t0 = (String) u.elementAt(0);
						if (!retiredConcept.isRetired(t0)) {
							w.add(line);
						} else {
							retired_knt++;
						}
					}
					String outputfile = tf2.getText();
					System.out.println("Number of retired concepts: " + retired_knt);
					Utils.saveToFile(outputfile, w);
					label_4.setText("File generated as " + outputfile + ". Number of retired concepts: " + retired_knt);
 				}
			}
		});

        btn1d.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				HashSet hset = new HashSet();
				if (s.equals("Match")) {
					JFileChooser fileChooser = new JFileChooser();
					fileChooser.setDialogTitle("Select term file");
					File defaultDirectory = new File(System.getProperty("user.dir"));
					fileChooser.setCurrentDirectory(defaultDirectory);
					int userSelection = fileChooser.showOpenDialog(null);
					if (userSelection == JFileChooser.APPROVE_OPTION) {
						File fileToOpen = fileChooser.getSelectedFile();
						String datafile = fileToOpen.getAbsolutePath();
						String termfile = tf2.getText();
						System.out.println("termfile: " + termfile);
						System.out.println("datafile: " + datafile);
//NAME	UNII	DISPLAY_NAME
//CERIUM, TRIS(2-(HYDROXY-.KAPPA.O)BENZOATO-.KAPPA.O)-	0001H6R5H1	CEROUS SALICYLATE
						new ExactMatch(termfile).run(datafile);
						int n = datafile.lastIndexOf(".");
						String outputfile = datafile.substring(0, n) + "_results.txt";
						tf3.setText(outputfile);
						label_5.setText(outputfile);
						label_4.setText("File generated as " + outputfile);
					}
				}
			}
		});

        btn1e.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				HashSet hset = new HashSet();
				if (s.equals("View")) {
					ApplicationLauncher.launch(tf3.getText());
				}
			}
		});
        frame.add(panel);
        // Make the frame visible
        frame.setVisible(true);
    }
}
