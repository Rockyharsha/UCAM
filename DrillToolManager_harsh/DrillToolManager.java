import javax.swing.*;
import javax.swing.GroupLayout.Alignment;
import javax.swing.LayoutStyle.ComponentPlacement;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

import com.barco.ets.ucam.ui.Uiobj;
import com.barco.ets.ucam.hypertool.*;

import java.awt.*;
import java.awt.event.ActionEvent;
// import java.sql.*;
import java.text.DecimalFormat;
import java.util.*;
//import org.json.*;
import java.util.List;

class Tool {
    int toolId;
    int apeNum;
    String apeType;
    double dpfDia;
    double finDia;
    double posTol;
    double negTol;
    double drillDia;
    int diaQty;
    String apeRem;
}

public class DrillToolManager extends JDialog {
    private static DrillToolManager dialog = null;
   //stdFunctions stdFunction = new stdFunctions();
   int apenumber =10;
   String cusId = null;
   String customer;
   String part;
   String jobname = null;
   DefaultTableModel model;
   String DrillLayName = "";
   JTable jTable1 = new JTable();
   DecimalFormat form = new DecimalFormat("#0.00");
   DecimalFormat form1 = new DecimalFormat("#0.0");
   DecimalFormat form2 = new DecimalFormat("#0.000");
   Udrilayer drlLayer;
   private JButton IMPdpf;
   private JButton Renumber;
   private JButton Calucalate;
   private JButton Exit;
   private JButton UpdateDPF;
   private JButton UPDATE;
   private JButton Symbol;
   private JComboBox<String> SurFinishval;
   private JComboBox<String> bCuVal;
   private JComboBox<String> DrillVal;
   private JLabel bCu;
   private JLabel SurfaceFin;
   private JLabel PTH;
   private JLabel NPTH;
   private JLabel jLabel5;
   private JLabel jLabel6;
   private JLabel jLabel7;
   private JLabel jLabel8;
   private JScrollPane jScrollPane1 = new JScrollPane();
   //private JSeparator jSeparator4;
   private JTextField PTHplus;
   private JTextField PTHminus;
   private JTextField NPTHplus;
   private JTextField NPTHminus;
   private JLabel TemplateLabel;
   private JComboBox<String> TemplateVal;
   private JButton ManageTemplate; 
   private JButton routineBtn;
   
   // --- PRESSFIT MODIFICATION START: Declared Button ---
   private JButton pressfitBtn; 
   // --- PRESSFIT MODIFICATION END ---

   public DrillToolManager() throws Exception {
      super(Uiobj.getFrame());
      initComponents();
      setVisible(true);
      jobname = Ucamv6.ucam_job.name();
      Ucamapp.cO.setunit("mm");
      Ucamapp.cO.jobwindow_update();
      Ucamapp.cO.update_plane();
      
      loadTemplateNames("drill_tolerance_rules.csv");
      
   }

