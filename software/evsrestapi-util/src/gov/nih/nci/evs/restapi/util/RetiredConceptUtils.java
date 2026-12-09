package gov.nih.nci.evs.restapi.util;
import gov.nih.nci.evs.restapi.appl.*;
import gov.nih.nci.evs.restapi.config.*;

import java.io.*;
import java.util.*;

public class RetiredConceptUtils {
	String propertyfile = null;
	String RETIRED_FILE = "P310.txt";
	HashSet RETIRED_CONCEPTS = null;
	String LABEL_FILE = "labels.txt";

	public RetiredConceptUtils(String propertyfile) {
		this.propertyfile = propertyfile;
		initialize();
	}

	public void initialize() {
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
		System.out.println("Number of retired concepts: " + RETIRED_CONCEPTS.size());
	}

    public void createConceptStatusFile() {
		Vector v = Utils.readFile(propertyfile);
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			if (line.indexOf("|P310|") != -1) {
				w.add(line);
			}
		}
		Utils.saveToFile(RETIRED_FILE, w);
	}

	public boolean isRetired(String code) {
		return RETIRED_CONCEPTS.contains(code);
	}
}


