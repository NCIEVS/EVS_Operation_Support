package gov.nih.nci.evs.restapi.util;

import java.io.*;
import java.util.*;

public class PropertyQualifier {
    private static String[] QUALIFIER_DATA = null;
    private static String[] PROPERTY_LIST = null;

    public static HashMap property2QualifierMap = null;
    static {
		QUALIFIER_DATA = new String[] {
			"ALT_DEFINITION	P325	attribution	P381",
			"ALT_DEFINITION	P325	Definition Source	P378",
			"DEFINITION	P97	attribution	P381",
			"DEFINITION	P97	Definition Source	P378",
			"DEFINITION	P97	Definition_Review_Date	P380",
			"DEFINITION	P97	Definition_Reviewer_Name	P379",
			"FULL_SYN	P90	Source Code	P385",
			"FULL_SYN	P90	Subsource Name	P386",
			"FULL_SYN	P90	Term Source	P384",
			"FULL_SYN	P90	Term Type	P383",
			"GO_Annotation	P211	go-evi	P389",
			"GO_Annotation	P211	go-id	P387",
			"GO_Annotation	P211	go-source	P390",
			"GO_Annotation	P211	source-date	P391",
			"Maps_To	P375	Relationship_to_Target	P393",
			"Maps_To	P375	Target_Code	P395",
			"Maps_To	P375	Target_Term_Type	P394",
			"Maps_To	P375	Target_Terminology_Version	P397",
			"Maps_To	P375	Target_Terminology	P396"};

		property2QualifierMap = new HashMap();
		for (int i=0; i<QUALIFIER_DATA.length; i++) {
			String line = QUALIFIER_DATA[i];
			Vector u = StringUtils.parseData(line, '\t');
			String prop = (String) u.elementAt(0);
			String prop_code = (String) u.elementAt(1);
			String qual = (String) u.elementAt(2);
			String qual_code = (String) u.elementAt(3);
			String key = prop + " (" + prop_code + ")";
			String value = qual + " (" + qual_code + ")";
			Vector w = new Vector();
			if (property2QualifierMap.containsKey(key)) {
				w = (Vector) property2QualifierMap.get(key);
			}
			if (!w.contains(value)) {
				w.add(value);
			}
			property2QualifierMap.put(key, w);
		}
		int num_properties = property2QualifierMap.keySet().size();
		PROPERTY_LIST = new String[num_properties];
		Vector keys = new Vector();
		Iterator it = property2QualifierMap.keySet().iterator();
		int i = 0;
		while (it.hasNext()) {
			String key = (String) it.next();
			keys.add(key);
		}
		keys = new SortUtils().quickSort(keys);
        for (int k=0; k<keys.size(); k++) {
			String key = (String) keys.elementAt(k);
			PROPERTY_LIST[k] = key;
		}
	}

	public static String[] get_PROPERTY_LIST() {
		return PROPERTY_LIST;
	}

	public static String[] get_QUALIFIER_LIST(String propDisplayName) {
		Vector v = (Vector) property2QualifierMap.get(propDisplayName);
		String[] a = new String[v.size()];
		for (int i=0; i<v.size(); i++) {
			a[i] = (String) v.elementAt(i);
		}
		return a;
	}

	public static Vector get_QUALIFIERs(String propDisplayName) {
		Vector v = (Vector) property2QualifierMap.get(propDisplayName);
		v = new SortUtils().quickSort(v);
		return v;
	}

	public PropertyQualifier() {

	}

	public static void main(String[] args) {

	}
}
