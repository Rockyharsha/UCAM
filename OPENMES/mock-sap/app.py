"""
Mock SAP Service for OpenMES Integration Testing
=================================================
Simulates the SAP MM / PP / QM interfaces defined in the
Ascent Circuits MES-SAP integration spec:

  QMS-SAP-001  Incoming Material Arrival Inspection Request  (SAP → QMS)
  QMS-SAP-002  Incoming Inspection Result Feedback           (QMS → SAP)
  QMS-SAP-003  Material Master Data Sync                     (MES → QMS)
  QMS-MES-001  Production Inspection Request                 (MES → QMS)
  QMS-MES-002  IPQC Inspection Result Feedback               (QMS → MES)

Plus SAP PP:
  POST /api/sap/production-orders/push   Push WO to MES
  GET  /api/sap/production-orders        List all POs (for MES to pull)

Plus SAP MM:
  GET  /api/sap/material-master          Material master list
  POST /api/sap/goods-receipt            Receive goods-receipt from MES
  POST /api/sap/goods-issue              Receive material consumption from MES

All data is stored in a local SQLite file (mock_sap.db).

Run:
  pip install flask flask-cors
  python app.py
"""

from flask import Flask, request, jsonify, send_from_directory
from flask_cors import CORS
import sqlite3, json, uuid, datetime, os

# ── Config ────────────────────────────────────────────────────────────────────
DB_PATH    = os.path.join(os.path.dirname(__file__), "mock_sap.db")
STATIC_DIR = os.path.dirname(__file__)   # serve index.html from same folder
API_KEY    = os.environ.get("MOCK_SAP_API_KEY", "mock-sap-dev-key")

app = Flask(__name__, static_folder=None)
CORS(app)   # allow all origins for local dev

# ── Helpers ───────────────────────────────────────────────────────────────────

def get_db():
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    return conn

def now_iso():
    return datetime.datetime.utcnow().isoformat() + "Z"

def uid():
    return str(uuid.uuid4())

def rows_to_list(rows):
    return [dict(r) for r in rows]

def log_call(direction: str, interface_id: str, payload: dict, response: dict):
    """Append every API call to the integration_log table for the dashboard."""
    db = get_db()
    db.execute(
        """INSERT INTO integration_log
           (id, ts, direction, interface_id, payload, response)
           VALUES (?, ?, ?, ?, ?, ?)""",
        (uid(), now_iso(), direction, interface_id,
         json.dumps(payload), json.dumps(response))
    )
    db.commit()
    db.close()

def check_api_key():
    key = request.headers.get("X-SAP-API-Key", "")
    if key != API_KEY:
        return jsonify({"error": "Unauthorized – supply X-SAP-API-Key header"}), 401
    return None

# ── DB Init ───────────────────────────────────────────────────────────────────

