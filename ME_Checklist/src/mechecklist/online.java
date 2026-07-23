package mechecklist;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ME Checklist – Step-by-step checkpoint viewer.
 *
 * Loads checkpoints from jobdata.<pTable> joined to <cusId>.checklist.
 * Saves verified/startdate/enddate on every step.
 * Resumes automatically from the last incomplete step.
 * Offers PDF generation on completion.
 */
public class online extends JDialog {

    private static final Logger LOGGER = Logger.getLogger(online.class.getName());

    // ── Parameters ────────────────────────────────────────────────────────
    private final String     pTable;
    private final String     procId;
    private final String     cusId;
    private final Connection conn;
    /** Engineer ID selected in the main frame; used when saving each checkpoint. */
    private final int        preSelectedEngId;

    // ── Checkpoint data ──────────────────────────────────────────────────
    // Each entry: { chkorder(int), idsubproc(int), checkpoint(String), verified(String), subproc_name(String), engineerId(int) }
    private final List<Object[]> rows = new ArrayList<>();

    // ── UI ────────────────────────────────────────────────────────────────
    private JTextArea txtInstruction;
    private JCheckBox chkOK;
    private JCheckBox chkReview;
    private JButton   btnNext;
    private JLabel    lblProgress;
    private JLabel    lblSubProc;

    // ── State ─────────────────────────────────────────────────────────────
    private int currentRow = 0;
    private int totalRows  = 0;

    // ─────────────────────────────────────────────────────────────────────
    // Constructor
    // ─────────────────────────────────────────────────────────────────────

