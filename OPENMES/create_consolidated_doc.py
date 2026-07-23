"""
Creates a consolidated Word document from all MES meeting materials:
- Meeting schedules
- SAP-MES interface specifications
- QMS module descriptions
- MES architecture notes (Glorysoft)
- Survey Q&A sessions
- Process flowcharts (embedded as images)
- Action items & open items
- PCB-specific data (scrap codes, yield groups, LOT structure)
"""

import os
from docx import Document
from docx.shared import Inches, Pt, RGBColor, Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.style import WD_STYLE_TYPE
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

PICS_DIR = r"C:\Users\harsh\Desktop\office\UCAM\OPENMES\mes meetings pics etc"
OUT_PATH = r"C:\Users\harsh\Desktop\office\UCAM\OPENMES\Ascent_MES_Consolidated_Reference.docx"

# ── helpers ───────────────────────────────────────────────────────────────────

def set_heading_color(para, rgb=(0, 70, 127)):
    for run in para.runs:
        run.font.color.rgb = RGBColor(*rgb)

def add_heading(doc, text, level=1, color=(0, 70, 127)):
    h = doc.add_heading(text, level=level)
    set_heading_color(h, color)
    return h

def add_table_row(table, cells, bold_first=False):
    row = table.add_row()
    for i, (cell, text) in enumerate(zip(row.cells, cells)):
        cell.text = text
        if bold_first and i == 0:
            cell.paragraphs[0].runs[0].bold = True

def shade_row(row, hex_color="D6E4F0"):
    for cell in row.cells:
        tc = cell._tc
        tcPr = tc.get_or_add_tcPr()
        shd = OxmlElement("w:shd")
        shd.set(qn("w:val"), "clear")
        shd.set(qn("w:color"), "auto")
        shd.set(qn("w:fill"), hex_color)
        tcPr.append(shd)

def add_image_if_exists(doc, filename, caption="", width_in=5.5):
    path = os.path.join(PICS_DIR, filename)
    if os.path.exists(path):
        doc.add_picture(path, width=Inches(width_in))
        if caption:
            cap = doc.add_paragraph(caption)
            cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
            cap.runs[0].italic = True
            cap.runs[0].font.size = Pt(9)
    else:
        doc.add_paragraph(f"[Image not found: {filename}]").italic = True

def add_note(doc, text, color=(255, 235, 156)):
    p = doc.add_paragraph()
    p.paragraph_format.left_indent = Inches(0.4)
    run = p.add_run("📌 Note: " + text)
    run.font.color.rgb = RGBColor(100, 60, 0)
    run.italic = True

# ── document setup ────────────────────────────────────────────────────────────

doc = Document()

# Page margins
section = doc.sections[0]
section.page_width  = Inches(8.5)
section.page_height = Inches(11)
section.left_margin   = Inches(1)
section.right_margin  = Inches(1)
section.top_margin    = Inches(1)
section.bottom_margin = Inches(1)

# ═════════════════════════════════════════════════════════════════════════════
# COVER PAGE
# ═════════════════════════════════════════════════════════════════════════════
cover = doc.add_paragraph()
cover.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = cover.add_run("\n\n\n")

title_p = doc.add_paragraph()
title_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
tr = title_p.add_run("Ascent Circuits – MES & SAP Integration")
tr.bold = True
tr.font.size = Pt(24)
tr.font.color.rgb = RGBColor(0, 70, 127)

sub_p = doc.add_paragraph()
sub_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
sr = sub_p.add_run("Consolidated Reference Document")
sr.bold = True
sr.font.size = Pt(16)
sr.font.color.rgb = RGBColor(0, 112, 192)

doc.add_paragraph()
info_p = doc.add_paragraph()
info_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
info_p.add_run("Project:  OpenMES Customization for PCB Manufacturing\n"
               "Vendor:   Glorysoft (Shanghai) Co., Ltd. / Ronna Systems Pte. Ltd.\n"
               "Client:   Ascent Circuits Pvt. Ltd. (Amber Enterprises)\n"
               "Period:   March – July 2026\n"
               "Prepared: Consolidated from all QMS workshop materials, meeting notes\n"
               "          and email communications")

doc.add_page_break()

# ═════════════════════════════════════════════════════════════════════════════
# TABLE OF CONTENTS (manual)
# ═════════════════════════════════════════════════════════════════════════════
add_heading(doc, "Table of Contents", 1)
toc_items = [
    "1.  Project Overview & Context",
    "2.  Overall System Architecture (Glorysoft / MES Stack)",
    "3.  SAP Module Overview & Integration Concepts",
    "4.  Workshop Schedule & Blueprint Plan",
    "5.  SAP–QMS–MES Interface Specifications",
    "6.  QMS Module Survey Q&A",
    "   6a. Instrument Calibration",
    "   6b. MSA (Measurement System Analysis)",
    "   6c. SPC (Statistical Process Control)",
    "   6d. ECN (Engineering Change Notice)",
    "   6e. FQA (Final Quality Assurance)",
    "7.  MES System Screenshots & Live Demo Notes",
    "8.  PCB Manufacturing Data Model",
    "   8a. LOT Structure & Panelization",
    "   8b. Scrap Codes & Yield Group Codes",
    "9.  Open Action Items & Gap Resolution",
    "10. Process Flowcharts",
    "11. MES Requirements (Ascent Team)",
    "12. SAP–Power BI Integration Notes",
    "13. Technical Architecture: Server, EAP, SECS/GEM",
    "14. Inferences & Recommendations",
]
for item in toc_items:
    p = doc.add_paragraph(item, style="List Bullet")
    p.paragraph_format.space_after = Pt(2)

doc.add_page_break()

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 1 – PROJECT OVERVIEW
# ═════════════════════════════════════════════════════════════════════════════
add_heading(doc, "1. Project Overview & Context", 1)

doc.add_paragraph(
    "Ascent Circuits Pvt. Ltd., a subsidiary of Amber Enterprises, is deploying an advanced "
    "Manufacturing Execution System (MES) and Quality Management System (QMS) at its PCB "
    "fabrication facility. The MES and QMS software is supplied by Glorysoft (Shanghai) Co., Ltd., "
    "with Ronna Systems Pte. Ltd. acting as the regional integration partner."
)
doc.add_paragraph(
    "The project scope covers bare-board PCB manufacturing processes including Drilling, Copper "
    "Plating, Photo processes, AOI, Solder Mask, Surface Finish (ENiG, Immersion Tin), and Final "
    "Quality Assurance (FQA/FQC). The system also integrates with SAP for production orders, "
    "material master data, and inspection result feedback."
)

add_heading(doc, "Key Stakeholders", 2)
tbl = doc.add_table(rows=1, cols=3)
tbl.style = "Light Grid Accent 1"
hdr = tbl.rows[0].cells
hdr[0].text = "Role / Team"
hdr[1].text = "Organisation"
hdr[2].text = "Responsibility"
shade_row(tbl.rows[0], "0070C0")
for cell in hdr:
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True

stakeholder_data = [
    ("Issac Lau",         "Ronna / Glorysoft",  "Project Lead / MES Architect"),
    ("周培鑫 (Zhou Pei Xing)", "Glorysoft",     "MES Technical Lead"),
    ("Sahana",            "Ascent Circuits",    "QMS / Project Coordinator"),
    ("Harisha",           "Ascent Circuits",    "Technical Team"),
    ("Niharika",          "Ascent Circuits",    "QMS Team"),
    ("Ujjwal Dangi",      "Ascent Circuits",    "MES Team"),
    ("Santhosh",          "Ascent Circuits",    "QMS Manager"),
    ("Rajagopal",         "Ascent Circuits",    "Production Engineering"),
    ("Vijay (mgvijay)",   "Ascent Circuits",    "Manufacturing/SAP"),
    ("Jaisridharan",      "Ascent Circuits",    "Technical"),
    ("Lin Mao Quan",      "Glorysoft",          "Solutions Architect"),
    ("夏心怡 (Xia Xinyi)", "Glorysoft",         "QMS Module Lead"),
]
for row_data in stakeholder_data:
    add_table_row(tbl, row_data)

