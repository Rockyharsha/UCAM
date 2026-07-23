package mechecklist;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.Serializable;
import java.sql.*;
import java.util.*;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ME Checklist – main dialog window.
 *
 * Connects to MySQL (MYSQLSERVER/192.168.52.167). Full functionality requires live DB.
 * Run standalone via compile_and_run.bat / run.bat.
 * Integrate into UCAM: new checklistMain(Ucamv6.ucam_job.name())
 */
public class checklistMain extends JFrame implements Serializable {

    private static final long   serialVersionUID = 1L;
    private static final Logger LOGGER           = Logger.getLogger(checklistMain.class.getName());

    // ── DB ────────────────────────────────────────────────────────────────
    private Connection conn;

    // ── State ─────────────────────────────────────────────────────────────
    private int    cusId           = 0;
    private String defaultJob      = "";
    private String defaultJobPath  = "";  // full path from Ucamv6.ucam_job.path()
    private Frame  ucamParent      = null;  // UCAM parent frame (set when launched via UcamActions)

    // ── SAP ↔ Job auto-link: suppress cascading listeners during programmatic changes ──
    private boolean suppressSapListener = false;
    private boolean suppressJobListener = false;

    // ── Engineer lookup (parallel to cboEngineer items) ──────────────────
    private final List<Integer> engineerIdList = new ArrayList<>();

    // ── UI Components ─────────────────────────────────────────────────────
    private JComboBox<String> cboCustomer;
    private JComboBox<String> cboJob;
    private JComboBox<String> cboEngineer;
    private JTextField        txtSapCode;
    private JButton           btnBuild;
    private JButton           btnLoad;
    private JButton           btnClose;
    private JTabbedPane       tabs;

    // Tab 1 – Checklist
    private JTable tblProcess;
    private JTable tblSubProcess;

    // ─────────────────────────────────────────────────────────────────────
    // Constructors
    // ─────────────────────────────────────────────────────────────────────

    /** Standalone / no UCAM job pre-loaded. */
    public checklistMain() { this(null, ""); }

    /** @param loadedJobName job name from Ucamv6.ucam_job.name(), or "" standalone */
    public checklistMain(String loadedJobName) { this(null, loadedJobName); }

    /** Used by UcamActions - passes the UCAM parent frame for hide/show support. */
    public checklistMain(Frame ucamParentFrame) { this(ucamParentFrame, ""); }