   private void initComponents() {
      //jSeparator4 = new JSeparator();
      SurfaceFin = new JLabel();
      SurFinishval = new JComboBox<String>();
      bCu = new JLabel();
      SurFinishval = new JComboBox<>(new String[]{
      "ELECTRO PLATING SILVER",
      "ELECTRO PLATED TIN",
      "ENIG",
      "FLASH SILVER",
      "GOLD PLATING",
      "HAL",
      "HARD GOLD",
      "IMM TIN",
      "LACQUER",
      "LFHAL",
      "NICKEL PLATING",
      "OSP",
      "SILVER PLATING",
      "TIN PLATING"
   });
      bCuVal =new JComboBox<>(new String[]{"18", "35", "70", "105"});
      DrillVal = new JComboBox<String>();
      PTH = new JLabel();
      PTHplus = new JTextField();
      PTHminus = new JTextField();
      NPTH = new JLabel();
      NPTHplus = new JTextField();
      NPTHminus = new JTextField();
      jLabel5 = new JLabel();
      jLabel6 = new JLabel();
      jLabel7 = new JLabel();
      jLabel8 = new JLabel();
      UPDATE = new JButton();
      IMPdpf = new JButton();
      Calucalate = new JButton();
      Renumber = new JButton();
      UpdateDPF = new JButton();
      Exit = new JButton();

      routineBtn = new JButton("ME-F-16-16 Checksheet");
      routineBtn.addActionListener(e -> {

         // VERSION 1: The Step-by-Step Wizard (Modal)
         // RoutineChecklistDialog dialog = new RoutineChecklistDialog((Frame)this.getOwner());

         // VERSION 2: The Floating Checkbox List (Non-Modal)
         RoutineChecklistCheckboxDialog dialog = new RoutineChecklistCheckboxDialog((Frame)this.getOwner());
         
         dialog.setVisible(true);
      });

      // --- PRESSFIT MODIFICATION START: Button Initialization & Action logic ---
      pressfitBtn = new JButton("Pressfit");
      pressfitBtn.addActionListener(e -> {
          double fhs = 1.0; // Default FHS value
          int viewRow = jTable1.getSelectedRow();
          if (viewRow != -1) {
              int modelRow = jTable1.convertRowIndexToModel(viewRow);
              try {
                  // Grab Finish Dia (Column 4) from the selected row dynamically
                  fhs = Double.parseDouble(jTable1.getModel().getValueAt(modelRow, 4).toString());
              } catch (Exception ex) {
                  // If parsing fails, it stays 1.0
              }
          }
          PressfitDialog pDialog = new PressfitDialog((Frame)this.getOwner(), fhs);
          pDialog.setVisible(true);
      });
      // --- PRESSFIT MODIFICATION END ---

      setDefaultCloseOperation(2);
      setTitle("ASCENT - Drill Tool Manager");

      SurfaceFin.setFont(new Font("Tahoma", 0, 12));
      SurfaceFin.setText("Surface Finish:");
      bCu.setText("bCu");
      PTH.setText("PTH");
      PTHplus.setText("0.15");
      PTHminus.setText("0.15");
      NPTH.setText("NPTH:");
      NPTHplus.setText("0.05");
      NPTHminus.setText("0.05");
      jLabel5.setText("-");
      jLabel6.setText("+");
      jLabel7.setText("+");
      jLabel8.setText("-");
      UPDATE.setText("UPDATE");
      IMPdpf.setFont(new Font("Tahoma", 0, 12));
      IMPdpf.setText("Import DPF");
      IMPdpf.setHorizontalTextPosition(0);
      IMPdpf.setVerticalTextPosition(3);
      Calucalate.setFont(new Font("Tahoma", 0, 12));
      Calucalate.setText("Calucalate");
      Calucalate.setHorizontalTextPosition(0);
      Calucalate.setVerticalTextPosition(3);
      Renumber.setText("Renumber Tool");
      Renumber.setHorizontalTextPosition(0);
      Renumber.setVerticalTextPosition(3);
      UpdateDPF.setText("Update DPF");
      UpdateDPF.setHorizontalTextPosition(0);
      UpdateDPF.setVerticalTextPosition(3);
      Exit.setFont(new Font("Tahoma", 0, 12));
      Exit.setText("Exit");
      Exit.setHorizontalTextPosition(0);
      Exit.setVerticalTextPosition(3);

      TemplateLabel = new JLabel("Template:");
      TemplateVal = new JComboBox<>();
      ManageTemplate = new JButton("Manage");
      Symbol = new JButton("Symbol");

      TemplateVal.addActionListener(e -> {
      String selected = (String) TemplateVal.getSelectedItem();
      if (selected != null && !selected.isEmpty()) {
         loadTemplateRules("drill_tolerance_rules.csv", selected); 
      }
   });

      ManageTemplate.addActionListener(e -> manageTemplate());

      // Declare model at class level
      model = new DefaultTableModel(
         new Object[0][10],
         new String[]{"Tool No", "Aperture", "Type", "DPF Dia", "Finish Dia",
                     "Tol+", "Tol-", "Drill Dia", "Qty", "Remarks"}
      ) {
         @Override
         public boolean isCellEditable(int row, int column) {
            // Only Type and Tolerances editable
            return column == 2 || column == 5 || column == 6 || column == 7 || column == 9;
         }
      };

      jTable1.setModel(model);
      //
      TableColumnModel columnModel = jTable1.getColumnModel();
      TableColumn column = columnModel.getColumn(2);
      jTable1.removeColumn(column);
      jTable1.setAutoCreateRowSorter(true);
      jTable1.setFont(new Font("Times New Roman", Font.BOLD, 14));
      jTable1.setRowHeight(25);
      jTable1.getTableHeader().setReorderingAllowed(false);

      // Type column dropdown editor
      TableColumn typeColumn = jTable1.getColumnModel().getColumn(2);
      JComboBox<String> comboBox = new JComboBox<>();
      comboBox.addItem("");
      comboBox.addItem("VIA");
      comboBox.addItem("NPTH");
      comboBox.addItem("NPTH 2ND STG");
      comboBox.addItem("PTH-SLOT");
      comboBox.addItem("NPTH-SLOT");
      comboBox.addItem("PRESSFIT");
      comboBox.addItem("USE SAME DIA");
      comboBox.addItem("BREAKING HOLES");
      comboBox.addItem("EDGE DRILL");

      typeColumn.setCellEditor(new DefaultCellEditor(comboBox));

      // Add to scroll pane
      jScrollPane1.setViewportView(jTable1);
      // Get selection model of the table
      ListSelectionModel selectionModel = jTable1.getSelectionModel();
      selectionModel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

      // Add listener
      selectionModel.addListSelectionListener(e -> {
         // Ignore intermediate events
         if (!e.getValueIsAdjusting()) {
            int viewRow = jTable1.getSelectedRow(); // row in view (what user sees)
            if (viewRow != -1) { // ignore no selection
                  int modelRow = jTable1.convertRowIndexToModel(viewRow); // convert to model row
                  int aperture = (int) jTable1.getModel().getValueAt(modelRow, 1);
                  Ucamv6.ucam_job.setactive("all", 0);
                  drlLayer.setactive(true);
                  drlLayer.setplane(1);
                  Uape ape = drlLayer.firstape();
                  ape.select_all("-");
                  drlLayer.select_all("-");
                  while(ape.num()!=aperture) ape=ape.next();
                  ape.select_all("+");
                  Ucamapp.cO.update_plane();

            }
         }
      });

         GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);