def init_db():
    db = get_db()
    db.executescript("""
    -- ── SAP MM: Material Master ────────────────────────────────────────────
    CREATE TABLE IF NOT EXISTS material_master (
        material_id       TEXT PRIMARY KEY,
        material_name     TEXT NOT NULL,
        description       TEXT,
        category          TEXT,   -- e.g. RAW, SFG, FG
        model             TEXT,
        unit_of_measure   TEXT DEFAULT 'PCS',
        standard_price    REAL DEFAULT 0,
        stock_quantity    REAL DEFAULT 0,
        plant             TEXT DEFAULT 'ASC1',
        created_at        TEXT,
        updated_at        TEXT
    );

    -- ── SAP MM: Vendor Master ─────────────────────────────────────────────
    CREATE TABLE IF NOT EXISTS vendor_master (
        vendor_id         TEXT PRIMARY KEY,
        vendor_name       TEXT NOT NULL,
        contact_name      TEXT,
        email             TEXT,
        phone             TEXT,
        country           TEXT DEFAULT 'IN',
        currency          TEXT DEFAULT 'INR',
        payment_terms     TEXT DEFAULT 'Net30',
        created_at        TEXT
    );

    -- ── SAP MM: Purchase Orders ───────────────────────────────────────────
    CREATE TABLE IF NOT EXISTS purchase_orders (
        po_number         TEXT PRIMARY KEY,
        vendor_id         TEXT,
        material_id       TEXT,
        material_name     TEXT,
        ordered_qty       REAL,
        received_qty      REAL DEFAULT 0,
        unit              TEXT DEFAULT 'PCS',
        po_date           TEXT,
        delivery_date     TEXT,
        status            TEXT DEFAULT 'OPEN',  -- OPEN, PARTIAL, CLOSED
        plant             TEXT DEFAULT 'ASC1',
        storage_location  TEXT DEFAULT 'SL01',
        created_at        TEXT
    );

    -- ── SAP MM: Incoming Deliveries ───────────────────────────────────────
    CREATE TABLE IF NOT EXISTS incoming_deliveries (
        delivery_note_no  TEXT PRIMARY KEY,
        po_number         TEXT,
        batch_no          TEXT,
        material_id       TEXT,
        material_name     TEXT,
        arrival_qty       REAL,
        unit              TEXT DEFAULT 'PCS',
        supplier_code     TEXT,
        supplier_name     TEXT,
        arrival_time      TEXT,
        material_category TEXT,
        purchase_order_no TEXT,
        expiry_date       TEXT,
        inspection_status TEXT DEFAULT 'PENDING',  -- PENDING, PASS, FAIL, CONDITIONAL
        disposition       TEXT,
        insp_notified_at  TEXT,
        created_at        TEXT
    );

    -- ── SAP PP: Production Orders ─────────────────────────────────────────
    CREATE TABLE IF NOT EXISTS production_orders (
        wo_number         TEXT PRIMARY KEY,
        product_id        TEXT NOT NULL,
        product_name      TEXT,
        product_type      TEXT,   -- DS, MLB, FPC, etc.
        layer_count       INTEGER DEFAULT 2,
        jtr_number        TEXT,
        lot_id            TEXT,
        customer_name     TEXT,
        planned_qty_pnl   INTEGER,   -- planned panels
        planned_qty_pcs   INTEGER,   -- planned pieces
        good_qty          INTEGER DEFAULT 0,
        scrap_qty         INTEGER DEFAULT 0,
        unit              TEXT DEFAULT 'PCS',
        routing_code      TEXT,
        bom_version       TEXT DEFAULT 'V1',
        planned_start     TEXT,
        planned_end       TEXT,
        actual_start      TEXT,
        actual_end        TEXT,
        status            TEXT DEFAULT 'RELEASED',
        -- RELEASED → IN_PROGRESS → COMPLETED / PARTIALLY_CONFIRMED
        current_process   TEXT,
        mes_synced        INTEGER DEFAULT 0,
        mes_synced_at     TEXT,
        created_at        TEXT
    );

    -- ── SAP PP: BOM Items ─────────────────────────────────────────────────
    CREATE TABLE IF NOT EXISTS bom_items (
        id                TEXT PRIMARY KEY,
        wo_number         TEXT,
        material_id       TEXT,
        material_name     TEXT,
        required_qty      REAL,
        issued_qty        REAL DEFAULT 0,
        unit              TEXT DEFAULT 'PCS',
        item_category     TEXT DEFAULT 'L'   -- L=stock item
    );

    -- ── SAP QM: Inspection Lots ───────────────────────────────────────────
    CREATE TABLE IF NOT EXISTS inspection_lots (
        lot_id            TEXT PRIMARY KEY,
        lot_type          TEXT,   -- IQC, IPQC, FQC
        wo_number         TEXT,
        delivery_note_no  TEXT,
        batch_no          TEXT,
        material_id       TEXT,
        product_id        TEXT,
        inspection_result TEXT,   -- PASS, FAIL, CONDITIONAL
        disposition       TEXT,
        inspected_at      TEXT,
        created_at        TEXT
    );

    -- ── SAP MM: Goods Receipts ────────────────────────────────────────────
    CREATE TABLE IF NOT EXISTS goods_receipts (
        id                TEXT PRIMARY KEY,
        delivery_note_no  TEXT,
        po_number         TEXT,
        material_id       TEXT,
        received_qty      REAL,
        storage_location  TEXT DEFAULT 'SL01',
        batch_no          TEXT,
        posting_date      TEXT,
        created_at        TEXT
    );

    -- ── SAP MM: Goods Issues (Material Consumption from MES) ──────────────
    CREATE TABLE IF NOT EXISTS goods_issues (
        id                TEXT PRIMARY KEY,
        wo_number         TEXT,
        material_id       TEXT,
        material_name     TEXT,
        issued_qty        REAL,
        unit              TEXT,
        movement_type     TEXT DEFAULT '261',  -- SAP mvt type 261 = GI for prod
        process_code      TEXT,
        batch_no          TEXT,
        issued_at         TEXT,
        source            TEXT DEFAULT 'MES',
        created_at        TEXT
    );

    -- ── SAP MM: Scrap Confirmations ───────────────────────────────────────
    CREATE TABLE IF NOT EXISTS scrap_confirmations (
        id                TEXT PRIMARY KEY,
        wo_number         TEXT,
        batch_no          TEXT,
        scrap_qty         REAL,
        scrap_code        TEXT,   -- FM66, GN11, GN75, GN77, OT85, OT86, OT87, OT88
        yield_group_code  TEXT,   -- 100..710
        process_code      TEXT,
        panel_no          TEXT,
        card_positions    TEXT,   -- JSON array of defective card positions in panel
        mrb_raised        INTEGER DEFAULT 0,
        mrb_id            TEXT,
        created_at        TEXT
    );

    -- ── Integration Call Log (for dashboard) ─────────────────────────────
    CREATE TABLE IF NOT EXISTS integration_log (
        id            TEXT PRIMARY KEY,
        ts            TEXT,
        direction     TEXT,   -- SAP→MES, MES→SAP, QMS→SAP, SAP→QMS
        interface_id  TEXT,   -- QMS-SAP-001, etc.
        payload       TEXT,   -- JSON
        response      TEXT    -- JSON
    );
    """)
    db.commit()
    db.close()
    print(f"[mock-sap] DB initialised at {DB_PATH}")