doc.add_paragraph()

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 2 – OVERALL ARCHITECTURE
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "2. Overall System Architecture (Glorysoft / MES Stack)", 1)

doc.add_paragraph(
    "The Glorysoft MES architecture follows a layered approach from enterprise planning down to "
    "physical machines. The diagram below shows the full stack as explained during workshops:"
)

add_image_if_exists(doc, "Screenshot 2026-04-08 144947.png",
                    "Fig 2.1 – Process Management Architecture: ERP → Workstation → Workflow → Product → Work Order → Production Lot")

add_heading(doc, "Layer-by-Layer Breakdown", 2)
layers = [
    ("Layer 1 – Planning",
     "APS (Advanced Planning & Scheduling) + DCS (Distributed Control System). Decides what to produce, when, and in what sequence. Handles supply forecasting and global optimization."),
    ("Layer 2 – Smart Dispatch",
     "Production planning, production scheduling, production simulation, and global optimization intelligence before actual shop-floor execution begins."),
    ("Layer 3 – Smart MES (Execution)",
     "Core manufacturing execution. Modules: UAM (User Access), PRD (Production), WIP (Work-In-Progress), EQP (Equipment), SPC (Statistical Process Control), PMS (Preventive Maintenance), SCH (Scheduling), MONITOR (Live Tracking), RPT (Reporting)."),
    ("Layer 4 – Automation Control",
     "Machine communication layer. Includes: MCS (Material Control System), FDC (Fault Detection & Classification), APC (Advanced Process Control), Recipe Control, EA (Equipment Automation), Inline Control."),
    ("Layer 5 – Equipment Communication",
     "SECS/GEM (Semiconductor Equipment Communication Standard / Generic Equipment Model) and HSMS (High Speed SECS Message Service). Standards: SEMI E30 (GEM), SEMI E37 (HSMS). These are the 'languages' machines use to talk to MES."),
    ("Layer 6 – Machines",
     "AMHS (Automated Material Handling), Reticle Stocker, SMIF, Standalone EQP, Inline EQP – the actual factory floor machines."),
    ("Layer 7 – Big Data & AI",
     "KM (Knowledge Management), LOFA (Lights-Out Factory Assistant), SC (Smart Control), AD (Auto Dispatch), AI Brain, ALM (Alarm Management), BI (Business Intelligence), DFS (Defect System), YMS (Yield Management System)."),
    ("Layer 8 – Manufacturing Analytics",
     "YMS, DFS, Offline SPC, BI, WM (Work Management), ADC (Automatic Defect Classification), LAS (Line Analysis System). Functions: Yield analysis, Defect analysis, Predictive measurement, AI-based defect detection."),
    ("Layer 9 – EMS & PCC",
     "EMS (Energy Management System) + PCC (Process Control Center). Monitors electricity, water, gas usage across the factory."),
]
for title, desc in layers:
    add_heading(doc, title, 3)
    doc.add_paragraph(desc)

add_heading(doc, "Architecture Data Flow", 2)
doc.add_paragraph(
    "PLANNING (APS/DCS) → SMART DISPATCH → SMART MES → AUTOMATION CONTROL → SECS/GEM/HSMS → MACHINES\n\n"
    "Parallel: Factory Data → Big Data → AI Brain → Analytics → Yield / Defect Improvement\n\n"
    "Machines → Energy Data → EMS → Process Control Center"
)

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 3 – SAP MODULE OVERVIEW
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "3. SAP Module Overview & Integration Concepts", 1)

doc.add_paragraph(
    "SAP (Systems Applications and Products in Data Processing) is the ERP backbone at Ascent. "
    "The key modules relevant to MES integration are:"
)

add_heading(doc, "3.1 Relevant SAP Modules", 2)
sap_mods = [
    ("SAP MM (Materials Management)",
     "Manages procurement, inventory, vendor master. Key for: Purchase Orders, Goods Receipt, Material Master sync with MES/QMS."),
    ("SAP PP (Production Planning)",
     "Creates production orders (Work Orders) that are pushed to MES for execution. BOM management, capacity planning."),
    ("SAP QM (Quality Management)",
     "Handles inspection lots, usage decisions, defect recording. Interfaces with QMS module."),
    ("SAP SD (Sales & Distribution)",
     "Sales orders drive production requirements."),
    ("SAP FI/CO (Finance/Controlling)",
     "Receives material consumption, yield, and scrap data from MES for cost accounting."),
    ("SAP HANA / S/4HANA",
     "In-memory database enabling real-time processing. All modern SAP deployments target this platform."),
]
tbl2 = doc.add_table(rows=1, cols=2)
tbl2.style = "Light Grid Accent 1"
h2 = tbl2.rows[0].cells
h2[0].text = "SAP Module"
h2[1].text = "Role in Ascent MES Integration"
shade_row(tbl2.rows[0], "0070C0")
for cell in h2:
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
for mod, role in sap_mods:
    row = tbl2.add_row()
    row.cells[0].text = mod
    row.cells[1].text = role

doc.add_paragraph()
add_heading(doc, "3.2 Integration Methods (SAP ↔ MES)", 2)
methods = [
    ("RFC / BAPI (Remote Function Call / Business API)",
     "Synchronous, real-time. Used when MES needs immediate validation of material availability "
     "or to trigger goods receipt in SAP. Configured via SM59 in SAP."),
    ("IDoc (Intermediate Documents)",
     "Asynchronous. Used for bulk master data replication: new product BOMs, material master updates. "
     "Platform-agnostic XML format. MES parses the payload and updates local master data without "
     "sustaining a continuous ERP connection."),
    ("OData / REST API (via SAP Integration Suite / SAP PO)",
     "Modern 'Clean Core' approach. MES queries SAP services via standardized XML/JSON. "
     "Supports future S/4HANA upgrades without heavy core customization."),
    ("Staging Tables (Intermediate DB)",
     "MES aggregates granular machine data internally. Only financially-relevant business events "
     "(order completion, bulk material consumption, quality defect logs) are transmitted to SAP."),
]
for method, desc in methods:
    add_heading(doc, method, 3)
    doc.add_paragraph(desc)

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 4 – WORKSHOP SCHEDULE
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "4. Workshop Schedule & Blueprint Plan", 1)

doc.add_paragraph(
    "The following schedule was extracted from the 'Project WBS and Requirement Gathering' "
    "tracker (Blueprint Phase). All sessions were conducted remotely (Online Meeting) with "
    "Glorysoft/Ronna facilitators."
)