        // Horizontal group
        layout.setHorizontalGroup(
            layout.createParallelGroup(Alignment.LEADING)
                .addGroup(Alignment.TRAILING, layout.createSequentialGroup()
                    .addContainerGap()
                    .addGroup(layout.createParallelGroup(Alignment.TRAILING)
                        .addComponent(jScrollPane1)
                        .addGroup(Alignment.LEADING, layout.createSequentialGroup()
                             .addGap(0, 0, 32767)
                             .addComponent(SurfaceFin)
                             .addPreferredGap(ComponentPlacement.UNRELATED)
                             .addComponent(SurFinishval, -2, 162, -2)
                             .addPreferredGap(ComponentPlacement.UNRELATED)
                             .addComponent(bCu, -2, 31, -2)
                             .addPreferredGap(ComponentPlacement.RELATED)
                             .addComponent(bCuVal, -2, 78, -2)
                             .addPreferredGap(ComponentPlacement.UNRELATED)
                             .addComponent(TemplateLabel)
                             .addPreferredGap(ComponentPlacement.RELATED)
                             .addComponent(TemplateVal, -2, 120, -2)
                             .addPreferredGap(ComponentPlacement.RELATED)
                             .addComponent(ManageTemplate)
                             .addPreferredGap(ComponentPlacement.RELATED)
                             
                             // --- PRESSFIT MODIFICATION START: Added pressfitBtn and fixed parenthesis layout ---
                             .addComponent(routineBtn)
                             .addPreferredGap(ComponentPlacement.RELATED)
                             .addComponent(pressfitBtn)) 
                             // --- PRESSFIT MODIFICATION END ---
                             
                        .addGroup(Alignment.LEADING, layout.createSequentialGroup()
                            .addComponent(DrillVal, -2, 128, -2)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(IMPdpf)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(PTH)
                            .addGap(18, 18, 18)
                            .addComponent(jLabel6)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(PTHplus, -2, 43, -2)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(jLabel5)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(PTHminus, -2, 45, -2)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(NPTH)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(jLabel7)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(NPTHplus, -2, 43, -2)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(jLabel8)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(NPTHminus, -2, 38, -2)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(UPDATE)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(Calucalate)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(Renumber)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(UpdateDPF)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(Symbol)
                            .addPreferredGap(ComponentPlacement.RELATED)
                            .addComponent(Exit, -2, 53, -2)
                            .addGap(0, 0, 32767))))
        );
        layout.linkSize(0, new Component[]{PTHplus, PTHminus, NPTHplus, NPTHminus});

