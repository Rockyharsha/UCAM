package mechecklist;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.logging.Logger;

/**
 * Generates a PDF checklist completion report.
 *
 * Uses OpenPDF (com.lowagie.text API) – matches the reference pdf-code.txt style:
 *   - Header : company logo (left) + job/document info (right)
 *   - Body   : table with Step | SubProcess | Checkpoint | Status | Engineer | Date
 *   - Footer : page X / total  +  separator line  +  company text
 */
public class PdfGenerator {

    private static final Logger LOGGER = Logger.getLogger(PdfGenerator.class.getName());

    // ── Colour palette ────────────────────────────────────────────────────
    private static final Color HDR_BG    = new Color(41, 98, 155);    // dark blue header row
    private static final Color HDR_FG    = Color.WHITE;
    private static final Color ROW_ALT   = new Color(235, 241, 250);  // alternating row tint
    private static final Color ROW_WHITE = Color.WHITE;
    private static final Color OK_COLOR  = new Color(198, 239, 206);  // light green for OK
    private static final Color REV_COLOR = new Color(255, 235, 156);  // light yellow for REVIEW
    private static final Color FOOT_COL  = new Color(120, 120, 120);
    private static final Color FOOT_COL2 = new Color(80,  80,  80);
    private static final Color GRP_BG    = new Color(211, 211, 211);  // group header (from reference)

    private static final String FOOTER_TEXT = "Ascent Circuits – ME Checklist Report";

