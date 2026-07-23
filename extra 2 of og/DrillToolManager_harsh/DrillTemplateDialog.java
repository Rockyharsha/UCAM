import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DrillTemplateDialog extends JDialog {

    // ===============================
    // 🔹 Inner Rule Class (MODEL)
    // ===============================
    public static class DrillToleranceRule {
        public String type; 
        public double fromDia;
        public double toDia;
        public double tolPlus;
        public double tolMinus;

        public boolean matches(double dia) {
            return dia >= fromDia && dia <= toDia;
        }
    }

    // ===============================
    // 🔹 Variables
    // ===============================
// ===============================
// 🔹 Variables
// ===============================
    public DefaultTableModel pthModel;
    public DefaultTableModel npthModel;
    public DefaultTableModel viaModel;   // NEW

    private JTable pthTable;
    private JTable npthTable;
    private JTable viaTable;             // NEW

    private List<DrillToleranceRule> pthRules = new ArrayList<>();
    private List<DrillToleranceRule> npthRules = new ArrayList<>();
    private List<DrillToleranceRule> viaRules = new ArrayList<>();   // NEW
    //private boolean saved = false;

    // ===============================
    // 🔹 Constructor
    // ===============================
    public DrillTemplateDialog(Frame parent) {
        super(parent, "Drill Tolerance Template", true);

        setLayout(new BorderLayout());
        // ===== VIA PANEL =====
        viaModel = new DefaultTableModel(
                new Object[]{"From Dia", "To Dia", "Tol +", "Tol -"},
                0
        );

        viaTable = new JTable(viaModel);
        JPanel viaPanel = createPanel("VIA Tolerance Rules", viaTable, viaModel);
        // ===== PTH PANEL =====
        pthModel = new DefaultTableModel(
                new Object[]{"From Dia", "To Dia", "Tol +", "Tol -"},
                0
        );

        pthTable = new JTable(pthModel);
        JPanel pthPanel = createPanel("PTH Tolerance Rules", pthTable, pthModel);

        // ===== NPTH PANEL =====
        npthModel = new DefaultTableModel(
                new Object[]{"From Dia", "To Dia", "Tol +", "Tol -"},
                0
        );

        npthTable = new JTable(npthModel);
        JPanel npthPanel = createPanel("NPTH Tolerance Rules", npthTable, npthModel);

        JPanel centerPanel = new JPanel(new GridLayout(3, 1));
        centerPanel.add(viaPanel);
        centerPanel.add(pthPanel);
        centerPanel.add(npthPanel);

        // ===== Bottom Buttons =====
        JButton saveBtn = new JButton("Save");
        JButton exitBtn = new JButton("Exit");

        saveBtn.addActionListener(e -> saveRules());
        exitBtn.addActionListener(e -> dispose());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(saveBtn);
        bottomPanel.add(exitBtn);

        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setSize(700, 500);
        setLocationRelativeTo(parent);
    }

    // ===============================
    // 🔹 Create Panel (Reusable)
    // ===============================
    private JPanel createPanel(String title, JTable table, DefaultTableModel model) {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));

        JButton addBtn = new JButton("+");
        JButton removeBtn = new JButton("-");

        // ➕ Add Row
        addBtn.addActionListener(e ->
                model.addRow(new Object[]{0.0, 0.0, 0.10, 0.10})
        );

        // ➖ Remove Row
        removeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                model.removeRow(row);
            }
        });

        JPanel btnPanel = new JPanel();
        btnPanel.add(addBtn);
        btnPanel.add(removeBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ===============================
    // 🔹 Save Rules
    // ===============================
    private void saveRules() {
        pthRules.clear();
        npthRules.clear();

        try {
            // ----- Read VIA -----
            for (int i = 0; i < viaModel.getRowCount(); i++) {
                DrillToleranceRule r = new DrillToleranceRule();
                r.fromDia = Double.parseDouble(viaModel.getValueAt(i, 0).toString());
                r.toDia = Double.parseDouble(viaModel.getValueAt(i, 1).toString());
                r.tolPlus = Double.parseDouble(viaModel.getValueAt(i, 2).toString());
                r.tolMinus = Double.parseDouble(viaModel.getValueAt(i, 3).toString());
                viaRules.add(r);
            }

            // ----- Read PTH -----
            for (int i = 0; i < pthModel.getRowCount(); i++) {
                DrillToleranceRule r = new DrillToleranceRule();
                r.fromDia = Double.parseDouble(pthModel.getValueAt(i, 0).toString());
                r.toDia = Double.parseDouble(pthModel.getValueAt(i, 1).toString());
                r.tolPlus = Double.parseDouble(pthModel.getValueAt(i, 2).toString());
                r.tolMinus = Double.parseDouble(pthModel.getValueAt(i, 3).toString());
                pthRules.add(r);
            }

            // ----- Read NPTH -----
            for (int i = 0; i < npthModel.getRowCount(); i++) {
                DrillToleranceRule r = new DrillToleranceRule();
                r.fromDia = Double.parseDouble(npthModel.getValueAt(i, 0).toString());
                r.toDia = Double.parseDouble(npthModel.getValueAt(i, 1).toString());
                r.tolPlus = Double.parseDouble(npthModel.getValueAt(i, 2).toString());
                r.tolMinus = Double.parseDouble(npthModel.getValueAt(i, 3).toString());
                npthRules.add(r);
            }

            // ----- Ask for Template Name -----
            String templateName = JOptionPane.showInputDialog(
                    this,
                    "Enter a name for this template:",
                    "Template Name",
                    JOptionPane.PLAIN_MESSAGE
            );

            if (templateName == null || templateName.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Template name is required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ----- Save all rules to single CSV -----
            saveAllRulesToCsv("drill_tolerance_rules.csv", templateName.trim());

       
            this.setVisible(false);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid number format. Please check values.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // -------------------------------
    // Save PTH + NPTH to one CSV with template name
    // -------------------------------
    private void saveAllRulesToCsv(String fileName, String templateName) {
        boolean fileExists = new java.io.File(fileName).exists();

        try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(fileName, true))) {
            // Write header only if file did not exist
            if (!fileExists) {
                pw.println("TemplateName,Type,FromDia,ToDia,TolPlus,TolMinus");
            }

            // VIA rules
            for (DrillToleranceRule r : viaRules) {
                pw.printf("%s,VIA,%.2f,%.2f,%.2f,%.2f%n",
                        templateName, r.fromDia, r.toDia, r.tolPlus, r.tolMinus);
            }

            // PTH rules
            for (DrillToleranceRule r : pthRules) {
                pw.printf("%s,PTH,%.2f,%.2f,%.2f,%.2f%n",
                        templateName, r.fromDia, r.toDia, r.tolPlus, r.tolMinus);
            }

            // NPTH rules
            for (DrillToleranceRule r : npthRules) {
                pw.printf("%s,NPTH,%.2f,%.2f,%.2f,%.2f%n",
                        templateName, r.fromDia, r.toDia, r.tolPlus, r.tolMinus);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error saving file: " + fileName + "\n" + e.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    
}