# ── Seed demo data ─────────────────────────────────────────────────────────────

def seed_demo_data():
    db = get_db()
    count = db.execute("SELECT COUNT(*) FROM material_master").fetchone()[0]
    if count > 0:
        db.close()
        return

    t = now_iso()
    # Materials
    materials = [
        ("CCL-FR4-1.6-2L",  "CCL FR4 1.6mm Double-Sided Laminate",  "Base laminate for DS PCB",   "RAW", "FR4", "SHT", 850.0,  500.0),
        ("CCL-FR4-1.6-4L",  "CCL FR4 1.6mm 4-Layer Prepreg Stack",   "4-layer press stack",        "RAW", "FR4", "SHT", 1200.0, 300.0),
        ("CU-FOIL-35UM",    "Copper Foil 35μm",                      "Electro-deposited Cu foil",  "RAW", "ED35", "SHT", 420.0, 200.0),
        ("CHEM-DRILL-LUBE",  "Drill Entry Material / Lubricant",      "Drilling consumable",        "RAW", "LUBE","SHT",  60.0, 1000.0),
        ("CHEM-ETCHANT",    "Alkaline Etchant Solution",             "Copper etching chemical",     "CHM", "ALK", "LTR", 180.0, 500.0),
        ("CHEM-DRY-FILM",   "Dry Film Photoresist",                  "Inner/Outer layer PR",        "RAW", "DFR", "MTR",  95.0, 800.0),
        ("INK-SM-GREEN",    "Solder Mask Ink – Green LPI",           "Liquid photo-imageable SM",   "RAW", "LPI", "KG",  210.0, 200.0),
        ("INK-LEG-WH",      "Legend Ink White",                      "Silkscreen legend ink",       "RAW", "INK", "KG",   90.0, 100.0),
        ("CHEM-ENIG-AU",    "ENIG Gold Chemistry",                   "Immersion Gold for ENIG",     "CHM", "AU",  "LTR", 9500.0,  50.0),
        ("CHEM-ENIG-NI",    "ENIG Nickel Chemistry",                 "Electroless Nickel for ENIG", "CHM", "NI",  "LTR",  850.0, 100.0),
    ]
    for m in materials:
        db.execute(
            "INSERT INTO material_master VALUES (?,?,?,?,?,?,?,?,?,?,?)",
            (m[0], m[1], m[2], m[3], m[4], m[5], m[6], m[7], "ASC1", t, t)
        )

    # Vendors
    vendors = [
        ("VND-001", "Shengyi Technology Co. Ltd.",    "Wang Li",     "wangli@shengyi.com",     "+86-769-8888-0001", "CN", "USD"),
        ("VND-002", "Isola Group",                    "John Carter", "jcarter@isola-group.com", "+1-480-893-4867",  "US", "USD"),
        ("VND-003", "MacDermid Alpha Electronics",    "Priya Sharma","priya@macdermid.com",    "+91-22-6660-0100", "IN", "INR"),
        ("VND-004", "Atotech India Pvt. Ltd.",        "Ravi Kumar",  "ravi@atotech.com",       "+91-80-4112-5400", "IN", "INR"),
        ("VND-005", "Nan Ya Plastics Corporation",    "Chen Wei",    "chenwei@nanya.com",      "+886-2-2712-2211", "TW", "TWD"),
    ]
    for v in vendors:
        db.execute(
            "INSERT INTO vendor_master VALUES (?,?,?,?,?,?,?,?,?)",
            (v[0], v[1], v[2], v[3], v[4], v[5], v[6], "Net30", t)
        )

    # Production Orders
    prod_orders = [
        ("WO-2026-001", "PCB-DS-001",  "Double-Sided PCB - Varroc Motor Drive",         "DS",  2, "JTR-240001", "JTR-240001-001", "Varroc Engineering",   100, 1600, "PCS", "RT-DS-26STEP",   "2026-07-18", "2026-07-25"),
        ("WO-2026-002", "PCB-4L-001",  "4-Layer MLB - Mahindra ADAS ECU",               "MLB", 4, "JTR-240002", "JTR-240002-001", "Mahindra Electric",    50,  800,  "PCS", "RT-MLB-4L-18STEP","2026-07-20", "2026-07-30"),
        ("WO-2026-003", "PCB-DS-002",  "Double-Sided PCB - LED Driver Panel",           "DS",  2, "JTR-240003", "JTR-240003-001", "Lumax Industries",     200, 3200, "PCS", "RT-DS-26STEP",   "2026-07-19", "2026-07-28"),
        ("WO-2026-004", "PCB-6L-001",  "6-Layer MLB - Server Backplane",                "MLB", 6, "JTR-240004", "JTR-240004-001", "Netweb Technologies",  25,  400,  "PCS", "RT-MLB-6L-24STEP","2026-07-22", "2026-08-05"),
        ("WO-2026-005", "PCB-DS-003",  "Double-Sided PCB - Inverter Control Board",     "DS",  2, "JTR-240005", "JTR-240005-001", "SolarEdge India",      150, 2400, "PCS", "RT-DS-26STEP",   "2026-07-21", "2026-07-31"),
    ]
    for wo in prod_orders:
        db.execute(
            """INSERT INTO production_orders
               (wo_number, product_id, product_name, product_type, layer_count,
                jtr_number, lot_id, customer_name, planned_qty_pnl, planned_qty_pcs,
                unit, routing_code, planned_start, planned_end, status, created_at)
               VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,'RELEASED',?)""",
            wo + (t,)
        )

    # Incoming deliveries (simulating SAP GR events MES hasn't processed yet)
    deliveries = [
        ("DN-2026-0701", "PO-2026-0101", "BT-CCL-001", "CCL-FR4-1.6-2L",
         "CCL FR4 1.6mm DS Laminate", 1000.0, "SHT", "VND-001", "Shengyi Technology",
         "2026-07-15T09:00:00Z", "RAW", "PO-2026-0101", "2027-01-15"),
        ("DN-2026-0702", "PO-2026-0102", "BT-CHEM-001", "CHEM-ETCHANT",
         "Alkaline Etchant", 200.0, "LTR", "VND-003", "MacDermid Alpha",
         "2026-07-16T10:30:00Z", "CHM", "PO-2026-0102", "2026-10-16"),
        ("DN-2026-0703", "PO-2026-0103", "BT-SM-001", "INK-SM-GREEN",
         "Solder Mask Green LPI", 50.0, "KG", "VND-004", "Atotech India",
         "2026-07-17T08:15:00Z", "RAW", "PO-2026-0103", "2026-12-31"),
    ]
    for d in deliveries:
        db.execute(
            """INSERT INTO incoming_deliveries
               (delivery_note_no, po_number, batch_no, material_id, material_name,
                arrival_qty, unit, supplier_code, supplier_name, arrival_time,
                material_category, purchase_order_no, expiry_date,
                inspection_status, created_at)
               VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,'PENDING',?)""",
            d + (t,)
        )

    db.commit()
    db.close()
    print("[mock-sap] Demo data seeded.")

