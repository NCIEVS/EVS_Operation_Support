package gov.nih.nci.evs.restapi.appl;
import gov.nih.nci.evs.restapi.util.*;
import gov.nih.nci.evs.restapi.bean.*;
import gov.nih.nci.evs.restapi.config.*;
import java.io.*;
import java.net.URI;
import java.text.*;
import java.util.*;

/*
sty_hier_data
Activity|T052|Behavior|T053
Activity|T052|Daily or Recreational Activity|T056
*/

public class SemanticNetwork {
    static String SEMANTIC_TYPE_EXCEL_FILE = "v3Semantic_Types.xlsx";
	static String NCIT_OWL = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.owlfile; //"ThesaurusInferred_forTS.owl";
	static String HIERARCHY_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.hierfile; //"ThesaurusInferred_forTS.owl";
	static String PROPERTY_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.propertyfile; //"ThesaurusInferred_forTS.owl";
	static String ncit_sty_file = ConfigurationController.reportGenerationDirectory + File.separator + "parent_child_w_prop.txt";
    static String SEMANTIC_TYPE_DATA_FILE = "STY_Model.txt";
    static String sty_hier_data = "sty_hier_data.txt";

//https://www.nlm.nih.gov/research/umls/licensedcontent/umlsarchives04.html
//https://web.archive.org/web/20241127183822/https://lhncbc.nlm.nih.gov/semanticnetwork/SemanticNetworkArchive.html
/*
<tr>
<td>2023AA</td>
<td><a href="/web/20241127183822/https://lhncbc.nlm.nih.gov/semanticnetwork/download/sn_archive/2023AA.tgz"> SN_2023AA</a></td>
*/
	public static void create_ncit_sty_file() {
		File f = new File(ncit_sty_file);
		if (!f.exists()) {
			String datafile = HIERARCHY_FILE;
			String propCodes = "P106";
			String outputfile = DataAppender.run(datafile, propCodes);
			System.out.println(outputfile + " generated.");
		} else {
			System.out.println(ncit_sty_file + " exists.");
		}
	}

	public static void create_SEMANTIC_TYPE_DATA_FILE() {
        String excelfile = SEMANTIC_TYPE_EXCEL_FILE;
        int sheet_num = 0;
        String textfile = ExcelExporter.run(excelfile, sheet_num);
        System.out.println(textfile + " generated.");
	}

	public static void preprocessSTY() {
		create_SEMANTIC_TYPE_DATA_FILE();
		System.out.println("generateSemanticNetworkASCIITree ...");
		generateSemanticNetworkASCIITree();
		create_ncit_sty_file();
	}


    public static void generateDynamicHTMLTree(String parent_child_file, String htmlfile) {
		Vector parent_child_vec = Utils.readFile(parent_child_file);
        TreeItem ti = new ASCIITreeUtils().createTreeItem(parent_child_vec);
        HashMap hmap = new HashMap();
        hmap.put("<Root>", ti);
        String url = null;
        //String url = "https://evsexplore.semantics.cancer.gov/evsexplore/concept/ncit/";
        new SimpleTreeUtils().writeTree2HTML(hmap, url, htmlfile);
    }

