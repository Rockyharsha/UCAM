import openpyxl
from openpyxl.styles import (
    PatternFill, Font, Alignment, Border, Side, GradientFill
)
from openpyxl.utils import get_column_letter

wb = openpyxl.Workbook()

# ─────────────────────────────────────────────────
# COLOR PALETTE
# ─────────────────────────────────────────────────
CLR = {
    "header_bg":    "1B3A6B",   # dark navy
    "header_fg":    "FFFFFF",
    "section_bg":   "2E86AB",   # steel blue
    "section_fg":   "FFFFFF",
    "subsec_bg":    "A8DADC",   # light teal
    "subsec_fg":    "1B3A6B",
    "q_bg":         "F1F8FC",   # very light blue
    "q_alt_bg":     "FFFFFF",
    "answer_bg":    "FFFDE7",   # light yellow — answer cells
    "mandatory_bg": "FFE0E0",   # light red — mandatory fields
    "note_bg":      "E8F5E9",   # light green — notes
    "tab_colors": {
        "Index":          "1B3A6B",
        "0_Overview":     "2E86AB",
        "1_Material":     "457B9D",
        "2_Cutting":      "E63946",
        "3_Drilling":     "2A9D8F",
        "4_Desmear":      "E9C46A",
        "5_PTH":          "F4A261",
        "6_PhotoPrint":   "264653",
        "7_Plating":      "6A4C93",
        "8_OL_AOI":       "1982C4",
        "9_PISM":         "8AC926",
        "10_Legend":      "FF595E",
        "11_Surface":     "6A994E",
        "12_CNC_Route":   "BC6C25",
        "13_BBT":         "023E8A",
        "14_FQC":         "9B2226",
        "15_SAP":         "344E41",
        "16_Roles":       "6D6875",
        "17_Reports":     "BB3E03",
    }
}

thin = Side(border_style="thin", color="CCCCCC")
medium = Side(border_style="medium", color="1B3A6B")
thin_border = Border(left=thin, right=thin, top=thin, bottom=thin)
section_border = Border(left=medium, right=medium, top=medium, bottom=medium)


def hfill(hex_color):
    return PatternFill("solid", fgColor=hex_color)


def hfont(hex_color="000000", bold=False, size=10, name="Calibri"):
    return Font(color=hex_color, bold=bold, size=size, name=name)


def halign(h="left", v="center", wrap=True):
    return Alignment(horizontal=h, vertical=v, wrap_text=wrap)


def set_tab_color(ws, hex_color):
    ws.sheet_properties.tabColor = hex_color


# ─────────────────────────────────────────────────
# HELPERS
# ─────────────────────────────────────────────────
def write_header(ws, title, subtitle=""):
    ws.merge_cells("A1:F1")
    c = ws["A1"]
    c.value = title
    c.fill = hfill(CLR["header_bg"])
    c.font = hfont(CLR["header_fg"], bold=True, size=14)
    c.alignment = halign("center")
    ws.row_dimensions[1].height = 32

    if subtitle:
        ws.merge_cells("A2:F2")
        c2 = ws["A2"]
        c2.value = subtitle
        c2.fill = hfill("2E4A7A")
        c2.font = hfont(CLR["header_fg"], size=10)
        c2.alignment = halign("center")
        ws.row_dimensions[2].height = 18

    # Column headers row
    start_row = 3 if subtitle else 2
    headers = ["#", "Question / Field", "Your Answer", "Unit / Options", "Mandatory?", "Notes / Context"]
    widths   = [5,    55,               30,             18,              12,            35]
    for col, (h, w) in enumerate(zip(headers, widths), 1):
        cell = ws.cell(row=start_row, column=col, value=h)
        cell.fill = hfill(CLR["section_bg"])
        cell.font = hfont(CLR["section_fg"], bold=True, size=10)
        cell.alignment = halign("center")
        cell.border = thin_border
        ws.column_dimensions[get_column_letter(col)].width = w

    ws.row_dimensions[start_row].height = 22
    return start_row + 1  # next available row


def write_section(ws, row, title):
    ws.merge_cells(f"A{row}:F{row}")
    c = ws.cell(row=row, column=1, value=f"  {title}")
    c.fill = hfill(CLR["section_bg"])
    c.font = hfont(CLR["section_fg"], bold=True, size=11)
    c.alignment = halign("left")
    ws.row_dimensions[row].height = 20
    return row + 1


def write_subsection(ws, row, title):
    ws.merge_cells(f"A{row}:F{row}")
    c = ws.cell(row=row, column=1, value=f"      ▸ {title}")
    c.fill = hfill(CLR["subsec_bg"])
    c.font = hfont(CLR["subsec_fg"], bold=True, size=10)
    c.alignment = halign("left")
    ws.row_dimensions[row].height = 16
    return row + 1


def write_q(ws, row, num, question, unit_opts="", mandatory="YES", note="", is_alt=False):
    bg = CLR["mandatory_bg"] if mandatory == "YES" else (CLR["q_alt_bg"] if is_alt else CLR["q_bg"])
    ans_bg = CLR["answer_bg"]

    data = [num, question, "", unit_opts, mandatory, note]
    bgs  = [bg,  bg,       ans_bg, bg,       bg,        CLR["note_bg"] if note else bg]

    for col, (val, cell_bg) in enumerate(zip(data, bgs), 1):
        cell = ws.cell(row=row, column=col, value=val)
        cell.fill = hfill(cell_bg)
        cell.font = hfont(size=9 if col != 1 else 9, bold=(col == 1))
        cell.alignment = halign("left" if col != 1 else "center")
        cell.border = thin_border
    ws.row_dimensions[row].height = 30
    return row + 1


def write_spacer(ws, row):
    ws.row_dimensions[row].height = 8
    return row + 1


# ═══════════════════════════════════════════════════════════════════
# SHEET 0: INDEX
# ═══════════════════════════════════════════════════════════════════
ws0 = wb.active
ws0.title = "Index"
set_tab_color(ws0, CLR["tab_colors"]["Index"])
ws0.column_dimensions["A"].width = 8
ws0.column_dimensions["B"].width = 40
ws0.column_dimensions["C"].width = 55

ws0.merge_cells("A1:C1")
c = ws0["A1"]
c.value = "Ascent Circuits — PCB MES Requirements Questionnaire"
c.fill = hfill(CLR["header_bg"])
c.font = hfont(CLR["header_fg"], bold=True, size=15)
c.alignment = halign("center")
ws0.row_dimensions[1].height = 36

