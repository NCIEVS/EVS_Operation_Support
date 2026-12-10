package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class ReflectionUI {
    private final static String newline = "\n";
    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("ReflectionUI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Package Name|JTextField
        JLabel label_1 = new JLabel("Package Name");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_1, gbc);
        JTextField tf_1 = new JTextField();
        tf_1.setPreferredSize(new Dimension(600, 30));
        tf_1.setText("gov.nih.nci.evs.restapi.util");
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_1, gbc);
//JLabel$Class Name|JTextField|JButton$Browse
        JLabel label_2 = new JLabel("Class Name");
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
        JButton btn_1 = SwingComponents.createFileChooserButton("Select File", "OWL|owl;XML|xml;RDF|rdf;Text|txt;Java|java", tf_2);
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_1, gbc);
//JLabel$Reflection Data|JScrollPane|ButtonPanel$Generate;Save
        JLabel label_3 = new JLabel("Reflection Data");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JTextPane tp_1 = new JTextPane();
        tp_1.setPreferredSize(new Dimension(600, 400));
        JScrollPane scrollpan_1 = SwingComponents.createJScrollPane(tp_1, 12, Color.BLUE);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_1, gbc);
        Vector<Component> components = new Vector();
        JButton btn_2 = new JButton("Generate");
        components.add(btn_2);
        JButton btn_3 = new JButton("Save");
        components.add(btn_3);
        JPanel buttonpanel_1 = SwingComponents.createButtonPanel(components);
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(buttonpanel_1, gbc);
//JLabel$Status|JLabel$
        JLabel label_4 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);
        JLabel label_5 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_5, gbc);
        btn_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Generate")) {
					try {
						String packageName = tf_1.getText();
						String className = tf_2.getText();
						System.out.println("packageName: " + packageName);
						System.out.println("className: " + className);
						className = packageName + "." + className;
						System.out.println("commandLn: " + className);
						System.out.println("Calling run: " + className);
						run(className);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
			}

			public void run(String commandLn) {
				System.out.println("run: " + commandLn);
				String batFile = "runT.bat";
				label_5.setText("");
				Vector v = Utils.readFile(batFile);
				Utils.dumpVector(batFile, v);
				Vector w = new Vector();
				for (int i=0; i<v.size(); i++) {
					String line = (String) v.elementAt(i);
					if (line.startsWith("set")) {
						w.add(line);
					} else if (line.startsWith("java")) {
						String t = "java -Xms1024m -Xmx8g -classpath %CLASSPATH% ";
						commandLn = t + "gov.nih.nci.evs.restapi.util.ReflectionUtils " + commandLn;
						System.out.println("Command Line: " + commandLn);
						w.add(commandLn);
					}
				}
				Utils.saveToFile("runT.bat", w);
				try {
					Process p = Runtime.getRuntime().exec(batFile);
					// Read output
					java.io.BufferedReader reader =
						new java.io.BufferedReader(
							new java.io.InputStreamReader(p.getInputStream()));
					String line;
					while ((line = reader.readLine()) != null) {
						SwingComponents.appendLine(tp_1, line);
					}
					label_5.setText("Reflection content generated successfully.");
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}


        });
        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Save")) {
					try {
						Vector w = new Vector();
						w.add(tp_1.getText());
						String outputfile = tf_2.getText() + ".txt";
						Utils.saveToFile(outputfile, w);
						label_5.setText("Output file saved as " + outputfile);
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
