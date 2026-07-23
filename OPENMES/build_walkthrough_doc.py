"""
OpenMES — Ascent Circuits PCB Walkthrough Word Document Generator
Generates a fully formatted .docx with all diagrams represented as tables/text.
"""

from docx import Document
from docx.shared import Pt, RGBColor, Inches, Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
import copy

# ── colour palette ─────────────────────────────────────────────────────────
NAVY      = RGBColor(0x1B, 0x3A, 0x6B)
STEEL     = RGBColor(0x2E, 0x86, 0xAB)
TEAL      = RGBColor(0x2A, 0x9D, 0x8F)
RED       = RGBColor(0xE6, 0x39, 0x46)
AMBER     = RGBColor(0xF4, 0xA2, 0x61)
WHITE     = RGBColor(0xFF, 0xFF, 0xFF)
LIGHT_BG  = RGBColor(0xF1, 0xF8, 0xFC)
YELLOW_BG = RGBColor(0xFF, 0xFD, 0xE7)
GREEN_BG  = RGBColor(0xE8, 0xF5, 0xE9)
LIGHT_RED = RGBColor(0xFF, 0xE0, 0xE0)
GREY_BG   = RGBColor(0xF5, 0xF5, 0xF5)

doc = Document()

# ── page margins ───────────────────────────────────────────────────────────
for section in doc.sections:
    section.top_margin    = Cm(2)
    section.bottom_margin = Cm(2)
    section.left_margin   = Cm(2.2)
    section.right_margin  = Cm(2.2)


# ── helpers ────────────────────────────────────────────────────────────────
def set_cell_bg(cell, rgb: RGBColor):
    tc   = cell._tc
    tcPr = tc.get_or_add_tcPr()
    shd  = OxmlElement('w:shd')
    hex_color = f"{rgb[0]:02X}{rgb[1]:02X}{rgb[2]:02X}"
    shd.set(qn('w:val'),   'clear')
    shd.set(qn('w:color'), 'auto')
    shd.set(qn('w:fill'),  hex_color)
    tcPr.append(shd)


def set_cell_border(cell, border_size=8, color="2E86AB"):
    tc   = cell._tc
    tcPr = tc.get_or_add_tcPr()
    tcBorders = OxmlElement('w:tcBorders')
    for side in ('top', 'left', 'bottom', 'right'):
        bd = OxmlElement(f'w:{side}')
        bd.set(qn('w:val'),   'single')
        bd.set(qn('w:sz'),    str(border_size))
        bd.set(qn('w:space'), '0')
        bd.set(qn('w:color'), color)
        tcBorders.append(bd)
    tcPr.append(tcBorders)


def heading1(text, color=NAVY):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(18)
    p.paragraph_format.space_after  = Pt(6)
    run = p.add_run(text)
    run.bold      = True
    run.font.size = Pt(16)
    run.font.color.rgb = color
    # bottom border line
    pPr = p._p.get_or_add_pPr()
    pBdr = OxmlElement('w:pBdr')
    bottom = OxmlElement('w:bottom')
    bottom.set(qn('w:val'),   'single')
    bottom.set(qn('w:sz'),    '6')
    bottom.set(qn('w:space'), '1')
    bottom.set(qn('w:color'), '2E86AB')
    pBdr.append(bottom)
    pPr.append(pBdr)
    return p


def heading2(text, color=STEEL):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(14)
    p.paragraph_format.space_after  = Pt(4)
    run = p.add_run(text)
    run.bold      = True
    run.font.size = Pt(13)
    run.font.color.rgb = color
    return p


def heading3(text, color=TEAL):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(10)
    p.paragraph_format.space_after  = Pt(3)
    run = p.add_run(text)
    run.bold      = True
    run.font.size = Pt(11)
    run.font.color.rgb = color
    return p


def body(text, bold=False, italic=False, color=None, size=10):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(2)
    p.paragraph_format.space_after  = Pt(4)
    run = p.add_run(text)
    run.bold   = bold
    run.italic = italic
    run.font.size = Pt(size)
    if color:
        run.font.color.rgb = color
    return p


def bullet(text, level=0, color=None):
    p = doc.add_paragraph(style='List Bullet')
    p.paragraph_format.left_indent   = Inches(0.3 + level * 0.25)
    p.paragraph_format.space_before  = Pt(1)
    p.paragraph_format.space_after   = Pt(1)
    run = p.add_run(text)
    run.font.size = Pt(10)
    if color:
        run.font.color.rgb = color
    return p


def add_banner(title, subtitle="", bg=NAVY, fg=WHITE):
    """Full-width coloured banner via a 1-cell table."""
    tbl = doc.add_table(rows=1, cols=1)
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    cell = tbl.cell(0, 0)
    set_cell_bg(cell, bg)
    cell.width = Inches(6.5)
    p = cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(8)
    p.paragraph_format.space_after  = Pt(8)
    r = p.add_run(title)
    r.bold  = True
    r.font.size  = Pt(18)
    r.font.color.rgb = fg
    if subtitle:
        p.add_run("\n")
        r2 = p.add_run(subtitle)
        r2.font.size = Pt(10)
        r2.font.color.rgb = fg
    doc.add_paragraph()  # spacer


def section_box(text, bg=LIGHT_BG, border_color="2E86AB"):
    tbl = doc.add_table(rows=1, cols=1)
    cell = tbl.cell(0, 0)
    set_cell_bg(cell, bg)
    set_cell_border(cell, color=border_color)
    p = cell.paragraphs[0]
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after  = Pt(6)
    run = p.add_run(text)
    run.font.size = Pt(10)
    doc.add_paragraph()


def two_col_table(rows_data, col_widths=(2.5, 4.0), header=None, hdr_bg=STEEL):
    tbl = doc.add_table(rows=0, cols=2)
    tbl.style = 'Table Grid'
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER

    if header:
        hdr_row = tbl.add_row()
        for i, h in enumerate(header):
            cell = hdr_row.cells[i]
            set_cell_bg(cell, hdr_bg)
            p = cell.paragraphs[0]
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            run = p.add_run(h)
            run.bold = True
            run.font.color.rgb = WHITE
            run.font.size = Pt(10)

    for ri, (left, right) in enumerate(rows_data):
        row = tbl.add_row()
        bg = GREY_BG if ri % 2 == 0 else WHITE
        # Left cell
        lc = row.cells[0]
        set_cell_bg(lc, bg)
        lp = lc.paragraphs[0]
        lr = lp.add_run(left)
        lr.bold = True
        lr.font.size = Pt(9)
        # Right cell
        rc = row.cells[1]
        set_cell_bg(rc, bg)
        rp = rc.paragraphs[0]
        rr = rp.add_run(right)
        rr.font.size = Pt(9)

    doc.add_paragraph()
    return tbl