        // Vertical group
        layout.setVerticalGroup(
            layout.createParallelGroup(Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(Alignment.BASELINE)
                        .addComponent(SurfaceFin)
                        .addComponent(SurFinishval, -1, 26, 32767)
                        .addComponent(bCu)
                        .addComponent(bCuVal)
                        .addComponent(TemplateLabel)
                        .addComponent(TemplateVal)
                        .addComponent(ManageTemplate)
                        
                        // --- PRESSFIT MODIFICATION START: Added pressfitBtn and fixed parenthesis layout ---
                        .addComponent(routineBtn)
                        .addComponent(pressfitBtn))
                        // --- PRESSFIT MODIFICATION END ---
                        
                    .addPreferredGap(ComponentPlacement.RELATED)
                    .addComponent(jScrollPane1, -2, 443, -2)
                    .addGroup(layout.createParallelGroup(Alignment.LEADING)
                        .addGroup(Alignment.TRAILING, layout.createParallelGroup(Alignment.LEADING)
                            .addComponent(DrillVal, -2, 26, -2)
                            .addGroup(Alignment.TRAILING, layout.createParallelGroup(Alignment.LEADING)
                                .addComponent(Calucalate, -2, 21, -2)
                                .addGroup(layout.createParallelGroup(Alignment.BASELINE)
                                    .addComponent(PTH)
                                    .addComponent(PTHplus, -2, -1, -2)
                                    .addComponent(PTHminus, -2, -1, -2)
                                    .addComponent(NPTH)
                                    .addComponent(NPTHplus, -2, -1, -2)
                                    .addComponent(NPTHminus, -2, -1, -2)
                                    .addComponent(jLabel5)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel7)
                                    .addComponent(jLabel8)
                                    .addComponent(UPDATE)))
                            .addComponent(Renumber, -2, 21, -2)
                            .addComponent(UpdateDPF, -2, 21, -2)
                            .addComponent(Symbol, -2, 21, -2)
                            .addComponent(Exit, -2, 21, -2))
                        .addComponent(IMPdpf, Alignment.TRAILING, -2, 21, -2))
                    .addContainerGap()
                )
        );
        layout.linkSize(1, new Component[]{SurFinishval, bCuVal});
        layout.linkSize(1, new Component[]{NPTH, jLabel7, jLabel8, PTHplus, PTHminus, NPTHplus, NPTHminus});
        layout.linkSize(1, new Component[]{IMPdpf, DrillVal});
        layout.linkSize(1, new Component[]{Renumber, Calucalate, Exit, UpdateDPF, UPDATE, Symbol});

        pack();
      }
