package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import java.io.*;
import java.text.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class UIHelperPlus {
	static String DESIGN_FILE = "ui_design.txt";
	public int labelCount = 0;
	public int btnCount = 0;
	public int jtCount = 0;
	public int comboboxCount = 0;
	public String className = null;
	public Vector design_vec = null;

	public UIHelperPlus() {
		initialize();
	}

	public UIHelperPlus(String designFile) {
		DESIGN_FILE = designFile;
		initialize();
	}

	public void initialize() {
		File f = new File(DESIGN_FILE);
		if (!f.exists()) {
			System.out.println("File " + DESIGN_FILE + " not found. Please privide a design file.");
			System.exit(0);
		}
		design_vec = Utils.readFile(DESIGN_FILE);
		className = (String) design_vec.elementAt(0);
	}

    public static void convert(String inputfile, String outputfile) {
		String ui_design = inputfile;
		Vector v = Utils.readFile(ui_design);
		Vector w = new Vector();
		w.add((String) v.elementAt(0));
		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			//JLabel$Hierarchy Data File|JTextField|JButton$Browse|JButton$View
			Vector u = StringUtils.parseData(line, '|');
			int row = i-1;
			int col = 0;
			for (int j=0; j<u.size(); j++) {
				String t = "" + row + "|" + col + "|" + (String) u.elementAt(j);
				col++;
				w.add(t);
			}
		}
		Utils.saveToFile(outputfile, w);
    }

    public void run() {
		PrintWriter pw = null;
		String outputfile = className + ".java";
		try {
			pw = new PrintWriter(outputfile, "UTF-8");
			printClassStmts(pw, className);
			String tf_i = null;
			String btn_1 = null;
			String btn_2 = null;
			String combo_i = null;
			int btn_count = 0;
			int combo_count = 0;
			int label_count = 0;

			for (int i=1; i<design_vec.size(); i++) {
				String label1 = null;
				String label2 = null;
				String btn1 = null;
				String btn2 = null;
				String btn1_label = null;
				String btn2_label = null;

				String line = (String) design_vec.elementAt(i);
				pw.println("\t\t//" + line);
				Vector u = StringUtils.parseData(line, '|');
				String t0 = (String) u.elementAt(0);
				Vector u0 = StringUtils.parseData(t0, '$');

				label1 = (String) (String) u0.elementAt(1);

				String t1 = (String) u.elementAt(1);
				Vector u1 = StringUtils.parseData(t1, '$');

				String component = (String) (String) u1.elementAt(0);
				if (component.compareTo("JTextField") == 0) {
					String tf = (String) (String) u1.elementAt(0);
					tf_i = "tf" + i;
					if (u.size() > 2) {
						String t2 = (String) u.elementAt(2);
						Vector u2 = StringUtils.parseData(t2, '$');
						btn1 = (String) (String) u2.elementAt(1);
						btn1_label = (String) (String) u2.elementAt(1);
						btn_count++;
						btn_1 = "btn" + btn_count;
						btn2 = null;
						if (u.size() > 3) {
							String t3 = (String) u.elementAt(3);
							Vector u3 = StringUtils.parseData(t3, '$');
							btn2 = (String) (String) u3.elementAt(1);
							btn2_label = (String) (String) u3.elementAt(1);
							btn_count++;
							btn_2 = "btn" + btn_count;
						}
					}
					printUIComponent(pw, label1, label2, tf_i, btn1_label, btn2_label);
				} else if (component.compareTo("JComboBox") == 0) {
					combo_count++;
					combo_i = "combo" + i;
					String valueStr = (String) (String) u1.elementAt(1);
					Vector values = StringUtils.parseData(valueStr, ';');
					String[] options = new String[values.size()];
					for (int j=0; j<values.size(); j++) {
						options[j] = (String) values.elementAt(j);
					}
                    if (u.size() > 2) {
						String t2 = (String) u.elementAt(2);
						Vector u2 = StringUtils.parseData(t2, '$');
						btn1 = (String) (String) u2.elementAt(1);
						btn1_label = (String) (String) u2.elementAt(1);
					}
                    printUIComponent(pw, label1, label2, combo_i, options, btn1_label, btn2_label);
				} else if (component.compareTo("JLabel") == 0) {
					label2 = (String) (String) u1.elementAt(1);
					printUIComponent(pw, label1, label2, null, null, null);
				}
			}
			pw.println("///////////////////////////////////////////////////////////////////////////");

			printLayOutStmts(pw);

			printFooter(pw);


		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			try {
				pw.close();
				System.out.println("Output file " + outputfile + " generated.");
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
	}

	public void printFooter(PrintWriter out) {
		out.println("        frame.add(panel);");
		out.println("        // Make the frame visible");
		out.println("        frame.setVisible(true);");
		out.println("    }");
		out.println("}");
	}


	public void printClassStmts(PrintWriter out, String className) {
		out.println("import gov.nih.nci.evs.restapi.ui.*;");
		out.println("import gov.nih.nci.evs.restapi.appl.*;");
		out.println("import gov.nih.nci.evs.restapi.util.*;");
		out.println("import gov.nih.nci.evs.restapi.config.*;");
		out.println("");
		out.println("import javax.swing.*;");
		out.println("import java.awt.*;");
		out.println("import java.awt.event.*;");
		out.println("import java.io.*;");
		out.println("import java.util.*;");
		out.println("import javax.swing.text.*;");
		out.println("");
		out.println("public class " + className + " {");

		out.println("");
		out.println("    public static void main(String[] args) {");
		out.println("        // Create the main frame");
		out.println("        JFrame frame = new JFrame(\"" + className + "\");");
		out.println("        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);");
		out.println("        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);");
		out.println("        frame.setSize(800, 200);");
		out.println("        frame.setLayout(new FlowLayout());");

		out.println("        JPanel panel = new JPanel();");
		out.println("        GridBagLayout layout = new GridBagLayout();");
		out.println("        panel.setLayout(layout);");
		out.println("        GridBagConstraints gbc = new GridBagConstraints();");
		out.println("");
		out.println("        gbc.fill = GridBagConstraints.HORIZONTAL;");
		out.println("");
	}

	public void printLayOutStmts(PrintWriter out) {
		int row = 0;
		int col = 0;
		String tf_i = null;
		String btn_1 = null;
		String btn_2 = null;
		int btn_count = 0;
		int label_count = 0;
		int combo_count = 0;
		String combo_i = null;
		String label_i = null;
		String label_j = null;

		for (int i=1; i<design_vec.size(); i++) {
			String btn1 = null;
			String btn2 = null;
			tf_i = null;
			combo_i = null;

			String line = (String) design_vec.elementAt(i);
			System.out.println("\n" + line);
			Vector u = StringUtils.parseData(line, '|');

			String t0 = (String) u.elementAt(0);
			Vector u0 = StringUtils.parseData(t0, '$');
			String label = (String) (String) u0.elementAt(1);
			label_count++;
			label_i = "label" + label_count;

			String t1 = (String) u.elementAt(1);
			Vector u1 = StringUtils.parseData(t1, '$');

			String component = (String) (String) u1.elementAt(0);

			System.out.println("component: " + component);

			if (component.compareTo("JLabel") == 0) {
				label = (String) (String) u1.elementAt(1);
				label_count++;
				label_j = "label" + label_count;

			} else if (component.compareTo("JTextField") == 0) {
				String tf = (String) (String) u1.elementAt(0);
				tf_i = "tf" + i;
				if (u.size() > 2) {
					String t2 = (String) u.elementAt(2);
					Vector u2 = StringUtils.parseData(t2, '$');
					btn1 = (String) (String) u2.elementAt(1);
					btn_count++;
					btn_1 = "btn" + btn_count;
					btn2 = null;
					if (u.size() > 3) {
						String t3 = (String) u.elementAt(3);
						Vector u3 = StringUtils.parseData(t3, '$');
						btn2 = (String) (String) u3.elementAt(1);
						btn_count++;
						btn_2 = "btn" + btn_count;
					}
				}

			} else if (component.compareTo("JComboBox") == 0) {
				combo_count++;
				combo_i = "combobox" + combo_count;
				String t2 = (String) u.elementAt(2);
				Vector u2 = StringUtils.parseData(t2, '$');
				btn1 = (String) (String) u2.elementAt(1);
				btn_count++;
				btn_1 = "btn" + btn_count;
				btn2 = null;
				if (u.size() > 3) {
					String t3 = (String) u.elementAt(3);
					Vector u3 = StringUtils.parseData(t3, '$');
					btn2 = (String) (String) u3.elementAt(1);
					btn_count++;
					btn_2 = "btn" + btn_count;
				}
			}

			System.out.println("label_i: " + label_i);
			System.out.println("label_j: " + label_j);
			System.out.println("tf_i: " + tf_i);
			System.out.println("combo_i: " + combo_i);
			System.out.println("btn_1: " + btn_1);
			System.out.println("btn_2: " + btn_2);

			out.println("        gbc.gridx = " + col + ";");
			out.println("        gbc.gridy = " + row + ";");
			out.println("        panel.add(" + label_i + ", gbc" + ");");
			out.println("");
			col++;
			out.println("        gbc.gridx = " + col + ";");
			out.println("        gbc.gridy = " + row + ";");
			out.println("        gbc.insets = new Insets(3, 3, 3, 3);");

			if (component.compareTo("JTextField") == 0) {
				out.println("        panel.add(" + tf_i + ", gbc);");
			} else if (component.compareTo("JComboBox") == 0) {
				out.println("        panel.add(" + combo_i + ", gbc);");
			} else if (component.compareTo("JLabel") == 0) {
				out.println("        panel.add(" + label_j + ", gbc);");
			}
			out.println("");

			if (btn_1 != null) {
				System.out.println("btn_1 != null");
				col++;
				out.println("        gbc.gridx = " + col + ";");
				out.println("        gbc.gridy = " + row + ";");
				out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
				out.println("        panel.add(" + btn_1 + ", gbc);");
				out.println("");
		    }

			if (btn_2 != null) {
				System.out.println("btn_2 != null");
				col++;
				out.println("        gbc.gridx = " + col + ";");
				out.println("        gbc.gridy = " + row + ";");
				out.println("        gbc.insets = new Insets(3, 3, 3, 3);");
				out.println("        panel.add(" + btn_2 + ", gbc);");
				out.println("");
		    }

		    row++;
		    col = 0;
			btn_1 = null;
			btn_2 = null;
			label_i = null;
			label_j = null;
			tf_i = null;
			combo_i = null;
			out.println("\t\t/////////////////////////////////////////////////");
		}
	}

	public void printBtnActionListener(PrintWriter out, String tf, String btn, String btnLabel) {
		out.println("        " + btn + ".addActionListener(new ActionListener() {");
		out.println("			public void actionPerformed(ActionEvent e) {");
		out.println("				String s = e.getActionCommand();");
		out.println("				if (s.equals(\"Browse\")) {");
		out.println("					JFileChooser fileChooser = new JFileChooser();");
		out.println("					fileChooser.setDialogTitle(\"Select File\");");
        out.println("					File defaultDirectory = new File(System.getProperty(\"user.dir\"));");
        out.println("					fileChooser.setCurrentDirectory(defaultDirectory);");
		out.println("					int userSelection = fileChooser.showOpenDialog(null);");
		out.println("					if (userSelection == JFileChooser.APPROVE_OPTION) {");
		out.println("						File fileToOpen = fileChooser.getSelectedFile();");
		out.println("						String inputfile = fileToOpen.getAbsolutePath();");

		out.println("					}");
		out.println("				} else {");
		out.println("				     // <Add action statements here.>");
		out.println("				}");
		out.println("			}");
		out.println("        });");
	}

	public void printUIComponent(PrintWriter out, String label1, String label2, String combo, String[] options, String btnLabel1, String btnLabel2) {
		if (label1 != null) {
			labelCount++;
			out.println("        JLabel label" + labelCount + " = new JLabel(\"" + label1 + ":\");");
		}

		if (label2 != null) {
			labelCount++;
			out.println("        JLabel label" + labelCount + " = new JLabel(\"" + label2 + "\");");
		}

        if (combo != null) {
			comboboxCount++;
			out.println("\t\tString[] options" + comboboxCount + " = new String[]{");

			String t = "";
			for (int i=0; i<options.length-1; i++) {
				t = (String) options[i];
				out.println("\t\t\t\"" + t + "\",");
			}
			t = (String) options[options.length-1];
			out.println("\t\t\t\"" + t + "\"};");

			out.println("        JComboBox<String> combobox" + comboboxCount + " = new JComboBox<>(" + "options" + comboboxCount + ");");
			out.println("        " + "combobox" + comboboxCount + ".setSelectedIndex(0);");
		}

		if (btnLabel1 != null) {
			btnCount++;
			out.println("        JButton btn" + btnCount + " = new JButton(\"" + btnLabel1 + "\");");
		}

		if (btnLabel2 != null) {
			btnCount++;
			out.println("        JButton btn" + btnCount + " = new JButton(\"" + btnLabel2 + "\");");
			printBtnActionListener(out, null, "btn" + btnCount, "" + btnLabel2 + "");
		}
	}

	public void printUIComponent(PrintWriter out, String label1, String label2, String tf, String btnLabel1, String btnLabel2) {
		if (label1 != null) {
			labelCount++;
			out.println("        JLabel label" + labelCount + " = new JLabel(\"" + label1 + ":\");");
		}

		if (label2 != null) {
			labelCount++;
			out.println("        JLabel label" + labelCount + " = new JLabel(\"" + label2 + "\");");
		}

		if (tf != null) {
			jtCount++;
			out.println("        JTextField " + tf + " = new JTextField();");
			out.println("        " + tf + ".setPreferredSize(new Dimension(600, 30));");
		}

		if (btnLabel1 != null) {
			btnCount++;
			out.println("        JButton btn" + btnCount + " = new JButton(\"" + btnLabel1 + "\");");
			printBtnActionListener(out, tf, "btn" + btnCount, "" + btnLabel1 + "");
		}

		if (btnLabel2 != null) {
			btnCount++;
			out.println("        JButton btn" + btnCount + " = new JButton(\"" + btnLabel2 + "\");");
			printBtnActionListener(out, tf, "btn" + btnCount, "" + btnLabel2 + "");
		}
	}

    public static void printRadioButtonGroup(PrintWriter pw, int btngroup_count, String[] options) {
		try {
			String panelLabel = "btnGroupPanel" + btngroup_count;
			//System.out.println("JPanel " + panelLabel + " = new JPanel();");
			pw.println("JPanel " + panelLabel + " = new JPanel();");
			String btnGroupLabel = "btnGroup" + btngroup_count;
			pw.println("ButtonGroup " + btnGroupLabel + " = new ButtonGroup();");
			for (int i=0; i<options.length; i++) {
				String btngroupId = "" + btngroup_count + "_" + i;
				pw.println("JRadioButton btn_" + btngroupId + " = new JRadioButton(" + "\"" + options[i] + "\"" + ");");
				pw.println("btn_" + btngroupId + " .addActionListener(new ActionListener() {");
				pw.println("\tpublic void actionPerformed(ActionEvent e) {");
				pw.println("\tSystem.out.println(\"Clicked!\");");
				pw.println("}");
				pw.println("});");
				pw.println(btnGroupLabel + ".add(btn_" + btngroupId + ");");
				pw.println(panelLabel + ".add(btn_" + btngroupId + ");");
			}
	    } catch (Exception ex) {
			ex.printStackTrace();
		}
	}

    public void printUIComponents(PrintWriter out) {
		int labelCount = 0;
		int btnCount = 0;
		int jtCount = 0;
		int comboboxCount = 0;
		String btn_i = null;
		String label_i = null;
		String jt_i = null;
		String combo_i = null;
		String btnLabel = null;
		String label = null;
		String[] options = null;
		int btngroup_count = 0;
		String btngroup_i = null;
		int scrollpane_count = 0;
		String scrollpaneId = null;
		int tp_count = 0;
		String tpId = null;

		Vector v = Utils.readFile(DESIGN_FILE);
		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String columnStr = (String) u.elementAt(0);
			int col = Integer.parseInt(columnStr);
			String rowStr = (String) u.elementAt(1);
			int row = Integer.parseInt(rowStr);
			String componentStr = (String) u.elementAt(2);
			Vector u2 = StringUtils.parseData(componentStr, '$');
			String component = (String) u2.elementAt(0);
			if (component.compareTo("JLabel") == 0) {
				label = (String) u2.elementAt(1);
				labelCount++;
				out.println("        JLabel label" + labelCount + " = new JLabel(\"" + label + "\");");
			} else if (component.compareTo("JTextField") == 0) {
				jtCount++;
				out.println("        JTextField tf" + jtCount + " = new JTextField();");
				out.println("        tf" + jtCount + ".setPreferredSize(new Dimension(600, 30));");
				if (u2.size() == 2) {
					String s2 = (String) u2.elementAt(1);
					out.println("        tf" + jtCount + ".setText(" + "\"" + s2 + "\");");
				}
			} else if (component.compareTo("JButton") == 0) {
				btnLabel = (String) u2.elementAt(1);
				btnCount++;
				out.println("        JButton btn" + btnCount + " = new JButton(\"" + btnLabel + "\");");
				printBtnActionListener(out, "tf" + jtCount, "btn" + btnCount, btnLabel);

			} else if (component.compareTo("JComboBox") == 0) {
				comboboxCount++;
				out.println("\t\tString[] options" + comboboxCount + " = new String[]{");
				String t = "";

				String valueStr = (String) (String) u2.elementAt(1);
				Vector values = StringUtils.parseData(valueStr, ';');
				options = new String[values.size()];
				for (int j=0; j<values.size(); j++) {
					options[j] = (String) values.elementAt(j);
				}

				for (int j=0; j<options.length-1; j++) {
					t = (String) options[j];
					out.println("\t\t\t\"" + t + "\",");
				}
				t = (String) options[options.length-1];
				out.println("\t\t\t\"" + t + "\"};");
				out.println("        JComboBox<String> combobox" + comboboxCount + " = new JComboBox<>(" + "options" + comboboxCount + ");");
				out.println("        " + "combobox" + comboboxCount + ".setSelectedIndex(0);");
			} else if (component.compareTo("ButtonGroup") == 0) {
				btngroup_count++;
				btngroup_i = "btngroup" + btngroup_count;
				String valueStr = (String) u2.elementAt(1);
				Vector u3 = StringUtils.parseData(valueStr, ';');
				options = new String[u3.size()];
				for (int j=0; j<u3.size(); j++) {
					options[j] = (String) u3.elementAt(j);
				}
				printRadioButtonGroup(out, btngroup_count, options);

			} else if (component.compareTo("JScrollPane") == 0) {
				scrollpane_count++;
				scrollpaneId = "scrollpan_" + scrollpane_count;
				tp_count++;
				tpId = "tp_" + tp_count;
				out.println("        JTextPane " + tpId + " = new JTextPane();");
				out.println("        " + tpId + ".setPreferredSize(new Dimension(600, 400));");
				out.println("        JScrollPane " + scrollpaneId + " = SwingComponents.createJScrollPane(" + tpId + ", 12, Color.BLUE);");
			}

		}

		labelCount = 0;
		btnCount = 0;
		jtCount = 0;
		comboboxCount = 0;
		btngroup_count = 0;

		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String rowStr = (String) u.elementAt(0);
			int row = Integer.parseInt(rowStr);
			String columnStr = (String) u.elementAt(1);
			int col = Integer.parseInt(columnStr);
			String componentStr = (String) u.elementAt(2);
			Vector u2 = StringUtils.parseData(componentStr, '$');
			String component = (String) u2.elementAt(0);

			out.println("        gbc.gridx = " + col + ";");
			out.println("        gbc.gridy = " + row + ";");
			out.println("        gbc.insets = new Insets(3, 3, 3, 3);");

			if (component.compareTo("JButton") == 0) {
				btnCount++;
				out.println("        panel.add(btn" + btnCount + ", gbc);");
			} else if (component.compareTo("JLabel") == 0) {
				labelCount++;
				out.println("        panel.add(label" + labelCount + ", gbc);");
			} else if (component.compareTo("JTextField") == 0) {
				jtCount++;
				out.println("        panel.add(tf" + jtCount + ", gbc);");
			} else if (component.compareTo("JComboBox") == 0) {
				comboboxCount++;
				out.println("        panel.add(combobox" + comboboxCount + ", gbc);");
			} else if (component.compareTo("ButtonGroup") == 0) {
				btngroup_count++;
				String panelLabel = "btnGroupPanel" + btngroup_count;
				out.println("        panel.add(" + panelLabel + ", gbc);");
			} else if (component.compareTo("JScrollPane") == 0) {
				scrollpane_count++;
				String panelLabel = "scrollpan_" + scrollpane_count;
				out.println("        panel.add(" + panelLabel + ", gbc);");
			}
		}
	}

    public void generate() {
		PrintWriter pw = null;
		String outputfile = className + ".java";
		try {
			pw = new PrintWriter(outputfile, "UTF-8");
			printClassStmts(pw, className);
			printUIComponents(pw);
			printFooter(pw);
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			try {
				pw.close();
				System.out.println("Output file " + outputfile + " generated.");
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
	}

/*
	public static void main(String[] args) {
		String designFile = DESIGN_FILE;
		if (args.length == 1) {
			designFile = args[0];
		}
		new UIHelperPlus(designFile).generate();
	}
*/
    public static void main(String[] args) {
		String designFile = args[0];
		String altDesignFile = "alt_" + designFile;
		convert(designFile, altDesignFile);
		new UIHelperPlus(altDesignFile).generate();
	}
}

/* Sample ui_design.txt:
Test
0|0|JLabel$Hierarchy Data File
0|1|JTextField
0|2|JButton$Browse
0|3|JButton$View
1|0|JLabel$Branch Data File
1|1|JTextField
1|2|JButton$Browse
1|3|JButton$View
2|0|JLabel$Report Format
2|1|JComboBox$ASCII;Default Mutable Tree Node;MS Word;HTML
2|2|JButton$Generate
3|0|JLabel$Status
3|1|JLabel$
*/

