package gov.nih.nci.evs.restapi.appl;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.ui.*;
import gov.nih.nci.evs.restapi.bean.*;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.config.*;
import java.io.*;
import java.net.URI;
import java.text.*;
import java.util.*;

public class ExcelHierarchyFormatter {
	static String INDENT = "\t";
	static String HEADER = "code" + INDENT + "Semantic_Type" + INDENT + "STY Definition" + INDENT + "Concept Definition" + INDENT + "Tree Nodes";

	static String PROPERTY_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.propertyfile; //"ThesaurusInferred_forTS.owl";
   	static String HIERARCHY_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.hierfile; //"ThesaurusInferred_forTS.owl";
    static HierarchyHelper hh = null;
    static String SEMANTIC_TYPE_DATA_FILE = "STY_Model.txt";
    static String STY_HIER_DATA_FILE = "sty_hier_data.txt";

//Manufactured Object ( Code - C97325 )
    static HashSet visitedNodes = new HashSet();

    static HashMap ncitDefMap = null;
    static HashMap styDefMap = null;
    static HashMap ptMap = null;
    static HashMap code2STYMap = null;
    static HashMap styLabel2CodeMap = null;

    static {
		hh = new HierarchyHelper(Utils.readFile(HIERARCHY_FILE));
		ncitDefMap = loadNCIDEFINITIONs();
		styDefMap = loadSTYDefinitions();
		ptMap = PropertyAnalyzer.createNCIPTHashMap();
		code2STYMap = createCode2STYMap();
		styLabel2CodeMap = createStyLabel2CodeMap();
	}

    public static void segmentation(String filename, int file_size) {
		int number_of_lines = 0;
		Vector v = Utils.readFile(filename);
		System.out.println("filename: " + v.size());
		int num_segments = v.size() / file_size + 1;
		System.out.println("num_segments: " + num_segments);
		//int file_size = v.size() / num_segments;
		System.out.println("file_size: " + file_size);
		String header = (String) v.elementAt(0);
		int n = filename.lastIndexOf(".");
		Vector w = new Vector();
        w.add(header);
		int count = 0;
		int lcv = 1;
		int segment = 1;
		while (lcv < v.size()) {
			String line = (String) v.elementAt(lcv);
			count++;
			if (count == file_size) {
				String outputfile = filename.substring(0, n) + "_" + segment + ".txt";
				Utils.saveToFile(outputfile, w);
				System.out.println("File saved as " + outputfile + ": " + w.size());
				number_of_lines = number_of_lines + w.size() - 1;
				segment++;
				count = 0;
		        w = new Vector();
                w.add(header);
			}
			w.add(line);
			lcv++;
		}
		if (w.size() > 0) {
			String outputfile = filename.substring(0, n) + "_" + segment + ".txt";
			Utils.saveToFile(outputfile, w);
			System.out.println("File saved as " + outputfile + ": " + w.size());
			number_of_lines = number_of_lines + w.size() - 1;
		}
		number_of_lines++;
		System.out.println("v: " + v.size());
		System.out.println("number_of_lines: " + number_of_lines);
	}

	public static HashMap createStyLabel2CodeMap() {
		Vector w1 = Utils.readFile(STY_HIER_DATA_FILE);
		/*
		HashMap code2LabelMap = new HashMap();
		HashMap label2CodeMap = new HashMap();
		HashMap label2SCNMap = new HashMap();
		HashMap label2DefMap = new HashMap();
		*/
		HashMap hmap = new HashMap();
		for (int i=0; i<w1.size(); i++) {
			String line = (String) w1.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			//code2LabelMap.put((String) u.elementAt(1), (String) u.elementAt(2));
			hmap.put((String) u.elementAt(0), (String) u.elementAt(1));
			hmap.put((String) u.elementAt(2), (String) u.elementAt(3));
			//label2SCNMap.put((String) u.elementAt(2), (String) u.elementAt(3));
			//label2DefMap.put((String) u.elementAt(2), (String) u.elementAt(4));
		}
		return hmap;
	}