schedule_data = [
    ("5",  "Quality Dept – Metrology Room",
     "Instrument Calibration: calibration agency mgmt, project type mgmt, instrument type mgmt, "
     "metrological instrument ledger, annual calibration plan, calibration task mgmt, internal "
     "calibration report, external calibration report, internal/external calibration summary report.",
     "2026/3/27 10:00 AM", "2026/3/27 12:30 PM", "LinMaoQuan / ZhouPei Xing"),
    ("6",  "Quality Dept – Metrology Room",
     "MSA: mass production analysis plan, MSA analysis task mgmt, measured value GRR, bias analysis, "
     "linearity analysis, stability analysis, Kappa cross-tabulation table.",
     "2026/3/27 4:00 PM", "2026/3/27 6:30 PM", "LinMaoQuan / ZhouPei Xing"),
    ("7",  "Quality Dept – Quality Engineer",
     "SPC: SPC project association, SPC out-of-control rules, SPC task mgmt, SPC monitoring, "
     "SPC out-of-control improvement.",
     "2026/3/31 10:00 AM", "2026/3/31 12:30 PM", "LinMaoQuan / ZhouPei Xing"),
    ("8",  "Quality Dept – Quality Engineer",
     "ECN: source of ECN tasks, task generation rules, ECN form content, ECN approval process "
     "(including OA integration), ECN standardization, ECN archival management, statistical analysis.",
     "2026/3/31 4:00 PM", "2026/3/31 6:30 PM", "LinMaoQuan / ZhouPei Xing"),
    ("9",  "Quality Dept – FQA Section",
     "FQA: product (engineering measurement) data info, appearance spot check, engineering measurement, "
     "COC shipment report.",
     "2026/4/1 10:00 AM", "2026/4/1 12:30 AM", "LinMaoQuan / ZhouPei Xing"),
    ("10", "Quality Dept – Quality Engineer",
     "Non-conforming Product Management: non-conforming product source mgmt, email notification config, "
     "non-conforming product task list, non-conformance handling form, problem description / root cause "
     "analysis / risk batches, product disposition, disposal result approval, MRB scrap application task list, "
     "concession application task list, rework application task list, repair application task list.",
     "2026/4/1 4:00 PM", "2026/4/1 6:30 PM", "LinMaoQuan / ZhouPei Xing"),
    ("11", "Quality Dept – Quality Engineer",
     "Improvement Experience Repository Management: data sources, generation rules, data analysis for "
     "improvement, form content, task list, data query.",
     "2026/4/6 9:30 AM", "2026/4/6 12:00 PM", "LinMaoQuan / ZhouPei Xing"),
    ("12", "Quality Dept – Quality Engineer",
     "IPQA: IPQA audit task, IPQA audit result record, IPQA Audit Process, IPQA Audit Form, abnormal "
     "findings, improvement measures, measure approval, IPQA audit result inquiry.",
     "2026/4/7 9:30 AM", "2026/4/7 12:00 PM", "LinMaoQuan / ZhouPei Xing"),
]

tbl3 = doc.add_table(rows=1, cols=6)
tbl3.style = "Light Grid Accent 1"
hdrs3 = ["#", "Dept / User", "Topics Covered", "Start", "End", "Facilitator"]
for i, h in enumerate(hdrs3):
    tbl3.rows[0].cells[i].text = h
shade_row(tbl3.rows[0], "0070C0")
for cell in tbl3.rows[0].cells:
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True

for row_data in schedule_data:
    row = tbl3.add_row()
    for i, val in enumerate(row_data):
        row.cells[i].text = val

doc.add_paragraph()
add_image_if_exists(doc, "Screenshot 2026-03-27 142706.png",
                    "Fig 4.1 – Project WBS and Requirement Gathering Tracker (Blueprint Phase)")
add_image_if_exists(doc, "Screenshot 2026-03-30 100541.png",
                    "Fig 4.2 – WBS Schedule (Quality Dept Blueprint Phase) – full view")
add_image_if_exists(doc, "Screenshot 2026-03-30 100707.png",
                    "Fig 4.3 – WBS Schedule (Quality Dept Blueprint Phase) – extended view")

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 5 – SAP–QMS–MES INTERFACE SPECIFICATIONS
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "5. SAP–QMS–MES Interface Specifications", 1)

doc.add_paragraph(
    "The following interface table was shared by the Glorysoft team and defines the exact data "
    "exchange contracts between SAP, QMS, and MES. This is the primary reference for the mock SAP "
    "database implementation."
)

add_image_if_exists(doc, "WhatsApp Image 2026-06-30 at 10.13.42 AM.jpeg",
                    "Fig 5.1 – SAP–QMS–MES Interface Table (shared June 30, 2026)")

add_heading(doc, "5.1 Interface Table (Transcribed)", 2)
iface_data = [
    ("QMS-SAP-001", "Incoming Material Arrival Inspection Request Interface",
     "SAP", "QMS",
     "Material ID, Material Name, Arrival Qty, Unit, Supplier Code, Supplier Name, "
     "Arrival Time, Batch No., Material Category, Delivery Note No., Purchase Order No., Expiry Date",
     "IQC Management"),
    ("QMS-SAP-002", "Incoming Inspection Result Feedback Interface",
     "QMS", "SAP",
     "Batch No., Delivery Note No., Inspection Result, Disposition Method",
     "IQC Management"),
    ("QMS-SAP-003", "Material Master Data Sync Interface",
     "MES", "QMS",
     "Material ID, Material Name, Material Description, Material Category, Material Model",
     "IQC Management"),
    ("QMS-MES-001", "Production Inspection Request Interface",
     "MES", "QMS",
     "Work Order No., Batch No., Product ID, Product Name, Product Type, WO PNL Qty, "
     "WO SET Qty, WO PCS Qty, Action (Load/Unload/Out-station), Entry Process Code, "
     "Entry Process Seq, Entry Process Name, Exit Process Code, Exit Process Seq, Exit Process Name",
     "IPQC Management"),
    ("QMS-MES-002", "IPQC Inspection Result Feedback Interface",
     "QMS", "MES",
     "Work Order No., Batch No., Entry Process Code, Entry Process Seq, "
     "Action (Load/Unload/Out-station), Inspection Result",
     "IPQC Management"),
    ("QMS-MES-003", "Production Process Info Sync Interface",
     "—", "—",
     "Process Code, Process Name",
     "IPQC Management"),
]

tbl4 = doc.add_table(rows=1, cols=6)
tbl4.style = "Light Grid Accent 1"
h4 = ["Interface ID", "Interface Name", "Sender", "Receiver", "Interface Content (Key Fields)", "QMS Module"]
for i, h in enumerate(h4):
    tbl4.rows[0].cells[i].text = h
shade_row(tbl4.rows[0], "0070C0")
for cell in tbl4.rows[0].cells:
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
for row_data in iface_data:
    row = tbl4.add_row()
    for i, val in enumerate(row_data):
        row.cells[i].text = val

add_note(doc, "QMS-SAP-001 is the most critical interface for mock SAP implementation – "
              "it triggers incoming inspection when material arrives from SAP.")

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 6 – QMS MODULE SURVEY Q&A
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "6. QMS Module Survey Q&A", 1)
doc.add_paragraph(
    "During the blueprint workshops, Glorysoft ran structured surveys with the Ascent Metrology "
    "Room and Quality Engineering teams. The following captures all questions and Ascent's answers."
)

# 6a – Instrument Calibration
add_heading(doc, "6a. Instrument Calibration (Metrology Room)", 2)
add_image_if_exists(doc, "Screenshot 2026-03-27 100855.png",
                    "Fig 6.1 – Instrument Calibration Survey Questions")
add_image_if_exists(doc, "Screenshot 2026-03-27 142422.png",
                    "Fig 6.2 – Instrument Calibration Survey Conclusions")

