package gov.nih.nci.evs.restapi.util;
import gov.nih.nci.evs.restapi.config.*;
import gov.nih.nci.evs.restapi.bean.*;

import java.io.*;
import java.net.URI;
import java.text.*;
import java.util.*;
import org.apache.commons.lang.StringEscapeUtils;

/**
 * <!-- LICENSE_TEXT_START -->
 * Copyright 2008-2017 NGIS. This software was developed in conjunction
 * with the National Cancer Institute, and so to the extent government
 * employees are co-authors, any rights in such works shall be subject
 * to Title 17 of the United States Code, section 105.
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *   1. Redistributions of source code must retain the above copyright
 *      notice, this list of conditions and the disclaimer of Article 3,
 *      below. Redistributions in binary form must reproduce the above
 *      copyright notice, this list of conditions and the following
 *      disclaimer in the documentation and/or other materials provided
 *      with the distribution.
 *   2. The end-user documentation included with the redistribution,
 *      if any, must include the following acknowledgment:
 *      "This product includes software developed by NGIS and the National
 *      Cancer Institute."   If no such end-user documentation is to be
 *      included, this acknowledgment shall appear in the software itself,
 *      wherever such third-party acknowledgments normally appear.
 *   3. The names "The National Cancer Institute", "NCI" and "NGIS" must
 *      not be used to endorse or promote products derived from this software.
 *   4. This license does not authorize the incorporation of this software
 *      into any third party proprietary programs. This license does not
 *      authorize the recipient to use any trademarks owned by either NCI
 *      or NGIS
 *   5. THIS SOFTWARE IS PROVIDED "AS IS," AND ANY EXPRESSED OR IMPLIED
 *      WARRANTIES, (INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES
 *      OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE) ARE
 *      DISCLAIMED. IN NO EVENT SHALL THE NATIONAL CANCER INSTITUTE,
 *      NGIS, OR THEIR AFFILIATES BE LIABLE FOR ANY DIRECT, INDIRECT,
 *      INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING,
 *      BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 *      LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 *      CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT
 *      LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN
 *      ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 *      POSSIBILITY OF SUCH DAMAGE.
 * <!-- LICENSE_TEXT_END -->
 */

/**
 * @author EVS Team
 * @version 1.0
 *
 * Modification history:
 *     Initial implementation kim.ong@ngc.com
 *
 */


public class TooltipUtils {
	static String NCIT_OWL = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.owlfile; //"ThesaurusInferred_forTS.owl";
	static String PARENT_CHILD_FILE = ConfigurationController.reportGenerationDirectory + File.separator + ConfigurationController.hierfile; // "parent_child.txt";

    public static void main1(String[] args) {
		HierarchyHelper hh = new HierarchyHelper(Utils.readFile(PARENT_CHILD_FILE));
    	String code = "C12345";
    	Vector sups = null;
    	try {
    		sups = hh.getAncestorCodes(code);
		} catch (Exception ex) {
			/*
			System.out.println("Instantiating HierarchyHelperV2 ...");
			HierarchyHelperV2 hh2 = new HierarchyHelperV2(Utils.readFile(PARENT_CHILD_FILE));
    	    sups = hh2.getAncestorCodes(code);
    	    */
    	    ex.printStackTrace();
		}
		Utils.dumpVector(code, sups);
	}

////			<li data-jstree='{ "opened" : false }'>Access (<a href="https://evsexplore.semantics.cancer.gov/evsexplore/concept/ncit/C25396">C25396</a>)


	public static Vector getToolTipStyle() {
		Vector w = new Vector();
		w.add("<style>");
		w.add(".scroll-container {");
		w.add("    height: 100px;");
		w.add("    overflow: auto;");
		w.add("    position: relative;");
		w.add("}");
		w.add("ul");
		w.add("{");
		w.add("    list-style-type: none;");
		w.add("}");
		w.add(".tooltip {");
		w.add("  position: relative;");
		w.add("  display: inline-block;");
		w.add("  border-bottom: 1px dotted black;");
		w.add("  cursor: pointer;");
		w.add("}");
		w.add("");
		w.add(".tooltiptext {");
		w.add("  visibility: hidden;");
		w.add("  width: 200px;");
		w.add("  background-color: black;");
		w.add("  color: #fff;");
		w.add("  border-radius: 6px;");
		w.add("  padding: 5px 0;");
		w.add("  position: absolute;");
		w.add("  z-index: 1;");
		w.add("}");
		w.add("");
		w.add(".tooltip:hover .tooltiptext {");
		w.add("  visibility: visible;");
		w.add("}");
		w.add("table {");
		w.add("    border-collapse: collapse;");
		w.add("}");
		w.add("table, td, th {");
		w.add("    border: 1px solid black;");
		w.add("}");
		w.add(" li {list-style-type: none;}");
		w.add("</style>");
		return w;
	}

    public static Vector findNodes(Vector v, HashSet codes, HashMap toolTipHashMap) {
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			if (line.indexOf("</head>") != -1) {
				w.addAll(getToolTipStyle());
				w.add(line);
			}
			if (line.indexOf("data-jstree") != -1 && line.endsWith("</a>)")) {
				int n = line.lastIndexOf("</a>");
				String t = line.substring(0, n);
				n = t.lastIndexOf(">");
				String code = t.substring(n+1, t.length());
				if (codes.contains(code)) {
					String value = (String) toolTipHashMap.get(code);
					if (toolTipHashMap != null) {
						String toolTip = toTooltip("(*)", value);
						line = line.replace(code + "</a>)",  code + "</a>) " + toolTip);
					} else {
						line = line.replace(code + "</a>)",  code + "</a>) (*)");
					}
					w.add(line);
				} else {
					w.add(line);
				}
			} else {
				w.add(line);
			}
		}
		return w;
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

    public static String run(String inputfile, String codeFile) {
		Vector v = Utils.readFile(inputfile);
		Vector w = Utils.readFile(codeFile);
		System.out.println("Inputfile: " + inputfile);
		System.out.println("Code file: " + codeFile);
		HashSet hset = Utils.vector2HashSet(w);

		System.out.println("Codes: " + hset.size());
		HashMap toolTipHashMap = createToolTipHashMap();
		w = findNodes(v, hset, toolTipHashMap);
		int n = inputfile.lastIndexOf(".");
		String outputfile = inputfile.replace(".", "_v2.");
		Utils.saveToFile(outputfile, w);
		System.out.println(outputfile + " generated.");
		return outputfile;
	}

    public static void main(String[] args) {
		String inputfile = args[0];
		String codeFile = args[1];
		run(inputfile, codeFile);
	}

}