	public static void run(String dir) {
		Vector w1 = Utils.readFile(dir + File.separator + "SRDEF");
		System.out.println(w1.size());
		HashMap code2LabelMap = new HashMap();
		HashMap label2CodeMap = new HashMap();
		HashMap label2SCNMap = new HashMap();
		HashMap label2DefMap = new HashMap();
		for (int i=0; i<w1.size(); i++) {
			String line = (String) w1.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			code2LabelMap.put((String) u.elementAt(1), (String) u.elementAt(2));
			label2CodeMap.put((String) u.elementAt(2), (String) u.elementAt(1));
			label2SCNMap.put((String) u.elementAt(2), (String) u.elementAt(3));
			label2DefMap.put((String) u.elementAt(2), (String) u.elementAt(4));
		}

        //Carbohydrate Sequence|isa|Idea or Concept|
		Vector w2 = Utils.readFile(dir + File.separator + "SRSTRE2");
		System.out.println(w2.size());

		Vector w = new Vector();
		for (int i=0; i<w2.size(); i++) {
			String line = (String) w2.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String rel = (String) u.elementAt(1);
			if (rel.compareTo("isa") == 0) {
				String child_label = (String) u.elementAt(0);
				String parent_label = (String) u.elementAt(2);
				w.add(parent_label + "|" + (String) label2CodeMap.get(parent_label) + "|" +
				      child_label + "|" + (String) label2CodeMap.get(child_label));
			}
		}
		Utils.saveToFile("semantic_network_parent_child.txt", w);
		HierarchyHelper hh = new HierarchyHelper(w);
		PrintWriter pw = null;
		String asciitreefile = "sty_tree.txt";
		try {
			pw = new PrintWriter(asciitreefile, "UTF-8");
			hh.printTree(pw);
		} catch (Exception ex) {

		} finally {
			try {
				pw.close();
				System.out.println("Output file " + asciitreefile + " generated.");
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}

		w = new Vector();
		w1 = new Vector();
		w.add("Semantic Type Label\tSemantic Type Label\tSCN\tDefinition");
		Iterator it = label2CodeMap.keySet().iterator();
		while (it.hasNext()) {
			String sty = (String) it.next();
			String line = sty + "\t" + (String) label2CodeMap.get(sty) + "\t" + (String) label2SCNMap.get(sty) + "\t" + (String) label2DefMap.get(sty);
			w1.add(line);
		}
		w1 = new SortUtils().quickSort(w1);
		w.addAll(w1);
		Utils.saveToFile("STY_2023AA.txt", w);
		generateDynamicHTMLTree(asciitreefile, "html_" + asciitreefile);
	}

	public static void getSemanticTypesInTree(String parent_child_file, String root) {
		System.out.println("Step 1 ...");
		HierarchyHelper hh = new HierarchyHelper(Utils.readFile(parent_child_file));
		hh.printTree(root);
		String propertyCodeStr = "P106";
		System.out.println("Step 2 ...");

		String outputfile = ncit_sty_file;
        create_ncit_sty_file();

        Vector v = Utils.readFile(outputfile);
        System.out.println("v: " + v.size());
        HashMap hmap = new HashMap();
        try {
			for (int i=1; i<v.size(); i++) {
				String line = (String) v.elementAt(i);
				//System.out.println(line);
				Vector u = StringUtils.parseData(line, '\t');
				hmap.put((String) u.elementAt(0), (String) u.elementAt(2));
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		String asciitree = root + "_tree.txt";
		System.out.println("Step 3 ...");
		System.out.println("Modifying tree ...");
		//Conceptual Entity (C20181)
		Vector w = new Vector();
        v = Utils.readFile(asciitree);
        System.out.println("v: " + v.size());
        for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			String code = getCode(line);
			String stys = (String) hmap.get(code);
			w.add(line + "\t" + stys);
		}
		Utils.saveToFile("sty_" + asciitree, w);
		System.out.println("sty_" + asciitree + " generated.");
	}

	public static String getCode(String displayName) {
		int n = displayName.lastIndexOf("(");
		String code = displayName.substring(n+1, displayName.length()-1);
		//System.out.println(displayName + " --> " + code);
		return code;
	}

    public static void run(String datafile, String propertyCodeStr, String outputfile) {
		DataAppender.run(datafile, propertyCodeStr, outputfile);
	}

	//Semantic Type Label	Semantic Type Code	SCN
    //Entity	T071	A
 	public static HashMap generateSCN2CodeMap(String styfile) { //sty_terry.txt
		HashMap hmap = new HashMap();
		Vector v = Utils.readFile(styfile);
		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			hmap.put((String) u.elementAt(2), (String) u.elementAt(1));
		}
	    return hmap;
	}

	public static HashMap generateCode2SCNMap(String styfile) { //sty_terry.txt
		HashMap hmap = new HashMap();
		Vector v = Utils.readFile(styfile);
		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			hmap.put((String) u.elementAt(1), (String) u.elementAt(2));
		}
	    return hmap;
	}