def wide_table(rows_data, headers, col_widths=None, hdr_bg=STEEL):
    cols = len(headers)
    tbl = doc.add_table(rows=0, cols=cols)
    tbl.style = 'Table Grid'
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr_row = tbl.add_row()
    for i, h in enumerate(headers):
        cell = hdr_row.cells[i]
        set_cell_bg(cell, hdr_bg)
        p = cell.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        run = p.add_run(h)
        run.bold = True
        run.font.color.rgb = WHITE
        run.font.size = Pt(9)

    for ri, row_data in enumerate(rows_data):
        row = tbl.add_row()
        bg = GREY_BG if ri % 2 == 0 else WHITE
        for i, val in enumerate(row_data):
            cell = row.cells[i]
            set_cell_bg(cell, bg)
            p = cell.paragraphs[0]
            run = p.add_run(val)
            run.font.size = Pt(9)
    doc.add_paragraph()
    return tbl


def flow_box(steps, title=None, box_bg=LIGHT_BG, arrow=True):
    """Render a sequential flow as stacked boxes connected by arrows."""
    if title:
        heading3(title)
    for i, (label, detail) in enumerate(steps):
        tbl = doc.add_table(rows=1, cols=1)
        cell = tbl.cell(0, 0)
        set_cell_bg(cell, box_bg)
        set_cell_border(cell, border_size=6, color="2E86AB")
        p = cell.paragraphs[0]
        p.paragraph_format.space_before = Pt(4)
        p.paragraph_format.space_after  = Pt(4)
        run = p.add_run(f"  {label}  ")
        run.bold = True
        run.font.size = Pt(9)
        run.font.color.rgb = NAVY
        if detail:
            run2 = p.add_run(f"\n  {detail}")
            run2.font.size = Pt(8)
            run2.font.color.rgb = RGBColor(0x33, 0x33, 0x33)

        if arrow and i < len(steps) - 1:
            ap = doc.add_paragraph("               ▼")
            ap.paragraph_format.space_before = Pt(0)
            ap.paragraph_format.space_after  = Pt(0)
            ap.runs[0].font.size = Pt(10)
            ap.runs[0].font.color.rgb = STEEL

    doc.add_paragraph()


def callout_box(text, kind="note"):
    colours = {
        "note":      (RGBColor(0xE3, 0xF2, 0xFD), RGBColor(0x1B, 0x3A, 0x6B), "ℹ️  NOTE"),
        "tip":       (GREEN_BG,                    TEAL,                         "💡 TIP"),
        "warning":   (YELLOW_BG,                   RGBColor(0xB7, 0x79, 0x00),  "⚠️  WARNING"),
        "critical":  (LIGHT_RED,                   RED,                          "🚨 CRITICAL"),
    }
    bg, fg, prefix = colours.get(kind, colours["note"])
    tbl = doc.add_table(rows=1, cols=1)
    cell = tbl.cell(0, 0)
    set_cell_bg(cell, bg)
    set_cell_border(cell, border_size=12, color=f"{fg[0]:02X}{fg[1]:02X}{fg[2]:02X}")
    p = cell.paragraphs[0]
    p.paragraph_format.space_before = Pt(5)
    p.paragraph_format.space_after  = Pt(5)
    r1 = p.add_run(prefix + "\n")
    r1.bold = True
    r1.font.size = Pt(9)
    r1.font.color.rgb = fg
    r2 = p.add_run(text)
    r2.font.size = Pt(9)
    doc.add_paragraph()


# ══════════════════════════════════════════════════════════════════════════════
# COVER PAGE
# ══════════════════════════════════════════════════════════════════════════════
add_banner(
    "OpenMES — Ascent Circuits PCB",
    "Manufacturing Execution System\nComplete Walkthrough, ER Diagram & Flowcharts",
    bg=NAVY
)

tbl = doc.add_table(rows=1, cols=2)
tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
left_cell = tbl.cell(0, 0)
right_cell = tbl.cell(0, 1)
set_cell_bg(left_cell,  LIGHT_BG)
set_cell_bg(right_cell, LIGHT_BG)

for label, val in [("Prepared for:", "Ascent Circuits Pvt. Ltd."),
                   ("System:", "OpenMES (open-source Laravel MES)"),
                   ("Environment:", "Local Docker — http://localhost"),
                   ("Admin login:", "admin / D6Sh5RL6XJF712ERf4GC620f")]:
    p = left_cell.paragraphs[0] if label == "Prepared for:" else left_cell.add_paragraph()
    r = p.add_run(f"{label}  ")
    r.bold = True
    r.font.size = Pt(9)
    r2 = p.add_run(val)
    r2.font.size = Pt(9)

for label, val in [("Supervisor demo:", "pcb.supervisor@ascent.local / Sup3rvisor!"),
                   ("Operator demo:", "cnc.operator@ascent.local / Operat0r!"),
                   ("QC Inspector:", "qc.inspector@ascent.local / Operat0r!"),
                   ("Lines seeded:", "15 PCB fab stages")]:
    p = right_cell.paragraphs[0] if label == "Supervisor demo:" else right_cell.add_paragraph()
    r = p.add_run(f"{label}  ")
    r.bold = True
    r.font.size = Pt(9)
    r2 = p.add_run(val)
    r2.font.size = Pt(9)

doc.add_paragraph()
doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 1 — BIG PICTURE
# ══════════════════════════════════════════════════════════════════════════════
heading1("1.  The Big Picture — What OpenMES Does")
body(
    "OpenMES is a digital Travelling Guide Sheet (JTR) that every operator on every line fills in "
    "simultaneously, while a supervisor sees all of it live on one screen. It replaces the manual "
    "paper JTR process currently used at Ascent Circuits."
)
flow_box([
    ("SAP creates a Production Order",
     "SAP PP raises an order with lot no., part no., Gerber specs"),
    ("OpenMES Work Order created",
     "Planner logs into OpenMES → New Work Order → fills JTR custom fields"),
    ("Work Order assigned to first line (Material Cutting)",
     "Status moves from Pending → Accepted → In Progress"),
    ("Operator on tablet ticks each step",
     "Step-by-step checklist with full instructions. Each tick = timestamp + operator ID stored"),
    ("Defect found → Andon / Issue raised",
     "Operator selects defect code (e.g. DRILL_BREAKAGE). Line BLOCKED. Supervisor notified instantly"),
    ("Issue resolved → Line unblocked → next stage",
     "Work Order moves from CNC Drilling → Desmear → PTH → Photo Print → ... → FQC & Packing"),
    ("Work Order DONE → data exported back to SAP",
     "Produced qty, scrap qty, defect log, timestamps → SAP PP confirmation"),
], title="End-to-End Flow")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 2 — ER DIAGRAM (as structured tables)
# ══════════════════════════════════════════════════════════════════════════════
heading1("2.  Data Model — Entity Relationship Overview")
body(
    "The diagram below shows how the key data objects in OpenMES connect to each other. "
    "Every PCB job (Work Order) inherits its process steps from a Process Template "
    "linked to the Product Type. Issues (defects/Andons) are raised against a Work Order and "
    "typed by an Issue Type. Custom Fields extend every Work Order with PCB-specific JTR data."
)

