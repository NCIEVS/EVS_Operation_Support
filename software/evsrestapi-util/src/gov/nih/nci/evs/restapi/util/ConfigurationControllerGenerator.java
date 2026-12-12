package gov.nih.nci.evs.restapi.util;
import java.io.*;
import java.text.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class ConfigurationControllerGenerator {

	public static Vector changeDelimiter(String inputfile, char from, char to) {
		File f = new File(inputfile);
		if (!f.exists()) {
			System.out.println("ERROR: Input file " + inputfile + " does not exist.");
			return null;
		}
		Vector v = Utils.readFile(inputfile);
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			line = line.trim();
			if (line.length() > 0) {
				line = line.replace("" + from, "" + to);
				w.add(line);
			}
		}
		return w;
	}

	public static Vector getKeys() {
		Vector w = new Vector();
		Vector v = changeDelimiter("resources/Test.properties", '=', '\t');
		Vector keys = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			String key = (String) u.elementAt(0);
			w.add(key);
		}
		return w;
	}

	public static void run(PrintWriter out, String className) {
		out.println("import gov.nih.nci.evs.restapi.config.*;");
		out.println("import gov.nih.nci.evs.restapi.util.*;");
		out.println("");
		out.println("import java.io.File;");
		out.println("import java.io.FileInputStream;");
		out.println("import java.util.Iterator;");
		out.println("import java.util.Properties;");
		out.println("import java.util.Vector;");
		out.println("import javax.xml.parsers.DocumentBuilder;");
		out.println("import javax.xml.parsers.DocumentBuilderFactory;");
		out.println("import org.w3c.dom.Document;");
		out.println("import org.w3c.dom.Element;");
		out.println("import org.w3c.dom.NodeList;");
		out.println("");
		out.println("/**");
		out.println(" * <!-- LICENSE_TEXT_START -->");
		out.println(" * Copyright 2022 Guidehouse. This software was developed in conjunction");
		out.println(" * with the National Cancer Institute, and so to the extent government");
		out.println(" * employees are co-authors, any rights in such works shall be subject");
		out.println(" * to Title 17 of the United States Code, section 105.");
		out.println(" * Redistribution and use in source and binary forms, with or without");
		out.println(" * modification, are permitted provided that the following conditions");
		out.println(" * are met:");
		out.println(" *   1. Redistributions of source code must retain the above copyright");
		out.println(" *      notice, this list of conditions and the disclaimer of Article 3,");
		out.println(" *      below. Redistributions in binary form must reproduce the above");
		out.println(" *      copyright notice, this list of conditions and the following");
		out.println(" *      disclaimer in the documentation and/or other materials provided");
		out.println(" *      with the distribution.");
		out.println(" *   2. The end-user documentation included with the redistribution,");
		out.println(" *      if any, must include the following acknowledgment:");
		out.println(" *      \"This product includes software developed by Guidehouse and the National");
		out.println(" *      Cancer Institute.\"   If no such end-user documentation is to be");
		out.println(" *      included, this acknowledgment shall appear in the software itself,");
		out.println(" *      wherever such third-party acknowledgments normally appear.");
		out.println(" *   3. The names \"The National Cancer Institute\", \"NCI\" and \"Guidehouse\" must");
		out.println(" *      not be used to endorse or promote products derived from this software.");
		out.println(" *   4. This license does not authorize the incorporation of this software");
		out.println(" *      into any third party proprietary programs. This license does not");
		out.println(" *      authorize the recipient to use any trademarks owned by either NCI");
		out.println(" *      or GUIDEHOUSE");
		out.println(" *   5. THIS SOFTWARE IS PROVIDED \"AS IS,\" AND ANY EXPRESSED OR IMPLIED");
		out.println(" *      WARRANTIES, (INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES");
		out.println(" *      OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE) ARE");
		out.println(" *      DISCLAIMED. IN NO EVENT SHALL THE NATIONAL CANCER INSTITUTE,");
		out.println(" *      GUIDEHOUSE, OR THEIR AFFILIATES BE LIABLE FOR ANY DIRECT, INDIRECT,");
		out.println(" *      INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING,");
		out.println(" *      BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;");
		out.println(" *      LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER");
		out.println(" *      CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT");
		out.println(" *      LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN");
		out.println(" *      ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE");
		out.println(" *      POSSIBILITY OF SUCH DAMAGE.");
		out.println(" * <!-- LICENSE_TEXT_END -->");
		out.println(" */");
		out.println("");
		out.println("/**");
		out.println(" * @author EVS Team");
		out.println(" * @version 1.0");
		out.println(" *");
		out.println(" * Modification history:");
		out.println(" *     Initial implementation kim.ong@nih.gov");
		out.println(" *");
		out.println(" */");
		out.println("");
		out.println("public class " + className + " {");
		out.println("	/** The sys prop. */");
		out.println("	private static Properties sysProp = System.getProperties();");
		out.println("");
		out.println("	/** The dom. */");
		out.println("	private static Document dom;");
		out.println("");
		out.println("	/** The properties. */");
		out.println("	private static Properties properties = loadProperties();");
		out.println("");
		out.println("	/** The Constants. */");

		Vector v = changeDelimiter("resources/Test.properties", '=', '\t');
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			String key = (String) u.elementAt(0);
			out.println("	public final static String " + key + " = properties.getProperty(\"" + key + "\");");
		}

		out.println("	/**");
		out.println("	 * To be implemented by each descendant testcase.");
		out.println("	 *");
		out.println("	 * @return String");
		out.println("	 */");
		out.println("	protected String getTestID(){");
		out.println("		return \"Test Case\";");
		out.println("	}");
		out.println("");
		out.println("");
		out.println("	/**");
		out.println("	 * Load properties.");
		out.println("	 *");
		out.println("	 * @return the properties");
		out.println("	 */");
		out.println("	private static Properties loadProperties() {");
		out.println("		try{");
		out.println("			Properties lproperties = new Properties();");
		out.println("			String propertyFile = \"resources/Test.properties\";");
		out.println("			File file = new File(propertyFile);");
		out.println("			if (!file.exists()) {");
		out.println("				System.out.println(\"WARNING: property file \" + propertyFile + \" does not exists.\");");
		out.println("			} else {");
		out.println("				FileInputStream fis = new FileInputStream(file);");
		out.println("				lproperties.load(fis);");
		out.println("			}");
		out.println("			return lproperties;");
		out.println("		} catch (Exception e){");
		out.println("			System.out.println(\"Error reading properties file\");");
		out.println("			e.printStackTrace();");
		out.println("			return null;");
		out.println("		}");
		out.println("	}");
		out.println("");
		out.println("	/**");
		out.println("	 * Parses the xml file.");
		out.println("	 *");
		out.println("	 * @param filename the filename");
		out.println("	 */");
		out.println("	private static void parseXMLFile(String filename)");
		out.println("	{");
		out.println("		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();");
		out.println("		try{");
		out.println("			DocumentBuilder db = dbf.newDocumentBuilder();");
		out.println("			dom=db.parse(filename);");
		out.println("		}");
		out.println("		catch (Exception e){");
		out.println("			e.printStackTrace();");
		out.println("		}");
		out.println("	}");
		out.println("");
		out.println("	public static void updateResourceFile(String key, String value) {");
		out.println("		try{");
		out.println("			String propertyFile = \"resources/Test.properties\";");
		out.println("			File file = new File(propertyFile);");
		out.println("			if (!file.exists()) {");
		out.println("				System.out.println(\"WARNING: property file \" + propertyFile + \" does not exists.\");");
		out.println("			} else {");
		out.println("				Vector v = Utils.readFile(propertyFile);");
		out.println("				Vector w = new Vector();");
		out.println("				for (int i=0; i<v.size(); i++) {");
		out.println("					String line = (String) v.elementAt(i);");
		out.println("					Vector u = StringUtils.parseData(line, '=');");
		out.println("					String t1 = (String) u.elementAt(0);");
		out.println("					if (t1.compareTo(key) == 0) {");
		out.println("						w.add(key + \"=\" + value);");
		out.println("					} else {");
		out.println("						w.add(line);");
		out.println("					}");
		out.println("				}");
		out.println("				Utils.saveToFile(propertyFile, w);");
		out.println("				System.out.println(\"Updated property file \" + propertyFile + \".\");");
		out.println("			}");
		out.println("		} catch (Exception ex) {");
		out.println("			ex.printStackTrace();");
		out.println("		}");
		out.println("	}");
		out.println("");
		out.println("}");
		out.println("");
		out.println("");
	}

	public static void main(String[] args) {
		String className = "MyConfigurationController";
		PrintWriter pw = null;
		try {
			String javafile = className + ".java";
			pw = new PrintWriter(javafile, "UTF-8");
			run(pw, className);
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally{
			try {
				pw.close();
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
	}
}