	public static Vector generateStyHierarchyData(String styfile) { //sty_terry.txt
		HashMap scn2CodeMap = generateSCN2CodeMap(styfile);
		HashMap code2LabelMap = generateCode2LabelMap(styfile);
		Iterator it = scn2CodeMap.keySet().iterator();
		Vector w = new Vector();
		while (it.hasNext()) {
			String scn = (String) it.next();
			String code = (String) scn2CodeMap.get(scn);
			String label = (String) code2LabelMap.get(code);
			String parent_scn = null;
			String parent_label = null;
			String parent_code = null;
			int n = scn.lastIndexOf("."); //A1.1.3.1.1
			if (n == -1) {
				System.out.println("scn: " + scn);
				if (scn.length() == 2) {
					parent_scn = scn.substring(0, 1);
					parent_code =  (String) scn2CodeMap.get(parent_scn);
					parent_label = (String) code2LabelMap.get(parent_code);
				} else if (scn.length() == 1) {
					parent_label = "Root";
					parent_code = "root";
				}
			} else {
				parent_scn = scn.substring(0, n);
				parent_code = (String) scn2CodeMap.get(parent_scn);
				parent_label = (String) code2LabelMap.get(parent_code);
			}
			w.add(parent_label + "|" + parent_code + "|" + label+ "|" + code);
		}
		return new SortUtils().quickSort(w);
	}

