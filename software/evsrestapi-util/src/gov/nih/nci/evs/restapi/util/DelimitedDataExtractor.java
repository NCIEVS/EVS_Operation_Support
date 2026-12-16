package gov.nih.nci.evs.restapi.util;
import java.io.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.text.DecimalFormat;
import java.util.*;

/**
 * <!-- LICENSE_TEXT_START -->
 * Copyright 2022 Guidehouse. This software was developed in conjunction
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
 *      "This product includes software developed by Guidehouse and the National
 *      Cancer Institute."   If no such end-user documentation is to be
 *      included, this acknowledgment shall appear in the software itself,
 *      wherever such third-party acknowledgments normally appear.
 *   3. The names "The National Cancer Institute", "NCI" and "Guidehouse" must
 *      not be used to endorse or promote products derived from this software.
 *   4. This license does not authorize the incorporation of this software
 *      into any third party proprietary programs. This license does not
 *      authorize the recipient to use any trademarks owned by either NCI
 *      or GUIDEHOUSE
 *   5. THIS SOFTWARE IS PROVIDED "AS IS," AND ANY EXPRESSED OR IMPLIED
 *      WARRANTIES, (INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES
 *      OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE) ARE
 *      DISCLAIMED. IN NO EVENT SHALL THE NATIONAL CANCER INSTITUTE,
 *      GUIDEHOUSE, OR THEIR AFFILIATES BE LIABLE FOR ANY DIRECT, INDIRECT,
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
 *     Initial implementation kim.ong@nih.gov
 *
 */
public class DelimitedDataExtractor {

	public static int findCodeColumnNumberInFile(String filename, char delim) {
		Vector v = Utils.readFile(filename);
		String firstLn = (String) v.elementAt(0);
		return findCodeColumnNumber(firstLn, delim);
	}

	public static int findCodeColumnNumber(String line, char delim) {
		Vector u = StringUtils.parseData(line, delim);
		for (int i=0; i<u.size(); i++) {
			String t = (String) u.elementAt(i);
			if (t.compareToIgnoreCase("Code") == 0 || t.compareToIgnoreCase("NCIt Code") == 0) {
				return i;
			}
		}
		return -1;
	}

	public static char findDelimiterInFile(String filename) {
		Vector v = Utils.readFile(filename);
		String firstLn = (String) v.elementAt(0);
		return findDelimiter(firstLn);
	}

	public static char findDelimiter(String line) {
		if (line.indexOf("|") != -1) return '\t';
		return '|';
	}

	public static String vector2DelimitedString(Vector v, char delim) {
		StringBuffer buf = new StringBuffer();
        for (int i=0; i<v.size(); i++) {
			String t = (String) v.elementAt(i);
			buf.append(t + delim);
		}
		String t = buf.toString();
		t = t.substring(0, t.length()-1);
		return t;
	}

	public static String toTabDelimited(String line) {
		line = line.replace("|", "\t");
		return line;
	}

	public static Vector getHashMapValues(HashMap hmap) {
		Vector v = new Vector();
		Iterator it = hmap.keySet().iterator();
		while (it.hasNext()) {
			String key = (String) it.next();
			Vector values = (Vector) hmap.get(key);
			for (int i=0; i<values.size(); i++) {
				String value = (String) values.elementAt(i);
				v.add(key + "|" + value);
			}
		}
		return v;
	}


	public static Vector extractByMatchingFieldValue(Vector w, int key, String value, String delim_columns, char delim) {
		Vector<Integer> columns = DelimitedDataExtractor.delimitedInt2integers(delim_columns, '|');
		Vector v = new Vector();
		for (int i=0; i<w.size(); i++) {
			String line = (String) w.elementAt(i);
			Vector u = StringUtils.parseData(line, delim);
			String t = (String) u.elementAt(key);
            if (t.compareTo(value) == 0) {
				StringBuffer buf = new StringBuffer();
				for (int k=0; k<u.size(); k++) {
					Integer column_obj = Integer.valueOf(k);
					if (columns.contains(column_obj)) {
						String t2 = (String) u.elementAt(k);
					    buf.append(t2).append(delim);
					}
				}
				String s = buf.toString();
				s = s.substring(0, s.length()-1);
				v.add(s);
			}
		}
		return v;
	}