heading2("2.1  Core Entities and Their Fields")

wide_table([
    ["WORK_ORDER",           "order_no (JTR no.)",         "JTR-2026-0001",              "The main production job record"],
    ["WORK_ORDER",           "status",                     "pending|accepted|in_progress|done", "Lifecycle state"],
    ["WORK_ORDER",           "planned_qty / produced_qty", "100 panels / 95 panels",     "Quantity tracking"],
    ["WORK_ORDER",           "custom_fields (JSON)",       "pcb_part_number, sap_no, layer_count, surface_finish…", "JTR-specific PCB data"],
    ["PRODUCT_TYPE",         "code",                       "PCB-4L",                     "4-Layer PCB family"],
    ["PRODUCT_TYPE",         "name",                       "4-Layer PCB",                ""],
    ["LINE",                 "code",                       "CNC-DRL",                    "One fab stage"],
    ["LINE",                 "name",                       "CNC Drilling",               ""],
    ["PROCESS_TEMPLATE",     "name",                       "4-Layer PCB — Standard Flow","Checklist definition"],
    ["PROCESS_TEMPLATE",     "ideal_cycle_minutes",        "680 min",                    "Total planned time"],
    ["TEMPLATE_STEP",        "step_number",                "1 … 21",                     "Ordered checklist steps"],
    ["TEMPLATE_STEP",        "instruction",                "Full POKA YOKE text",        "What operator must do"],
    ["TEMPLATE_STEP",        "estimated_duration_minutes", "10 – 120 min per step",      ""],
    ["WORKSTATION",          "code",                       "DRL-CNC-1",                  "Physical machine"],
    ["WORKSTATION",          "workstation_type",           "cnc_drill / aoi / enig_line…","Machine category"],
    ["ISSUE",                "severity",                   "CRITICAL|HIGH|MEDIUM|LOW",   "Defect priority"],
    ["ISSUE",                "is_blocking",                "true / false",               "Does it stop the line?"],
    ["ISSUE_TYPE",           "code",                       "SM_BUBBLE_CLOT",             "Defect classification code"],
    ["CUSTOM_FIELD_DEFINITION","key",                      "pcb_part_number",            "JTR field key"],
    ["CUSTOM_FIELD_DEFINITION","type",                     "text|select|integer|boolean","Input type"],
    ["SHIFT",                "name",                       "Shift A — Morning",          "06:00 – 14:00"],
    ["MATERIAL",             "code",                       "CCL-FR4-1OZ-35",             "FR-4 CCL stock item"],
], headers=["Entity", "Field", "Example Value", "Purpose"], hdr_bg=NAVY)

heading2("2.2  Relationships at a Glance")
two_col_table([
    ("WORK_ORDER → PRODUCT_TYPE",      "Every job belongs to one product type (e.g. 4-Layer PCB)"),
    ("WORK_ORDER → LINE",              "A job is assigned to one active line (the current fab stage)"),
    ("PRODUCT_TYPE → PROCESS_TEMPLATE","Each PCB type has one or more checklist templates"),
    ("PROCESS_TEMPLATE → TEMPLATE_STEP","A template has up to 21 ordered operator steps"),
    ("TEMPLATE_STEP → WORKSTATION",    "Each step is performed at a specific machine"),
    ("LINE → WORKSTATION",             "A line contains one or more physical machines"),
    ("WORK_ORDER → ISSUE",             "Issues (defects/Andons) are raised against a job"),
    ("ISSUE → ISSUE_TYPE",             "Each issue is classified by a defect code (38 PCB codes seeded)"),
    ("LINE → SHIFT",                   "Each line has up to 3 shifts (A/B/C)"),
    ("USER → LINE",                    "Operators are assigned to specific lines only"),
], header=["Relationship", "Meaning"], hdr_bg=STEEL)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 3 — 15 FAB STAGES FLOW
# ══════════════════════════════════════════════════════════════════════════════
heading1("3.  The 15 PCB Fabrication Stages (Lines)")
body(
    "Every PCB work order passes through these 15 Lines in sequence. Each Line is a "
    "separate station with its own machines (Workstations), operator checklist steps, "
    "shifts, and Andon defect types."
)