    /**
     * @param ucamParentFrame UCAM host frame (may be null for standalone)
     * @param loadedJobName   job name pre-loaded from UCAM, or "" standalone
     */
    public checklistMain(Frame ucamParentFrame, String loadedJobName) {
        super("ME Checklist");
        this.ucamParent = ucamParentFrame;
        this.defaultJob = loadedJobName;

        // ── Try to read full job path from UCAM (Ucamv6.ucam_job.path()) ──
        // Wrapped in reflection so it compiles standalone without UCAM on classpath.
        if (ucamParentFrame != null) {
            try {
                Class<?>  jobClass  = Class.forName("com.barco.ets.ucam.hypertool.Ucamv6");
                Object    ucam_job  = jobClass.getField("ucam_job").get(null);
                java.lang.reflect.Method pathMethod = ucam_job.getClass().getMethod("path");
                Object result = pathMethod.invoke(ucam_job);
                if (result != null) {
                    this.defaultJobPath = result.toString();
                    // Extract folder name = last component of path
                    File pathFile = new File(this.defaultJobPath);
                    if (this.defaultJob.isEmpty()) this.defaultJob = pathFile.getName();
                    LOGGER.info("UCAM job path: " + this.defaultJobPath);
                }
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Could not read Ucamv6.ucam_job.path() – standalone mode", ex);
            }
        }

        try {
            conn = DBConnection.getConnection();
            LOGGER.info("DB connected - LIVE MODE");
        } catch (Exception ex) {
            LOGGER.severe("DB connection failed: " + ex.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Cannot connect to database.\nPlease check server connection and try again.\n\n"
                    + ex.getMessage(),
                    "Connection Failed", JOptionPane.ERROR_MESSAGE);
        }

        buildUI();
        pack();
        setMinimumSize(new Dimension(820, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        try {
            loadCustomers();
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error loading customers", ex);
        }

        setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────
    // UI Construction
    // ─────────────────────────────────────────────────────────────────────

    private void buildUI() {
        getContentPane().setBackground(new Color(240, 242, 245));

        tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 12));
        tabs.addTab("CHECKLIST", buildChecklistTab());
        tabs.addTab("ADMIN",     buildAdminTab());

        JPanel root = new JPanel(new BorderLayout(4, 4));
        root.setBorder(new EmptyBorder(8, 8, 8, 8));
        root.setBackground(new Color(240, 242, 245));
        root.add(createTopBar(), BorderLayout.NORTH);
        root.add(tabs,           BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setBackground(new Color(50, 54, 62));
        bar.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        cboCustomer = new JComboBox<>();
        cboCustomer.setFont(new Font("Arial", Font.PLAIN, 12));
        cboCustomer.setPreferredSize(new Dimension(150, 26));

        cboJob = new JComboBox<>();
        cboJob.setFont(new Font("Arial", Font.PLAIN, 12));
        cboJob.setPreferredSize(new Dimension(170, 26));

        // ── Engineer selector (in main frame) ────────────────────────────
        cboEngineer = new JComboBox<>();
        cboEngineer.setFont(new Font("Arial", Font.PLAIN, 12));
        cboEngineer.setPreferredSize(new Dimension(140, 26));
        loadEngineers();

        // ── SAP Code field ───────────────────────────────────────────────
        txtSapCode = new JTextField();
        txtSapCode.setFont(new Font("Arial", Font.PLAIN, 12));
        txtSapCode.setPreferredSize(new Dimension(110, 26));
        txtSapCode.setToolTipText("Enter unique SAP Code for this job (used as table identifier)");

        btnBuild = createToolButton("Build Checklist", new Color(46, 125, 50));
        btnLoad  = createToolButton("Load Checklist",  new Color(21, 101, 192));
        btnClose = createToolButton("Close",           new Color(183, 28, 28));

        bar.add(styledLabel("Customer:"));
        bar.add(cboCustomer);
        bar.add(Box.createHorizontalStrut(4));
        bar.add(styledLabel("Job:"));
        bar.add(cboJob);
        bar.add(Box.createHorizontalStrut(4));
        bar.add(styledLabel("SAP Code:"));
        bar.add(txtSapCode);
        bar.add(Box.createHorizontalStrut(4));
        bar.add(styledLabel("Engineer:"));
        bar.add(cboEngineer);
        bar.add(Box.createHorizontalStrut(8));
        bar.add(btnBuild);
        bar.add(btnLoad);
        bar.add(btnClose);

        // ── Listeners ────────────────────────────────────────────────────
        cboCustomer.addItemListener(evt -> {
            if (evt.getStateChange() == ItemEvent.SELECTED) {
                try { loadJobs(evt.getItem().toString()); }
                catch (Exception ex) { LOGGER.log(Level.SEVERE, "loadJobs failed", ex); }
            }
        });

        cboJob.addItemListener(evt -> {
            if (suppressJobListener) return;
            if (evt.getStateChange() == ItemEvent.SELECTED && cboCustomer.getSelectedIndex() > -1) {
                try {
                    String selected = evt.getItem().toString();
                    // Extract the actual job folder name (after "/" separator if month prefix present)
                    String folderName = selected.contains(" / ") ? selected.split(" / ", 2)[1] : selected;
                    loadProcess(cboCustomer.getSelectedItem().toString(), folderName);
                    loadDefaults();
                    // Auto-fill SAP code from jobvar.job_folder_map
                    autoFillSapFromFolder(folderName);
                } catch (Exception ex) { LOGGER.log(Level.SEVERE, "loadProcess failed", ex); }
            }
        });

        // ── SAP Code: auto-select job when a known SAP code is typed ─────
        txtSapCode.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                if (!suppressSapListener) autoSelectJobFromSap();
            }
        });
        txtSapCode.addActionListener(e -> { if (!suppressSapListener) autoSelectJobFromSap(); });