	public static HashMap loadSTYDefinitions() {
		HashMap hmap = new HashMap();
		Vector v = Utils.readFile(SEMANTIC_TYPE_DATA_FILE);
		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			if (line.endsWith("\t")) {
				line = line.substring(0, line.length()-1);
			}
			Vector u = StringUtils.parseData(line, '\t');
			hmap.put((String) u.elementAt(1), (String) u.elementAt(u.size()-1));
		}
		//Utils.dumpHashMap(SEMANTIC_TYPE_DATA_FILE, hmap);
	    return hmap;
	}

	public static HashMap createCode2STYMap() {
		Vector v = Utils.readFile("P106.txt");
		char delim = '\t';
		int keyCol = 0;
		int valueCol = 2;
		boolean skipFirstLine = false;
        return Utils.createMultiValuedHashMap(v, delim, keyCol, valueCol, skipFirstLine);
	}

    public static HashMap loadNCIDEFINITIONs() {
		Vector v = Utils.readFile(PROPERTY_FILE);
		HashMap hmap = new HashMap();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			if (line.indexOf("|P97|") != -1) {
				Vector u = StringUtils.parseData(line, '|');
				hmap.put((String) u.elementAt(0), (String) u.elementAt(2));
			}
		}
		return hmap;
	}

	public static String getNcitDef(String code) {
		return (String) ncitDefMap.get(code);
	}

	public static String getPT(String code) {
		Vector v = (Vector) ptMap.get(code);
		if (v == null || v.size() == 0) {
			return null;
		}
		return (String) v.elementAt(0);
	}

	public static Vector getSTYs(String code) {
		Vector v = (Vector) code2STYMap.get(code);
		if (v == null || v.size() == 0) {
			return null;
		}
		return v;//DelimitedDataExtractor.vector2DelimitedString(v, ';');
	}

	public static String getStyDef(String sty) {
		if (!styDefMap.containsKey(sty)) {
			System.out.println("ERROR: getStyDef not found for " + sty);
			return null;
		}
		return (String) styDefMap.get(sty);
	}

	public static Vector prefixData(Vector w) {
		Vector v = new Vector();
        v.add((String) w.elementAt(0));
        for (int i=1; i<w.size(); i++) {
			String line = (String) w.elementAt(i);
			String label = null;
			String code = null;
			//System.out.println(line);
			Vector u = StringUtils.parseData(line, '\t');
			for (int j=0; j<u.size(); j++) {
				String t = (String) u.elementAt(j);
				if (t.length() > 0) {
					label = Utils.getName(t);
					code = Utils.getCode(t);
					String pt = getPT(code);
					if (pt != null) {
						line = line.replace(label, pt);
					} else {
						System.out.println("WARNING: NCI PT for " + code + " does not exists.");
					}
				}
			}
			Vector stys = getSTYs(code);
			String styLabel = (String) stys.elementAt(0);
			String sty = (String) styLabel2CodeMap.get(styLabel);
			String styDef = getStyDef(sty);
			String ncitDef = getNcitDef(code);
			String prefix = code + INDENT + styLabel + INDENT + styDef + INDENT + ncitDef + INDENT;
			v.add(prefix + line);
		}
		return v;
	}

    public static Vector reviewMultipleSTYNodes(Vector v) {
		Vector w = new Vector();
		int knt = 0;
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String parent_code = (String) u.elementAt(1);
			String child_code = (String) u.elementAt(3);
			Vector v1 = (Vector) code2STYMap.get(parent_code);
			Vector v2 = (Vector) code2STYMap.get(child_code);
			if (v1 != null && v1.size() == 1 && v2 != null && v2.size() == 1) {
				//w.add(line);
			} else {
				knt++;
				w.add("\n(" + knt + ") " + line);
				if (v1 == null) {
					System.out.println("\tNo STYs - parent_code " + parent_code);
					w.add("\tNo STYs - parent_code " + parent_code);
				} else if (v1.size() > 1) {
					System.out.println("\tMultiple STYs - parent_code " + parent_code);
					w.add("\tMultiple STYs - parent_code " + parent_code);
				} else if (v2 == null) {
					System.out.println("\tNo STYs - child_code " + child_code);
					w.add("\tNo STYs - child_code " + child_code);
				} else if (v2.size() > 1) {
					System.out.println("\tMultiple STYs - child_code " + child_code);
					w.add("\tMultiple STYs - child_code " + child_code);
				}
			}
		}
		return w;
	}

    public static HashSet findSingleSTYNodes(String root, Vector v) {
		Vector w = new Vector();
		int knt = 0;
		HashSet hset = new HashSet();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String parent_code = (String) u.elementAt(1);
			String child_code = (String) u.elementAt(3);
			Vector v1 = (Vector) code2STYMap.get(parent_code);
			Vector v2 = (Vector) code2STYMap.get(child_code);
			if (v1 != null && v1.size() == 1 && v2 != null && v2.size() == 1) {
				hset.add(parent_code);
				hset.add(child_code);
			} else {
				knt++;
				w.add("\n(" + knt + ") " + line);
				if (v1 == null) {
					System.out.println("\tNo STYs - parent_code " + parent_code);
					w.add("\tNo STYs - parent_code " + parent_code);
				} else if (v1.size() > 1) {
					System.out.println("\tMultiple STYs - parent_code " + parent_code);
					w.add("\tMultiple STYs - parent_code " + parent_code);
				} else if (v2 == null) {
					System.out.println("\tNo STYs - child_code " + child_code);
					w.add("\tNo STYs - child_code " + child_code);
				} else if (v2.size() > 1) {
					System.out.println("\tMultiple STYs - child_code " + child_code);
					w.add("\tMultiple STYs - child_code " + child_code);
				}
			}
		}
		Utils.saveToFile(root + "_STY_tree_data_warning.txt", w);
		return hset;
	}

//    public static Vector getEmbeddedHierarchyData(Vector hierdata, String root, HashSet nodeSet) {
	public static void run(String root) {
		//String root = "C97325";
		HierarchyHelper hh = new HierarchyHelper(Utils.readFile(HIERARCHY_FILE));
		Vector w = hh.get_transitive_closure_v4(root);
		Utils.saveToFile(root + "_STY_tree_data.txt", w);
		Vector w2 = reviewMultipleSTYNodes(w);

		HashSet nodeSet = findSingleSTYNodes(root, w);
		w =  HierarchyHelper.getEmbeddedHierarchyData(w, root, nodeSet);

     	w = HierarchyHelper.createTree(w, HEADER, INDENT);
    	Utils.saveToFile(root + "_STY_tree_data_v2.txt", w);
    	w = prefixData(w);
		String treefile = root + ".txt";
        Utils.saveToFile(treefile, w);
        if (w.size() >= 64000) {
			segmentation(treefile, 60000);
		}
	}

	public static void main(String[] args) {
		String rootStr = args[0];// = "C97325";
		Vector roots = StringUtils.parseData(rootStr, '|');
		for (int i=0; i<roots.size(); i++) {
			String root = (String) roots.elementAt(i);
			run(root);
		}
	}
}

/*
Finding (C3367)
Conceptual Entity (C20181)
Diagnostic or Prognostic Factor (C20047)
Manufactured Object (C97325)
Property or Attribute (C20189)

C3367|C20181|C20047|C97325|C20189
*/