stage_data = [
    ("01", "Material Cutting (MAT-CUT)",
     "CUT-AUTO-1 (chainsaw)\nCUT-MAN-1 (manual)\nDEBUR-1",
     "JTR verification → CCL lot issue → cut panel to size → deburr edges",
     "DIM_DELAMINATION, oversize/undersize panels"),
    ("02", "CNC Drilling (CNC-DRL)",
     "DRL-CNC-1/2\nDRL-XRAY-1 (Ant 900XP2B)\nDRL-LASER-1\nHOLE-CHK-1",
     "Load G-code from ME dept → POKA YOKE checklist → drill all holes → hole-checker count",
     "DRILL_BREAKAGE, DRILL_MISALIGN, DRILL_MISSING_HOLES, DRILL_TOOL_LIFE"),
    ("03", "Desmear (DESMEAR)",
     "DSM-LINE-1",
     "Sweller → Permanganate → Neutraliser → Rinse. Chemistry log.",
     "CHEMISTRY_OOS, incomplete desmear"),
    ("04", "PTH / Black Hole (PTH-BH)",
     "PTH-LINE-1",
     "Metallise hole walls. Auto-dose 0.2 sqm/panel. Log gr/L and mS/cm every 2 hrs.",
     "PLATING_VOID, PTH_INCOMPLETE, CHEMISTRY_OOS"),
    ("05", "Inner Layer Photo Print (IL-PHOTO)",
     "IL-LAM-1, IL-EXP-1, IL-DES-1",
     "CLEAN ROOM (21–22°C): Laminate DFPR → UV Expose (−ve film) → DES (Develop-Etch-Strip)",
     "IMG_MISREG, IMG_OPEN, IMG_SHORT, IMG_FILM_DEFECT"),
    ("06", "Inner Layer AOI (IL-AOI)",
     "IL-AOI-1, IL-AOI-2",
     "100% RGB optical inspection of inner copper. Operator disposition: Pass / Rework / Reject.",
     "IMG_OPEN, IMG_SHORT, IMG_PINHOLE, IMG_UNDERCUT"),
    ("07", "Lamination / Pressing (LAMINATE)",
     "PRESS-1, PRESS-2",
     "Stack inner layers + pre-preg sheets per JTR stackup → press cycle (temp/pressure controlled)",
     "DIM_DELAMINATION, thickness OOS"),
    ("08", "Outer Layer Photo Print (OL-PHOTO)",
     "OL-LAM-1, OL-EXP-1, OL-PLATE-1, OL-SES-1",
     "Pattern plating route: Laminate → Expose (+ve film) → Cu plate → Sn plate → SES",
     "IMG_MISREG, PLATING_THIN, IMG_UNDERCUT"),
    ("09", "Outer Layer AOI (OL-AOI)",
     "OL-AOI-1",
     "100% optical inspection of outer copper after etch. Short/open/spacing check.",
     "PCB_SHORT, PCB_OPEN, IMG_PINHOLE"),
    ("10", "Solder Mask — PISM (PISM)",
     "SM-COAT-1, SM-EXP-1, SM-DEV-1, SM-CURE-1",
     "Vertical coater → pre-cure → UV expose → develop (1% Na-carbonate) → final cure 60–150°C",
     "SM_BUBBLE_CLOT, SM_PEEL, SM_MISALIGN, SM_PINHOLE, SM_UNEVEN, SM_OXIDATION"),
    ("11", "Legend / Silkscreen (LEGEND)",
     "LEG-INK-1 (Tztek), LEG-UV-1",
     "CLEAN ROOM: Inkjet print → UV cure. 80°C / 45 min drying. Check all ref designators.",
     "LEG_SMEAR, LEG_MISSING, LEG_MISALIGN"),
    ("12", "Surface Finish (SF-FINISH)",
     "ENIG-LINE-1, OSP-LINE-1, HASL-LINE-1, IMT-LINE-1",
     "Apply per JTR: ENIG (Ni 3–6µm + Au 0.04–0.12µm) / OSP / LF-HASL (270°C) / Imm.Tin",
     "SF_DEWETTING, SF_BLACK_PAD, SF_BARE_CU, SF_THICKNESS_OOS"),
    ("13", "CNC Routing / V-Score (CNC-ROUTE)",
     "ROUTE-1, VSCORE-1",
     "Route board profile + V-score (30–33% depth). Dimensional check ±0.1mm. Edge inspection.",
     "DIM_ROUTING, DIM_DELAMINATION"),
    ("14", "Bare Board Test — BBT (BBT)",
     "BBT-FP-1, BBT-FP-2",
     "100% flying probe test. Load test program from Gerber netlist. Continuity + isolation check.",
     "PCB_SHORT, PCB_OPEN, PCB_ISOLATION_FAIL"),
    ("15", "Final QC & Packing (FQC-PACK)",
     "FQC-STN-1/2, PACK-STN-1",
     "IPC-6012 visual + dimensional (±0.1mm) + bow/twist (≤0.75%). Vacuum pack + lot label + CoC.",
     "DIM_WARP_TWIST, any cosmetic defects"),
]

wide_table(
    [[s[0], s[1], s[2].replace("\n", " / "), s[3][:80] + "…" if len(s[3]) > 80 else s[3], s[4]] for s in stage_data],
    headers=["#", "Line (Code)", "Machines", "What Happens", "Key Defect Codes"],
    hdr_bg=NAVY,
)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 4 — PROCESS TEMPLATES
# ══════════════════════════════════════════════════════════════════════════════
heading1("4.  Process Templates — Operator Checklists")
body(
    "A Process Template is the digital equivalent of the step column on a JTR. When a Work Order "
    "starts, OpenMES uses the template for that product type to generate the checklist. "
    "Three templates are seeded for Ascent Circuits:"
)

two_col_table([
    ("4-Layer PCB — Standard Flow", "21 steps  |  ~680 min total  |  Used for 4-layer ECU, telecom, PSU boards"),
    ("2-Layer PCB — Fabrication Flow", "13 steps  |  ~480 min total  |  Simplified flow (no inner layer AOI / lamination)"),
    ("HDI PCB — Microvia Flow", "16 steps  |  ~730 min total  |  Laser drill microvias, sequential build-up, IPC Class 3"),
], header=["Template", "Details"], hdr_bg=STEEL)

heading2("4.1  4-Layer PCB — All 21 Steps")

step_data_4l = [
    ("1",  "JTR Verification",                 "10",  "Verify Part No., SAP No., Lot No., Layer count, Panel size, Pre-preg, Cu weight. Raise GERBER_MISMATCH if any mismatch."),
    ("2",  "Material Cutting",                 "30",  "POKA YOKE: Check sheet size vs JTR. Cut on auto chainsaw ±0.5mm. Deburr all edges. Record CCL lot no."),
    ("3",  "CNC Drilling",                     "60",  "Load G-code from ME dept. POKA YOKE: backboard, bit regrind level, file name match. Drill all holes. Hole-checker count verification."),
    ("4",  "Desmear",                          "45",  "Run Sweller → Permanganate → Neutraliser. Check chemistry before loading. Conveyor speed per SOP."),
    ("5",  "PTH / Black Hole",                 "60",  "Load BH line: Load → Pre-etch → BH1 → Air blow → Dryer → BH2 → Micro-etch → Anti-tarnish → Unload. Auto-dose 0.2 sqm/panel. Log gr/L + mS/cm."),
    ("6",  "IL Photo Print — Clean Room Entry","30",  "Gown up. Pre-clean: Cleaner → Rinse → Pre-dip → Micro-etch → Dryer. Laminate DFPR (heat + pressure)."),
    ("7",  "IL UV Exposure",                   "20",  "Load −ve film artwork. Check film for dust/scratches. Expose UV. Confirm blue (polymerised) and grey zones correct."),
    ("8",  "IL DES (Develop-Etch-Strip)",       "40",  "Developer (1% Na-carbonate) → Etcher → Stripper. Monitor conveyor speed, temp, pH. Visual check first panel."),
    ("9",  "IL AOI",                           "30",  "RGB AOI inspection. Verify flagged defects under magnification. Disposition: Pass / Rework / Reject. Log defect codes."),
    ("10", "Lamination (Multilayer Press)",     "120", "Stack inner layers + pre-preg per JTR stackup. Press cycle (temp/pressure profile). Measure panel thickness ±10%."),
    ("11", "OL Photo Print — Clean Room",      "40",  "Laminate DFPR on outer surfaces. Expose +ve film. Develop."),
    ("12", "Cu + Sn Plating (Pattern)",        "90",  "Electroplate Cu target 25µm in holes (IPC-6012 Class 2). Check bath chemistry. XRF thickness verification."),
    ("13", "OL SES (Strip-Etch-Strip)",         "45",  "Strip DFR → Ammoniacal etch removes unwanted Cu (Sn protects tracks) → Strip Sn. Check line width vs JTR spec."),
    ("14", "OL AOI",                           "30",  "RGB AOI outer copper. Defect disposition. Log: PCB_SHORT, PCB_OPEN, IMG_PINHOLE, IMG_UNDERCUT."),
    ("15", "Solder Mask (PISM)",               "60",  "Coat → Pre-cure → UV expose → Develop (1% Na-carbonate) → Final cure 60–150°C. Inspect: bubbles, clots, peeling, misalignment."),
    ("16", "Legend / Silkscreen Printing",     "30",  "Clean room (21–22°C). Inkjet (Tztek). UV cure energy, conveyor speed, ink pressure. Dry 80°C / 45 min. Check all ref designators."),
    ("17", "Surface Finish",                   "60",  "ENIG: Cleaner → Micro-etch → Activator → Ni plate (3–6µm) → Au (0.04–0.12µm). pH: Ni 4.8–5.3 every 4hr; Au 5.0–5.8 every 2hr."),
    ("18", "CNC Routing / V-Score",            "30",  "Load routing program (verify vs JTR). Route profile. V-score if specified. Dimensional check ±0.1mm. Inspect cut edges."),
    ("19", "Bare Board Test (BBT)",            "45",  "100% flying probe. Load test program from Gerber netlist. Pass: continuity OK + isolation OK. Fail: mark + segregate board."),
    ("20", "Final QC Inspection (FQC)",        "30",  "IPC-6012: dimensional (±0.1mm), bow/twist (≤0.75%), visual (no scratches/residue), surface finish, legend, SM, routing. QC stamp on JTR."),
    ("21", "Packing & Dispatch",               "20",  "Anti-static → Vacuum seal → moisture barrier + desiccant → lot label (Part/SAP/Lot/Qty/Rev/Date) → outer carton → CoC attached."),
]
wide_table(step_data_4l,
           headers=["Step", "Name", "Est. Min", "Operator Instruction Summary"],
           hdr_bg=NAVY)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 5 — ANDON / ISSUE TYPES