private void loadTemplateNames(String fileName) {
        TemplateVal.removeAllItems();
        java.io.File file = new java.io.File(fileName);
        if (!file.exists()) return;

        try (java.util.Scanner scanner = new java.util.Scanner(file)) {
            if (scanner.hasNextLine()) scanner.nextLine(); // skip header

            java.util.Set<String> names = new java.util.LinkedHashSet<>();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    names.add(parts[0].trim().toUpperCase()); 
                }
            }

            for (String name : names) {
                TemplateVal.addItem(name);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading template names:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

   public void readDpf() {
      drlLayer = (Udrilayer)Ucamv6.ucam_job.getlayerbyname(DrillVal.getSelectedItem().toString());
      System.out.println("DRILL LAYER: " + drlLayer.name());

      drlLayer.setactive(true);
      drlLayer.ape_clean();

      Uape ape = drlLayer.firstape();
      List<Object[]> rows = new ArrayList<>();
      int toolNo = 1;

      for (int i = 0; i < drlLayer.numapes(); i++) {
         Ucirape apecir = (Ucirape) ape;
         //slot function to be made
        // boolean apertureCondition = getApertures(apecir);
         
         Object[] row = new Object[] {
               toolNo,
               ape.num(),
               ape.name().toUpperCase(),
               (apecir.outer()),
               (apecir.outer()),
               0.0,
               0.0,
               0.0,
               ape.numobj(),
               "-"
         };

         rows.add(row);
         toolNo++;
         ape = ape.next();
      }

      // Update table using showTable()
      showTable(rows);
   }

   private void manageTemplate() {

      DrillTemplateDialog dialog =
               new DrillTemplateDialog((Frame) this.getOwner());

      dialog.setVisible(true);
      loadTemplateNames("drill_tolerance_rules.csv");

      
   }
   private void loadTemplateRules(String csvfile, String selectedTemplate) {
        Map<String, List<DrillTemplateDialog.DrillToleranceRule>> data =
                CsvReader.readAllTemplates(csvfile);
        
        // FIX: Find the template even if the CSV has it in lowercase!
        List<DrillTemplateDialog.DrillToleranceRule> rules = null;
        for (String key : data.keySet()) {
            if (key.equalsIgnoreCase(selectedTemplate)) {
                rules = data.get(key);
                break;
            }
        }
        
        if (rules != null) {
            System.out.println("Template: " + selectedTemplate);
            for (int row = 0; row < jTable1.getRowCount(); row++) {
                
                // Convert the on-screen row to the raw data row
                int modelRow = jTable1.convertRowIndexToModel(row);
                
                // Grab directly from the RAW MODEL
                Object typeObj = jTable1.getModel().getValueAt(modelRow, 2); 
                Object diaObj = jTable1.getModel().getValueAt(modelRow, 4);  
                
                if (typeObj == null || diaObj == null) continue;
                
                String type = typeObj.toString().trim();
                double dia;
                try {
                    dia = Double.parseDouble(diaObj.toString());
                } catch (NumberFormatException ex) {
                    continue; // skip invalid number
                }
                
                if(type.equalsIgnoreCase("pth-slot") || type.equalsIgnoreCase("npth-slot")){
                    continue; 
                }
                
                if(type.equalsIgnoreCase("VIA")){
                    type = "VIA";
                } else if(type.equalsIgnoreCase("NPTH")){
                    type = "NPTH";
                } else {
                    type = "PTH"; 
                }

                for (DrillTemplateDialog.DrillToleranceRule r : rules) {
                    if (r.type.equalsIgnoreCase(type)
                            && dia >= r.fromDia
                            && (r.toDia == 0.0 || dia <= r.toDia)) {

                        // Update the RAW MODEL directly!
                        jTable1.getModel().setValueAt(r.tolPlus, modelRow, 5);
                        jTable1.getModel().setValueAt(r.tolMinus, modelRow, 6);

                        // Reverted to your exact original print format
                        System.out.println(
                                "type" + r.type +
                                "From: " + r.fromDia +
                                " To: " + r.toDia +
                                " +Tol: " + r.tolPlus +
                                " -Tol: " + r.tolMinus
                        );
                        break; 
                    }
                }
            }
        } else {
            System.out.println("Template not found: " + selectedTemplate);
        }
    }
   public void showTable(List<Object[]> rows) {
      DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
      model.setRowCount(0); // clear old rows
      for (Object[] row : rows) {
         model.addRow(row); // add new rows
      }
      }
      public static void showDialog() throws Exception {
        if (dialog == null) {
            
            dialog = new DrillToolManager();
        }
         
         //dialog.refresh();
         dialog.setVisible(true);
    }
      public static void main(String[] args) throws Exception {
      dialog = new DrillToolManager();

      // TEMPORARY: Add some dummy rows to test the rules
      DefaultTableModel model = (DefaultTableModel) dialog.jTable1.getModel();
      // Format: {ToolNo, Aperture, Type, DPF Dia, Finish Dia, Tol+, Tol-, DrillDia, Qty, Remarks}
      model.addRow(new Object[]{1, 10, "VIA", 0.25, 0.25, 0.0, 0.0, 0.0, 100, "-"});
      model.addRow(new Object[]{2, 11, "PTH", 0.80, 0.80, 0.0, 0.0, 0.0, 50, "-"});
      model.addRow(new Object[]{3, 12, "NPTH", 1.50, 1.50, 0.0, 0.0, 0.0, 20, "-"});
    }
}

