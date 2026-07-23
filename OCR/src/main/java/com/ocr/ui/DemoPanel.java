package com.ocr.ui;

import com.ocr.extraction.TextExtractor;
import com.ocr.mapping.ExcelFieldLoader;
import com.ocr.mapping.FieldMapper;
import com.ocr.matching.FieldMatcher;
import com.ocr.models.ExtractedField;
import com.ocr.models.ExtractionResult;
import com.ocr.models.ExtractionRule;
import com.ocr.models.FieldDefinition;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.logging.Logger;

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  DEMO MODE PANEL  --  LOCAL TESTING ONLY, DO NOT SEND TO LEAD
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * This panel lets you test the full OCR extraction pipeline on any local PDF
 * without needing a database connection.
 *
 * What you can check in Demo Mode (no DB required):
 *   - PDF text extraction quality (PDFBox + Tesseract)
 *   - Checkbox detection -- only ticked (V) checkboxes are matched
 *   - Via Filling Type -- SM Plugging / Small Plugging detection
 *   - All field extraction results with confidence scores
 *   - Color-coded results table (green = found, red = not found)
 *   - Raw extracted text view for manual inspection
 *   - Keyword highlighting in extracted text
 *
 * NOT available in Demo Mode: Save to DB, iQuote trigger, customer dropdown.
 */
public class DemoPanel extends JPanel {

    private static final Logger LOGGER = Logger.getLogger(DemoPanel.class.getName());

    // UI components
    private JLabel selectedFileLabel;
    private JButton browseButton;
    private JButton runButton;
    private JButton highlightButton;
    private JTextArea rawTextArea;
    private JTable resultsTable;
    private JTable rulesTable;
    private JLabel statusLabel;

    // State
    private File selectedFile;
    private TextExtractor textExtractor;
    private List<ExtractionRule> extractionRules;
    private List<String> expectedFieldNames;
    private ExtractionResult lastResult;

    public DemoPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        extractionRules = new ArrayList<>();
        expectedFieldNames = new ArrayList<>();

