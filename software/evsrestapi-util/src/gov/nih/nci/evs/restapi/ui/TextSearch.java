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

public class TextSearch {

    public static SimpleAttributeSet createSimpleAttributeSet(boolean bold, int size, Color color) {
        SimpleAttributeSet attr = new SimpleAttributeSet();
        StyleConstants.setBold(attr, bold);
        StyleConstants.setFontSize(attr, size);
        StyleConstants.setForeground(attr, color);
        return attr;
	}

	public static JScrollPane createJScrollPane(JTextPane jt, int fontSize, Color color) {
        StyledDocument doc = jt.getStyledDocument();
		SimpleAttributeSet attrs = createSimpleAttributeSet(false, fontSize, color);
		StyleConstants.setLineSpacing(attrs, 0);
		StyleConstants.setSpaceAbove(attrs, 0);
		StyleConstants.setSpaceBelow(attrs, 0);
		doc.setParagraphAttributes(0, doc.getLength(), attrs, false);

		JScrollPane scrollPane = new JScrollPane(jt,
				JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
				JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        return scrollPane;
	}


    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("TextSearch");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Text File|JTextField|JButton$Browse
        JLabel label_1 = new JLabel("Text File");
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
//JLabel$Target|JTextField|JButton$Search
        JLabel label_2 = new JLabel("Target");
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
        JButton btn_2 = new JButton("Search");
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);
//JLabel$Search Results|JScrollPane|ButtonPanel$Save;Reset
        JLabel label_3 = new JLabel("Search Results");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JTextPane tp_1 = new JTextPane();
        //NoWrapTextPane tp_1 = new NoWrapTextPane();
        tp_1.setPreferredSize(new Dimension(600, 400));

        //JScrollPane scrollpan_1 = SwingComponents.createJScrollPane(tp_1, 12, Color.BLUE);
        JScrollPane scrollpan_1 = createJScrollPane(tp_1, 12, Color.BLUE);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_1, gbc);
        Vector<Component> components = new Vector();
        JButton btn_3 = new JButton("TextPad");
        components.add(btn_3);
        JButton btn_4 = new JButton("Reset");
        components.add(btn_4);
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
        btn_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Search")) {
					try {
						label_5.setText("");
						tp_1.setText("");
						String inputfile = tf_1.getText();
						String target = tf_2.getText();
						Vector v = Utils.readFile(inputfile);
						int n = 0;
						for (int i=0; i<v.size(); i++) {
							String line = (String) v.elementAt(i);
							line = "Line " + i + ": " + line;
							if (line.indexOf(target) != -1) {
								SwingComponents.appendLine(tp_1, line);
								n++;
							}
						}
						if (n == 0) {
							label_5.setText("Target " + target + " not found.");
						}

					} catch (Exception ex) {

					}
				}
			}
        });
        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("TextPad")) {
					try {
						Vector w = new Vector();
						String t = tp_1.getText();
						w.add(t);
						String inputfile = tf_1.getText();
						int n = inputfile.lastIndexOf(".");
						String outputfile = inputfile.substring(0, n) + "_result.txt";
						ApplicationLauncher.launchTextPad(outputfile);

					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
			}
        });
        btn_4.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Reset")) {
					try {
						label_5.setText("");
						tp_1.setText("");
						tf_2.setText("");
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