cal_qa = [
    ("1", "Does the company currently maintain an offline Excel ledger for all metrology instruments?",
     "Yes, Excel with SAP Base. The information will be provided by Ascent."),
    ("2", "Is the calibration of all metrology instruments uniformly managed by the Metrology Room?",
     "Yes, all is managed by Metrology Room."),
    ("3", "Does the calibration plan for metrology instruments roll on a recurring cycle until calibration fails?",
     "Yes."),
    ("4", "For calibration tasks, is it only necessary to record the calibration result, or must detailed measurement data also be entered?",
     "Yes. Need detail Measurement data."),
    ("5", "How are non-conforming instruments handled during calibration? Can they be repaired and then re-calibrated?",
     "Will be follow the SOP given."),
    ("6", "Does the technician's calibration result serve as the final conclusion, or does it require review and approval by a supervisor?",
     "Yes, it require review & approval by supervisor (Case by Case basis)."),
    ("7", "Is a calibration report required to be generated in the system for calibrated instruments? If yes, please provide the report template.",
     "Yes, will provide template."),
]

tbl5 = doc.add_table(rows=1, cols=3)
tbl5.style = "Light Grid Accent 1"
shade_row(tbl5.rows[0], "0070C0")
for cell, h in zip(tbl5.rows[0].cells, ["#", "Survey Question", "Ascent's Answer"]):
    cell.text = h
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
for row_data in cal_qa:
    row = tbl5.add_row()
    for i, val in enumerate(row_data):
        row.cells[i].text = val

doc.add_paragraph()
add_heading(doc, "Key Calibration System Notes (from Glorysoft flowchart):", 3)
cal_notes = [
    "Instrument ledger and MSA ledger are managed separately.",
    "MSA data is sourced from the instrument ledger.",
    "Calibration cycle: monthly or yearly (ledger managed by actual days).",
    "Calibration types: Internal / External.",
    "External calibration: yearly cycle; Internal: actual days.",
    "Internal calibration parameters are maintained in the system.",
    "Internal/External calibration lists can be centrally managed with filtering for unified reporting.",
    "Non-conforming items: repair (OA review required) or scrap (follow scrap process).",
    "Task generation supports email or Enterprise WeChat notification (single selection).",
    "External calibration reports support file attachments.",
    "Internal calibration reports follow a predefined template; no task approval; reviewer defaults on export.",
]
for note in cal_notes:
    doc.add_paragraph(note, style="List Bullet")

# 6b – MSA
doc.add_page_break()
add_heading(doc, "6b. MSA – Measurement System Analysis (Metrology Room)", 2)
add_image_if_exists(doc, "Screenshot 2026-03-27 110704.png",
                    "Fig 6.3 – MSA Survey Questions")
add_image_if_exists(doc, "Screenshot 2026-03-27 134303.png",
                    "Fig 6.4 – MSA System Flow (Page 2: Synchronize → Add Equipment → MSA Analysis → Results)")
add_image_if_exists(doc, "Screenshot 2026-03-27 141107.png",
                    "Fig 6.5 – MSA Survey Conclusions")

msa_qa = [
    ("1", "Is there a fixed rule to determine which instruments require MSA analysis?",
     "Yes. The rules are based on IATF 16949 Standards."),
    ("2", "How are MSA analysis tasks generated? Are they automatically generated based on predefined rules "
          "in the metrology instrument ledger, or are they manually created by personnel when MSA analysis is needed?",
     "Auto task generated is required. Manual is required as well for certain scenarios."),
    ("3", "What types of MSA analysis items are required? Currently supported analysis items include: GRR, "
          "Linearity, Bias, Stability, and Kappa Analysis.",
     "Yes, all the MSA analysis required are covered: GRR, Linearity, Bias, Stability, and Kappa Analysis."),
]

tbl6 = doc.add_table(rows=1, cols=3)
tbl6.style = "Light Grid Accent 1"
shade_row(tbl6.rows[0], "0070C0")
for cell, h in zip(tbl6.rows[0].cells, ["#", "Survey Question", "Ascent's Answer"]):
    cell.text = h
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
for row_data in msa_qa:
    row = tbl6.add_row()
    for i, val in enumerate(row_data):
        row.cells[i].text = val

doc.add_paragraph()
add_heading(doc, "MSA System Notes:", 3)
msa_notes = [
    "MSA analysis types: GRR (repeatability and reproducibility), stability and bias, KAPPA. "
    "At least one instrument of each type will be arranged.",
    "MSA analysis frequency: Quarterly, monthly, yearly. System setting: MSA analysis tasks.",
    "MSA Instrument Ledger is separate from the regular Calibration Ledger. "
    "For items requiring MSA, sync information from the metrology ledger to MSA to establish a separate MSA task ledger.",
]
for note in msa_notes:
    doc.add_paragraph(note, style="List Bullet")

# 6c – SPC
doc.add_page_break()
add_heading(doc, "6c. SPC – Statistical Process Control (Quality Engineer)", 2)

add_image_if_exists(doc, "Screenshot 2026-03-30 101244.png",
                    "Fig 6.6 – SPC Module Overview (QMS Workshop Day 5 – SPC)")
add_image_if_exists(doc, "Screenshot 2026-03-30 101408.png",
                    "Fig 6.7 – SPC Rules Management (14 predefined control rules)")
add_image_if_exists(doc, "Screenshot 2026-03-30 104325.png",
                    "Fig 6.8 – SPC Out-of-Control Manage screen (QMS Workshop Day 5 – SPC, 41:41)")
add_image_if_exists(doc, "QMS Workshop Day 5 - Quality Dept - SPC _ Microsoft Teams 30-03-2026 10_43_16.png",
                    "Fig 6.9 – SPC Task Management live screen with context menu (SenderOA, Export, Custom Column, AutoSize)")

doc.add_paragraph()
add_heading(doc, "SPC Scope:", 3)
spc_items = [
    "SPC project association",
    "SPC out-of-control rules (14 rules pre-defined, e.g., rule1: one point beyond 3-sigma, "
    "rule9: 超控制限双边, rule10: 超规格限双边, etc.)",
    "SPC task management",
    "SPC monitoring (X-R, X-S, I-MR charts used in production)",
    "SPC out-of-control improvement",
    "Charts available: X-R, X-S, I-MR. Discussion noted: histogram, scatter plot, waterfall charts may be added.",
]
for item in spc_items:
    doc.add_paragraph(item, style="List Bullet")

add_heading(doc, "SPC Live Screen Key Fields:", 3)
doc.add_paragraph(
    "DBSEQNUM | CODE | SPCODE | DEALSTATENAME | COMSTATENAME | DEPARTMENT | "
    "ITEMNAME | LINEID | CYLINDERGROOVENO | CHARTTYPE | STATENAME"
)

# 6d – ECN
doc.add_page_break()
add_heading(doc, "6d. ECN – Engineering Change Notice (Quality Engineer)", 2)

add_image_if_exists(doc, "QMS Workshop Day 5 - Quality Dept - ECN _ Microsoft Teams 30-03-2026 13_49_49.png",
                    "Fig 6.10 – ECN Process Flowchart (QMS Workshop Day 5)")

doc.add_paragraph()
add_heading(doc, "ECN Process Flow (from flowchart):", 3)
ecn_flow = [
    "ECR Approved",
    "Create ECN Document",
    "Define Change Details: BOM / Drawing Updates, Inventory Disposition, Cut-In Point / Batch No.",
    "Cross-Functional Review: R&D, Manufacturing, Quality, Procurement",
    "Approval? → If No: Revise ECN / Reject → loop back",
    "Formal Release of ECN",
    "Execute ECN Actions (parallel tracks):",
    "  a) Supplier / Customer Notification (if applicable)",
    "  b) Production Cut-In: Implement at Defined Cut-Off Point",
    "  c) Inventory Disposition: Rework / Consume / Scrap",
    "  d) Update Engineering Documents (e.g., Drawings, BOM, Specs)",
    "Verify Execution: Confirm All Actions Completed",
    "All Actions Verified? → If No: Corrective Actions / Follow-up",
    "Close ECN",
    "Archive Records",
]
for step in ecn_flow:
    doc.add_paragraph(step, style="List Bullet")

