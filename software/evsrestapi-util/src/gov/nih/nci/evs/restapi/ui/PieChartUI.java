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

public class PieChartUI {
    static String EXCEL_OUTPUT_FILE = "NCIT_Concept_Stats_By_Contributing_Source.xlsx";
    static String CS_DATA_FILE = "cs_data.txt";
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
//JLabel$Count|JScrollPane$|JButton$Generate
        JLabel label_2 = new JLabel("Contributing Sources");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
        JTextPane tp_1 = new JTextPane();
        tp_1.setPreferredSize(new Dimension(600, 400));
        JScrollPane scrollpan_1 = SwingComponents.createJScrollPane(tp_1, 12, Color.BLUE);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_1, gbc);
        JButton btn_2 = new JButton("Generate");
        JButton btn_2a = new JButton("Report");
        Vector<Component> components = new Vector();
        components.add(btn_2);
        components.add(btn_2a);
        JPanel btn_panel = SwingComponents.createButtonPanel(components);
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_panel, gbc);

//JLabel$Status|JLabel$
        JLabel label_3 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JLabel label_4 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);

        btn_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Generate")) {
					try {
						ApachePoiPieChartCSByOWL.run(tf_1.getText());
						label_4.setText(ApachePoiPieChartCSByOWL.EXCEL_FILENAME + " generated.");
						tp_1.setText("");
						Vector w = Utils.readFile(CS_DATA_FILE);
						for (int i=0; i<w.size(); i++) {
							String line = (String) w.elementAt(i);
							SwingComponents.appendLine(tp_1, line);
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
				if (s.equals("Report")) {
					try {
						ApplicationLauncher.launch(EXCEL_OUTPUT_FILE);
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