# ══════════════════════════════════════════════════════════════════════════════
heading1("5.  Andon / Issue Types — 38 PCB Defect Codes")
body(
    "When an operator finds a problem during any step, they press 'Raise Issue' on their tablet. "
    "They select the defect code from the dropdown. If the issue is marked BLOCKING, "
    "the entire line stops (shown as BLOCKED in red on the supervisor dashboard) until "
    "the issue is resolved by a supervisor or engineer."
)

issue_data = [
    # Electrical
    ("PCB_SHORT",           "CRITICAL", "YES", "Short Circuit — copper bridge between two nets"),
    ("PCB_OPEN",            "CRITICAL", "YES", "Open Circuit — broken trace or failed via"),
    ("PCB_ISOLATION_FAIL",  "CRITICAL", "YES", "Isolation test failure at BBT"),
    # Drilling
    ("DRILL_BREAKAGE",      "CRITICAL", "YES", "Drill bit broken inside panel — stop machine immediately"),
    ("DRILL_MISALIGN",      "HIGH",     "YES", "Hole position deviates beyond tolerance from Gerber"),
    ("DRILL_MISSING_HOLES", "HIGH",     "YES", "Hole count from hole-checker ≠ CNC program"),
    ("DRILL_BURR",          "MEDIUM",   "NO",  "Epoxy/Cu burr inside or around drilled hole"),
    ("DRILL_TOOL_LIFE",     "HIGH",     "YES", "Regrind bit exceeded allowed hole count"),
    # Imaging
    ("IMG_OPEN",            "HIGH",     "YES", "Missing Cu line or pad after DES"),
    ("IMG_SHORT",           "HIGH",     "YES", "Cu bridge on imaged layer after DES"),
    ("IMG_PINHOLE",         "MEDIUM",   "NO",  "Small void in copper — contamination or resist defect"),
    ("IMG_MISREG",          "CRITICAL", "YES", "Artwork film misaligned to panel"),
    ("IMG_UNDERCUT",        "MEDIUM",   "NO",  "Trace width narrower than design due to over-etch"),
    ("IMG_FILM_DEFECT",     "HIGH",     "YES", "Dust/scratch/damage on photo tool"),
    # Plating
    ("PLATING_VOID",        "CRITICAL", "YES", "No Cu on section of hole wall — reliability failure"),
    ("PLATING_THIN",        "HIGH",     "YES", "Cu thickness below IPC-6012 minimum"),
    ("PLATING_NODULE",      "MEDIUM",   "NO",  "Rough nodular Cu surface"),
    ("PTH_INCOMPLETE",      "CRITICAL", "YES", "Hole wall not fully metallised after PTH/BH"),
    # Solder Mask
    ("SM_PEEL",             "HIGH",     "YES", "Solder mask detaching — adhesion failure"),
    ("SM_BUBBLE_CLOT",      "HIGH",     "YES", "Gas trapped under SM / ink clot causing raised blob"),
    ("SM_OXIDATION",        "MEDIUM",   "NO",  "SM surface dull or discoloured"),
    ("SM_MISALIGN",         "HIGH",     "YES", "SM exposure shifted — pads covered or traces exposed"),
    ("SM_PINHOLE",          "MEDIUM",   "NO",  "Small void in SM exposing Cu in non-pad area"),
    ("SM_UNEVEN",           "MEDIUM",   "NO",  "SM thickness variation across board surface"),
    # Surface Finish
    ("SF_DEWETTING",        "HIGH",     "YES", "Surface finish not wetting on pad"),
    ("SF_BLACK_PAD",        "CRITICAL", "YES", "ENIG black pad — hyper-corrosion of Ni under Au"),
    ("SF_BARE_CU",          "HIGH",     "YES", "Pads with no surface finish applied"),
    ("SF_THICKNESS_OOS",    "HIGH",     "YES", "ENIG Ni/Au or Sn thickness outside IPC spec"),
    # Legend
    ("LEG_SMEAR",           "MEDIUM",   "NO",  "Silkscreen ink bled beyond character boundary"),
    ("LEG_MISSING",         "LOW",      "NO",  "Reference designator not printed or partial"),
    ("LEG_MISALIGN",        "MEDIUM",   "NO",  "Silkscreen not correctly positioned vs pads"),
    # Dimensional
    ("DIM_WARP_TWIST",      "HIGH",     "YES", "Board bow/twist exceeds IPC-6012 tolerance (>0.75%)"),
    ("DIM_ROUTING",         "HIGH",     "YES", "Board outline dimension outside tolerance after routing"),
    ("DIM_DELAMINATION",    "CRITICAL", "YES", "Layer-to-layer separation — typically at cut edges"),
    # Operational
    ("MACHINE_BREAKDOWN",   "CRITICAL", "YES", "Equipment failure stopping production"),
    ("CHEMISTRY_OOS",       "HIGH",     "YES", "Process chemistry outside control limits"),
    ("GERBER_MISMATCH",     "CRITICAL", "YES", "CNC program or artwork does not match JTR Gerber"),
    ("POKA_YOKE_FAIL",      "HIGH",     "YES", "Safety / setup checklist item not satisfied"),
    ("QUALITY_HOLD",        "CRITICAL", "YES", "Engineering quality hold — lot pending review"),
]
wide_table(issue_data,
           headers=["Code", "Severity", "Blocking?", "Description"],
           hdr_bg=NAVY)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 6 — CUSTOM FIELDS / JTR DATA