    // ── Fonts ─────────────────────────────────────────────────────────────
    private static final Font TITLE_FONT   = new Font(Font.HELVETICA, 15, Font.BOLD,   new Color(30, 30, 60));
    private static final Font SUBTITLE     = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(60, 60, 60));
    private static final Font COL_HDR_FONT = new Font(Font.HELVETICA, 10, Font.BOLD,   HDR_FG);
    private static final Font CELL_FONT    = new Font(Font.HELVETICA,  9, Font.NORMAL, Color.BLACK);
    private static final Font CELL_BOLD    = new Font(Font.HELVETICA,  9, Font.BOLD,   Color.BLACK);
    private static final Font FOOT_FONT    = new Font(Font.HELVETICA,  8, Font.NORMAL, FOOT_COL);
    private static final Font FOOT_FONT2   = new Font(Font.HELVETICA,  9, Font.NORMAL, FOOT_COL2);

    // ─────────────────────────────────────────────────────────────────────
    // Public API
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Generate a checklist completion PDF.
     *
     * @param conn         live DB connection (not closed by this method)
     * @param pTable       jobdata table name (e.g. "09-06-2026_2_1")
     * @param jobName      human-readable job name shown in the header
     * @param processName  process name shown in the header
     * @param cusId        customer schema ID (e.g. "1")
     * @param outputPath   full file path for the output PDF
     */
    public static void generate(Connection conn,
                                String pTable,
                                String jobName,
                                String procId,
                                String cusId,
                                String outputPath) throws Exception {

        // ── Resolve process name from DB (fall back to raw ID if lookup fails) ─
        String processName = procId;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT process FROM ucam.process WHERE idprocess='" + procId + "' LIMIT 1")) {
            if (rs.next()) processName = rs.getString("process");
        } catch (Exception ignore) {}

        // ── Resolve engineer name from the most recent engineer on this job ─────
        String engineerName = "";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT engineer FROM `jobdata`.`" + pTable
                     + "` WHERE engineer > 0 ORDER BY chkorder DESC LIMIT 1")) {
            if (rs.next()) {
                int eid = rs.getInt("engineer");
                try (Statement s2 = conn.createStatement();
                     ResultSet r2 = s2.executeQuery(
                             "SELECT name FROM ucam.emplyoee WHERE idemplyoee='" + eid + "' LIMIT 1")) {
                    if (r2.next()) engineerName = r2.getString("name");
                }
            }
        } catch (Exception ignore) {}

        FileOutputStream fos = new FileOutputStream(outputPath);
        Document doc = new Document(PageSize.A4, 36, 36, 60, 55);
        PdfWriter writer = PdfWriter.getInstance(doc, fos);
        writer.setPageEvent(new FooterEvent());
        doc.open();

        // ── Header ───────────────────────────────────────────────────────
        addHeader(doc, jobName, processName, pTable, engineerName);

        // ── Summary info row ─────────────────────────────────────────────
        addSummaryRow(doc, conn, pTable);

        // ── Main data table ───────────────────────────────────────────────
        addDataTable(doc, conn, pTable, cusId);

        // ── Footer note ───────────────────────────────────────────────────
        addFooterNote(doc);

        doc.close();
        fos.close();
        LOGGER.info("PDF generated: " + outputPath);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Header
    // ─────────────────────────────────────────────────────────────────────

    private static void addHeader(Document doc, String jobName, String processName, String docNo, String engineerName)
            throws Exception {
        PdfPTable hdrTable = new PdfPTable(2);
        hdrTable.setWidthPercentage(100);
        hdrTable.setWidths(new float[]{1.4f, 2.6f});
        hdrTable.setSpacingAfter(14);

        // Left – logo
        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logoCell.setPadding(4);
        try (InputStream is = PdfGenerator.class.getResourceAsStream("Ascent-Circuits-Logo.png")) {
            if (is != null) {
                Image logo = Image.getInstance(readBytes(is));
                logo.scaleToFit(140, 55);
                logoCell.addElement(logo);
            } else {
                Paragraph p = new Paragraph("ASCENT CIRCUITS",
                        new Font(Font.HELVETICA, 13, Font.BOLD, new Color(27, 94, 32)));
                logoCell.addElement(p);
            }
        }
        hdrTable.addCell(logoCell);

        // Right – title block
        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        titleCell.setPadding(4);

        Paragraph title = new Paragraph("ME Checklist Report", TITLE_FONT);
        title.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(title);

        Paragraph jobPara = new Paragraph("Job: " + jobName + "   |   Process: " + processName
                + (engineerName != null && !engineerName.isEmpty() ? "   |   Engineer: " + engineerName : ""), SUBTITLE);
        jobPara.setAlignment(Element.ALIGN_RIGHT);
        jobPara.setSpacingBefore(3);
        titleCell.addElement(jobPara);

        Paragraph docPara = new Paragraph("Document: " + docNo, SUBTITLE);
        docPara.setAlignment(Element.ALIGN_RIGHT);
        docPara.setSpacingBefore(2);
        titleCell.addElement(docPara);

        String datePara = "Generated: " + new SimpleDateFormat("dd-MMM-yyyy HH:mm").format(new java.util.Date());
        Paragraph dp = new Paragraph(datePara, SUBTITLE);
        dp.setAlignment(Element.ALIGN_RIGHT);
        dp.setSpacingBefore(2);
        titleCell.addElement(dp);

        hdrTable.addCell(titleCell);
        doc.add(hdrTable);

        // Divider line
        PdfPTable line = new PdfPTable(1);
        line.setWidthPercentage(100);
        line.setSpacingAfter(10);
        PdfPCell lineCell = new PdfPCell(new Phrase(" "));
        lineCell.setBorder(Rectangle.BOTTOM);
        lineCell.setBorderColor(new Color(41, 98, 155));
        lineCell.setBorderWidth(1.5f);
        lineCell.setPaddingBottom(0);
        line.addCell(lineCell);
        doc.add(line);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Summary row
    // ─────────────────────────────────────────────────────────────────────

    private static void addSummaryRow(Document doc, Connection conn, String pTable)
            throws Exception {
        int total = 0, okCount = 0, reviewCount = 0;
        String startDate = "-", endDate = "-";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT COUNT(*) as total,"
                     + " SUM(CASE WHEN verified='1' THEN 1 ELSE 0 END) as ok_cnt,"
                     + " SUM(CASE WHEN verified='2' THEN 1 ELSE 0 END) as rev_cnt,"
                     + " MIN(startdate) as sd, MAX(enddate) as ed"
                     + " FROM `jobdata`.`" + pTable + "`")) {
            if (rs.next()) {
                total       = rs.getInt("total");
                okCount     = rs.getInt("ok_cnt");
                reviewCount = rs.getInt("rev_cnt");
                Timestamp sd = rs.getTimestamp("sd");
                Timestamp ed = rs.getTimestamp("ed");
                if (sd != null) startDate = new SimpleDateFormat("dd-MMM-yyyy HH:mm").format(sd);
                if (ed != null) endDate   = new SimpleDateFormat("dd-MMM-yyyy HH:mm").format(ed);
            }
        }

        PdfPTable sumTable = new PdfPTable(4);
        sumTable.setWidthPercentage(100);
        sumTable.setSpacingAfter(12);
        sumTable.setWidths(new float[]{1f, 1f, 1.5f, 1.5f});

        addSumCell(sumTable, "Total Steps", String.valueOf(total),     new Color(220,230,241));
        addSumCell(sumTable, "OK",          String.valueOf(okCount),   new Color(198,239,206));
        addSumCell(sumTable, "Started",     startDate,                 new Color(255,243,220));
        addSumCell(sumTable, "Completed",   endDate,                   new Color(255,243,220));
        doc.add(sumTable);
    }

    private static void addSumCell(PdfPTable t, String label, String value, Color bg) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(bg);
        cell.setBorder(Rectangle.BOX);
        cell.setBorderColor(new Color(180, 180, 200));
        cell.setPadding(6);
        Paragraph lbl = new Paragraph(label,
                new Font(Font.HELVETICA, 8, Font.BOLD, new Color(80, 80, 100)));
        lbl.setAlignment(Element.ALIGN_CENTER);
        Paragraph val = new Paragraph(value,
                new Font(Font.HELVETICA, 11, Font.BOLD, Color.BLACK));
        val.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(lbl);
        cell.addElement(val);
        t.addCell(cell);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Main data table
    // ─────────────────────────────────────────────────────────────────────

    private static void addDataTable(Document doc, Connection conn, String pTable, String cusId)
            throws Exception {

        // Group by subproc: query jobdata joined to customer checklist table for checkpoint text
        String sql =
            "SELECT jd.chkorder, jd.idsubproc, jd.verified, jd.startdate, jd.enddate,"
            + " c.checkpoint, sp.subproc as subproc_name, sp.subprocDesc"
            + " FROM `jobdata`.`" + pTable + "` jd"
            + " LEFT JOIN `" + cusId + "`.`checklist` c ON c.idchecklist = jd.idchecklist"
            + " LEFT JOIN ucam.subproc sp ON sp.idsubproc = jd.idsubproc"
            + " ORDER BY jd.chkorder ASC";

        String lastSubproc = null;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            // Column widths: Step | SubProcess | Checkpoint | Status | Date
            PdfPTable currentTable = null;
            int rowIdx = 0;

            while (rs.next()) {
                String subprocName = rs.getString("subproc_name");
                String subprocDesc = rs.getString("subprocDesc");
                String groupLabel  = (subprocName != null ? subprocName : "")
                                   + (subprocDesc != null ? "  –  " + subprocDesc : "");

                // New subproc group → flush old table, add group header, start new table
                if (!groupLabel.equals(lastSubproc)) {
                    if (currentTable != null) doc.add(currentTable);
                    lastSubproc = groupLabel;

                    // Group header row (grey band like reference code)
                    PdfPTable grpHdr = new PdfPTable(1);
                    grpHdr.setWidthPercentage(100);
                    grpHdr.setSpacingBefore(8);
                    grpHdr.setSpacingAfter(0);
                    PdfPCell gc = new PdfPCell(new Phrase(groupLabel,
                            new Font(Font.HELVETICA, 9, Font.BOLD, new Color(40, 40, 80))));
                    gc.setBackgroundColor(GRP_BG);
                    gc.setBorder(Rectangle.NO_BORDER);
                    gc.setPadding(5);
                    grpHdr.addCell(gc);
                    doc.add(grpHdr);

                    // Column header row
                    currentTable = new PdfPTable(5);
                    currentTable.setWidthPercentage(100);
                    currentTable.setWidths(new float[]{0.4f, 1.2f, 4.0f, 0.7f, 1.5f});
                    currentTable.setSpacingAfter(4);
                    addColHeader(currentTable, "Step");
                    addColHeader(currentTable, "SubProcess");
                    addColHeader(currentTable, "Checkpoint");
                    addColHeader(currentTable, "Status");
                    addColHeader(currentTable, "Completed");
                    rowIdx = 0;
                }

                int    chkOrder  = rs.getInt("chkorder");
                String verified  = rs.getString("verified");   // "1"=OK, "2"=REVIEW, null/0=pending
                String checkpoint= rs.getString("checkpoint");
                Timestamp ed     = rs.getTimestamp("enddate");

                String statusLabel;
                Color  statusBg;
                if ("1".equals(verified)) {
                    statusLabel = "OK";      statusBg = OK_COLOR;
                } else if ("2".equals(verified)) {
                    statusLabel = "REVIEW";  statusBg = REV_COLOR;
                } else {
                    statusLabel = "Pending"; statusBg = new Color(245, 245, 245);
                }
                String dateStr = (ed != null)
                        ? new SimpleDateFormat("dd-MMM HH:mm").format(ed) : "-";

                Color rowBg = (rowIdx % 2 == 0) ? ROW_WHITE : ROW_ALT;

                addDataCell(currentTable, String.valueOf(chkOrder),  rowBg, CELL_BOLD,    Element.ALIGN_CENTER);
                addDataCell(currentTable, subprocName != null ? subprocName : "", rowBg, CELL_FONT, Element.ALIGN_LEFT);
                addDataCell(currentTable, checkpoint  != null ? checkpoint  : "", rowBg, CELL_FONT, Element.ALIGN_LEFT);

                // Status cell – colored
                PdfPCell statCell = new PdfPCell(new Phrase(statusLabel,
                        new Font(Font.HELVETICA, 9, Font.BOLD, Color.BLACK)));
                statCell.setBackgroundColor(statusBg);
                statCell.setBorder(Rectangle.BOX);
                statCell.setBorderColor(new Color(200, 200, 210));
                statCell.setBorderWidth(0.4f);
                statCell.setPadding(4);
                statCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                statCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                currentTable.addCell(statCell);

                addDataCell(currentTable, dateStr, rowBg, CELL_FONT, Element.ALIGN_CENTER);
                rowIdx++;
            }
            if (currentTable != null) doc.add(currentTable);
        }
    }

    private static void addColHeader(PdfPTable t, String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, COL_HDR_FONT));
        c.setBackgroundColor(HDR_BG);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        t.addCell(c);
    }

    private static void addDataCell(PdfPTable t, String text, Color bg, Font font, int align) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setBackgroundColor(bg);
        c.setBorder(Rectangle.BOX);
        c.setBorderColor(new Color(200, 200, 210));
        c.setBorderWidth(0.4f);
        c.setPadding(4);
        c.setHorizontalAlignment(align);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        t.addCell(c);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Footer note
    // ─────────────────────────────────────────────────────────────────────

    private static void addFooterNote(Document doc) throws Exception {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.setSpacingBefore(14);

        PdfPCell sep = new PdfPCell(new Phrase(
                "─────────────────────────────────────────────────────────────────────────────────────────────────",
                new Font(Font.HELVETICA, 7, Font.NORMAL, new Color(180,180,180))));
        sep.setBorder(Rectangle.NO_BORDER);
        t.addCell(sep);

        PdfPCell note = new PdfPCell(new Phrase(
                "Status: OK = Checkpoint verified and passed.   REVIEW = Flagged for review.",
                new Font(Font.HELVETICA, 8, Font.ITALIC, new Color(100,100,100))));
        note.setBorder(Rectangle.NO_BORDER);
        note.setBackgroundColor(new Color(245, 245, 248));
        note.setPadding(5);
        t.addCell(note);

        doc.add(t);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────

    private static byte[] readBytes(InputStream is) throws Exception {
        byte[] buf = new byte[is.available()];
        is.read(buf);
        return buf;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Footer page event (matches pdf-code.txt pattern exactly)
    // ─────────────────────────────────────────────────────────────────────

    private static class FooterEvent extends PdfPageEventHelper {

        private PdfTemplate totalPageTemplate;

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            float pageWidth = document.getPageSize().getWidth();
            float y = 22;

            // Page number "X"
            ColumnText.showTextAligned(
                    writer.getDirectContent(),
                    Element.ALIGN_LEFT,
                    new Phrase("Page " + writer.getPageNumber(), FOOT_FONT2),
                    36, y, 0);

            // Template placeholder for " / total"
            if (totalPageTemplate == null) {
                totalPageTemplate = writer.getDirectContent().createTemplate(40, 20);
            }
            writer.getDirectContent().addTemplate(totalPageTemplate, 78, y);

            // Separator line
            float lineY = 36;
            PdfContentByte canvas = writer.getDirectContent();
            canvas.setLineWidth(0.5f);
            canvas.setColorStroke(new Color(180, 180, 200));
            canvas.moveTo(36, lineY);
            canvas.lineTo(pageWidth - 36, lineY);
            canvas.stroke();

            // Footer text right-aligned
            ColumnText.showTextAligned(
                    writer.getDirectContent(),
                    Element.ALIGN_RIGHT,
                    new Phrase(FOOTER_TEXT, FOOT_FONT),
                    pageWidth - 36, y, 0);
        }

        @Override
        public void onCloseDocument(PdfWriter writer, Document document) {
            if (totalPageTemplate != null) {
                int total = writer.getPageNumber();
                ColumnText.showTextAligned(
                        totalPageTemplate,
                        Element.ALIGN_LEFT,
                        new Phrase(" / " + total, FOOT_FONT2),
                        0, 0, 0);
            }
        }
    }
}
