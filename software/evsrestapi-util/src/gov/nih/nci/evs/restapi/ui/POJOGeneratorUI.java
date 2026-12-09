package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.appl.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class POJOGeneratorUI {

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("POJOGeneratorUI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Data File|JTextField|JButton$Browse
        JLabel label_1 = new JLabel("Data File");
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
        JButton btn_1a = new JButton("View");
        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1a, gbc);
//JLabel$Output Directory|JTextField|JButton$Browse|JButton$Generate
        JLabel label_2 = new JLabel("Output Directory");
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
        //JButton btn_2 = SwingComponents.createFileChooserButton("Select File", "OWL|owl;XML|xml;RDF|rdf;Text|txt;Java|java", tf_2);
        JButton btn_2 = SwingComponents.createFileChooserButton("Select Output Directory", tf_2, true);
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);
        JButton btn_3 = new JButton("Generate");
        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3, gbc);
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
						ApplicationLauncher.launch(tf_1.getText());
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
						POJOGeneratorRunner runner = new POJOGeneratorRunner();
						runner.generate(tf_2.getText(), Utils.readFile(tf_1.getText()));
						label_4.setText("File generated in " + tf_2.getText());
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