// --- PRESSFIT MODIFICATION START: Permanent Colors & Clean UI (No CSV) ---
class PressfitDialog extends JDialog {
    private JTable table;
    private DefaultTableModel model;
    private JButton checkBtn;
    private JLabel statusLabel;
    private DecimalFormat df = new DecimalFormat("#0.000");
    private boolean isUpdatingModel = false; // Flag to pause event firing safely

    // Column Indices for easy reference
    final int COL_FHS = 0, COL_MINUS = 1, COL_PLUS = 2, COL_LOWER = 3, COL_UPPER = 4;
    final int COL_DHS = 5, COL_MIN_PLATE = 6, COL_MIN_SF = 7, COL_MAX_PLATE = 8, COL_MAX_SF = 9;
    final int COL_DELTA_PLUS = 10, COL_DELTA_MINUS = 11, COL_RESULT_PLUS = 12, COL_RESULT_MINUS = 13;

    // Custom Cell Renderer for Permanent Colors
    class ColorRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            // REMOVED 'if (!isSelected)': The background color will now ALWAYS be applied, 
            // acting like a continuous solid column background regardless of where your cursor is.
            if (table.getModel().isCellEditable(row, column)) {
                c.setBackground(new Color(255, 255, 153)); // Permanent Light Yellow
            } else {
                c.setBackground(new Color(153, 255, 153)); // Permanent Light Green
            }
            c.setForeground(Color.BLACK); // Text always black
            
