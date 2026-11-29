package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;
import java.awt.Desktop;
import java.net.URI;

public class WebSiteLauncher {

    public static String WEBSITE_FILE = "websites.txt";
    public static String GOOGLE_WEBSITE = "https://cse.google.com/cse?cx=93fd9e146afc34c85";
    public static String EVSEXPLORE_WEBSITE = "https://evsexplore.semantics.cancer.gov/evsexplore/welcome";

    public static void openBrowser(String site) {
        try {
            Desktop.getDesktop().browse(new URI(site));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("GoogleSearch UI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Public Google Site|JTextField|JButton$Launch
        JLabel label_1 = new JLabel("Web Site");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_1, gbc);

        String[] options1 = null;
        File f = new File(WEBSITE_FILE);
		if (!f.exists()) {
			options1 = new String[] {GOOGLE_WEBSITE, EVSEXPLORE_WEBSITE};
		} else {
			Vector v = Utils.readFile(WEBSITE_FILE);
			options1 = new String[v.size()];
			for (int i=0; i<v.size(); i++) {
				options1[i] = (String) v.elementAt(i);
			}
		}

        JComboBox<String> combobox1 = new JComboBox<>(options1);
        combobox1.setSelectedIndex(0);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(combobox1, gbc);

        JButton btn_1 = new JButton("Launch");

        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);

//JLabel$Notes|JScrollPane|JButton$Save|JButton$Reset
        JLabel label_2 = new JLabel("Notes");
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
        JButton btn_2 = new JButton("Save");
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);
        JButton btn_3 = new JButton("Reset");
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
				if (s.equals("Launch")) {
					String site = (String) combobox1.getSelectedItem();
					openBrowser(site);
				}
			}
        });

        btn_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Save")) {
					JFileChooser chooser = new JFileChooser();
					int result = chooser.showOpenDialog(null);
					if (result == JFileChooser.APPROVE_OPTION) {
						File selected = chooser.getSelectedFile();
						System.out.println("File Name: " + selected.getName());
						System.out.println("File Path: " + selected.getAbsolutePath());

						Vector w = new Vector();
						String text = tp_1.getText();
						w.add(text);
						Utils.saveToFile(selected.getAbsolutePath(), w);
						label_4.setText("Content saved as " + selected.getAbsolutePath());
					}
				}
			}
        });
        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Reset")) {
					try {
						tp_1.setText("");
						label_4.setText("");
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