# ══════════════════════════════════════════════════════════════════════════════
heading1("6.  Custom Work Order Fields — JTR / PCB Specifications")
body(
    "These 22 fields appear on every Work Order in OpenMES under the 'Custom Fields' panel. "
    "They correspond to the JTR (Travelling Guide Sheet) data that SAP and the customer "
    "provide for each PCB lot."
)

field_data = [
    ("pcb_part_number",     "Text",       "YES", "Customer part number from Gerber/SAP"),
    ("pcb_revision",        "Text",       "YES", "Gerber data revision (e.g. Rev C)"),
    ("sap_order_number",    "Text",       "YES", "SAP production order number"),
    ("customer_name",       "Text",       "YES", "End customer / OEM name"),
    ("purchase_order_no",   "Text",       "NO",  "Customer PO reference"),
    ("layer_count",         "Integer",    "YES", "Number of copper layers (1–32)"),
    ("board_thickness",     "Number",     "YES", "Finished board thickness in mm (0.2–6.4)"),
    ("base_material",       "Dropdown",   "YES", "FR-4 / FR-4 High-Tg / Rogers / Polyimide / Aluminium"),
    ("copper_weight_outer", "Dropdown",   "YES", "0.5 oz / 1 oz / 2 oz / 3 oz"),
    ("copper_weight_inner", "Dropdown",   "NO",  "0.5 oz / 1 oz / 2 oz (multilayer)"),
    ("surface_finish",      "Dropdown",   "YES", "ENIG / OSP / LF-HASL / Leaded HASL / Imm.Tin / Imm.Ag"),
    ("solder_mask_color",   "Dropdown",   "YES", "Green (default) / Black / Blue / Red / White / Pink / Yellow / None"),
    ("legend_color",        "Dropdown",   "NO",  "White (default) / Yellow / Black / None"),
    ("min_trace_space",     "Number",     "YES", "Minimum trace/space in mils"),
    ("min_hole_size",       "Number",     "YES", "Smallest mechanical drill hole in mm"),
    ("board_dimensions",    "Text",       "YES", "Finished board size e.g. 100×80 mm"),
    ("panel_array",         "Text",       "NO",  "Boards per panel e.g. 3×4"),
    ("ipc_class",           "Dropdown",   "YES", "IPC Class 1 / Class 2 (standard) / Class 3 (high reliability)"),
    ("itar_controlled",     "Yes/No",     "NO",  "ITAR restricted board flag"),
    ("ul_marking_required", "Yes/No",     "NO",  "Customer requires UL logo on legend"),
    ("rosh_compliant",      "Yes/No",     "NO",  "RoHS compliance flag"),
    ("gerber_file_ref",     "Text",       "NO",  "SAP document no. or file path to Gerber package"),
]
wide_table(field_data,
           headers=["Field Key", "Input Type", "Required?", "Description"],
           hdr_bg=NAVY)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 7 — UI NAVIGATION GUIDE
# ══════════════════════════════════════════════════════════════════════════════
heading1("7.  UI Navigation — Where to Click and What You See")

heading2("7.1  Sidebar Menu Items")
two_col_table([
    ("📊 Dashboard",        "Live KPI tiles (jobs in progress, blocked lines, daily output). Gantt view of all work orders."),
    ("📋 Work Orders",      "List of all PCB jobs. Filter by status / line / product type. Create new job here."),
    ("🏭 Lines",            "All 15 PCB fab stages. Click a line to see its workstations, shifts, and active jobs."),
    ("📦 Products",         "PCB product types (1L / 2L / 4L / 6L / 8L / HDI / Flex / Rigid-Flex)."),
    ("📝 Process Templates","Operator step checklists. See 4-Layer (21 steps), 2-Layer (13 steps), HDI (16 steps)."),
    ("⚠️ Issues",           "All raised Andon issues across all lines. Filter by severity / line / status."),
    ("🧱 Materials",        "CCL stock, pre-preg, chemicals, consumables, packaging. Lot tracking."),
    ("📊 Analytics",        "Yield by line, OEE, defect frequency charts, shift output, cycle time analysis."),
    ("⚙️ Settings",         "Issue Types, Custom Fields, Shifts, Users, Roles — all admin configuration here."),
], header=["Menu Item", "What You See and Can Do"], hdr_bg=STEEL)

heading2("7.2  Creating a New PCB Work Order — Step by Step")
flow_box([
    ("Sidebar → Work Orders → ➕ New Work Order button",
     "The new Work Order form opens"),
    ("Fill header fields",
     "Order No = JTR number  |  Product Type = 4-Layer PCB  |  Planned Qty = 100  |  Priority = 1–5  |  Due Date"),
    ("Assign Line = Material Cutting",
     "This is always the first fab stage"),
    ("Scroll down → Custom Fields panel appears",
     "Fill in: Part Number, SAP Order No., Layer Count, Surface Finish (dropdown), SM Colour, IPC Class, Board Dimensions"),
    ("Click Save",
     "Work Order created. Status = Pending"),
    ("Click ▶ Start / Accept",
     "Status = Accepted → In Progress. Batch created. 21-step checklist now available."),
    ("Operator on tablet opens the batch",
     "Sees Step 1: JTR Verification with full instruction text"),
    ("Operator ticks ✅ Complete on each step",
     "Timestamp + operator ID recorded. Progress bar advances."),
    ("All 21 steps done → batch closes",
     "Planner moves Work Order to next Line (CNC Drilling) → repeat"),
    ("After Line 15 (FQC & Packing) complete",
     "Status = DONE. Produced qty updated. JTR record complete."),
])

heading2("7.3  Raising an Andon Issue (Simulating a Defect)")
flow_box([
    ("Open any In-Progress Work Order batch",
     "You are on the step checklist page"),
    ("Click 🚨 Raise Issue button",
     "Issue form opens"),
    ("Select Issue Type from dropdown",
     "e.g. SM_BUBBLE_CLOT (HIGH / Blocking) — shows all 38 PCB defect codes"),
    ("Write a description",
     "e.g. 'Bubble cluster found on panel edges after curing, bottom-right quadrant'"),
    ("Submit",
     "Issue saved. If Blocking = YES → Line shows BLOCKED (red) on dashboard"),
    ("Supervisor sees the alert",
     "Sidebar → Issues → new HIGH issue. Clicks to open, assigns to Process Engineer."),
    ("Engineer investigates → Marks RESOLVED",
     "Line UNBLOCKED. Operators continue from where they stopped."),
    ("Issue log stored permanently",
     "Downtime duration, resolver name, and notes all recorded for reports."),
])

