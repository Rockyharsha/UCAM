/**
 * SAP Mock Server — OpenMES Integration Simulation
 * ─────────────────────────────────────────────────
 * Simulates SAP ECC 6.0 RFC/BAPI endpoints that OpenMES would call
 * in a real SAP integration. Also simulates SAP-PUSH events (SAP→MES).
 *
 * Endpoints cover: MM, PP, QM, PM, CO modules
 * Every call is logged with direction, latency, and payload.
 *
 * Start: node server.js
 * UI:    http://localhost:3333
 * Logs:  http://localhost:3333/api/call-log
 */

const express = require('express');
const cors    = require('cors');
const path    = require('path');

const app = express();
app.use(cors());
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

// ── In-memory call log ────────────────────────────────────────────────────────
let callLog    = [];
let callSeqId  = 0;

function logCall(direction, method, endpoint, body, response, latencyMs) {
  const entry = {
    id:        ++callSeqId,
    ts:        new Date().toISOString(),
    direction, // 'MES→SAP' | 'SAP→MES' | 'MES-INTERNAL'
    method,
    endpoint,
    body:      body   || null,
    response,
    latency:   latencyMs || (Math.floor(Math.random() * 180) + 40),
  };
  callLog.push(entry);
  return entry;
}

function fakeSapDelay() {
  return new Promise(r => setTimeout(r, Math.floor(Math.random() * 120) + 30));
}

// ─────────────────────────────────────────────────────────────────────────────
// CALL LOG ENDPOINTS
// ─────────────────────────────────────────────────────────────────────────────

app.get('/api/call-log', (req, res) => {
  const since = parseInt(req.query.since || '0');
  res.json(callLog.filter(c => c.id > since));
});

