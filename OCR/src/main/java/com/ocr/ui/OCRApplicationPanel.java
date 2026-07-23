package com.ocr.ui;

import com.ocr.models.ExtractionResult;
import com.ocr.models.ExtractedField;
import com.ocr.models.FieldDefinition;
import com.ocr.models.ExtractionRule;
import com.ocr.extraction.TextExtractor;
import com.ocr.matching.FieldMatcher;
import com.ocr.integration.OCRIntegrationWithDefaults;
import com.ocr.integration.DBService;
import com.ocr.config.AppConfig;
import com.ocr.mapping.ExcelFieldLoader;
import com.ocr.mapping.FieldMapper;
import com.ocr.export.ExportUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.logging.Logger;

/**
 * Main UI Panel for OCR Application
 */
public class OCRApplicationPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(OCRApplicationPanel.class.getName());
    
    // UI Components
    private JTextArea rawTextArea;
    private JTable resultsTable;
    private JTable rulesTable;
    private JLabel selectedFileLabel;
    private JButton uploadButton;
    private JButton extractButton;
    private JButton highlightButton;
    private JButton exportCSVButton;
    private JButton exportJSONButton;
    private JButton loadRulesButton;
    private JButton saveToDbButton;
    private JButton triggerIquoteButton;
    private JRadioButton singleOutputModeButton;
    private JRadioButton separateOutputModeButton;
    private JComboBox<String> documentSelector;

    // Hierarchical file-selection dropdowns (Task 1)
    private JComboBox<String> customerCombo;
    private JComboBox<String> yearCombo;
    private JComboBox<String> dateCombo;
    private JComboBox<String> partNoCombo;
    private JComboBox<String> pdfCombo;
    /** Base folder that holds all customer sub-directories. Adjust to match server mount. */
    private static final String BASE_PDF_FOLDER = AppConfig.get("pdf.base.folder", "\\\\192.168.52.121\\sales _ engg data");
    /** Tracks the full path of the PDF currently selected via the hierarchical dropdowns. */
    private String selectedPdfPath = null;
    
    // Services (new architecture)
    private TextExtractor textExtractor;
    private List<ExtractionRule> extractionRules;
    private List<String> expectedFieldNames;
    private ExtractionResult lastExtractionResult;
    private List<ExtractionResult> lastExtractionResults;
    private List<File> selectedFiles;
    
    public OCRApplicationPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Initialize new extraction/matching pipeline
        this.extractionRules = new ArrayList<>();
        this.expectedFieldNames = new ArrayList<>();
        
        // Initialize UI
        initializeComponents();
        layoutComponents();
        attachEventHandlers();
        
        // Load field definitions and initialize services
        loadFieldDefinitions();
        
        LOGGER.info("OCR Application UI initialized");
    }
    
    /**
     * Initialize all UI components
     */
    private void initializeComponents() {
        // File Selection
        uploadButton = new JButton("\uD83D\uDCC1 Select PDF File");
        selectedFileLabel = new JLabel("No file selected");
        
        // Extraction Controls
        extractButton = new JButton("\uD83D\uDD0D Extract & Analyze");
        extractButton.setEnabled(false);
        
        highlightButton = new JButton("\u2B50 Highlight Keywords");
        highlightButton.setEnabled(false);
        
        // Rules Management (backend only)
        // loadRulesButton = new JButton("\uD83D\uDCCB Load Rules from File"); // removed from UI

        // Export mode chooser (single combined output vs separate per PDF)
        singleOutputModeButton = new JRadioButton("Single Combined Output", true);
        separateOutputModeButton = new JRadioButton("Separate files per PDF");
        ButtonGroup outputModeGroup = new ButtonGroup();
        outputModeGroup.add(singleOutputModeButton);
        outputModeGroup.add(separateOutputModeButton);

        // Export Buttons
        exportCSVButton = new JButton("\uD83D\uDCBE Export CSV");
        exportCSVButton.setEnabled(false);

        exportJSONButton = new JButton("\uD83D\uDCBE Export JSON");
        exportJSONButton.setEnabled(false);

        saveToDbButton = new JButton("\uD83D\uDCBE Save to UCAM DB");
        saveToDbButton.setEnabled(false);

        triggerIquoteButton = new JButton("\uD83D\uDE80 Trigger iQuote");
        triggerIquoteButton.setEnabled(false);
        
        // Text Area for raw extracted text
        rawTextArea = new JTextArea(10, 80);
        rawTextArea.setLineWrap(true);
        rawTextArea.setWrapStyleWord(true);
        rawTextArea.setEditable(false);
        rawTextArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        
        // Results Table
        resultsTable = new JTable();
        resultsTable.setModel(new DefaultTableModel(
            new Object[] {"Field Name", "Extracted Value", "Confidence", "Status"},
            0
        ));
        
        // Rules Table — now shows ExtractionRule details
        rulesTable = new JTable();
        DefaultTableModel rulesModel = new DefaultTableModel(
            new Object[] {"Field Name", "SAP Field", "Type", "Keywords", "List Values"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Rules table is read-only for backend-only management
            }
        };
        rulesTable.setModel(rulesModel);

        // Document selector for batch processing
        documentSelector = new JComboBox<>();
        documentSelector.setEnabled(false);

        // ── Hierarchical file-selection dropdowns ──────────────────────
        customerCombo = new JComboBox<>();
        customerCombo.addItem("-- Select Customer --");
        yearCombo     = new JComboBox<>();
        yearCombo.addItem("-- Select Year --");
        yearCombo.setEnabled(false);
        dateCombo     = new JComboBox<>();
        dateCombo.addItem("-- Select Date --");
        dateCombo.setEnabled(false);
        partNoCombo   = new JComboBox<>();
        partNoCombo.addItem("-- Select Part No --");
        partNoCombo.setEnabled(false);
        pdfCombo = new JComboBox<>();
        pdfCombo.addItem("-- Select File --");
        pdfCombo.setEnabled(false);
        // Populate customer list from DB (Task 1)
        populateCustomerCombo();

        // Hide Export CSV / Export JSON per Task 2 (logic kept, buttons invisible)
        exportCSVButton.setVisible(false);
        exportJSONButton.setVisible(false);
    }
    
    /**
     * Layout all components in the panel
     */
    private void layoutComponents() {
        // Top Panel - File Selection
        JPanel topPanel = createFileSelectionPanel();
        
        // Configuration Panel
        JPanel configPanel = createConfigurationPanel();
        
        // Control Panel
        JPanel controlPanel = createControlPanel();
        
        // Text Display
        JScrollPane textScrollPane = new JScrollPane(rawTextArea);
        textScrollPane.setBorder(BorderFactory.createTitledBorder("Extracted Text"));
        
        // Results Table
        JScrollPane resultsScrollPane = new JScrollPane(resultsTable);
        resultsScrollPane.setBorder(BorderFactory.createTitledBorder("Extraction Results"));
        
        // Rules Table
        JScrollPane rulesScrollPane = new JScrollPane(rulesTable);
        rulesScrollPane.setBorder(BorderFactory.createTitledBorder("Field Definitions"));
        
        // Create tabbed pane for results and rules
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Results", resultsScrollPane);
        tabbedPane.addTab("Field Definitions", rulesScrollPane);
        
        // Main layout
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setTopComponent(textScrollPane);
        splitPane.setBottomComponent(tabbedPane);
        splitPane.setDividerLocation(200);
        
        // Assemble all top panels
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.add(topPanel);
        topContainer.add(configPanel);
        topContainer.add(createControlPanel());

        add(topContainer, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(createActionPanel(), BorderLayout.SOUTH); // persistent bottom action bar so iQuote is always visible
    }
    
    /**
     * Create file selection panel — hierarchical Customer > Year > Date > Part No.
     * Row 1: the four sequential combo boxes.
     * Row 2: status label showing the currently selected file.
     */
    private JPanel createFileSelectionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Step 1: Select Document"));

        // ── Row 1: four hierarchical dropdowns ──────────────────────────
        JPanel combosRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        combosRow.add(new JLabel("Customer:"));
        combosRow.add(customerCombo);
        combosRow.add(new JLabel("Year:"));
        combosRow.add(yearCombo);
        combosRow.add(new JLabel("Date:"));
        combosRow.add(dateCombo);
        combosRow.add(new JLabel("Part No:"));
        combosRow.add(partNoCombo);
        combosRow.add(new JLabel("File:"));
        combosRow.add(pdfCombo);

        // ── Row 2: selected file status ─────────────────────────────────
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        statusRow.add(new JLabel("Selected:"));
        statusRow.add(selectedFileLabel);

        panel.add(combosRow);
        panel.add(statusRow);

        return panel;
    }

    /**
     * Configuration panel — hidden from end-user (Task 2).
     */
    private JPanel createConfigurationPanel() {
        JPanel panel = new JPanel();
        panel.setVisible(false); // hidden per requirements
        return panel;
    }
    
    /**
     * Create control panel
     */
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Controls"));

        panel.add(new JLabel("Step 2:"));
        panel.add(extractButton);
        panel.add(highlightButton);

        panel.add(new JLabel("Document:"));
        panel.add(documentSelector);

        panel.add(new JLabel("Mode:"));
        panel.add(singleOutputModeButton);
        panel.add(separateOutputModeButton);
        
        return panel;
    }
    
    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Export & Backend Actions"));

        panel.add(new JLabel("Step 3:"));
        panel.add(exportCSVButton);
        panel.add(exportJSONButton);
        panel.add(saveToDbButton);
        panel.add(triggerIquoteButton);

        return panel;
    }
    
    /**
     * Attach event handlers to buttons and combo boxes.
     */
    private void attachEventHandlers() {
        // uploadButton kept for legacy but no longer visible in UI
        uploadButton.addActionListener(e -> selectDocumentFiles());
        extractButton.addActionListener(e -> performExtraction());
        highlightButton.addActionListener(e -> highlightKeywords());
        exportCSVButton.addActionListener(e -> exportAsCSV());
        exportJSONButton.addActionListener(e -> exportAsJSON());
        saveToDbButton.addActionListener(e -> saveToDatabase());
        triggerIquoteButton.addActionListener(e -> triggerIquote());

        // ── Hierarchical combo cascade ──────────────────────────────────

        customerCombo.addActionListener(e -> {
            String customer = (String) customerCombo.getSelectedItem();
            resetCombo(yearCombo,   "-- Select Year --");
            resetCombo(dateCombo,   "-- Select Date --");
            resetCombo(partNoCombo, "-- Select Part No --");
            resetCombo(pdfCombo, "-- Select PDF --");
            selectedPdfPath = null;
            extractButton.setEnabled(false);
            if (customer == null || customer.startsWith("--")) return;

            File customerDir = new File(BASE_PDF_FOLDER, customer);
            File[] years = customerDir.listFiles(File::isDirectory);
            if (years != null) {
                java.util.Arrays.sort(years, (a, b) -> b.getName().compareTo(a.getName()));
                for (File y : years) yearCombo.addItem(y.getName());
            }
            yearCombo.setEnabled(yearCombo.getItemCount() > 1);
        });

        yearCombo.addActionListener(e -> {
            String customer = (String) customerCombo.getSelectedItem();
            String year     = (String) yearCombo.getSelectedItem();
            resetCombo(dateCombo,   "-- Select Date --");
            resetCombo(partNoCombo, "-- Select Part No --");
            resetCombo(pdfCombo, "-- Select PDF --");
            selectedPdfPath = null;
            extractButton.setEnabled(false);
            if (year == null || year.startsWith("--")) return;

            File yearDir = new File(BASE_PDF_FOLDER + File.separator + customer, year);
            File[] dates = yearDir.listFiles(File::isDirectory);
            if (dates != null) {
                java.util.Arrays.sort(dates, (a, b) -> b.getName().compareTo(a.getName()));
                for (File d : dates) dateCombo.addItem(d.getName());
            }
            dateCombo.setEnabled(dateCombo.getItemCount() > 1);
        });

        dateCombo.addActionListener(e -> {
            String customer = (String) customerCombo.getSelectedItem();
            String year     = (String) yearCombo.getSelectedItem();
            String date     = (String) dateCombo.getSelectedItem();
            resetCombo(partNoCombo, "-- Select Part No --");
            resetCombo(pdfCombo, "-- Select PDF --");
            selectedPdfPath = null;
            extractButton.setEnabled(false);
            if (date == null || date.startsWith("--")) return;

            File dateDir = new File(BASE_PDF_FOLDER
                    + File.separator + customer
                    + File.separator + year,
                    date);
            
            File[] partFolders = dateDir.listFiles(File::isDirectory);

if (partFolders != null) {
    java.util.Arrays.sort(partFolders,
            java.util.Comparator.comparing(File::getName));

    for (File folder : partFolders) {
        partNoCombo.addItem(folder.getName());
    }
}

partNoCombo.setEnabled(partNoCombo.getItemCount() > 1);
        });

        partNoCombo.addActionListener(e -> {

    String customer = (String) customerCombo.getSelectedItem();
    String year     = (String) yearCombo.getSelectedItem();
    String date     = (String) dateCombo.getSelectedItem();
    String partNo   = (String) partNoCombo.getSelectedItem();
    resetCombo(pdfCombo, "-- Select PDF --");
    selectedPdfPath = null;
    extractButton.setEnabled(false);

    if (partNo == null || partNo.startsWith("--")) {
        return;
    }

    File partFolder = new File(BASE_PDF_FOLDER
                + File.separator + customer
                + File.separator + year
                + File.separator + date, partNo
    );

    File[] pdfs = partFolder.listFiles(f ->
            f.isFile() &&
            (f.getName().toLowerCase().endsWith(".pdf")
             || f.getName().toLowerCase().endsWith(".docx")
             || f.getName().toLowerCase().endsWith(".xlsx")
             || f.getName().toLowerCase().endsWith(".xls")));

    if (pdfs != null) {

        java.util.Arrays.sort(
                pdfs,
                java.util.Comparator.comparing(File::getName)
        );

        for (File pdf : pdfs) {
            pdfCombo.addItem(pdf.getName());
        }
    }

    pdfCombo.setEnabled(pdfCombo.getItemCount() > 1);
});
pdfCombo.addActionListener(e -> {

    String customer = (String) customerCombo.getSelectedItem();
    String year     = (String) yearCombo.getSelectedItem();
    String date     = (String) dateCombo.getSelectedItem();
    String partNo   = (String) partNoCombo.getSelectedItem();
    String pdf      = (String) pdfCombo.getSelectedItem();

    selectedPdfPath =
            BASE_PDF_FOLDER
                    + File.separator + customer
                    + File.separator + year
                    + File.separator + date
                    + File.separator + partNo
                    + File.separator + pdf;

    selectedFiles = java.util.Arrays.asList(
            new File(selectedPdfPath)
    );

    selectedFileLabel.setText(pdf);

    extractButton.setEnabled(true);
    highlightButton.setEnabled(false);

    LOGGER.info("PDF selected via hierarchy: " + selectedPdfPath);
});

        // ── Document selector (batch result switcher) ───────────────────
        documentSelector.addActionListener(e -> {
            if (lastExtractionResults != null && documentSelector.getSelectedIndex() >= 0) {
                int selectedIndex = documentSelector.getSelectedIndex();
                if (selectedIndex < lastExtractionResults.size()) {
                    lastExtractionResult = lastExtractionResults.get(selectedIndex);
                    rawTextArea.setText(lastExtractionResult.getRawText());
                    updateResultsTable(lastExtractionResult);
                    highlightButton.setEnabled(true);
                    LOGGER.info("Switched to document: " + lastExtractionResult.getDocumentName());
                }
            }
        });
        
        // Results table click listener to highlight found text
        resultsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = resultsTable.rowAtPoint(e.getPoint());
                if (row >= 0 && lastExtractionResult != null) {
                    String fieldName = (String) resultsTable.getValueAt(row, 0);
                    highlightFoundText(fieldName);
                }
            }
        });
    }

    /** Resets a combo to only the placeholder item and disables it. */
    private void resetCombo(JComboBox<String> combo, String placeholder) {
        combo.removeAllItems();
        combo.addItem(placeholder);
        combo.setEnabled(false);
    }
    
    /**
     * Highlight the exact location of a found field in the text area
     */
    private void highlightFoundText(String fieldName) {
        if (lastExtractionResult == null || rawTextArea.getText().isEmpty()) {
            return;
        }
        
        // Find the field in the extraction result
        ExtractedField foundField = null;
        for (ExtractedField field : lastExtractionResult.getFields()) {
            if (fieldName.equals(field.getFieldName())) {
                foundField = field;
                break;
            }
        }
        
        if (foundField == null || foundField.getStartIndex() < 0 || foundField.getEndIndex() < 0) {
            // Field not found or position unknown
            JOptionPane.showMessageDialog(this, "Field '" + fieldName + "' position information not available", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        Highlighter highlighter = rawTextArea.getHighlighter();
        highlighter.removeAllHighlights();
        
        try {
            // Highlight the found text
            Highlighter.HighlightPainter painter = new DefaultHighlighter.DefaultHighlightPainter(new Color(255, 200, 0));
            highlighter.addHighlight(foundField.getStartIndex(), foundField.getEndIndex(), painter);
            
            // Scroll to make the highlighted text visible
            rawTextArea.setCaretPosition(foundField.getStartIndex());
            rawTextArea.requestFocus();
            
            LOGGER.info("Highlighted: " + fieldName + " at position " + foundField.getStartIndex() + "-" + foundField.getEndIndex());
        } catch (Exception ex) {
            LOGGER.warning("Error highlighting text: " + ex.getMessage());
        }
    }
    
    /**
     * Select PDF file with file chooser
     */
    private void selectDocumentFiles() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                String name = f.getName().toLowerCase();
                return f.isDirectory()
                        || name.endsWith(".pdf")
                        || name.endsWith(".docx")
                        || name.endsWith(".xlsx")
                        || name.endsWith(".xls");
            }

            @Override
            public String getDescription() {
                return "Supported Documents (*.pdf, *.docx, *.xlsx, *.xls)";
            }
        });

        fileChooser.setMultiSelectionEnabled(true);
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] files = fileChooser.getSelectedFiles();
            if (files == null || files.length == 0) {
                JOptionPane.showMessageDialog(this, "No document selected", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            selectedFiles = java.util.Arrays.asList(files);
            selectedFileLabel.setText("Selected " + selectedFiles.size() + " document(s)");
            extractButton.setEnabled(true);
            highlightButton.setEnabled(false);
            LOGGER.info("Documents selected: " + selectedFiles);
        }
    }
    
    /**
     * Perform text extraction and field matching using the new pipeline
     */
    private void performExtraction() {
        if (selectedFiles == null || selectedFiles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select one or more supported documents first", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Disable button and show progress
        extractButton.setEnabled(false);
        extractButton.setText("\u23F3 Processing...");

        new Thread(() -> {
            try {
                LOGGER.info("Starting extraction for " + selectedFiles.size() + " file(s)...");

                List<ExtractionResult> extractionResults = new ArrayList<>();
                StringBuilder combinedText = new StringBuilder();

                // Create FieldMatcher from our loaded rules
                FieldMatcher fieldMatcher = new FieldMatcher(extractionRules);

                for (File file : selectedFiles) {
                    // Step 1: Extract text using the new TextExtractor pipeline
                    String extractedText = textExtractor.extractText(file.getAbsolutePath());

                    // Step 2: Match fields using the new FieldMatcher pipeline
                    Map<String, ExtractedField> matchedFields = fieldMatcher.extractFields(extractedText);

                    // Step 3: Build extraction result
                    ExtractionResult result = new ExtractionResult(file.getName());
                    result.setRawText(extractedText);
                    result.setExtractionMethod("FieldMatcher");
                    result.setFields(new ArrayList<>(matchedFields.values()));
                    extractionResults.add(result);

                    if (extractedText != null && !extractedText.isBlank()) {
                        combinedText.append("\n===== ")
                                .append(file.getName())
                                .append(" =====\n")
                                .append(extractedText)
                                .append("\n");
                    }
                }

                if (selectedFiles.size() > 1 && combinedText.length() > 0) {
                    ExtractionResult combinedResult = buildCombinedResult(extractionResults, combinedText.toString());
                    extractionResults.add(0, combinedResult);
                }

                lastExtractionResults = extractionResults;
                lastExtractionResult = extractionResults.get(0);

                // Populate document selector dropdown
                SwingUtilities.invokeLater(() -> {
                    documentSelector.removeAllItems();
                    for (ExtractionResult r : extractionResults) {
                        documentSelector.addItem(r.getDocumentName() + " (" + r.getFields().size() + " fields)");
                    }
                    documentSelector.setSelectedIndex(0);
                    documentSelector.setEnabled(extractionResults.size() > 1);

                    rawTextArea.setText(lastExtractionResult.getRawText());
                    updateResultsTable(lastExtractionResult);

                    highlightButton.setEnabled(true);
                    exportCSVButton.setEnabled(true);
                    exportJSONButton.setEnabled(true);
                    saveToDbButton.setEnabled(true);
                    triggerIquoteButton.setEnabled(true);

                    int totalFields = extractionResults.stream().mapToInt(r -> r.getFields().size()).sum();
                    JOptionPane.showMessageDialog(
                        OCRApplicationPanel.this,
                        "Extraction complete!\nProcessed " + extractionResults.size() + " file(s), extracted " + totalFields + " fields total",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                });
                
            } catch (Exception ex) {
                LOGGER.severe("Extraction error: " + ex.getMessage());
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(
                        OCRApplicationPanel.this,
                        "Error during extraction: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                });
            } finally {
                SwingUtilities.invokeLater(() -> {
                    extractButton.setEnabled(true);
                    extractButton.setText("\uD83D\uDD0D Extract & Analyze");
                });
            }
        }).start();
    }
    
    /**
     * Update results table with extraction results - shows ALL fields with color coding
     * Green = found, Red = not found
     */
    private void updateResultsTable(ExtractionResult result) {
        DefaultTableModel model = (DefaultTableModel) resultsTable.getModel();
        model.setRowCount(0);  // Clear table
        
        java.util.Map<String, ExtractedField> extractedFieldsMap = new java.util.HashMap<>();
        for (ExtractedField field : result.getFields()) {
            extractedFieldsMap.put(field.getFieldName(), field);
        }
        
        // Get all unique field names from extraction rules
        java.util.Set<String> allFieldNames = new java.util.LinkedHashSet<>();
        if (!expectedFieldNames.isEmpty()) {
            allFieldNames.addAll(expectedFieldNames);
        } else {
            for (ExtractionRule rule : extractionRules) {
                allFieldNames.add(rule.getMenuName());
            }
        }
        
        // Add rows for all fields (found and not found)
        int foundCount = 0;
        for (String fieldName : allFieldNames) {
            if (extractedFieldsMap.containsKey(fieldName)) {
                ExtractedField field = extractedFieldsMap.get(fieldName);
                model.addRow(new Object[] {
                    field.getFieldName(),
                    field.getValue(),
                    String.format("%.2f", field.getConfidence()),
                    "FOUND"  // Status
                });
                foundCount++;
            } else {
                model.addRow(new Object[] {
                    fieldName,
                    "(not found)",
                    "0.00",
                    "NOT_FOUND"  // Status
                });
            }
        }
        
        // Update results count
        LOGGER.info("Extraction Results: Found " + foundCount + " out of " + allFieldNames.size() + " fields");
        
        // Apply color coding to the table
        applyResultsTableCellColorCoding();
    }
    
    /**
     * Apply color coding to results table: Green for found, Red for not found
     */
    private void applyResultsTableCellColorCoding() {
        resultsTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                                                          boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Get the status from column 3
                Object statusObj = table.getValueAt(row, 3);
                String status = statusObj != null ? statusObj.toString() : "";
                
                if (!isSelected) {
                    if ("FOUND".equals(status)) {
                        c.setBackground(new Color(144, 238, 144));  // Light green
                        c.setForeground(Color.BLACK);
                    } else if ("NOT_FOUND".equals(status)) {
                        c.setBackground(new Color(255, 192, 203));  // Light red
                        c.setForeground(Color.BLACK);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                
                return c;
            }
        });
    }
    
    /**
     * Highlight keywords in text area
     */
    private void highlightKeywords() {
        if (lastExtractionResult == null || lastExtractionResult.getFields().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No results to highlight", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        Highlighter highlighter = rawTextArea.getHighlighter();
        highlighter.removeAllHighlights();
        
        Highlighter.HighlightPainter painter = new DefaultHighlighter.DefaultHighlightPainter(Color.YELLOW);
        String text = rawTextArea.getText();
        
        // Highlight matched field values from extraction
        java.util.Set<String> matchesToHighlight = new java.util.LinkedHashSet<>();
        for (ExtractedField field : lastExtractionResult.getFields()) {
            if (field.getValue() != null && !field.getValue().trim().isEmpty()) {
                matchesToHighlight.add(field.getValue().trim());
            }
        }

        // Also highlight keywords from extraction rules
        for (ExtractionRule rule : extractionRules) {
            for (String keyword : rule.getKeywords()) {
                if (keyword != null && !keyword.trim().isEmpty()) {
                    matchesToHighlight.add(keyword.trim());
                }
            }
        }

        String lowerText = text.toLowerCase();
        for (String match : matchesToHighlight) {
            String key = match.toLowerCase();
            int start = lowerText.indexOf(key);
            while (start >= 0) {
                try {
                    highlighter.addHighlight(start, start + key.length(), painter);
                } catch (Exception e) {
                    LOGGER.warning("Highlight error: " + e.getMessage());
                }
                start = lowerText.indexOf(key, start + key.length());
            }
        }

        JOptionPane.showMessageDialog(this, "Keywords and extracted values highlighted in yellow", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Update rules table display — now shows ExtractionRule details
     */
    private void updateRulesTable(List<ExtractionRule> rules) {
        DefaultTableModel model = (DefaultTableModel) rulesTable.getModel();
        model.setRowCount(0);
        
        for (ExtractionRule rule : rules) {
            model.addRow(new Object[] {
                rule.getMenuName(),
                rule.getSapFieldName(),
                rule.getSqlFieldType(),
                String.join(", ", rule.getKeywords()),
                rule.hasListValues() ? String.join(", ", rule.getListValues()) : "(free text)"
            });
        }
    }
    
    /**
     * Load field definitions from Excel and initialise the extraction pipeline.
     * This replaces the old loadSampleRules() method.
     */
    private void loadFieldDefinitions() {
        try {
            File excelFile = new File("idoc fields.xlsx");
            if (excelFile.exists()) {
                // Load field definitions from Excel
                List<FieldDefinition> fieldDefinitions = ExcelFieldLoader.loadFieldDefinitions(excelFile.getAbsolutePath());

                // Build expected field names list
                expectedFieldNames = new ArrayList<>();
                for (FieldDefinition fd : fieldDefinitions) {
                    expectedFieldNames.add(fd.getMenuName());
                }

                // Create ExtractionRules from definitions
                extractionRules = ExcelFieldLoader.createRulesFromDefinitions(fieldDefinitions);

                // Initialize FieldMapper for SAP field mapping
                FieldMapper.init(fieldDefinitions);

                // Display rules in the table
                updateRulesTable(extractionRules);

                // Try to persist definitions to DB
                try {
                    DBService.saveFieldDefinitions(extractionRules);
                } catch (Exception dbEx) {
                    LOGGER.warning("Could not save field definitions to DB: " + dbEx.getMessage());
                }

                LOGGER.info("Loaded " + extractionRules.size() + " extraction rules from Excel");
            } else {
                LOGGER.warning("Excel field definitions file (idoc fields.xlsx) not found.");
            }

            // Initialize the new TextExtractor
            textExtractor = new TextExtractor();

            LOGGER.info("Extraction pipeline initialized (TextExtractor + FieldMatcher)");
        } catch (Exception ex) {
            LOGGER.severe("Error loading field definitions: " + ex.getMessage());
        }
    }

    /**
     * Populates the Customer combo from the database.
     * Falls back to listing sub-directories of BASE_PDF_FOLDER if DB unavailable.
     */
    private void populateCustomerCombo() {
        try (Connection conn = DBService.getConnection();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery("SELECT DISTINCT varvalue FROM `rfq_defvalue`.`u_cardname` ORDER BY varvalue;")) {

            while (rs.next()) {
                String name = rs.getString("varvalue");
                if (name != null && !name.trim().isEmpty()) {
                    customerCombo.addItem(name.trim());
                }
            }
            LOGGER.info("Customer list loaded from DB.");
        } catch (Exception ex) {
            LOGGER.warning("Could not load customers from DB, falling back to filesystem: " + ex.getMessage());
            // Filesystem fallback: subfolders of BASE_PDF_FOLDER
            File base = new File(BASE_PDF_FOLDER);
            File[] dirs = base.listFiles(File::isDirectory);
            if (dirs != null) {
                java.util.Arrays.sort(dirs, java.util.Comparator.comparing(File::getName));
                for (File d : dirs) customerCombo.addItem(d.getName());
            }
        }
        customerCombo.setEnabled(customerCombo.getItemCount() > 1);
    }

    /**
     * Export results as CSV
     */
    private void exportAsCSV() {
        if (lastExtractionResults == null || lastExtractionResults.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No results to export", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("extraction_results.csv"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                if (separateOutputModeButton.isSelected()) {
                    for (ExtractionResult resultItem : lastExtractionResults) {
                        String filename = getNextAvailableFilename(stripExtension(resultItem.getDocumentName()) + "_extraction.csv");
                        ExportUtil.exportToCSV(resultItem, filename);
                    }
                } else {
                    String path = getNextAvailableFilename(fileChooser.getSelectedFile().getAbsolutePath());
                    ExportUtil.exportBatchToCSV(lastExtractionResults, path);
                }

                JOptionPane.showMessageDialog(this, "Exported to CSV successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error exporting CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Export results as JSON
     */
    private void exportAsJSON() {
        if (lastExtractionResults == null || lastExtractionResults.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No results to export", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("extraction_results.json"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                if (separateOutputModeButton.isSelected()) {
                    for (ExtractionResult resultItem : lastExtractionResults) {
                        String filename = getNextAvailableFilename(stripExtension(resultItem.getDocumentName()) + "_extraction.json");
                        ExportUtil.exportToJSON(resultItem, filename);
                    }
                } else {
                    String path = getNextAvailableFilename(fileChooser.getSelectedFile().getAbsolutePath());
                    ExportUtil.exportBatchToJSON(lastExtractionResults, path);
                }

                JOptionPane.showMessageDialog(this, "Exported to JSON successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error exporting JSON: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveToDatabase() {
        if (lastExtractionResult == null) {
            JOptionPane.showMessageDialog(this, "No extraction data to save.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            DBService.saveExtractionResult(lastExtractionResult);
            JOptionPane.showMessageDialog(this, "Saved results to UCAM DB successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save to DB: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            LOGGER.severe("DB save error: " + ex.getMessage());
        }
    }

    private String getNextAvailableFilename(String candidatePath) {
        java.io.File file = new java.io.File(candidatePath);
        if (!file.exists()) {
            return candidatePath;
        }

        String directory = file.getParent();
        String name = file.getName();
        String base;
        String ext = "";

        int dotIndex = name.lastIndexOf('.');
        if (dotIndex >= 0) {
            base = name.substring(0, dotIndex);
            ext = name.substring(dotIndex);
        } else {
            base = name;
        }

        int counter = 2;
        while (true) {
            String candidate = (directory != null ? directory + java.io.File.separator : "") + base + "_" + counter + ext;
            if (!new java.io.File(candidate).exists()) {
                return candidate;
            }
            counter++;
        }
    }

    private ExtractionResult buildCombinedResult(List<ExtractionResult> extractionResults, String combinedText) {
        ExtractionResult combinedResult = new ExtractionResult("Combined Spec (" + extractionResults.size() + " documents)");
        combinedResult.setRawText(combinedText);
        combinedResult.setExtractionMethod("MergedResults");

        Map<String, ExtractedField> mergedFields = new LinkedHashMap<>();
        for (ExtractionResult result : extractionResults) {
            for (ExtractedField field : result.getFields()) {
                if (field == null || field.getFieldName() == null || field.getFieldName().isBlank()) {
                    continue;
                }

                ExtractedField existing = mergedFields.get(field.getFieldName());
                if (existing == null || field.getConfidence() > existing.getConfidence()) {
                    ExtractedField copy = new ExtractedField(field.getFieldName(), field.getValue(), field.getConfidence());
                    copy.setRuleId(field.getRuleId());
                    mergedFields.put(field.getFieldName(), copy);
                }
            }
        }

        combinedResult.setFields(new ArrayList<>(mergedFields.values()));
        return combinedResult;
    }

    private String stripExtension(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "document";
        }
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex > 0 ? fileName.substring(0, dotIndex) : fileName;
    }

    private void triggerIquote() {
        if (lastExtractionResult == null || lastExtractionResult.getFields().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No extraction data available. Please extract data first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Build input dialog
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Row 1 — Item Code (manual)
        JTextField itemCodeField = new JTextField(15);
        inputPanel.add(new JLabel("Item Code:"));
        inputPanel.add(itemCodeField);

        // Row 2 — Part Number: auto-filled from the selected PDF path (Task 3)
        String autoPartNo =(String) partNoCombo.getSelectedItem();
        JTextField partNoField = new JTextField(autoPartNo, 15);
        partNoField.setEditable(false);  // read-only — sourced from file path
        inputPanel.add(new JLabel("Part Number:"));
        inputPanel.add(partNoField);

        // Row 3 — Engineer: JComboBox populated from ascent.emplyoee WHERE dept='rfq' (Task 3)
        JComboBox<String> engineerCombo = new JComboBox<>();
        engineerCombo.addItem("Select RFQ");  // default placeholder
        try (Connection rfqConn = DBService.getConnection();
             Statement rfqStmt  = rfqConn.createStatement();
             ResultSet rfqResult = rfqStmt.executeQuery(
                     "SELECT name FROM ascent.emplyoee WHERE dept='rfq'")) {
            while (rfqResult.next()) {
                String name = rfqResult.getString("name").trim();
                if (!name.isEmpty()) engineerCombo.addItem(name);
            }
        } catch (Exception ex) {
            LOGGER.warning("Could not load RFQ engineers from DB: " + ex.getMessage());
        }
        inputPanel.add(new JLabel("Engineer Name:"));
        inputPanel.add(engineerCombo);

        int result = JOptionPane.showConfirmDialog(this, inputPanel,
                "iQuote Integration - Enter Parameters",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            LOGGER.info("iQuote trigger cancelled by user");
            return;
        }

        String itemCode = itemCodeField.getText().trim();
        String partNo   = partNoField.getText().trim();
        String engineer = (String) engineerCombo.getSelectedItem();

        if (itemCode.isEmpty() || partNo.isEmpty() || "Select RFQ".equals(engineer)) {
            JOptionPane.showMessageDialog(this, "Item Code and Engineer are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Build OCR data map
        Map<String, String> ocrDataMap = new HashMap<>();
        for (ExtractedField field : lastExtractionResult.getFields()) {
            ocrDataMap.put(field.getFieldName(), field.getValue());
        }

        // Execute iQuote integration in background thread
        triggerIquoteButton.setEnabled(false);
        triggerIquoteButton.setText("\u23F3 Triggering iQuote...");

        new Thread(() -> {
            try {
                Connection conn = DBService.getConnection();
                OCRIntegrationWithDefaults ocrIntegration = new OCRIntegrationWithDefaults(conn);
                ocrIntegration.processOCR(itemCode, partNo, engineer, ocrDataMap);
                DBService.saveExtractionResult(lastExtractionResult, itemCode);
                DBService.triggerIquoteForPendingRecords();
                conn.close();

                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(OCRApplicationPanel.this,
                        "iQuote trigger executed successfully!\n\n" +
                        "Item Code: " + itemCode + "\n" +
                        "Part Number: " + partNo + "\n" +
                        "Engineer: " + engineer + "\n" +
                        "Extracted Fields: " + ocrDataMap.size(),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    triggerIquoteButton.setText("\uD83D\uDE80 Trigger iQuote");
                    triggerIquoteButton.setEnabled(true);
                    LOGGER.info("iQuote integration completed successfully for: " + itemCode);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(OCRApplicationPanel.this,
                        "Failed to trigger iQuote: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    triggerIquoteButton.setText("\uD83D\uDE80 Trigger iQuote");
                    triggerIquoteButton.setEnabled(true);
                    LOGGER.severe("iQuote trigger error: " + ex.getMessage());
                });
            }
        }).start();
    }

    /**
     * Extracts the Part Number string from the full PDF file path.
     * e.g. "C:\PDFs\Acme\2024\20-Jan\ABC-123_REV2.pdf" → "ABC-123_REV2"
     */
    private String extractPartNoFromPath(String pdfPath) {
        if (pdfPath == null || pdfPath.isBlank()) return "";
        String fileName = new File(pdfPath).getName();
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }
}

