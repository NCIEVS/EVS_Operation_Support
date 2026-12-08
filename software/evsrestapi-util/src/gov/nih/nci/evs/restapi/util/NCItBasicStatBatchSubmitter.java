package gov.nih.nci.evs.restapi.util;
import gov.nih.nci.evs.restapi.appl.*;
import gov.nih.nci.evs.restapi.ui.*;
import gov.nih.nci.evs.restapi.config.*;

import org.apache.commons.math3.util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.text.*;

public class NCItBasicStatBatchSubmitter {
    String owlfile = null;

    static HashMap filenameMap = null;
    String RETIRED_FILE = "P310.txt";
    HashSet RETIRED_CONCEPTS = null;
    String LABEL_FILE = "labels.txt";

    static {
		filenameMap = new HashMap();
		filenameMap.put("Concept File", "labels.txt");
		filenameMap.put("Axiom File", "axiom_ThesaurusInferred_forTS.txt");
		filenameMap.put("Hierarchy File", "parent_child.txt");
		filenameMap.put("Restriction File", "roles.txt");
		filenameMap.put("Association File", "associations.txt");
		filenameMap.put("Property File", "properties.txt");
	}


	public NCItBasicStatBatchSubmitter(String owlfile) {
		this.owlfile = owlfile;
		initialize();
	}