callout_box(
    "Try it right now:\n"
    "1. Go to http://localhost and log in as admin\n"
    "2. Open Work Order JTR-2026-0001 (4-Layer ECU board, currently at CNC Drilling)\n"
    "3. Click 'Raise Issue' → select DRILL_BREAKAGE (CRITICAL/Blocking)\n"
    "4. Submit → watch the CNC Drilling line turn BLOCKED on the dashboard\n"
    "5. Go to Issues → resolve the issue → line unblocks",
    kind="tip"
)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 8 — ROLES
# ══════════════════════════════════════════════════════════════════════════════
heading1("8.  Roles and What Each Person Can Do")

wide_table([
    ["Admin",        "admin",                      "All lines",                    "Full system access — configure everything"],
    ["Supervisor",   "rajan.sharma\nSup3rvisor!",  "All 15 lines",                 "See all lines, resolve Andon issues, create/edit Work Orders, view all reports"],
    ["Operator",     "priya.menon\nOperat0r!",      "IL Photo, OL Photo, Laminate", "See only assigned lines. Start/complete steps. Raise issues."],
    ["Operator",     "arjun.pillai\nOperat0r!",     "Desmear, PTH, IL/OL AOI",      "See only assigned lines."],
    ["Operator",     "suresh.nair\nOperat0r!",      "Material Cutting, CNC Drilling","See only assigned lines."],
    ["Operator",     "deepa.kumar\nOperat0r!",      "PISM, Legend, Surface Finish",  "See only assigned lines."],
    ["Operator",     "vijay.krishnan\nOperat0r!",   "CNC Routing, BBT",              "See only assigned lines."],
    ["QC Inspector", "anitha.reddy\nOperat0r!",     "BBT, FQC, IL AOI, OL AOI",     "Inspection steps, defect disposition (Pass/Rework/Reject), sign-off."],
], headers=["Role", "Login", "Lines Visible", "What They Can Do"], hdr_bg=NAVY)

callout_box(
    "Security: An operator assigned to CNC Drilling CANNOT see or touch work orders on the PISM or "
    "Surface Finish lines. The MES enforces line-based access — each person only sees their workspace.",
    kind="note"
)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 9 — ANDON ESCALATION SEQUENCE
# ══════════════════════════════════════════════════════════════════════════════
heading1("9.  Andon Issue Escalation — Who Does What")

flow_box([
    ("OPERATOR raises issue on tablet",
     "Selects defect code e.g. SM_BUBBLE_CLOT (HIGH / Blocking). Writes description. Submits."),
    ("OpenMES marks PISM Line as BLOCKED 🚫",
     "Andon board turns red. Production on that line pauses."),
    ("SUPERVISOR sees 🔔 alert on dashboard",
     "New BLOCKING issue appears. Severity: HIGH. Line: PISM."),
    ("SUPERVISOR opens issue → assigns to Process Engineer",
     "Engineer name linked. Status: Assigned."),
    ("PROCESS ENGINEER investigates",
     "Inspects boards, checks curing oven temperature log, SM chemistry parameters."),
    ("ENGINEER adds resolution notes → marks RESOLVED",
     "e.g. 'Curing oven temp dropped to 55°C. Recalibrated to 80°C. Reworked 3 panels.'"),
    ("OpenMES UNBLOCKS the PISM Line ✅",
     "Andon board turns green. Operators can continue remaining steps on the batch."),
    ("Full audit trail stored",
     "Issue duration, assignee, resolution, panels affected — all queryable in Analytics."),
], title="")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 10 — SHIFTS
# ══════════════════════════════════════════════════════════════════════════════
heading1("10.  Shifts — 3-Shift PCB Factory Configuration")

two_col_table([
    ("Shift A — Morning",   "06:00 – 14:00  |  Monday–Saturday  |  ALL 15 lines running"),
    ("Shift B — Afternoon", "14:00 – 22:00  |  Monday–Saturday  |  Core lines: CNC-DRL, IL-PHOTO, OL-PHOTO, PISM, SF-FINISH, BBT + Desmear, PTH"),
    ("Shift C — Night",     "22:00 – 06:00  |  Monday–Friday    |  Core lines only: CNC-DRL, IL-PHOTO, OL-PHOTO, PISM, SF-FINISH, BBT"),
], header=["Shift", "Timing / Coverage"], hdr_bg=STEEL)

body("Support stages (Cutting, AOI, Legend, Routing, FQC) run Shift A only.")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 11 — MATERIALS
# ══════════════════════════════════════════════════════════════════════════════
heading1("11.  Materials & Stock — What's Seeded")
body("These materials appear in the Materials module and can be linked to Work Order BOMs for consumption tracking.")

mat_data = [
    ("CCL-FR4-1OZ-35",  "FR-4 CCL 1oz Cu 1.6mm",     "CCL",       "sheet", "500",   "100"),
    ("CCL-FR4-2OZ-16",  "FR-4 CCL 2oz Cu 1.6mm",     "CCL",       "sheet", "200",   "50"),
    ("CCL-FR4-05OZ-10", "FR-4 CCL 0.5oz Cu 1.0mm",   "CCL",       "sheet", "100",   "30"),
    ("PP-7628",         "Pre-preg 7628 Style",         "Pre-preg",  "sheet", "1,000", "200"),
    ("PP-2116",         "Pre-preg 2116 Style",         "Pre-preg",  "sheet", "500",   "100"),
    ("PP-1080",         "Pre-preg 1080 (HDI thin)",    "Pre-preg",  "sheet", "300",   "50"),
    ("CHEM-DFPR",       "Dry Film Photo Resist",       "Chemical",  "roll",  "20",    "5"),
    ("CHEM-SM-GREEN",   "Solder Mask — Green (LPI)",   "Chemical",  "kg",    "50",    "10"),
    ("CHEM-SM-BLACK",   "Solder Mask — Black (LPI)",   "Chemical",  "kg",    "20",    "5"),
    ("CHEM-SODCAB",     "Sodium Carbonate (Developer)","Chemical",  "kg",    "100",   "20"),
    ("CHEM-PERM",       "Permanganate Solution",        "Chemical",  "litre", "50",    "10"),
    ("CHEM-LEGEND-WHT", "Legend Ink White (Inkjet)",    "Chemical",  "litre", "10",    "2"),
    ("CONS-DRILLBIT",   "CNC Drill Bits (assorted)",   "Consumable","pcs",   "500",   "100"),
    ("CONS-BACKBOARD",  "Drill Backboard (melamine)",  "Consumable","pcs",   "200",   "50"),
    ("PKG-VACBAG",      "Vacuum Moisture Barrier Bag", "Packaging", "pcs",   "1,000", "200"),
    ("PKG-DESICCANT",   "Silica Gel Desiccant",        "Packaging", "pcs",   "2,000", "500"),
]
wide_table(mat_data,
           headers=["Code", "Name", "Category", "Unit", "Stock", "Min Level"],
           hdr_bg=NAVY)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 12 — DEMO WORK ORDERS