    public online(Window parent, String pTable, String procId, String cusId, Connection conn, int preSelectedEngId) {
        super(parent, ModalityType.MODELESS);
        this.pTable           = pTable;
        this.procId           = procId;
        this.cusId            = cusId;
        this.conn             = conn;
        this.preSelectedEngId = preSelectedEngId;

        loadData();
        buildUI();
        loadCurrentCheckpoint();
        markStartOnFirstRow();

        setSize(1000, 150);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation((screen.width - getWidth()) / 2, 40);
        setAlwaysOnTop(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Data loading & resume logic
    // ─────────────────────────────────────────────────────────────────────

    /** Fetches all checkpoint rows from DB and finds the resume point. */
    private void loadData() {
        rows.clear();
        String sql =
            "SELECT jd.chkorder, jd.idsubproc, jd.verified, jd.engineer,"
            + " c.checkpoint, sp.subproc AS subproc_name"
            + " FROM `jobdata`.`" + pTable + "` jd"
            + " LEFT JOIN `" + cusId + "`.`checklist` c ON c.idchecklist = jd.idchecklist"
            + " LEFT JOIN ucam.subproc sp ON sp.idsubproc = jd.idsubproc"
            + " ORDER BY jd.chkorder ASC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getInt("chkorder"),
                    rs.getInt("idsubproc"),
                    rs.getString("checkpoint"),
                    rs.getString("verified"),
                    rs.getString("subproc_name"),
                    rs.getInt("engineer")          // index 5: saved engineer ID
                });
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "loadData failed for table: " + pTable, ex);
        }
        totalRows  = rows.size();

        // Resume: find first row not yet verified (verified is null / "" / "0")
        currentRow = totalRows; // default to end (all complete)
        for (int i = 0; i < rows.size(); i++) {
            String v = (String) rows.get(i)[3];
            if (v == null || v.isEmpty() || "0".equals(v)) {
                currentRow = i;
                break;
            }
        }
    }

    /** Writes startdate on chkorder=1 the very first time the viewer is opened.
     *  This causes the Status column in checklistMain to flip Pending → InProgress. */
    private void markStartOnFirstRow() {
        if (rows.isEmpty()) return;
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(
                "UPDATE `jobdata`.`" + pTable + "`"
                + " SET startdate = NOW()"
                + " WHERE chkorder = 1 AND startdate IS NULL");
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "markStartOnFirstRow failed", ex);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // UI
    // ─────────────────────────────────────────────────────────────────────

    private void buildUI() {
        setTitle(pTable);
        getContentPane().setBackground(new Color(28, 28, 32));
        getContentPane().setLayout(new BorderLayout(0, 0));

        // Instruction text area
        txtInstruction = new JTextArea(3, 60);
        txtInstruction.setFont(new Font("Arial", Font.BOLD, 13));
        txtInstruction.setForeground(new Color(255, 235, 59));
        txtInstruction.setBackground(Color.BLACK);
        txtInstruction.setLineWrap(true);
        txtInstruction.setWrapStyleWord(true);
        txtInstruction.setEditable(false);
        txtInstruction.setBorder(new EmptyBorder(8, 12, 8, 12));

        JScrollPane spText = new JScrollPane(txtInstruction);
        spText.setBorder(BorderFactory.createEmptyBorder());
        spText.setBackground(Color.BLACK);

        // SubProcess label above text
        lblSubProc = new JLabel(" ");
        lblSubProc.setFont(new Font("Arial", Font.BOLD, 11));
        lblSubProc.setForeground(new Color(150, 200, 255));
        lblSubProc.setBackground(new Color(20, 20, 28));
        lblSubProc.setOpaque(true);
        lblSubProc.setBorder(new EmptyBorder(3, 12, 3, 12));

        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setBackground(Color.BLACK);
        textPanel.add(lblSubProc, BorderLayout.NORTH);
        textPanel.add(spText,    BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Color.BLACK);
        center.add(textPanel,       BorderLayout.CENTER);
        center.add(buildToolbar(),  BorderLayout.EAST);

        getContentPane().add(center,          BorderLayout.CENTER);
        getContentPane().add(buildRightPanel(), BorderLayout.EAST);
    }

    /** Vertical icon toolbar */
    private JToolBar buildToolbar() {
        JToolBar tb = new JToolBar(JToolBar.VERTICAL);
        tb.setFloatable(false);
        tb.setBackground(new Color(38, 38, 45));
        tb.setBorder(new EmptyBorder(4, 3, 4, 3));

        // { resource PNG, tooltip, fallback emoji }
        String[][] icons = {
            { "checklist-24.png", "Script",    "CHK" },
            { "analysis-50.png",  "QC Review", "QC"  },
            { "Calendar.png",     "History",   "CAL" },
            { "capture-32.png",   "Capture",   "CAP" },
        };
        for (String[] def : icons) {
            JButton btn = new JButton();
            btn.setToolTipText(def[1]);
            btn.setBackground(new Color(55, 55, 65));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
            btn.setPreferredSize(new Dimension(44, 40));
            btn.setMaximumSize(new Dimension(44, 40));
            ImageIcon icon = loadIcon(def[0], 22);
            if (icon != null) {
                btn.setIcon(icon);
            } else {
                btn.setText(def[2]);
                btn.setFont(new Font("Arial", Font.BOLD, 10));
            }
            btn.addMouseListener(new MouseAdapter() {
                final Color n = btn.getBackground(), h = new Color(80, 80, 95);
                @Override public void mouseEntered(MouseEvent e) { btn.setBackground(h); }
                @Override public void mouseExited (MouseEvent e) { btn.setBackground(n); }
            });
            tb.add(btn);
            tb.addSeparator(new Dimension(0, 3));
        }
        return tb;
    }

    /** Right panel: OK / REVIEW checkboxes, progress label, and Next button.
     *  Engineer is now selected in the main frame via cboEngineer; its ID is
     *  received through {@code preSelectedEngId} and used in saveCurrentRow(). */
    private JPanel buildRightPanel() {
        // ── OK / REVIEW ──────────────────────────────────────────────────
        chkOK     = styledCheckbox("OK",     new Color(102, 187, 106));
        chkReview = styledCheckbox("REVIEW", new Color(255, 183, 77));

        lblProgress = new JLabel("- / -", JLabel.CENTER);
        lblProgress.setFont(new Font("Arial", Font.BOLD, 11));
        lblProgress.setForeground(new Color(200, 200, 200));
        lblProgress.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnNext = new JButton("Next >>");
        btnNext.setFont(new Font("Arial", Font.BOLD, 13));
        btnNext.setBackground(new Color(33, 150, 243));
        btnNext.setForeground(Color.WHITE);
        btnNext.setFocusPainted(false);
        btnNext.setBorderPainted(false);
        btnNext.setOpaque(true);
        btnNext.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnNext.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnNext.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel rp = new JPanel();
        rp.setLayout(new BoxLayout(rp, BoxLayout.Y_AXIS));
        rp.setBackground(new Color(36, 36, 42));
        rp.setBorder(new EmptyBorder(8, 10, 8, 10));
        rp.add(chkOK);
        rp.add(Box.createVerticalStrut(6));
        rp.add(chkReview);
        rp.add(Box.createVerticalStrut(8));
        rp.add(lblProgress);
        rp.add(Box.createVerticalStrut(6));
        rp.add(btnNext);

        chkOK.addItemListener(e     -> { if (chkOK.isSelected())     chkReview.setSelected(false); });
        chkReview.addItemListener(e -> { if (chkReview.isSelected()) chkOK.setSelected(false); });
        btnNext.addActionListener(e -> advanceToNext());
        return rp;
    }

    /** No longer needed – engineer is selected in the main frame. Left as a no-op for reference.
     *  @deprecated use preSelectedEngId constructor parameter instead */
    @Deprecated
    private void loadEngineers() { /* engineer combo moved to checklistMain */ }

    private JCheckBox styledCheckbox(String text, Color fg) {
        JCheckBox cb = new JCheckBox(text);
        cb.setFont(new Font("Arial", Font.BOLD, 11));
        cb.setForeground(fg);
        cb.setBackground(new Color(36, 36, 42));
        cb.setFocusPainted(false);
        return cb;
    }

    private ImageIcon loadIcon(String name, int size) {
        try (java.io.InputStream is = getClass().getResourceAsStream(name)) {
            if (is == null) return null;
            byte[] bytes = is.readAllBytes();
            Image scaled = new ImageIcon(bytes).getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception ex) { return null; }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Checkpoint navigation
    // ─────────────────────────────────────────────────────────────────────

    private void loadCurrentCheckpoint() {
        if (currentRow >= rows.size()) { showCompletion(); return; }
        Object[] row        = rows.get(currentRow);
        String   checkpoint = (String) row[2];
        String   subproc    = (String) row[4];
        int      chkOrder   = (int)    row[0];

        txtInstruction.setText(checkpoint != null ? checkpoint : "(no checkpoint text)");
        lblSubProc.setText("  " + (subproc != null ? subproc : "") + "  .  Step " + chkOrder);
        setTitle(pTable + "  -  " + chkOrder + " / " + totalRows);
        lblProgress.setText(chkOrder + " / " + totalRows);

        // Pre-tick if this row was already verified (resume case)
        String v = (String) row[3];
        chkOK.setSelected("1".equals(v));
        chkReview.setSelected("2".equals(v));
    }

    private void advanceToNext() {
        if (!chkOK.isSelected() && !chkReview.isSelected()) {
            JOptionPane.showMessageDialog(this,
                    "Please mark the checkpoint as OK or REVIEW before continuing.",
                    "Action required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        saveCurrentRow(chkOK.isSelected() ? "1" : "2");
        if (currentRow + 1 < rows.size()) markStartOnRow(currentRow + 1);

        currentRow++;
        chkOK.setSelected(false);
        chkReview.setSelected(false);

        if (currentRow >= rows.size()) { showCompletion(); return; }
        loadCurrentCheckpoint();
    }

    /** Saves verified status + enddate for the current checkpoint.
     *  Uses preSelectedEngId (engineer chosen in the main frame). */
    private void saveCurrentRow(String statVal) {
        int chkOrder = (int) rows.get(currentRow)[0];
        // Use the engineer ID passed from the main frame
        int engId = preSelectedEngId;
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(
                "UPDATE `jobdata`.`" + pTable + "`"
                + " SET verified = '" + statVal + "', enddate = NOW(), engineer = " + engId
                + " WHERE chkorder = " + chkOrder);
            rows.get(currentRow)[3] = statVal; // update local cache
            if (rows.get(currentRow).length > 5) rows.get(currentRow)[5] = engId; // update engineer cache
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "saveCurrentRow failed at chkorder=" + chkOrder, ex);
        }
    }

    /** Sets startdate on the given row index if not already set. */
    private void markStartOnRow(int rowIdx) {
        if (rowIdx >= rows.size()) return;
        int chkOrder = (int) rows.get(rowIdx)[0];
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(
                "UPDATE `jobdata`.`" + pTable + "`"
                + " SET startdate = NOW()"
                + " WHERE chkorder = " + chkOrder + " AND startdate IS NULL");
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "markStartOnRow failed at chkorder=" + chkOrder, ex);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Completion + PDF
    // ─────────────────────────────────────────────────────────────────────

    private void showCompletion() {
        int choice = JOptionPane.showConfirmDialog(this,
                "All checkpoints completed!\n\nWould you like to generate a PDF report?",
                "Checklist Complete", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Save PDF Report");
            fc.setSelectedFile(new java.io.File(pTable + "_report.pdf"));
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files", "pdf"));

            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = fc.getSelectedFile().getAbsolutePath();
                if (!path.toLowerCase().endsWith(".pdf")) path += ".pdf";
                final String finalPath = path;

                new Thread(() -> {
                    try {
                        // pTable format: jobname_procId_cusId – extract job name
                        String[] parts   = pTable.split("_(?=[^_]+_[^_]+$)");
                        String   jobName = parts.length > 0 ? parts[0] : pTable;

                        PdfGenerator.generate(conn, pTable, jobName, procId, cusId, finalPath);

                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(null, "PDF saved:\n" + finalPath,
                                    "PDF Generated", JOptionPane.INFORMATION_MESSAGE);
                            try { Desktop.getDesktop().open(new java.io.File(finalPath)); }
                            catch (Exception ignore) {}
                        });
                    } catch (Exception ex) {
                        LOGGER.log(Level.SEVERE, "PDF generation failed", ex);
                        SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(null,
                                    "PDF generation failed:\n" + ex.getMessage(),
                                    "Error", JOptionPane.ERROR_MESSAGE));
                    }
                }).start();
            }
        }
        dispose();
    }
}