add_heading(doc, "ECN Scope in QMS:", 3)
ecn_scope = [
    "Source of ECN tasks",
    "Task generation rules",
    "ECN form content",
    "ECN approval process (including OA integration)",
    "ECN standardization",
    "ECN archival management",
    "Statistical analysis",
]
for item in ecn_scope:
    doc.add_paragraph(item, style="List Bullet")

# 6e – FQA
add_heading(doc, "6e. FQA – Final Quality Assurance (FQA Section)", 2)

add_image_if_exists(doc, "Screenshot 2026-03-31 101815.png",
                    "Fig 6.11 – FQA Survey Q&A (6 questions answered)")
add_image_if_exists(doc, "Screenshot 2026-03-31 111059.png",
                    "Fig 6.12 – FQA / FQC Visual Inspection Flowchart")

fqa_qa = [
    ("1", "Are the current FQA inspection tasks – outer layer sampling inspection and engineering measurement – both being performed?",
     "Yes, both performed."),
    ("2", "What is the source of FQA visual sampling inspection and engineering measurement tasks? Are they automatically generated by the system based on predefined rules, or are they manually created by FQA personnel?",
     "Yes, predefine rules and Manual created."),
    ("3", "At what level are the FQA visual sampling inspection standards and engineering measurement standards defined? Are they defined by product type or by product ID?",
     "Define by Product ID (Customer Wise)."),
    ("4", "Which sampling standard is used for FQA visual sampling inspection?",
     "Base on MIL-STD-105E standard."),
    ("5", "What is the source of FQA engineering measurement data? Is it entered manually by FQA inspectors, or can it be retrieved from equipment?",
     "Both, entered manually and able to be retrieved from equipment (current they are running SEMI Auto)."),
    ("6", "How are non-conforming FQA inspection results handled? Are they returned to the previous station?",
     "Yes (partial answer visible in source)."),
]

tbl7 = doc.add_table(rows=1, cols=3)
tbl7.style = "Light Grid Accent 1"
shade_row(tbl7.rows[0], "0070C0")
for cell, h in zip(tbl7.rows[0].cells, ["#", "Survey Question", "Ascent's Answer"]):
    cell.text = h
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
for row_data in fqa_qa:
    row = tbl7.add_row()
    for i, val in enumerate(row_data):
        row.cells[i].text = val

add_heading(doc, "FQC/FQA Flow (from Glorysoft flowchart):", 3)
fqc_flow = [
    "MES: FQC inbound → LOT card unpacking",
    "QMS: FQC automatically/manually creates visual inspection record form (Note 1: FQC inbound calls QMS interface to generate FQC inspection task 2. If disassembly card exists, manually create task)",
    "QMS: Enter inspection data",
    "QMS: Inspection data save and submit",
    "After FQC submission: Generate FQA appearance inspection tasks by work order dimension 2. Add interface calls",
    "QMS: FQA appearance inspection record sheet → Enter inspection data",
    "Is the test result qualified? → If NO: FQC full appearance inspection (Note: If FQA inspection fails, MES control prohibits proceeding to packaging; quantity passed must not exceed work order quantity. Add interface for MES station-out calls)",
    "If YES → Continue to packaging/shipment"
]
for step in fqc_flow:
    doc.add_paragraph(step, style="List Bullet")

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 7 – MES SCREENSHOTS & DEMO NOTES
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "7. MES System Screenshots & Live Demo Notes", 1)
doc.add_paragraph(
    "The following screenshots show the Glorysoft MES&QMS-DEV system (v3.0.0) "
    "as demonstrated during the workshop sessions. Server: MES&QMS-DEV, "
    "Location: 江门揽达二厂-TEST (Jiangmen test site)."
)

add_image_if_exists(doc, "Screenshot 2026-03-27 135542.png",
                    "Fig 7.1 – MSA Survey Analyst module: MSATaskManage, MSAMeasuredvalue screens")
add_image_if_exists(doc, "Screenshot 2026-03-27 140549.png",
                    "Fig 7.2 – MSA Measured Value Detail: ISMETHOD4Tables tab with measurement data (3 appraisers × 3 trials)")
add_image_if_exists(doc, "Screenshot 2026-03-30 101244.png",
                    "Fig 7.3 – SPC_Manage module: SPCItemClassify, SPCItemBinding, SPCRulesManage (PROD server)")

add_heading(doc, "Navigation Menu Modules Visible in Demo:", 2)
modules = [
    "SPC_Manage → SPCItemClassify, SPCItemBinding, SPCRulesManage, SPCManage, SPCTask, SPCOutControlMana, SPCOutControlImprove, SPCanalysis",
    "Lock_Manage",
    "IQC",
    "IPQC",
    "PHY (Physical Testing)",
    "ChemicalLab",
    "IPQA",
    "FQA",
    "QMS_NCMManager (Non-Conformance)",
    "ScrapManager",
    "Cal (Calibration)",
    "MSA → MSASurveyAnalyst → MSAPlanManage, MSATaskManage, MSAMeasuredvalue, MSAMeasuredvalueStability, QMS_MSAMeasuredvalueBias, QMS_MSAMeasuredvalueLinear, QMS_MSAMeasuredvalueKappa",
    "SQYManage",
    "CARManage",
    "OQCManage",
    "EQPAlarm",
    "ProcessStandard",
]
for m in modules:
    doc.add_paragraph(m, style="List Bullet")

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 8 – PCB DATA MODEL
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "8. PCB Manufacturing Data Model", 1)

add_heading(doc, "8a. LOT Structure & Panelization", 2)
add_image_if_exists(doc, "WhatsApp Image 2026-06-30 at 11.44.24 AM.jpeg",
                    "Fig 8.1 – PCB Panelization: Cards/Array structure and production panel (PP) tracking")

doc.add_paragraph(
    "The PCB manufacturing lot structure follows a hierarchy:\n\n"
    "• Cards / Array (Supply Format): 4 cards per array\n"
    "• Arrays / Production Panel (PP): 4 arrays per panel = 16 total cards per PP\n"
    "• Customer Order Example: 160 Cards → 10 Production Panels (PPs)\n\n"
    "The Lot ID = JTR Number + LOT Number (from SAP Work Order). "
    "Split lots use sub-lot numbering in MES. Split/Merge results must sync back to SAP."
)

add_heading(doc, "Double-Sided Board Process Tracking (Example):", 3)
tbl8 = doc.add_table(rows=1, cols=4)
tbl8.style = "Light Grid Accent 1"
shade_row(tbl8.rows[0], "0070C0")
for cell, h in zip(tbl8.rows[0].cells, ["Process", "Start Panels", "Start Cards", "Good Cards"]):
    cell.text = h
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
ds_data = [
    ("Drilling", "10", "160", "160"),
    ("Copper Plating", "10", "160", "160"),
    ("Photo Process", "10", "160", "160"),
    ("AOI", "10", "—", "—"),
]
for row_data in ds_data:
    row = tbl8.add_row()
    for i, val in enumerate(row_data):
        row.cells[i].text = val

doc.add_paragraph()
add_heading(doc, "8b. Scrap Codes & Yield Group Codes", 2)
add_image_if_exists(doc, "WhatsApp Image 2026-07-01 at 2.21.09 PM.jpeg",
                    "Fig 8.2 – Scrap Codes and Yield Group Codes (Reference from Ascent team)")

