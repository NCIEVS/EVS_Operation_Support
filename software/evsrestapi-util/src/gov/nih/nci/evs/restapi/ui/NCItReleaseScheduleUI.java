package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class NCItReleaseScheduleUI {

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("NCItReleaseSchedule UI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel label_6 = new JLabel("");

//JLabel$Year|JTextField
        JLabel label_1 = new JLabel("Year");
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
//JLabel$Server Tier|JComboBox$PROD;STAGE;QA;DEV
        JLabel label_2 = new JLabel("Server Tier");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);
        String valueStr = "PROD;STAGE;QA;DEV";
        Vector values = StringUtils.parseData(valueStr, ';');
        String[] options = new String[values.size()];
        for (int k=0; k<values.size(); k++) {
        	options[k] = (String) values.elementAt(k);
        }
        JComboBox<String> combobox_1 = new JComboBox<>(options);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(combobox_1, gbc);
//JLabel$Schedule|JComboBox$Weekly;Monthly|JButton$Generate
        JLabel label_3 = new JLabel("Schedule");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        valueStr = "Weekly;Monthly";
        values = StringUtils.parseData(valueStr, ';');
        options = new String[values.size()];
        for (int k=0; k<values.size(); k++) {
        	options[k] = (String) values.elementAt(k);
        }
        JComboBox<String> combobox_2 = new JComboBox<>(options);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(combobox_2, gbc);
        JButton btn_1 = new JButton("Generate");


        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);
//JLabel$Release Schedule|JScrollPane$
        JLabel label_4 = new JLabel("Release Schedule");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);
        String firstLine = "Year|Month|Version|Graph Name|Release Data|Service URL";
        String[] columnNames = SwingComponents.delmitedString2StringArray(firstLine, '|');
        JTable table = SwingComponents.createJTable(columnNames);
        JScrollPane scrollpan_1 = SwingComponents.createJTableScrollPane(table, 1000, 300);
        scrollpan_1.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        btn_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Generate")) {
					String yearStr = tf_1.getText();
					int year = Integer.parseInt(yearStr);
					String tier = (String) combobox_1.getSelectedItem();
					String schedule = (String) combobox_2.getSelectedItem();
					boolean monthlyOnly = false;
					if (schedule.compareToIgnoreCase("Monthly") == 0) {
						monthlyOnly = true;
					}
					Vector v = NCItReleaseSchedule.run(year, tier, monthlyOnly);
					Utils.saveToFile("NICT_release_schedule_" + year + ".txt", v);
					label_6.setText("NICT_release_schedule_" + year + ".txt generated.");

					String firstLine = (String) v.elementAt(0);
					String[] columeNames = SwingComponents.delmitedString2StringArray(firstLine, '|');
					boolean skipHeading = true;
                    Object[][] data = SwingComponents.createObjectArray(v, '|', skipHeading);
                    SwingComponents.populateJTable(table, data);
				}
			}
        });

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_1, gbc);
//JLabel$Status|JLabel$
        JLabel label_5 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_5, gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_6, gbc);

        frame.add(panel);
        // Make the frame visible
        frame.setVisible(true);
    }
}
