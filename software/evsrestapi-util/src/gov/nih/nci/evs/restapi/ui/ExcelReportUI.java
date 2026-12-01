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

public class ExcelReportUI {
    static String PIE_CHART_OUTPUT_FILE = "NCIT_Concept_Stats_By_Contributing_Source.xlsx";
    static String CS_DATA_FILE = "cs_data.txt";

    static String  ChildhoodBenignNeoplasmSubset = "ChildhoodBenignNeoplasmSubset.txt";
    static String  ChildhoodMalignantNeoplasmSubset = "ChildhoodMalignantNeoplasmSubset.txt";
    static String  ChildhoodNeoplasmSubset = "ChildhoodNeoplasmSubset.txt";

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("PieChart UI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Root Directory|JTextField|JButton$Browse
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
        JButton btn_1 = SwingComponents.createDirectoryChosenButton("Select Data Directory", tf_1);
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);


        JLabel label_rpt = new JLabel("Select Report");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_rpt, gbc);

        String[] reports = new String[]{"3D-Pie_chart", "Pediatric Subset"};
        JComboBox<String> reportCombo = new JComboBox<>(reports);
        reportCombo.setSelectedIndex(0);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(reportCombo, gbc);


//JLabel$Count|JScrollPane$|JButton$Generate
        JLabel label_2 = new JLabel("Data Generated");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
        JTextPane tp_1 = new JTextPane();
        tp_1.setPreferredSize(new Dimension(600, 400));
        JScrollPane scrollpan_1 = SwingComponents.createJScrollPane(tp_1, 12, Color.BLUE);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_1, gbc);
        JButton btn_2 = new JButton("Generate");
        JButton btn_2a = new JButton("View");
        Vector<Component> components = new Vector();
        components.add(btn_2);
        components.add(btn_2a);
        JPanel btn_panel = SwingComponents.createButtonPanel(components);
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_panel, gbc);

//JLabel$Status|JLabel$
        JLabel label_3 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JLabel label_4 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);

        JButton outputfileBtn = new JButton();

        btn_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Generate")) { //"3D-Pie_chart", "Pediatric Subset"
					try {
						String dataDir = tf_1.getText();
						String reportLabel = (String) reportCombo.getSelectedItem();
						if (reportLabel.compareTo("3D-Pie_chart") == 0) {
							new ApachePoiPieChartCSByOWL(dataDir).run(dataDir);
							label_4.setText(ApachePoiPieChartCSByOWL.EXCEL_FILENAME + " generated.");
							tp_1.setText("");
							Vector w = Utils.readFile(CS_DATA_FILE);
							for (int i=0; i<w.size(); i++) {
								String line = (String) w.elementAt(i);
								SwingComponents.appendLine(tp_1, line);
							}
						} else if (reportLabel.compareTo("Pediatric Subset") == 0) {
							String excelfile = new PediatricSubsetsGeneratorByOWL(dataDir).run();
							label_4.setText(excelfile + " generated.");
							outputfileBtn.setText(excelfile);
							tp_1.setText("");
                            SwingComponents.appendLine(tp_1, "************" + ChildhoodBenignNeoplasmSubset + "************");
							Vector w = Utils.readFile(ChildhoodBenignNeoplasmSubset);
							for (int i=0; i<w.size(); i++) {
								String line = (String) w.elementAt(i);
								SwingComponents.appendLine(tp_1, line);
							}
                            SwingComponents.appendLine(tp_1, "************" + ChildhoodMalignantNeoplasmSubset + "************");
							w = Utils.readFile(ChildhoodMalignantNeoplasmSubset);
							for (int i=0; i<w.size(); i++) {
								String line = (String) w.elementAt(i);
								SwingComponents.appendLine(tp_1, line);
							}
                            SwingComponents.appendLine(tp_1, "************" + ChildhoodNeoplasmSubset + "************");
							w = Utils.readFile(ChildhoodNeoplasmSubset);
							for (int i=0; i<w.size(); i++) {
								String line = (String) w.elementAt(i);
								SwingComponents.appendLine(tp_1, line);
							}
						}

					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
			}
        });

        btn_2a.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					String reportLabel = (String) reportCombo.getSelectedItem();
					if (reportLabel.compareTo("3D-Pie_chart") == 0) {
						try {
							ApplicationLauncher.launch(PIE_CHART_OUTPUT_FILE);
						} catch (Exception ex) {
							ex.printStackTrace();
						}
					} else if (reportLabel.compareTo("Pediatric Subset") == 0) {
						try {
							ApplicationLauncher.launch(outputfileBtn.getText());
						} catch (Exception ex) {
							ex.printStackTrace();
						}
					}
				}
			}
        });

        frame.add(panel);
        // Make the frame visible
        frame.setVisible(true);
    }
}
