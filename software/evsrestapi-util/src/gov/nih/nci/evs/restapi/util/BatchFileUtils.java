package gov.nih.nci.evs.restapi.util;

import java.io.*;
import java.net.*;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CoderResult;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.*;
import java.util.*;


public class BatchFileUtils {

	public static Vector findCommandLineParameters(String javafile) {
		Vector w = new Vector();
		Vector v = Utils.readFile(javafile);
		boolean istarts = false;
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			if (line.indexOf("public static void main(String[] args)") != -1) {
				istarts = true;
			}
			if (istarts) {
				//		String observedDir = args[0];
				if (line.indexOf("= args[") != -1) {
					Vector u1 = StringUtils.parseData(line, '=');
					String t = (String) u1.elementAt(0);
					t = t.trim();
					u1 = StringUtils.parseData(t, ' ');
					t = (String) u1.elementAt(u1.size()-1);
					t = t.trim();
					w.add(t);
				}
				if (line.startsWith("    }")) {
					istarts = false;
				}
			}
		}
		return w;
	}

    public static Vector run(String batchfile, String javafile) {
		Vector parameters = findCommandLineParameters(javafile);
		//Utils.dumpVector(javafile, parameters);
		Vector w = new Vector();
		Vector v = Utils.readFile(batchfile);
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			line = line.trim();
			if (line.startsWith("set ")) {
				w.add(line);
			} else if (line.startsWith("java ")) {
				File f = new File(javafile);
				String filename = f.getName();
				int n = filename.lastIndexOf(".");
				String className = filename.substring(0, n);
				n = line.lastIndexOf("%");
				String javaLine = (String) line.substring(0, n);
				javaLine = javaLine + " " + className;

				for (int k=0; k<parameters.size(); k++) {
					String parameter = (String) parameters.elementAt(k);
					javaLine = javaLine + " <" + parameter + ">";
				}
				w.add(javaLine);
			}
		}
		return w;
	}

    public static void main(String[] args) {
		String batchfile = args[0];
		String javafile = args[1];
		Vector w = run(batchfile, javafile);
		Utils.dumpVector("batch file", w);
    }
}
