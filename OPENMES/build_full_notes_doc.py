"""
OpenMES - Complete System Architecture & Notes
Research-paper-level deep dive into every module, table, field, and interconnection.
Generates a comprehensive .docx covering the full application end to end.
"""
from docx import Document
from docx.shared import Pt, RGBColor, Inches, Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

# ── colour palette ──────────────────────────────────────────────────────
NAVY      = RGBColor(0x1B, 0x3A, 0x6B)
STEEL     = RGBColor(0x2E, 0x86, 0xAB)
TEAL      = RGBColor(0x2A, 0x9D, 0x8F)
RED       = RGBColor(0xE6, 0x39, 0x46)
WHITE     = RGBColor(0xFF, 0xFF, 0xFF)
LIGHT_BG  = RGBColor(0xF1, 0xF8, 0xFC)
GREY_BG   = RGBColor(0xF5, 0xF5, 0xF5)
GREEN_BG  = RGBColor(0xE8, 0xF5, 0xE9)
YELLOW_BG = RGBColor(0xFF, 0xFD, 0xE7)
LIGHT_RED = RGBColor(0xFF, 0xE0, 0xE0)
DARK      = RGBColor(0x22, 0x22, 0x22)

doc = Document()
for s in doc.sections:
    s.top_margin = Cm(1.8); s.bottom_margin = Cm(1.8)
    s.left_margin = Cm(2); s.right_margin = Cm(2)

# ── helpers ─────────────────────────────────────────────────────────────
def set_cell_bg(cell, rgb):
    tc = cell._tc; tcPr = tc.get_or_add_tcPr()
    shd = OxmlElement('w:shd')
    hx = f"{rgb[0]:02X}{rgb[1]:02X}{rgb[2]:02X}"
    shd.set(qn('w:val'), 'clear'); shd.set(qn('w:color'), 'auto'); shd.set(qn('w:fill'), hx)
    tcPr.append(shd)

def set_cell_border(cell, sz=8, color="2E86AB"):
    tc = cell._tc; tcPr = tc.get_or_add_tcPr()
    bds = OxmlElement('w:tcBorders')
    for side in ('top','left','bottom','right'):
        bd = OxmlElement(f'w:{side}')
        bd.set(qn('w:val'), 'single'); bd.set(qn('w:sz'), str(sz))
        bd.set(qn('w:space'), '0'); bd.set(qn('w:color'), color)
        bds.append(bd)
    tcPr.append(bds)

def h1(text, color=NAVY):
    p = doc.add_paragraph(); p.paragraph_format.space_before = Pt(18); p.paragraph_format.space_after = Pt(6)
    r = p.add_run(text); r.bold = True; r.font.size = Pt(16); r.font.color.rgb = color
    pPr = p._p.get_or_add_pPr(); pBdr = OxmlElement('w:pBdr')
    b = OxmlElement('w:bottom'); b.set(qn('w:val'), 'single'); b.set(qn('w:sz'), '6')
    b.set(qn('w:space'), '1'); b.set(qn('w:color'), '2E86AB'); pBdr.append(b); pPr.append(pBdr)

def h2(text, color=STEEL):
    p = doc.add_paragraph(); p.paragraph_format.space_before = Pt(12); p.paragraph_format.space_after = Pt(4)
    r = p.add_run(text); r.bold = True; r.font.size = Pt(13); r.font.color.rgb = color

def h3(text, color=TEAL):
    p = doc.add_paragraph(); p.paragraph_format.space_before = Pt(8); p.paragraph_format.space_after = Pt(3)
    r = p.add_run(text); r.bold = True; r.font.size = Pt(11); r.font.color.rgb = color

def body(text, bold=False, size=10, color=None):
    p = doc.add_paragraph(); p.paragraph_format.space_before = Pt(2); p.paragraph_format.space_after = Pt(4)
    r = p.add_run(text); r.bold = bold; r.font.size = Pt(size)
    if color: r.font.color.rgb = color
    return p

def bullet(text, level=0):
    p = doc.add_paragraph(style='List Bullet')
    p.paragraph_format.left_indent = Inches(0.3 + level * 0.25)
    p.paragraph_format.space_before = Pt(1); p.paragraph_format.space_after = Pt(1)
    r = p.add_run(text); r.font.size = Pt(9)

def wide_table(rows_data, headers, hdr_bg=NAVY):
    cols = len(headers)
    tbl = doc.add_table(rows=0, cols=cols)
    tbl.style = 'Table Grid'; tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr = tbl.add_row()
    for i, h in enumerate(headers):
        c = hdr.cells[i]; set_cell_bg(c, hdr_bg)
        p = c.paragraphs[0]; p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r = p.add_run(h); r.bold = True; r.font.color.rgb = WHITE; r.font.size = Pt(9)
    for ri, rd in enumerate(rows_data):
        row = tbl.add_row(); bg = GREY_BG if ri % 2 == 0 else WHITE
        for i, val in enumerate(rd):
            c = row.cells[i]; set_cell_bg(c, bg)
            p = c.paragraphs[0]; r = p.add_run(str(val)); r.font.size = Pt(8)
    doc.add_paragraph()

def two_col(rows, header=None, hdr_bg=STEEL):
    tbl = doc.add_table(rows=0, cols=2); tbl.style = 'Table Grid'; tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    if header:
        hr = tbl.add_row()
        for i, h in enumerate(header):
            c = hr.cells[i]; set_cell_bg(c, hdr_bg)
            p = c.paragraphs[0]; p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            r = p.add_run(h); r.bold = True; r.font.color.rgb = WHITE; r.font.size = Pt(9)
    for ri, (l, rv) in enumerate(rows):
        row = tbl.add_row(); bg = GREY_BG if ri % 2 == 0 else WHITE
        lc = row.cells[0]; set_cell_bg(lc, bg); lr = lc.paragraphs[0].add_run(l); lr.bold = True; lr.font.size = Pt(9)
        rc = row.cells[1]; set_cell_bg(rc, bg); rr = rc.paragraphs[0].add_run(rv); rr.font.size = Pt(9)
    doc.add_paragraph()

def callout(text, kind="note"):
    cols = {"note": (LIGHT_BG, NAVY), "tip": (GREEN_BG, TEAL), "warn": (YELLOW_BG, RGBColor(0xB7,0x79,0x00)), "crit": (LIGHT_RED, RED)}
    bg, fg = cols.get(kind, cols["note"])
    tbl = doc.add_table(rows=1, cols=1); c = tbl.cell(0, 0)
    set_cell_bg(c, bg); set_cell_border(c, sz=10, color=f"{fg[0]:02X}{fg[1]:02X}{fg[2]:02X}")
    p = c.paragraphs[0]; p.paragraph_format.space_before = Pt(5); p.paragraph_format.space_after = Pt(5)
    r = p.add_run(text); r.font.size = Pt(9)
    doc.add_paragraph()

def banner(title, sub="", bg=NAVY, fg=WHITE):
    tbl = doc.add_table(rows=1, cols=1); tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    c = tbl.cell(0, 0); set_cell_bg(c, bg); c.width = Inches(6.5)
    p = c.paragraphs[0]; p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(8); p.paragraph_format.space_after = Pt(8)
    r = p.add_run(title); r.bold = True; r.font.size = Pt(18); r.font.color.rgb = fg
    if sub: p.add_run("\n"); r2 = p.add_run(sub); r2.font.size = Pt(10); r2.font.color.rgb = fg
    doc.add_paragraph()

# ══════════════════════════════════════════════════════════════════════════
# COVER
# ══════════════════════════════════════════════════════════════════════════
banner("OpenMES - Complete System Architecture", "Research-Level Deep Dive\nEvery Module, Table, Field, Relationship & Automation Flow", bg=NAVY)
two_col([
    ("Document Type:", "Comprehensive Technical Reference / Internal Notes"),
    ("Application:", "OpenMES v1.x (open-source Laravel MES)"),
    ("Backend Stack:", "PHP 8.3 / Laravel 11 / PostgreSQL 16 / Docker"),
    ("Frontend Stack:", "React SPA (Vite) with REST API"),
    ("Deployment:", "Docker Compose (Nginx + PHP-FPM + PostgreSQL)"),
    ("Target Factory:", "Ascent Circuits - PCB Fabrication"),
], header=["Property", "Value"], hdr_bg=STEEL)
doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# TABLE OF CONTENTS
# ══════════════════════════════════════════════════════════════════════════
h1("Table of Contents")
toc_items = [
    "1.  System Architecture Overview",
    "2.  Database Schema - Complete Table Catalog (94 Models, 180+ Migrations)",
    "3.  MODULE: Orders (Work Orders, Batches, Steps, CSV Import)",
    "4.  MODULE: Production (Product Types, Process Templates, Shifts, BOM)",
    "5.  MODULE: Materials (Materials, Material Lots, Sublots, Stock Movements)",
    "6.  MODULE: Traceability (LOT Sequences, Serial Units, Step History, Genealogy)",
    "7.  MODULE: Process Segments (ISA-95 Reusable Operation Definitions)",
    "8.  MODULE: Production Lines (Lines, Workstations, Workstation Types, States)",
    "9.  MODULE: Issues / Andon (Issue Types, Issues, Blocking Logic)",
    "10. MODULE: Quality (Inspection Plans, Inspections, Quality Checks, Scrap)",
    "11. MODULE: Machine Connectivity (MQTT / OPC-UA / Modbus, Tags, Signals)",
    "12. MODULE: Analytics & OEE (OEE Records, Downtime, Reports)",
    "13. MODULE: Personnel & Scheduling (Workers, Crews, Skills, Shifts, Handovers)",
    "14. MODULE: Packaging & Pallets (Scan Logs, EANs, Label Templates)",
    "15. MODULE: Custom Fields (Dynamic Schema Extension)",
    "16. MODULE: Settings & Admin (Sites, Areas, Divisions, Factories, Tenants, Users, Roles, Audit)",
    "17. MODULE: Integrations (SAP / ERP, CSV Import, Webhooks, IntegrationConfig)",
    "18. Master ER Diagram - All 60+ Tables and Their Relationships",
    "19. Data Flow: End-to-End Work Order Lifecycle",
    "20. Data Flow: Material Traceability Chain",
    "21. Data Flow: Machine Signal to MES Action (IoT Automation)",
    "22. SAP Integration Architecture",
    "23. API Endpoint Catalog (59 Controllers)",
]
for item in toc_items:
    bullet(item)
doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 1 - ARCHITECTURE
# ══════════════════════════════════════════════════════════════════════════
h1("1. System Architecture Overview")
body("OpenMES is an open-source Manufacturing Execution System built on Laravel 11 (PHP 8.3). It uses a standard three-tier architecture with a REST API backend, a React SPA frontend, and a PostgreSQL database. It runs inside Docker containers.")

h2("1.1 Container Architecture")
wide_table([
    ["openmes-backend", "PHP 8.3 + Laravel 11", "8000", "REST API + WebSocket (Reverb)"],
    ["openmes-frontend", "React (Vite)", "80 / 443", "SPA served via Nginx"],
    ["openmes-postgres", "PostgreSQL 16", "5432", "Primary data store"],
    ["openmes-redis", "Redis 7", "6379", "Cache + Queue + WebSocket"],
    ["openmes-worker", "PHP (queue:work)", "-", "Background job processing"],
    ["openmes-reverb", "Laravel Reverb", "8080", "Real-time WebSocket server for live updates"],
], headers=["Container", "Technology", "Port", "Purpose"], hdr_bg=NAVY)

h2("1.2 Core Architectural Patterns")
two_col([
    ("Multi-Tenancy", "Soft multi-tenant via tenant_id on all core tables. Each tenant gets isolated data within the same DB. Tenant scoping is automatic via HasTenant trait."),
    ("Soft Deletes", "All domain tables use SoftDeletesWithAudit - cascade soft deletes to children. Nothing is ever hard-deleted."),
    ("Audit Trail", "Every create/update/delete on auditable models is logged to audit_logs with old/new JSON diff, user ID, and timestamp."),
    ("Custom Fields", "Dynamic JSON schema on entities via CustomFieldDefinition + HasCustomFields trait. Admins define fields; values stored in custom_fields JSON column."),
    ("Process Snapshots", "When a Work Order starts, the process template is serialized to JSON (process_snapshot) - making the WO immune to future template edits."),
    ("ISA-95 Alignment", "Site > Area > Line > Workstation hierarchy follows ANSI/ISA-95 model. Process Segments represent reusable operations."),
], header=["Pattern", "How It Works"], hdr_bg=STEEL)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 2 - DATABASE CATALOG
# ══════════════════════════════════════════════════════════════════════════
h1("2. Complete Database Table Catalog")
body("The OpenMES database has 60+ domain tables created by 180 migrations. Below is every table grouped by functional module, with all columns and their types.")

h2("2.1 Orders Domain (5 tables)")

