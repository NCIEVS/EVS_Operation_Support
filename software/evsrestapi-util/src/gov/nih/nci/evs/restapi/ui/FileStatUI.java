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
import java.nio.file.Files;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.*;
import java.text.*;
import java.util.*;

import java.io.IOException;
import java.nio.file.attribute.*;
import java.nio.file.*;
import java.util.Comparator;
import java.util.stream.Stream;
import java.util.stream.*;
import java.nio.file.attribute.*;

import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;



import java.nio.file.attribute.BasicFileAttributes;


public class FileStatUI {

	static String EOL = "\n";
	static String METADATA_FILE = "table_data_1.txt";

	public static Vector search(File root){
		Vector w0 = new Vector();
		w0.add("File Path|Size|Creation Time|Last Modified|Is Directory|Is Regular File");
		try{
			if(root.isDirectory()){
				w0.addAll(traverse(root));
			} else {
                Vector w = searchSingleFile(root);
				if (w.size() > 0) {
					w0.addAll(w);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return w0;
	}

	private static Vector traverse(File currentRoot) {
		Vector w0 = new Vector();
		File[] fileList = currentRoot.listFiles();
		int len=fileList.length;
		while(len > 0){
			len--;
			if(fileList[len].isDirectory()){
				w0.addAll(traverse(fileList[len]));
			}
			else{
				//String name=fileList[len].getName();
				Vector w = searchSingleFile(fileList[len]);
				if (w.size() > 0) {
					w0.addAll(w);
				}
			}
		}
		return w0;
	}

    public static Vector searchSingleFile(File currentFile) {
		String filename = currentFile.getPath();
		String line = findMetaData(filename);
		Vector w = new Vector();
		w.add(line);
		return w;
    }

    public static String findMetaData(String filename) {
        try {
            Path path = Paths.get(filename);
			BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
			System.out.println("Creation Time: " + attrs.creationTime());

            //BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
            System.out.println("Name: " + new File(filename).getPath());
            System.out.println("Size: " + attrs.size() + " bytes");
            FileTime creationTime = attrs.creationTime();//new SimpleDateFormat("dd/MM/yyyy HH:mm:ss")
                    //.format(attrs.creationTime());
			String creation_time = creationTime.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss"));


            System.out.println(creationTime);
            FileTime lastModified = attrs.lastModifiedTime();// new SimpleDateFormat("dd/MM/yyyy HH:mm:ss")
                    //.format(attrs.lastModifiedTime());
			String last_modified = lastModified.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss"));


            System.out.println(lastModified);
            boolean isDirectory = attrs.isDirectory();
            boolean isRegularFile = attrs.isRegularFile();
            String line = new File(filename).getPath() + "|" + attrs.size() + "|" + creation_time + "|" + last_modified + "|" + isDirectory + "|" + isRegularFile;
            System.out.println(line);
            return line;

        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("FileStat UI");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 200);
        frame.setLayout(new FlowLayout());
        JPanel panel = new JPanel();
        GridBagLayout layout = new GridBagLayout();
        panel.setLayout(layout);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;

//JLabel$Root Directory|JTextField|JButton$Browse
        JLabel label1 = new JLabel("Root Directory");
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

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label1, gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(tf1, gbc);
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn1, gbc);

//JLabel$Files|JTable|JButton$Save
        JLabel label_2 = new JLabel("Files");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_2, gbc);

        //JScrollPane scrollpan_1 = SwingComponents.createTableScrollPane("table_data_1.txt", true);
        boolean heading = true;
        //JScrollPane scrollpan_1 = SwingComponents.createTableScrollPane(METADATA_FILE, true);

		String[] columnNames = JTableMaker.getColumnNames(METADATA_FILE, heading);
		String[][] data = JTableMaker.loadTableData(METADATA_FILE, heading);
		JTable table_a = new JTable(data, columnNames);
		JScrollPane scrollpan_1 = new JScrollPane(table_a);
		scrollpan_1.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(scrollpan_1, gbc);

        JButton btn_a = new JButton("Metadata");
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_a, gbc);

        JButton btn_2 = new JButton("View");
        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(btn_2, gbc);
//JLabel$Status|JLabel$
        JLabel label_3 = new JLabel("Status");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_3, gbc);
        JLabel label_4 = new JLabel("");
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(3, 3, 3, 3);
        panel.add(label_4, gbc);

        btn_a.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("Metadata")) {
					try {
                        Vector w = search(new File(tf1.getText()));
                        Utils.saveToFile(METADATA_FILE, w);
                        label_4.setText("File generated as " + METADATA_FILE);
					} catch (Exception ex) {

					}
				}
			}
        });

        btn_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String s = e.getActionCommand();
				if (s.equals("View")) {
					try {
						int selectedRow = table_a.getSelectedRow(); // Get selected row index
						Vector w= Utils.readFile(METADATA_FILE);
						String line = (String) w.elementAt(selectedRow+1);
						Vector u = StringUtils.parseData(line, '|');
						String filename = (String) u.elementAt(0);
						ApplicationLauncher.launch(filename);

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