app.delete('/api/call-log', (req, res) => {
  callLog   = [];
  callSeqId = 0;
  res.json({ ok: true, message: 'Call log cleared' });
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP MM — MATERIAL MASTER
// ─────────────────────────────────────────────────────────────────────────────

app.get('/api/sap/material-master', async (req, res) => {
  await fakeSapDelay();
  const data = require('./sap-mock/material-master.json');
  const response = { total: data.materials.length, materials: data.materials.map(m => ({ matnr: m.matnr, maktx: m.maktx, mtart: m.mtart, meins: m.meins })) };
  logCall('MES→SAP', 'GET', '/api/sap/material-master', null, response);
  res.json(response);
});

app.get('/api/sap/material-master/:matnr', async (req, res) => {
  await fakeSapDelay();
  const data = require('./sap-mock/material-master.json');
  const mat = data.materials.find(m => m.matnr === req.params.matnr);
  if (!mat) { return res.status(404).json({ error: 'MATNR_NOT_FOUND', matnr: req.params.matnr }); }
  logCall('MES→SAP', 'GET', `/api/sap/material-master/${req.params.matnr}`, null, mat);
  res.json(mat);
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP PP — PRODUCTION ORDERS
// ─────────────────────────────────────────────────────────────────────────────

app.get('/api/sap/production-orders', async (req, res) => {
  await fakeSapDelay();
  const data = require('./sap-mock/production-orders.json');
  const response = { total: data.orders.length, orders: data.orders };
  logCall('MES→SAP', 'GET', '/api/sap/production-orders', null, response);
  res.json(response);
});

app.get('/api/sap/production-orders/:aufnr', async (req, res) => {
  await fakeSapDelay();
  const data  = require('./sap-mock/production-orders.json');
  const order = data.orders.find(o => o.aufnr === req.params.aufnr);
  if (!order) { return res.status(404).json({ error: 'ORDER_NOT_FOUND', aufnr: req.params.aufnr }); }
  logCall('MES→SAP', 'GET', `/api/sap/production-orders/${req.params.aufnr}`, null, order);
  res.json(order);
});

app.post('/api/sap/production-orders/:aufnr/status-update', async (req, res) => {
  await fakeSapDelay();
  const response = {
    aufnr:    req.params.aufnr,
    status:   'PREL',
    stat_txt: 'Released in MES',
    sysid:    'PRD',
    mandt:    '100',
    uzeit:    new Date().toISOString(),
    message:  'Production order status updated to PREL (MES Released)'
  };
  logCall('MES→SAP', 'POST', `/api/sap/production-orders/${req.params.aufnr}/status-update`, req.body, response);
  res.json(response);
});

app.post('/api/sap/production-orders/:aufnr/partial-confirmation', async (req, res) => {
  await fakeSapDelay();
  const confirmedQty  = req.body.qty || 0;
  const remainingQty  = 500 - confirmedQty;
  const response = {
    aufnr:        req.params.aufnr,
    rueck:        'PCNF-2024-' + Math.floor(Math.random() * 900000 + 100000),
    confirmed_qty: confirmedQty,
    remaining_qty: remainingQty,
    yield_qty:     req.body.yield_qty || confirmedQty,
    scrap_qty:     req.body.scrap_qty || 0,
    system_status: 'PCNF',
    message:      `Partial confirmation posted: ${confirmedQty} EA confirmed, ${remainingQty} remaining`
  };
  logCall('MES→SAP', 'POST', `/api/sap/production-orders/${req.params.aufnr}/partial-confirmation`, req.body, response);
  res.json(response);
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP MM — GOODS MOVEMENTS (MIGO)
// ─────────────────────────────────────────────────────────────────────────────

app.post('/api/sap/goods-movements', async (req, res) => {
  await fakeSapDelay();
  const bwartLabels = {
    '261': 'Issue to Production Order',
    '551': 'Scrap from Plant Stock',
    '101': 'Goods Receipt — Production',
    '201': 'Goods Issue to Cost Center',
  };
  const response = {
    mblnr:    'MAT-DOC-' + Math.floor(Math.random() * 9000000 + 1000000),
    mjahr:    new Date().getFullYear().toString(),
    budat:    new Date().toISOString().split('T')[0],
    cpudt:    new Date().toISOString().split('T')[0],
    bwart:    req.body.bwart || '261',
    bwart_txt: bwartLabels[req.body.bwart] || 'Goods Movement',
    message:  'Goods movement posted successfully'
  };
  logCall('MES→SAP', 'POST', '/api/sap/goods-movements', req.body, response);
  res.json(response);
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP QM — QUALITY NOTIFICATIONS
// ─────────────────────────────────────────────────────────────────────────────

app.get('/api/sap/quality-notifications', async (req, res) => {
  await fakeSapDelay();
  const data = require('./sap-mock/quality-notifications.json');
  logCall('MES→SAP', 'GET', '/api/sap/quality-notifications', null, { total: data.notifications.length, notifications: data.notifications });
  res.json({ total: data.notifications.length, notifications: data.notifications });
});

app.post('/api/sap/quality-notifications', async (req, res) => {
  await fakeSapDelay();
  const qnnum = 'QN-' + Math.floor(Math.random() * 900000 + 100000);
  const response = {
    qnnum,
    qmart:    req.body.type || 'Q1',
    qmdab:    new Date().toISOString().split('T')[0],
    matnr:    req.body.matnr,
    stat:     'OSNO',
    stat_txt: 'Outstanding / Notification Open',
    message:  `Quality notification ${qnnum} created in SAP QM`
  };
  logCall('MES→SAP', 'POST', '/api/sap/quality-notifications', req.body, response);
  res.json(response);
});

app.put('/api/sap/quality-notifications/:qnnum/usage-decision', async (req, res) => {
  await fakeSapDelay();
  const response = {
    qnnum:    req.params.qnnum,
    vdcod:    req.body.decision_code || 'A3',
    vdtxt:    req.body.decision_text || 'Rejected — Out of Specification',
    stat:     'NOCO',
    message:  'Usage decision posted — inspection lot closed'
  };
  logCall('MES→SAP', 'PUT', `/api/sap/quality-notifications/${req.params.qnnum}/usage-decision`, req.body, response);
  res.json(response);
});

app.put('/api/sap/quality-notifications/:qnnum/complete', async (req, res) => {
  await fakeSapDelay();
  const response = {
    qnnum:    req.params.qnnum,
    stat:     'NOCO',
    stat_txt: 'Notification Completed',
    message:  `Quality notification ${req.params.qnnum} completed and closed`
  };
  logCall('MES→SAP', 'PUT', `/api/sap/quality-notifications/${req.params.qnnum}/complete`, req.body, response);
  res.json(response);
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP QM — INSPECTION PLANS
// ─────────────────────────────────────────────────────────────────────────────

app.get('/api/sap/inspection-plans/:matnr', async (req, res) => {
  await fakeSapDelay();
  const response = {
    matnr:  req.params.matnr,
    plnnr:  'IP-' + req.params.matnr.slice(0, 8).toUpperCase(),
    werks:  'P001',
    characteristics: [
      { atnam: 'CU_THICKNESS',  atbez: 'Copper Thickness (µm)',    lower: '17.5', upper: '70',    unit: 'µm',  method: 'X-Ray Fluorescence' },
      { atnam: 'ISOLATION_RES', atbez: 'Isolation Resistance (MΩ)', lower: '50',   upper: null,    unit: 'MΩ',  method: 'Flying Probe BBT' },
      { atnam: 'BOW_TWIST',     atbez: 'Bow & Twist (%)',           lower: null,   upper: '0.75',  unit: '%',   method: 'Surface Plate Check' }
    ],
    sample_size:     5,
    sample_method:   'AQL Level II',
    message:         'Inspection plan loaded from SAP QM'
  };
  logCall('MES→SAP', 'GET', `/api/sap/inspection-plans/${req.params.matnr}`, null, response);
  res.json(response);
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP PM — PLANT MAINTENANCE NOTIFICATIONS
// ─────────────────────────────────────────────────────────────────────────────

app.post('/api/sap/pm-notifications', async (req, res) => {
  await fakeSapDelay();
  const notifno = 'PM-NOTIF-' + Math.floor(Math.random() * 90000 + 10000);
  const aufnr   = 'PM-ORD-'   + Math.floor(Math.random() * 900000 + 100000);
  const priorityLabels = { '1': 'Very High', '2': 'High', '3': 'Medium', '4': 'Low' };
  const response = {
    notifno,
    aufnr,
    priok:    req.body.priok || '2',
    priok_txt: priorityLabels[req.body.priok] || 'High',
    stat:     'OSNO',
    message:  `PM notification ${notifno} created. Maintenance order ${aufnr} auto-generated.`
  };
  logCall('MES→SAP', 'POST', '/api/sap/pm-notifications', req.body, response);
  res.json(response);
});

app.put('/api/sap/pm-notifications/:notifno/complete', async (req, res) => {
  await fakeSapDelay();
  const response = {
    notifno:  req.params.notifno,
    stat:     'NOCO',
    stat_txt: 'Notification Completed',
    actual_time_mins: req.body.actual_time_mins || 0,
    message:  `PM notification ${req.params.notifno} completed. Downtime posted to CO.`
  };
  logCall('MES→SAP', 'PUT', `/api/sap/pm-notifications/${req.params.notifno}/complete`, req.body, response);
  res.json(response);
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP PM — EMERGENCY MAINTENANCE ORDERS
// ─────────────────────────────────────────────────────────────────────────────

app.post('/api/sap/pm-orders/emergency', async (req, res) => {
  await fakeSapDelay();
  const aufnr = 'PM-EMER-' + Math.floor(Math.random() * 90000 + 10000);
  const response = {
    aufnr,
    autyp:    '30',
    auart:    'PM04',
    auart_txt:'Emergency Maintenance',
    priok:    '1',
    priok_txt:'Very High — Immediate Response',
    arbpl:    req.body.work_center || 'MAINT-GEN',
    spare_parts: [
      { matnr: 'RECT-THYRISTOR-100A', maktx: 'Thyristor Module 100A', menge: '2', meins: 'EA', lgort: 'MAINT-STORE', available: true },
      { matnr: 'RECT-FUSE-63A',       maktx: 'Main Fuse 63A',         menge: '4', meins: 'EA', lgort: 'MAINT-STORE', available: true },
      { matnr: 'RECT-COOLANT-5L',     maktx: 'Rectifier Coolant 5L',  menge: '1', meins: 'L',  lgort: 'MAINT-STORE', available: true }
    ],
    message: `Emergency PM order ${aufnr} created. Spare parts list auto-generated from equipment BOM.`
  };
  logCall('MES→SAP', 'POST', '/api/sap/pm-orders/emergency', req.body, response);
  res.json(response);
});

app.get('/api/sap/pm-orders/:aufnr/spare-parts', async (req, res) => {
  await fakeSapDelay();
  const response = {
    aufnr: req.params.aufnr,
    components: [
      { matnr: 'RECT-THYRISTOR-100A', maktx: 'Thyristor Module 100A', menge: 2, meins: 'EA', lgort: 'MAINT-STORE', stock_qty: 5 },
      { matnr: 'RECT-FUSE-63A',       maktx: 'Main Fuse 63A',         menge: 4, meins: 'EA', lgort: 'MAINT-STORE', stock_qty: 12 }
    ],
    message: 'Spare parts confirmed in MAINT-STORE'
  };
  logCall('MES→SAP', 'GET', `/api/sap/pm-orders/${req.params.aufnr}/spare-parts`, null, response);
  res.json(response);
});

app.post('/api/sap/pm-orders/:aufnr/completion', async (req, res) => {
  await fakeSapDelay();
  const response = {
    aufnr:       req.params.aufnr,
    stat:        'TECO',
    stat_txt:    'Technically Completed',
    labor_hours: req.body.labor_hours || 0,
    cost_posted: true,
    message:     `PM order ${req.params.aufnr} technically completed. Labor and material costs posted.`
  };
  logCall('MES→SAP', 'POST', `/api/sap/pm-orders/${req.params.aufnr}/completion`, req.body, response);
  res.json(response);
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP QM — BATCH MANAGEMENT
// ─────────────────────────────────────────────────────────────────────────────

app.post('/api/sap/batch-management/hold', async (req, res) => {
  await fakeSapDelay();
  const response = {
    batch:      req.body.batch || 'BATCH-UNKNOWN',
    matnr:      req.body.matnr,
    klart:      '023',
    restricted: true,
    stat:       'RESTRICTED',
    message:    `Batch ${req.body.batch} set to RESTRICTED (quality hold) in SAP batch management`
  };
  logCall('MES→SAP', 'POST', '/api/sap/batch-management/hold', req.body, response);
  res.json(response);
});

app.put('/api/sap/batch-management/:batch/release', async (req, res) => {
  await fakeSapDelay();
  const response = {
    batch:      req.params.batch,
    restricted: false,
    stat:       'UNRESTRICTED',
    message:    `Batch ${req.params.batch} released from quality hold. Unrestricted stock restored.`
  };
  logCall('MES→SAP', 'PUT', `/api/sap/batch-management/${req.params.batch}/release`, req.body, response);
  res.json(response);
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP CO — CONTROLLING / COST CENTERS
// ─────────────────────────────────────────────────────────────────────────────

app.get('/api/sap/cost-centers/rates', async (req, res) => {
  await fakeSapDelay();
  const response = {
    plant: 'P001',
    period: new Date().toISOString().slice(0, 7),
    rates: [
      { kostl: 'CC-PROD-001',    lstar: 'LABOR-STD',      kpein: 1, kmein: 'H', stprs: 450.00,  waers: 'INR', description: 'Standard Labor — Production' },
      { kostl: 'CC-MAINT-001',   lstar: 'MAINT-STD',      kpein: 1, kmein: 'H', stprs: 650.00,  waers: 'INR', description: 'Standard Labor — Maintenance' },
      { kostl: 'CC-PLATING-001', lstar: 'CHEM-STD',       kpein: 1, kmein: 'H', stprs: 280.00,  waers: 'INR', description: 'Chemical Processing — Plating' },
      { kostl: 'CC-PROD-001',    lstar: 'DOWNTIME-UNPLAN', kpein: 1, kmein: 'MIN', stprs: 9.70, waers: 'INR', description: 'Unplanned Downtime Cost per Minute' }
    ]
  };
  logCall('MES→SAP', 'GET', '/api/sap/cost-centers/rates', null, response);
  res.json(response);
});

app.post('/api/sap/cost-centers/activity-confirmation', async (req, res) => {
  await fakeSapDelay();
  const response = {
    docno:          'COCONF-' + Math.floor(Math.random() * 9000000 + 1000000),
    kostl:          req.body.kostl,
    lstar:          req.body.lstar,
    posted_quantity: req.body.quantity,
    posted_value:   req.body.value,
    waers:          'INR',
    message:        'Activity confirmation posted to SAP Controlling'
  };
  logCall('MES→SAP', 'POST', '/api/sap/cost-centers/activity-confirmation', req.body, response);
  res.json(response);
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP PLANT DATA
// ─────────────────────────────────────────────────────────────────────────────

app.get('/api/sap/plant-data', async (req, res) => {
  await fakeSapDelay();
  const data = require('./sap-mock/plant-data.json');
  logCall('MES→SAP', 'GET', '/api/sap/plant-data', null, data);
  res.json(data);
});

// ─────────────────────────────────────────────────────────────────────────────
// SAP→MES SIMULATION ENDPOINTS
// These simulate what SAP would PUSH into MES (webhook / RFC outbound calls).
// The scenario runner calls these to get realistic "incoming from SAP" payloads.
// ─────────────────────────────────────────────────────────────────────────────

app.get('/api/sap/simulate/goods-receipt/:matnr', async (req, res) => {
  await fakeSapDelay();
  const response = {
    event:    'GOODS_RECEIPT',
    mblnr:    'GR-' + Math.floor(Math.random() * 9000000 + 1000000),
    matnr:    req.params.matnr,
    maktx:    'CCL FR4 1.6mm 35µm Cu Double-Sided',
    menge:    500,
    meins:    'SHT',
    charg:    'BATCH-CCL-' + new Date().toISOString().slice(0, 10).replace(/-/g, ''),
    werks:    'P001',
    lgort:    'WH-RM-01',
    lieferant:'VENDOR-CCL-INDIA-01',
    qm_inspection_required: true,
    message:  'SAP MM goods receipt posted — MES QC inspection triggered'
  };
  logCall('SAP→MES', 'POST', '/mes-webhook/goods-receipt', null, response);
  res.json(response);
});

app.get('/api/sap/simulate/production-order-release/:aufnr', async (req, res) => {
  await fakeSapDelay();
  const data  = require('./sap-mock/production-orders.json');
  const order = data.orders.find(o => o.aufnr === req.params.aufnr) || data.orders[0];
  const response = { event: 'PRODUCTION_ORDER_RELEASE', ...order };
  logCall('SAP→MES', 'POST', '/mes-webhook/production-order-release', null, response);
  res.json(response);
});

app.get('/api/sap/simulate/corrective-action/:qnnum', async (req, res) => {
  await fakeSapDelay();
  const response = {
    event:        'CORRECTIVE_ACTION_ASSIGNED',
    qnnum:        req.params.qnnum,
    action_code:  'ADJUST-BATH-TEMP',
    action_text:  'Adjust bath temperature to target 45–50°C. Add chemistry replenishment as per SOP-CHEM-004. Take three consecutive readings before restart. Record in MES.',
    assigned_by:  'Process Engineer (SAP QM)',
    due_date:     new Date(Date.now() + 3600000).toISOString(),
    priority:     'HIGH'
  };
  logCall('SAP→MES', 'POST', '/mes-webhook/corrective-action', null, response);
  res.json(response);
});

// ─────────────────────────────────────────────────────────────────────────────
// START
// ─────────────────────────────────────────────────────────────────────────────

const PORT = 3333;
app.listen(PORT, () => {
  console.log('\n╔══════════════════════════════════════════════════════════╗');
  console.log('║         SAP Mock Server — OpenMES Integration Sim        ║');
  console.log('╠══════════════════════════════════════════════════════════╣');
  console.log(`║  Scenario Runner UI  →  http://localhost:${PORT}           ║`);
  console.log(`║  SAP Mock API Base   →  http://localhost:${PORT}/api/sap  ║`);
  console.log(`║  Call Log            →  http://localhost:${PORT}/api/call-log ║`);
  console.log('╠══════════════════════════════════════════════════════════╣');
  console.log('║  MES→SAP Endpoints:                                      ║');
  console.log('║   GET  /api/sap/material-master/:matnr                   ║');
  console.log('║   GET  /api/sap/production-orders/:aufnr                 ║');
  console.log('║   POST /api/sap/production-orders/:aufnr/status-update   ║');
  console.log('║   POST /api/sap/goods-movements                          ║');
  console.log('║   POST /api/sap/quality-notifications                    ║');
  console.log('║   PUT  /api/sap/quality-notifications/:id/usage-decision ║');
  console.log('║   POST /api/sap/pm-notifications                         ║');
  console.log('║   POST /api/sap/pm-orders/emergency                      ║');
  console.log('║   POST /api/sap/batch-management/hold                    ║');
  console.log('║   POST /api/sap/cost-centers/activity-confirmation       ║');
  console.log('╠══════════════════════════════════════════════════════════╣');
  console.log('║  SAP→MES Simulation Endpoints:                           ║');
  console.log('║   GET /api/sap/simulate/goods-receipt/:matnr             ║');
  console.log('║   GET /api/sap/simulate/production-order-release/:aufnr  ║');
  console.log('║   GET /api/sap/simulate/corrective-action/:qnnum         ║');
  console.log('╚══════════════════════════════════════════════════════════╝\n');
});