doc.add_paragraph()
tbl9a = doc.add_table(rows=1, cols=2)
tbl9a.style = "Light Grid Accent 1"
shade_row(tbl9a.rows[0], "0070C0")
for cell, h in zip(tbl9a.rows[0].cells, ["Scrap Code", "Description"]):
    cell.text = h
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
scrap_codes = [
    ("FM66", "Foreign Material"),
    ("GN11", "Process Residue"),
    ("GN75", "Destroyed Cards"),
    ("GN77", "Scratches"),
    ("OT85", "Trials"),
    ("OT86", "Missing Card"),
    ("OT87", "Over Production"),
    ("OT88", "Destructive Testing"),
]
for row_data in scrap_codes:
    add_table_row(tbl9a, row_data)

doc.add_paragraph()
tbl9b = doc.add_table(rows=1, cols=2)
tbl9b.style = "Light Grid Accent 1"
shade_row(tbl9b.rows[0], "0070C0")
for cell, h in zip(tbl9b.rows[0].cells, ["Yield Group Code", "Process"]):
    cell.text = h
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
yield_codes = [
    ("100", "ME"),
    ("110", "CAM"),
    ("120", "Artwork"),
    ("150", "NPI_Tech"),
    ("200", "Pressing"),
    ("300", "Drilling"),
    ("310", "LASER Drill"),
    ("400", "IL Photo"),
    ("410", "IL AOI"),
    ("450", "OL Photo"),
    ("460", "OL AOI"),
    ("500", "Copper Plating"),
    ("510", "Via Filling"),
    ("600", "Solder Mask"),
    ("610", "SM Plugin"),
    ("620", "Resin Plugging"),
    ("700", "Immersion Tin"),
    ("710", "ENiG"),
]
for row_data in yield_codes:
    add_table_row(tbl9b, row_data)

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 9 – OPEN ACTION ITEMS
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "9. Open Action Items & Gap Resolution (BRS Sign-Off Tracker)", 1)

add_image_if_exists(doc, "WhatsApp Image 2026-07-08 at 12.28.40 PM.jpeg",
                    "Fig 9.1 – Open Action Items Tracker (July 8, 2026)")
add_image_if_exists(doc, "WhatsApp Image 2026-07-08 at 12.32.40 PM.jpeg",
                    "Fig 9.2 – Gap Resolution & BRS Sign-Off Items (July 8, 2026)")

add_heading(doc, "Key Open Items (Transcribed):", 2)
open_items = [
    ("Santosh + Jais + Ronna", "Open",
     "Triggered by Day 3 EAP discussion. Different alarm scenarios: unreadable code, "
     "quantity mismatch, non-production task, Q-Time expiry, chemistry out-of-range. "
     "ORP and control plan reaction will be defined.",
     "Safi", "2 months"),
    ("Santosh + Ronna", "Open",
     "Confirm AOI/VRS machine result output capability to MES – check with TZTEK and "
     "selected AOI vendor on interface format. AOI vendor will be confirmed next week.",
     "Rajagopal", "During EAP Integration"),
    ("Vijay", "Open",
     "Lot ID decision: confirm whether Lot ID is generated in SAP or MES. "
     "Current assumption: LOT ID = JTR Number + LOT Number (from SAP WO). "
     "Split lots use sub-lot numbering in MES. Split/Merge results must sync back to SAP. "
     "Lot ID will be created in SAP. Split order will also be created in SAP.",
     "Santosh", "Pending"),
    ("Santosh", "Open",
     "Confirm sampling check/inspection behaviour at carrier level – when is a carrier "
     "released for inspection vs. production? From Day 3 EAP session: sampling check/inspection "
     "at carrier level not yet confirmed. Affects carrier state machine design in EAP.",
     "Santosh", "Pending"),
    ("Harisha / Santosh", "Closed",
     "DOE (Experiment Management) scope – confirm this is in Phase 1. "
     "MES Requirement: Phase 1 = standard PCB; Phase 2 = Automotive/AI/Datacentre. "
     "DOE may be Phase 2.",
     "—", "Closed"),
    ("Ascent QMS Team + Ronna", "Open",
     "QMS system name, version, and API method – provide to Ronna to begin QMS module scoping. "
     "Blocking QMS integration design. Need: system name, version, API method (REST/SOAP/file-based/DB direct), "
     "vendor contact person. API send out for Ascent team to review.",
     "Glorysoft", "Need more information"),
    ("QMS Manager", "Open",
     "Defect code taxonomy list per station (AOI inner/outer, VRS, AVI, BBT, FQC) – "
     "provide complete list to Ronna. Required for E-Mapping integration, AVI reporting, "
     "and BBT fail categorisation. Each station needs its own defect code set.",
     "Niharika", "Already Shared to Glorysoft team"),
    ("Santosh + Ronna", "Open",
     "Controlled Impedance Check (MLB): confirm routing position – after BBT, before FQC, "
     "or after FQC. TDR impedance test for Varroc MLB (C000024). Three options: (A) after BBT "
     "before FQC, (B) after FQC, (C) standalone station. Must be added to MLB 26-step routing. "
     "Before Routing process in Panel form.",
     "Rajagopal", "Pending"),
]

tbl10 = doc.add_table(rows=1, cols=5)
tbl10.style = "Light Grid Accent 1"
shade_row(tbl10.rows[0], "0070C0")
for cell, h in zip(tbl10.rows[0].cells, ["Owner", "Status", "Description", "Responsible", "Timeline"]):
    cell.text = h
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
for row_data in open_items:
    row = tbl10.add_row()
    for i, val in enumerate(row_data):
        row.cells[i].text = val
    if row_data[1] == "Closed":
        shade_row(row, "C6EFCE")
    elif row_data[1] == "Open":
        shade_row(row, "FFEB9C")

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 10 – PROCESS FLOWCHARTS
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "10. Process Flowcharts", 1)

doc.add_paragraph(
    "The following flowcharts were shared by the Glorysoft team and represent the "
    "standard process flows to be implemented in the MES/QMS modules."
)

add_heading(doc, "10.1 Measurement & Inspection Tool Management (Calibration)", 2)
add_image_if_exists(doc, "Screenshot 2026-03-27 100855.png",
                    "Fig 10.1 – Calibration Flow: Configuration Item → Add Measuring/Test Equipment Ledger → "
                    "Set Calibration Plan → Internal/External Calibration → Tasks → Enter Inspection Results → Result Judgment")

add_heading(doc, "10.2 MSA Flow (Page 2 – MSA Analysis)", 2)
add_image_if_exists(doc, "Screenshot 2026-03-27 134303.png",
                    "Fig 10.2 – MSA Analysis Flow: Synchronize Metrology Instrument Ledger → Add Equipment MSA Ledger → "
                    "MSA Analysis Task Management → Corresponding Analysis Tasks by Category → Enter Inspection Results → "
                    "Result Judgment → MSA Completed")

add_heading(doc, "10.3 ECN (Engineering Change Notice) Flow", 2)
add_image_if_exists(doc, "QMS Workshop Day 5 - Quality Dept - ECN _ Microsoft Teams 30-03-2026 13_49_49.png",
                    "Fig 10.3 – ECN Complete Flowchart (Workshop Day 5, March 30, 2026)")

add_heading(doc, "10.4 FQC/FQA Visual Inspection Flow", 2)
add_image_if_exists(doc, "Screenshot 2026-03-31 101815.png",
                    "Fig 10.4 – FQC/FQA Visual Inspection Flow (QMS-MSA.pdf, Glorysoft)")

