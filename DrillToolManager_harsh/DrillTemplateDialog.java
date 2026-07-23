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
    public DefaultTableModel pthModel;
    public DefaultTableModel npthModel;
    public DefaultTableModel viaModel;

    private JTable pthTable;
    private JTable npthTable;
    private JTable viaTable;

    private List<DrillToleranceRule> pthRules = new ArrayList<>();
    private List<DrillToleranceRule> npthRules = new ArrayList<>();
    private List<DrillToleranceRule> viaRules = new ArrayList<>();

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

        // Use a JTabbedPane instead for a cleaner UI
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("VIA Tolerances", viaPanel);
        tabbedPane.addTab("PTH Tolerances", pthPanel);
        tabbedPane.addTab("NPTH Tolerances", npthPanel);

        // ===== Bottom Buttons =====
        JButton saveBtn = new JButton("Save");
        JButton exitBtn = new JButton("Exit");

        saveBtn.addActionListener(e -> saveRules());
        exitBtn.addActionListener(e -> dispose());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(saveBtn);
        bottomPanel.add(exitBtn);

        // Add the tabbed pane to the center
        add(tabbedPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setSize(700, 500);
        setLocationRelativeTo(parent);
    } // End of constructor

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
        // 1. Validate Continuous Ranges and Numerical inputs FIRST
        if (!validateRanges(viaModel, "VIA") || 
            !validateRanges(pthModel, "PTH") || 
            !validateRanges(npthModel, "NPTH")) {
            return; // Stop saving if validation fails
        }

        // 2. Ask for Template Name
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

        // 3. Check for Duplicates
        if (isTemplateNameDuplicate(templateName)) {
            JOptionPane.showMessageDialog(this, "Template '" + templateName + "' already exists! Please use a unique name.", "Duplicate Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 4. If everything is valid, clear old rules and read the table
        pthRules.clear();
        npthRules.clear();
        viaRules.clear();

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

            // ----- Save all rules to single CSV -----
            saveAllRulesToCsv("drill_tolerance_rules.csv", templateName.trim());

            JOptionPane.showMessageDialog(this, "Template saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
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

    private boolean validateRanges(DefaultTableModel model, String typeName) {
        for (int i = 0; i < model.getRowCount(); i++) {
            try {
                // Fetch the raw string values first
                String fromStr = model.getValueAt(i, 0).toString();
                String toStr = model.getValueAt(i, 1).toString();
                String tolPlusStr = model.getValueAt(i, 2).toString();
                String tolMinusStr = model.getValueAt(i, 3).toString();

                // NEW CHECK: Strictly block the negative symbol anywhere in the inputs
                if (fromStr.contains("-") || toStr.contains("-") || tolPlusStr.contains("-") || tolMinusStr.contains("-")) {
                    JOptionPane.showMessageDialog(this, typeName + ": Negative symbols (-) are not allowed in tolerances or ranges for row " + (i + 1), "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }

                double from = Double.parseDouble(fromStr);
                double to = Double.parseDouble(toStr);
                double tolPlus = Double.parseDouble(tolPlusStr);
                double tolMinus = Double.parseDouble(tolMinusStr);

                if (from >= to) {
                    JOptionPane.showMessageDialog(this, typeName + ": 'From Dia' must be strictly less than 'To Dia' in row " + (i + 1), "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }

                // Check for continuous range with the previous row
                if (i > 0) {
                    double prevTo = Double.parseDouble(model.getValueAt(i - 1, 1).toString());
                    if (from != prevTo) {
                        JOptionPane.showMessageDialog(this, typeName + ": Ranges must be continuous. Row " + (i + 1) + " 'From Dia' (" + from + ") should match Row " + i + " 'To Dia' (" + prevTo + ").", "Validation Error", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, typeName + ": All values in row " + (i + 1) + " must be valid positive numbers.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        return true;
    }

    private boolean isTemplateNameDuplicate(String templateName) {
        java.io.File file = new java.io.File("drill_tolerance_rules.csv");
        if (!file.exists()) return false;

        try (java.util.Scanner scanner = new java.util.Scanner(file)) {
            if (scanner.hasNextLine()) scanner.nextLine(); // Skip header
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length > 0 && parts[0].trim().equalsIgnoreCase(templateName.trim())) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        // Run it directly without the extra thread and exit commands
        DrillTemplateDialog dialog = new DrillTemplateDialog(null);
        
        // This ensures the program actually stops running when you click the 'X'
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE); 
        
        // Make it visible!
        dialog.setVisible(true);
    }
}