ws0.merge_cells("A2:C2")
c2 = ws0["A2"]
c2.value = "Fill each tab completely. Mandatory fields (pink) must be answered before MES configuration can start."
c2.fill = hfill("2E4A7A")
c2.font = hfont(CLR["header_fg"], size=10)
c2.alignment = halign("center")
ws0.row_dimensions[2].height = 20

idx_headers = ["Tab", "Phase / Topic", "Purpose"]
for col, h in enumerate(idx_headers, 1):
    cell = ws0.cell(row=3, column=col, value=h)
    cell.fill = hfill(CLR["section_bg"])
    cell.font = hfont(CLR["section_fg"], bold=True)
    cell.alignment = halign("center")
    cell.border = thin_border
ws0.row_dimensions[3].height = 20

tabs_index = [
    ("0", "Overview & General Info",        "Company name, site, contacts, SAP details"),
    ("1", "Raw Material / CCL",             "CCL grades, sizes, suppliers, specs"),
    ("2", "Material Cutting",               "Panel sizes, cutting methods, deburring"),
    ("3", "CNC Drilling",                   "Drill types, programs, POKA YOKE, tool life"),
    ("4", "Desmear",                        "Chemical process, modules, parameters"),
    ("5", "PTH / Black Hole",               "Plating methods, modules, parameters"),
    ("6", "Photo Printing (IL & OL)",       "DES/SES, clean room, DFPR, artwork"),
    ("7", "Plating (Panel & Pattern)",      "Cu plating, Sn plating, parameters"),
    ("8", "OL AOI",                         "Inspection criteria, defect codes"),
    ("9", "PISM / Solder Mask",             "SM application, defects, curing"),
    ("10", "Legend / Silkscreen Printing",  "Inkjet/thermal, parameters, clean room"),
    ("11", "Surface Finish",                "ENIG, OSP, HASL, Immersion Tin params"),
    ("12", "CNC Routing & V-Score",         "Routing programs, depth, types"),
    ("13", "BBT (Bare Board Test)",         "Flying probe, bed of nails, acceptance"),
    ("14", "FQC & Packing",                 "Final inspection, JTR, packing checklist"),
    ("15", "SAP Integration",               "SAP fields, JTR data, sync requirements"),
    ("16", "Roles & Permissions",           "Who does what, access levels"),
    ("17", "Reports & Formats",             "JTR format, reports needed, export formats"),
]

for i, (tab, topic, purpose) in enumerate(tabs_index):
    r = 4 + i
    row_bg = CLR["q_bg"] if i % 2 == 0 else CLR["q_alt_bg"]
    for col, val in enumerate([tab, topic, purpose], 1):
        cell = ws0.cell(row=r, column=col, value=val)
        cell.fill = hfill(row_bg)
        cell.font = hfont(size=10)
        cell.alignment = halign()
        cell.border = thin_border
    ws0.row_dimensions[r].height = 18


# ═══════════════════════════════════════════════════════════════════
# SHEET 1: OVERVIEW
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("0_Overview")
set_tab_color(ws, CLR["tab_colors"]["0_Overview"])
r = write_header(ws, "OVERVIEW & GENERAL INFORMATION",
                 "Basic company and site details needed to configure the MES correctly")
