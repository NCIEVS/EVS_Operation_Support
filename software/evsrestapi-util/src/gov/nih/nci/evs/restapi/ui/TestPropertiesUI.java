package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

import javax.swing.event.*;

public class TestPropertiesUI {
    public static String TABLE_DATA_FILE = "table_data.txt";

    public static void saveTableData(String filename, String[][] data, char delim) {
		JTableMaker.saveTableData(filename, data, delim);
	}

	public static Vector changeDelimiter(String inputfile, char from, char to) {
		File f = new File(inputfile);
		if (!f.exists()) {
			System.out.println("ERROR: Input file " + inputfile + " does not exist.");
			return null;
		}
		Vector v = Utils.readFile(inputfile);
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			line = line.trim();
			if (line.length() > 0) {
				line = line.replace("" + from, "" + to);
				w.add(line);
			}
		}
		return w;
	}

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("TestPropertiesUI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

/*
//JLabel$Output Directory|JTextField|JButton$Browse
        JLabel label_1 = new JLabel("Output Directory");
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
//JLabel$Property File|JTextField|JButton$Generate
        JLabel label_2 = new JLabel("Property File");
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
        JButton btn_2 = new JButton("Generate");
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);
*/

//JLabel$Property File Content|JTable|JButton$Save
        JLabel label_3 = new JLabel("Property File Content");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);

        Vector v = changeDelimiter("resources/Test.properties", '=', '\t');
        Utils.saveToFile(TABLE_DATA_FILE, v);

		JTable table = SwingComponents.createJTable(TABLE_DATA_FILE, false);
		JScrollPane scrollpan_1 = SwingComponents.createTableScrollPane(table);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_1, gbc);

        JLabel label_3a = new JLabel("Edit Log");
        JTextPane logTextPane = new JTextPane();
        JScrollPane logScrollPane = SwingComponents.createJScrollPane4JTextPane(logTextPane);
        logScrollPane.setPreferredSize(new Dimension(600, 200));

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3a, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(logScrollPane, gbc);

        JButton btn_3 = new JButton("Save");
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_3, gbc);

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

        /*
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
				if (s.equals("Generate")) {
					try {

					} catch (Exception ex) {

					}
				}
			}
        });

        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Save")) {
					try {
						DefaultTableModel model = (DefaultTableModel) table.getModel();
						int num_rows = table.getRowCount();
						int num_cols = table.getColumnCount();
						System.out.println("Number of rows: " + num_rows);
						System.out.println("Number of columns: " + num_cols);
						Vector w = new Vector();
						for (int i=0; i<num_rows; i++) {
							int row = i;
							Object key = table.getValueAt(row, 0);
							Object value = table.getValueAt(row, 1);
							if (key != null && value != null) {
								//?????????????????????????????????????????????????
                                //model.fireTableCellUpdated(row, 0);
                                //model.fireTableCellUpdated(row, 1);

								String t0 = table.getValueAt(row, 0).toString();
								String t1 = table.getValueAt(row, 1).toString();
								if (row < 5) {
									System.out.println(t0 + "=" + t1);
								}
								w.add(t0 + "=" + t1);
							}
						}
						String outputfile = "Test.properties";
						Utils.saveToFile(outputfile, w);
						label_5.setText("Property file saved as " + outputfile + ".");

					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}

			}
        });
        */

		table.getModel().addTableModelListener(new TableModelListener() {
			public void tableChanged(TableModelEvent e) {

				if (e.getType() == TableModelEvent.UPDATE) {
					int row = e.getFirstRow();
					int col = e.getColumn();
                    String t0 = table.getValueAt(row, col).toString();
					System.out.println(t0);
                    String line = "" + row + "|" + col + "|" + t0;
                    SwingComponents.appendLine(logTextPane, line);
				}
			}
		});

        btn_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Save")) {
					try {
						String log = logTextPane.getText();
						Vector u = StringUtils.parseData(log, '\n');
						Utils.saveToFile("change.log", u);
						Utils.dumpVector("change.log", u);
						String[][] data = JTableMaker.loadTableData(TABLE_DATA_FILE, false);
						String outputfile = "mod_" + TABLE_DATA_FILE;
						System.out.println(outputfile);
						for (int i=0; i<u.size(); i++) {
							String line = (String) u.elementAt(i);
							Vector u2 = StringUtils.parseData(line, '|');
							String rowStr = (String) u2.elementAt(0);
							int row = Integer.parseInt(rowStr);
							String colStr = (String) u2.elementAt(1);
							int col = Integer.parseInt(colStr);
							data[row][col] = (String) u2.elementAt(2);
						}
						saveTableData(outputfile, data, '=');
						label_5.setText("Property file saved as " + outputfile);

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
/*
String[][] data = JTableMaker.loadTableData(filename, heading);
*/