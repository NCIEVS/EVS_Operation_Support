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

public class SPARQLApplLauncher {
	static String EOL = "\n";
	private final static String newline = "\n";

	public static HashMap createCode2ValuesMap(String inputfile, String req) {
		Vector v = Utils.readFile(inputfile);
		HashMap hmap = new HashMap();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
            Vector u2 = StringUtils.parseData(req, '|');
            boolean include = true;
            for (int j=0; j<u2.size(); j++) {
				String t = (String) u2.elementAt(j);
				if (!u.contains(t)) {
					include = false;
					break;
				}
			}
			if (include) {
				String code = (String) u.elementAt(0);
				Vector w = new Vector();
				if (hmap.containsKey(code)) {
					w = (Vector) hmap.get(code);
				}
				String value = (String) u.elementAt(2);
				if (!w.contains(value)) {
					w.add(value);
				}
				hmap.put(code, w);
			}
	    }
	    return hmap;
	}

    public static HashMap createTerm2CodesMap(Vector v) {
		boolean caseSensitive = false;
		HashMap hmap = new HashMap();
        for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String prop_code = (String) u.elementAt(1);
			if (prop_code.compareTo("P90") == 0) {
				String term = (String) u.elementAt(2);
				term = HTMLDecoder.decode(term);
				String term_lc = term.toLowerCase();
				if (!caseSensitive) {
					term = term_lc;
				}
				Vector w = new Vector();
				if (hmap.containsKey(term)) {
					w = (Vector) hmap.get(term_lc);
				}
				String code = (String) u.elementAt(0);
				if (!w.contains(code)) {
					w.add(code);
				}
				hmap.put(term_lc, w);
			}
		}
		return hmap;
	}

    public static HashMap createTerm2CodesMap(String filename) {
		Vector v = Utils.readFile(filename);
		return createTerm2CodesMap(v);
	}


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
        JFrame frame = new JFrame("SPARQL Application Launcher");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());

        JLabel statusLabel = new JLabel("Status:");
        JLabel status = new JLabel("");

        JLabel label1 = new JLabel("Service URL");

		Vector serviceUrl_vec = ConfigurationController.serviceUrl_vec;
		Utils.dumpVector("serviceUrl_vec", serviceUrl_vec);

		String[] serviceUrls = new String[serviceUrl_vec.size()];
        for (int i=0; i<serviceUrl_vec.size(); i++) {
			String url = (String) serviceUrl_vec.elementAt(i);
			serviceUrls[i] = url;
		}

		JComboBox urlList = new JComboBox(serviceUrls);
		urlList.setSelectedIndex(4);
		urlList.addActionListener(new ActionListener() {
		  public void actionPerformed(ActionEvent e) {
              String serviceUrl = (String) urlList.getSelectedItem();
		  }
		});

        JLabel label2 = new JLabel("Named Graph");
		JTextField namedGraphTF = new JTextField();
		namedGraphTF.setPreferredSize(new Dimension(600, 30));
		namedGraphTF.setText(ConfigurationController.namedGraph);

        JLabel label3 = new JLabel("User Name");
		JTextField usernameTF = new JTextField();
		usernameTF.setPreferredSize(new Dimension(600, 30));

        JLabel label4 = new JLabel("Password");
		JPasswordField passwordTF = new JPasswordField(10);
		passwordTF.setPreferredSize(new Dimension(600, 30));

        JLabel label1a = new JLabel("Src Directory");
        JTextField tf1 = new JTextField();
        tf1.setPreferredSize(new Dimension(600, 30));
        JButton btn1 = new JButton("Browse");
        btn1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Browse")) {
					JFileChooser fileChooser = new JFileChooser();
					fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
					fileChooser.setDialogTitle("Select File");
					try {
						File defaultDirectory = new File(System.getProperty("user.dir"));
						fileChooser.setCurrentDirectory(defaultDirectory);
					} catch (Exception ex) {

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

        JLabel label_appl = new JLabel("Source Filename");
        JComboBox applicationCombobox = SwingComponents.createJComboBox();

		JButton findApplBtn = new JButton("Find");
        findApplBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				Vector src_files = null;
				if (s.equals("Find")) {
				    String filepath = tf1.getText();
				    filepath = filepath.replace("\\", "//");
				    src_files = new FileFinder().find(new File(filepath), "password");
				}
				System.out.println("src_files: " + src_files.size());
				src_files = new SortUtils().quickSort(src_files);
				Vector src_file_names = new Vector();
				for (int i=0; i<src_files.size(); i++) {
					String src_file = (String) src_files.elementAt(i);
					File f = new File(src_file);
					src_file_names.add(f.getName());
				}
				SwingComponents.populateJComboBox(applicationCombobox, "Add", src_file_names);
			}
        });

        JButton viewBtn = new JButton("View");
        viewBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				Vector src_files = null;
				if (s.equals("View")) {
				    String filename = (String) applicationCombobox.getSelectedItem();
				    String filepath = tf1.getText();
				    filepath = filepath.replace("\\", "//");
				    filepath = filepath + File.separator + filename;
				    ApplicationLauncher.launch(filepath);
				}
			}
        });



		Vector<JButton> btn_vec = new Vector();
		btn_vec.add(findApplBtn);
		btn_vec.add(viewBtn);
		//btn_vec.add(launch_appl_btn);
		JPanel btnPanel = SwingComponents.createButtonGroupPanel(btn_vec, true);

        JLabel label2a = new JLabel("Batch File");
		JTextField tf_2a = new JTextField();
		tf_2a.setPreferredSize(new Dimension(600, 30));
		tf_2a.setText("");
		JButton browse_batchfile = new JButton("Browse");
        browse_batchfile.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Browse")) {
					JFileChooser fileChooser = new JFileChooser();
					fileChooser.setDialogTitle("Select Batch File");

					File defaultDirectory = new File(System.getProperty("user.dir"));
					fileChooser.setCurrentDirectory(defaultDirectory);

					int userSelection = fileChooser.showOpenDialog(null);
					if (userSelection == JFileChooser.APPROVE_OPTION) {
						File fileToOpen = fileChooser.getSelectedFile();
						tf_2a.setText(fileToOpen.getAbsolutePath());
					}
				}
			}
        });


		JButton launch_appl_btn = new JButton("Execute");
        launch_appl_btn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				Vector src_files = null;
				if (s.equals("Execute")) {
					try {
						//Runtime.getRuntime().exec("cmd /c " + System.getProperty("user.dir") + File.separator + "runDebug");


						//Runtime.getRuntime().exec(System.getProperty("user.dir") + File.separator + "run1.bat");

                        Runtime.getRuntime().exec(tf_2a.getText());

					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
			}
        });

        JLabel label2b = new JLabel("Command Line Parameters");
		JTextField tf_2b = new JTextField();
		tf_2b.setPreferredSize(new Dimension(600, 30));
		tf_2b.setText("");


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
        panel.add(namedGraphTF, gbc);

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

        ////////////////Src Directory//////////////////

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(label1a, gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf1, gbc);

        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn1, gbc);

////////////////Applications//////////////////////////

        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(label_appl, gbc);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(applicationCombobox, gbc);

        //findBtn
        gbc.gridx = 2;
        gbc.gridy = 5;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btnPanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label2a, gbc);

        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_2a, gbc);

        gbc.gridx = 2;
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(browse_batchfile, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label2b, gbc);

        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf_2b, gbc);

        gbc.gridx = 2;
        gbc.gridy = 7;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(launch_appl_btn, gbc);

        /////////////////////////////////////////////////////////////////////
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(statusLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 8;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(status, gbc);

        /////////////////////////////////////////////////////////////////////
        frame.add(panel);
        // Make the frame visible
        frame.setVisible(true);
    }
}