# ══════════════════════════════════════════════════════════════════════════════
heading1("12.  Demo Work Orders — Pre-loaded Jobs")
body("These 7 work orders are already in the system. Use them to explore the MES without creating data from scratch.")

wo_data = [
    ("JTR-2026-0001", "4-Layer PCB",  "100", "In Progress", "CNC Drilling",    "PART-ECU-4L-001",   "SAP-1000001", "Automotive ECU board, ENIG, 100×80mm, IPC Class 2"),
    ("JTR-2026-0002", "2-Layer PCB",  "250", "In Progress", "PISM",            "PART-IND-2L-007",   "SAP-1000002", "Industrial controller, OSP finish"),
    ("JTR-2026-0003", "4-Layer PCB",  "50",  "Accepted",    "BBT",             "PART-TEL-4L-003",   "SAP-1000003", "Telecom board, LF-HASL, 200×150mm"),
    ("JTR-2026-0004", "6-Layer PCB",  "30",  "Pending",     "IL Photo Print",  "PART-SRV-6L-002",   "SAP-1000004", "Server NIC card, ENIG"),
    ("JTR-2026-0005", "4-Layer PCB",  "75",  "DONE ✅",     "FQC & Packing",  "PART-PSU-4L-005",   "SAP-1000005", "Power supply board — completed"),
    ("JTR-2026-0006", "HDI PCB",      "20",  "Pending",     "No line (backlog)","PART-HDI-001",     "SAP-1000006", "Smartphone module, IPC Class 3, microvia"),
    ("JTR-2026-0007", "2-Layer PCB",  "500", "Pending",     "No line (backlog)","PART-LED-2L-012",  "SAP-1000007", "LED driver board, OSP, Blue SM — bulk order"),
]
wide_table(wo_data,
           headers=["JTR No.", "Product", "Qty", "Status", "Current Line", "Part No.", "SAP No.", "Description"],
           hdr_bg=NAVY)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 13 — ANALYTICS
# ══════════════════════════════════════════════════════════════════════════════
heading1("13.  Analytics — Reports You Can See")

two_col_table([
    ("Production Timeline / Gantt", "All Work Orders plotted against time. Due dates, planned vs actual. Navigate to Analytics → Gantt."),
    ("Yield by Line",               "% panels passing each fab stage. Identifies highest-rejection lines."),
    ("Defect Frequency Chart",      "Which issue codes appear most. Pareto chart of defects. Navigate to Analytics → Issues."),
    ("OEE (Overall Equipment Effectiveness)", "Availability × Performance × Quality per line. Available under Analytics."),
    ("Shift Output Summary",        "Panels produced per shift (A/B/C), per day, per week."),
    ("Cycle Time Analysis",         "Planned vs actual time per step and per line. Shows bottlenecks."),
    ("Material Consumption",        "CCL and chemical usage vs. stock levels. Low-stock alerts."),
], header=["Report", "What It Shows / How to Find It"], hdr_bg=STEEL)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 14 — SAP AUTOMATION LOOP
# ══════════════════════════════════════════════════════════════════════════════
heading1("14.  SAP Integration — Automation Road Map")
body(
    "Right now, Work Orders are created manually in OpenMES. The full automation loop below "
    "shows the target state where SAP and OpenMES are connected."
)

flow_box([
    ("SAP PP raises a Production Order",
     "T-code CO01 / COHV. Fields: lot no., part no., Gerber ref., qty, due date."),
    ("CSV export / RFC API call → OpenMES",
     "OpenMES Work Orders → Import CSV uploads the SAP order data. Custom JTR fields pre-filled."),
    ("Work Order auto-created in OpenMES",
     "Status: Pending. Planner assigns line. Process template auto-applied from product type."),
    ("Operators work through all 15 fab stages",
     "Step timestamps, defect codes, qty produced/scrapped logged in real time."),
    ("Work Order completes in OpenMES",
     "Status: DONE. Produced qty, scrap qty, defect log all stored."),
    ("OpenMES → SAP via webhook/CSV",
     "Production confirmation (CO11N equivalent): qty delivered, scrap, actual hours. QM notification for defects."),
    ("SAP stock updated",
     "Goods receipt posted. BOM consumption booked. Customer delivery scheduled."),
], title="Target Full Automation Loop")

callout_box(
    "Current state: Steps 3 → 5 are fully live (operator step tracking, Andon, defect logging, analytics).\n"
    "Steps 1 → 2 (SAP → MES) and Step 6 → 7 (MES → SAP) require the SAP integration module — "
    "this is the next phase of the project.",
    kind="note"
)

callout_box(
    "OpenMES has a built-in CSV import endpoint under Work Orders → Import CSV. "
    "You can already create a scheduled SAP export → import job to automate Work Order creation "
    "without any code changes to OpenMES.",
    kind="tip"
)

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 15 — QUICK REFERENCE
# ══════════════════════════════════════════════════════════════════════════════
heading1("15.  Quick Reference — Logins & URLs")

add_banner("http://localhost  →  Your OpenMES instance", bg=TEAL)

two_col_table([
    ("Admin (full access)",         "admin  /  D6Sh5RL6XJF712ERf4GC620f"),
    ("Shift Supervisor",            "pcb.supervisor@ascent.local  /  Sup3rvisor!"),
    ("Photo / Lamination Operator", "priya.menon@ascent.local  /  Operat0r!"),
    ("CNC / BBT Operator",          "cnc.operator@ascent.local  /  Operat0r!"),
    ("QC Inspector",                "qc.inspector@ascent.local  /  Operat0r!"),
    ("Desmear / PTH / AOI Operator","arjun.pillai@ascent.local  /  Operat0r!"),
    ("Cutting / Drilling Operator", "suresh.nair@ascent.local  /  Operat0r!"),
    ("SM / Legend / Finish Operator","deepa.kumar@ascent.local  /  Operat0r!"),
], header=["Role", "Login Credentials"], hdr_bg=STEEL)

callout_box(
    "If the app is not loading, run in PowerShell from the OPENMES folder:\n"
    "  docker compose up -d\n"
    "Wait ~30 seconds then open http://localhost",
    kind="warning"
)

# ── save ───────────────────────────────────────────────────────────────────
output = r"C:\Users\harsh\Desktop\office\UCAM\OPENMES\OpenMES_PCB_Walkthrough.docx"
doc.save(output)
print(f"SUCCESS → {output}")