        btnBuild.addActionListener(evt -> {
            if (tblProcess.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(this, "Please select a Process row first.",
                        "Nothing selected", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String sap = txtSapCode.getText().trim();
            if (sap.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a SAP Code before building.",
                        "SAP Code required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            new Thread(() -> {
                try {
                    buildChecklist();
                    SwingUtilities.invokeLater(() -> {
                        try { loadDefaults(); }
                        catch (SQLException e) { LOGGER.log(Level.SEVERE, "loadDefaults", e); }
                    });
                } catch (SQLException ex) {
                    LOGGER.log(Level.SEVERE, "buildChecklist failed", ex);
                    SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this, "Build failed:\n" + ex.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE));
                }
            }).start();
        });

        btnLoad.addActionListener(evt -> {
            String jn = cboJob.getSelectedItem() == null ? "" : cboJob.getSelectedItem().toString();
            if (jn.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a Customer and Job first.",
                        "Nothing selected", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String sap = txtSapCode.getText().trim();
            if (sap.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter the SAP Code for this job.",
                        "SAP Code required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (tblProcess.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No processes found. Please build a checklist first.",
                        "Nothing to load", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Auto-select the first process row if none is explicitly selected
            if (tblProcess.getSelectedRow() < 0) {
                tblProcess.setRowSelectionInterval(0, 0);
                try { loadSubprocess(Integer.parseInt(tblProcess.getValueAt(0, 0).toString())); }
                catch (Exception ex) { LOGGER.log(Level.WARNING, "auto-select process failed", ex); }
            }
            openOnlineViewer();
        });

        btnClose.addActionListener(evt -> dispose());
        return bar;
    }

    /** Populates cboEngineer from ucam.emplyoee filtered to Engineering dept (dept='engg'). */
    private void loadEngineers() {
        engineerIdList.clear();
        cboEngineer.removeAllItems();
        if (conn == null) return;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT idemplyoee, full_name FROM ucam.emplyoee"
                     + " WHERE dept = 'engg' AND active = 1"
                     + " ORDER BY full_name")) {
            while (rs.next()) {
                cboEngineer.addItem(rs.getString("full_name"));
                engineerIdList.add(rs.getInt("idemplyoee"));
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "loadEngineers failed", ex);
        }
    }

    private JButton createToolButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        btn.addMouseListener(new MouseAdapter() {
            final Color n = bg, h = bg.darker();
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(h); btn.repaint(); }
            @Override public void mouseExited (MouseEvent e) { btn.setBackground(n); btn.repaint(); }
        });
        return btn;
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Arial", Font.BOLD, 12));
        return l;
    }

    // ── CHECKLIST TAB ────────────────────────────────────────────────────

    private JPanel buildChecklistTab() {
        String[] pc = {"-", "Process", "Start Date", "End Date", "Engineer", "Status"};
        DefaultTableModel pm = new DefaultTableModel(new Object[0][], pc) {
            final Class<?>[] t = {Integer.class, String.class, String.class, String.class, String.class, String.class};
            final boolean[]  e = {false, false, false, false, false, false};
            @Override public Class<?> getColumnClass(int c)        { return t[c]; }
            @Override public boolean  isCellEditable(int r, int c) { return e[c]; }
        };
        tblProcess = new JTable(pm);
        tblProcess.setFont(new Font("Arial Unicode MS", Font.PLAIN, 13));
        tblProcess.setRowHeight(24);
        tblProcess.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblProcess.setGridColor(new Color(200, 200, 210));
        styleHeader(tblProcess);
        int[] pw = {30, 140, 145, 145, 130, 115};
        for (int i = 0; i < pw.length; i++)
            tblProcess.getColumnModel().getColumn(i).setPreferredWidth(pw[i]);

        tblProcess.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override public void valueChanged(ListSelectionEvent e) {
                if (e.getValueIsAdjusting()) return;
                int row = tblProcess.getSelectedRow();
                if (row < 0) return;
                try {
                    int pid = Integer.parseInt(tblProcess.getValueAt(row, 0).toString());
                    loadSubprocess(pid);
                    loadsubDefaults();
                } catch (Exception ex) { LOGGER.log(Level.SEVERE, "loadSubprocess", ex); }
            }
        });

        JScrollPane spP = new JScrollPane(tblProcess);
        spP.setBorder(titledBorder("Processes"));
        spP.setPreferredSize(new Dimension(800, 135));

        String[] sc = {"-", "ID", "SubProcess", "Description"};
        DefaultTableModel sm = new DefaultTableModel(new Object[0][], sc) {
            final Class<?>[] t = {Boolean.class, Integer.class, String.class, String.class};
            final boolean[]  e = {true, false, false, false};
            @Override public Class<?> getColumnClass(int c)        { return t[c]; }
            @Override public boolean  isCellEditable(int r, int c) { return e[c]; }
        };

        tblSubProcess = new JTable(sm);
        tblSubProcess.setFont(new Font("Arial Unicode MS", Font.PLAIN, 12));
        tblSubProcess.setRowHeight(22);
        tblSubProcess.setGridColor(new Color(200, 200, 210));
        styleHeader(tblSubProcess);

        tblSubProcess.getColumnModel().getColumn(0).setPreferredWidth(30);
        tblSubProcess.getColumnModel().getColumn(1).setMinWidth(0);
        tblSubProcess.getColumnModel().getColumn(1).setMaxWidth(0);
        tblSubProcess.getColumnModel().getColumn(1).setWidth(0);
        tblSubProcess.getColumnModel().getColumn(2).setPreferredWidth(190);
        tblSubProcess.getColumnModel().getColumn(3).setPreferredWidth(570);

        // Tint checked rows light green
        DefaultTableCellRenderer rowTintRenderer = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    boolean checked = Boolean.TRUE.equals(table.getValueAt(row, 0));
                    setBackground(checked ? new Color(232, 245, 233) : Color.WHITE);
                    setForeground(checked ? new Color(27, 94, 32)    : Color.DARK_GRAY);
                }
                return this;
            }
        };
        tblSubProcess.getColumnModel().getColumn(2).setCellRenderer(rowTintRenderer);
        tblSubProcess.getColumnModel().getColumn(3).setCellRenderer(rowTintRenderer);

        JScrollPane spS = new JScrollPane(tblSubProcess);
        spS.setBorder(titledBorder("SubProcesses  (check to include in checklist)"));

        JPanel tab = new JPanel(new BorderLayout(6, 6));
        tab.setBackground(new Color(240, 242, 245));
        tab.setBorder(new EmptyBorder(6, 6, 6, 6));
        tab.add(spP, BorderLayout.NORTH);
        tab.add(spS, BorderLayout.CENTER);
        return tab;
    }

    private JPanel buildAdminTab() {
        JPanel tab = new JPanel(new BorderLayout());
        tab.setBackground(new Color(240, 242, 245));
        JLabel lbl = new JLabel("Admin features coming soon.", JLabel.CENTER);
        lbl.setFont(new Font("Arial", Font.ITALIC, 14));
        lbl.setForeground(new Color(100, 100, 110));
        tab.add(lbl, BorderLayout.CENTER);
        return tab;
    }

    private void styleHeader(JTable t) {
        final Color hdrBg = new Color(70, 90, 120);
        t.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        t.getTableHeader().setBackground(hdrBg);
        t.getTableHeader().setForeground(Color.WHITE);
        // Force custom renderer so the L&F cannot override header colours
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);
                lbl.setBackground(hdrBg);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Arial", Font.BOLD, 12));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(90, 110, 140)),
                        BorderFactory.createEmptyBorder(4, 6, 4, 6)));
                return lbl;
            }
        });
    }

    private TitledBorder titledBorder(String title) {
        TitledBorder b = BorderFactory.createTitledBorder(title);
        b.setTitleFont(new Font("Arial", Font.BOLD, 11));
        b.setTitleColor(new Color(50, 60, 80));
        return b;
    }

    // ─────────────────────────────────────────────────────────────────────
    // DB Loaders
    // ─────────────────────────────────────────────────────────────────────

    private void loadCustomers() throws Exception {
        cboCustomer.removeAllItems();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT customer FROM ucam.customers WHERE stat = '1' ORDER BY customer")) {
            while (rs.next()) cboCustomer.addItem(rs.getString("customer"));
        }
    }

    private void loadJobs(String customer) throws Exception {
        cboJob.removeAllItems();

        // ── Resolve customer ID first ─────────────────────────────────────
        int cid = 0;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT idcustomers FROM ucam.customers WHERE customer = ? LIMIT 1")) {
            ps.setString(1, customer);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) cid = rs.getInt("idcustomers");
            }
        }
        if (cid == 0) {
            LOGGER.warning("loadJobs: customer not found in ucam.customers: '" + customer + "'");
            return;
        }

        // ── If launched from UCAM, register the current job into job_folder_map ──
        // Jobs live on 3 different drives (single-side / double-side / multi-layer),
        // so there is no single root path to scan. Instead we record every job that
        // UCAM opens into job_folder_map and populate the dropdown from that history.
        if (!defaultJob.isEmpty() && !defaultJobPath.isEmpty()) {
            ensureJobFolderMapTable();
            try (PreparedStatement ps2 = conn.prepareStatement(
                    "INSERT INTO `jobvar`.`job_folder_map`"
                    + " (sap_code, job_folder, job_path, customer_id)"
                    + " VALUES (?, ?, ?, ?)"
                    + " ON DUPLICATE KEY UPDATE"
                    + "  job_folder=VALUES(job_folder),"
                    + "  job_path=VALUES(job_path),"
                    + "  customer_id=VALUES(customer_id)")) {
                String sapCode = txtSapCode != null ? txtSapCode.getText().trim() : "";
                ps2.setString(1, sapCode.isEmpty() ? defaultJob : sapCode); // sap_code or folder as key
                ps2.setString(2, defaultJob);
                ps2.setString(3, defaultJobPath);
                ps2.setInt(4, cid);
                ps2.executeUpdate();
                LOGGER.info("loadJobs: registered UCAM job '" + defaultJob + "' -> " + defaultJobPath);
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "loadJobs: could not register UCAM job in job_folder_map", ex);
            }
        }

        // ── Populate dropdown from DB history ────────────────────────────
        ensureJobFolderMapTable();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT DISTINCT job_folder FROM `jobvar`.`job_folder_map`"
                + " WHERE customer_id = ?"
                + " ORDER BY updated_at DESC")) {
            ps.setInt(1, cid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String folder = rs.getString("job_folder");
                    if (folder != null && !folder.isEmpty()) cboJob.addItem(folder);
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "loadJobs: could not load job history from job_folder_map", ex);
        }

        // ── Auto-select the job that is currently open in UCAM ───────────
        if (!defaultJob.isEmpty()) {
            for (int i = 0; i < cboJob.getItemCount(); i++) {
                if (defaultJob.equals(cboJob.getItemAt(i))) {
                    cboJob.setSelectedIndex(i);
                    LOGGER.info("loadJobs: auto-selected job: " + defaultJob);
                    break;
                }
            }
        }
    }

    private void loadProcess(String customer, String jobname) throws SQLException {
        clearTable(tblProcess);
        clearTable(tblSubProcess);
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT idcustomers FROM ucam.customers WHERE customer = '" + customer + "' LIMIT 1")) {
            if (rs.next()) cusId = rs.getInt("idcustomers");
        }
        DefaultTableModel m = (DefaultTableModel) tblProcess.getModel();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM `" + cusId + "`.process")) {
            while (rs.next()) {
                int pid = rs.getInt("idprocess");
                try (Statement s2 = conn.createStatement();
                     ResultSet r2 = s2.executeQuery(
                             "SELECT process FROM ucam.process WHERE idprocess='" + pid + "' LIMIT 1")) {
                    if (r2.next()) m.addRow(new Object[]{pid, r2.getString("process"), "", "", "", ""});
                }
            }
        }
        // Use SAP code for table-name check if available, fall back to jobname
        String sapCode = txtSapCode != null ? txtSapCode.getText().trim() : "";
        String tableKey = sapCode.isEmpty() ? jobname : sapCode;
        if (DBConnection.tableExists(conn, tableKey + "_4_" + cusId))
            m.addRow(new Object[]{"4", "quality", "", "", "", ""});
    }

    // ── SAP ↔ Job auto-link helpers ──────────────────────────────────────

    /**
     * When a job folder is selected in cboJob, look up jobvar.job_folder_map
     * to find if a SAP code is already saved for that folder name.
     * Auto-fills txtSapCode without triggering the SAP listener.
     */
    private void autoFillSapFromFolder(String folderName) {
        if (conn == null || folderName == null || folderName.isEmpty()) return;
        ensureJobFolderMapTable();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT sap_code FROM jobvar.job_folder_map WHERE job_folder = ? LIMIT 1")) {
            ps.setString(1, folderName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String sap = rs.getString("sap_code");
                    if (sap != null && !sap.isEmpty()) {
                        suppressSapListener = true;
                        txtSapCode.setText(sap);
                        suppressSapListener = false;
                        LOGGER.info("SAP auto-filled: " + sap + " for folder: " + folderName);
                    }
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "autoFillSapFromFolder failed", ex);
        }
    }

    /**
     * When the user types/pastes a SAP code and leaves the field (focus-lost or Enter),
     * look up jobvar.job_folder_map to find the saved job folder, auto-select it in cboJob,
     * AND reload the process table so it reflects the correct job.
     */
    private void autoSelectJobFromSap() {
        if (conn == null) return;
        String sap = txtSapCode.getText().trim();
        if (sap.isEmpty()) return;
        ensureJobFolderMapTable();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT job_folder FROM jobvar.job_folder_map WHERE sap_code = ? LIMIT 1")) {
            ps.setString(1, sap);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String folder = rs.getString("job_folder");
                    if (folder != null && !folder.isEmpty()) {
                        // Find matching item in cboJob (may be "MMM-yy / folder" or plain "folder")
                        suppressJobListener = true;
                        int matchIdx = -1;
                        for (int i = 0; i < cboJob.getItemCount(); i++) {
                            String item = cboJob.getItemAt(i);
                            if (item.equals(folder) || item.endsWith(" / " + folder)) {
                                cboJob.setSelectedIndex(i);
                                matchIdx = i;
                                LOGGER.info("Job auto-selected: " + item + " for SAP: " + sap);
                                break;
                            }
                        }
                        suppressJobListener = false;
                        // ── Fix: reload process table after programmatic job selection ──
                        if (matchIdx >= 0 && cboCustomer.getSelectedItem() != null) {
                            try {
                                loadProcess(cboCustomer.getSelectedItem().toString(), folder);
                                loadDefaults();
                            } catch (Exception ex) {
                                LOGGER.log(Level.SEVERE, "loadProcess after SAP auto-select failed", ex);
                            }
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "autoSelectJobFromSap failed", ex);
        }
    }

    /**
     * Creates jobvar.job_folder_map if it doesn't exist.
     * Schema: sap_code (PK), job_folder, job_path, customer_id, updated_at.
     */
    private void ensureJobFolderMapTable() {
        if (conn == null) return;
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS `jobvar`.`job_folder_map` ("
                + "  `sap_code`    VARCHAR(100) NOT NULL,"
                + "  `job_folder`  VARCHAR(255) NOT NULL DEFAULT '',"
                + "  `job_path`    VARCHAR(512) NOT NULL DEFAULT '',"
                + "  `customer_id` INT          NOT NULL DEFAULT 0,"
                + "  `updated_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP"
                + "               ON UPDATE CURRENT_TIMESTAMP,"
                + "  PRIMARY KEY (`sap_code`)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=latin1");
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "ensureJobFolderMapTable failed", ex);
        }
    }

    /**
     * Saves (or updates) the job path and folder mapping for the given SAP code.
     * Persists:
     *   1. jobvar.job_folder_map row  – global lookup
     *   2. A key-value row in jobvar.<sapCode>  – per-job store (compatible with existing schema)
     */
    private void saveJobPathToDb(String sapCode, String jobFolder, String fullJobPath) {
        if (conn == null || sapCode == null || sapCode.isEmpty()) return;
        ensureJobFolderMapTable();
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO `jobvar`.`job_folder_map`"
                + " (sap_code, job_folder, job_path, customer_id)"
                + " VALUES (?, ?, ?, ?)"
                + " ON DUPLICATE KEY UPDATE"
                + "  job_folder=VALUES(job_folder),"
                + "  job_path=VALUES(job_path),"
                + "  customer_id=VALUES(customer_id)")) {
            ps.setString(1, sapCode);
            ps.setString(2, jobFolder);
            ps.setString(3, fullJobPath);
            ps.setInt(4, cusId);
            ps.executeUpdate();
            LOGGER.info("job_folder_map saved: SAP=" + sapCode + " folder=" + jobFolder);
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "saveJobPathToDb (job_folder_map) failed", ex);
        }
        // Also store as key-value rows inside the SAP's own jobvar table
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("INSERT INTO `jobvar`.`" + sapCode + "` (name, value) VALUES ('job_folder','"
                    + jobFolder.replace("'", "''") + "')"
                    + " ON DUPLICATE KEY UPDATE value=VALUES(value)");
            st.executeUpdate("INSERT INTO `jobvar`.`" + sapCode + "` (name, value) VALUES ('job_path','"
                    + fullJobPath.replace("\\", "/").replace("'", "''") + "')"
                    + " ON DUPLICATE KEY UPDATE value=VALUES(value)");
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "saveJobPathToDb (jobvar.<sap>) failed", ex);
        }
    }

    private void loadSubprocess(int procId) throws SQLException {
        clearTable(tblSubProcess);
        DefaultTableModel m = (DefaultTableModel) tblSubProcess.getModel();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT * FROM `" + cusId + "`.`subproc` WHERE idprocess='" + procId + "' ORDER BY sorder ASC")) {
            while (rs.next()) {
                boolean en  = rs.getInt("stat") == 1;
                int     sid = rs.getInt("idsubproc");
                try (Statement s2 = conn.createStatement();
                     ResultSet r2 = s2.executeQuery(
                             "SELECT * FROM ucam.subproc WHERE idsubproc='" + sid + "' LIMIT 1")) {
                    if (r2.next())
                        m.addRow(new Object[]{en, r2.getInt("idsubproc"),
                                              r2.getString("subproc"), r2.getString("subprocDesc")});
                }
            }
        }
    }

    public void loadDefaults() throws SQLException {
        int    n       = tblProcess.getRowCount();
        // Use SAP code as table key if provided, otherwise fall back to job name
        String sapCode = txtSapCode.getText().trim();
        String tableKey = sapCode.isEmpty()
                ? (cboJob.getSelectedItem() == null ? "" : cboJob.getSelectedItem().toString())
                : sapCode;
        for (int i = 0; i < n; i++) {
            int    pid = Integer.parseInt(tblProcess.getValueAt(i, 0).toString());
            String tbl = tableKey + "_" + pid + "_" + cusId;
            if (!DBConnection.tableExists(conn, tbl)) {
                tblProcess.setValueAt("BuildChecklist", i, 5); continue;
            }
            Object sd = null, ed = null;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT startdate FROM `jobdata`.`" + tbl + "` ORDER BY chkorder ASC LIMIT 1")) {
                if (rs.next()) {
                    sd = rs.getTimestamp("startdate");
                    tblProcess.setValueAt(sd != null ? sd.toString() : "", i, 2);
                }
            }
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT enddate, engineer FROM `jobdata`.`" + tbl + "` ORDER BY chkorder DESC LIMIT 1")) {
                if (rs.next()) {
                    ed = rs.getTimestamp("enddate");
                    tblProcess.setValueAt(ed != null ? ed.toString() : "", i, 3);
                    int eid = rs.getInt("engineer");
                    // Auto-select this engineer in the main frame combo
                    if (eid > 0) {
                        int idx = engineerIdList.indexOf(eid);
                        if (idx >= 0) cboEngineer.setSelectedIndex(idx);
                    }
                    try (Statement s2 = conn.createStatement();
                         ResultSet r2 = s2.executeQuery(
                                 "SELECT full_name FROM ucam.emplyoee WHERE idemplyoee='" + eid + "' LIMIT 1")) {
                        if (r2.next()) tblProcess.setValueAt(r2.getString("full_name"), i, 4);
                    }
                }
            }
            if      (sd == null && ed == null) tblProcess.setValueAt("Pending",    i, 5);
            else if (sd != null && ed == null) tblProcess.setValueAt("InProgress", i, 5);
            else if (sd != null)               tblProcess.setValueAt("Completed",  i, 5);
            tblProcess.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
        }
        tblProcess.repaint();
    }

    public void loadsubDefaults() throws SQLException {
        int row = tblProcess.getSelectedRow();
        if (row < 0) return;
        int    pid = Integer.parseInt(tblProcess.getValueAt(row, 0).toString());
        // Use SAP code as table key if provided
        String sapCode  = txtSapCode.getText().trim();
        String tableKey = sapCode.isEmpty()
                ? (cboJob.getSelectedItem() == null ? "" : cboJob.getSelectedItem().toString())
                : sapCode;
        String tbl = tableKey + "_" + pid + "_" + cusId;
        if (!DBConnection.tableExists(conn, tbl)) return;
        Set<String> done = new LinkedHashSet<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT idsubproc FROM `jobdata`.`" + tbl + "` ORDER BY chkorder ASC")) {
            while (rs.next()) done.add(String.valueOf(rs.getInt("idsubproc")));
        }
        DefaultTableModel m = (DefaultTableModel) tblSubProcess.getModel();
        int rows = m.getRowCount();
        for (int i = 0; i < rows; i++) m.setValueAt(false, i, 0);
        for (String sid : done) {
            int v = Integer.parseInt(sid);
            for (int i = 0; i < rows; i++)
                if (Integer.parseInt(m.getValueAt(i, 1).toString()) == v)
                    m.setValueAt(true, i, 0);
        }
        tblSubProcess.repaint();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Build Checklist
    // ─────────────────────────────────────────────────────────────────────

    private void buildChecklist() throws SQLException {
        String selectedItem = cboJob.getSelectedItem().toString();
        // Extract actual folder name (strip "MMM-yy / " prefix if present)
        String jn = selectedItem.contains(" / ") ? selectedItem.split(" / ", 2)[1] : selectedItem;
        String sapCode = txtSapCode.getText().trim();
        // Use SAP code as the unique table identifier
        String tableKey = sapCode.isEmpty() ? jn : sapCode;
        int    pid = Integer.parseInt(tblProcess.getValueAt(tblProcess.getSelectedRow(), 0).toString());
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS `jobvar`.`" + tableKey + "` LIKE templates.jobvar");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS `jobqc`.`" + tableKey + "` LIKE templates.jobqc");
        }
        // ── Save job path mapping to DB ───────────────────────────────────
        if (!sapCode.isEmpty()) {
            // Resolve the full filesystem path of this job folder
            String fullJobPath = resolveJobFolderPath(jn);
            saveJobPathToDb(sapCode, jn, fullJobPath);
        }
        String dt = tableKey + "_" + pid + "_" + cusId;
        if (DBConnection.tableExists(conn, dt)) {
            Object[] opts = {"Rebuild", "Cancel"};
            if (JOptionPane.showOptionDialog(this,
                    "Checklist already exists.\nRebuild it?\n(Existing data will be backed up as a versioned table.)",
                    "Rebuild?",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opts, opts[1]) != 0) return;
            // Rename to versioned backup (e.g. dt_v1, dt_v2) instead of dropping
            final String backup = getNextVersionedTableName(dt);
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("RENAME TABLE `jobdata`.`" + dt + "` TO `jobdata`.`" + backup + "`");
            }
            SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(this,
                        "Previous checklist backed up as:\n" + backup,
                        "Backup Created", JOptionPane.INFORMATION_MESSAGE));
        }
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE `jobdata`.`" + dt + "` LIKE templates.checklist");
        }
        DefaultTableModel m   = (DefaultTableModel) tblSubProcess.getModel();
        int               ord = 1;
        for (int i = 0; i < m.getRowCount(); i++) {
            if (!Boolean.TRUE.equals(m.getValueAt(i, 0))) continue;
            int sid = Integer.parseInt(m.getValueAt(i, 1).toString());
            final int fi = i;
            SwingUtilities.invokeLater(() -> tblSubProcess.setRowSelectionInterval(fi, fi));
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT * FROM `" + cusId + "`.`checklist` WHERE subproc='" + sid + "' ORDER BY chkorder ASC")) {
                while (rs.next()) {
                    try (Statement s2 = conn.createStatement()) {
                        s2.executeUpdate("INSERT INTO `jobdata`.`" + dt + "` (idchecklist,chkorder,idsubproc) VALUES ("
                                + "'" + rs.getInt("idchecklist") + "','" + ord + "','" + rs.getInt("subproc") + "')");
                    }
                    ord++;
                }
            }
        }
        final int total = ord - 1;
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(this, "Checklist built! (" + total + " items)",
                    "Done", JOptionPane.INFORMATION_MESSAGE));
    }

    // ─────────────────────────────────────────────────────────────────────
    // Online viewer
    // ─────────────────────────────────────────────────────────────────────

    private void openOnlineViewer() {
        int    row     = tblProcess.getSelectedRow();
        String sapCode = txtSapCode.getText().trim();
        String jn      = cboJob.getSelectedItem().toString();
        // Use SAP code as table key; fall back to job name if blank
        String tableKey = sapCode.isEmpty() ? jn : sapCode;
        String procId   = tblProcess.getValueAt(row, 0).toString();
        String pTable   = tableKey + "_" + procId + "_" + cusId;

        // Resolve currently selected engineer ID
        int selEngId = (!engineerIdList.isEmpty() && cboEngineer.getSelectedIndex() >= 0)
                ? engineerIdList.get(cboEngineer.getSelectedIndex()) : 0;

        // Hide the main checklist window while the viewer is active
        setVisible(false);

        online viewer = new online(this, pTable, procId, String.valueOf(cusId), conn, selEngId);

        // Restore main frame and refresh Status column when viewer closes
        viewer.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                setVisible(true);
                toFront();
                SwingUtilities.invokeLater(() -> {
                    try { loadDefaults(); }
                    catch (SQLException ex) { LOGGER.log(Level.SEVERE, "loadDefaults after viewer close", ex); }
                });
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────

    private static void clearTable(JTable t) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        while (m.getRowCount() > 0) m.removeRow(0);
    }

    private List<String> findFoldersInDirectory(String path) {
        File[] entries = new File(path).listFiles(File::isDirectory);
        List<String> res = new ArrayList<>();
        if (entries != null) for (File f : entries) res.add(f.getName());
        return res;
    }

    /**
     * Resolves the full filesystem path for a given job folder name by looking it up
     * under the currently selected customer's root path (all month subdirs).
     * Returns the path string, or empty string if not found.
     */
    private String resolveJobFolderPath(String folderName) {
        if (cboCustomer.getSelectedItem() == null || conn == null) return "";
        String jPath = null;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT path FROM ucam.customers WHERE customer = '"
                     + cboCustomer.getSelectedItem().toString() + "' LIMIT 1")) {
            if (rs.next()) jPath = rs.getString("path");
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "resolveJobFolderPath: could not get customer path", ex);
        }
        if (jPath == null) return "";
        File root = new File(jPath);
        // Search in month subdirectories
        File[] monthDirs = root.listFiles(File::isDirectory);
        if (monthDirs != null) {
            for (File monthDir : monthDirs) {
                File jobDir = new File(monthDir, folderName);
                if (jobDir.exists() && jobDir.isDirectory()) return jobDir.getAbsolutePath();
            }
        }
        // Fallback: direct child of root
        File direct = new File(root, folderName);
        if (direct.exists()) return direct.getAbsolutePath();
        return "";
    }

    /**
     * Returns the next unused versioned backup table name.
     * E.g. if "name_v1" exists, returns "name_v2", and so on.
     */
    private String getNextVersionedTableName(String baseName) {
        int v = 1;
        while (DBConnection.tableExists(conn, baseName + "_v" + v)) v++;
        return baseName + "_v" + v;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Status cell renderer
    // ─────────────────────────────────────────────────────────────────────

    static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            if (!isSelected) {
                String v = value == null ? "" : value.toString();
                switch (v) {
                    case "Pending":    c.setBackground(new Color(255, 165, 0));   c.setForeground(Color.BLACK); break;
                    case "InProgress": c.setBackground(new Color(255, 220, 50));  c.setForeground(Color.BLACK); break;
                    case "Completed":  c.setBackground(new Color(102, 187, 106)); c.setForeground(Color.BLACK); break;
                    default:           c.setBackground(Color.WHITE); c.setForeground(Color.DARK_GRAY); break;
                }
            }
            return c;
        }
    }
}
