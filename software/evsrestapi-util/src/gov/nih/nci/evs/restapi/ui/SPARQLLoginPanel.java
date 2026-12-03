package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class SPARQLLoginPanel {
	private final static String newline = "\n";

///////////////////////////////////////////////////////////////////////////////////////////////////////
    public static JPanel createLoginPanel() {
		Vector serviceUrl_vec = ConfigurationController.serviceUrl_vec;
		return createLoginPanel(serviceUrl_vec);
	}

	public static JComboBox createJComboBox(String delimitedStr, char delim) {
		Vector u = StringUtils.parseData(delimitedStr, delim);
		String[] options = new String[u.size()];
        for (int i=0; i<u.size(); i++) {
			String url = (String) u.elementAt(i);
			options[i] = url;
		}
		JComboBox combobox = new JComboBox(options);
		return combobox;
	}

    public static JPanel createLoginPanel(Vector serviceUrl_vec) {
		String[] serviceUrls = new String[serviceUrl_vec.size()];
        for (int i=0; i<serviceUrl_vec.size(); i++) {
			String url = (String) serviceUrl_vec.elementAt(i);
			serviceUrls[i] = url;
		}
		JComboBox urlList = new JComboBox(serviceUrls);
		JTextField namedGraphTF = new JTextField();
		JTextField usernameTF = new JTextField();
		JPasswordField passwordTF = new JPasswordField(10);
		return createLoginPanel(urlList, namedGraphTF, usernameTF, passwordTF);
	}

	public static JPanel createLoginPanel(JComboBox urlList, JTextField namedGraphTF, JTextField usernameTF, JPasswordField passwordTF) {
        JLabel label1 = new JLabel("Service URL");
		urlList.setSelectedIndex(0);
		urlList.addActionListener(new ActionListener() {
		  public void actionPerformed(ActionEvent e) {
              String serviceUrl = (String) urlList.getSelectedItem();
		  }
		});

        JLabel label2 = new JLabel("Named Graph");
		namedGraphTF.setPreferredSize(new Dimension(600, 30));
		namedGraphTF.setText(ConfigurationController.namedGraph);

        JLabel label3 = new JLabel("User Name");
		usernameTF.setPreferredSize(new Dimension(600, 30));

        JLabel label4 = new JLabel("Password");
		passwordTF.setPreferredSize(new Dimension(600, 30));

        GridBagLayout layout = new GridBagLayout();
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;
        JPanel panel = new JPanel();
        panel.setLayout(layout);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(label1, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(urlList, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(label2, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(namedGraphTF, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(label3, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(usernameTF, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(label4, gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(passwordTF, gbc);
        return panel;
	}

	public static boolean authenticate(String username, char[] input) {
		if (username.compareTo(ConfigurationController.username) != 0) return false;
		String str = new String(input);
		if (str.compareTo(ConfigurationController.password) == 0) return true;
		return false;
	}

	public static boolean isPasswordCorrect(char[] input) {
		String str = new String(input);
		if (str.compareTo(ConfigurationController.password)== 0) return true;
		return false;
	}

	public static JComponent findComponentByLabel(JFrame f, String label) {
		java.util.List<JComponent> c = findComponentsByLabel(f.getContentPane(), label);
		if (c.size() > 0) {
			return c.get(0);
		}
		return null;
	}

    public static java.util.List<JComponent> findComponentsByLabel(Container container, String labelText) {
        java.util.List<JComponent> matches = new java.util.ArrayList<>();
        for (Component comp : container.getComponents()) {
            if (comp instanceof JCheckBox) {
                JCheckBox cb = (JCheckBox) comp;
                if (labelText.equals(cb.getText())) {
                    matches.add(cb);
                }
            } else if (comp instanceof JRadioButton) {
                JRadioButton cb = (JRadioButton) comp;
                if (labelText.equals(cb.getText())) {
                    matches.add(cb);
                }
            } else if (comp instanceof JTextField) {
                JTextField cb = (JTextField) comp;
                if (labelText.equals(cb.getText())) {
                    matches.add(cb);
                }
            } else if (comp instanceof Container) {
                // Recursively search nested containers
                matches.addAll(findComponentsByLabel((Container) comp, labelText));
            }
        }
        return matches;
    }

}