add_heading(doc, "10.5 Unqualified (Non-conforming) Handling Process", 2)
add_image_if_exists(doc, "Screenshot 2026-03-31 140120.png",
                    "Fig 10.5 – Unqualified Handling Process: Begin → Determine method → Develop rework params → "
                    "Establish quality control requirements → Manager review → Insert rework process to ERP → "
                    "Rework result confirmation → Process ended")

add_heading(doc, "10.6 Scrap Management – Severity/Impact Matrix", 2)
add_image_if_exists(doc, "WhatsApp Image 2026-07-06 at 11.37.18 AM.jpeg",
                    "Fig 10.6 – MRB Severity vs Impact Matrix (S1–S3 × I1–I3 → Levels L1–L4)")

doc.add_paragraph()
add_heading(doc, "MRB Approval Levels:", 3)
mrb_levels = [
    ("L1", "Quality Engineer, Quality Engineering Manager, Process/Production Manager, Plant Quality Head"),
    ("L2", "Quality Engineer, Quality Engineering Manager, Process/Production Manager"),
    ("L3", "Quality Engineer, Quality Engineering Manager"),
    ("L4", "Quality Engineer"),
]
tbl11 = doc.add_table(rows=1, cols=2)
tbl11.style = "Light Grid Accent 1"
shade_row(tbl11.rows[0], "0070C0")
for cell, h in zip(tbl11.rows[0].cells, ["Level", "Approvers"]):
    cell.text = h
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
for row_data in mrb_levels:
    add_table_row(tbl11, row_data)

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 11 – MES REQUIREMENTS (ASCENT TEAM)
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "11. MES Requirements (Ascent Team)", 1)
add_image_if_exists(doc, "WhatsApp Image 2026-06-10 at 9.41.07 AM.jpeg",
                    "Fig 11.1 – MES Requirements Sheet (shared June 10, 2026 by Ascent team)")

doc.add_paragraph()
add_heading(doc, "Key MES Requirements (Transcribed):", 2)
mes_reqs = [
    ("SAP ↔ MES Integration",
     "SAP and MES should exchange production data automatically.",
     "Production orders from SAP visible in MES; Production status and consumption sync b/w MES and SAP; Real-time sync without manual data entry. Data will be captured in EAP; communication will be shared to MES."),
    ("Machine Data Collection",
     "All machines should send operational data automatically to MES.",
     "Capture machine parameters (Temperature, Speed, Pressure, etc.); Machine status monitoring (Running / Idle / Fault); Production count collection from each machine."),
    ("End-to-End Traceability",
     "Track each product from raw material to finished product.",
     "Barcode / QR-based tracking system; Record machine, operator, material, and process details; Complete traceability history report for every product."),
    ("Process Parameter Monitoring and plant control measure",
     "Monitor all critical process parameters continuously and plant control measure.",
     "Real-time monitoring of pH, temperature, humidity, and pressure; Data logging for every batch/product; Automatic alerts for out-of-limit values."),
    ("Reports & Dashboard Visualization",
     "The system should provide clear production and performance reports. All report can be visualized in graphical representation.",
     "Production reports (Output, Yield, Rejection); OEE / Machine efficiency reports; User-customizable dashboards; Export reports in Excel/PDF format."),
]

tbl12 = doc.add_table(rows=1, cols=3)
tbl12.style = "Light Grid Accent 1"
shade_row(tbl12.rows[0], "0070C0")
for cell, h in zip(tbl12.rows[0].cells, ["Requirement", "Explanation", "Deliverables"]):
    cell.text = h
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
for row_data in mes_reqs:
    add_table_row(tbl12, row_data)

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 12 – SAP–POWER BI INTEGRATION
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "12. SAP–Power BI Integration Notes", 1)
doc.add_paragraph(
    "The team explored using Power BI for production dashboards connecting to SAP data. "
    "Two main integration approaches were documented:"
)

bi_methods = [
    ("Method A: SAP HANA Database Connector",
     "Connects Power BI directly to the SAP HANA database. Best for real-time reporting and "
     "handling millions of rows. Uses DirectQuery mode for live dashboards. "
     "Connection format: servername:30015"),
    ("Method B: OData Feed",
     "Web-based protocol. Preferred for cloud-based reporting. Respects business logic and "
     "security already built into SAP. URL format: https://[Host]/sap/opu/odata/sap/[Service_Name]. "
     "Recommended for initial setup at Ascent Circuits due to ease of configuration."),
    ("Method C: SAP Business Warehouse (BW) Connector",
     "Traditional method for accessing data from SAP data warehouses. Uses Import mode "
     "(copies data, fast but not live) or DirectQuery mode (live but slower)."),
]

for method, desc in bi_methods:
    add_heading(doc, method, 3)
    doc.add_paragraph(desc)

add_note(doc, "For Ascent Circuits, the recommendation (from SAP_PowerBI_Integration_Report_v2.docx) "
              "is to start with OData Feed method, then switch to SAP HANA Connector if performance bottlenecks arise.")

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 13 – TECHNICAL ARCHITECTURE
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "13. Technical Architecture: Server, EAP, SECS/GEM, Q-Time", 1)

add_heading(doc, "13.1 Server-Side Infrastructure", 2)
doc.add_paragraph(
    "The MES platform requires High-Availability (HA) clustering. Key requirements:\n"
    "• Virtualized environment or enterprise cloud platform (e.g., SmartX ECP)\n"
    "• Instant VM failover in case of hardware failure\n"
    "• Thousands of transactions per second for routing decisions and quality gating\n"
    "• Separate staging tables between MES and SAP to prevent overwhelming SAP with granular data"
)

add_heading(doc, "13.2 Equipment Automation Program (EAP)", 2)
doc.add_paragraph(
    "The EAP is the software interface between MES and physical manufacturing tools. It:\n"
    "• Translates MES high-level commands into machine-specific protocols\n"
    "• Parses raw sensor data and equipment status flags into normalized payloads for MES/SPC\n"
    "• Uses microservices architecture to isolate communication drivers per machine type\n"
    "• Supports approximately 80 different equipment types at Ascent\n\n"
    "Protocol standards supported:"
)

protocol_data = [
    ("SECS/GEM (SEMI E30/E37)",
     "Wet processes, CNC drilling, plating baths. Complex state models, recipe management, alarm matrices.",
     "High – requires deep object model mapping"),
    ("IPC-2591 CFX",
     "SMT, component placement, reflow, AOI. AMQP v1 messaging, big data transport.",
     "Medium – plug-and-play with modern SMT equipment"),
    ("OPC UA / Modbus TCP",
     "Legacy PLCs, facilities management, conveyors.",
     "Low – ubiquitous but needs translation layers"),
]
tbl13 = doc.add_table(rows=1, cols=3)
tbl13.style = "Light Grid Accent 1"
shade_row(tbl13.rows[0], "0070C0")
for cell, h in zip(tbl13.rows[0].cells, ["Protocol", "Primary Application", "Implementation Complexity"]):
    cell.text = h
    cell.paragraphs[0].runs[0].font.color.rgb = RGBColor(255,255,255)
    cell.paragraphs[0].runs[0].bold = True
for row_data in protocol_data:
    add_table_row(tbl13, row_data)

add_heading(doc, "13.3 Lot Q-Time (Queue Time) Management", 2)
add_image_if_exists(doc, "WhatsApp Image 2026-06-09 at 2.33.32 PM.jpeg",
                    "Fig 13.1 – Lot Multi-Q-Time Management (Glorysoft, June 9 2026)")

