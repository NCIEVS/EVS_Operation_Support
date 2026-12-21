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

public class PropertyQueryUI {

    public static void main(String[] args) {
        JFrame frame = new JFrame("PropertyQuery UI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());

        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel label1 = new JLabel("Service URL:");

		Vector serviceUrl_vec = ConfigurationController.serviceUrl_vec;
		Utils.dumpVector("serviceUrl_vec", serviceUrl_vec);

		String[] serviceUrls = new String[serviceUrl_vec.size()];
        for (int i=0; i<serviceUrl_vec.size(); i++) {
			String url = (String) serviceUrl_vec.elementAt(i);
			serviceUrls[i] = url;
		}

		JComboBox urlList = new JComboBox(serviceUrls);
		urlList.setSelectedItem(ConfigurationController.serviceUrl);
		urlList.addActionListener(new ActionListener() {
		  public void actionPerformed(ActionEvent e) {
              String serviceUrl = (String) urlList.getSelectedItem();
		  }
		});

        JLabel label2 = new JLabel("Named Graph:");
		JTextField namedGraphTF = new JTextField();
		namedGraphTF.setPreferredSize(new Dimension(600, 30));
		namedGraphTF.setText(ConfigurationController.namedGraph);

        JLabel label3 = new JLabel("User Name:");
		JTextField usernameTF = new JTextField();
		usernameTF.setPreferredSize(new Dimension(600, 30));
		usernameTF.setText(ConfigurationController.username);

        JLabel label4 = new JLabel("Password:");
		JPasswordField passwordTF = new JPasswordField(10);
		passwordTF.setPreferredSize(new Dimension(600, 30));
		passwordTF.setText(ConfigurationController.password);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label1, gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(urlList, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label2, gbc);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(namedGraphTF, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label3, gbc);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(usernameTF, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label4, gbc);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(passwordTF, gbc);

        OWLSPARQLUtils util = new OWLSPARQLUtils(ConfigurationController.serviceUrl,
                                                 //ConfigurationController.namedGraph,
                                                 ConfigurationController.username,
                                                 ConfigurationController.password);
        util.set_named_graph(ConfigurationController.namedGraph);

        System.out.println(ConfigurationController.serviceUrl);
        System.out.println(ConfigurationController.namedGraph);
        System.out.println(ConfigurationController.username);
        System.out.println(ConfigurationController.password);


        System.out.println("OWLSPARQLUtils instantiated.");

        Vector w = util.getAnnotationProperties(ConfigurationController.namedGraph);

        System.out.println("w: " + w.size());
        //buf.append("SELECT distinct ?p_label ?p_code ").append("\n");
        w = new SortUtils().quickSort(w);
        String[] options = new String[w.size()];
        for (int i=0; i<w.size(); i++) {
			String line = (String) w.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String displayName = (String) u.elementAt(0) + " (" + (String) u.elementAt(1) + ")";
			options[i] = displayName;
		}

        JLabel label_p = new JLabel("Property");
        JComboBox combobox_1 = new JComboBox(options);
        combobox_1.setPreferredSize(new Dimension(600, 30));

        JButton btn_p = new JButton("Execute");
        JButton btn_v = new JButton("View");
        Vector btn_vec = new Vector();
        btn_vec.add(btn_p);
        btn_vec.add(btn_v);
        boolean vertical = true;
        JPanel btnPanel2 = SwingComponents.createButtonGroupPanel(btn_vec, vertical);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_p, gbc);
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(combobox_1, gbc);
        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btnPanel2, gbc);

        JLabel label4a = new JLabel("Status");
        JLabel label5 = new JLabel();
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label4a, gbc);
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label5, gbc);
	    JLabel label6 = new JLabel();

        btn_p.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Execute")) {
					label6.setText("");
					label5.setText("Query in progress -- pleaase wait...");
					String t = (String) combobox_1.getSelectedItem();
					String property_name = Utils.getName(t);
					String property_code = Utils.getCode(t);
					Vector w = util.getPropertyValues(namedGraphTF.getText(), property_name);
					Utils.saveToFile(property_code + ".txt", w);
					label6.setText(property_code + ".txt");
					label5.setText(property_code + ".txt generated.");
				}
			}
        });

        btn_v.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					ApplicationLauncher.launch(label6.getText());
				}
			}
        });

        frame.add(panel);
        // Make the frame visible
        frame.setVisible(true);
    }
}