# ══════════════════════════════════════════════════════════════════════════════
# ── ROUTES ────────────────────────────────────────────────────────────────────
# ══════════════════════════════════════════════════════════════════════════════

# ── Serve dashboard HTML at root ───────────────────────────────────────────────
@app.route("/")
def index():
    return send_from_directory(STATIC_DIR, "index.html")

# ── Health ─────────────────────────────────────────────────────────────────────
@app.route("/health")
def health():
    return jsonify({"status": "ok", "service": "mock-sap", "ts": now_iso()})

# ── Dashboard data (no auth needed — internal only) ────────────────────────────
@app.route("/api/sap/dashboard")
def dashboard_data():
    db = get_db()
    return jsonify({
        "material_master_count":  db.execute("SELECT COUNT(*) FROM material_master").fetchone()[0],
        "production_orders_count": db.execute("SELECT COUNT(*) FROM production_orders").fetchone()[0],
        "pending_deliveries":     db.execute("SELECT COUNT(*) FROM incoming_deliveries WHERE inspection_status='PENDING'").fetchone()[0],
        "goods_receipts_count":   db.execute("SELECT COUNT(*) FROM goods_receipts").fetchone()[0],
        "goods_issues_count":     db.execute("SELECT COUNT(*) FROM goods_issues").fetchone()[0],
        "scrap_confirmations":    db.execute("SELECT COUNT(*) FROM scrap_confirmations").fetchone()[0],
        "integration_log_count":  db.execute("SELECT COUNT(*) FROM integration_log").fetchone()[0],
        "recent_log":             rows_to_list(db.execute(
            "SELECT ts,direction,interface_id,payload,response FROM integration_log ORDER BY ts DESC LIMIT 20"
        ).fetchall()),
        "production_orders":      rows_to_list(db.execute(
            "SELECT wo_number,product_name,product_type,customer_name,planned_qty_pcs,good_qty,scrap_qty,status,mes_synced FROM production_orders ORDER BY created_at DESC"
        ).fetchall()),
        "pending_deliveries_list": rows_to_list(db.execute(
            "SELECT * FROM incoming_deliveries WHERE inspection_status='PENDING'"
        ).fetchall()),
        "scrap_list": rows_to_list(db.execute(
            "SELECT * FROM scrap_confirmations ORDER BY created_at DESC LIMIT 20"
        ).fetchall()),
    })

# ════════════════════════════
# SAP MM – Material Master
# ════════════════════════════

@app.route("/api/sap/material-master", methods=["GET"])
def list_materials():
    auth_err = check_api_key()
    if auth_err: return auth_err

    db   = get_db()
    rows = db.execute("SELECT * FROM material_master ORDER BY material_id").fetchall()
    result = rows_to_list(rows)
    log_call("SAP→MES", "QMS-SAP-003", {}, {"count": len(result)})
    return jsonify(result)