            return c;
        }
    }

    public PressfitDialog(Frame owner, double fhsValue) {
        super(owner, "Press-Fit Hole DHS Calculation", true);
        setSize(1000, 150);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        String[] columns = {
            "FHS", "-", "+", "Lower", "Upper", "DHS", 
            "Min Plate", "Min SF", "Max Plate", "Max SF", 
            "Delta+", "Delta-", "Result+", "Result-"
        };

        // Initialize with default data set to 0.0
        Object[][] data = {
            {fhsValue, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0}
        };

        model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only these specific columns are editable
                return column == COL_FHS || column == COL_MINUS || column == COL_PLUS || 
                       column == COL_DHS || column == COL_MIN_PLATE || column == COL_MIN_SF || 
                       column == COL_MAX_PLATE || column == COL_MAX_SF;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        // Custom Cell Editor to ensure the background stays Yellow EVEN WHILE typing inside it
        JTextField editorField = new JTextField();
        editorField.setBackground(new Color(255, 255, 153)); 
        editorField.setForeground(Color.BLACK);
        editorField.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        DefaultCellEditor yellowEditor = new DefaultCellEditor(editorField);

        // Apply Color Renderer and Editor to all columns
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new ColorRenderer());
            if (model.isCellEditable(0, i)) {
                table.getColumnModel().getColumn(i).setCellEditor(yellowEditor);
            }
        }

        // Listen for user edits and recalculate safely
        model.addTableModelListener(e -> {
            if (isUpdatingModel) return; // Prevent infinite loop without breaking UI repaint
            int col = e.getColumn();
            if (col >= 0 && model.isCellEditable(0, col)) {
                // Defer execution so the UI finishes committing the text before we do math
                SwingUtilities.invokeLater(() -> recalculate());
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        
        checkBtn = new JButton("Check Feasibility");
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Tahoma", Font.BOLD, 12));

        checkBtn.addActionListener(e -> {
            if (table.isEditing()) table.getCellEditor().stopCellEditing();
            checkFeasibility();
        });

        bottomPanel.add(checkBtn);
        bottomPanel.add(statusLabel);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Initial Calculation to populate Lower/Upper with default values immediately
        SwingUtilities.invokeLater(() -> recalculate());
    }

    private void recalculate() {
        if (isUpdatingModel) return;
        isUpdatingModel = true; // Pause listener safely
        try {
            double fhs = Double.parseDouble(model.getValueAt(0, COL_FHS).toString());
            double minus = Double.parseDouble(model.getValueAt(0, COL_MINUS).toString());
            double plus = Double.parseDouble(model.getValueAt(0, COL_PLUS).toString());
            double dhs = Double.parseDouble(model.getValueAt(0, COL_DHS).toString());
            double minPlate = Double.parseDouble(model.getValueAt(0, COL_MIN_PLATE).toString());
            double minSf = Double.parseDouble(model.getValueAt(0, COL_MIN_SF).toString());
            double maxPlate = Double.parseDouble(model.getValueAt(0, COL_MAX_PLATE).toString());
            double maxSf = Double.parseDouble(model.getValueAt(0, COL_MAX_SF).toString());

            if (fhs < 0 || minus < 0 || plus < 0 || dhs < 0 || minPlate < 0 || minSf < 0 || maxPlate < 0 || maxSf < 0) {
                statusLabel.setText("Negative values are not allowed.");
                statusLabel.setForeground(Color.RED);
                return;
            }

            double lower = fhs - minus;
            double upper = fhs + plus;
            double deltaPlus = dhs - (2 * maxPlate) - (2 * maxSf);
            double deltaMinus = dhs - (2 * minPlate) - (2 * minSf);
            double resultPlus = deltaPlus - lower;
            double resultMinus = upper - deltaMinus;

            // Apply calculated values to Green fields instantly
            model.setValueAt(df.format(lower), 0, COL_LOWER);
            model.setValueAt(df.format(upper), 0, COL_UPPER);
            model.setValueAt(df.format(deltaPlus), 0, COL_DELTA_PLUS);
            model.setValueAt(df.format(deltaMinus), 0, COL_DELTA_MINUS);
            model.setValueAt(df.format(resultPlus), 0, COL_RESULT_PLUS);
            model.setValueAt(df.format(resultMinus), 0, COL_RESULT_MINUS);

            if (statusLabel.getText().equals("Negative values are not allowed.") || statusLabel.getText().startsWith("Invalid")) {
                statusLabel.setText(" ");
            }

        } catch (Exception ex) {
            statusLabel.setText("Invalid input! Please enter numbers only.");
            statusLabel.setForeground(Color.RED);
        } finally {
            isUpdatingModel = false; // Restore listener safely
        }
    }

    public boolean checkFeasibility() {
        try {
            double resultPlus = Double.parseDouble(model.getValueAt(0, COL_RESULT_PLUS).toString());
            double resultMinus = Double.parseDouble(model.getValueAt(0, COL_RESULT_MINUS).toString());

            if (resultPlus > 0 && resultMinus > 0) {
                statusLabel.setText("FEASIBLE (Results are Positive)");
                statusLabel.setForeground(new Color(0, 153, 0)); 
                return true;
            } else {
                statusLabel.setText("NOT FEASIBLE (Results are Negative or Zero)");
                statusLabel.setForeground(Color.RED);
                return false;
            }
        } catch (Exception ex) {
            statusLabel.setText("Error reading results.");
            return false;
        }
    }
}
// --- PRESSFIT MODIFICATION END ---