	public static Vector<Integer> delimitedInt2integers(String delim_columns, char delim) {
		Vector w = StringUtils.parseData(delim_columns, delim);
		Vector columns = new Vector();
		for (int i=0; i<w.size(); i++) {
			String line = (String) w.elementAt(i);
			columns.add(Integer.valueOf(Integer.parseInt(line)));
		}
		return columns;
	}

	public static Vector extract(String filename, String delim_columns, char delim) {
		return extract(filename, delimitedInt2integers(delim_columns, delim), delim);
	}

	public static Vector extract(String filename, Vector<Integer> columns, char delim) {
		Vector data_vec = Utils.readFile(filename);
		return extract(data_vec, columns, delim);
	}

	public static Vector extract(Vector data_vec, String delim_columns, char delim) {
		return extract(data_vec, delimitedInt2integers(delim_columns, '|'), delim);
	}

	public static Vector extract(Vector w, Vector<Integer> columns, char delim) {
		Vector v = new Vector();

		int lcv = 1;
		int increment = 1000;
		int knt = -1;
		int total = w.size();

		for (int i=0; i<w.size(); i++) {
			if (lcv == increment) {
				knt++;
				int k1 = knt*increment;
				System.out.println("" + k1 + " out of " + total + " completed.");
				lcv = 0;
			}
			lcv++;

			String line = (String) w.elementAt(i);
			Vector u = StringUtils.parseData(line, delim);
			StringBuffer buf = new StringBuffer();
			for (int k=0; k<columns.size(); k++) {
				Integer column_obj = (Integer) columns.elementAt(k);
				int column_int = Integer.parseInt(column_obj.toString());
				String t = (String) u.elementAt(column_int);
				buf.append(t).append(delim);
			}
			String s = buf.toString();
			s = s.substring(0, s.length()-1);
			v.add(s);
		}
		System.out.println("" + total + " out of " + total + " completed.");
		return v;
	}

	public static HashMap createHashMap(String filename, int keyCol, int valueCol, char delim) {
		Vector data_vec = Utils.readFile(filename);
		return createHashMap(data_vec, keyCol, valueCol, delim);
	}

	public static HashMap createHashMap(Vector data_vec, int keyCol, int valueCol, char delim) {
		HashMap hmap = new HashMap();
		for (int i=0; i<data_vec.size(); i++) {
			String line = (String) data_vec.elementAt(i);
			Vector u = StringUtils.parseData(line, delim);
			String key = (String) u.elementAt(keyCol);
			String value = (String) u.elementAt(valueCol);
			hmap.put(key, value);
		}
		return hmap;
	}