@app.route("/api/sap/material-master/<material_id>", methods=["GET"])
def get_material(material_id):
    auth_err = check_api_key()
    if auth_err: return auth_err

    db  = get_db()
    row = db.execute("SELECT * FROM material_master WHERE material_id=?", (material_id,)).fetchone()
    if not row:
        return jsonify({"error": f"Material {material_id} not found"}), 404
    return jsonify(dict(row))

@app.route("/api/sap/material-master", methods=["POST"])
def create_material():
    auth_err = check_api_key()
    if auth_err: return auth_err

    d  = request.json or {}
    t  = now_iso()
    db = get_db()
    db.execute(
        """INSERT OR REPLACE INTO material_master
           (material_id, material_name, description, category, model,
            unit_of_measure, standard_price, stock_quantity, plant, created_at, updated_at)
           VALUES (?,?,?,?,?,?,?,?,?,?,?)""",
        (d["material_id"], d["material_name"], d.get("description"), d.get("category","RAW"),
         d.get("model"), d.get("unit","PCS"), d.get("standard_price",0),
         d.get("stock_quantity",0), d.get("plant","ASC1"), t, t)
    )
    db.commit()
    result = {"status": "created", "material_id": d["material_id"]}
    log_call("MES→SAP", "QMS-SAP-003", d, result)
    return jsonify(result), 201

# ════════════════════════════
# SAP MM – Incoming Deliveries  (QMS-SAP-001)
# ════════════════════════════

@app.route("/api/sap/incoming-deliveries", methods=["GET"])
def list_deliveries():
    auth_err = check_api_key()
    if auth_err: return auth_err

    status = request.args.get("status")  # PENDING, PASS, FAIL
    db = get_db()
    if status:
        rows = db.execute("SELECT * FROM incoming_deliveries WHERE inspection_status=? ORDER BY arrival_time DESC", (status,)).fetchall()
    else:
        rows = db.execute("SELECT * FROM incoming_deliveries ORDER BY arrival_time DESC").fetchall()
    return jsonify(rows_to_list(rows))

@app.route("/api/sap/incoming-deliveries/<dn>", methods=["GET"])
def get_delivery(dn):
    auth_err = check_api_key()
    if auth_err: return auth_err

    db  = get_db()
    row = db.execute("SELECT * FROM incoming_deliveries WHERE delivery_note_no=?", (dn,)).fetchone()
    if not row:
        return jsonify({"error": f"Delivery Note {dn} not found"}), 404
    return jsonify(dict(row))

@app.route("/api/sap/incoming-deliveries/trigger-inspection", methods=["POST"])
def trigger_incoming_inspection():
    """
    QMS-SAP-001: SAP → QMS
    SAP fires this when a new delivery arrives at the gate.
    MES/QMS should poll /incoming-deliveries?status=PENDING and create IQC tasks.
    """
    auth_err = check_api_key()
    if auth_err: return auth_err

    d  = request.json or {}
    t  = now_iso()
    dn = d.get("delivery_note_no", f"DN-AUTO-{uid()[:8].upper()}")

    db = get_db()
    db.execute(
        """INSERT OR REPLACE INTO incoming_deliveries
           (delivery_note_no, po_number, batch_no, material_id, material_name,
            arrival_qty, unit, supplier_code, supplier_name, arrival_time,
            material_category, purchase_order_no, expiry_date,
            inspection_status, insp_notified_at, created_at)
           VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,'PENDING',?,?)""",
        (dn, d.get("po_number"), d.get("batch_no"), d.get("material_id"),
         d.get("material_name"), d.get("arrival_qty",0), d.get("unit","PCS"),
         d.get("supplier_code"), d.get("supplier_name"), d.get("arrival_time", t),
         d.get("material_category"), d.get("purchase_order_no"), d.get("expiry_date"),
         t, t)
    )
    db.commit()
    result = {
        "status":           "inspection_requested",
        "interface":        "QMS-SAP-001",
        "delivery_note_no": dn,
        "message":          "IQC inspection task should be created in QMS/MES"
    }
    log_call("SAP→QMS", "QMS-SAP-001", d, result)
    return jsonify(result), 201

# ════════════════════════════
# QMS-SAP-002: Inspection Result Feedback  (QMS → SAP)
# ════════════════════════════