	public static HashMap generateCode2LabelMap(String styfile) { //sty_terry.txt
		HashMap hmap = new HashMap();
		Vector v = Utils.readFile(styfile);
		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			hmap.put((String) u.elementAt(1), (String) u.elementAt(0));
		}
	    return hmap;
	}

	public static HashMap generateLabel2CodeMap(String styfile) { //sty_terry.txt
		HashMap hmap = new HashMap();
		Vector v = Utils.readFile(styfile);
		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			hmap.put((String) u.elementAt(0), (String) u.elementAt(1));
		}
	    return hmap;
	}

	static String styfile = "sty_terry_v2.txt"; // extracted from the first three columns of Terry's spreadsheet (xlsx).

	public static void generateSemanticNetworkASCIITree() {
	    Vector w = generateStyHierarchyData(styfile);
	    Utils.saveToFile("sty_hier_data.txt", w);
	    System.out.println("sty_hier_data.txt generated.");
        HierarchyHelper hh = new HierarchyHelper(Utils.readFile("sty_hier_data.txt"));
        System.out.println("Print tree ...");
        hh.printTree("root");
        Vector v = Utils.readFile("root_tree.txt");
        v.add(0, "Semantic Network (2023AA)");
        String removedElement = (String) v.remove(1);
        Utils.saveToFile("sty_2023aa.txt", v);
	}


	public static String qa(Vector ncit_parent_child_vec, Vector ncit_sty_vec, Vector sty_parent_child_vec) {
		Vector outputVec = new Vector();
		outputVec.add("Parent Label\tParent Code\tChild Label\tChild Code\tChild Definition\tParent STY\tParent STY Definition\tChild STY\tChild STY Definition\tParent STY Ancestor(s)");

		HashMap styMap = new HashMap();
		for (int i=0; i<ncit_sty_vec.size(); i++) {
			String line = (String) ncit_sty_vec.elementAt(i);
			//Code	Label	Semantic Type(s)
			Vector u = StringUtils.parseData(line, '\t');
			styMap.put((String) u.elementAt(0), line);
		}

		HashMap styDefMap = loadSTYDefinitions();
		HashMap ncitDefMap = loadNCIDEFINITIONs();
		HashMap sty_code2LabelMap = generateCode2LabelMap(styfile);

		RetiredConceptUtils retiredConceptUtils = new RetiredConceptUtils(PROPERTY_FILE);
        HashMap label2CodeMap = generateLabel2CodeMap(styfile);
		HashMap ncit_code2StyMap = new HashMap();
		//C85525	1+ Score	Classification
		for (int i=0; i<ncit_sty_vec.size(); i++) {
			String line = (String) ncit_sty_vec.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			ncit_code2StyMap.put((String) u.elementAt(0), (String) u.elementAt(2));
		}
		HierarchyHelper sty_hh = new HierarchyHelper(sty_parent_child_vec);

		HashMap sty_label2CodeMap = generateLabel2CodeMap(SEMANTIC_TYPE_DATA_FILE);
		Utils.dumpHashMap(styfile, sty_label2CodeMap);

		int error_knt = 0;
        Vector w = new Vector();
		for (int i=0; i<ncit_parent_child_vec.size(); i++) {
			String line = (String) ncit_parent_child_vec.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String parent_label = (String) u.elementAt(0);
			String child_label = (String) u.elementAt(2);
			String parent_code = (String) u.elementAt(1);
			String child_code = (String) u.elementAt(3);

			if (!retiredConceptUtils.isRetired(parent_code) && !retiredConceptUtils.isRetired(child_code)) {
				String parent_sty_str = (String) ncit_code2StyMap.get(parent_code);
				String child_sty_str = (String) ncit_code2StyMap.get(child_code);
				Vector child_stys = StringUtils.parseData(child_sty_str, '|');
				Vector parent_stys = StringUtils.parseData(parent_sty_str, '|');

				if (child_stys.size() == 1 && parent_stys.size() == 1) {
					String childSty = (String) child_stys.elementAt(0);
					String parentSty = (String) parent_stys.elementAt(0);
					String child_sty = (String) label2CodeMap.get(childSty);
					String parent_sty = (String) label2CodeMap.get(parentSty);
					Vector anscestors = sty_hh.getAncestorCodes(parent_sty);
					String child_def = (String) ncitDefMap.get(child_code);

					boolean flag = anscestors.removeElement("root");

					if (anscestors.contains(child_sty)) {
						error_knt++;
						//System.out.println(line);
						w.add("(" + error_knt + ") " + line);
						Vector w1 = new Vector();
						w.add("\tChild Definition: " + child_def);
						w.add("\tParent STY data: " + (String) styMap.get(parent_code));
						w.add("\t\tParent STY (code): " + parentSty + " (" + parent_sty + ")");
						w.add("\t\tParent STY Definition: " + (String) styDefMap.get(parent_sty));
						w.add("\tChild STY data: " +(String) styMap.get(child_code));
						w.add("\t\tChild STY (code): " + childSty + " (" + child_sty + ")");
						w.add("\t\tChild STY Definition: " + (String) styDefMap.get(child_sty));
						//w.add("\tAncestors of " + parent_sty + " (according to Semantic Network (version 2033aa):");
						StringBuffer buf = new StringBuffer();
						for (int k=0; k<anscestors.size(); k++) {
							String s_code = (String) anscestors.elementAt(k);
							String s_label = (String) sty_code2LabelMap.get(s_code);
							buf.append(s_label + " (" + s_code + ")").append(";");
						}
						String anscestorStr = buf.toString();
						if (anscestorStr.length() > 0) {
							anscestorStr = anscestorStr.substring(0, anscestorStr.length()-1);
						}

						w.add("\tAncestors of " + parent_sty + " (according to Semantic Network (version 2033aa): " + anscestorStr);
//		outputVec.add("Parent Label\tParent Code\tChild Label\tChild Code\tParent STY\tParent STY Definition\tChild STY\tChild STY Definition\tParent STY Ancestor(s)";
						line = line.replace("|", "\t");
						line = line + "\t" +  child_def + "\t" +  parentSty + " (" + parent_sty + ")" + "\t" + (String) styDefMap.get(parent_sty) + "\t"
						                   +  childSty + " (" + child_sty + ")" + "\t" + (String) styDefMap.get(child_sty)
						                   + "\t" + anscestorStr;
						outputVec.add(line);
					}
				}
			}
		}
		System.out.println("Number of conflicting STYs: " + error_knt);
		Utils.saveToFile("Inconsistent_sty_assignments.txt", w);
		String outputfile = "sty_report.txt";
		Utils.saveToFile(outputfile, outputVec);
		return outputfile;
	}

	public static HashMap loadSTYDefinitions() {
		HashMap hmap = new HashMap();
		Vector v = Utils.readFile(SEMANTIC_TYPE_DATA_FILE);

		System.out.println("loadSTYDefinitions: " + v.size());

		for (int i=1; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			if (line.endsWith("\t")) {
				line = line.substring(0, line.length()-1);
			}
			Vector u = StringUtils.parseData(line, '\t');
			//Utils.dumpVector(line, u);
			hmap.put((String) u.elementAt(1), (String) u.elementAt(u.size()-1));
		}
		Utils.dumpHashMap(SEMANTIC_TYPE_DATA_FILE, hmap);
	    return hmap;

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

	//What do you think of grouping concepts by sty and including the definition of the sty as well as the definition of the concept and the parent term with parent stys?
	public static String generateSTYGroupingTable() {
		Vector output_vec = new Vector();
		Vector outputVec = new Vector();
		output_vec.add("STY\tSTY Label\tConcept Label\tConcept Code\tConcept Definition\tParent Concept Label\tParent Concept Code\tParent Concept Definition\tParent STY Label\tParent STY\tParent STY Definition");
        Vector ncit_parent_child_vec = Utils.readFile(HIERARCHY_FILE);
		HashMap styMap = new HashMap();
		Vector ncit_sty_vec = Utils.readFile(ncit_sty_file);
		for (int i=0; i<ncit_sty_vec.size(); i++) {
			String line = (String) ncit_sty_vec.elementAt(i);
			//Code	Label	Semantic Type(s)
			Vector u = StringUtils.parseData(line, '\t');
			styMap.put((String) u.elementAt(0), line);
		}
		Vector sty_parent_child_vec = Utils.readFile(sty_hier_data);

		HashMap styDefMap = loadSTYDefinitions();
		HashMap ncitDefMap = loadNCIDEFINITIONs();
		HashMap sty_code2LabelMap = generateCode2LabelMap(styfile);

		RetiredConceptUtils retiredConceptUtils = new RetiredConceptUtils(PROPERTY_FILE);

		HashMap ncit_code2StyMap = new HashMap();
		//C85525	1+ Score	Classification
		for (int i=0; i<ncit_sty_vec.size(); i++) {
			String line = (String) ncit_sty_vec.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			ncit_code2StyMap.put((String) u.elementAt(0), (String) u.elementAt(2));
		}
		HierarchyHelper sty_hh = new HierarchyHelper(sty_parent_child_vec);

		HashMap label2CodeMap = generateLabel2CodeMap(SEMANTIC_TYPE_DATA_FILE);

		int error_knt = 0;
        Vector w = new Vector();
		for (int i=0; i<ncit_parent_child_vec.size(); i++) {
			String line = (String) ncit_parent_child_vec.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String parent_label = (String) u.elementAt(0);
			String child_label = (String) u.elementAt(2);
			String parent_code = (String) u.elementAt(1);
			String child_code = (String) u.elementAt(3);

			if (!retiredConceptUtils.isRetired(parent_code) && !retiredConceptUtils.isRetired(child_code)) {
				String parent_sty_str = (String) ncit_code2StyMap.get(parent_code);
				String child_sty_str = (String) ncit_code2StyMap.get(child_code);
				Vector child_stys = StringUtils.parseData(child_sty_str, '|');
				Vector parent_stys = StringUtils.parseData(parent_sty_str, '|');

				if (child_stys.size() == 1 && parent_stys.size() == 1) {
					String childSty = (String) child_stys.elementAt(0);
					String parentSty = (String) parent_stys.elementAt(0);
					String child_sty = (String) label2CodeMap.get(childSty);
					String parent_sty = (String) label2CodeMap.get(parentSty);
					Vector anscestors = sty_hh.getAncestorCodes(parent_sty);
					String parent_def = (String) ncitDefMap.get(parent_code);
					String child_def = (String) ncitDefMap.get(child_code);
					boolean flag = anscestors.removeElement("root");

					if (anscestors.contains(child_sty)) {
						error_knt++;
						w.add("(" + error_knt + ") " + line);
//		outputVec.add("STY\tSTY Label\tSTY Definition\tConcept Label\tConcept Code\tConcept Definition\tParent Concept Label\tParent Concept Code\tParent Concept Definition\tParent STY Label\tParent STY\tParent STY Definition");
						String sty = child_sty;
						String sty_label = childSty;
						String sty_def = (String) styDefMap.get(sty);
						String label = child_label;
						String code = child_code;
						String def = child_def;
						//parent_label
						//parent_code
						//parent_def
						//parentSty
						//parent_str
						String parent_sty_def = (String) styDefMap.get(parent_sty);
						line = sty + "\t" + sty_label
						                  + "\t" + sty_def
						                  + "\t" + sty_label
						                  + "\t" + label
						                  + "\t" + code
						                  + "\t" + def
						                  + "\t" + parent_label
						                  + "\t" + parent_code
						                  + "\t" + parent_def
						                  + "\t" + parentSty
						                  + "\t" + parent_sty
						                  + "\t" + parent_sty_def;
						outputVec.add(line);
					}
				}
			}
		}
		System.out.println("Number of conflicting STYs: " + error_knt);
		outputVec = new SortUtils().quickSort(outputVec);
		output_vec.addAll(outputVec);
		Utils.saveToFile("sty_report_v2.txt", output_vec);

		HashSet sty_hset = new HashSet();
		for (int k=0; k<outputVec.size(); k++) {
			String t = (String) outputVec.elementAt(k);
			Vector u = StringUtils.parseData(t, '\t');
			String sty = (String) u.elementAt(0);
			if (!sty_hset.contains(sty)) {
				sty_hset.add(sty);
			}
		}
		System.out.println("Number of distinct STYs: " + sty_hset.size());
		return "sty_report_v2.txt";
	}

	public static HashMap createStyLabel2CodeMap() {
		HashMap styLabel2CodeMap = new HashMap();
		Vector sty_hier_data = Utils.readFile("sty_hier_data.txt");
		for (int i=0; i<sty_hier_data.size(); i++) {
			String line = (String) sty_hier_data.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			styLabel2CodeMap.put((String) u.elementAt(0), (String) u.elementAt(1));
			styLabel2CodeMap.put((String) u.elementAt(2), (String) u.elementAt(3));
		}
		return styLabel2CodeMap;
	}

	public static HashMap createCode2STYMap() {
//C37923	P106	Conceptual Entity
		Vector v = Utils.readFile("P106.txt");
		char delim = '\t';
		int keyCol = 0;
		int valueCol = 2;
		boolean skipFirstLine = false;
        return Utils.createMultiValuedHashMap(v, delim, keyCol, valueCol, skipFirstLine);
	}

	public static HashMap createToolTipHashMap() {
		Vector sty_hier_data = Utils.readFile("sty_hier_data.txt");
		HierarchyHelper sty_hh = new HierarchyHelper(sty_hier_data);
		HashMap styLabel2CodeMap = createStyLabel2CodeMap();
		HashMap code2STYMap = createCode2STYMap();
		HashMap toolTipMap = new HashMap();
		Vector sty_roots = sty_hh.getRoots();
		Utils.dumpVector("roots", sty_roots);
		int count = 0;

		Iterator it = code2STYMap.keySet().iterator();
		while (it.hasNext()) {
			String code = (String) it.next();
			Vector w = (Vector) code2STYMap.get(code);
			if (w != null && w.size() == 1) { // focus on concepts with exactly one semantic type
				count++;
				String sty_label = (String) w.elementAt(0);
				String sty = (String) styLabel2CodeMap.get(sty_label);
				String s = "STY: " + sty_label + " (" + sty + ")";
				boolean traverseDown = false;
				Vector sty_parents = sty_hh.getAncestorCodes(sty);
				StringBuffer buf = new StringBuffer();
				for (int j=0; j<sty_parents.size(); j++) {
					String sty_parent = (String) sty_parents.elementAt(j);
					if (sty_parent.compareTo(sty) != 0) {
						buf.append(sty_hh.getLabel(sty_parent) + " (" + sty_parent + ")").append(";");
					}
				}
				String t = buf.toString();
				if (t.length() > 0) {
					t = t.substring(0, t.length()-1);
					toolTipMap.put(code, s + "<br></br>" + "STY Ancestors: " + t);
				}
			}
		}
		return toolTipMap;
	}


    public static String toTooltip(String key, String value) {
		StringBuffer buf = new StringBuffer();
		buf.append("<div class=\"tooltip\">").append(key);
		buf.append("  <span class=\"tooltiptext\">").append(value);
		buf.append("</div>");
		return buf.toString();
	}


    public static void segmentation(String filename, int num_segments) {
		int number_of_lines = 0;
		Vector v = Utils.readFile(filename);
		System.out.println("filename: " + v.size());
		System.out.println("num_segments: " + num_segments);
		int file_size = v.size() / num_segments;
		System.out.println("file_size: " + file_size);
		String header = (String) v.elementAt(0);
		int n = filename.lastIndexOf(".");
		Vector w = new Vector();
        w.add("STY\tSTY Label\tSTY Definition\tConcept Label\tConcept Code\tConcept Definition\tParent Concept Label\tParent Concept Code\tParent Concept Definition\tParent STY Label\tParent STY\tParent STY Definition");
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
                w.add("STY\tSTY Label\tSTY Definition\tConcept Label\tConcept Code\tConcept Definition\tParent Concept Label\tParent Concept Code\tParent Concept Definition\tParent STY Label\tParent STY\tParent STY Definition");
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
		number_of_lines++; //header
		System.out.println("v: " + v.size());
		System.out.println("number_of_lines: " + number_of_lines);
	}

	public static String generateSTYTable() {
		Vector output_vec = new Vector();
		Vector outputVec = new Vector();
output_vec.add("STY\tSTY Label\tSTY Definition\tConcept Label\tConcept Code\tConcept Definition\tParent Concept Label\tParent Concept Code\tParent Concept Definition\tParent STY Label\tParent STY\tParent STY Definition");
        Vector ncit_parent_child_vec = Utils.readFile(HIERARCHY_FILE);
		HashMap styMap = new HashMap();
		Vector ncit_sty_vec = Utils.readFile(ncit_sty_file);
		for (int i=0; i<ncit_sty_vec.size(); i++) {
			String line = (String) ncit_sty_vec.elementAt(i);
			//Code	Label	Semantic Type(s)
			Vector u = StringUtils.parseData(line, '\t');
			styMap.put((String) u.elementAt(0), line);
		}
		Vector sty_parent_child_vec = Utils.readFile(sty_hier_data);

		HashMap styDefMap = loadSTYDefinitions();
		HashMap ncitDefMap = loadNCIDEFINITIONs();
		HashMap sty_code2LabelMap = generateCode2LabelMap(styfile);

		RetiredConceptUtils retiredConceptUtils = new RetiredConceptUtils(PROPERTY_FILE);

		HashMap ncit_code2StyMap = new HashMap();
		//C85525	1+ Score	Classification
		for (int i=0; i<ncit_sty_vec.size(); i++) {
			String line = (String) ncit_sty_vec.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			ncit_code2StyMap.put((String) u.elementAt(0), (String) u.elementAt(2));
		}
		HierarchyHelper sty_hh = new HierarchyHelper(sty_parent_child_vec);

		HashMap label2CodeMap = generateLabel2CodeMap(SEMANTIC_TYPE_DATA_FILE);

		int error_knt = 0;
        Vector w = new Vector();
		for (int i=0; i<ncit_parent_child_vec.size(); i++) {
			String line = (String) ncit_parent_child_vec.elementAt(i);
			Vector u = StringUtils.parseData(line, '|');
			String parent_label = (String) u.elementAt(0);
			String child_label = (String) u.elementAt(2);
			String parent_code = (String) u.elementAt(1);
			String child_code = (String) u.elementAt(3);

			if (!retiredConceptUtils.isRetired(parent_code) && !retiredConceptUtils.isRetired(child_code)) {
				String parent_sty_str = (String) ncit_code2StyMap.get(parent_code);
				String child_sty_str = (String) ncit_code2StyMap.get(child_code);
				Vector child_stys = StringUtils.parseData(child_sty_str, '|');
				Vector parent_stys = StringUtils.parseData(parent_sty_str, '|');
				if (child_stys.size() == 1 && parent_stys.size() == 1) {
//STY	STY Label	STY Definition	Concept Label	Concept Code	Concept Definition	Parent Concept Label	Parent Concept Code	Parent Concept Definition	Parent STY Label	Parent STY	Parent STY Definition
					String childSty = (String) child_stys.elementAt(0);
					String parentSty = (String) parent_stys.elementAt(0);
					String child_sty = (String) label2CodeMap.get(childSty);
					String parent_sty = (String) label2CodeMap.get(parentSty);
					Vector anscestors = sty_hh.getAncestorCodes(parent_sty);
					String parent_def = (String) ncitDefMap.get(parent_code);
					String child_def = (String) ncitDefMap.get(child_code);
					boolean flag = anscestors.removeElement("root");

					String sty = child_sty;
					String STY_label = childSty;
					String STY_Definition = (String) styDefMap.get(sty);
					String concept_label = child_label;
					String concept_code = child_code;
					String concept_def = child_def;
					String parent_concept_label = parent_label;
					String parent_concept_code = parent_code;
					String parent_concept_def = parent_def;
					//String parent_sty = parent_sty;
					String parent_STY_label = parentSty;
					String paent_STY_Definition = (String) styDefMap.get(parent_sty);

						line = sty + "\t" + child_sty
						                  + "\t" + STY_label
						                  + "\t" + STY_Definition
						                  + "\t" + concept_label
						                  + "\t" + concept_code
						                  + "\t" + concept_def
						                  + "\t" + parent_concept_label
						                  + "\t" + parent_concept_code
						                  + "\t" + parent_concept_def
						                  + "\t" + parent_sty
						                  + "\t" + parent_STY_label
						                  + "\t" + paent_STY_Definition;

						outputVec.add(line);

				}
			}
		}
		outputVec = new SortUtils().quickSort(outputVec);
		output_vec.addAll(outputVec);
		Utils.saveToFile("sty_report_v3.txt", output_vec);

		HashSet sty_hset = new HashSet();
		for (int k=0; k<outputVec.size(); k++) {
			String t = (String) outputVec.elementAt(k);
			Vector u = StringUtils.parseData(t, '\t');
			String sty = (String) u.elementAt(0);
			if (!sty_hset.contains(sty)) {
				sty_hset.add(sty);
			}
		}
		System.out.println("Number of distinct STYs: " + sty_hset.size());
		return "sty_report_v3.txt";
	}

	public static void main(String[] args) {
		String ncit_parent_child = HIERARCHY_FILE;
		String sty_hier_data = "sty_hier_data.txt";
		String ncit_sty_file = "propCodes_parent_child.txt";
		qa(Utils.readFile(ncit_parent_child), Utils.readFile(ncit_sty_file), Utils.readFile(sty_hier_data));
		generateSTYGroupingTable();
	}

}