package gov.nih.nci.evs.restapi.ui;
import gov.nih.nci.evs.restapi.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import java.util.*;

/**
 * Multi-select combo box using JCheckBoxes inside a JComboBox.
 */
public class ComboCheckBox {

    public static JCheckBox[] createComboCheckBox(String delimitedLabels, char delim) {
		Vector u = StringUtils.parseData(delimitedLabels, delim);
		JCheckBox[] checkBoxes = new JCheckBox[u.size()];
		for (int i=0; i<u.size(); i++) {
			String label = (String) u.elementAt(i);
			checkBoxes[i] = new JCheckBox(label);
		}
		return checkBoxes;
	}

    public static JComboBox createComboCheckBox(JCheckBox[] checkBoxes) {
		JComboBox<JCheckBox> comboBox = new JComboBox<>(checkBoxes);
		comboBox.setRenderer(new CheckBoxRenderer());
		comboBox.addActionListener(new CheckBoxSelectionHandler(comboBox));
		return comboBox;
	}

    public static void addComboCheckBoxActionListener(JFrame frame, JButton ctrlBtn, JCheckBox[] checkBoxes, JComponent component) {
		ctrlBtn.addActionListener(e -> {
			List<String> selected = new ArrayList<>();
			for (JCheckBox cb : checkBoxes) {
				if (cb.isSelected()) {
					selected.add(cb.getText());
				}
			}
			if (component instanceof JLabel) {
				JLabel label = (JLabel) component;
				label.setText(String.join(", ", selected));
			} else if (component instanceof JTextField) {
				JTextField tf = (JTextField) component;
				tf.setText(String.join(", ", selected));
			} else {
				JOptionPane.showMessageDialog(frame,
						"Selected: " + String.join(", ", selected));
			}
		});
	}



    /**
     * Custom renderer to display JCheckBoxes in JComboBox.
     */
    static class CheckBoxRenderer implements ListCellRenderer<JCheckBox> {
        @Override
        public Component getListCellRendererComponent(JList<? extends JCheckBox> list,
                                                      JCheckBox value,
                                                      int index,
                                                      boolean isSelected,
                                                      boolean cellHasFocus) {
            value.setBackground(isSelected ? list.getSelectionBackground() : list.getBackground());
            value.setForeground(isSelected ? list.getSelectionForeground() : list.getForeground());
            return value;
        }
    }

    /**
     * Handles selection toggling for JCheckBoxes inside JComboBox.
     */
    static class CheckBoxSelectionHandler implements ActionListener {
        private final JComboBox<JCheckBox> comboBox;

        public CheckBoxSelectionHandler(JComboBox<JCheckBox> comboBox) {
            this.comboBox = comboBox;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            JCheckBox cb = (JCheckBox) comboBox.getSelectedItem();
            if (cb != null) {
                cb.setSelected(!cb.isSelected());
            }
        }
    }
}