@app.route("/api/sap/inspection-result-feedback", methods=["POST"])
def inspection_result_feedback():
    """
    QMS-SAP-002: QMS → SAP
    QMS sends inspection results back to SAP after IQC is complete.
    """
    auth_err = check_api_key()
    if auth_err: return auth_err

    d  = request.json or {}
    db = get_db()

    dn = d.get("delivery_note_no")
    result_val = d.get("inspection_result", "PENDING")
    disposition = d.get("disposition_method")

    db.execute(
        """UPDATE incoming_deliveries
           SET inspection_status=?, disposition=?, insp_notified_at=?
           WHERE delivery_note_no=?""",
        (result_val, disposition, now_iso(), dn)
    )

    # Create QM inspection lot record
    lot_id = f"IQL-{uid()[:8].upper()}"
    db.execute(
        """INSERT INTO inspection_lots
           (lot_id, lot_type, delivery_note_no, batch_no, material_id,
            inspection_result, disposition, inspected_at, created_at)
           VALUES (?,?,?,?,?,?,?,?,?)""",
        (lot_id, "IQC", dn, d.get("batch_no"), d.get("material_id"),
         result_val, disposition, now_iso(), now_iso())
    )
    db.commit()

    result = {
        "status":        "result_received",
        "interface":     "QMS-SAP-002",
        "inspection_lot": lot_id,
        "updated_dn":    dn,
        "result":        result_val
    }
    log_call("QMS→SAP", "QMS-SAP-002", d, result)
    return jsonify(result)

# ════════════════════════════
# SAP PP – Production Orders
# ════════════════════════════

@app.route("/api/sap/production-orders", methods=["GET"])
def list_production_orders():
    auth_err = check_api_key()
    if auth_err: return auth_err

    status = request.args.get("status")   # RELEASED, IN_PROGRESS, COMPLETED
    synced = request.args.get("mes_synced")  # 0 = not yet pushed to MES
    db = get_db()

    query = "SELECT * FROM production_orders WHERE 1=1"
    params = []
    if status:
        query += " AND status=?"; params.append(status)
    if synced is not None:
        query += " AND mes_synced=?"; params.append(int(synced))
    query += " ORDER BY planned_start"

    rows = db.execute(query, params).fetchall()
    result = rows_to_list(rows)
    log_call("SAP→MES", "PP-WO-PULL", {"status": status, "mes_synced": synced}, {"count": len(result)})
    return jsonify(result)

@app.route("/api/sap/production-orders/<wo_number>", methods=["GET"])
def get_production_order(wo_number):
    auth_err = check_api_key()
    if auth_err: return auth_err

    db  = get_db()
    row = db.execute("SELECT * FROM production_orders WHERE wo_number=?", (wo_number,)).fetchone()
    if not row:
        return jsonify({"error": f"WO {wo_number} not found"}), 404

    # Also return BOM items
    bom = db.execute("SELECT * FROM bom_items WHERE wo_number=?", (wo_number,)).fetchall()
    result = dict(row)
    result["bom_items"] = rows_to_list(bom)
    return jsonify(result)

@app.route("/api/sap/production-orders", methods=["POST"])
def create_production_order():
    """Create a new Production Order in mock-SAP (e.g., from scenario runner)."""
    auth_err = check_api_key()
    if auth_err: return auth_err

    d  = request.json or {}
    t  = now_iso()
    wo = d.get("wo_number", f"WO-{now_iso()[:10].replace('-','')}-{uid()[:4].upper()}")

    db = get_db()
    db.execute(
        """INSERT INTO production_orders
           (wo_number, product_id, product_name, product_type, layer_count,
            jtr_number, lot_id, customer_name, planned_qty_pnl, planned_qty_pcs,
            unit, routing_code, planned_start, planned_end, status, created_at)
           VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,'RELEASED',?)""",
        (wo, d["product_id"], d.get("product_name",""), d.get("product_type","DS"),
         d.get("layer_count",2), d.get("jtr_number"), d.get("lot_id"),
         d.get("customer_name"), d.get("planned_qty_pnl",10), d.get("planned_qty_pcs",160),
         d.get("unit","PCS"), d.get("routing_code","RT-DS-26STEP"),
         d.get("planned_start", t[:10]), d.get("planned_end"), t)
    )
    db.commit()
    result = {"status": "created", "wo_number": wo}
    log_call("ERP→SAP", "PP-WO-CREATE", d, result)
    return jsonify(result), 201

@app.route("/api/sap/production-orders/<wo_number>/mark-synced", methods=["POST"])
def mark_wo_synced(wo_number):
    """MES calls this after successfully importing the WO."""
    auth_err = check_api_key()
    if auth_err: return auth_err

    db = get_db()
    db.execute(
        "UPDATE production_orders SET mes_synced=1, mes_synced_at=? WHERE wo_number=?",
        (now_iso(), wo_number)
    )
    db.commit()
    result = {"status": "synced", "wo_number": wo_number}
    log_call("MES→SAP", "PP-WO-SYNC-ACK", {"wo_number": wo_number}, result)
    return jsonify(result)