h3("work_orders")
wide_table([
    ["id", "bigint PK", "Auto-increment primary key"],
    ["order_no", "varchar", "JTR/Production order number (e.g. JTR-2026-0001)"],
    ["line_id", "bigint FK -> lines", "Current production line (fab stage) the order is assigned to"],
    ["product_type_id", "bigint FK -> product_types", "PCB product family (e.g. 4-Layer PCB)"],
    ["process_snapshot", "jsonb", "Frozen copy of ProcessTemplate + steps at time of WO creation"],
    ["planned_qty", "decimal(10,2)", "Target quantity (panels)"],
    ["produced_qty", "decimal(10,2)", "Completed quantity so far"],
    ["status", "varchar", "PENDING | ACCEPTED | IN_PROGRESS | BLOCKED | PAUSED | DONE | REJECTED | CANCELLED"],
    ["line_status_id", "bigint FK -> line_statuses", "Optional kanban column within a line"],
    ["priority", "integer", "1 (low) to 5 (urgent)"],
    ["due_date", "timestamp", "Customer-facing deadline"],
    ["end_date", "timestamp", "Actual completion date"],
    ["planned_start_at", "timestamp", "Minute-level schedule start (for Gantt)"],
    ["planned_end_at", "timestamp", "Minute-level schedule end (for Gantt)"],
    ["week_number", "integer", "Production week"],
    ["shift_number", "integer", "Starting shift #"],
    ["end_shift_number", "integer", "Ending shift #"],
    ["month_number", "integer", "Production month"],
    ["production_year", "integer", "Production year"],
    ["description", "text", "Free-text description"],
    ["extra_data", "jsonb", "Legacy extension data"],
    ["custom_fields", "jsonb", "Dynamic custom fields (JTR: part_no, sap_no, layer_count, surface_finish...)"],
    ["completed_at", "timestamp", "When status became DONE"],
    ["tenant_id", "bigint FK -> tenants", "Multi-tenant scope"],
    ["packed_qty", "decimal", "Quantity packed so far"],
    ["deleted_at", "timestamp", "Soft delete"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("KEY RELATIONSHIPS:\n- work_orders.line_id -> lines.id (which fab stage the job is at)\n- work_orders.product_type_id -> product_types.id (PCB type determines which template)\n- work_orders.line_status_id -> line_statuses.id (kanban column within the line)\n- Has many: batches, issues, scrap_entries, additional_costs, material_allocations, pallets, eans\n- custom_fields JSON stores the 22 JTR/PCB-specific fields from CustomFieldDefinition", kind="note")

h3("batches")
wide_table([
    ["id", "bigint PK", ""],
    ["work_order_id", "bigint FK -> work_orders", "Parent work order"],
    ["batch_number", "integer", "Sequential batch # within the WO"],
    ["lot_number", "varchar", "Auto-generated LOT number (from LotSequence)"],
    ["lot_assigned_at", "timestamp", "When LOT was assigned (on_start or on_release)"],
    ["workstation_id", "bigint FK -> workstations", "Machine assigned to this batch"],
    ["target_qty", "decimal(10,2)", "Planned quantity for this batch"],
    ["produced_qty", "decimal(10,2)", "Completed quantity"],
    ["scrap_qty", "decimal(10,2)", "Scrapped quantity"],
    ["status", "varchar", "PENDING | IN_PROGRESS | DONE | CANCELLED"],
    ["started_at", "timestamp", "When batch production started"],
    ["completed_at", "timestamp", "When batch production ended"],
    ["expiry_date", "date", "Product expiry (for perishables)"],
    ["released_at", "timestamp", "When batch was released for sale/production"],
    ["released_by", "bigint FK -> users", "Who released it"],
    ["release_type", "varchar", "for_production | for_sale"],
    ["udi_code", "varchar", "Unique Device Identifier (medical devices)"],
    ["notes", "text", "Free-text notes"],
    ["custom_fields", "jsonb", "Dynamic custom fields"],
    ["deleted_at", "timestamp", "Soft delete"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("BATCH is the execution unit of a Work Order. A single WO can have multiple batches (e.g. split production across shifts). Each batch has its own set of batch_steps that operators tick through. When ALL steps are DONE/SKIPPED, the batch is complete. Batch also supports LOT assignment and release gates for regulated industries.", kind="note")

h3("batch_steps")
wide_table([
    ["id", "bigint PK", ""],
    ["batch_id", "bigint FK -> batches", "Parent batch"],
    ["step_number", "integer", "Sequence order (1, 2, 3...)"],
    ["name", "varchar", "Step name (e.g. 'CNC Drilling')"],
    ["instruction", "text", "Full operator instruction text (POKA YOKE checklist)"],
    ["workstation_id", "bigint FK -> workstations", "Machine for this step"],
    ["status", "varchar", "PENDING | READY | IN_PROGRESS | DONE | SKIPPED"],
    ["is_optional", "boolean", "Can be skipped without blocking"],
    ["variant_group", "varchar", "Group name for variant steps (only one in group executes)"],
    ["skip_reason", "text", "Why this step was skipped"],
    ["started_at", "timestamp", "When operator pressed Start"],
    ["completed_at", "timestamp", "When operator pressed Complete"],
    ["started_by_id", "bigint FK -> users", "Operator who started"],
    ["completed_by_id", "bigint FK -> users", "Operator who completed"],
    ["confirmed_at", "timestamp", "Supervisor confirmation timestamp"],
    ["confirmed_by", "bigint FK -> users", "Supervisor who confirmed"],
    ["duration_minutes", "integer", "Actual duration"],
    ["deleted_at", "timestamp", "Soft delete"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("STEP STATUS FLOW: PENDING -> READY -> IN_PROGRESS -> DONE/SKIPPED\n\n- PENDING: Waiting for previous step to finish.\n- READY: Previous step is done; this step is 'next in line' - operator can start it.\n- IN_PROGRESS: Operator has pressed Start.\n- DONE: Operator has pressed Complete. Timestamp + operator ID recorded.\n- SKIPPED: Optional step or variant step that wasn't needed.\n\nThe system enforces sequential execution: step N cannot start until step N-1 is DONE/SKIPPED. If a blocking Issue exists on the Work Order, no step can start until the issue is resolved.", kind="tip")

h3("csv_imports")
wide_table([
    ["id", "bigint PK", ""],
    ["user_id", "bigint FK -> users", "Who uploaded the CSV"],
    ["filename", "varchar", "Original filename"],
    ["import_strategy", "varchar", "How duplicates are handled (create_only, update_or_create, etc.)"],
    ["mapping_id", "bigint FK -> csv_import_mappings", "Column mapping template used"],
    ["total_rows", "integer", "Total rows in CSV"],
    ["successful_rows", "integer", "Rows imported successfully"],
    ["failed_rows", "integer", "Rows that failed"],
    ["status", "varchar", "pending | processing | completed | failed"],
    ["error_log", "jsonb", "Array of row-level errors"],
    ["started_at", "timestamp", "Processing start"],
    ["completed_at", "timestamp", "Processing end"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h3("csv_import_mappings")
wide_table([
    ["id", "bigint PK", ""],
    ["name", "varchar", "Mapping template name (e.g. 'SAP WO Import')"],
    ["entity_type", "varchar", "Target entity (work_orders, materials, etc.)"],
    ["mapping", "jsonb", "Column name -> field name mapping"],
    ["is_default", "boolean", "Default mapping for this entity type"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("CSV IMPORT FLOW:\n1. Admin goes to Orders > CSV Import\n2. Selects or creates a column mapping template\n3. Uploads CSV file\n4. System validates each row, creates Work Orders\n5. Error log shows which rows failed and why\n\nThis is the primary mechanism for SAP integration today - SAP exports a CSV of production orders, which is uploaded to OpenMES to create Work Orders automatically.", kind="tip")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 3 - MODULE: ORDERS IN DETAIL
# ══════════════════════════════════════════════════════════════════════════
h1("3. MODULE: Orders - Complete Deep Dive")

h2("3.1 Work Order Lifecycle State Machine")
body("Every Work Order follows a strict state machine. The transitions are enforced by the backend.")

wide_table([
    ["PENDING", "->", "ACCEPTED", "Planner accepts order for production", "Manual"],
    ["ACCEPTED", "->", "IN_PROGRESS", "First batch starts", "Auto (on batch start)"],
    ["IN_PROGRESS", "->", "BLOCKED", "Blocking issue raised", "Auto (on issue create)"],
    ["BLOCKED", "->", "IN_PROGRESS", "All blocking issues resolved", "Auto (on issue resolve)"],
    ["IN_PROGRESS", "->", "PAUSED", "Production temporarily paused", "Manual"],
    ["PAUSED", "->", "IN_PROGRESS", "Production resumed", "Manual"],
    ["IN_PROGRESS", "->", "DONE", "produced_qty >= planned_qty", "Auto / Manual"],
    ["ANY", "->", "CANCELLED", "Order cancelled", "Manual"],
    ["ANY", "->", "REJECTED", "Order rejected (QC failure)", "Manual"],
], headers=["From", "", "To", "Trigger", "How"], hdr_bg=NAVY)

h2("3.2 What Happens When You Click 'New Work Order'")
body("In the UI, clicking the + New Work Order button opens a form with these sections:")
bullet("Header Fields: Order No (text), Product Type (dropdown from product_types), Line (dropdown from lines), Priority (1-5), Due Date")
bullet("Quantity: Planned Qty, Unit of Measure (from product type)")
bullet("Scheduling: Planned Start/End timestamps (for Gantt view), Week Number, Shift Number")
bullet("Description: Free text field")
bullet("Custom Fields Panel: ALL active CustomFieldDefinitions for entity_type='work_order' are rendered dynamically:")
bullet("  - Text inputs for pcb_part_number, pcb_revision, sap_order_number, customer_name, board_dimensions", level=1)
bullet("  - Integer inputs for layer_count", level=1)
bullet("  - Number inputs for board_thickness, min_trace_space, min_hole_size", level=1)
bullet("  - Dropdown selects for base_material, copper_weight_outer, surface_finish, solder_mask_color, legend_color, ipc_class", level=1)
bullet("  - Boolean toggles for itar_controlled, ul_marking_required, rosh_compliant", level=1)

h2("3.3 What Happens On Save")
body("When the form is submitted, the WorkOrderController:")
bullet("1. Creates the work_orders row with all header fields")
bullet("2. Stores custom field values in the custom_fields JSON column")
bullet("3. Looks up the active ProcessTemplate for the selected product_type_id")
bullet("4. Calls ProcessTemplate->toSnapshot() to serialize all steps + BOM into JSON")
bullet("5. Stores this snapshot in work_orders.process_snapshot - the WO is now immune to future template edits")
bullet("6. Status is set to PENDING")

h2("3.4 What Happens When Operator Starts Working (Batch Creation)")
body("When the planner clicks Start/Accept on a Work Order:")
bullet("1. A Batch record is created (batch_number = 1, status = PENDING)")
bullet("2. The process_snapshot steps are unpacked into batch_steps rows")
bullet("3. Each step gets its name, instruction, workstation_id, estimated_duration from the snapshot")
bullet("4. Step 1 status is set to READY; all others are PENDING")
bullet("5. If a LotSequence is configured for the product type, a LOT number is auto-generated")
bullet("6. The batch status becomes IN_PROGRESS; the WO status becomes IN_PROGRESS")

h2("3.5 Step Execution by Operator")
body("The operator sees the batch steps listed in order on their tablet/screen:")
bullet("1. Only the READY step has a 'Start' button (enforced sequential execution)")
bullet("2. Pressing Start: status -> IN_PROGRESS, started_at = now(), started_by_id = current user")
bullet("3. The operator follows the instruction text (POKA YOKE checklist, chemistry parameters, etc.)")
bullet("4. Pressing Complete: status -> DONE, completed_at = now(), completed_by_id = current user")
bullet("5. Duration is calculated: completed_at - started_at")
bullet("6. The NEXT step is promoted from PENDING to READY (batch.promoteReadySteps())")
bullet("7. If requires_confirmation is true, a supervisor must also confirm the step")
bullet("8. When ALL steps are DONE/SKIPPED, allStepsComplete() returns true -> batch status = DONE")
bullet("9. produced_qty on the batch and WO are updated")

h2("3.6 Blocking Issues During Execution")
body("At any point during step execution, the operator can raise an Issue (Andon):")
bullet("1. Operator presses 'Raise Issue' on the batch step screen")
bullet("2. Selects an IssueType from dropdown (e.g. SM_BUBBLE_CLOT)")
bullet("3. If the IssueType.is_blocking = true, the entire Work Order status changes to BLOCKED")
bullet("4. No further steps can be started (canStart() checks workOrder.isBlocked())")
bullet("5. Supervisor sees the issue on their dashboard / Issues list")
bullet("6. Supervisor assigns the issue to an engineer, who investigates")
bullet("7. Engineer marks the issue as RESOLVED with resolution_notes")
bullet("8. If no more open blocking issues remain, the WO status reverts to IN_PROGRESS")
bullet("9. Operators can now resume step execution")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 4 - PRODUCTION MODULE
# ══════════════════════════════════════════════════════════════════════════
h1("4. MODULE: Production")

h2("4.1 Product Types")
wide_table([
    ["id", "bigint PK", ""],
    ["code", "varchar UNIQUE", "e.g. PCB-4L, PCB-2L, PCB-HDI"],
    ["name", "varchar", "e.g. '4-Layer PCB'"],
    ["unit_of_measure", "varchar", "e.g. 'panels', 'pcs', 'kg'"],
    ["is_active", "boolean", "Active/inactive toggle"],
    ["custom_fields", "jsonb", "Custom fields on the product type"],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)
body("Each ProductType can have multiple ProcessTemplates (e.g. v1, v2, or standard vs express). It is linked to Lines via the line_product_type pivot table - a line can produce multiple product types, and a product type can be produced on multiple lines.")

h2("4.2 Process Templates")
wide_table([
    ["id", "bigint PK", ""],
    ["product_type_id", "bigint FK -> product_types", "Which product family"],
    ["name", "varchar", "e.g. '4-Layer PCB - Standard Flow'"],
    ["version", "integer", "Template version number"],
    ["ideal_cycle_minutes", "decimal", "Total planned production time in minutes"],
    ["is_active", "boolean", "Only active templates are used for new WOs"],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("4.3 Template Steps")
wide_table([
    ["id", "bigint PK", ""],
    ["process_template_id", "bigint FK -> process_templates", "Parent template"],
    ["process_segment_id", "bigint FK -> process_segments", "Optional ISA-95 segment reference"],
    ["step_number", "integer", "Execution order"],
    ["name", "varchar", "Step name"],
    ["instruction", "text", "Full operator instruction (overrides segment default)"],
    ["estimated_duration_minutes", "integer", "Planned time"],
    ["min_duration_minutes", "integer", "Minimum time (prevents premature completion)"],
    ["requires_confirmation", "boolean", "Needs supervisor sign-off"],
    ["workstation_id", "bigint FK -> workstations", "Machine for this step"],
    ["is_optional", "boolean", "Can be skipped"],
    ["variant_group", "varchar", "Variant group name (only one variant executes)"],
    ["is_default_variant", "boolean", "Default variant in the group"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("TEMPLATE -> STEP -> SEGMENT CHAIN:\nProcessTemplate 'owns' TemplateSteps. Each step may optionally reference a ProcessSegment. If the step has no instruction text, it inherits from the segment's standard_instruction. If it has no estimated_duration, it inherits from the segment's. This allows reusable segment definitions across multiple templates.", kind="note")

h2("4.4 Bill of Materials (BOM)")
wide_table([
    ["id", "bigint PK", ""],
    ["process_template_id", "bigint FK -> process_templates", "Which template"],
    ["template_step_id", "bigint FK -> template_steps", "Which step consumes this material"],
    ["material_id", "bigint FK -> materials", "Which material"],
    ["quantity_per_unit", "decimal(10,4)", "Material qty needed per 1 unit of production"],
    ["scrap_percentage", "decimal(5,2)", "Expected scrap % (added to required qty)"],
    ["consumed_at", "varchar", "When in the process this material is consumed"],
    ["sort_order", "integer", "Display order"],
    ["extra_data", "jsonb", ""],
    ["notes", "text", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)
body("The BOM links Materials to Process Templates at the step level. When a batch starts, the system calculates required quantities: (quantity_per_unit * production_qty) * (1 + scrap_percentage/100). Materials can be auto-allocated from stock, with lot picking (FIFO/FEFO) when lot tracking is enabled.")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 5 - MATERIALS
# ══════════════════════════════════════════════════════════════════════════
h1("5. MODULE: Materials")

h2("5.1 Materials Master")
wide_table([
    ["id", "bigint PK", ""],
    ["code", "varchar UNIQUE", "Material code (e.g. CCL-FR4-1OZ-35)"],
    ["name", "varchar", "Material name"],
    ["description", "text", ""],
    ["material_type_id", "bigint FK -> material_types", "Category: CCL / Pre-preg / Chemical / Consumable / Packaging"],
    ["unit_of_measure", "varchar", "sheet / roll / kg / litre / pcs"],
    ["tracking_type", "varchar", "lot | serial | none"],
    ["default_scrap_percentage", "decimal", "Default scrap % for BOM calculations"],
    ["stock_quantity", "decimal(10,3)", "Current physical stock on hand"],
    ["reserved_quantity", "decimal(10,3)", "Qty reserved by active material allocations"],
    ["min_stock_level", "decimal(10,3)", "Reorder point - alerts when stock drops below"],
    ["external_code", "varchar", "SAP material number"],
    ["external_system", "varchar", "Source ERP system name"],
    ["supplier_name", "varchar", "Default supplier"],
    ["supplier_code", "varchar", "Supplier's part number"],
    ["unit_price", "decimal(10,4)", "Standard cost per unit"],
    ["price_currency", "varchar", "INR / USD / EUR"],
    ["ean", "varchar", "Barcode / EAN number"],
    ["last_stock_sync_at", "timestamp", "Last sync with external system"],
    ["is_active", "boolean", ""],
    ["custom_fields", "jsonb", "Dynamic custom fields"],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("available_quantity = stock_quantity - reserved_quantity\n\nThe reserved_quantity is automatically managed by the MaterialAllocation system. When a batch starts and materials are allocated, reserved_quantity increases. When the batch completes and materials are consumed, stock_quantity decreases and reserved_quantity decreases.", kind="note")

h2("5.2 Material Lots (ISA-95)")
wide_table([
    ["id", "bigint PK", ""],
    ["lot_number", "varchar UNIQUE", "Auto-generated or manually assigned lot number"],
    ["material_id", "bigint FK -> materials", "Which material"],
    ["source_id", "bigint FK -> material_sources", "Which supplier/source"],
    ["quantity_received", "decimal(10,4)", "Original received quantity"],
    ["quantity_available", "decimal(10,4)", "Remaining quantity after consumption"],
    ["unit_of_measure", "varchar", ""],
    ["received_at", "timestamp", "When received at factory"],
    ["manufacturing_date", "date", "Supplier manufacturing date"],
    ["expiry_date", "date", "Material expiry (for FEFO picking)"],
    ["status", "varchar", "received | quarantine | released | consumed | expired | rejected"],
    ["supplier_lot_no", "varchar", "Supplier's lot number"],
    ["supplier_reference", "varchar", "Supplier PO / delivery note ref"],
    ["source_container_no", "varchar", "Container / drum / pallet number"],
    ["inspection_id", "bigint FK -> inspections", "Inbound QC inspection that cleared this lot"],
    ["source_batch_id", "bigint FK -> batches", "Batch that PRODUCED this lot (for semi-finished materials)"],
    ["created_by_id", "bigint FK -> users", "Who received this lot"],
    ["extra_data", "jsonb", ""],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("LOT STATUS STATE MACHINE:\nreceived -> quarantine (pending inspection)\nquarantine -> released (inspection passed)\nquarantine -> rejected (inspection failed)\nreleased -> consumed (quantity depleted to 0 during production)\nreleased -> expired (expiry_date passed)\n\nKey link: source_batch_id connects output lots to the batch that produced them. This enables full forward/backward traceability: 'Which batches used this lot?' (via batch_step_lot_consumption) and 'What lots did this batch produce?' (via source_batch_id).", kind="tip")

h2("5.3 Material Sublots")
body("A sublot is a physical subdivision of a lot (e.g. splitting a 100kg drum into 10kg containers). Each sublot tracks its own quantity_available independently.")

h2("5.4 Batch Step Lot Consumption (Genealogy Table)")
wide_table([
    ["id", "bigint PK", ""],
    ["batch_step_id", "bigint FK -> batch_steps", "Which step consumed this lot"],
    ["material_lot_id", "bigint FK -> material_lots", "Which lot was consumed"],
    ["sublot_id", "bigint FK -> material_sublots", "Optional: which sublot specifically"],
    ["quantity_consumed", "decimal(10,4)", "How much was consumed in this event"],
    ["consumed_at", "timestamp", "When consumed"],
    ["recorded_by_id", "bigint FK -> users", "Who recorded the consumption"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("THIS IS THE TRACEABILITY BACKBONE.\nEvery row in this table says: 'At step X of batch Y, operator Z consumed Q units from lot L at time T.'\n\nForward trace: Given a raw material lot -> find all batch_step_lot_consumption rows -> get all batches/WOs that used it.\nBackward trace: Given a finished product WO -> get all its batches -> get all batch_steps -> get all lot consumptions -> full ingredient list.\n\nThis enables full FDA 21 CFR Part 11 / IPC-1782 traceability for PCBs.", kind="crit")

h2("5.5 Material Allocations")
wide_table([
    ["id", "bigint PK", ""],
    ["batch_id", "bigint FK -> batches", ""],
    ["batch_step_id", "bigint FK -> batch_steps", "Step-level allocation"],
    ["material_id", "bigint FK -> materials", ""],
    ["work_order_id", "bigint FK -> work_orders", ""],
    ["allocated_qty", "decimal", "Reserved from stock"],
    ["expected_qty", "decimal", "BOM-calculated expected consumption"],
    ["returned_qty", "decimal", "Unused material returned to stock"],
    ["consumed_qty", "decimal", "Actually consumed"],
    ["adjustment_qty", "decimal", "Manual adjustments"],
    ["scrap_qty", "decimal", "Material scrapped during production"],
    ["status", "varchar", "allocated | consumed | returned"],
    ["unit_price_snapshot", "decimal", "Price at time of allocation"],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("5.6 Stock Movements (Ledger)")
wide_table([
    ["id", "bigint PK", ""],
    ["material_id", "bigint FK -> materials", ""],
    ["movement_type", "varchar", "allocation | consume | return | receipt | adjustment | scrap | transfer"],
    ["quantity", "decimal", "Movement quantity (signed)"],
    ["balance_after", "decimal", "Stock balance after this movement"],
    ["source_type", "varchar", "batch | batch_step | inspection | manual_adjust | receipt"],
    ["source_id", "bigint", "FK to the source entity"],
    ["reason", "text", "Why this movement happened"],
    ["performed_by", "bigint FK -> users", "Who made the movement"],
    ["performed_at", "timestamp", "When"],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

body("StockMovement is an immutable ledger. Every change to a material's stock_quantity creates a row here. This provides a complete audit trail of every unit of every material that ever entered or left the factory.")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 6 - TRACEABILITY
# ══════════════════════════════════════════════════════════════════════════
h1("6. MODULE: Traceability")

h2("6.1 LOT Sequences (Auto-numbering)")
wide_table([
    ["id", "bigint PK", ""],
    ["name", "varchar", "Sequence name (e.g. 'PCB Lot Numbers')"],
    ["product_type_id", "bigint FK -> product_types", "Scoped to a product type"],
    ["prefix", "varchar", "Lot number prefix (e.g. 'LOT')"],
    ["suffix", "varchar", "Optional suffix"],
    ["pattern", "varchar", "Token-based template: e.g. 'LOT-[date]-[seq]-[product]'"],
    ["next_number", "integer", "Next sequence number to issue"],
    ["pad_size", "integer", "Zero-padding width (e.g. 5 -> 00001)"],
    ["year_prefix", "boolean", "Include year in lot number"],
    ["reset_period", "varchar", "none | yearly | monthly | daily | hourly"],
    ["last_reset_key", "varchar", "Tracks when counter was last reset"],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("LOT GENERATION: Atomic (SELECT FOR UPDATE to prevent race conditions). Supports:\n- Legacy mode: prefix-[year]-number[-suffix] e.g. LOT-2026-00042\n- Pattern mode: tokens [seq], [date], [time], [year], [month], [day], [hour], [product] e.g. ASC-20260618-0001-PCB4L\n\nReset periods: Counter resets to 1 at period boundaries. 'daily' = new sequence each day.", kind="note")

h2("6.2 Serial Units")
wide_table([
    ["id", "bigint PK", ""],
    ["serial_no", "varchar UNIQUE", "Unique serial number"],
    ["work_order_id", "bigint FK -> work_orders", "Which WO produced this"],
    ["batch_id", "bigint FK -> batches", "Which batch"],
    ["material_id", "bigint FK -> materials", "Output material"],
    ["status", "varchar", "in_production | completed | scrapped | shipped"],
    ["produced_at", "timestamp", ""],
    ["extra_data", "jsonb", ""],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("6.3 Unit Step History")
body("Every serial unit's journey through workstations is logged. Each row records: which workstation it passed through, who the operator was, when it was processed, and any parameter data captured. This provides a complete digital birth certificate for each unit.")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 7 - PROCESS SEGMENTS
# ══════════════════════════════════════════════════════════════════════════
h1("7. MODULE: Process Segments (ISA-95)")
body("Process Segments are reusable operation definitions independent of any specific product. They represent the canonical 'what' of an operation. Template Steps can reference a Segment to inherit defaults.")

wide_table([
    ["id", "bigint PK", ""],
    ["code", "varchar UNIQUE", "e.g. SEG-CNC-DRILL, SEG-SM-COAT"],
    ["name", "varchar", "e.g. 'CNC Drilling Operation'"],
    ["description", "text", ""],
    ["segment_type", "varchar", "production | inspection | maintenance | setup | cleaning | transport | other"],
    ["workstation_type_id", "bigint FK -> workstation_types", "Type of machine needed"],
    ["estimated_duration_minutes", "integer", "Default duration"],
    ["required_operators", "integer", "How many operators needed"],
    ["standard_instruction", "text", "Default instruction (inherited by template steps)"],
    ["required_skill_ids", "jsonb", "Array of Skill IDs required"],
    ["parameters", "jsonb", "Process parameters (temperature ranges, pressure, etc.)"],
    ["is_active", "boolean", ""],
    ["created_by_id", "bigint FK -> users", ""],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("SEGMENT TYPES (ISA-95 aligned):\n- production: Actual manufacturing operation (drilling, plating, etc.)\n- inspection: Quality check (AOI, dimensional, visual)\n- maintenance: Preventive/corrective maintenance\n- setup: Machine changeover / tooling setup\n- cleaning: Post-process or between-batch cleaning\n- transport: Material movement between stations\n- other: Anything else", kind="note")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 8 - PRODUCTION LINES
# ══════════════════════════════════════════════════════════════════════════
h1("8. MODULE: Production Lines")

h2("8.1 Lines")
wide_table([
    ["id", "bigint PK", ""],
    ["code", "varchar UNIQUE", "e.g. CNC-DRL, IL-PHOTO, PISM"],
    ["name", "varchar", "e.g. 'CNC Drilling'"],
    ["description", "text", ""],
    ["area_id", "bigint FK -> areas", "ISA-95 area (e.g. 'PCB Fabrication')"],
    ["division_id", "bigint FK -> divisions", "Business division"],
    ["is_active", "boolean", ""],
    ["view_template_id", "bigint FK -> view_templates", "Operator view layout"],
    ["default_operator_view", "varchar", "Default tab for operator (kanban/list/timeline)"],
    ["custom_fields", "jsonb", ""],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

body("Lines connect to: workstations (machines inside the line), work_orders (jobs assigned to this line), users (operators assigned via line_user pivot), line_statuses (kanban columns), shifts (shifts per line), product_types (which products this line can produce via line_product_type pivot).")

h2("8.2 Workstations")
wide_table([
    ["id", "bigint PK", ""],
    ["line_id", "bigint FK -> lines", "Parent line"],
    ["workstation_type_id", "bigint FK -> workstation_types", "Machine category"],
    ["code", "varchar", "e.g. DRL-CNC-1"],
    ["name", "varchar", "e.g. 'CNC Drill Machine #1'"],
    ["is_active", "boolean", ""],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("8.3 Workstation States (Machine Status)")
wide_table([
    ["id", "bigint PK", ""],
    ["workstation_id", "bigint FK -> workstations", "Which machine"],
    ["state", "varchar", "RUNNING | IDLE | STOPPED | FAULT | SETUP"],
    ["started_at", "timestamp", "State start time"],
    ["ended_at", "timestamp", "State end time (null = current state)"],
    ["duration_seconds", "integer", "Duration of this state period"],
    ["source", "varchar", "manual | mqtt | opcua | modbus (how the state was set)"],
    ["metadata", "jsonb", "Extra data from the signal"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("Workstation States are the bridge between MACHINE SIGNALS and MES DATA. When an MQTT signal changes a machine state (e.g. from RUNNING to FAULT), a new WorkstationState row is created. The ended_at of the previous state is filled in. The OEE calculator uses these records to compute Availability (STOPPED and FAULT = loss states).", kind="tip")

h2("8.4 Line Statuses (Kanban Columns)")
body("Each Line can define custom kanban statuses (e.g. 'Waiting Materials', 'In Setup', 'Running', 'Blocked', 'QC Hold'). Work Orders are assigned to a LineStatus within their Line for visual kanban board tracking.")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 9 - ISSUES
# ══════════════════════════════════════════════════════════════════════════
h1("9. MODULE: Issues / Andon")

h2("9.1 Issue Types (Defect Code Master)")
wide_table([
    ["id", "bigint PK", ""],
    ["code", "varchar UNIQUE", "e.g. DRILL_BREAKAGE, SM_BUBBLE_CLOT"],
    ["name", "varchar", "Human-readable name"],
    ["severity", "varchar", "CRITICAL | HIGH | MEDIUM | LOW"],
    ["is_blocking", "boolean", "TRUE = stops the entire line/WO until resolved"],
    ["color", "varchar", "Display color for the Andon board"],
    ["is_active", "boolean", ""],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("9.2 Issues (Raised Defects / Andons)")
wide_table([
    ["id", "bigint PK", ""],
    ["work_order_id", "bigint FK -> work_orders", "Which job was affected"],
    ["batch_step_id", "bigint FK -> batch_steps", "Which specific step (optional)"],
    ["material_id", "bigint FK -> materials", "Material causing issue (inbound QC)"],
    ["source", "varchar", "inbound_inspection | in_process | customer_complaint"],
    ["issue_type_id", "bigint FK -> issue_types", "Defect classification code"],
    ["title", "varchar", "Short title"],
    ["description", "text", "Detailed description"],
    ["status", "varchar", "OPEN | ACKNOWLEDGED | RESOLVED | CLOSED"],
    ["reported_by_id", "bigint FK -> users", "Operator who found the defect"],
    ["assigned_to_id", "bigint FK -> users", "Engineer assigned to investigate"],
    ["reported_at", "timestamp", "When found"],
    ["acknowledged_at", "timestamp", "When supervisor acknowledged"],
    ["resolved_at", "timestamp", "When engineer resolved"],
    ["closed_at", "timestamp", "Final closure"],
    ["resolution_notes", "text", "What was done to fix it"],
    ["custom_fields", "jsonb", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("BLOCKING LOGIC:\nIf issue_type.is_blocking = TRUE and issue.status is OPEN or ACKNOWLEDGED:\n-> WorkOrder.isBlocked() returns TRUE\n-> BatchStep.canStart() returns FALSE\n-> No operator can start any step on this Work Order\n-> Line shows as BLOCKED (red) on supervisor dashboard\n-> Only resolving ALL open blocking issues unblocks the WO\n\nThe Issue can be linked to: a specific Work Order (shop floor defect), a specific Batch Step (step-level defect), or a Material (inbound QC defect).", kind="crit")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 10 - QUALITY
# ══════════════════════════════════════════════════════════════════════════
h1("10. MODULE: Quality")

h2("10.1 Inspection Plans")
body("Versioned inspection criteria for inbound material QC. Each plan defines check criteria (dimensions, visual, chemical tests) as a JSON array. Plans support versioning: draft -> published, with version groups.")
wide_table([
    ["id", "bigint PK", ""],
    ["name", "varchar", "e.g. 'FR-4 CCL Inbound Inspection'"],
    ["material_id", "bigint FK -> materials", "Specific material OR null for generic"],
    ["material_type_id", "bigint FK -> material_types", "Match by type if no specific material"],
    ["criteria", "jsonb", "Array of check definitions (name, type, min, max, unit, etc.)"],
    ["version", "integer", "Version number"],
    ["published_at", "timestamp", "When published (null = draft)"],
    ["root_id", "bigint FK -> inspection_plans", "Version group root"],
    ["is_active", "boolean", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("10.2 Inspections")
wide_table([
    ["id", "bigint PK", ""],
    ["inspection_plan_id", "bigint FK", "Which plan was used"],
    ["plan_version", "integer", "Snapshot of version at time of inspection"],
    ["material_id", "bigint FK -> materials", "What was inspected"],
    ["lot_number", "varchar", "Lot being inspected"],
    ["quantity_received", "decimal", "Quantity of the lot"],
    ["inspector_id", "bigint FK -> users", "QC inspector"],
    ["status", "varchar", "pending | pass | fail | conditional_pass"],
    ["disposition", "varchar", "pending | accept | accept_with_deviation | rework | scrap | return_to_supplier | quarantine | reject"],
    ["disposition_notes", "text", ""],
    ["issue_id", "bigint FK -> issues", "Auto-created issue if failed"],
    ["notes", "text", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("INSPECTION -> LOT LINK:\nWhen an inspection passes (disposition = accept), the MaterialLot.status moves from 'quarantine' to 'released'. The lot is now available for production picking.\nWhen an inspection fails (disposition = reject), the lot status moves to 'rejected' and an Issue is auto-created.", kind="note")

h2("10.3 Scrap Entries & Reasons")
body("Scrap is tracked separately from issues. Each ScrapEntry records: which WO, which scrap_reason (a code table), quantity scrapped, which shift, which step, who reported. The WO's qualityPct() = (produced - scrap) / produced * 100.")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 11 - MACHINE CONNECTIVITY
# ══════════════════════════════════════════════════════════════════════════
h1("11. MODULE: Machine Connectivity (IoT / Automation)")
body("This is the module that connects OpenMES to physical machines on the shop floor. It supports MQTT, OPC-UA, and Modbus protocols for bidirectional communication.")

h2("11.1 Architecture: Signal to Action Pipeline")
body("The machine connectivity pipeline has 5 layers:")
bullet("Layer 1 - MachineConnection: The network connection to the machine controller (broker/server)")
bullet("Layer 2 - Protocol Config: MqttConnection / OpcuaConnection / ModbusConnection - protocol-specific settings")
bullet("Layer 3 - MachineTopic / MachineTag: The data points being subscribed to (topics for MQTT, tags for OPC-UA/Modbus)")
bullet("Layer 4 - TopicMapping: Rules that map incoming messages to MES actions")
bullet("Layer 5 - MES Action: The actual side-effect (update batch step, create issue, update WO qty, etc.)")

h2("11.2 Machine Connections")
wide_table([
    ["id", "bigint PK", ""],
    ["name", "varchar", "e.g. 'CNC Drill Controller'"],
    ["description", "text", ""],
    ["protocol", "varchar", "mqtt | opcua | modbus | rest"],
    ["is_active", "boolean", "Connection enabled/disabled"],
    ["status", "varchar", "disconnected | connected | connecting | error"],
    ["status_message", "text", "Error message if status = error"],
    ["last_connected_at", "timestamp", "Last successful connection"],
    ["messages_received", "integer", "Total messages received (counter)"],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("11.3 MQTT Connection Settings")
wide_table([
    ["machine_connection_id", "bigint FK", "Parent connection"],
    ["broker_host", "varchar", "MQTT broker hostname/IP"],
    ["broker_port", "integer", "Default: 1883 (TLS: 8883)"],
    ["client_id", "varchar", "MQTT client identifier"],
    ["username", "varchar", "Auth username"],
    ["password_encrypted", "text", "Encrypted password"],
    ["use_tls", "boolean", "Enable TLS"],
    ["ca_cert", "text", "CA certificate for TLS"],
    ["keep_alive_seconds", "integer", "Heartbeat interval"],
    ["qos_default", "integer", "0 | 1 | 2"],
    ["clean_session", "boolean", ""],
    ["connect_timeout", "integer", "Connection timeout in seconds"],
    ["reconnect_delay_seconds", "integer", "Auto-reconnect delay"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("11.4 Machine Tags (OPC-UA / Modbus)")
wide_table([
    ["id", "bigint PK", ""],
    ["machine_connection_id", "bigint FK", "Parent connection"],
    ["workstation_id", "bigint FK -> workstations", "Which machine this tag is from"],
    ["name", "varchar", "Tag name (e.g. 'spindle_speed')"],
    ["address", "varchar", "OPC-UA node ID or Modbus register address"],
    ["signal_type", "varchar", "state | good_count | reject_count | cycle_complete | telemetry | alarm"],
    ["data_type", "varchar", "boolean | int16 | int32 | float | string"],
    ["register_type", "varchar", "Modbus: holding | input | coil | discrete"],
    ["transform", "jsonb", "Scale/offset for analog or value_map for discrete signals"],
    ["unit", "varchar", "Engineering unit (rpm, degC, bar, etc.)"],
    ["is_active", "boolean", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("SIGNAL TYPES:\n- state: Machine state changes (RUNNING/IDLE/STOPPED/FAULT/SETUP) - drives WorkstationState and OEE Availability\n- good_count: Increment produced_qty on the current batch\n- reject_count: Increment scrap_qty on the current batch\n- cycle_complete: Marks a cycle complete (used for Performance OEE)\n- telemetry: Temperature, pressure, speed - logged to machine_events for SPC\n- alarm: Machine alarm - can auto-create an Issue (Andon)", kind="tip")

h2("11.5 Topic Mappings (MQTT Message -> MES Action)")
wide_table([
    ["id", "bigint PK", ""],
    ["machine_topic_id", "bigint FK -> machine_topics", "Which topic triggers this"],
    ["description", "varchar", "What this mapping does"],
    ["field_path", "varchar", "JSON path in the message payload (e.g. 'data.count')"],
    ["action_type", "varchar", "The MES action to perform"],
    ["action_params", "jsonb", "Parameters for the action"],
    ["condition_expr", "varchar", "Only fire if this condition is true"],
    ["priority", "integer", "Execution order"],
    ["is_active", "boolean", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("AVAILABLE ACTION TYPES:\n- update_batch_step: Start/complete a batch step automatically when machine signals 'cycle complete'\n- update_work_order_qty: Increment produced_qty from a machine counter\n- create_issue: Auto-create an Andon issue when machine reports an alarm\n- update_line_status: Change the line's kanban status based on machine state\n- set_work_order_status: Transition WO status (e.g. auto-complete)\n- log_event: Write to event_logs for SPC/historical analysis\n- webhook_forward: Forward the message to an external URL (SAP, SCADA, etc.)\n\nTHIS IS HOW AUTOMATION WORKS: A CNC drill machine publishes 'cycle_complete' to MQTT. The mapping fires 'update_batch_step' with action_params = {step_name: 'CNC Drilling', action: 'complete'}. The MES automatically completes the CNC Drilling step without operator intervention.", kind="crit")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 12 - OEE
# ══════════════════════════════════════════════════════════════════════════
h1("12. MODULE: Analytics & OEE")

h2("12.1 OEE Records")
wide_table([
    ["id", "bigint PK", ""],
    ["line_id", "bigint FK -> lines", ""],
    ["workstation_id", "bigint FK -> workstations", ""],
    ["shift_id", "bigint FK -> shifts", ""],
    ["record_date", "date", ""],
    ["planned_minutes", "integer", "Total shift duration"],
    ["operating_minutes", "integer", "Actual running time"],
    ["downtime_minutes", "integer", "STOPPED + FAULT time"],
    ["ideal_cycle_minutes", "decimal", "Theoretical cycle time per unit"],
    ["total_produced", "decimal", "Total output"],
    ["good_produced", "decimal", "Output minus scrap"],
    ["scrap_qty", "decimal", "Scrapped units"],
    ["availability_pct", "decimal", "operating / planned * 100"],
    ["performance_pct", "decimal", "(ideal_cycle * total_produced) / operating * 100"],
    ["quality_pct", "decimal", "good / total * 100"],
    ["oee_pct", "decimal", "availability * performance * quality / 10000"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("12.2 Production Downtimes")
wide_table([
    ["id", "bigint PK", ""],
    ["line_id", "bigint FK -> lines", ""],
    ["workstation_id", "bigint FK -> workstations", ""],
    ["downtime_reason_id", "bigint FK -> downtime_reasons", ""],
    ["shift_id", "bigint FK -> shifts", ""],
    ["started_at", "timestamp", ""],
    ["ended_at", "timestamp", "null = still down"],
    ["duration_minutes", "integer", ""],
    ["notes", "text", ""],
    ["reported_by", "bigint FK -> users", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

body("Downtime reasons have a 'kind' field: planned (scheduled maintenance), unplanned (breakdowns), or changeover. Only unplanned downtimes reduce OEE Availability.")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 13 - PERSONNEL
# ══════════════════════════════════════════════════════════════════════════
h1("13. MODULE: Personnel & Scheduling")

h2("13.1 Workers")
body("Workers are the physical people on the shop floor. They link to Users (login accounts) but are separate - a Worker may not have a login. Workers have: employee_code, skills (via worker_skills pivot with certification tracking), workstation assignments, wage groups, personnel classes.")

h2("13.2 Crews")
body("A Crew is a group of workers assigned together (e.g. 'Drilling Team A'). Crews have crew_break_windows defining when break periods occur to exclude from production time calculations.")

h2("13.3 Skills & Personnel Classes")
body("Skills are competency records (e.g. 'CNC Programming', 'AOI Operation', 'Lamination'). Workers are assigned skills with certification details (cert number, expiry date, level). Personnel Classes group workers by capability profile.")

h2("13.4 Shifts")
body("Shifts are time windows per Line. Each shift has: code, name, start_time, end_time, days_of_week (JSON array), line_id (scoped to a specific line), sort_order. The system can identify which shift is 'current' via Shift::current(lineId).")

h2("13.5 Shift Handovers")
body("When a shift ends, a ShiftHandover record captures: who handed over, who received, notes on pending work, open issues, machine states. This ensures continuity between shifts.")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 14 - PACKAGING
# ══════════════════════════════════════════════════════════════════════════
h1("14. MODULE: Packaging & Pallets")

h2("14.1 Pallets")
wide_table([
    ["id", "bigint PK", ""],
    ["pallet_no", "varchar", "Auto-generated PAL-000001"],
    ["work_order_id", "bigint FK -> work_orders", ""],
    ["qty", "integer", "Units on this pallet"],
    ["status", "enum", "open | sealed | shipped"],
    ["location", "varchar", "Warehouse location"],
    ["erp_reference", "varchar", "SAP delivery/GI number"],
    ["shipped_at", "timestamp", "When physically shipped"],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("14.2 Packaging Scan Logs")
body("Every barcode scan during packing is logged: which EAN was scanned, which pallet it was added to, who scanned it, and when. This provides complete carton-level traceability.")

h2("14.3 Work Order EANs")
body("work_order_eans stores barcode data associated with each WO for packaging verification.")

h2("14.4 Label Templates")
body("LabelTemplates define ZPL/EPL printer commands for generating lot labels, pallet labels, and CoC labels. Templates use Blade-style variables that are populated from WO and batch data.")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 15 - CUSTOM FIELDS
# ══════════════════════════════════════════════════════════════════════════
h1("15. MODULE: Custom Fields (Dynamic Schema)")
body("Custom fields extend any entity with user-defined data fields without database migrations. This is how the 22 JTR/PCB-specific fields are added to Work Orders.")

wide_table([
    ["id", "bigint PK", ""],
    ["entity_type", "varchar", "work_order | batch | material | line | issue | shift"],
    ["key", "varchar", "Field key (e.g. pcb_part_number)"],
    ["label", "varchar", "Human label (e.g. 'PCB Part Number')"],
    ["type", "enum", "text | textarea | integer | number | boolean | select | multi_select | date"],
    ["config", "jsonb", "Type-specific config (e.g. {options: ['ENIG','OSP','HASL']} for selects)"],
    ["required", "boolean", "Validation: field must be filled"],
    ["position", "integer", "Display order in the form"],
    ["is_active", "boolean", ""],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

callout("HOW IT WORKS:\n1. Admin creates CustomFieldDefinition rows (key='surface_finish', type='select', config={options:['ENIG','OSP','HASL','Imm.Tin']})\n2. Frontend queries definitions for entity_type='work_order' and renders form inputs\n3. User fills in values -> stored as JSON in work_orders.custom_fields: {'surface_finish': 'ENIG', 'layer_count': 4, ...}\n4. HasCustomFields trait provides getCustomField('key') and setCustomField('key', value) accessors\n5. Values are searchable, filterable, and appear in reports", kind="note")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 16 - SETTINGS
# ══════════════════════════════════════════════════════════════════════════
h1("16. MODULE: Settings & Admin")

h2("16.1 ISA-95 Hierarchy: Site > Area > Line")
two_col([
    ("Sites", "Physical factory locations. Fields: code, name, address, timezone."),
    ("Areas", "Production areas within a site (e.g. 'PCB Fabrication'). Belongs to a Site."),
    ("Lines", "Production lines within an area. 15 PCB fab stages."),
    ("Workstations", "Machines within a line. 38 PCB machines seeded."),
], header=["Entity", "Description"], hdr_bg=STEEL)

h2("16.2 Multi-Tenancy")
body("Tenants table stores tenant_id, code, name, expires_at. All core tables have a tenant_id FK. The HasTenant trait auto-applies a global scope filtering by the authenticated user's tenant. This enables white-label SaaS deployment.")

h2("16.3 Users & Roles (RBAC)")
body("Roles use Spatie Laravel Permission (roles + permissions stored in roles, permissions, model_has_roles, model_has_permissions tables).")
two_col([
    ("Admin", "Full system access. Can configure everything."),
    ("Supervisor", "Sees all lines. Creates/edits WOs. Resolves issues. Views reports."),
    ("Operator", "Sees only assigned lines. Starts/completes steps. Raises issues. Cannot edit WOs."),
    ("Viewer", "Read-only access to dashboard and reports."),
], header=["Role", "Permissions"], hdr_bg=STEEL)

h2("16.4 Audit Logs")
body("audit_logs table captures every create/update/delete with: user_id, action (created/updated/deleted), auditable_type, auditable_id, old_values (JSON), new_values (JSON), ip_address, user_agent, timestamp. The Auditable trait auto-logs all changes on tagged models.")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 17 - INTEGRATIONS
# ══════════════════════════════════════════════════════════════════════════
h1("17. MODULE: Integrations (SAP / ERP)")

h2("17.1 Integration Configs")
wide_table([
    ["id", "bigint PK", ""],
    ["system_type", "varchar", "sap | oracle | custom"],
    ["system_name", "varchar", "e.g. 'SAP ECC 6.0'"],
    ["api_config", "text (encrypted)", "Connection credentials, API URL, auth tokens"],
    ["is_active", "boolean", ""],
    ["tenant_id", "bigint FK", ""],
], headers=["Column", "Type", "Description"], hdr_bg=NAVY)

h2("17.2 Material Sources")
body("MaterialSource links a Material to an IntegrationConfig, defining how and where the material data is synced from. Fields: material_id, integration_config_id, external_code (SAP material number), last_sync_at, sync_status.")

h2("17.3 SAP Integration Path")
body("The current and planned SAP integration works on 3 channels:")

two_col([
    ("CSV Import (LIVE NOW)", "SAP exports production orders as CSV -> uploaded to OpenMES via Orders > CSV Import -> Work Orders auto-created with mapped fields. Can be scheduled as a cron job."),
    ("REST API (AVAILABLE)", "OpenMES exposes a full REST API (59 controllers). SAP can call POST /api/v1/work-orders to create orders, GET to read status, PATCH to update. API token auth."),
    ("Webhook Forward (AVAILABLE)", "TopicMapping action_type = 'webhook_forward' can POST MES events (WO complete, issue created, scrap reported) to an external SAP endpoint for real-time sync."),
    ("Material Sync (PLANNED)", "IntegrationConfig + MaterialSource tables support bidirectional material master sync. External_code field on Materials maps to SAP material number."),
], header=["Channel", "How It Works"], hdr_bg=STEEL)

callout("PRACTICAL SAP FLOW TODAY:\n1. SAP exports WOs as CSV (T-code: COHV / ME2M)\n2. File placed on shared folder or emailed\n3. OpenMES admin uploads via CSV Import\n4. Work Orders created with SAP order no. in custom_fields.sap_order_number\n5. Production happens in MES (operators tick steps, raise Andons)\n6. When WO is DONE, admin exports completion CSV from MES\n7. SAP imports confirmation (T-code: CO11N equivalent)\n\nFUTURE: Direct RFC/IDoc/API integration between SAP and OpenMES for real-time sync.", kind="note")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 18 - MASTER ER
# ══════════════════════════════════════════════════════════════════════════
h1("18. Master Entity Relationship Map")
body("Below is the complete relationship map showing how all 60+ tables connect. Tables are grouped by module. Arrows show FK direction (child -> parent).")

h2("18.1 Orders Cluster")
two_col([
    ("work_orders -> lines", "Assigned line (current fab stage)"),
    ("work_orders -> product_types", "Product family"),
    ("work_orders -> line_statuses", "Kanban column within line"),
    ("batches -> work_orders", "Execution unit of a WO"),
    ("batches -> workstations", "Machine assigned"),
    ("batch_steps -> batches", "Ordered step checklist"),
    ("batch_steps -> workstations", "Machine for each step"),
    ("batch_steps -> users (started_by)", "Who started"),
    ("batch_steps -> users (completed_by)", "Who completed"),
    ("issues -> work_orders", "Defect on a job"),
    ("issues -> batch_steps", "Defect at a specific step"),
    ("issues -> issue_types", "Defect classification"),
    ("issues -> materials", "Material causing issue (inbound QC)"),
    ("scrap_entries -> work_orders", "Scrap reported"),
    ("scrap_entries -> scrap_reasons", "Scrap classification"),
    ("additional_costs -> work_orders", "Extra costs booked"),
    ("pallets -> work_orders", "Packaging units"),
], header=["Relationship", "Meaning"], hdr_bg=STEEL)

h2("18.2 Production Cluster")
two_col([
    ("process_templates -> product_types", "Template for a product family"),
    ("template_steps -> process_templates", "Steps in a template"),
    ("template_steps -> process_segments", "ISA-95 segment reference"),
    ("template_steps -> workstations", "Default machine"),
    ("bom_items -> process_templates", "BOM at template level"),
    ("bom_items -> template_steps", "BOM at step level"),
    ("bom_items -> materials", "Which material"),
    ("line_product_type -> lines, product_types", "Pivot: which lines produce which products"),
], header=["Relationship", "Meaning"], hdr_bg=STEEL)

h2("18.3 Materials Cluster")
two_col([
    ("materials -> material_types", "Category classification"),
    ("material_lots -> materials", "Physical lot of a material"),
    ("material_lots -> material_sources", "Where lot came from"),
    ("material_lots -> inspections", "Inbound QC that cleared it"),
    ("material_lots -> batches (source_batch)", "Batch that PRODUCED it (semi-finished)"),
    ("material_sublots -> material_lots", "Physical subdivision"),
    ("batch_step_lot_consumption -> batch_steps, material_lots", "GENEALOGY: which lots consumed at which step"),
    ("material_allocations -> batches, materials, work_orders", "Reserved stock"),
    ("allocation_lot_picks -> material_allocations, material_lots", "Which specific lots were picked"),
    ("stock_movements -> materials", "Immutable stock ledger"),
], header=["Relationship", "Meaning"], hdr_bg=STEEL)

h2("18.4 Machine Connectivity Cluster")
two_col([
    ("mqtt_connections -> machine_connections", "MQTT config"),
    ("opcua_connections -> machine_connections", "OPC-UA config"),
    ("modbus_connections -> machine_connections", "Modbus config"),
    ("machine_topics -> machine_connections", "MQTT subscription topics"),
    ("topic_mappings -> machine_topics", "Rules: message -> MES action"),
    ("machine_tags -> machine_connections, workstations", "OPC-UA/Modbus signal tags"),
    ("machine_events -> machine_tags", "Signal value log"),
    ("machine_messages -> machine_connections", "Raw MQTT message log"),
    ("workstation_states -> workstations", "Machine state timeline"),
], header=["Relationship", "Meaning"], hdr_bg=STEEL)

h2("18.5 ISA-95 / Admin Cluster")
two_col([
    ("sites (top level)", "Factory locations"),
    ("areas -> sites", "Production areas"),
    ("lines -> areas", "Production lines"),
    ("workstations -> lines", "Machines"),
    ("workstation_types", "Machine categories"),
    ("process_segments -> workstation_types", "Reusable operations"),
    ("line_user -> lines, users", "Operator line assignment"),
    ("workers -> users", "Worker -> login account link"),
    ("worker_skills -> workers, skills", "Competency matrix"),
    ("workers -> personnel_classes", "Capability grouping"),
    ("shifts -> lines", "Shift schedules per line"),
], header=["Relationship", "Meaning"], hdr_bg=STEEL)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 19 - DATA FLOW: WO LIFECYCLE
# ══════════════════════════════════════════════════════════════════════════
h1("19. Data Flow: End-to-End Work Order Lifecycle")
body("Below is the exact database-level flow of a Work Order from creation to completion, showing every table touched.")

wide_table([
    ["1", "SAP / Planner", "Creates Work Order", "INSERT work_orders (status=PENDING) + custom_fields JSON + process_snapshot JSON", "work_orders"],
    ["2", "Planner", "Accepts order", "UPDATE status=ACCEPTED", "work_orders"],
    ["3", "Planner", "Starts production", "INSERT batch (status=IN_PROGRESS) + INSERT batch_steps (from snapshot) + UPDATE WO status=IN_PROGRESS", "batches, batch_steps, work_orders"],
    ["4", "System", "LOT assigned", "LotSequence.generateNext() -> UPDATE batch.lot_number", "lot_sequences, batches"],
    ["5", "System", "Materials allocated", "INSERT material_allocations + INSERT stock_movements (type=allocation) + UPDATE materials.reserved_quantity", "material_allocations, stock_movements, materials"],
    ["6", "Operator", "Starts step 1", "UPDATE batch_steps SET status=IN_PROGRESS, started_at, started_by_id", "batch_steps"],
    ["7", "Operator", "Completes step 1", "UPDATE batch_steps SET status=DONE, completed_at, completed_by_id + promote step 2 to READY", "batch_steps"],
    ["8", "Operator", "Records lot consumption", "INSERT batch_step_lot_consumption + UPDATE material_lots.quantity_available", "batch_step_lot_consumption, material_lots"],
    ["9", "Operator", "Reports defect", "INSERT issues (status=OPEN) + if blocking: UPDATE work_orders status=BLOCKED", "issues, work_orders"],
    ["10", "Supervisor", "Resolves issue", "UPDATE issues status=RESOLVED + if no more blocking issues: UPDATE work_orders status=IN_PROGRESS", "issues, work_orders"],
    ["11", "Operator", "Completes all 21 steps", "UPDATE batch status=DONE + UPDATE work_orders.produced_qty + INSERT stock_movements (type=consume)", "batches, work_orders, stock_movements"],
    ["12", "QC", "Reports scrap", "INSERT scrap_entries + qualityPct() recalculated", "scrap_entries"],
    ["13", "System", "Output lot created", "INSERT material_lots (source_batch_id = batch.id, status=received)", "material_lots"],
    ["14", "Packer", "Packs into pallet", "INSERT pallets + INSERT packaging_scan_logs", "pallets, packaging_scan_logs"],
    ["15", "System", "WO completes", "UPDATE work_orders status=DONE, completed_at=now()", "work_orders"],
    ["16", "Export", "SAP confirmation", "CSV export / webhook with produced_qty, scrap_qty, timestamps", "External"],
], headers=["#", "Actor", "Action", "Database Operations", "Tables"], hdr_bg=NAVY)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 20 - TRACEABILITY CHAIN
# ══════════════════════════════════════════════════════════════════════════
h1("20. Data Flow: Material Traceability Chain")
body("Full forward and backward traceability through the database.")

h2("20.1 Forward Trace: 'Which products used this raw material lot?'")
body("Given: material_lots.id = 42 (a lot of FR-4 CCL)")
bullet("1. SELECT * FROM batch_step_lot_consumption WHERE material_lot_id = 42")
bullet("   -> Returns all batch_steps that consumed from this lot")
bullet("2. JOIN batch_steps -> batches -> work_orders")
bullet("   -> Returns all Work Orders that used this lot")
bullet("3. JOIN work_orders -> product_types")
bullet("   -> Returns all finished products that contain material from this lot")
bullet("4. If serial tracking: JOIN serial_units -> unit_step_history")
bullet("   -> Returns the exact serial numbers produced using this lot")

h2("20.2 Backward Trace: 'What ingredients went into this finished product?'")
body("Given: work_orders.id = 1 (JTR-2026-0001)")
bullet("1. SELECT * FROM batches WHERE work_order_id = 1")
bullet("2. SELECT * FROM batch_steps WHERE batch_id IN (batch IDs)")
bullet("3. SELECT * FROM batch_step_lot_consumption WHERE batch_step_id IN (step IDs)")
bullet("   -> Returns every material lot consumed at every step")
bullet("4. JOIN material_lots -> materials")
bullet("   -> Full ingredient list: CCL lot #, pre-preg lot #, chemical lots, etc.")
bullet("5. JOIN material_lots -> material_sources -> integration_configs")
bullet("   -> Supplier and purchase information for each lot")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 21 - MACHINE AUTOMATION FLOW
# ══════════════════════════════════════════════════════════════════════════
h1("21. Data Flow: Machine Signal to MES Action (IoT Automation)")
body("How a physical machine signal becomes an MES database operation.")

wide_table([
    ["1", "CNC Drill machine publishes MQTT message to topic 'factory/line2/cnc-drill-1/cycle_complete'", "Machine PLC/Controller"],
    ["2", "OpenMES MQTT listener receives message, finds matching MachineTopic by topic_pattern", "machine_topics"],
    ["3", "Message payload parsed according to payload_format (JSON/CSV/plain)", "Application logic"],
    ["4", "For each active TopicMapping on this topic: evaluate condition_expr", "topic_mappings"],
    ["5a", "action_type = 'update_batch_step': Find current IN_PROGRESS step on the workstation, mark DONE", "batch_steps"],
    ["5b", "action_type = 'update_work_order_qty': Extract count from field_path, increment produced_qty", "work_orders"],
    ["5c", "action_type = 'create_issue': Create Issue with severity from action_params", "issues"],
    ["5d", "action_type = 'webhook_forward': POST the message payload to action_params.url", "External system"],
    ["6", "INSERT machine_messages (raw log) + UPDATE machine_connections.messages_received++", "machine_messages"],
    ["7", "If signal_type = 'state': INSERT workstation_states + close previous state", "workstation_states"],
    ["8", "OEE calculator reads workstation_states to compute availability, performance, quality", "oee_records"],
], headers=["Step", "What Happens", "Table(s) Affected"], hdr_bg=NAVY)

callout("FULL AUTOMATION EXAMPLE:\n\n1. CNC Drill publishes: {\"event\": \"cycle_complete\", \"good\": 1, \"reject\": 0, \"spindle_rpm\": 42000}\n2. TopicMapping 1 (good_count): Increments batch.produced_qty by 1 and work_order.produced_qty by 1\n3. TopicMapping 2 (cycle_complete): Marks current batch_step as DONE, promotes next step to READY\n4. TopicMapping 3 (telemetry): Logs spindle_rpm=42000 to machine_events for SPC analysis\n5. TopicMapping 4 (webhook): Forwards to SAP for real-time production confirmation\n\nResult: The CNC Drilling step was completed, qty updated, telemetry logged, and SAP notified - ALL without any human touching the MES.", kind="crit")

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 22 - SAP ARCHITECTURE
# ══════════════════════════════════════════════════════════════════════════
h1("22. SAP Integration Architecture")

h2("22.1 Data Mapping: SAP PP -> OpenMES")
wide_table([
    ["Production Order (AUFNR)", "work_orders.order_no", "JTR number"],
    ["Material Number (MATNR)", "work_orders.custom_fields.sap_order_number + materials.external_code", "Maps to both WO field and Material master"],
    ["Order Quantity (GAMNG)", "work_orders.planned_qty", "Target panels/units"],
    ["Basic Start Date (GSTRP)", "work_orders.planned_start_at", "Schedule start"],
    ["Basic End Date (GLTRP)", "work_orders.planned_end_at / due_date", "Schedule end"],
    ["BOM Components", "bom_items (via process_template)", "Material requirements"],
    ["Routing Operations", "template_steps (via process_template)", "Process steps"],
    ["Work Center", "workstations", "Machine assignments"],
    ["Confirmation (CO11N)", "work_orders.produced_qty + scrap_entries", "Production output"],
    ["Goods Movement (MIGO)", "stock_movements + material_lots", "Material receipts/issues"],
    ["QM Notification (QM01)", "issues + inspections", "Quality events"],
], headers=["SAP Field / T-Code", "OpenMES Table/Field", "What Maps"], hdr_bg=NAVY)

doc.add_page_break()

# ══════════════════════════════════════════════════════════════════════════
# SECTION 23 - API CATALOG
# ══════════════════════════════════════════════════════════════════════════
h1("23. API Endpoint Catalog (59 Controllers)")
body("Every API endpoint available in OpenMES. All endpoints are prefixed with /api/v1/ and require Bearer token authentication.")

api_controllers = [
    ("WorkOrderController", "GET/POST/PATCH/DELETE /work-orders", "CRUD + status transitions + scheduling"),
    ("BatchController", "GET/POST/PATCH /batches", "Create batches, start/complete, release, lot assignment"),
    ("BatchStepController", "PATCH /batch-steps/{id}/start|complete|skip", "Operator step execution"),
    ("IssueController", "GET/POST/PATCH /issues", "Raise Andon, acknowledge, resolve, close"),
    ("IssueTypeController", "GET/POST/PATCH/DELETE /issue-types", "Defect code master CRUD"),
    ("LineController", "GET/POST/PATCH/DELETE /lines", "Production line CRUD"),
    ("WorkstationController", "GET/POST/PATCH/DELETE /workstations", "Machine CRUD"),
    ("ProcessTemplateController", "GET/POST/PATCH/DELETE /process-templates", "Template + steps + BOM CRUD"),
    ("ProcessSegmentController", "GET/POST/PATCH/DELETE /process-segments", "ISA-95 segment CRUD"),
    ("ProductTypeController", "GET/POST/PATCH/DELETE /product-types", "Product family CRUD"),
    ("MaterialController", "GET/POST/PATCH/DELETE /materials", "Material master CRUD"),
    ("MaterialLotController", "GET/POST/PATCH /material-lots", "Lot receive/release/consume/reject"),
    ("LotSequenceController", "GET/POST/PATCH /lot-sequences", "LOT numbering config"),
    ("CsvImportController", "POST /csv-imports", "Upload CSV, map columns, import WOs"),
    ("ConnectivityController", "Full CRUD for connections/topics/mappings/messages", "Machine IoT setup"),
    ("InspectionPlanController", "GET/POST/PATCH /inspection-plans", "QC plan CRUD + versioning"),
    ("InspectionController", "GET/POST/PATCH /inspections", "Execute inspections, disposition"),
    ("ScrapEntryController", "GET/POST/PATCH /scrap-entries", "Scrap reporting"),
    ("ScrapReasonController", "GET/POST/PATCH /scrap-reasons", "Scrap code master"),
    ("OeeController", "GET /oee-records", "OEE data query"),
    ("AnalyticsController", "GET /analytics/*", "Dashboard KPIs, charts, reports"),
    ("ReportController", "GET /reports/*", "Production reports, defect reports, shift summaries"),
    ("ShiftController", "GET/POST/PATCH/DELETE /shifts", "Shift schedule CRUD"),
    ("UserController", "GET/POST/PATCH/DELETE /users", "User account management"),
    ("WorkerController", "GET/POST/PATCH /workers", "Worker profile CRUD"),
    ("SkillController", "GET/POST/PATCH /skills", "Skill master CRUD"),
    ("SiteController", "GET/POST/PATCH /sites", "ISA-95 site CRUD"),
    ("AreaController", "GET/POST/PATCH /areas", "ISA-95 area CRUD"),
    ("SystemController", "GET/PATCH /system/*", "System settings, modules, branding"),
    ("AuditLogController", "GET /audit-logs", "Read audit trail"),
    ("PackagingApiController", "POST /packaging/*", "Scan, create pallet, seal, ship"),
    ("SerialUnitController", "GET/POST /serial-units", "Serial number tracking"),
    ("MaintenanceScheduleController", "CRUD /maintenance-schedules", "Preventive maintenance"),
    ("MaintenanceEventController", "CRUD /maintenance-events", "Maintenance log"),
    ("ScheduleController", "GET /schedule/*", "Gantt/timeline schedule view data"),
]
wide_table(api_controllers, headers=["Controller", "Endpoints", "Purpose"], hdr_bg=NAVY)

# ── save ────────────────────────────────────────────────────────────────
output = r"C:\Users\harsh\Desktop\office\UCAM\OPENMES\OpenMES_Complete_System_Notes.docx"
doc.save(output)
print(f"Done -> {output}")