r = write_section(ws, r, "Company & Site")
r = write_q(ws, r, 1,  "Official company name as it should appear in MES", "", "YES", "e.g. Ascent Circuits Pvt. Ltd.")
r = write_q(ws, r, 2,  "Factory site / plant name and location", "", "YES", "e.g. Plant 1 - Bangalore")
r = write_q(ws, r, 3,  "Primary contact name for MES project", "", "YES")
r = write_q(ws, r, 4,  "Contact email and phone", "", "YES")
r = write_q(ws, r, 5,  "Number of shifts per day", "1 / 2 / 3", "YES")
r = write_q(ws, r, 6,  "Shift timings (start / end for each shift)", "HH:MM", "YES", "e.g. Shift 1: 06:00–14:00")
r = write_q(ws, r, 7,  "Working days per week", "Days", "YES")
r = write_q(ws, r, 8,  "Target go-live date for MES", "DD-MM-YYYY", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Production Volume")
r = write_q(ws, r, 9,  "Average number of job orders (JTRs) per month", "Count", "YES")
r = write_q(ws, r, 10, "Average panel quantity per job order", "Panels/JTR", "YES")
r = write_q(ws, r, 11, "Peak production volume (panels/day)", "Panels/day", "NO")
r = write_q(ws, r, 12, "Number of active production lines / stages running simultaneously", "Count", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "PCB Product Mix")
r = write_q(ws, r, 13, "Types of PCBs manufactured (check all that apply)", "Single / Double / 4L / 6L / 8L / HDI / Flex / Rigid-Flex", "YES")
r = write_q(ws, r, 14, "Most common layer count produced", "Layers", "YES")
r = write_q(ws, r, 15, "Minimum and maximum board size handled", "mm × mm", "YES")
r = write_q(ws, r, 16, "Minimum trace / space capability", "mil or mm", "YES")
r = write_q(ws, r, 17, "Minimum hole size (mechanical drill)", "mm", "YES")
r = write_q(ws, r, 18, "Minimum hole size (laser drill)", "mm", "NO")
r = write_q(ws, r, 19, "IPC class standard followed", "Class 1 / 2 / 3", "YES", "IPC-6012 / IPC-A-600")
r = write_q(ws, r, 20, "Any ITAR / export-controlled products?", "YES / NO", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 2: RAW MATERIAL / CCL
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("1_Material")
set_tab_color(ws, CLR["tab_colors"]["1_Material"])
r = write_header(ws, "RAW MATERIAL — CCL (Copper Clad Laminate)",
                 "Details about the base materials used in production")
r = write_section(ws, r, "CCL Types & Grades")
r = write_q(ws, r, 1,  "Primary CCL material type", "FR-4 / Rogers / Polyimide / Aluminum / Other", "YES", "You mentioned FR-4 CCL")
r = write_q(ws, r, 2,  "CCL grades / Tg ratings used", "Tg 130 / 150 / 170 / High-Tg", "YES", "e.g. Tg 150°C standard")
r = write_q(ws, r, 3,  "Copper foil weight — inner layers", "1 oz / 2 oz / 0.5 oz", "YES")
r = write_q(ws, r, 4,  "Copper foil weight — outer layers", "1 oz / 2 oz / 3 oz", "YES")
r = write_q(ws, r, 5,  "Standard sheet sizes received from supplier", "mm × mm", "YES")
r = write_q(ws, r, 6,  "CCL thickness range used", "mm", "YES", "e.g. 0.2mm to 3.2mm")
r = write_q(ws, r, 7,  "Pre-preg types and styles used (for multilayer)", "7628 / 2116 / 1080 / etc.", "YES")
r = write_q(ws, r, 8,  "CCL suppliers / brands", "", "NO", "for procurement tracking")
r = write_spacer(ws, r)

r = write_section(ws, r, "Material Receiving & Inspection")
r = write_q(ws, r, 9,  "Is incoming material inspection done (IQC)?", "YES / NO", "YES")
r = write_q(ws, r, 10, "What parameters are checked on incoming CCL?", "", "YES", "e.g. thickness, peel strength, Cu weight")
r = write_q(ws, r, 11, "How is material stored (humidity / temperature control)?", "", "NO")
r = write_q(ws, r, 12, "Lot/batch tracking — how is CCL lot identified?", "", "YES", "Barcode / SAP lot / manual label?")
r = write_q(ws, r, 13, "How long is CCL stored before use (max shelf life)?", "Days", "NO")
r = write_q(ws, r, 14, "Who is responsible for issuing CCL to production?", "Role name", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 3: MATERIAL CUTTING
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("2_Cutting")
set_tab_color(ws, CLR["tab_colors"]["2_Cutting"])
r = write_header(ws, "MATERIAL CUTTING",
                 "Panel cutting from large CCL sheets; deburring process")
r = write_section(ws, r, "Cutting Process")
r = write_q(ws, r, 1,  "Number of cutting machines in use", "Count", "YES")
r = write_q(ws, r, 2,  "Types of cutting machines", "Manual scale / Automatic chainsaw / Shear / Other", "YES", "From your report: manual + auto chainsaw")
r = write_q(ws, r, 3,  "Who provides cutting dimensions?", "Customer Gerber / SAP / JTR / ME dept", "YES")
r = write_q(ws, r, 4,  "Standard panel sizes cut (list all)", "mm × mm", "YES")
r = write_q(ws, r, 5,  "Is panel size different per product type?", "YES / NO", "YES")
r = write_q(ws, r, 6,  "Tolerance on panel cut dimensions", "±mm", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Deburring")
r = write_q(ws, r, 7,  "Deburring method used", "Manual / Machine / Belt grinder / Other", "YES")
r = write_q(ws, r, 8,  "Deburring quality check parameters", "", "YES", "e.g. corner radius, no epoxy feathers, side smoothness")
r = write_q(ws, r, 9,  "Who performs the deburring quality check?", "Role", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Operator Checklist at this Stage")
r = write_q(ws, r, 10, "What does the operator verify before starting cutting?", "", "YES", "e.g. JTR match, sheet lot no., machine setup")
r = write_q(ws, r, 11, "What does the operator record after cutting?", "", "YES", "e.g. panel qty, any rejections, lot no.")
r = write_q(ws, r, 12, "Are there POKA YOKE / safety checks at this stage?", "YES / NO — describe", "YES")
r = write_q(ws, r, 13, "Typical defects / rejections at this stage", "", "YES", "e.g. oversize, undersize, delamination edge")
r = write_q(ws, r, 14, "What happens to rejected panels? Scrap / rework?", "Scrap / Rework / Hold", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 4: CNC DRILLING
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("3_Drilling")
set_tab_color(ws, CLR["tab_colors"]["3_Drilling"])
r = write_header(ws, "CNC DRILLING",
                 "Mechanical, laser, and X-ray drilling; drill programs; tool life management")
r = write_section(ws, r, "Drilling Equipment")
r = write_q(ws, r, 1,  "Number and type of CNC drilling machines", "", "YES", "e.g. 3× Excellon, 1× Hitachi")
r = write_q(ws, r, 2,  "Drilling methods used (check all)", "Mechanical / Laser / X-ray / Blind / Buried", "YES")
r = write_q(ws, r, 3,  "X-ray drilling machine model", "", "NO", "From report: Ant 900XP2B mentioned")
r = write_q(ws, r, 4,  "Mounting holes for multilayer boards", "Count (e.g. 3)", "YES", "From report: 3 holes for multilayer, 4 for DS")
r = write_q(ws, r, 5,  "Mounting holes for double-sided boards", "Count (e.g. 4)", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Drill Programs (G-Code / M-Code)")
r = write_q(ws, r, 6,  "How are drill programs loaded to machine?", "USB pen drive / WLAN / DNC server", "YES", "From report: pen-drive or WLAN from ME dept")
r = write_q(ws, r, 7,  "Who prepares and approves drill programs?", "Role", "YES", "ME department?")
r = write_q(ws, r, 8,  "Program version control method", "SAP / Manual register / Folder naming", "YES")
r = write_q(ws, r, 9,  "How is Gerber vs. drill hole count verified?", "Hole checker machine / Manual count / Software", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Drill Bit / Tool Life Management")
r = write_q(ws, r, 10, "Drill bit regrind policy (Regrind 1/2/3 life)", "", "YES", "From report: regrind 1,2,3 based on resharpening cycles")
r = write_q(ws, r, 11, "Max hole count per regrind life (per bit size)", "", "YES", "From report: ~4000 holes mentioned")
r = write_q(ws, r, 12, "How is tool life tracked?", "POKA YOKE sheet / Machine counter / SAP / Manual", "YES")
r = write_q(ws, r, 13, "Who decides when to replace/regrind a bit?", "Role", "YES")
r = write_q(ws, r, 14, "Backboard material used under panels during drilling", "", "YES", "From report: melamine-coated wooden board")
r = write_spacer(ws, r)

r = write_section(ws, r, "Hole Types & Specifications")
r = write_q(ws, r, 15, "Types of holes drilled (check all)", "PTH / Via / Blind / Buried / Mechanical / Laser", "YES")
r = write_q(ws, r, 16, "Min hole diameter (mechanical)", "mm", "YES")
r = write_q(ws, r, 17, "Min hole diameter (laser)", "mm", "NO")
r = write_q(ws, r, 18, "Hole position tolerance", "±mm", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "POKA YOKE & Operator Checks")
r = write_q(ws, r, 19, "What is on the POKA YOKE drilling checklist?", "", "YES", "List all items on the current sheet")
r = write_q(ws, r, 20, "Defects tracked at drilling stage", "", "YES", "e.g. drill breakage, misalignment, missed holes, burr")
r = write_q(ws, r, 21, "What causes a panel to be rejected at drilling?", "", "YES")
r = write_q(ws, r, 22, "Is hole quality checked after drilling? How?", "", "YES", "Hole checker machine mentioned")


# ═══════════════════════════════════════════════════════════════════
# SHEET 5: DESMEAR
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("4_Desmear")
set_tab_color(ws, CLR["tab_colors"]["4_Desmear"])
r = write_header(ws, "DESMEAR",
                 "Chemical removal of epoxy smear from drilled hole walls")
r = write_section(ws, r, "Process Modules & Sequence")
r = write_q(ws, r, 1,  "Full module sequence for Desmear line", "", "YES", "From report: water rinse → sweller → permanganate → neut → mtet")
r = write_q(ws, r, 2,  "Sweller module — chemical name and concentration", "g/L or %", "YES")
r = write_q(ws, r, 3,  "Permanganate module — concentration and temperature", "g/L, °C", "YES")
r = write_q(ws, r, 4,  "Neutraliser module — chemical and parameters", "", "YES")
r = write_q(ws, r, 5,  "Conveyor speed setting", "m/min", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Quality Checks")
r = write_q(ws, r, 6,  "How is desmear quality verified?", "Visual / Cross-section / SEM / Other", "YES")
r = write_q(ws, r, 7,  "Acceptance criteria after desmear", "", "YES", "e.g. clean hole walls, no epoxy residue")
r = write_q(ws, r, 8,  "Defects at this stage", "", "YES", "e.g. incomplete desmear, over-etch")
r = write_q(ws, r, 9,  "Chemical monitoring frequency", "", "YES", "e.g. every 2hrs pH check")
r = write_q(ws, r, 10, "Who monitors the chemistry?", "Role", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 6: PTH / BLACK HOLE
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("5_PTH")
set_tab_color(ws, CLR["tab_colors"]["5_PTH"])
r = write_header(ws, "PTH / BLACK HOLE — METALLISATION",
                 "Making drilled hole walls electrically conductive")
r = write_section(ws, r, "Process Type Used")
r = write_q(ws, r, 1,  "Which process is used?", "PTH (electroless+electrolytic) / Black hole / Both", "YES")
r = write_q(ws, r, 2,  "For PTH: Electroless process — chemical and parameters", "", "YES")
r = write_q(ws, r, 3,  "For PTH: Electrolytic process — current density, time", "A/dm², min", "YES")
r = write_q(ws, r, 4,  "For Black Hole: full module sequence", "", "NO", "From report: Load → Pre-etch → Rinse → Cleaner → BH1 → Air → Dryer → ...")
r = write_spacer(ws, r)

r = write_section(ws, r, "Module Parameters (PTH/BH Line)")
r = write_q(ws, r, 5,  "Conveyor speed", "m/min", "YES")
r = write_q(ws, r, 6,  "Auto-dosing system — based on what?", "m² / panel count / manual", "YES", "From report: 1 panel = 0.2 sqm mentioned")
r = write_q(ws, r, 7,  "Microetch parameters (depth etched)", "micron", "YES", "From report: ~1 micron Cu removed")
r = write_q(ws, r, 8,  "Drying module — temp, pressure, flow rate", "°C / bar / L/min", "YES")
r = write_q(ws, r, 9,  "Chemistry monitoring — which parameters, how often?", "", "YES", "e.g. gr/L, mS/cm, pH — from report")
r = write_spacer(ws, r)

r = write_section(ws, r, "Quality & Defects")
r = write_q(ws, r, 10, "How is PTH/BH quality verified?", "", "YES", "e.g. backlight test, continuity test")
r = write_q(ws, r, 11, "Acceptance criteria for hole metallisation", "", "YES")
r = write_q(ws, r, 12, "Defects at this stage and their codes", "", "YES", "e.g. no conductivity, voids, rough wall")
r = write_q(ws, r, 13, "What triggers a reject at this stage?", "", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 7: PHOTO PRINTING (IL & OL)
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("6_PhotoPrint")
set_tab_color(ws, CLR["tab_colors"]["6_PhotoPrint"])
r = write_header(ws, "PHOTO PRINTING — INNER LAYER & OUTER LAYER",
                 "Dry Film Photo Resist (DFPR) application, exposure, DES / SES processes")
r = write_section(ws, r, "Clean Room")
r = write_q(ws, r, 1,  "Clean room class / ISO level", "ISO 5 / 6 / Class 100 / etc.", "YES")
r = write_q(ws, r, 2,  "Clean room temperature and humidity control", "°C / %RH", "YES", "From report: 21–22°C mentioned for Legend print")
r = write_q(ws, r, 3,  "Who controls clean room access?", "Role", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Inner Layer (IL) Photo Printing — Negative Film")
r = write_subsection(ws, r, "Pre-clean Module")
r = write_q(ws, r, 4,  "Pre-clean chemicals and sequence", "", "YES", "From report: cleaner → rinse → predip → microetch → rinse → acid → dryer")
r = write_q(ws, r, 5,  "Microetch depth for IL pre-clean", "micron", "YES")
r = write_subsection(ws, r, "Lamination (DFPR Application)")
r = write_q(ws, r, 6,  "Dry film resist brand / type used", "", "YES", "e.g. Hitachi RY3425")
r = write_q(ws, r, 7,  "Lamination temperature and pressure", "°C / bar", "YES")
r = write_q(ws, r, 8,  "Lamination speed", "m/min", "YES")
r = write_subsection(ws, r, "Exposure")
r = write_q(ws, r, 9,  "Exposure energy (IL)", "mJ/cm²", "YES")
r = write_q(ws, r, 10, "Exposure machine type", "Parallel / Collimated / LDI / Contact", "YES")
r = write_q(ws, r, 11, "Artwork (photo tool) alignment tolerance", "micron", "YES")
r = write_subsection(ws, r, "DES (Develop → Etch → Strip)")
r = write_q(ws, r, 12, "Developer chemical and concentration", "% w/v sodium carbonate or other", "YES")
r = write_q(ws, r, 13, "Etch solution type and parameters", "", "YES", "e.g. Ammoniacal / CuCl2, temp, etch rate")
r = write_q(ws, r, 14, "Strip chemical", "", "YES")
r = write_q(ws, r, 15, "Conveyor speed through DES line", "m/min", "YES")
r = write_q(ws, r, 16, "IL AOI — acceptance criteria (defect classes)", "", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Outer Layer (OL) Photo Printing")
r = write_q(ws, r, 17, "OL process type used", "Pattern plating (+ve film) / Panel plating (-ve film)", "YES")
r = write_q(ws, r, 18, "Exposure energy (OL)", "mJ/cm²", "YES")
r = write_q(ws, r, 19, "OL developer parameters", "", "YES")
r = write_q(ws, r, 20, "SES sequence (Strip → Etch → Strip) parameters", "", "YES")
r = write_q(ws, r, 21, "OL AOI — defect categories tracked", "", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Defects & Rejects")
r = write_q(ws, r, 22, "Complete list of photo printing defects", "", "YES", "e.g. open circuit, short, pinholes, undercut, misregistration")
r = write_q(ws, r, 23, "Which defects trigger board rejection vs. rework?", "", "YES")
r = write_q(ws, r, 24, "Is automated AOI used for IL?", "YES / NO — machine model", "YES")
r = write_q(ws, r, 25, "Is automated AOI used for OL?", "YES / NO — machine model", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 8: PLATING
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("7_Plating")
set_tab_color(ws, CLR["tab_colors"]["7_Plating"])
r = write_header(ws, "PLATING — COPPER & TIN",
                 "Panel plating and pattern plating; electrolytic Cu and Sn deposition")
r = write_section(ws, r, "Copper Plating")
r = write_q(ws, r, 1,  "Plating method used", "Panel plating / Pattern plating / Both", "YES")
r = write_q(ws, r, 2,  "Target Cu thickness — hole walls (IPC-6012)", "micron", "YES", "Typically 25 micron for Class 2")
r = write_q(ws, r, 3,  "Target Cu thickness — surface", "micron", "YES")
r = write_q(ws, r, 4,  "Plating bath chemistry type", "Acid copper sulfate / Other", "YES")
r = write_q(ws, r, 5,  "Current density used", "A/dm²", "YES")
r = write_q(ws, r, 6,  "Plating time", "minutes", "YES")
r = write_q(ws, r, 7,  "Bath temperature", "°C", "YES")
r = write_q(ws, r, 8,  "Cu thickness measurement method", "XRF / Microsection / Other", "YES")
r = write_q(ws, r, 9,  "Measurement frequency", "Every panel / Lot / Shift", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Tin Plating (Etch Resist)")
r = write_q(ws, r, 10, "Tin plating used as etch resist?", "YES / NO", "YES")
r = write_q(ws, r, 11, "Target Sn thickness", "micron", "YES")
r = write_q(ws, r, 12, "Tin bath chemistry", "", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Quality & Defects")
r = write_q(ws, r, 13, "Defects at plating stage and their codes", "", "YES", "e.g. Cu voids, thickness variation, nodules, burning")
r = write_q(ws, r, 14, "Chemistry QC — parameters and frequency", "", "YES", "e.g. Cu g/L, H2SO4 g/L, additives — how often checked")
r = write_q(ws, r, 15, "Who monitors plating chemistry?", "Role", "YES")
r = write_q(ws, r, 16, "Reject criteria at plating", "", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 9: OL AOI
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("8_OL_AOI")
set_tab_color(ws, CLR["tab_colors"]["8_OL_AOI"])
r = write_header(ws, "OUTER LAYER AOI (Automated Optical Inspection)",
                 "Post-etching automated inspection of outer copper layers")
r = write_section(ws, r, "Equipment")
r = write_q(ws, r, 1,  "AOI machine make / model for OL", "", "YES", "e.g. Orbotech Sprint / Camtek")
r = write_q(ws, r, 2,  "Inspection technology used", "RGB / Laser / White light / Multi-spectral", "YES", "From report: RGB mentioned")
r = write_q(ws, r, 3,  "Number of OL AOI machines", "Count", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Inspection Criteria")
r = write_q(ws, r, 4,  "Defect categories detected by AOI (list all codes)", "", "YES", "e.g. Short, Open, Protrusion, Pinhole, Missing pad, Spur")
r = write_q(ws, r, 5,  "Minimum detectable defect size", "micron or mil", "YES")
r = write_q(ws, r, 6,  "Acceptance criteria — zero defect or AQL?", "", "YES")
r = write_q(ws, r, 7,  "False call rate target", "%", "NO")
r = write_spacer(ws, r)

r = write_section(ws, r, "Operator Actions")
r = write_q(ws, r, 8,  "What does operator do with a flagged panel?", "Verify / Rework / Reject / Disposition", "YES")
r = write_q(ws, r, 9,  "Is disposition logged in SAP or manually?", "", "YES")
r = write_q(ws, r, 10, "AOI report format required in MES?", "", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 10: PISM / SOLDER MASK
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("9_PISM")
set_tab_color(ws, CLR["tab_colors"]["9_PISM"])
r = write_header(ws, "PISM — SOLDER MASK APPLICATION & CURING",
                 "Photo-imageable solder mask (PISM) coating, exposure, development, curing")
r = write_section(ws, r, "Solder Mask Application")
r = write_q(ws, r, 1,  "SM application method", "Vertical coater / Horizontal coater / Screen print / Curtain coat", "YES", "From report: vertical or horizontal coater with squeezy")
r = write_q(ws, r, 2,  "Solder mask brand / type used", "", "YES", "e.g. Taiyo PSR-4000")
r = write_q(ws, r, 3,  "SM colour options offered", "", "YES", "From report: green, black, white, blue, pink mentioned")
r = write_q(ws, r, 4,  "Default SM colour if not specified by customer", "", "YES", "From report: company default applies")
r = write_q(ws, r, 5,  "Squeegee pressure and angle", "bar / degrees", "YES")
r = write_q(ws, r, 6,  "Conveyor speed during coating", "m/min", "YES")
r = write_q(ws, r, 7,  "Pre-cure (tack dry) parameters", "°C, min", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "PISM Exposure & Development")
r = write_q(ws, r, 8,  "Exposure energy for PISM", "mJ/cm²", "YES")
r = write_q(ws, r, 9,  "Developer — chemical and concentration", "% sodium carbonate or other", "YES", "From report: 1% sodium carbonate mentioned")
r = write_q(ws, r, 10, "Developer temperature and pressure", "°C / bar", "YES")
r = write_q(ws, r, 11, "Final curing temperature and time", "°C / min", "YES", "From report: 60–150°C mentioned")
r = write_spacer(ws, r)

r = write_section(ws, r, "Via Plugging (if applicable)")
r = write_q(ws, r, 12, "Is via plugging done?", "YES / NO", "YES")
r = write_q(ws, r, 13, "Via plugging method", "Vacuum / Screen print / Other", "NO")
r = write_q(ws, r, 14, "Plugging material", "", "NO")
r = write_spacer(ws, r)

r = write_section(ws, r, "Defects & Inspection")
r = write_q(ws, r, 15, "Complete list of PISM defect codes", "", "YES",
            "From report: SM peeling, SM oxidation, SM misalignment, pin holes/bubbles, uneven mask — add more!")
r = write_q(ws, r, 16, "SM thickness target (after cure)", "micron", "YES", "Typically 15–25 micron")
r = write_q(ws, r, 17, "How is SM thickness measured?", "Cross-section / Elcometer / Other", "YES")
r = write_q(ws, r, 18, "Coverage inspection method", "Visual / Automated / AOI", "YES")
r = write_q(ws, r, 19, "Reject criteria at PISM stage", "", "YES")
r = write_q(ws, r, 20, "Solder bubble / clot defect — detection method", "", "YES", "You mentioned this as a specific defect!")
r = write_q(ws, r, 21, "Any other PISM-specific defects not listed above?", "", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 11: LEGEND / SILKSCREEN
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("10_Legend")
set_tab_color(ws, CLR["tab_colors"]["10_Legend"])
r = write_header(ws, "LEGEND / SILKSCREEN PRINTING",
                 "Component reference designation printing; inkjet and thermal methods")
r = write_section(ws, r, "Equipment & Method")
r = write_q(ws, r, 1,  "Legend printing method used", "Screen print / Inkjet (automated) / Tztek / Thermal", "YES", "From report: inkjet (new automated) + Tztek mentioned")
r = write_q(ws, r, 2,  "Machine model / brand", "", "YES")
r = write_q(ws, r, 3,  "Is it done inside clean room?", "YES / NO", "YES", "From report: clean room at 21-22°C mentioned")
r = write_spacer(ws, r)

r = write_section(ws, r, "Inkjet Parameters")
r = write_q(ws, r, 4,  "Ink type used", "", "YES")
r = write_q(ws, r, 5,  "UV curing energy", "mJ/cm²", "YES")
r = write_q(ws, r, 6,  "Pressure (negative / positive) for droplet control", "bar / mbar", "YES", "From report: -ve holds droplet, +ve drops it")
r = write_q(ws, r, 7,  "Nozzle line width capability", "micron", "YES", "From report: 6–18 line width")
r = write_q(ws, r, 8,  "Drying parameters", "°C / min", "YES", "From report: 80°C, 45 min")
r = write_q(ws, r, 9,  "Photoreaction wavelengths used", "nm", "NO", "From report: 365/385/405nm mentioned")
r = write_spacer(ws, r)

r = write_section(ws, r, "Quality & Defects")
r = write_q(ws, r, 10, "Legend colour options offered", "", "YES", "e.g. White, Yellow, Black")
r = write_q(ws, r, 11, "Legend defect categories (list all)", "", "YES", "e.g. smear, missing text, misalignment, bleed, low contrast")
r = write_q(ws, r, 12, "Min legend line width / character height", "mm / micron", "YES")
r = write_q(ws, r, 13, "Inspection method for legend", "Visual / Automated", "YES")
r = write_q(ws, r, 14, "Reject criteria at legend stage", "", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 12: SURFACE FINISH
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("11_Surface")
set_tab_color(ws, CLR["tab_colors"]["11_Surface"])
r = write_header(ws, "SURFACE FINISH — ENIG / OSP / HASL / IMMERSION TIN",
                 "Final metallic protection on exposed copper pads")
r = write_section(ws, r, "Finishes Offered")
r = write_q(ws, r, 1,  "Which surface finishes are offered?", "ENIG / HASL LF / Leaded HASL / OSP / Immersion Tin / Ag", "YES")
r = write_q(ws, r, 2,  "Default surface finish if not specified by customer", "", "YES")
r = write_spacer(ws, r)

r = write_subsection(ws, r, "ENIG — Electroless Nickel Immersion Gold")
r = write_q(ws, r, 3,  "Nickel thickness target", "micron", "YES", "Typically 3–6 micron")
r = write_q(ws, r, 4,  "Gold thickness target", "micron", "YES", "From report: 0.04–0.12 micron IG")
r = write_q(ws, r, 5,  "Nickel bath pH (range and monitoring frequency)", "pH / interval", "YES", "From report: Ni 4.8–5.3 pH every 4 hrs")
r = write_q(ws, r, 6,  "Gold bath pH (range and monitoring frequency)", "pH / interval", "YES", "From report: Au 5–5.8 pH every 2 hrs")
r = write_q(ws, r, 7,  "ENIG module sequence", "", "YES", "From report: Cleaner → Microetch → Rinse → Activator → Ni plate → IG")
r = write_spacer(ws, r)

r = write_subsection(ws, r, "OSP — Organic Solderability Preservative")
r = write_q(ws, r, 8,  "OSP chemical brand / type", "", "NO")
r = write_q(ws, r, 9,  "OSP module sequence", "", "YES", "From report: Preclean → Rinse → Degreasing → Rinse → Microetch → Rinse → Predip → OSP → Dry")
r = write_q(ws, r, 10, "OSP thickness target", "micron or nm", "YES")
r = write_spacer(ws, r)

r = write_subsection(ws, r, "HASL — Hot Air Solder Leveling")
r = write_q(ws, r, 11, "Lead-free HASL alloy composition", "%Sn/%Cu", "YES", "From report: 99%Sn + 1%Cu + others at 270°C")
r = write_q(ws, r, 12, "Leaded HASL alloy composition", "%Sn/%Pb", "YES", "From report: 63%Sn + 37%Pb at 250°C")
r = write_q(ws, r, 13, "HASL pot temperature (LF)", "°C", "YES")
r = write_q(ws, r, 14, "HASL pot temperature (Leaded)", "°C", "YES")
r = write_spacer(ws, r)

r = write_subsection(ws, r, "Immersion Tin")
r = write_q(ws, r, 15, "Immersion Tin bath parameters", "°C / time / concentration", "YES", "From report: larger baths needed due to slow deposition")
r = write_q(ws, r, 16, "Target Sn thickness", "micron", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Quality Checks for All Finishes")
r = write_q(ws, r, 17, "Thickness measurement method", "XRF / Cross-section / Other", "YES")
r = write_q(ws, r, 18, "Solderability test performed?", "YES / NO — method (wetting balance / dip-and-look)", "YES")
r = write_q(ws, r, 19, "Surface finish defect codes (all types)", "", "YES", "e.g. dewetting, black pad (ENIG), bare Cu, skip plating")


# ═══════════════════════════════════════════════════════════════════
# SHEET 13: CNC ROUTING
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("12_CNC_Route")
set_tab_color(ws, CLR["tab_colors"]["12_CNC_Route"])
r = write_header(ws, "CNC ROUTING & V-SCORE / DEPANELIZATION",
                 "Profile routing, V-scoring, and board singulation")
r = write_section(ws, r, "Routing")
r = write_q(ws, r, 1,  "CNC router machine model", "", "YES")
r = write_q(ws, r, 2,  "Routing program source", "Gerber / Excellon / DXF / Other", "YES")
r = write_q(ws, r, 3,  "Router bit sizes used", "mm", "YES")
r = write_q(ws, r, 4,  "Routing depth control tolerance", "mm", "YES")
r = write_q(ws, r, 5,  "Routing speed and spindle RPM", "m/min / RPM", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "V-Score")
r = write_q(ws, r, 6,  "Is V-scoring offered?", "YES / NO", "YES")
r = write_q(ws, r, 7,  "V-score depth (% board thickness)", "%", "YES", "Typically 30-33% from each side")
r = write_q(ws, r, 8,  "V-score angle", "degrees", "YES", "Typically 30° or 45°")
r = write_q(ws, r, 9,  "V-score position tolerance", "mm", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Quality & Defects")
r = write_q(ws, r, 10, "Dimensional check after routing", "Method / Tool", "YES")
r = write_q(ws, r, 11, "Routing defect codes (list all)", "", "YES", "e.g. oversize, undersize, rough edge, burr, depth error")
r = write_q(ws, r, 12, "Reject criteria at routing", "", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 14: BBT
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("13_BBT")
set_tab_color(ws, CLR["tab_colors"]["13_BBT"])
r = write_header(ws, "BBT — BARE BOARD ELECTRICAL TEST",
                 "Flying probe or bed-of-nails testing of bare PCBs for continuity and isolation")
r = write_section(ws, r, "Equipment")
r = write_q(ws, r, 1,  "BBT machine type", "Flying probe / Bed of nails (fixture) / Both", "YES")
r = write_q(ws, r, 2,  "Machine model / brand", "", "YES")
r = write_q(ws, r, 3,  "Test program source", "From Gerber netlist / Customer-supplied / SAP", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Test Parameters")
r = write_q(ws, r, 4,  "Test voltage used", "V", "YES")
r = write_q(ws, r, 5,  "Isolation resistance threshold", "MΩ", "YES")
r = write_q(ws, r, 6,  "Continuity resistance threshold", "Ω", "YES")
r = write_q(ws, r, 7,  "100% test or sample-based AQL?", "100% / AQL — specify", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Failure Handling")
r = write_q(ws, r, 8,  "What happens to a failed board?", "Scrapped / Reworked / Disposition review", "YES")
r = write_q(ws, r, 9,  "BBT failure codes tracked", "", "YES", "e.g. Short, Open, Isolation failure, Net mismatch")
r = write_q(ws, r, 10, "Is test result logged in SAP?", "YES / NO", "YES")
r = write_q(ws, r, 11, "Test report format required?", "", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 15: FQC & PACKING
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("14_FQC")
set_tab_color(ws, CLR["tab_colors"]["14_FQC"])
r = write_header(ws, "FINAL QUALITY CONTROL (FQC) & PACKING",
                 "Final inspection, dimensional check, visual check, packing, and dispatch")
r = write_section(ws, r, "Final QC Inspection")
r = write_q(ws, r, 1,  "FQC inspection checklist — list all items", "", "YES",
            "e.g. dimensional, bow/twist, visual, surface finish, marking, hole pattern, slot/V-score")
r = write_q(ws, r, 2,  "Bow and twist acceptance limit", "%", "YES", "IPC-6012: typically ≤0.75% Class 2")
r = write_q(ws, r, 3,  "Dimensional check method / tool", "", "YES")
r = write_q(ws, r, 4,  "Visual inspection — magnification used", "10× / 20× / 40×", "YES")
r = write_q(ws, r, 5,  "Is FQC 100% or AQL sample?", "100% / AQL — specify", "YES")
r = write_q(ws, r, 6,  "FQC defect codes (list all)", "", "YES", "e.g. residue, scratch, contamination, marking error, dimension OOT")
r = write_q(ws, r, 7,  "Who approves the FQC result?", "Role", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Packing")
r = write_q(ws, r, 8,  "Packing method and materials used", "", "YES", "e.g. vacuum sealed, moisture barrier bag, desiccant, bubble wrap")
r = write_q(ws, r, 9,  "Label information on packed box / bag", "", "YES", "e.g. Part no., lot no., qty, customer, rev, date")
r = write_q(ws, r, 10, "Is packing quantity verified against JTR?", "YES / NO", "YES")
r = write_q(ws, r, 11, "Certificate of conformance (CoC) provided?", "YES / NO", "YES")
r = write_q(ws, r, 12, "Who does final packing sign-off?", "Role", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 16: SAP INTEGRATION
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("15_SAP")
set_tab_color(ws, CLR["tab_colors"]["15_SAP"])
r = write_header(ws, "SAP INTEGRATION",
                 "Fields flowing between SAP and the MES; JTR / Traveller data mapping")
r = write_section(ws, r, "SAP Environment")
r = write_q(ws, r, 1,  "SAP version / edition used", "SAP ECC / S/4HANA / SAP Business One", "YES")
r = write_q(ws, r, 2,  "SAP modules in use relevant to production", "PP / QM / MM / PM / WM / Other", "YES")
r = write_q(ws, r, 3,  "SAP integration method preferred", "RFC / REST API / File export (CSV/XML) / IDoc / Other", "YES")
r = write_q(ws, r, 4,  "Is real-time sync needed or batch (e.g., end of shift)?", "Real-time / Batch — specify frequency", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "JTR / Traveller Data Fields (from SAP → MES)")
r = write_q(ws, r, 5,  "List ALL fields on the JTR that come from SAP", "", "YES",
            "From report: Batch no, Lot no, Part no, SAP no, Item code, Size, Stack, No. of holes, Material, Layers, Pre-preg, Steps — confirm and add more")
r = write_q(ws, r, 6,  "What is the SAP transaction code that creates the JTR?", "T-code", "YES")
r = write_q(ws, r, 7,  "Does the JTR come as a printed PDF or digital?", "PDF / Digital / Both", "YES")
r = write_q(ws, r, 8,  "Is barcode / QR code on the JTR scanned at each stage?", "YES / NO", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Data from MES → SAP")
r = write_q(ws, r, 9,  "What production data is sent back to SAP?", "", "YES", "e.g. qty produced, scrap, stage completion time, defect codes")
r = write_q(ws, r, 10, "Which SAP objects are updated (Production Order / QM notification / etc.)?", "", "YES")
r = write_q(ws, r, 11, "Is goods issue / goods receipt handled from MES or only SAP?", "", "YES")
r = write_q(ws, r, 12, "Does MES need to trigger a QM notification for defects?", "YES / NO", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Access & Security")
r = write_q(ws, r, 13, "SAP RFC / API credentials available for MES team?", "YES / NO", "YES")
r = write_q(ws, r, 14, "Network connectivity between factory floor and SAP server?", "LAN / VPN / Cloud", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 17: ROLES & PERMISSIONS
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("16_Roles")
set_tab_color(ws, CLR["tab_colors"]["16_Roles"])
r = write_header(ws, "ROLES & PERMISSIONS",
                 "Who uses the MES, what they can see and do")
r = write_section(ws, r, "User Roles")

roles = [
    ("Production Operator",         "Starts steps, marks completions, reports defects on shop floor tablet"),
    ("QC Inspector",                "Records inspection results, AOI disposition, approves/rejects boards"),
    ("Shift Supervisor",            "Views all lines, resolves blocked issues, approves escalations"),
    ("Process Engineer / ME",       "Creates/modifies process templates, drill programs, updates JTR specs"),
    ("Production Planner",          "Creates and schedules work orders, manages Gantt view"),
    ("Maintenance Technician",      "Logs machine breakdowns, plans preventive maintenance"),
    ("Store / Warehouse Executive", "Issues materials (CCL, chemicals), receives finished boards"),
    ("Quality Manager",             "Reviews reports, approves FQC, manages defect categories"),
    ("IT / MES Admin",              "System configuration, user management, SAP integration"),
    ("Management / Director",       "Read-only dashboard, reports, KPIs"),
]

r = write_q(ws, r, "", "Role Name", "Confirm Role Exists (YES/NO/MODIFY)", "Access Level Needed", "YES", "Review each suggested role")
for i, (role, desc) in enumerate(roles):
    r = write_q(ws, r, i+1, role, "YES / NO / MODIFY", desc, "YES")

r = write_spacer(ws, r)
r = write_section(ws, r, "Additional Questions on Roles")
r = write_q(ws, r, 11, "Any additional roles not listed above?", "", "YES")
r = write_q(ws, r, 12, "Can one person hold multiple roles?", "YES / NO", "YES")
r = write_q(ws, r, 13, "PIN-based login needed for shop floor (operators)?", "YES / NO", "YES", "MES supports PIN login")
r = write_q(ws, r, 14, "Line-based access restriction needed (operators see only their line)?", "YES / NO", "YES")


# ═══════════════════════════════════════════════════════════════════
# SHEET 18: REPORTS & FORMATS
# ═══════════════════════════════════════════════════════════════════
ws = wb.create_sheet("17_Reports")
set_tab_color(ws, CLR["tab_colors"]["17_Reports"])
r = write_header(ws, "REPORTS & DOCUMENT FORMATS",
                 "What reports are needed, in what format, for whom")
r = write_section(ws, r, "JTR (Job Traveller / Travelling Guide Sheet)")
r = write_q(ws, r, 1,  "Please share or describe all fields on a sample JTR", "", "YES", "Can attach the blank JTR template as a file")
r = write_q(ws, r, 2,  "Should MES generate the JTR or only consume it from SAP?", "Generate / Consume / Both", "YES")
r = write_q(ws, r, 3,  "JTR format required", "PDF / Print / Digital display / All", "YES")
r = write_q(ws, r, 4,  "Does JTR get signed/stamped at each stage?", "YES / NO", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Production Reports")
r = write_q(ws, r, 5,  "Shift production summary report — fields required", "", "YES")
r = write_q(ws, r, 6,  "Lot traceability report — fields required", "", "YES", "e.g. input material lot → output board serial")
r = write_q(ws, r, 7,  "Defect / scrap report — fields required", "", "YES")
r = write_q(ws, r, 8,  "OEE report required?", "YES / NO", "YES")
r = write_q(ws, r, 9,  "Yield report (per stage / overall)?", "YES / NO", "YES")
r = write_q(ws, r, 10, "Chemistry monitoring log report?", "YES / NO", "YES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Quality / Compliance Reports")
r = write_q(ws, r, 11, "Certificate of Conformance (CoC) format", "Template available? YES/NO", "YES")
r = write_q(ws, r, 12, "IPC-6012 compliance report needed?", "YES / NO", "NO")
r = write_q(ws, r, 13, "Customer-specific test reports required?", "", "YES", "List customer names and their formats")
r = write_q(ws, r, 14, "Audit trail / immutable log required?", "YES / NO", "YES", "Already built into MES")
r = write_spacer(ws, r)

r = write_section(ws, r, "Export Formats")
r = write_q(ws, r, 15, "Report export formats needed", "PDF / Excel / CSV / API / All", "YES")
r = write_q(ws, r, 16, "Any automated email reports (daily/weekly)?", "YES / NO — specify", "NO")


# ─────────────────────────────────────────────────
# FREEZE PANES & SAVE
# ─────────────────────────────────────────────────
for sheet in wb.sheetnames:
    ws = wb[sheet]
    if sheet != "Index":
        ws.freeze_panes = "A4"

output_path = r"C:\Users\harsh\Desktop\office\UCAM\OPENMES\Ascent_Circuits_MES_Questionnaire.xlsx"
wb.save(output_path)
print(f"SUCCESS: Saved to {output_path}")