	public void initialize() {
		NCItUtils.generateReports(owlfile);
        createConceptStatusFile();
		RETIRED_CONCEPTS = new HashSet();
		Vector v = Utils.readFile(RETIRED_FILE);
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String status = (String) u.elementAt(2);
			if (status.compareTo("Retired_Concept") == 0) {
				RETIRED_CONCEPTS.add((String) u.elementAt(0));
			}
		}
		//System.out.println("Number of retired concepts: " + RETIRED_CONCEPTS.size());
		createLabelFile();
		File f = new File("labels.txt");
		if (!f.exists()) {
			createLabelFile();
		}
	}

	public static String DEFAULT_DATA_FILE = "datafile.txt";

	public static void createDefaultDataFile(String datafile) {
		//System.out.println("datafile: " + datafile);
		Vector w = new Vector();
		w.add("Label|Type|Match Pattern|Exclude Retired?");
		w.add("Concept Count|Concept||true");
		w.add("Hierarchical Relationship Count|Hierarchy||true");
		w.add("DEFINITION Count|Property|P97|true");
		w.add("ALT-DEFINITION Count|Property|P325|true");
		w.add("Restriction Count|Restriction||true");
		w.add("Association Count|Association||true");
		Utils.saveToFile(datafile, w);
	}

    public void createConceptStatusFile() {
		Vector v = Utils.readFile("properties.txt");
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			if (line.indexOf("|P310|") != -1) {
				w.add(line);
			}
		}
		Utils.saveToFile(RETIRED_FILE, w);
	}

    public void createLabelFile() {
		Vector v = Utils.readFile("parent_child.txt");
		HashSet hset = new HashSet();
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String parentLabel = (String) u.elementAt(0);
			String parentCode = (String) u.elementAt(1);
			String childLabel = (String) u.elementAt(2);
			String childCode = (String) u.elementAt(3);
			String t = parentLabel + "|" + parentCode;
			if (!hset.contains(t)) {
				hset.add(t);
				w.add(t);
			}
			t = childLabel + "|" + childCode;
			if (!hset.contains(t)) {
				hset.add(t);
				w.add(t);
			}
		}
		w = new SortUtils().quickSort(w);
		Utils.saveToFile(LABEL_FILE, w);
		//System.out.println("Number of concepts: " + w.size());
	}

	public Vector match(String selected, String pattern, boolean excludeRetired) {
		String filename = (String) filenameMap.get(selected);
		Vector w = new Vector();
		if (pattern.isEmpty()) {
			Vector v = Utils.readFile(filename);
			if (!excludeRetired) {
				return v;
			} else {
				int count = 0;
				for (int i=0; i<v.size(); i++) {
					String line = (String) v.elementAt(i);
					if (!containsRetiredCode(line)) {
						w.add(line);
						count++;
					}
				}
				return w;//count;
			}
		} else {
			//System.out.println("Reading " + filename);
			Vector v = Utils.readFile(filename);
			//System.out.println("v " + v.size());
			return match(v, pattern, excludeRetired);
		}
	}

	public boolean containsRetiredCode(String line) {
		Vector u = StringUtils.parseData(line, '|');
		for (int i=0; i<u.size(); i++) {
			String t = (String) u.elementAt(i);
			boolean bool = StringUtils.isNCItCode(t);
			if (bool && RETIRED_CONCEPTS.contains(t)) {
				return true;
			}
		}
		return false;
	}

	public Vector match(Vector v, String pattern, boolean excludeRetired) {
		if (pattern.compareTo("") == 0) return v;
		Vector w = new Vector();
		Vector u0 = StringUtils.parseData(pattern, '|');
		Vector u1 = new Vector();
		if (u0.size() > 0) {
			for (int i=0; i<u0.size(); i++) {
				String t = (String) u0.elementAt(i);
				if (t.compareTo("*") != 0) {
					u1.add(t);
				}
			}
		}
		if (u1.size() == 0) {
			return v;//.size();
		}
		int count = 0;
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			if (excludeRetired && containsRetiredCode(line)) {
				//System.out.println("SKIP");
			} else {
				Vector u2 = StringUtils.parseData(line, '|');
				boolean bool = true;
				for (int j=0; j<u1.size(); j++) {
					String t = (String) u1.elementAt(j);
					if (!u2.contains(t)) {
						bool = false;
						break;
					}
				}
				if (bool) {
					// rare exception C171325|P90|P97
					if (line.contains("|P90|P97") && pattern.compareTo("P97") == 0) {
						//skip
					} else {
						count++;
						w.add(line);
					}
				}
			}
		}
		return w;
	}


	public void run() {
		File f = new File(DEFAULT_DATA_FILE);
		if (!f.exists()) {
			createDefaultDataFile(DEFAULT_DATA_FILE);
		}
		Vector v = Utils.readFile(DEFAULT_DATA_FILE);
		Vector w = new Vector();
		String firstLn = (String) v.elementAt(0);
		w.add(firstLn.replace("|", "\t") + "\tCount");
		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String label = (String) u.elementAt(0);
			String type = (String) u.elementAt(1);
			String pattern = (String) u.elementAt(2);
			String excludeStr = (String) u.elementAt(3);
			boolean excludeRetired = true;
			if (excludeStr.compareTo("true") != 0) {
				excludeRetired = false;
			}
			String countStr = "";
			try {
				//System.out.println("Matching " + type + " File...");
				Vector w1 = match(type + " File", pattern, excludeRetired);
				countStr = "" + w1.size();
		    } catch (Exception ex) {
				ex.printStackTrace();
			}
			line = line.replace("|", "\t");
			w.add(line + "\t" + countStr);
		}


		String outputfile = "ncit_basc_stat_v0.txt";
		Utils.saveToFile(outputfile, w);
		System.out.println(outputfile + " generated.");
		w = postProcessing(w);
		outputfile =  "ncit_basc_stat.txt";
		Utils.saveToFile(outputfile, w);
		System.out.println(outputfile + " generated.");
		Utils.dumpVector(outputfile, w);
	}

    public static String[] REQUIRED_COUNTS = new String[] {"Concept Count", "DEFINITION Count", "Restriction Count"};
	public static boolean isRequired(String value) {
		return Arrays.asList(REQUIRED_COUNTS).contains(value);
	}

	public static String vector2Delimited(Vector v, char delim) {
		StringBuffer buf = new StringBuffer();
		for (int i=0; i<v.size(); i++) {
			String value = (String) v.elementAt(i);
			buf.append(value);
			if (i < v.size()-1) {
				buf.append(delim);
			}
		}
		return buf.toString();
	}

    public static int rounding(int num, int batch) { // 10, 100, 1000, etc
		int batchSize = 5 * batch;
		int m = num + batchSize;
		int m1 = (int) ((float) m / (float) (2 * batchSize));// + 0.5);
		int m2 = m1 * (2 * batchSize);
		return m2;
	}

    public static String removeColumn(String line, int column) {
		Vector u = StringUtils.parseData(line, '\t');
		String removedElement = (String) u.remove(column);
		String t = vector2Delimited(u, '\t');
		return t;
	}

    public static Vector removeColumn(Vector v, int column) {
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			w.add(removeColumn(line, column));
		}
		return w;
	}

	public static Vector addRounding(Vector v) {
		String firstLine = (String) v.elementAt(0);
		Vector w = new Vector();
		w.add(firstLine + "\t" + "Rounded");
		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			String label = (String) u.elementAt(0);
			if (isRequired(label)) {
				String value = (String) u.elementAt(u.size()-1);
				int count = Integer.parseInt(value);
				int batch = 100;
				if (label.compareTo("Concept Count") == 0) {
					batch = 1000;
				}
				int rounded = rounding(count, batch);
				w.add(line + "\t" + rounded);
			} else {
				w.add(line);
			}
		}
		return w;
	}

	public static Vector postProcessing(Vector v) {
		v = addRounding(v);
		v = removeColumn(v, 0);
		return v;
	}

	public static void testRounding() {
		int num = 208397;
		int batch = 1000;

		int rounded = rounding(num, batch);
		System.out.println(num + " --> " + rounded);

		num = 204597;
		batch = 1000;

		rounded = rounding(num, batch);
		System.out.println(num + " --> " + rounded);

		num = 175025;
		batch = 100;

		rounded = rounding(num, batch);
		System.out.println(num + " --> " + rounded);

        num = 735183;
		rounded = rounding(num, batch);
		System.out.println(num + " --> " + rounded);
	}


	public static void main(String[] args) {
		String owlfile = args[0];
		new NCItBasicStatBatchSubmitter(owlfile).run();
	}
}