@app.route("/api/sap/production-orders/<wo_number>/status", methods=["PATCH"])
def update_wo_status(wo_number):
    """MES updates production order status (e.g., IN_PROGRESS, COMPLETED)."""
    auth_err = check_api_key()
    if auth_err: return auth_err

    d  = request.json or {}
    db = get_db()

    fields, params = [], []
    if "status" in d:
        fields.append("status=?"); params.append(d["status"])
    if "good_qty" in d:
        fields.append("good_qty=?"); params.append(d["good_qty"])
    if "scrap_qty" in d:
        fields.append("scrap_qty=?"); params.append(d["scrap_qty"])
    if "current_process" in d:
        fields.append("current_process=?"); params.append(d["current_process"])
    if d.get("status") == "IN_PROGRESS" and not d.get("actual_start"):
        fields.append("actual_start=?"); params.append(now_iso())
    if d.get("status") == "COMPLETED":
        fields.append("actual_end=?"); params.append(now_iso())

    if fields:
        params.append(wo_number)
        db.execute(f"UPDATE production_orders SET {','.join(fields)} WHERE wo_number=?", params)
        db.commit()

    result = {"status": "updated", "wo_number": wo_number, "changes": d}
    log_call("MES→SAP", "PP-WO-STATUS", {"wo_number": wo_number, **d}, result)
    return jsonify(result)

# ════════════════════════════
# SAP MM – Goods Receipt  (MES → SAP)
# ════════════════════════════

@app.route("/api/sap/goods-receipt", methods=["POST"])
def post_goods_receipt():
    """
    MES posts goods receipt after IQC passes.
    Updates stock quantity in material master.
    """
    auth_err = check_api_key()
    if auth_err: return auth_err

    d  = request.json or {}
    db = get_db()
    gr_id = uid()

    db.execute(
        """INSERT INTO goods_receipts
           (id, delivery_note_no, po_number, material_id, received_qty,
            storage_location, batch_no, posting_date, created_at)
           VALUES (?,?,?,?,?,?,?,?,?)""",
        (gr_id, d.get("delivery_note_no"), d.get("po_number"), d.get("material_id"),
         d.get("received_qty",0), d.get("storage_location","SL01"),
         d.get("batch_no"), d.get("posting_date", now_iso()[:10]), now_iso())
    )
    # Update stock
    db.execute(
        "UPDATE material_master SET stock_quantity=stock_quantity+?, updated_at=? WHERE material_id=?",
        (d.get("received_qty",0), now_iso(), d.get("material_id"))
    )
    db.commit()

    result = {"status": "goods_receipt_posted", "gr_id": gr_id, "movement_type": "101"}
    log_call("MES→SAP", "MM-GR-101", d, result)
    return jsonify(result), 201

# ════════════════════════════
# SAP MM – Goods Issue  (MES → SAP)
# ════════════════════════════

@app.route("/api/sap/goods-issue", methods=["POST"])
def post_goods_issue():
    """
    MES posts material consumption (goods issue) during production.
    Movement type 261 = GI for production order.
    """
    auth_err = check_api_key()
    if auth_err: return auth_err

    d  = request.json or {}
    db = get_db()
    gi_id = uid()

    db.execute(
        """INSERT INTO goods_issues
           (id, wo_number, material_id, material_name, issued_qty, unit,
            movement_type, process_code, batch_no, issued_at, source, created_at)
           VALUES (?,?,?,?,?,?,?,?,?,?,?,?)""",
        (gi_id, d.get("wo_number"), d.get("material_id"), d.get("material_name"),
         d.get("issued_qty",0), d.get("unit","PCS"), "261",
         d.get("process_code"), d.get("batch_no"), now_iso(), "MES", now_iso())
    )
    # Reduce stock
    db.execute(
        "UPDATE material_master SET stock_quantity=MAX(0,stock_quantity-?), updated_at=? WHERE material_id=?",
        (d.get("issued_qty",0), now_iso(), d.get("material_id"))
    )
    db.commit()

    result = {"status": "goods_issue_posted", "gi_id": gi_id, "movement_type": "261"}
    log_call("MES→SAP", "MM-GI-261", d, result)
    return jsonify(result), 201

# ════════════════════════════
# Scrap Confirmation  (MES → SAP)
# ════════════════════════════

