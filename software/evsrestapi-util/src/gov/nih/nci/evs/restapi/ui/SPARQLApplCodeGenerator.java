package gov.nih.nci.evs.restapi.ui;
import java.io.*;
import java.text.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class SPARQLApplCodeGenerator {

    public static void printMethods(PrintWriter out) {
      out.println("    private static String[] generate_NCIT_release_schedule(String tier, boolean monthlyOnly) {");
      out.println("        Vector v = NCItReleaseSchedule.getReleaseSchedule(tier, monthlyOnly);");
      out.println("        String delim_columns = \"3\";");
      out.println("        char delim = '|';");
      out.println("        v = DelimitedDataExtractor.extract(v, delim_columns, delim);");
      out.println("        v = StringUtils.removeDuplicates(v);");
      out.println("        Object[] objArray = v.toArray();");
      out.println("        String[] a = new String[objArray.length];");
      out.println("        for (int i=0; i<objArray.length; i++) {");
      out.println("			Object obj = objArray[i];");
      out.println("			a[i] = (String) obj;");
      out.println("		}");
      out.println("        return a;");
      out.println("	}");
      out.println("");
      out.println("	public static JComboBox createNamedGraphComboBox(String tier, boolean monthlyOnly) {");
      out.println("        String[] namedGraphs = generate_NCIT_release_schedule(tier, monthlyOnly);");
      out.println("		JComboBox comboxBox = new JComboBox(namedGraphs);");
      out.println("		return comboxBox;");
      out.println("	}");
   }


    public static void run(PrintWriter out, String className) {
		out.println("import gov.nih.nci.evs.restapi.ui.*;");
		out.println("import gov.nih.nci.evs.restapi.util.*;");
		out.println("import gov.nih.nci.evs.restapi.config.*;");
		out.println("import gov.nih.nci.evs.restapi.appl.*;");
		out.println("import javax.swing.*;");
		out.println("import java.awt.*;");
		out.println("import java.awt.event.*;");
		out.println("import java.io.*;");
		out.println("import java.util.*;");
		out.println("import javax.swing.text.*;");
		out.println("");



		out.println("public class " + className + " {");
        out.println("   static String SERVICE_URLS = \"http://ncias-q294-c.nci.nih.gov:3030/NCIT2/query|http://ncidb-d2175-c.nci.nih.gov:3030/NCIT2/query|http://ncidb-s308-c.nci.nih.gov:3030/NCIT2/query|http://ncidb-p335-c.nci.nih.gov:3030/NCIT2/query|http://ncias-d2175-c.nci.nih.gov:3030/CTRP/query|http://ncidb-q294-c.nci.nih.gov:3030/CTRP/query|http://ncidb-s308-c.nci.nih.gov:3030/CTRP/query|http://ncidb-p335-c.nci.nih.gov:3030/CTRP/query\";");
		out.println("	private final static String newline = \"\\n\";");

		printMethods(out);

		out.println("    public static void appendToPane(JTextPane textPane, String msg) {");
		out.println("        StyledDocument doc = textPane.getStyledDocument();");
		out.println("        try {");
		out.println("            // Insert at the end of the document");
		out.println("            doc.insertString(doc.getLength(), msg, null);");
		out.println("        } catch (BadLocationException e) {");
		out.println("            System.err.println(\"Error appending text: \" + e.getMessage());");
		out.println("        }");
		out.println("    }");
		out.println("");
		out.println("    public static SimpleAttributeSet createSimpleAttributeSet(boolean bold, int size, Color color) {");
		out.println("        SimpleAttributeSet attr = new SimpleAttributeSet();");
		out.println("        StyleConstants.setBold(attr, bold);");
		out.println("        StyleConstants.setFontSize(attr, size);");
		out.println("        StyleConstants.setForeground(attr, color);");
		out.println("        return attr;");
		out.println("	}");
		out.println("");

		File f = new File("resources/Test.properties");
		if (f.exists()) {
			out.println("	 public static boolean isPasswordCorrect(char[] input) {");
			out.println("		 String str = new String(input);");
			out.println("		 if (str.compareTo(ConfigurationController.password)== 0) return true;");
			out.println("		 return false;");
			out.println("	 }");
			out.println("");
		}

		out.println("    public static void main(String[] args) {");
		out.println("        // Create the main frame");
		out.println("        JFrame frame = new JFrame(\"" + className + " UI\");");
		out.println("        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);");
		out.println("        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);");
		out.println("        frame.setSize(800, 200);");
		out.println("        frame.setLayout(new FlowLayout());");
		out.println("");
		out.println("        JLabel statusLabel = new JLabel(\"Status:\");");
		out.println("        JLabel status = new JLabel(\"\");");
		out.println("");
		out.println("        JLabel label1 = new JLabel(\"Service URL:\");");
		out.println("		 Vector serviceUrl_vec = StringUtils.parseData(SERVICE_URLS, '|');");
		out.println("		 String[] serviceUrls = new String[serviceUrl_vec.size()];");
		out.println("        for (int i=0; i<serviceUrl_vec.size(); i++) {");
		out.println("			String url = (String) serviceUrl_vec.elementAt(i);");
		out.println("			serviceUrls[i] = url;");
		out.println("		 }");
		out.println("");
		out.println("		 JComboBox urlList = new JComboBox(serviceUrls);");
		out.println("		 urlList.setSelectedIndex(1);");
		out.println("		 urlList.addActionListener(new ActionListener() {");
		out.println("		 public void actionPerformed(ActionEvent e) {");
		out.println("              String serviceUrl = (String) urlList.getSelectedItem();");
		out.println("		 }");
		out.println("		 });");
		out.println("");
		out.println("        JLabel label2 = new JLabel(\"Named Graph:\");");
		out.println("		 JComboBox namedgraphList = createNamedGraphComboBox(NCItReleaseSchedule.QA_TIER, false);");
		out.println("		 namedgraphList.setSelectedIndex(1);");
		out.println("");
		out.println("        JLabel label3 = new JLabel(\"User Name:\");");
		out.println("		 JTextField usernameTF = new JTextField();");
		out.println("		 usernameTF.setPreferredSize(new Dimension(600, 30));");

		out.println("");
		out.println("        JLabel label4 = new JLabel(\"Password:\");");
		out.println("		 JPasswordField passwordTF = new JPasswordField(10);");
		out.println("		 passwordTF.setPreferredSize(new Dimension(600, 30));");
		if (f.exists()) {
			out.println("		 usernameTF.setText(ConfigurationController.username);");
			out.println("		 passwordTF.setText(ConfigurationController.password);");
		}
		out.println("");
		out.println("        JLabel label_appl = new JLabel(\"Output File (html)\");");
		out.println("		 JTextField outputfileTF = new JTextField();");
		out.println("		 outputfileTF.setPreferredSize(new Dimension(600, 30));");
		out.println("");
		out.println("		 JButton runApplBtn = new JButton(\"Generate\");");
		out.println("		 JButton viewBtn = new JButton(\"View\");");
		out.println("		 viewBtn.setEnabled(false);");
		out.println("");
		out.println("        JPanel panel = new JPanel();");
		out.println("        GridBagLayout layout = new GridBagLayout();");
		out.println("        panel.setLayout(layout);");
		out.println("        GridBagConstraints gbc = new GridBagConstraints();");
		out.println("");
		out.println("        gbc.fill = GridBagConstraints.HORIZONTAL;");
		out.println("");
		out.println("        ////////////////Service URL//////////////////");
		out.println("");
		out.println("        gbc.gridx = 0;");
		out.println("        gbc.gridy = 0;");
		out.println("        panel.add(label1, gbc);");
		out.println("");
		out.println("        gbc.gridx = 1;");
		out.println("        gbc.gridy = 0;");
		out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
		out.println("        panel.add(urlList, gbc);");
		out.println("");
		out.println("        ////////////////Named Graph//////////////////");
		out.println("");
		out.println("        gbc.gridx = 0;");
		out.println("        gbc.gridy = 1;");
		out.println("        panel.add(label2, gbc);");
		out.println("");
		out.println("        gbc.gridx = 1;");
		out.println("        gbc.gridy = 1;");
		out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
		out.println("        panel.add(namedgraphList, gbc);");
		out.println("");
		out.println("       ////////////////User Name//////////////////");
		out.println("");
		out.println("        gbc.gridx = 0;");
		out.println("        gbc.gridy = 2;");
		out.println("        panel.add(label3, gbc);");
		out.println("");
		out.println("        gbc.gridx = 1;");
		out.println("        gbc.gridy = 2;");
		out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
		out.println("        panel.add(usernameTF, gbc);");
		out.println("");
		out.println("       ////////////////Password//////////////////");
		out.println("");
		out.println("        gbc.gridx = 0;");
		out.println("        gbc.gridy = 3;");
		out.println("        panel.add(label4, gbc);");
		out.println("");
		out.println("        gbc.gridx = 1;");
		out.println("        gbc.gridy = 3;");
		out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
		out.println("        panel.add(passwordTF, gbc);");
		out.println("");
		out.println("        /////////////////Applications//////////////////////////");
		out.println("");
		out.println("        gbc.gridx = 0;");
		out.println("        gbc.gridy = 4;");
		out.println("        panel.add(label_appl, gbc);");
		out.println("");
		out.println("        gbc.gridx = 1;");
		out.println("        gbc.gridy = 4;");
		out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
		out.println("        panel.add(outputfileTF, gbc);");
		out.println("");
		out.println("        gbc.gridx = 2;");
		out.println("        gbc.gridy = 4;");
		out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
		out.println("        panel.add(runApplBtn, gbc);");
		out.println("");
		out.println("        gbc.gridx = 3;");
		out.println("        gbc.gridy = 4;");
		out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
		out.println("        panel.add(viewBtn, gbc);");
		out.println("");
		out.println("        /////////////////////////////////////////////////////////////////////");
		out.println("        gbc.gridx = 0;");
		out.println("        gbc.gridy = 7;");
		out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
		out.println("        panel.add(statusLabel, gbc);");
		out.println("");
		out.println("        gbc.gridx = 1;");
		out.println("        gbc.gridy = 7;");
		out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
		out.println("        panel.add(status, gbc);");
		out.println("");
		out.println("        runApplBtn.addActionListener(new ActionListener() {");
		out.println("			public void actionPerformed(ActionEvent e) {");
		out.println("				String s = e.getActionCommand();");
		out.println("				if (s.equals(\"Generate\")) {");
		out.println("					try {");
		out.println("						MetadataTableGenerator MetadataTableGenerator = new MetadataTableGenerator(");
		out.println("							(String) urlList.getSelectedItem(),");
		out.println("							(String) namedgraphList.getSelectedItem(),");
		out.println("							usernameTF.getText(),");
		out.println("							passwordTF.getText());");
		out.println("						String filename = \"metadata.txt\";//outputfileTF.getText();");
		out.println("						MetadataTableGenerator.generate(filename);");
		out.println("						String outputfile = MetadataTableGenerator.generateHTML(filename);");
		out.println("						status.setText(outputfile + \" generated.\");");
		out.println("						outputfileTF.setText(outputfile);");
		out.println("						viewBtn.setEnabled(true);");
		out.println("");
		out.println("					} catch (Exception ex) {");
		out.println("");
		out.println("					}");
		out.println("				}");
		out.println("			}");
		out.println("        });");
		out.println("");
		out.println("       viewBtn.addActionListener(new ActionListener() {");
		out.println("			public void actionPerformed(ActionEvent e) {");
		out.println("				String s = e.getActionCommand();");
		out.println("				if (s.equals(\"View\")) {");
		out.println("					try {");
		out.println("						ApplicationLauncher.launch(outputfileTF.getText());");
		out.println("					} catch (Exception ex) {");
		out.println("");
		out.println("					}");
		out.println("				}");
		out.println("			}");
		out.println("        });");
		out.println("");
		out.println("");
		out.println("");
		out.println("        /////////////////////////////////////////////////////////////////////");
		out.println("        frame.add(panel);");
		out.println("        // Make the frame visible");
		out.println("        frame.setVisible(true);");
		out.println("    }");
		out.println("}");
		out.println("");
	}

	public static void main(String[] args) {
		String className = args[0];
		PrintWriter pw = null;
		try {
			String javafile = className + ".java";
			pw = new PrintWriter(javafile, "UTF-8");
			run(pw, className);
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally{
			try {
				pw.close();
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
	}
}