package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;
import java.io.File;
import java.util.*;
import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.DefaultComboBoxModel;
import javax.swing.BoxLayout;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.*;
import javax.swing.text.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class SwingComponents {
	static String PARENT_CHILD_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.hierfile; // "parent_child.txt";
    public static HierarchyHelper hh = null;

    static {
		hh = new HierarchyHelper(Utils.readFile(PARENT_CHILD_FILE));
	}

	public static void setHierarchyHelper(HierarchyHelper hh) {
		hh = hh;
	}

    private static void createFileNodes(DefaultMutableTreeNode node, File file) {
        for (File child : file.listFiles()) {
            DefaultMutableTreeNode childNode = new DefaultMutableTreeNode(child.getName());
            node.add(childNode);
            if (child.isDirectory()) {
                createFileNodes(childNode, child);
            }
        }
    }

    public static JTree createFileTree(File f) {
		String filename = f.getName();
        DefaultMutableTreeNode root = new DefaultMutableTreeNode(filename);
        createFileNodes(root, f);
        JTree tree = new JTree(root);
        return tree;
	}

    public static JScrollPane createFileScrollPane(File f) {
		String filename = f.getName();
        DefaultMutableTreeNode root = new DefaultMutableTreeNode(filename);
        createFileNodes(root, f);
        JTree tree = new JTree(root);
        JScrollPane scrollPane = new JScrollPane(tree);
		return scrollPane;
	}

    public static JScrollPane createFileScrollPane() {
		File f = new File(System.getProperty("user.dir"));
		String filename = f.getName();
        DefaultMutableTreeNode root = new DefaultMutableTreeNode(filename);
        createFileNodes(root, new File(System.getProperty("user.dir")));
        JTree tree = new JTree(root);
        JScrollPane scrollPane = new JScrollPane(tree);
		return scrollPane;
	}

    private static DefaultMutableTreeNode createTreeNode(String code) {
		DefaultMutableTreeNode dmtn = new DefaultMutableTreeNode();
		String label = hh.getLabel(code);
		dmtn.setUserObject(label + " (" + code + ")");
		Vector subs = hh.getSubclassCodes(code);
		if (subs != null) {
			for (int i=0; i<subs.size(); i++) {
				String sub = (String) subs.elementAt(i);
                DefaultMutableTreeNode child = createTreeNode(sub);
				dmtn.add(child);
			}
		}
		return dmtn;
	}

    public static JTree createHierarchyTree() {
		DefaultMutableTreeNode dmtn = new DefaultMutableTreeNode();
		String label = "NCI Thesaurus";
		dmtn.setUserObject(label);
		Vector roots = hh.getRoots();
		Vector v = new Vector();
		for (int i=0; i<roots.size(); i++) {
			String root = (String) roots.elementAt(i);
			v.add(hh.getLabel(root) + "|" + root);
		}
		v = new SortUtils().quickSort(v);

		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			DefaultMutableTreeNode childNode = createTreeNode((String) u.elementAt(1));
			dmtn.add(childNode);
		}
        JTree tree = new JTree(dmtn);
		return tree;
	}

    public static JTree createHierarchyTree(String rootCode) {
		DefaultMutableTreeNode root = createTreeNode(rootCode);
        JTree tree = new JTree(root);
		return tree;
	}

    public static JScrollPane createHierarchyScrollPane(String rootCode) {
		DefaultMutableTreeNode root = createTreeNode(rootCode);
        JTree tree = new JTree(root);
        JScrollPane scrollPane = new JScrollPane(tree);
		return scrollPane;
	}

    public static void addTreeSelectionListener(JTree tree, Object component) {
		tree.addTreeSelectionListener(new TreeSelectionListener() {
			public void valueChanged(TreeSelectionEvent e) {
				DefaultMutableTreeNode node = (DefaultMutableTreeNode) e.getPath().getLastPathComponent();
				if (node != null) {
					if (component instanceof JTextField) {
						JTextField tf = (JTextField) component;
						tf.setText((String) node.getUserObject());
					} else if (component instanceof JLabel) {
						JLabel label = (JLabel) component;
						label.setText((String) node.getUserObject());
					}
					System.out.println("Node selected: " + node.getUserObject());
				}
			}
		});
	}

	public static JTextPane createJTextPane(int x_dim, int y_dim, int fontSize, Color color) {
		JTextPane textPane = new JTextPane();
        textPane.setPreferredSize(new Dimension(x_dim, y_dim));
        SimpleAttributeSet boldAttr = new SimpleAttributeSet();
        StyleConstants.setBold(boldAttr, true);
        StyleConstants.setFontSize(boldAttr, fontSize);
        StyleConstants.setForeground(boldAttr, color);
        textPane.setCharacterAttributes(boldAttr, false);
        textPane.setText("");

        SimpleAttributeSet normalAttr = new SimpleAttributeSet();
        StyleConstants.setBold(normalAttr, false);
        textPane.setCharacterAttributes(normalAttr, false);
        return textPane;
	}

    public static JScrollPane createJScrollPane4JTextPane(JTextPane textPane) {
		JScrollPane scrollPane = new JScrollPane(textPane,
				JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
				JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		return scrollPane;
	}

	public static JButton createFileChooserButton(String title, JTextField tf1, boolean directoryOnly) {
        JButton btn = new JButton("Browse");
        btn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Browse")) {
					JFileChooser fileChooser = new JFileChooser();
					fileChooser.setDialogTitle(title);
					File defaultDirectory = new File(System.getProperty("user.dir"));
					fileChooser.setCurrentDirectory(defaultDirectory);
					if (directoryOnly) {
						fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
					}
					int userSelection = fileChooser.showOpenDialog(null);
					if (userSelection == JFileChooser.APPROVE_OPTION) {
						File fileToOpen = fileChooser.getSelectedFile();
						String inputfile = fileToOpen.getAbsolutePath();
						tf1.setText(inputfile);
					}
				}
			}
        });
        return btn;
	}

	public static JButton createFileChooserButton(String title, Vector extensionFilters, JComponent component) {
        JButton btn1 = new JButton("Browse");
        btn1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Browse")) {
					JFileChooser fileChooser = new JFileChooser();
					fileChooser.setDialogTitle(title);
                    if (extensionFilters != null) {
						for (int i=0; i<extensionFilters.size(); i++) {
							String t = (String) extensionFilters.elementAt(i);
							Vector u = StringUtils.parseData(t, '|');
							fileChooser.addChoosableFileFilter(new FileNameExtensionFilter(
								(String) u.elementAt(0),
								(String) u.elementAt(1)
								));
						}
					}
					File defaultDirectory = new File(System.getProperty("user.dir"));
					fileChooser.setCurrentDirectory(defaultDirectory);
					int userSelection = fileChooser.showOpenDialog(null);
					if (userSelection == JFileChooser.APPROVE_OPTION) {
						File fileToOpen = fileChooser.getSelectedFile();
						String inputfile = fileToOpen.getAbsolutePath();
						if (component instanceof JTextField) {
							JTextField tf = (JTextField) component;
							tf.setText(inputfile);
						} else if (component instanceof JTextPane) {
							JTextPane tp = (JTextPane) component;
							tp.setText(inputfile);
						} else if (component instanceof JLabel) {
							JLabel label = (JLabel) component;
							label.setText(inputfile);
						}
					}
				}
			}
        });
        return btn1;
	}

	public static void gridBagConstraintsLayout(GridBagConstraints gbc, int row,
	    int numCols, Vector<JComponent> components, JPanel panel) {
		for (int i=0; i<numCols; i++) {
	        gbc.gridx = i;
	        gbc.gridy = row;
	        gbc.insets = new Insets(3, 3, 3, 3);
	        panel.add(components.elementAt(i), gbc);
		}
	}

	public static void gridBagConstraintsLayout(GridBagConstraints gbc, int row,
	    int[] cols, Vector<JComponent> components, JPanel panel) {
		for (int i=0; i<cols.length; i++) {
	        gbc.gridx = cols[i];
	        gbc.gridy = row;
	        gbc.insets = new Insets(3, 3, 3, 3);
	        panel.add(components.elementAt(i), gbc);
		}
	}

	public static JPanel gridBagConstraintsLayout(GridBagConstraints gbc, int[] rows, int[] cols,
	    Vector<JComponent> components) {
		JPanel panel = new JPanel();
		for (int i=0; i<components.size(); i++) {
	        gbc.gridx = cols[i];
	        gbc.gridy = rows[i];
	        gbc.insets = new Insets(3, 3, 3, 3);
	        panel.add(components.elementAt(i), gbc);
		}
		return panel;
	}

	public static JPanel boxHorizontalLayout(Vector<JComponent> components) {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
		//verticalPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
		for (int i=0; i<components.size(); i++) {
			Component c = (Component) components.elementAt(i);
			panel.add(c);
			panel.add(Box.createRigidArea(new Dimension(0, 5)));
		}
        return panel;
	}

	public static JPanel boxVerticalLayout(Vector<JComponent> components) {
		JPanel verticalPanel = new JPanel();
		verticalPanel.setLayout(new BoxLayout(verticalPanel, BoxLayout.Y_AXIS));
		for (int i=0; i<components.size(); i++) {
			Component c = (Component) components.elementAt(i);
			verticalPanel.add(c);
			verticalPanel.add(Box.createRigidArea(new Dimension(0, 5)));
		}
        return verticalPanel;
	}

	public static JTextPane createJTextPane(int dim_x, int dim_y) {
        JTextPane jt = new JTextPane();
        jt.setPreferredSize(new Dimension(dim_y, dim_x));
        return jt;
	}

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

    public static JPanel createButtonGroupPanel(String delimitedLabels) {
		char delim = ';';
		return createButtonGroupPanel(delimitedLabels, delim);
	}

    public static JPanel createButtonGroupPanel(String delimitedLabels, char delim) {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
		ButtonGroup btnGroup = new ButtonGroup();
		Vector labels = StringUtils.parseData(delimitedLabels, delim);
		for (int i=0; i<labels.size(); i++) {
			String label = (String) labels.elementAt(i);
			JRadioButton btn = new JRadioButton(label);
			if (i == 0) {
				btn.setSelected(true);
			}
			btnGroup.add(btn);
			panel.add(btn);
		}
		return panel;
	}

    public static java.util.List<JRadioButton> findRadioButtonByLabel(Container container, String labelText) {
        java.util.List<JRadioButton> matches = new java.util.ArrayList<>();
        for (Component comp : container.getComponents()) {
            if (comp instanceof JRadioButton) {
                JRadioButton cb = (JRadioButton) comp;
                if (labelText.equals(cb.getText())) {
                    matches.add(cb);
                }
            } else if (comp instanceof Container) {
                // Recursively search nested containers
                matches.addAll(findRadioButtonByLabel((Container) comp, labelText));
            }
        }
        return matches;
    }

    public static void addRadioButtonActionListener(JFrame f, String delimitedLabels, char delim) {
		Vector labels = StringUtils.parseData(delimitedLabels, delim);
		for (int i=0; i<labels.size(); i++) {
			String label = (String) labels.elementAt(i);
			java.util.List<JRadioButton> btns = findRadioButtonByLabel(f.getContentPane(), label);
			for (int j=0; j<btns.size(); j++) {
				JRadioButton btn = (JRadioButton) btns.get(j);
				btn.addActionListener(e -> {
					if (e.getID() == ActionEvent.ACTION_PERFORMED) {
						System.out.println("User clicked button " + label);//e.getID());
					}
				});
			}
		}
	}

	public static JRadioButton findRadioButtonByLabel(JFrame f, String label) {
		java.util.List<JRadioButton> btns = findRadioButtonByLabel(f.getContentPane(), label);
		if (btns.size() > 0) {
			return (JRadioButton) btns.get(0);
		}
		return null;
	}

    public static JPanel createCheckBoxPanel(String delimitedLabels) {
		char delim = ';';
		return createCheckBoxPanel(delimitedLabels, delim);
	}

    public static JPanel createCheckBoxPanel(String delimitedLabels, char delim) {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
		Vector labels = StringUtils.parseData(delimitedLabels, delim);
		for (int i=0; i<labels.size(); i++) {
			String label = (String) labels.elementAt(i);
			JCheckBox checkBox = new JCheckBox(label);
			checkBox.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					String s = e.getActionCommand();
				}
			});
			p.add(checkBox);
		}
		return p;
	}

    // Method to find all JCheckBoxes with a given label text
    public static java.util.List<JCheckBox> findCheckBoxesByLabel(Container container, String labelText) {
        java.util.List<JCheckBox> matches = new java.util.ArrayList<>();
        for (Component comp : container.getComponents()) {
            if (comp instanceof JCheckBox) {
                JCheckBox cb = (JCheckBox) comp;
                if (labelText.equals(cb.getText())) {
                    matches.add(cb);
                }
            } else if (comp instanceof Container) {
                // Recursively search nested containers
                matches.addAll(findCheckBoxesByLabel((Container) comp, labelText));
            }
        }
        return matches;
    }

    public static void addCheckBoxActionListener(JFrame f, String delimitedLabels, char delim) {
		Vector labels = StringUtils.parseData(delimitedLabels, delim);
		for (int i=0; i<labels.size(); i++) {
			String label = (String) labels.elementAt(i);
			java.util.List<JCheckBox> checkBoxes = findCheckBoxesByLabel(f.getContentPane(), label);
			for (int j=0; j<checkBoxes.size(); j++) {
				JCheckBox checkbox = (JCheckBox) checkBoxes.get(j);
				checkbox.addActionListener(e -> {
					if (e.getID() == ActionEvent.ACTION_PERFORMED) {
						System.out.println("User clicked checkbox " + label);//e.getID());
					}
				});
			}
		}
	}

	public static JCheckBox findCheckBoxByLabel(JFrame f, String label) {
		java.util.List<JCheckBox> checkBoxes = findCheckBoxesByLabel(f.getContentPane(), label);
		if (checkBoxes.size() > 0) {
			return (JCheckBox) checkBoxes.get(0);
		}
		return null;
	}

    public static JPanel createButtonPanel(Vector<Component> components) {
		JPanel btnPanel = new JPanel();
		btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.PAGE_AXIS));
		for (int i=0; i<components.size(); i++) {
			btnPanel.add((Component) components.elementAt(i));
		}
		return btnPanel;
	}

    public static JButton createFileChooserButton(String title, String filterStr, JTextField tf) {
		char delim = ';';
		return createFileChooserButton(title, filterStr, delim, tf);
	}

    public static JButton createFileChooserButton(String title, String filterStr, char delim, JTextField tf) {
        Vector filters = StringUtils.parseData(filterStr, delim);
	    JButton btn = SwingComponents.createFileChooserButton(title, filters, tf);
	    return btn;
	}


    public static JScrollPane createScrollPane(int dim_x, int dim_y) {
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setPreferredSize(new Dimension(dim_x, dim_y));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
	    return scrollPane;
	}

    /**
     * Appends a line of text to the JTextPane.
     * Handles newline insertion and scrolls to the bottom.
     */
    public static void appendLine(JTextPane textPane, String line) {
        StyledDocument doc = textPane.getStyledDocument();
        try {
            // Ensure newline if there is already content
            if (doc.getLength() > 0) {
                doc.insertString(doc.getLength(), "\n", null);
            }
            doc.insertString(doc.getLength(), line, null);

            // Auto-scroll to bottom
            textPane.setCaretPosition(doc.getLength());
        } catch (BadLocationException ex) {
            ex.printStackTrace();
        }
    }

    public static void appendLine(JTextPane textPane, String line, Color color) {
        StyledDocument doc = textPane.getStyledDocument();
        try {
            SimpleAttributeSet boldRed = new SimpleAttributeSet();
            StyleConstants.setBold(boldRed, true);
            StyleConstants.setForeground(boldRed, color);
            doc.setCharacterAttributes(100, 20, boldRed, true);

            // Ensure newline if there is already content
            if (doc.getLength() > 0) {
                doc.insertString(doc.getLength(), "\n", null);
            }
            doc.insertString(doc.getLength(), line, null);

            // Auto-scroll to bottom
            textPane.setCaretPosition(doc.getLength());
        } catch (BadLocationException ex) {
            ex.printStackTrace();
        }
    }

    public static JButton createSaveButton(JTextPane tp, JLabel label) {
		JButton btn = new JButton("Save");
		btn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Save")) {
					JFileChooser chooser = new JFileChooser();
					File defaultDirectory = new File(System.getProperty("user.dir"));
					chooser.setCurrentDirectory(defaultDirectory);
					int result = chooser.showOpenDialog(null);
					if (result == JFileChooser.APPROVE_OPTION) {
						File selected = chooser.getSelectedFile();
						Vector w = new Vector();
						String text = tp.getText();
						w.add(text);
						Utils.saveToFile(selected.getAbsolutePath(), w);
						if (label != null) {
							label.setText("Content saved as " + selected.getAbsolutePath());
						}
					}
				}
			}
        });
        return btn;
	}

	public static JScrollPane createTableScrollPane(String[] columnNames, String[][] data) {
		JTable table = new JTable(data, columnNames);
		JScrollPane scrollPane = new JScrollPane(table);
        return scrollPane;
	}

	public static JTable createJTable(String filename, boolean heading) {
		String[] columnNames = JTableMaker.getColumnNames(filename, heading);
		String[][] data = JTableMaker.loadTableData(filename, heading);
		JTable table = new JTable(data, columnNames);
		return table;
	}

	public static JScrollPane createTableScrollPane(JTable table) {
		JScrollPane scrollPane = new JScrollPane(table);
        return scrollPane;
	}

    public static JButton createDirectoryChosenButton(String title, JTextField tf) {
        JButton btn = new JButton("Browse");
        btn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Browse")) {
					JFileChooser fileChooser = new JFileChooser();
					fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
					fileChooser.setDialogTitle(title);
					try {
						File defaultDirectory = new File(System.getProperty("user.dir"));
						fileChooser.setCurrentDirectory(defaultDirectory);
					} catch (Exception ex) {

					}
					int userSelection = fileChooser.showOpenDialog(null);
					if (userSelection == JFileChooser.APPROVE_OPTION) {
						File fileToOpen = fileChooser.getSelectedFile();
						String inputfile = fileToOpen.getAbsolutePath();
						tf.setText(inputfile);
					}
				}
			}
        });
        return btn;
	}

	public static JComboBox createJComboBox() {
		int x_dim = 300;
		int y_dim = 25;
		return createJComboBox(null, x_dim, y_dim);
	}

	public static JComboBox createJComboBox(int x_dim, int y_dim) {
		return createJComboBox(null, x_dim, y_dim);
	}

	public static JComboBox createJComboBox(Vector elements, int x_dim, int y_dim) {
		DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
		if (elements != null && elements.size() > 0) {
			for (int i=0; i<elements.size(); i++) {
				String element = (String) elements.elementAt(i);
				model.addElement(element);
			}
		}
		JComboBox<String> comboBox = new JComboBox<>(model);
		comboBox.setPreferredSize(new Dimension(x_dim, y_dim));
		return comboBox;
	}

    public static void populateJComboBox(JComboBox comboBox, String action, Vector items) {
		if (items != null && items.size() > 0) {
	   // Retrieve the model safely
			ComboBoxModel<String> model = comboBox.getModel();
			if (model instanceof DefaultComboBoxModel) {
				DefaultComboBoxModel<String> defaultModel = (DefaultComboBoxModel<String>) model;
				if (action.compareTo("Add") == 0) {
					for (int i=0; i<items.size(); i++) {
						String item = (String) items.elementAt(i);
						defaultModel.addElement(item);
					}
				} else if (action.compareTo("Remove") == 0) {
					for (int i=0; i<items.size(); i++) {
						String item = (String) items.elementAt(i);
						defaultModel.removeElement(item);
					}
				}
			}
			// Print all items
			for (int i = 0; i < model.getSize(); i++) {
				System.out.println("Item " + i + ": " + model.getElementAt(i));
			}
		} else {
			System.out.println("The combo box does not use DefaultComboBoxModel.");
		}
	}

    public static JPanel createButtonGroupPanel(Vector<JButton> btn_vec) {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
		ButtonGroup btnGroup = new ButtonGroup();
		for (int i=0; i<btn_vec.size(); i++) {
			JButton btn = (JButton) btn_vec.elementAt(i);
			btnGroup.add(btn);
			panel.add(btn);
		}
		return panel;
	}

    public static JPanel createButtonGroupPanel(Vector<JButton> btn_vec, boolean vertical) {
		if (!vertical) {
			return createButtonGroupPanel(btn_vec);
		}
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); // vertical flow

		for (int i=0; i<btn_vec.size(); i++) {
			JButton btn = (JButton) btn_vec.elementAt(i);
			panel.add(btn);
		}
		return panel;
    }

    public static String[] delmitedString2StringArray(String delimitedStr, char delim) {
		Vector u = StringUtils.parseData(delimitedStr, delim);
        String[] a = new String[u.size()];
        for (int i=0; i<u.size(); i++) {
			String t = (String) u.elementAt(i);
			a[i] = t;
		}
        return a;
	}

    public static JTable createJTable(String[] columnNames) {
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        return table;
	}

    public static JScrollPane createJTableScrollPane(JTable table, int x_dim, int y_dim) {
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setPreferredSize(new Dimension(x_dim, y_dim));
		scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		return scrollPane;
	}

	public static Object[][] createObjectArray(Vector v, char delim, boolean skipHeading) {
		if (skipHeading) {
			Object removedElement = v.remove(0);
		}
		String firstLn = (String) v.elementAt(0);
		Vector u = StringUtils.parseData(firstLn, delim);
		Object[][] a = new Object[v.size()][u.size()];
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			u = StringUtils.parseData(line, delim);
			for (int j=0; j<u.size(); j++) {
				String t = (String) u.elementAt(j);
				a[i][j] = t;
			}
		}
		return a;
	}

    public static void populateJTable(JTable table, Object[][] data) {
		DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
		int num_rows = data.length;
		int num_cols = data[0].length;
		System.out.println("number of rows: " + num_rows);
		System.out.println("number of cols: " + num_cols);
		for (int i=0; i<num_rows; i++) {
			Object[] objs = new Object[num_cols];
			for (int j=0; j<num_cols; j++) {
				objs[j] = data[i][j];
			}
			tableModel.addRow(objs);
		}
	}

    public static void resetJTable(JTable table) {
		DefaultTableModel model = (DefaultTableModel) table.getModel();
		model.setRowCount(0);
	}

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

	public static JComboBox createNamedGraphComboBox(String tier, boolean monthlyOnly) {
        String[] namedGraphs = generate_NCIT_release_schedule(tier, monthlyOnly);
		JComboBox comboxBox = new JComboBox(namedGraphs);
		return comboxBox;
	}

	public static JComboBox createNCItRootComboBox() {
		String[] options = hh.get_roots();
        JComboBox<String> combobox = new JComboBox<>(options);
        return combobox;
	}

	public static JPanel createGroupPanel(Vector components) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); // vertical flow
        for (int i=0; i<components.size(); i++) {
			Component c = (Component) components.elementAt(i);
			panel.add(c);
		}
		return panel;
	}

	public static void resetComboBox(JComboBox combobox, Vector values) {
		try {
			combobox.removeAllItems();
			DefaultComboBoxModel model = (DefaultComboBoxModel) combobox.getModel();
			for (int i=0; i<values.size(); i++) {
				String value = (String) values.elementAt(i);
				model.addElement(value);
			}
		} catch (Exception ex) {
            ex.printStackTrace();
		}
	}

    public static String EOL = "\n";

    public static void writeToTextPane(JTextPane pane,  String text) {
		boolean bold= false;
		boolean italic = false;
		Color color = Color.BLUE;
		writeToTextPane(pane, bold, italic, color, text);
	}

    public static void writeToTextPane(JTextPane pane, boolean bold, boolean italic, Color color, String text) {
		StyledDocument doc = pane.getStyledDocument();
		SimpleAttributeSet sas = new SimpleAttributeSet();
        StyleConstants.setItalic(sas, italic);
        StyleConstants.setForeground(sas, color);
        StyleConstants.setBold(sas, bold);
		try {
			doc.insertString(doc.getLength(), text, sas);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Tree");
        String root = args[0];
        JScrollPane scrollPane = createHierarchyScrollPane(root);
        frame.add(scrollPane);
        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