	public static HashMap createHashMap(Vector data_vec, String delim_column_key, String delim_column_value, char delim) {
		Vector<Integer> key_cols = delimitedInt2integers(delim_column_key, delim);
		Vector<Integer> value_cols = delimitedInt2integers(delim_column_value, delim);
		HashMap hmap = new HashMap();
		for (int i=0; i<data_vec.size(); i++) {
			String line = (String) data_vec.elementAt(i);
			Vector u = StringUtils.parseData(line, delim);
			StringBuffer key_buf = new StringBuffer();
			StringBuffer value_buf = new StringBuffer();
			for (int j=0; j<u.size(); j++) {
				Integer int_obj = Integer.valueOf(j);
				if (key_cols.contains(int_obj)) {
					key_buf.append((String) u.elementAt(j)).append(delim);
				} else if (value_cols.contains(int_obj)) {
					value_buf.append((String) u.elementAt(j)).append(delim);
				}
			}
			String t_key = key_buf.toString();
			if (t_key.endsWith("" + delim)) {
				t_key = t_key.substring(0, t_key.length()-1);
			}
			String t_value = value_buf.toString();
			if (t_value.endsWith("" + delim)) {
				t_value = t_value.substring(0, t_value.length()-1);
			}
			Vector w = new Vector();
			if (hmap.containsKey(t_key)) {
				w = (Vector) hmap.get(t_key);
			}
			w.add(t_value);
			hmap.put(t_key, w);
		}
		return hmap;
	}

///////////////////////////////////////////////////////////////////////////////////////////////////
	public static Vector retrieveDistinctColumnValues(Vector v, int colNum, char delim) {
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, delim);
			String colValue = (String) u.elementAt(colNum);
			if (!w.contains(colValue)) {
				w.add(colValue);
			}
		}
		return w;
	}

	public static Vector retrieveColumnValues(Vector v, int colNum, char delim) {
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, delim);
			String colValue = (String) u.elementAt(colNum);
			w.add(colValue);
		}
		return w;
	}

	public static Vector retrieveColumnData(Vector v, int colNum, String matchingColValue, char delim) {
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, delim);
			String colValue = (String) u.elementAt(colNum);
			if (colValue.compareTo(matchingColValue) == 0) {
				w.add(line);
			}
		}
		return w;
	}

	public static Vector extractByMatchingColumnValue(Vector w, String delim_column_key, char delim, int col, String value) {
		Vector<Integer> key_cols = delimitedInt2integers(delim_column_key, delim);
		return extractByMatchingColumnValue(w, key_cols, delim, col, value);
	}

	public static Vector extractByMatchingColumnValue(Vector w, Vector<Integer> columns, char delim, int col, String value) {
		Vector v = new Vector();
		for (int i=0; i<w.size(); i++) {
			String line = (String) w.elementAt(i);
			Vector u = StringUtils.parseData(line, '\t');
			String t = (String) u.elementAt(col);
            if (t.compareTo(value) == 0) {
				StringBuffer buf = new StringBuffer();
				for (int k=0; k<columns.size(); k++) {
					Integer column_obj = (Integer) columns.elementAt(k);
					int column_int = Integer.parseInt(column_obj.toString());
					String t2 = (String) u.elementAt(column_int);
					buf.append(t2).append(delim);
				}
				String s = buf.toString();
				s = s.substring(0, s.length()-1);
				v.add(s);
			}
		}
		return new SortUtils().quickSort(v);
	}

	public static Vector removeColumnData(Vector v, int col, char delim) {
		Vector w = new Vector();
		for (int i=0; i<v.size(); i++) {
			String line = (String) v.elementAt(i);
			Vector u = StringUtils.parseData(line, delim);
			StringBuffer buf = new StringBuffer();
			for (int j=0; j<u.size(); j++) {
				if (j != col) {
					buf.append((String) u.elementAt(j));
					if (j < u.size()-1) {
						buf.append(delim);
					}
				}
			}
			String t = buf.toString();
			w.add(t);
		}
		return w;
	}

	public static Vector removeColumnData(Vector w, Vector<Integer> columns, char delim) {
		Vector v = new Vector();
		for (int i=0; i<w.size(); i++) {
			String line = (String) w.elementAt(i);
			Vector u = StringUtils.parseData(line, delim);
			StringBuffer buf = new StringBuffer();

			for (int j=0; j<u.size(); j++) {
				Integer int_obj = Integer.valueOf(j);
				if (!columns.contains(int_obj)) {
					buf.append((String) u.elementAt(j));
					if (j < u.size()-1) {
						buf.append(delim);
					}
				}
			}
			String s = buf.toString();
			v.add(s);
		}
		return v;
	}

	public static boolean contains(String line, String pattern, char delim) {
		Vector u = StringUtils.parseData(pattern, '|');
		Vector u2 = StringUtils.parseData(line, '|');
		boolean match = true;
		for (int j=0; j<u.size(); j++) {
			String t = (String) u.elementAt(j);
			if (!u2.contains(t)) {
				match = false;
				break;
			}
		}
		return match;
	}
}