@app.route("/api/sap/scrap-confirmation", methods=["POST"])
def post_scrap_confirmation():
    """
    MES reports scrap to SAP with Ascent-specific scrap codes,
    yield group codes, and e-mapping card positions.
    Automatically raises MRB if threshold is met (≥8 defect panels).
    """
    auth_err = check_api_key()
    if auth_err: return auth_err

    d  = request.json or {}
    db = get_db()
    sc_id = uid()

    # Check MRB auto-raise: ≥8 defect PP on same Yield Group + Scratch Code
    if d.get("yield_group_code") and d.get("scrap_code"):
        existing = db.execute(
            """SELECT COUNT(*) FROM scrap_confirmations
               WHERE wo_number=? AND yield_group_code=? AND scrap_code=?""",
            (d.get("wo_number"), d.get("yield_group_code"), d.get("scrap_code"))
        ).fetchone()[0]
        scrap_qty = float(d.get("scrap_qty", 0))
        # Count existing defect panels
        existing_qty = db.execute(
            """SELECT COALESCE(SUM(scrap_qty),0) FROM scrap_confirmations
               WHERE wo_number=? AND yield_group_code=? AND scrap_code=?""",
            (d.get("wo_number"), d.get("yield_group_code"), d.get("scrap_code"))
        ).fetchone()[0] or 0
        mrb_raised = 1 if (existing_qty + scrap_qty) >= 8 else 0
        mrb_id = f"MRB-{uid()[:8].upper()}" if mrb_raised else None
    else:
        mrb_raised, mrb_id = 0, None

    db.execute(
        """INSERT INTO scrap_confirmations
           (id, wo_number, batch_no, scrap_qty, scrap_code, yield_group_code,
            process_code, panel_no, card_positions, mrb_raised, mrb_id, created_at)
           VALUES (?,?,?,?,?,?,?,?,?,?,?,?)""",
        (sc_id, d.get("wo_number"), d.get("batch_no"), d.get("scrap_qty",0),
         d.get("scrap_code"), d.get("yield_group_code"), d.get("process_code"),
         d.get("panel_no"), json.dumps(d.get("card_positions",[])),
         mrb_raised, mrb_id, now_iso())
    )
    db.commit()

    result = {
        "status":     "scrap_confirmed",
        "scrap_id":   sc_id,
        "mrb_raised": bool(mrb_raised),
        "mrb_id":     mrb_id,
        "message":    f"MRB {mrb_id} auto-raised (threshold ≥8 panels met)" if mrb_raised else "Scrap logged"
    }
    log_call("MES→SAP", "MM-SCRAP-CONFIRM", d, result)
    return jsonify(result), 201

# ════════════════════════════
# QMS-MES-001: IPQC Inspection Trigger  (MES → QMS via SAP log)
# ════════════════════════════

@app.route("/api/sap/ipqc-inspection-request", methods=["POST"])
def ipqc_inspection_request():
    """
    QMS-MES-001: MES → QMS
    Logged here so dashboard shows the call; real QMS endpoint would be on OpenMES.
    """
    auth_err = check_api_key()
    if auth_err: return auth_err

    d = request.json or {}
    result = {
        "status":    "logged",
        "interface": "QMS-MES-001",
        "note":      "Forward this payload to your QMS module in OpenMES"
    }
    log_call("MES→QMS", "QMS-MES-001", d, result)
    return jsonify(result)

# ════════════════════════════
# QMS-MES-002: IPQC Result Feedback (QMS → MES via SAP log)
# ════════════════════════════

@app.route("/api/sap/ipqc-result-feedback", methods=["POST"])
def ipqc_result_feedback():
    """
    QMS-MES-002: QMS → MES
    QMS sends PASS/FAIL result to MES to gate lot progression.
    """
    auth_err = check_api_key()
    if auth_err: return auth_err

    d = request.json or {}
    result = {
        "status":    "result_forwarded_to_mes",
        "interface": "QMS-MES-002",
        "wo_number": d.get("wo_number"),
        "batch_no":  d.get("batch_no"),
        "result":    d.get("inspection_result")
    }
    log_call("QMS→MES", "QMS-MES-002", d, result)
    return jsonify(result)

# ════════════════════════════
# Integration Log
# ════════════════════════════

@app.route("/api/sap/integration-log", methods=["GET"])
def get_integration_log():
    db    = get_db()
    limit = int(request.args.get("limit", 50))
    rows  = db.execute(
        "SELECT * FROM integration_log ORDER BY ts DESC LIMIT ?", (limit,)
    ).fetchall()
    result = []
    for r in rows:
        item = dict(r)
        try:
            item["payload"]  = json.loads(item["payload"])
        except Exception:
            pass
        try:
            item["response"] = json.loads(item["response"])
        except Exception:
            pass
        result.append(item)
    return jsonify(result)

@app.route("/api/sap/integration-log", methods=["DELETE"])
def clear_integration_log():
    db = get_db()
    db.execute("DELETE FROM integration_log")
    db.commit()
    return jsonify({"status": "cleared"})

# ════════════════════════════
# Reset demo data
# ════════════════════════════

@app.route("/api/sap/reset-demo", methods=["POST"])
def reset_demo():
    """Wipe all tables and re-seed demo data (for scenario testing)."""
    db = get_db()
    for tbl in ["material_master","vendor_master","purchase_orders","incoming_deliveries",
                "production_orders","bom_items","inspection_lots","goods_receipts",
                "goods_issues","scrap_confirmations","integration_log"]:
        db.execute(f"DELETE FROM {tbl}")
    db.commit()
    db.close()
    seed_demo_data()
    return jsonify({"status": "demo_reset", "message": "All tables cleared and re-seeded with demo data."})

# ═════════════════════════════════════════════════════════════════════════════
# Entry
# ═════════════════════════════════════════════════════════════════════════════

if __name__ == "__main__":
    init_db()
    seed_demo_data()
    port = int(os.environ.get("MOCK_SAP_PORT", 5055))
    print(f"[mock-sap] Starting on http://0.0.0.0:{port}")
    print(f"[mock-sap] API Key: {API_KEY}")
    print(f"[mock-sap] Dashboard: http://localhost:{port}/  (open mock-sap/index.html)")
    app.run(host="0.0.0.0", port=port, debug=True)
