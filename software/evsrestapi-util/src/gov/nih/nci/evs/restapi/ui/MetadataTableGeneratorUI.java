package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;
import gov.nih.nci.evs.restapi.appl.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class MetadataTableGeneratorUI {

	private final static String newline = "\n";
/*
    private static String[] generate_NCIT_release_schedule(String tier, boolean monthlyOnly) {
        Vector v = NCItReleaseSchedule.getReleaseSchedule(tier, monthlyOnly);
        String delim_columns = "3";
        char delim = '|';
        v = DelimitedDataExtractor.extract(v, delim_columns, delim);
        v = StringUtils.removeDuplicates(v);
        Object[] objArray = v.toArray();
        String[] a = new String[objArray.length];
        for (int i=0; i<objArray.length; i++) {
			Object obj = objArray[i];
			a[i] = (String) obj;
		}
        return a;
	}
*/
    public static void appendToPane(JTextPane textPane, String msg) {
        StyledDocument doc = textPane.getStyledDocument();
        try {
            // Insert at the end of the document
            doc.insertString(doc.getLength(), msg, null);
        } catch (BadLocationException e) {
            System.err.println("Error appending text: " + e.getMessage());
        }
    }

    public static SimpleAttributeSet createSimpleAttributeSet(boolean bold, int size, Color color) {
        SimpleAttributeSet attr = new SimpleAttributeSet();
        StyleConstants.setBold(attr, bold);
        StyleConstants.setFontSize(attr, size);
        StyleConstants.setForeground(attr, color);
        return attr;
	}

	public static boolean isPasswordCorrect(char[] input) {
		String str = new String(input);
		if (str.compareTo(ConfigurationController.password)== 0) return true;
		return false;
	}

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("MetadataTableGenerator UI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());

        JLabel statusLabel = new JLabel("Status:");
        JLabel status = new JLabel("");

        JLabel label1 = new JLabel("Service URL:");

		Vector serviceUrl_vec = ConfigurationController.serviceUrl_vec;
		Utils.dumpVector("serviceUrl_vec", serviceUrl_vec);

		String[] serviceUrls = new String[serviceUrl_vec.size()];
        for (int i=0; i<serviceUrl_vec.size(); i++) {
			String url = (String) serviceUrl_vec.elementAt(i);
			serviceUrls[i] = url;
		}

		JComboBox urlList = new JComboBox(serviceUrls);
		urlList.setSelectedIndex(1);
		urlList.addActionListener(new ActionListener() {
		  public void actionPerformed(ActionEvent e) {
              String serviceUrl = (String) urlList.getSelectedItem();
		  }
		});

        JLabel label2 = new JLabel("Named Graph:");
		JComboBox namedgraphList = SwingComponents.createNamedGraphComboBox(NCItReleaseSchedule.QA_TIER, false);
		namedgraphList.setSelectedIndex(1);

        JLabel label3 = new JLabel("User Name:");
		JTextField usernameTF = new JTextField();
		usernameTF.setPreferredSize(new Dimension(600, 30));
		usernameTF.setText(ConfigurationController.username);

        JLabel label4 = new JLabel("Password:");
		JPasswordField passwordTF = new JPasswordField(10);
		passwordTF.setPreferredSize(new Dimension(600, 30));
		passwordTF.setText(ConfigurationController.password);

        JLabel label_appl = new JLabel("Output File (html)");
		JTextField outputfileTF = new JTextField();
		outputfileTF.setPreferredSize(new Dimension(600, 30));

		JButton runApplBtn = new JButton("Generate");
		JButton viewBtn = new JButton("View");
		viewBtn.setEnabled(false);

        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

        ////////////////Service URL//////////////////

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(label1, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(urlList, gbc);


        ////////////////Named Graph//////////////////

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(label2, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(namedgraphList, gbc);

       ////////////////User Name//////////////////

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(label3, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(usernameTF, gbc);

       ////////////////Password//////////////////

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(label4, gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(passwordTF, gbc);

        /////////////////Applications//////////////////////////

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(label_appl, gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(outputfileTF, gbc);

        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(runApplBtn, gbc);

        gbc.gridx = 3;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(viewBtn, gbc);

        /////////////////////////////////////////////////////////////////////
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(statusLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(status, gbc);

        runApplBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Generate")) {
					try {
						MetadataTableGenerator MetadataTableGenerator = new MetadataTableGenerator(
							(String) urlList.getSelectedItem(),
							(String) namedgraphList.getSelectedItem(),
							usernameTF.getText(),
							passwordTF.getText());
						String filename = "metadata.txt";//outputfileTF.getText();
						MetadataTableGenerator.generate(filename);
						String outputfile = MetadataTableGenerator.generateHTML(filename);
						status.setText(outputfile + " generated.");
						outputfileTF.setText(outputfile);
						viewBtn.setEnabled(true);

					} catch (Exception ex) {

					}
				}
			}
        });

       viewBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					try {
						ApplicationLauncher.launch(outputfileTF.getText());
					} catch (Exception ex) {

					}
				}
			}
        });



        /////////////////////////////////////////////////////////////////////
        frame.add(panel);
        // Make the frame visible
        frame.setVisible(true);
    }
}

/*to do
Find all named graphs of the year
*/