doc.add_paragraph()
doc.add_paragraph(
    "Q-Time defines time constraints between process steps. Two types:"
)
qtime_items = [
    "MAXIMAL Type: Timer with the earliest expiration time serves as primary Q-Time Action. "
    "Example: Q-Time3 (50min) is selected over Q-Time4 (60min) for MAXIMAL type.",
    "MINIMAL Type: Timer with the latest expiration time governs. "
    "Example: Q-Time2 (30min) is selected over Q-Time1 (10min) for MINIMAL type.",
    "minimalExpireTime: During Track-In, if a value exists, system compares it with the current maximum timeout among all MINIMAL type Q-Times and assigns the LARGER value.",
    "expireTime: During Track-In or when a timeout triggers, system compares with minimum timeout among all MAXIMAL type Q-Times and assigns the SMALLER value.",
    "Example scenario: When a lot exits Step3 having 4 simultaneous Q-Time timers (10min, 30min, 50min, 60min), "
    "Q-Time1 & Q-Time2 are MINIMAL type → Q-Time2 (30min, longest) governs Track-In; "
    "Q-Time3 & Q-Time4 are MAXIMAL type → Q-Time3 (50min, earliest) governs the lot's Q-Time Action.",
]
for item in qtime_items:
    doc.add_paragraph(item, style="List Bullet")

add_heading(doc, "13.4 Scrap Management Key Points (Meeting Minutes – July 1, 2026)", 2)
add_image_if_exists(doc, "WhatsApp Image 2026-07-06 at 12.15.39 PM.jpeg",
                    "Fig 13.2 – Scrap Management Meeting Minutes email (July 1, 2026)")

scrap_notes = [
    "Auto raised MRB if there were ≥ 8 defect PP on single Yield Group & Single Scratch Code.",
    "Example: Yield group (YG001) having 8 defected PP on single scratch code (SC001) → MRB auto raised.",
    "There were scenarios affected Tightening/Relaxing Configuration on MRB raised.",
    "Same scratch code could apply for different Yield Groups.",
    "Next discussion: after analysis – Monday preferred (6 July).",
    "Action – Ascent QMS team: Provide the Yield group matrix and severity matrix (Severity vs impact).",
    "Action – Ascent QMS team: Share relevant materials (defect examples, process flows, any supporting documentation) prior to the follow-up meeting.",
    "Action – Ascent QMS team: MLB auto-raise conditions vs when QE engineer approval is required.",
]
for note in scrap_notes:
    doc.add_paragraph(note, style="List Bullet")

add_heading(doc, "13.5 Follow-Up Discussion Points (July 8, 2026 – Scrap/E-Mapping)", 2)
add_image_if_exists(doc, "WhatsApp Image 2026-07-08 at 12.58.58 PM.jpeg",
                    "Fig 13.3 – Follow-up action items from Scrap Management session (July 8, 2026)")

followup_items = [
    "Yield Rate action: reached or below the limit – what should be done? Email? Hold the lot? Stop the machine?",
    "Defect card per array for X-out allowed. Example: Defect card per array set as 1 means those arrays can contain 1 defect card allowed to pack.",
    "How does the system calculate the X-out array?",
    "E-mapping in MES: SAP records scrap quantity but no location. How to apply it in the e-mapping to know the location of defected card?",
    "For Key points #4d and #4e: Instead of MRB raised automatically, shall QE decide after receiving email notification? Ascent QMS team question.",
]
for item in followup_items:
    doc.add_paragraph(item, style="List Bullet")

# ═════════════════════════════════════════════════════════════════════════════
# SECTION 14 – INFERENCES & RECOMMENDATIONS
# ═════════════════════════════════════════════════════════════════════════════
doc.add_page_break()
add_heading(doc, "14. Inferences & Recommendations", 1)

add_heading(doc, "14.1 Mock SAP Integration for Local Testing", 2)
doc.add_paragraph(
    "Based on all meeting materials, the following is needed to simulate SAP ↔ MES data flows "
    "in a local development environment (OpenMES running via Docker):"
)

mock_sap = [
    ("Interface QMS-SAP-001 (Incoming Material Arrival)",
     "SAP → QMS. Create a mock endpoint that posts: Material ID, Material Name, Arrival Qty, "
     "Unit, Supplier Code, Supplier Name, Arrival Time, Batch No., Material Category, "
     "Delivery Note No., Purchase Order No., Expiry Date."),
    ("Interface QMS-SAP-002 (Inspection Result Feedback)",
     "QMS → SAP. Mock SAP should expose a receiver endpoint accepting: Batch No., "
     "Delivery Note No., Inspection Result, Disposition Method."),
    ("Interface QMS-SAP-003 (Material Master Sync)",
     "MES → QMS. Sync basic material master: Material ID, Name, Description, Category, Model."),
    ("Interface QMS-MES-001 (Production Inspection Request)",
     "MES → QMS. When a lot enters a process station, MES sends: Work Order No., Batch No., "
     "Product ID, WO quantities (PNL/SET/PCS), Action (Load/Unload/Out-station), Process codes."),
    ("Interface QMS-MES-002 (IPQC Result Feedback)",
     "QMS → MES. QMS sends back inspection result (Pass/Fail) to MES to gate lot progression."),
    ("Work Order / Production Order Push",
     "SAP PP → MES. Mock SAP should push Production Orders containing: WO number, Product ID, "
     "BOM, routing (process sequence), quantities."),
    ("Goods Receipt / Material Consumption",
     "MES → SAP MM. After production completion, MES posts material consumption data to SAP."),
    ("Lot ID Generation",
     "Decision per open item: Lot ID = JTR Number + LOT Number from SAP WO. "
     "SAP creates the initial lot; split orders also created in SAP; sub-lot numbering in MES."),
]
for title, desc in mock_sap:
    add_heading(doc, title, 3)
    doc.add_paragraph(desc)

add_heading(doc, "14.2 Integration Architecture for Mock SAP DB", 2)
doc.add_paragraph(
    "Recommended implementation for local testing:\n\n"
    "1. Create a mock_sap SQLite/MySQL database with tables mirroring SAP MM/PP/QM objects\n"
    "2. Expose REST API endpoints that simulate SAP BAPI calls (via a lightweight Flask/Laravel server)\n"
    "3. OpenMES calls these endpoints for: production order retrieval, material master sync, goods receipt posting\n"
    "4. Mock SAP receives callbacks from OpenMES for: inspection results, material consumption, scrap reporting\n"
    "5. Add a simple dashboard to visualize the simulated SAP data state and the MES integration calls in real-time"
)

add_heading(doc, "14.3 PCB-Specific Integration Notes", 2)
pcb_notes = [
    "E-Mapping: SAP tracks scrap quantity only. MES must track card location within the panel to "
    "enable e-mapping (which specific card in which array is defective).",
    "X-out tracking: System must calculate X-out arrays based on defect cards per array threshold.",
    "MRB auto-raise threshold: ≥ 8 defect PP on single Yield Group & Single Scratch Code triggers MRB.",
    "FQA inspection standard: MIL-STD-105E, defined per Product ID (customer-wise).",
    "Calibration: IATF 16949 standard governs MSA rules at Ascent.",
    "SPC charts: X-R, X-S, I-MR are the primary chart types. Histogram/scatter may be needed for Phase 2.",
    "DOE (Design of Experiments): Confirmed for Phase 2 (Automotive/AI/Datacentre PCB), not Phase 1.",
    "Controlled Impedance (TDR test for Varroc MLB): Position in routing still under discussion (after BBT, before FQC, or after FQC).",
]
for note in pcb_notes:
    doc.add_paragraph(note, style="List Bullet")

# ═════════════════════════════════════════════════════════════════════════════
# SAVE
# ═════════════════════════════════════════════════════════════════════════════
doc.save(OUT_PATH)
print(f"✅ Document saved: {OUT_PATH}")