        buildComponents();
        buildLayout();
        wireEvents();
        loadFieldDefinitions();
    }

    // ── Build ──────────────────────────────────────────────────────────────

    private void buildComponents() {
        browseButton = new JButton("Browse PDF / DOCX / XLSX");
        selectedFileLabel = new JLabel("No file selected");
        selectedFileLabel.setFont(selectedFileLabel.getFont().deriveFont(Font.ITALIC));

        runButton = new JButton("Run OCR Demo");
        runButton.setEnabled(false);
        runButton.setFont(runButton.getFont().deriveFont(Font.BOLD, 13f));
        runButton.setBackground(new Color(34, 139, 34));
        runButton.setForeground(Color.WHITE);
        runButton.setOpaque(true);
        runButton.setBorderPainted(false);

        highlightButton = new JButton("Highlight Keywords");
        highlightButton.setEnabled(false);

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(70, 130, 180));
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.ITALIC));

        rawTextArea = new JTextArea(10, 80);
        rawTextArea.setLineWrap(true);
        rawTextArea.setWrapStyleWord(true);
        rawTextArea.setEditable(false);
        rawTextArea.setFont(new Font("Monospaced", Font.PLAIN, 11));

        resultsTable = new JTable(new DefaultTableModel(
                new Object[]{"Field Name", "Extracted Value", "Confidence", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });
        resultsTable.setRowHeight(20);

        rulesTable = new JTable(new DefaultTableModel(
                new Object[]{"Field Name", "SAP Field", "Type", "Keywords", "List Values"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });
    }

    private void buildLayout() {
        // Banner
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
        banner.setBackground(new Color(30, 30, 60));
        JLabel title = new JLabel("  DEMO MODE  --  Local OCR Testing (No DB Connection)");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));
        banner.add(title);

        // File selection row
        JPanel fileRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        fileRow.setBorder(BorderFactory.createTitledBorder("Step 1: Select Document"));
        fileRow.add(browseButton);
        fileRow.add(new JLabel("Selected:"));
        fileRow.add(selectedFileLabel);

        // Action row
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        actionRow.setBorder(BorderFactory.createTitledBorder("Step 2: Run Extraction"));
        actionRow.add(runButton);
        actionRow.add(highlightButton);
        actionRow.add(statusLabel);

        JPanel northBox = new JPanel();
        northBox.setLayout(new BoxLayout(northBox, BoxLayout.Y_AXIS));
        northBox.add(banner);
        northBox.add(fileRow);
        northBox.add(actionRow);

        add(northBox, BorderLayout.NORTH);

        // Centre split
        JScrollPane textScroll = new JScrollPane(rawTextArea);
        textScroll.setBorder(BorderFactory.createTitledBorder("Extracted Text (raw)"));

        JScrollPane resultsScroll = new JScrollPane(resultsTable);
        resultsScroll.setBorder(BorderFactory.createTitledBorder("Extraction Results  (click row to highlight in text)"));

        JScrollPane rulesScroll = new JScrollPane(rulesTable);
        rulesScroll.setBorder(BorderFactory.createTitledBorder("Field Definitions (idoc fields.xlsx)"));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Results", resultsScroll);
        tabs.addTab("Field Definitions", rulesScroll);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, textScroll, tabs);
        split.setDividerLocation(220);
        add(split, BorderLayout.CENTER);

        // Footer note
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        JLabel note = new JLabel(
            "Demo Mode: DB, iQuote, and network calls are disabled. "
            + "Results use the same OCR pipeline as production.");
        note.setForeground(Color.DARK_GRAY);
        note.setFont(note.getFont().deriveFont(Font.ITALIC, 11f));
        footer.add(note);
        add(footer, BorderLayout.SOUTH);
    }

    private void wireEvents() {
        browseButton.addActionListener(e -> browseFile());
        runButton.addActionListener(e -> runExtraction());
        highlightButton.addActionListener(e -> highlightKeywords());

        // Click result row -> highlight field in raw text
        resultsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = resultsTable.rowAtPoint(e.getPoint());
                if (row >= 0 && lastResult != null) {
                    highlightFoundText((String) resultsTable.getValueAt(row, 0));
                }
            }
        });
    }

    // ── Actions ────────────────────────────────────────────────────────────

    private void browseFile() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Select a PDF / DOCX / XLSX to test");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Supported Documents (*.pdf, *.docx, *.xlsx, *.xls)",
                "pdf", "docx", "xlsx", "xls"));

        // Start in project root so the sample PDF is easy to find
        File defaultDir = new File(System.getProperty("user.dir"));
        if (defaultDir.exists()) fc.setCurrentDirectory(defaultDir);

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = fc.getSelectedFile();
            selectedFileLabel.setText(selectedFile.getName());
            selectedFileLabel.setFont(selectedFileLabel.getFont().deriveFont(Font.PLAIN));
            runButton.setEnabled(true);
            highlightButton.setEnabled(false);
            rawTextArea.setText("");
            clearResultsTable();
            statusLabel.setText("File selected. Click Run OCR Demo.");
            LOGGER.info("Demo: file selected: " + selectedFile.getAbsolutePath());
        }
    }

    private void runExtraction() {
        if (selectedFile == null || !selectedFile.exists()) {
            JOptionPane.showMessageDialog(this, "Please select a valid file first.", "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        runButton.setEnabled(false);
        runButton.setText("Processing...");
        statusLabel.setText("Running OCR extraction...");

        new Thread(() -> {
            try {
                LOGGER.info("Demo extraction started: " + selectedFile.getAbsolutePath());
                String extractedText = textExtractor.extractText(selectedFile.getAbsolutePath());

                FieldMatcher fieldMatcher = new FieldMatcher(extractionRules);
                Map<String, ExtractedField> matched = fieldMatcher.extractFields(extractedText);

                ExtractionResult result = new ExtractionResult(selectedFile.getName());
                result.setRawText(extractedText);
                result.setExtractionMethod("Demo (FieldMatcher)");
                result.setFields(new ArrayList<>(matched.values()));
                lastResult = result;

                long found = matched.size();
                long total = expectedFieldNames.isEmpty() ? extractionRules.size() : expectedFieldNames.size();

                SwingUtilities.invokeLater(() -> {
                    rawTextArea.setText(extractedText);
                    rawTextArea.setCaretPosition(0);
                    updateResultsTable(result);
                    highlightButton.setEnabled(true);
                    statusLabel.setText(String.format(
                            "Extraction complete: %d / %d fields found from '%s'",
                            found, total, selectedFile.getName()));
                    LOGGER.info("Demo extraction complete: " + found + "/" + total + " fields");
                });

            } catch (Exception ex) {
                LOGGER.severe("Demo extraction error: " + ex.getMessage());
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Error: " + ex.getMessage());
                    JOptionPane.showMessageDialog(DemoPanel.this,
                            "Extraction error:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                });
            } finally {
                SwingUtilities.invokeLater(() -> {
                    runButton.setEnabled(true);
                    runButton.setText("Run OCR Demo");
                });
            }
        }).start();
    }

    private void highlightKeywords() {
        if (lastResult == null || lastResult.getFields().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No results to highlight.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Highlighter h = rawTextArea.getHighlighter();
        h.removeAllHighlights();
        Highlighter.HighlightPainter painter =
                new DefaultHighlighter.DefaultHighlightPainter(Color.YELLOW);
        String text = rawTextArea.getText();
        String lower = text.toLowerCase();

        for (ExtractedField field : lastResult.getFields()) {
            if (field.getValue() == null || field.getValue().isBlank()) continue;
            String key = field.getValue().trim().toLowerCase();
            int start = lower.indexOf(key);
            while (start >= 0) {
                try {
                    h.addHighlight(start, start + key.length(), painter);
                } catch (Exception ignored) { }
                start = lower.indexOf(key, start + key.length());
            }
        }

        JOptionPane.showMessageDialog(this,
                "Extracted values highlighted in yellow.\n"
                + "Click any row in Results to jump to that field's exact position.",
                "Highlighted", JOptionPane.INFORMATION_MESSAGE);
    }

    private void highlightFoundText(String fieldName) {
        if (lastResult == null) return;

        for (ExtractedField field : lastResult.getFields()) {
            if (!fieldName.equals(field.getFieldName())) continue;

            if (field.getStartIndex() < 0 || field.getEndIndex() < 0) {
                // Check if it's a derived/inferred field (has value but no text position)
                boolean isDerived = field.getValue() != null && !field.getValue().isBlank();
                if (isDerived) {
                    JOptionPane.showMessageDialog(this,
                        "'" + fieldName + "' = " + field.getValue() + "\n\n"
                        + "This value was AUTO-DERIVED (not read directly from the text).\n"
                        + "For example, 'Final Finish Side = Both' is inferred when\n"
                        + "both CS and SS finish types are found in the document.\n\n"
                        + "There is no specific text position to highlight.",
                        "Auto-Derived Field", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Position info not available for '" + fieldName + "'.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }

            Highlighter h = rawTextArea.getHighlighter();
            h.removeAllHighlights();
            try {
                h.addHighlight(field.getStartIndex(), field.getEndIndex(),
                        new DefaultHighlighter.DefaultHighlightPainter(new Color(255, 200, 0)));
                rawTextArea.setCaretPosition(field.getStartIndex());
                rawTextArea.requestFocus();
            } catch (Exception ex) {
                LOGGER.warning("Highlight error: " + ex.getMessage());
            }
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Field '" + fieldName + "' not found in results.", "Info",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ── Results Table ──────────────────────────────────────────────────────

    private void clearResultsTable() {
        ((DefaultTableModel) resultsTable.getModel()).setRowCount(0);
    }

    private void updateResultsTable(ExtractionResult result) {
        DefaultTableModel model = (DefaultTableModel) resultsTable.getModel();
        model.setRowCount(0);

        Map<String, ExtractedField> extractedMap = new LinkedHashMap<>();
        for (ExtractedField f : result.getFields()) {
            extractedMap.put(f.getFieldName(), f);
        }

        Set<String> allFields = new LinkedHashSet<>();
        if (!expectedFieldNames.isEmpty()) {
            allFields.addAll(expectedFieldNames);
        } else {
            for (ExtractionRule r : extractionRules) allFields.add(r.getMenuName());
        }

        int foundCount = 0;
        for (String name : allFields) {
            if (extractedMap.containsKey(name)) {
                ExtractedField f = extractedMap.get(name);
                // Distinguish directly-matched fields from auto-derived ones.
                // Derived fields have a value but startIndex = -1 (no text position).
                boolean isDerived = f.getStartIndex() < 0
                        && f.getValue() != null && !f.getValue().isBlank();
                String status = isDerived ? "DERIVED" : "FOUND";
                model.addRow(new Object[]{
                        f.getFieldName(),
                        f.getValue() + (isDerived ? "  ★" : ""),  // star marker for derived
                        String.format("%.2f", f.getConfidence()),
                        status
                });
                foundCount++;
            } else {
                model.addRow(new Object[]{name, "(not found)", "0.00", "NOT_FOUND"});
            }
        }

        applyColorCoding();
        LOGGER.info("Demo results: " + foundCount + " / " + allFields.size() + " found");
    }

    private void applyColorCoding() {
        resultsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    Object status = table.getValueAt(row, 3);
                    if ("FOUND".equals(status)) {
                        c.setBackground(new Color(144, 238, 144));  // light green
                        c.setForeground(Color.BLACK);
                    } else if ("DERIVED".equals(status)) {
                        c.setBackground(new Color(173, 216, 230));  // light blue = auto-derived
                        c.setForeground(new Color(0, 50, 120));
                    } else if ("NOT_FOUND".equals(status)) {
                        c.setBackground(new Color(255, 192, 203));  // light red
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

    // ── Field Definitions ──────────────────────────────────────────────────

    /**
     * Loads field definitions from idoc fields.xlsx found in the working directory
     * (or common relative paths). Safe to call even when the file is absent.
     */
    private void loadFieldDefinitions() {
        try {
            File excelFile = resolveExcelFile();

            if (excelFile != null && excelFile.exists()) {
                List<FieldDefinition> defs =
                        ExcelFieldLoader.loadFieldDefinitions(excelFile.getAbsolutePath());

                expectedFieldNames = new ArrayList<>();
                for (FieldDefinition d : defs) expectedFieldNames.add(d.getMenuName());

                extractionRules = ExcelFieldLoader.createRulesFromDefinitions(defs);
                FieldMapper.init(defs);
                updateRulesTable();
                LOGGER.info("Demo: loaded " + extractionRules.size()
                        + " rules from " + excelFile.getAbsolutePath());
            } else {
                LOGGER.warning("Demo: idoc fields.xlsx not found -- proceeding with empty rules");
                statusLabel.setText(
                        "Warning: idoc fields.xlsx not found -- field extraction will be empty");
            }

            textExtractor = new TextExtractor();
            LOGGER.info("Demo: TextExtractor initialized");

        } catch (Exception ex) {
            LOGGER.severe("Demo: error loading field definitions: " + ex.getMessage());
        }
    }

    /**
     * Looks for idoc fields.xlsx in the current working directory and a few
     * relative paths so the demo works from IDE or from the target/ jar folder.
     */
    private File resolveExcelFile() {
        String[] candidates = {
            "idoc fields.xlsx",
            "../idoc fields.xlsx",
            "../../idoc fields.xlsx",
        };
        for (String c : candidates) {
            File f = new File(c);
            if (f.exists()) return f;
        }
        return null;
    }

    private void updateRulesTable() {
        DefaultTableModel model = (DefaultTableModel) rulesTable.getModel();
        model.setRowCount(0);
        for (ExtractionRule r : extractionRules) {
            model.addRow(new Object[]{
                    r.getMenuName(),
                    r.getSapFieldName(),
                    r.getSqlFieldType(),
                    String.join(", ", r.getKeywords()),
                    r.hasListValues() ? String.join(", ", r.getListValues()) : "(free text)"
            });
        }
    }
}
