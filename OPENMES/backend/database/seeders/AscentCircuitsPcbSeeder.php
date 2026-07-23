<?php

namespace Database\Seeders;

use App\Models\Area;
use App\Models\CustomFieldDefinition;
use App\Models\Line;
use App\Models\Material;
use App\Models\MaterialLot;
use App\Models\MaterialType;
use App\Models\PersonnelClass;
use App\Models\ProcessSegment;
use App\Models\ProcessTemplate;
use App\Models\ProductType;
use App\Models\Shift;
use App\Models\Site;
use App\Models\Skill;
use App\Models\User;
use App\Models\WorkOrder;
use App\Models\Workstation;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Schema;
use Spatie\Permission\Models\Role;

/**
 * Ascent Circuits PCB Manufacturing — Full MES Configuration Seeder
 *
 * Based on factory visit report (PCB manufac report.pdf).
 * Seeds the complete PCB fabrication workflow into OpenMES:
 *   - 14 Production Lines (PCB fab stages)
 *   - Workstations per line (machines at each stage)
 *   - PCB Product Types (layer count families)
 *   - Process Templates with detailed operator steps
 *   - PCB-specific Issue / Andon defect types
 *   - 3 Shifts (morning / afternoon / night)
 *   - Raw Materials (CCL, chemicals, consumables) + lots
 *   - ISA-95 Site → Area hierarchy
 *   - PCB Skills & Personnel Classes
 *   - Custom Work Order fields (JTR / traveller card data)
 *   - Demo users (supervisor, QC inspector, operators per stage)
 *   - Demo Work Orders for visual testing
 *
 * Run with:
 *   docker compose exec backend php artisan db:seed --class=AscentCircuitsPcbSeeder
 */
class AscentCircuitsPcbSeeder extends Seeder
{
    public function run(): void
    {
        $this->command->info('🔧 Ascent Circuits PCB Seeder — starting...');

        $this->seedIssueTypes();
        $lines        = $this->seedLines();
        $workstations = $this->seedWorkstations($lines);
        $productTypes = $this->seedProductTypes();
        $this->seedProcessTemplates($productTypes, $workstations);
        $this->seedShifts($lines);
        $materials = $this->seedMaterials();
        $this->seedMaterialLots($materials);
        $this->seedISA95Hierarchy($lines);
        $this->seedSkillsAndPersonnelClasses();
        $this->seedProcessSegments();
        $this->seedCustomFields();
        $users = $this->seedUsers($lines);
        $this->seedDemoWorkOrders($productTypes, $lines);

        $this->command->info('✅ Ascent Circuits PCB Seeder — complete!');
        $this->command->newLine();
        $this->command->info('   Login: admin  /  Password: (set in .env ADMIN_PASSWORD)');
        $this->command->info('   Demo Supervisor: pcb.supervisor@ascent.local  / Sup3rvisor!');
        $this->command->info('   Demo Operator:   cnc.operator@ascent.local    / Operat0r!');
    }

    // ══════════════════════════════════════════════════════════════════
    // ISSUE / ANDON TYPES — PCB-specific defect categories
    // ══════════════════════════════════════════════════════════════════

    private function seedIssueTypes(): void
    {
        $this->command->info('  → Issue / Andon types...');

        $types = [
            // ── Electrical defects ──────────────────────────────────────────
            ['code' => 'PCB_SHORT',           'name' => 'Short Circuit',                        'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'PCB_OPEN',            'name' => 'Open Circuit',                         'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'PCB_ISOLATION_FAIL',  'name' => 'Isolation Test Failure (BBT)',          'severity' => 'CRITICAL', 'is_blocking' => true],

            // ── Drilling defects ────────────────────────────────────────────
            ['code' => 'DRILL_BREAKAGE',      'name' => 'Drill Bit Breakage',                   'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'DRILL_MISALIGN',      'name' => 'Drill Misalignment / Misregistration',  'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'DRILL_MISSING_HOLES', 'name' => 'Missing / Extra Holes',                'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'DRILL_BURR',          'name' => 'Hole Burr / Rough Wall',               'severity' => 'MEDIUM',   'is_blocking' => false],
            ['code' => 'DRILL_TOOL_LIFE',     'name' => 'Drill Tool Life Exceeded',             'severity' => 'HIGH',     'is_blocking' => true],

            // ── Photo printing / imaging defects ────────────────────────────
            ['code' => 'IMG_OPEN',            'name' => 'Imaged Open (Missing Cu)',             'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'IMG_SHORT',           'name' => 'Imaged Short (Cu Bridge)',             'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'IMG_PINHOLE',         'name' => 'Pinhole in Copper',                    'severity' => 'MEDIUM',   'is_blocking' => false],
            ['code' => 'IMG_MISREG',          'name' => 'Layer Misregistration',                'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'IMG_UNDERCUT',        'name' => 'Trace Undercut (Over-etch)',           'severity' => 'MEDIUM',   'is_blocking' => false],
            ['code' => 'IMG_FILM_DEFECT',     'name' => 'Artwork / Photo Film Defect',          'severity' => 'HIGH',     'is_blocking' => true],

            // ── Plating / PTH defects ───────────────────────────────────────
            ['code' => 'PLATING_VOID',        'name' => 'Plating Void in Hole Wall',            'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'PLATING_THIN',        'name' => 'Cu Thickness Below IPC Spec',          'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'PLATING_NODULE',      'name' => 'Plating Nodule / Surface Roughness',   'severity' => 'MEDIUM',   'is_blocking' => false],
            ['code' => 'PTH_INCOMPLETE',      'name' => 'Incomplete PTH / BH Metallisation',    'severity' => 'CRITICAL', 'is_blocking' => true],

            // ── Solder mask (PISM) defects ──────────────────────────────────
            ['code' => 'SM_PEEL',             'name' => 'Solder Mask Peeling',                  'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'SM_BUBBLE_CLOT',      'name' => 'SM Bubble / Clot (Gas Entrapment)',    'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'SM_OXIDATION',        'name' => 'Solder Mask Oxidation / Discolouration','severity' => 'MEDIUM',  'is_blocking' => false],
            ['code' => 'SM_MISALIGN',         'name' => 'SM Misalignment (Pad Coverage)',        'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'SM_PINHOLE',          'name' => 'SM Pinhole / Void',                    'severity' => 'MEDIUM',   'is_blocking' => false],
            ['code' => 'SM_UNEVEN',           'name' => 'Uneven Solder Mask Coverage',          'severity' => 'MEDIUM',   'is_blocking' => false],

            // ── Surface finish defects ──────────────────────────────────────
            ['code' => 'SF_DEWETTING',        'name' => 'Dewetting (Surface Finish Failure)',   'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'SF_BLACK_PAD',        'name' => 'Black Pad — ENIG Hyper-Corrosion',     'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'SF_BARE_CU',          'name' => 'Bare Copper (No Surface Finish)',       'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'SF_THICKNESS_OOS',    'name' => 'Surface Finish Thickness Out of Spec', 'severity' => 'HIGH',     'is_blocking' => true],

            // ── Legend / silkscreen defects ──────────────────────────────────
            ['code' => 'LEG_SMEAR',           'name' => 'Legend Smear / Ink Bleed',             'severity' => 'MEDIUM',   'is_blocking' => false],
            ['code' => 'LEG_MISSING',         'name' => 'Missing / Incomplete Legend Text',      'severity' => 'LOW',      'is_blocking' => false],
            ['code' => 'LEG_MISALIGN',        'name' => 'Legend Misalignment',                  'severity' => 'MEDIUM',   'is_blocking' => false],

            // ── Dimensional / mechanical defects ────────────────────────────
            ['code' => 'DIM_WARP_TWIST',      'name' => 'Board Warp / Twist Out of Tolerance',  'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'DIM_ROUTING',         'name' => 'Routing / Profile Dimension Error',    'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'DIM_DELAMINATION',    'name' => 'Delamination / Layer Separation',      'severity' => 'CRITICAL', 'is_blocking' => true],

            // ── Process / operational issues ────────────────────────────────
            ['code' => 'MACHINE_BREAKDOWN',   'name' => 'Machine Breakdown',                    'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'CHEMISTRY_OOS',       'name' => 'Chemistry Out of Control Limits',      'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'MATERIAL_SHORTAGE',   'name' => 'Material Shortage (CCL / Chemical)',   'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'GERBER_MISMATCH',     'name' => 'Gerber / CNC Program Mismatch',        'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'POKA_YOKE_FAIL',      'name' => 'POKA YOKE Checklist Failure',          'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'QUALITY_HOLD',        'name' => 'Engineering Quality Hold',             'severity' => 'CRITICAL', 'is_blocking' => true],

            // ── Plating machine alarms (OPC-UA / PLC signals) ───────────────
            ['code' => 'PLATE_RECTIFIER_OVERHEAT',  'name' => 'Rectifier Overheat Alert',               'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'PLATE_WATER_LEVEL_LOW',     'name' => 'Plating Bath Water Level Low',            'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'PLATE_TEMP_OOS',            'name' => 'Bath Temperature Out of Spec',            'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'PLATE_NOZZLE_BLOCK',        'name' => 'Spray Nozzle Blocked (Uneven Strip)',     'severity' => 'MEDIUM',   'is_blocking' => false],
            ['code' => 'PLATE_CU_THICKNESS_OOS',    'name' => 'Plated Cu Thickness Below IPC Spec',      'severity' => 'HIGH',     'is_blocking' => true],
            ['code' => 'PLATE_LINE_SPEED_MISMATCH', 'name' => 'SES Line Speed Mismatch vs Recipe',       'severity' => 'HIGH',     'is_blocking' => true],

            // ── BBT machine alarms ──────────────────────────────────────────
            ['code' => 'BBT_TEST_PROG_MISMATCH',   'name' => 'BBT Test Program / Gerber Mismatch',      'severity' => 'CRITICAL', 'is_blocking' => true],
            ['code' => 'BBT_PROBE_FAILURE',        'name' => 'BBT Probe Head Failure / Contact Error',  'severity' => 'HIGH',     'is_blocking' => true],
        ];

        foreach ($types as $type) {
            DB::table('issue_types')->updateOrInsert(
                ['code' => $type['code']],
                array_merge($type, ['is_active' => true])
            );
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // LINES — PCB Fabrication Stages
    // ══════════════════════════════════════════════════════════════════

    private function seedLines(): array
    {
        $this->command->info('  → Production lines (fab stages)...');

        $defs = [
            ['code' => 'MAT-CUT',   'name' => 'Material Cutting',         'description' => 'CCL sheet cutting to panel size + deburring. Manual scale cutter and automatic chainsaw-type machine.'],
            ['code' => 'CNC-DRL',   'name' => 'CNC Drilling',             'description' => 'CNC mechanical, X-ray, and laser drilling. Includes hole-checker verification and POKA YOKE checklist.'],
            ['code' => 'DESMEAR',   'name' => 'Desmear',                  'description' => 'Chemical removal of epoxy smear from drilled hole walls. Sweller → Permanganate → Neutraliser process.'],
            ['code' => 'PTH-BH',    'name' => 'PTH / Black Hole',         'description' => 'Hole wall metallisation — electroless/electrolytic PTH or Black Hole carbon coating. Makes vias conductive.'],
            ['code' => 'IL-PHOTO',  'name' => 'Inner Layer Photo Print',  'description' => 'Inner layer imaging: dry film lamination, UV exposure (negative film), DES (Develop-Etch-Strip). Clean room process.'],
            ['code' => 'IL-AOI',    'name' => 'Inner Layer AOI',          'description' => 'Automated Optical Inspection of inner copper layers post-DES. RGB-based short/open detection.'],
            ['code' => 'LAMINATE',  'name' => 'Lamination / Pressing',    'description' => 'Inner layer stack + pre-preg pressing to form multilayer panel. Temperature and pressure controlled press cycle.'],
            ['code' => 'OL-PHOTO',  'name' => 'Outer Layer Photo Print',  'description' => 'Outer layer imaging: panel or pattern plating route. Cu + Sn plating, SES strip. Positive/negative film.'],
            ['code' => 'OL-AOI',    'name' => 'Outer Layer AOI',          'description' => 'Automated Optical Inspection of outer copper layers after OL etch/strip. Checks shorts, opens, spacing.'],
            ['code' => 'PISM',      'name' => 'Solder Mask (PISM)',       'description' => 'Photo-imageable solder mask application, pre-cure, exposure, development, final curing 60–150°C.'],
            ['code' => 'LEGEND',    'name' => 'Legend / Silkscreen Print', 'description' => 'Component reference marking using inkjet (Tztek/automated) or thermal printing. Clean room, 21–22°C.'],
            ['code' => 'SF-FINISH', 'name' => 'Surface Finish',           'description' => 'Final metallic protection: ENIG (Ni 3–6µm, Au 0.04–0.12µm), OSP, HASL LF (270°C), Immersion Tin.'],
            ['code' => 'CNC-ROUTE', 'name' => 'CNC Routing / V-Score',   'description' => 'Board profile routing and V-scoring for panel singulation.'],
            ['code' => 'BBT',       'name' => 'Bare Board Test (BBT)',    'description' => 'Electrical test — flying probe or bed-of-nails. 100% continuity and isolation verification.'],
            ['code' => 'FQC-PACK',  'name' => 'Final QC & Packing',       'description' => 'Final visual, dimensional, bow/twist inspection. Vacuum packing with moisture barrier and JTR label.'],
        ];

        $result = [];
        foreach ($defs as $def) {
            $line = Line::updateOrCreate(
                ['code' => $def['code']],
                array_merge($def, ['is_active' => true])
            );
            $result[$def['code']] = $line;
        }

        return $result;
    }

    // ══════════════════════════════════════════════════════════════════
    // WORKSTATIONS — Machines at each stage
    // ══════════════════════════════════════════════════════════════════

    private function seedWorkstations(array $lines): array
    {
        $this->command->info('  → Workstations (machines)...');

        $defs = [
            // Material Cutting
            ['line' => 'MAT-CUT',   'code' => 'CUT-MAN-1',   'name' => 'Manual Scale Cutter #1',         'type' => 'manual_cutter'],
            ['line' => 'MAT-CUT',   'code' => 'CUT-AUTO-1',  'name' => 'Automatic Chainsaw Cutter #1',   'type' => 'auto_cutter'],
            ['line' => 'MAT-CUT',   'code' => 'DEBUR-1',     'name' => 'Deburring Machine #1',           'type' => 'deburrer'],

            // CNC Drilling
            ['line' => 'CNC-DRL',   'code' => 'DRL-CNC-1',   'name' => 'CNC Drill Machine #1',           'type' => 'cnc_drill'],
            ['line' => 'CNC-DRL',   'code' => 'DRL-CNC-2',   'name' => 'CNC Drill Machine #2',           'type' => 'cnc_drill'],
            ['line' => 'CNC-DRL',   'code' => 'DRL-XRAY-1',  'name' => 'X-Ray Drill (Ant 900XP2B)',       'type' => 'xray_drill'],
            ['line' => 'CNC-DRL',   'code' => 'DRL-LASER-1', 'name' => 'Laser Drill #1',                 'type' => 'laser_drill'],
            ['line' => 'CNC-DRL',   'code' => 'HOLE-CHK-1',  'name' => 'Hole Checker Machine',           'type' => 'hole_checker'],

            // Desmear
            ['line' => 'DESMEAR',   'code' => 'DSM-LINE-1',  'name' => 'Desmear Chemical Line #1',       'type' => 'chemical_line'],

            // PTH / Black Hole
            ['line' => 'PTH-BH',    'code' => 'PTH-LINE-1',  'name' => 'PTH / Black Hole Line #1',       'type' => 'plating_line'],

            // Inner Layer Photo Printing
            ['line' => 'IL-PHOTO',  'code' => 'IL-LAM-1',    'name' => 'IL Dry Film Laminator #1',       'type' => 'laminator'],
            ['line' => 'IL-PHOTO',  'code' => 'IL-EXP-1',    'name' => 'IL UV Exposure Machine #1',      'type' => 'exposure'],
            ['line' => 'IL-PHOTO',  'code' => 'IL-DES-1',    'name' => 'IL DES Line (Dev-Etch-Strip)',    'type' => 'des_line'],

            // Inner Layer AOI
            ['line' => 'IL-AOI',    'code' => 'IL-AOI-1',    'name' => 'IL AOI Machine #1',              'type' => 'aoi'],
            ['line' => 'IL-AOI',    'code' => 'IL-AOI-2',    'name' => 'IL AOI Machine #2',              'type' => 'aoi'],

            // Lamination / Pressing
            ['line' => 'LAMINATE',  'code' => 'PRESS-1',     'name' => 'Multilayer Press #1',            'type' => 'laminate_press'],
            ['line' => 'LAMINATE',  'code' => 'PRESS-2',     'name' => 'Multilayer Press #2',            'type' => 'laminate_press'],

            // Outer Layer Photo Printing
            ['line' => 'OL-PHOTO',  'code' => 'OL-LAM-1',    'name' => 'OL Dry Film Laminator #1',       'type' => 'laminator'],
            ['line' => 'OL-PHOTO',  'code' => 'OL-EXP-1',    'name' => 'OL UV Exposure Machine #1',      'type' => 'exposure'],
            ['line' => 'OL-PHOTO',  'code' => 'OL-PLATE-1',  'name' => 'Cu/Sn Plating Line #1',          'type' => 'plating_line'],
            ['line' => 'OL-PHOTO',  'code' => 'OL-SES-1',    'name' => 'OL SES Line (Strip-Etch-Strip)', 'type' => 'ses_line'],

            // Outer Layer AOI
            ['line' => 'OL-AOI',    'code' => 'OL-AOI-1',    'name' => 'OL AOI Machine #1',              'type' => 'aoi'],

            // Solder Mask
            ['line' => 'PISM',      'code' => 'SM-COAT-1',   'name' => 'SM Vertical Coater #1',          'type' => 'sm_coater'],
            ['line' => 'PISM',      'code' => 'SM-EXP-1',    'name' => 'SM UV Exposure Machine #1',      'type' => 'exposure'],
            ['line' => 'PISM',      'code' => 'SM-DEV-1',    'name' => 'SM Developer Machine #1',        'type' => 'developer'],
            ['line' => 'PISM',      'code' => 'SM-CURE-1',   'name' => 'SM Curing Oven #1 (60–150°C)',   'type' => 'curing_oven'],

            // Legend Printing
            ['line' => 'LEGEND',    'code' => 'LEG-INK-1',   'name' => 'Inkjet Legend Printer (Tztek)',   'type' => 'inkjet_printer'],
            ['line' => 'LEGEND',    'code' => 'LEG-UV-1',    'name' => 'UV Curing Unit for Legend',       'type' => 'uv_curer'],

            // Surface Finish
            ['line' => 'SF-FINISH', 'code' => 'ENIG-LINE-1', 'name' => 'ENIG Line (Ni + Immersion Au)',  'type' => 'enig_line'],
            ['line' => 'SF-FINISH', 'code' => 'OSP-LINE-1',  'name' => 'OSP Line',                       'type' => 'osp_line'],
            ['line' => 'SF-FINISH', 'code' => 'HASL-LINE-1', 'name' => 'LF-HASL Line (270°C)',           'type' => 'hasl_line'],
            ['line' => 'SF-FINISH', 'code' => 'IMT-LINE-1',  'name' => 'Immersion Tin Line',             'type' => 'imm_tin_line'],

            // Plating Sub-Stations (detail breakdown of the plating line)
            // Flight bar conveyor moves PCB panels through the bath sequence
            ['line' => 'OL-PHOTO',  'code' => 'PLATE-FLIGHT-1', 'name' => 'Flight Bar / Conveyor System',          'type' => 'conveyor'],
            // Copper plating bath — electrolytic Cu deposition (acid copper sulfate)
            ['line' => 'OL-PHOTO',  'code' => 'PLATE-BATH-CU',  'name' => 'Copper Plating Bath',                   'type' => 'plating_bath'],
            // Rectifier drives the electrolytic reaction; PCB = cathode, Cu balls = anode
            ['line' => 'OL-PHOTO',  'code' => 'PLATE-RECT-1',   'name' => 'Rectifier Unit #1 (Cu Plating)',        'type' => 'rectifier'],
            // Ice bath cools the heated plating water to prevent rectifier overheating
            ['line' => 'OL-PHOTO',  'code' => 'PLATE-ICE-1',    'name' => 'Ice Bath Cooler (Rectifier Cooling)',   'type' => 'cooling_unit'],
            // Tin plating bath — Sn deposited as etch resist over Cu tracks (pattern plating)
            ['line' => 'OL-PHOTO',  'code' => 'PLATE-BATH-SN',  'name' => 'Tin Plating Bath (Etch Resist)',        'type' => 'plating_bath'],
            // SES — Strip, Etch, Strip sequence after plating
            ['line' => 'OL-PHOTO',  'code' => 'SES-STRIP1',     'name' => 'SES Strip Line #1 (DFPR Strip)',        'type' => 'chemical_line'],
            ['line' => 'OL-PHOTO',  'code' => 'SES-ETCH-1',     'name' => 'SES Etch Line (Ammoniacal / CuCl2)',   'type' => 'chemical_line'],
            // 2nd strip: removes Sn etch resist (pattern plating only; panel plating uses DES)
            ['line' => 'OL-PHOTO',  'code' => 'SES-STRIP2',     'name' => 'SES Strip Line #2 (Tin Strip)',         'type' => 'chemical_line'],

            // CNC Routing
            ['line' => 'CNC-ROUTE', 'code' => 'ROUTE-1',     'name' => 'CNC Router #1',                  'type' => 'cnc_router'],
            ['line' => 'CNC-ROUTE', 'code' => 'VSCORE-1',    'name' => 'V-Score Machine #1',             'type' => 'vscore'],

            // BBT — all 3 machines now seeded (old plant: MachoVision + MU2000R; new plant: EMX6151)
            ['line' => 'BBT',       'code' => 'BBT-EMX-1',   'name' => 'EMX6151 Auto Flying Probe (New Plant)', 'type' => 'flying_probe'],
            ['line' => 'BBT',       'code' => 'BBT-MACHO-1', 'name' => 'MachoVision Flying Probe',              'type' => 'flying_probe'],
            ['line' => 'BBT',       'code' => 'BBT-MU2K-1',  'name' => 'MU2000R Flying Probe',                  'type' => 'flying_probe'],

            // FQC & Packing
            ['line' => 'FQC-PACK',  'code' => 'FQC-STN-1',   'name' => 'FQC Inspection Station #1',      'type' => 'inspection_station'],
            ['line' => 'FQC-PACK',  'code' => 'FQC-STN-2',   'name' => 'FQC Inspection Station #2',      'type' => 'inspection_station'],
            ['line' => 'FQC-PACK',  'code' => 'PACK-STN-1',  'name' => 'Packing Station #1',             'type' => 'packing'],
        ];

        $result = [];
        foreach ($defs as $def) {
            $ws = Workstation::updateOrCreate(
                ['code' => $def['code']],
                [
                    'line_id'          => $lines[$def['line']]->id,
                    'name'             => $def['name'],
                    'workstation_type' => $def['type'],
                    'is_active'        => true,
                ]
            );
            $result[$def['code']] = $ws;
        }

        return $result;
    }

    // ══════════════════════════════════════════════════════════════════
    // PRODUCT TYPES — PCB families by layer count
    // ══════════════════════════════════════════════════════════════════

    private function seedProductTypes(): array
    {
        $this->command->info('  → PCB product types...');

        $defs = [
            ['code' => 'PCB-1L',    'name' => 'Single-Layer PCB (1L)',    'description' => 'Single-sided FR-4 CCL board. Copper on one side only.',                        'unit' => 'panels'],
            ['code' => 'PCB-2L',    'name' => 'Double-Sided PCB (2L)',    'description' => 'Double-sided FR-4 board. PTH interconnects between layers.',                    'unit' => 'panels'],
            ['code' => 'PCB-4L',    'name' => '4-Layer PCB',              'description' => 'Standard 4-layer stackup. 2 inner layers laminated with pre-preg.',             'unit' => 'panels'],
            ['code' => 'PCB-6L',    'name' => '6-Layer PCB',              'description' => '6-layer stackup for higher density designs.',                                   'unit' => 'panels'],
            ['code' => 'PCB-8L',    'name' => '8-Layer PCB',              'description' => '8-layer stackup. Multiple press cycles required.',                              'unit' => 'panels'],
            ['code' => 'PCB-HDI',   'name' => 'HDI PCB (Microvias)',      'description' => 'High Density Interconnect with laser-drilled microvias. ≤0.1mm via.',           'unit' => 'panels'],
            ['code' => 'PCB-FLEX',  'name' => 'Flexible PCB',             'description' => 'Polyimide-based flexible circuit board.',                                       'unit' => 'panels'],
            ['code' => 'PCB-RFLEX', 'name' => 'Rigid-Flex PCB',          'description' => 'Combined rigid FR-4 and flexible polyimide sections in one board.',              'unit' => 'panels'],
        ];

        $result = [];
        foreach ($defs as $def) {
            $pt = ProductType::updateOrCreate(
                ['code' => $def['code']],
                [
                    'name'            => $def['name'],
                    'description'     => $def['description'],
                    'unit_of_measure' => $def['unit'],
                    'is_active'       => true,
                ]
            );
            $result[$def['code']] = $pt;
        }

        return $result;
    }

    // ══════════════════════════════════════════════════════════════════
    // PROCESS TEMPLATES — Step-by-step operator checklists per PCB type
    // ══════════════════════════════════════════════════════════════════

    private function seedProcessTemplates(array $pt, array $ws): void
    {
        $this->command->info('  → Process templates (operator step checklists)...');

        // ── 4-Layer PCB — Full Process Flow ──────────────────────────────────
        $this->createTemplate($pt['PCB-4L'], '4-Layer PCB — Standard Fabrication Flow', [
            // [step, name, instruction, duration_min, workstation_code]
            [1,  'JTR Verification',
                "Receive JTR (Travelling Guide Sheet) from production planning.\n" .
                "✅ Verify: Part No., SAP No., Lot No., Layer count (must be 4), Panel size, Pre-preg type, Copper weight.\n" .
                "✅ Confirm Gerber study data matches JTR specifications.\n" .
                "❌ DO NOT proceed if any JTR field is missing or mismatched — raise GERBER_MISMATCH issue.",
                10, null],

            [2,  'Material Cutting',
                "Retrieve CCL (FR-4) lot from store. Record lot number on JTR.\n" .
                "✅ POKA YOKE: Check sheet size against JTR. Set machine to correct panel dimensions.\n" .
                "1. Manual scale cutter — rough cut to approximate size.\n" .
                "2. Automatic chainsaw cutter — precision cut to ±0.5mm tolerance.\n" .
                "3. Deburring: round corners, remove epoxy feathers from all edges.\n" .
                "✅ Record: panels cut, CCL lot no., any rejects (note reason).",
                30, $ws['CUT-AUTO-1'] ?? null],

            [3,  'CNC Drilling',
                "Load CNC program (G-code/M-code) from ME department (USB or WLAN).\n" .
                "✅ POKA YOKE checklist BEFORE drilling:\n" .
                "  • Verify program file name vs. JTR part number\n" .
                "  • Mount correct backboard (melamine-coated wood) below panel\n" .
                "  • Check X-ray drill: 3 mount holes, pad center reference (100µm)\n" .
                "  • Confirm regrind level of each drill bit — do not exceed hole count limit\n" .
                "  • Verify drill bit sizes vs. JTR hole table\n" .
                "Drill all holes: Via holes, PTH, Buried (if any).\n" .
                "Run hole-checker machine → compare count to CNC program.\n" .
                "✅ Record: panels drilled, bit regrind levels used, hole checker result.",
                60, $ws['DRL-CNC-1'] ?? null],

            [4,  'Desmear',
                "Load panels into desmear chemical line.\n" .
                "Sequence: Water rinse → Sweller (soften epoxy) → Permanganate (etch epoxy) → Neutraliser → Rinse.\n" .
                "✅ Before loading: verify chemistry parameters are within limits (pH, temperature, concentration).\n" .
                "✅ Monitor conveyor speed per SOP.\n" .
                "✅ Visual check hole wall cleanliness on sample panel after desmear.",
                45, $ws['DSM-LINE-1'] ?? null],

            [5,  'PTH / Black Hole Metallisation',
                "Load panels into PTH or Black Hole line to make hole walls conductive.\n" .
                "Black Hole sequence: Load → Pre-etch → Rinse → Cleaner → BH1 → Air blow → Dryer → BH2 → Micro-etch → Anti-tarnish → Unload.\n" .
                "✅ Auto-dosing: 1 panel = 0.2 sq.m — verify dosing system is active.\n" .
                "✅ Chemistry check: record gr/L and mS/cm in lab log every 2 hours.\n" .
                "✅ Backlight test or continuity sample check on completed panels.",
                60, $ws['PTH-LINE-1'] ?? null],

            [6,  'Inner Layer Photo Printing — Clean Room Entry',
                "Enter clean room (21–22°C, controlled humidity).\n" .
                "✅ Gown up per clean room protocol before entry.\n" .
                "Pre-clean sequence: Cleaner → Rinse → Pre-dip → Micro-etch (1µm Cu removed) → Rinse → Acid rinse → Dryer.\n" .
                "Laminate DFPR (dry film photo resist) on both sides under heat + pressure.\n" .
                "✅ Record laminator temperature, pressure, and speed.",
                30, $ws['IL-LAM-1'] ?? null],

            [7,  'Inner Layer UV Exposure',
                "Load artwork film (negative film) aligned to panel.\n" .
                "✅ Check artwork film for dust, scratches, pinholes before mounting.\n" .
                "Expose using UV light — blue areas (polymerised/hardened) = circuit area.\n" .
                "✅ Record exposure energy (mJ/cm²).\n" .
                "✅ After exposure: confirm panel shows blue (hardened) and grey (un-polymerised) zones correctly.",
                20, $ws['IL-EXP-1'] ?? null],

            [8,  'Inner Layer DES — Develop, Etch, Strip',
                "Run panels through IL DES automated line.\n" .
                "1. Developer: 1% sodium carbonate — removes grey (un-polymerised) resist → exposes bare Cu where circuit is NOT needed.\n" .
                "2. Etcher: etches away exposed bare Cu (yellow areas after etch).\n" .
                "3. Stripper: removes remaining blue (hardened) resist → reveals clean Cu traces.\n" .
                "✅ Monitor conveyor speed, solution temperature and pH.\n" .
                "✅ Visual check on first panel: grey gone, traces clean, no bridging.",
                40, $ws['IL-DES-1'] ?? null],

            [9,  'Inner Layer AOI',
                "Load panels into IL AOI machine.\n" .
                "AOI uses RGB light reflection to detect defects on inner copper layers.\n" .
                "✅ Any flagged defect must be verified by operator under magnification.\n" .
                "Disposition: PASS / REWORK / REJECT.\n" .
                "✅ Record: panels inspected, defect count, defect codes (IMG_OPEN, IMG_SHORT, IMG_MISREG, IMG_PINHOLE).\n" .
                "❌ REJECT boards with opens, shorts, or misregistration beyond tolerance.",
                30, $ws['IL-AOI-1'] ?? null],

            [10, 'Lamination — Press Inner Layers to Multilayer',
                "Stack inner layers with pre-preg sheets per JTR stackup specification.\n" .
                "✅ Verify pre-preg type and number of sheets vs. JTR.\n" .
                "Load stack into press. Run press cycle per temperature/pressure profile.\n" .
                "✅ Record: press cycle time, peak temperature (°C), pressure (bar), Tg check.\n" .
                "✅ After pressing: measure finished panel thickness — must be within ±10% of JTR target.",
                120, $ws['PRESS-1'] ?? null],

            [11, 'Outer Layer Photo Printing — Clean Room',
                "Pre-clean, DFPR laminate outer layers (positive film — pattern plating route).\n" .
                "Laminate resist on both outer surfaces.\n" .
                "Expose: UV light polymerises areas where Cu is NOT needed (positive film logic).\n" .
                "Develop: remove un-polymerised resist → exposes tracks, pads, and via rings.\n" .
                "✅ Record laminator and exposure parameters.",
                40, $ws['OL-LAM-1'] ?? null],

            [12, 'Plating — Recipe Load, Cu Plating & Sn Etch Resist',
                "━━━ BEFORE LOADING PANELS ━━━\n" .
                "✅ Scan JTR barcode — MES auto-loads recipe for this part number.\n" .
                "✅ Verify recipe on HMI matches MES parameters:\n" .
                "   • Target Cu thickness: 25µm hole wall (IPC-6012 Class 2 min)\n" .
                "   • Current density: as per recipe (A/dm²) — record in \"Rectifier Current (A)\" field\n" .
                "   • Bath temperature: 20–30°C — record in \"Bath Temp Actual (°C)\" field\n" .
                "   • Plating area (m²): calculated by MES from panel size — confirm in \"Panel Plating Area\" field\n" .
                "\n━━━ LINE SPEED CALCULATION (SES) ━━━\n" .
                "✅ MES calculates SES roller speed from JTR base Cu + plating addition:\n" .
                "   Base Cu 18µm + 30µm plating = 48µm total → faster roller (less etch time needed)\n" .
                "   Base Cu 35µm + 30µm plating = 65µm total\n" .
                "   Base Cu 70µm + 30µm plating = 100µm total → slower roller\n" .
                "   Base Cu 105µm + 30µm plating = 135µm total → slowest roller\n" .
                "✅ Confirm SES line speed on HMI matches \"SES Line Speed (m/min)\" field in MES.\n" .
                "❌ MISMATCH → raise PLATE_LINE_SPEED_MISMATCH issue immediately — DO NOT run SES.\n" .
                "\n━━━ RECTIFIER & BATH MONITORING ━━━\n" .
                "✅ Monitor during plating: bath_temp, rectifier current, water level (OPC-UA → MES dashboard).\n" .
                "✅ If bath temp >30°C → check ice bath cooler is running. If >35°C → PLATE_RECTIFIER_OVERHEAT alarm.\n" .
                "✅ If water level LOW alarm → open supply valve (automatic air-piston valve) or manual fill.\n" .
                "\n━━━ COPPER PLATING ━━━\n" .
                "Load panels onto flight bar. Run Cu plating per recipe time — record \"Actual Plating Time (min)\".\n" .
                "✅ After Cu plating: measure Cu thickness on sample via XRF or cross-section — record in MES.\n" .
                "   Pass: ≥25µm in hole wall (IPC-6012 Class 2). Fail → raise PLATE_CU_THICKNESS_OOS.\n" .
                "\n━━━ TIN PLATING (ETCH RESIST — PATTERN PLATING ONLY) ━━━\n" .
                "Plate Sn over Cu tracks as etch resist (pattern plating route only).\n" .
                "(Panel plating route: skip Sn — go directly to DES strip.)\n" .
                "✅ Check Sn bath chemistry. Target: as per Sn recipe.\n" .
                "\n━━━ SES — STRIP, ETCH, STRIP ━━━\n" .
                "1. Strip (DFPR Strip): 1% NaOH removes remaining dry film resist.\n" .
                "2. Etch (Ammoniacal/CuCl2): removes unwanted Cu — Sn protects circuit Cu.\n" .
                "3. Strip (Sn Strip — pattern plating) or none (panel plating — DES already done).\n" .
                "✅ After SES: visual check on first panel — trace definition, no bridging, no undercut.\n" .
                "✅ Record all bath parameters in MES chemistry log for traceability (replaces paper JTR trail).",
                110, $ws['PLATE-BATH-CU'] ?? $ws['OL-PLATE-1'] ?? null],

            [13, 'Outer Layer SES — Strip, Etch, Strip',
                "SES automated line:\n" .
                "1. Strip (1st): remove remaining dry film resist → exposes Cu beneath.\n" .
                "2. Etch: ammoniacal etch removes unwanted Cu (protected by Sn where circuits are).\n" .
                "3. Strip (2nd): remove Sn etch resist → final Cu tracks revealed.\n" .
                "✅ Check line width and spacing on first panel — compare to JTR min trace/space spec.\n" .
                "✅ Record etch rate and bath parameters.",
                45, $ws['OL-SES-1'] ?? null],

            [14, 'Outer Layer AOI',
                "Run panels through OL AOI machine (RGB optical inspection).\n" .
                "✅ Inspect for: shorts, opens, protrusions, spacing violations, missing pads.\n" .
                "Defect disposition: PASS / REWORK / REJECT.\n" .
                "✅ Record: defect codes (PCB_SHORT, PCB_OPEN, IMG_PINHOLE, IMG_UNDERCUT).",
                30, $ws['OL-AOI-1'] ?? null],

            [15, 'Solder Mask (PISM) Application',
                "Coat both sides of panel with photo-imageable solder mask.\n" .
                "1. Vertical/horizontal coater: squeegee applies SM paste evenly.\n" .
                "2. Pre-cure (tack dry): sets SM without full polymerisation.\n" .
                "3. Expose: UV through photo film — hardens SM where coverage is needed.\n" .
                "4. Develop: 1% sodium carbonate removes un-hardened SM from pads.\n" .
                "5. Final cure: oven at 60–150°C — drives off trapped gases (prevents bubbles/clots).\n" .
                "✅ Check SM alignment to pads. Inspect for: SM peeling, bubbles/clots, misalignment, pinholes.\n" .
                "✅ Record curing temperature and time.",
                60, $ws['SM-COAT-1'] ?? null],

            [16, 'Legend / Silkscreen Printing',
                "Print component reference designators and markings on both sides.\n" .
                "Machine: Inkjet (Tztek automated) — clean room, 21–22°C.\n" .
                "✅ Parameters to verify: UV curing energy, conveyor speed, ink pressure (−ve holds / +ve drops droplet).\n" .
                "✅ Drying: 80°C for 45 minutes.\n" .
                "✅ Check: all reference designators present, no smear, no bleed, min line width ≥0.1mm.\n" .
                "✅ Confirm legend colour matches JTR specification (default: white).",
                30, $ws['LEG-INK-1'] ?? null],

            [17, 'Surface Finish (ENIG / OSP / HASL)',
                "Apply surface finish as specified in JTR.\n\n" .
                "ENIG (most common):\n" .
                "  Sequence: Cleaner → Micro-etch → Rinse → Activator → Ni plate (3–6µm) → Immersion Au (0.04–0.12µm) → Rinse.\n" .
                "  ✅ pH check: Ni bath 4.8–5.3 every 4hrs, Au bath 5.0–5.8 every 2hrs.\n\n" .
                "OSP: Preclean → Degreasing → Micro-etch → Pre-dip → OSP → Drying.\n\n" .
                "LF-HASL: Flux → Molten solder (99%Sn+1%Cu) at 270°C → Hot air level → Cool.\n\n" .
                "Immersion Tin: Larger chemical bath; Sn deposits on Cu pads.\n\n" .
                "✅ Record: finish type (from JTR), thickness measurement (XRF), bath parameters.",
                60, $ws['ENIG-LINE-1'] ?? null],

            [18, 'CNC Routing / V-Score',
                "Route board profile from panel as specified in JTR.\n" .
                "✅ Load routing program from ME dept (verify file vs. JTR part no.).\n" .
                "V-Score (if applicable): cut 30–33% depth from each side at specified angle.\n" .
                "✅ Dimensional check: verify board outline within ±0.1mm tolerance.\n" .
                "✅ Inspect edges: no burr, no delamination at cut edge.",
                30, $ws['ROUTE-1'] ?? null],

            [19, 'Bare Board Electrical Test (BBT)',
                "━━━ MACHINE & PROGRAM SETUP ━━━\n" .
                "Machine: EMX6151 Auto Flying Probe (new plant) — 2 probes per track, current pass/fail.\n" .
                "✅ Load test program from Gerber netlist (supplied by ME dept / via SAP → MES).\n" .
                "✅ CRITICAL: Verify test program part number header matches JTR part number.\n" .
                "❌ MISMATCH → raise BBT_TEST_PROG_MISMATCH (CRITICAL, blocking) — DO NOT test.\n" .
                "✅ Record machine used in \"BBT Machine Used\" field (EMX6151 / MachoVision / MU2000R).\n" .
                "\n━━━ TEST PARAMETERS (from questionnaire) ━━━\n" .
                "• Test voltage: 200 VDC minimum — record in \"BBT Test Voltage (V)\" field.\n" .
                "• Isolation resistance threshold: ≥10 MΩ — record measured value in \"Isolation Resistance (MΩ)\" field.\n" .
                "• Continuity resistance threshold:\n" .
                "    Aspect ratio ≥8 → max 20 Ω\n" .
                "    All others → max 50 Ω\n" .
                "  Record measured value in \"Continuity Resistance (Ω)\" field.\n" .
                "\n━━━ TESTING ━━━\n" .
                "100% test — every board must be tested before dispatch.\n" .
                "EMX6151: automatic — loads netlist, probes each track, records pass/fail per net.\n" .
                "✅ PASS: board proceeds to FQC.\n" .
                "\n━━━ FAILURE HANDLING ━━━\n" .
                "❌ FAIL: mark board with red sticker. Segregate into FAILED bin.\n" .
                "✅ Raise issue in MES with correct failure code:\n" .
                "   PCB_SHORT → short circuit detected\n" .
                "   PCB_OPEN  → open circuit detected\n" .
                "   PCB_ISOLATION_FAIL → isolation <10MΩ\n" .
                "✅ QC Inspector disposition:\n" .
                "   • Rework: if open/short is reworkable (small, accessible area)\n" .
                "   • Scrap: if defect area >20% of linked Cu area or >20% of line width\n" .
                "✅ ALL failure codes and disposition MUST be logged in MES — pushed to SAP QM notification.\n" .
                "✅ Record: total tested, pass count, fail count, failure codes per board serial.",
                50, $ws['BBT-EMX-1'] ?? $ws['BBT-FP-1'] ?? null],

            [20, 'Final Quality Control (FQC)',
                "Final visual and dimensional inspection per IPC-A-600 / IPC-6012.\n" .
                "✅ Check list:\n" .
                "  • Dimensional (length, width, diagonal) — within ±0.1mm\n" .
                "  • Bow and twist ≤ 0.75% (Class 2) or ≤ 0.5% (Class 3)\n" .
                "  • Visual: no scratches, residues, contamination, mark errors\n" .
                "  • Surface finish appearance: ENIG lustre, OSP coverage\n" .
                "  • Legend: all markings present and legible\n" .
                "  • Solder mask: no peeling, bubbles, or misalignment\n" .
                "  • Routing: correct profile, no burr\n" .
                "✅ FQC stamp/approval on JTR by QC Inspector.\n" .
                "✅ Record defect count and codes.",
                30, $ws['FQC-STN-1'] ?? null],

            [21, 'Packing & Dispatch',
                "Pack approved boards per JTR quantity.\n" .
                "✅ Packing procedure:\n" .
                "  1. Anti-static bag if required\n" .
                "  2. Vacuum seal + moisture barrier bag + desiccant\n" .
                "  3. Bubble wrap inner packing\n" .
                "  4. Apply lot label: Part No., Lot No., Qty, Rev, Customer, Date, SAP No.\n" .
                "  5. Outer carton with packing list\n" .
                "✅ Verify packed quantity matches JTR planned quantity.\n" .
                "✅ Attach Certificate of Conformance (CoC).\n" .
                "✅ Sign off packing record. Mark JTR step complete.",
                20, $ws['PACK-STN-1'] ?? null],
        ]);

        // ── 2-Layer PCB — Simplified flow (no lamination) ─────────────────────
        $this->createTemplate($pt['PCB-2L'], '2-Layer PCB — Fabrication Flow', [
            [1,  'JTR Verification',            "Verify JTR: Part No., SAP No., Lot No., Layer count = 2, Panel size, Cu weight, Surface finish, IPC Class.\n❌ Raise GERBER_MISMATCH if mismatch found.", 10, null],
            [2,  'Material Cutting',            "Cut FR-4 double-sided CCL to panel size. Deburr all edges. Record lot no.", 25, $ws['CUT-AUTO-1'] ?? null],
            [3,  'CNC Drilling',                "CNC drill all holes per Gerber program. POKA YOKE checklist: backboard, bit regrind, file match.\nHole-checker count verification.", 50, $ws['DRL-CNC-1'] ?? null],
            [4,  'Desmear',                     "Chemical desmear: Sweller → Permanganate → Neutraliser. Monitor chemistry.", 40, $ws['DSM-LINE-1'] ?? null],
            [5,  'PTH / Black Hole',            "Metallise hole walls. Auto-dose (0.2 sqm/panel). Chemistry log every 2hrs. Backlight test.", 55, $ws['PTH-LINE-1'] ?? null],
            [6,  'OL Photo Printing (Pattern)', "Laminate DFPR, expose (positive film), develop, Cu+Sn plate, SES. Clean room step.", 70, $ws['OL-LAM-1'] ?? null],
            [7,  'Outer Layer AOI',             "100% OL AOI inspection. Record defect codes. Disposition: Pass / Rework / Reject.", 25, $ws['OL-AOI-1'] ?? null],
            [8,  'Solder Mask (PISM)',          "Apply SM, pre-cure, expose, develop (1% Na-carbonate), final cure 60–150°C. Check for bubbles, peeling.", 55, $ws['SM-COAT-1'] ?? null],
            [9,  'Legend Print',                "Inkjet legend print (Tztek). 80°C / 45min dry. Check all markings.", 25, $ws['LEG-INK-1'] ?? null],
            [10, 'Surface Finish',              "Apply ENIG / OSP / HASL as per JTR. XRF thickness check. Chemistry pH log.", 50, $ws['ENIG-LINE-1'] ?? null],
            [11, 'CNC Routing / V-Score',       "Route profile per Gerber. Dimensional check ±0.1mm. Inspect edges.", 25, $ws['ROUTE-1'] ?? null],
            [12, 'Bare Board Test (BBT)',        "100% flying probe test. Record pass/fail/failure codes per board.", 35, $ws['BBT-FP-1'] ?? null],
            [13, 'Final QC & Packing',          "FQC dimensional + visual + bow/twist. QC inspector stamp on JTR. Vacuum pack + lot label + CoC.", 35, $ws['FQC-STN-1'] ?? null],
        ]);

        // ── HDI PCB — Additional laser drill steps ────────────────────────────
        $this->createTemplate($pt['PCB-HDI'], 'HDI PCB — Microvia Fabrication Flow', [
            [1,  'JTR Verification (HDI)',      "Verify JTR for HDI: microvia diameter (≤0.1mm), laser drill depth, layer stackup, IPC Class 3 requirements.", 15, null],
            [2,  'Material Cutting',            "Cut thin CCL dielectric core material. Extra care — HDI cores are thinner. Deburr gently.", 25, $ws['CUT-AUTO-1'] ?? null],
            [3,  'Laser Drilling — Microvias',  "Laser drill blind microvias on HDI cores.\n✅ Laser parameters: depth, energy, spot size.\n✅ No mechanical drill for microvias. Verify via depth on cross-section coupon.", 60, $ws['DRL-LASER-1'] ?? null],
            [4,  'Desmear (Laser Vias)',        "Desmear laser-drilled vias. Shorter cycle than mechanical drill desmear.", 30, $ws['DSM-LINE-1'] ?? null],
            [5,  'PTH for Through-Holes',       "Mechanical drill + PTH metallisation for through-holes only. Black Hole process.", 60, $ws['PTH-LINE-1'] ?? null],
            [6,  'IL Photo Print + DES',        "Inner layer imaging, AOI. Same as 4L process.", 60, $ws['IL-LAM-1'] ?? null],
            [7,  'IL AOI',                      "Inner layer AOI inspection. Stricter tolerance for HDI.", 30, $ws['IL-AOI-1'] ?? null],
            [8,  'Lamination (HDI Stackup)',    "Multi-step lamination for HDI — sequential build-up. Multiple press cycles.", 180, $ws['PRESS-1'] ?? null],
            [9,  'OL Photo Print + SES',        "Outer layer pattern plating and SES. XRF Cu thickness check.", 80, $ws['OL-LAM-1'] ?? null],
            [10, 'OL AOI',                      "OL AOI — HDI tolerances stricter. Flag any spacing below IPC Class 3 min.", 30, $ws['OL-AOI-1'] ?? null],
            [11, 'Solder Mask (PISM)',          "SM application — HDI boards: precise pad opening alignment critical.", 60, $ws['SM-COAT-1'] ?? null],
            [12, 'Legend Print',                "Legend print — fine character size for HDI boards.", 25, $ws['LEG-INK-1'] ?? null],
            [13, 'Surface Finish (ENIG)',       "ENIG finish — standard for HDI. XRF verify Ni (3–6µm) + Au (0.04–0.12µm).", 60, $ws['ENIG-LINE-1'] ?? null],
            [14, 'CNC Routing',                 "Route profile. HDI boards often no V-score.", 25, $ws['ROUTE-1'] ?? null],
            [15, 'BBT',                         "100% BBT — stricter electrical test for HDI.", 45, $ws['BBT-FP-1'] ?? null],
            [16, 'FQC & Packing',               "FQC — IPC Class 3 criteria. Micro-section coupon check if required by customer.", 40, $ws['FQC-STN-1'] ?? null],
        ]);
    }

    private function createTemplate(ProductType $pt, string $name, array $steps): void
    {
        $template = ProcessTemplate::updateOrCreate(
            ['product_type_id' => $pt->id, 'name' => $name],
            [
                'version'              => 1,
                'is_active'            => true,
                'ideal_cycle_minutes'  => array_sum(array_column($steps, 3)),
            ]
        );

        foreach ($steps as [$stepNo, $stepName, $instruction, $duration, $workstation]) {
            DB::table('template_steps')->updateOrInsert(
                ['process_template_id' => $template->id, 'step_number' => $stepNo],
                [
                    'name'                       => $stepName,
                    'instruction'                => $instruction,
                    'estimated_duration_minutes' => $duration,
                    'workstation_id'             => $workstation?->id,
                    'requires_confirmation'      => true,
                    'created_at'                 => now(),
                ]
            );
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // SHIFTS — 3-shift PCB factory
    // ══════════════════════════════════════════════════════════════════

    private function seedShifts(array $lines): void
    {
        $this->command->info('  → Shifts...');

        $allDays  = ['monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday'];
        $weekdays = ['monday', 'tuesday', 'wednesday', 'thursday', 'friday'];

        // Core production lines run all 3 shifts
        $coreLines     = ['CNC-DRL', 'IL-PHOTO', 'OL-PHOTO', 'PISM', 'SF-FINISH', 'BBT'];
        // Support stages — day shift only
        $dayOnlyLines  = ['MAT-CUT', 'IL-AOI', 'OL-AOI', 'LAMINATE', 'LEGEND', 'CNC-ROUTE', 'FQC-PACK'];

        // Map line codes → 4-char abbreviations so shift codes stay within varchar(10): "SA-ABCD" = 7 chars
        $lineAbbr = [
            'MAT-CUT'   => 'MCUT', 'CNC-DRL'   => 'CDRL', 'DESMEAR'   => 'DSM',
            'PTH-BH'    => 'PTH',  'IL-PHOTO'  => 'ILPH', 'IL-AOI'    => 'ILAI',
            'LAMINATE'  => 'LAM',  'OL-PHOTO'  => 'OLPH', 'OL-AOI'    => 'OLAI',
            'PISM'      => 'PISM', 'LEGEND'    => 'LEG',  'SF-FINISH' => 'SFIN',
            'CNC-ROUTE' => 'CRTE', 'BBT'       => 'BBT',  'FQC-PACK'  => 'FQC',
        ];

        $shiftDefs = [
            ['name' => 'Shift A — Morning',   'code' => 'SA', 'start' => '06:00', 'end' => '14:00', 'sort' => 1, 'days' => $allDays,  'lines' => array_keys($lines)],
            ['name' => 'Shift B — Afternoon', 'code' => 'SB', 'start' => '14:00', 'end' => '22:00', 'sort' => 2, 'days' => $allDays,  'lines' => array_merge($coreLines, ['DESMEAR', 'PTH-BH'])],
            ['name' => 'Shift C — Night',     'code' => 'SC', 'start' => '22:00', 'end' => '06:00', 'sort' => 3, 'days' => $weekdays, 'lines' => $coreLines],
        ];

        foreach ($shiftDefs as $sd) {
            foreach ($sd['lines'] as $lineCode) {
                if (!isset($lines[$lineCode])) {
                    continue;
                }
                $abbr       = $lineAbbr[$lineCode] ?? substr(str_replace(['-', '_'], '', $lineCode), 0, 4);
                $uniqueCode = $sd['code'] . '-' . $abbr; // e.g. SA-ILPH (7 chars max)
                Shift::updateOrCreate(
                    ['code' => $uniqueCode],
                    [
                        'name'         => $sd['name'],
                        'start_time'   => $sd['start'],
                        'end_time'     => $sd['end'],
                        'days_of_week' => $sd['days'],
                        'line_id'      => $lines[$lineCode]->id,
                        'is_active'    => true,
                        'sort_order'   => $sd['sort'],
                    ]
                );
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // MATERIALS — CCL, chemicals, consumables
    // ══════════════════════════════════════════════════════════════════

    private function seedMaterials(): array
    {
        $this->command->info('  → Materials...');

        $typeDefs = [
            ['code' => 'CCL',       'name' => 'Copper Clad Laminate'],
            ['code' => 'PREPREG',   'name' => 'Pre-preg / Bonding Sheet'],
            ['code' => 'CHEMICAL',  'name' => 'Process Chemical'],
            ['code' => 'CONSUMABLE','name' => 'Consumable / Tooling'],
            ['code' => 'PACKAGING', 'name' => 'Packaging Material'],
        ];

        $typeModels = [];
        foreach ($typeDefs as $t) {
            $typeModels[$t['code']] = MaterialType::updateOrCreate(['code' => $t['code']], ['name' => $t['name']]);
        }

        $matDefs = [
            // CCL
            ['code' => 'CCL-FR4-1OZ-35',  'name' => 'FR-4 CCL 1oz Cu, 1.6mm',       'type' => 'CCL',       'unit' => 'sheet', 'tracking' => 'lot', 'stock' => 500,  'min' => 100, 'desc' => 'Standard FR-4 CCL, 1oz copper, 1.6mm finished thickness'],
            ['code' => 'CCL-FR4-2OZ-16',  'name' => 'FR-4 CCL 2oz Cu, 1.6mm',       'type' => 'CCL',       'unit' => 'sheet', 'tracking' => 'lot', 'stock' => 200,  'min' => 50,  'desc' => 'FR-4 CCL 2oz copper foil for high-current boards'],
            ['code' => 'CCL-FR4-05OZ-10', 'name' => 'FR-4 CCL 0.5oz Cu, 1.0mm',    'type' => 'CCL',       'unit' => 'sheet', 'tracking' => 'lot', 'stock' => 100,  'min' => 30,  'desc' => 'Thin CCL for inner layer use in multilayer boards'],

            // Pre-preg
            ['code' => 'PP-7628',         'name' => 'Pre-preg 7628 Style',            'type' => 'PREPREG',   'unit' => 'sheet', 'tracking' => 'lot', 'stock' => 1000, 'min' => 200, 'desc' => '7628 glass weave pre-preg, standard dielectric'],
            ['code' => 'PP-2116',         'name' => 'Pre-preg 2116 Style',            'type' => 'PREPREG',   'unit' => 'sheet', 'tracking' => 'lot', 'stock' => 500,  'min' => 100, 'desc' => '2116 lighter weave pre-preg for controlled impedance'],
            ['code' => 'PP-1080',         'name' => 'Pre-preg 1080 Style (thin)',     'type' => 'PREPREG',   'unit' => 'sheet', 'tracking' => 'lot', 'stock' => 300,  'min' => 50,  'desc' => 'Ultra-thin 1080 pre-preg for HDI and fine pitch stackups'],

            // Chemicals
            ['code' => 'CHEM-DFPR',       'name' => 'Dry Film Photo Resist (DFPR)',   'type' => 'CHEMICAL',  'unit' => 'roll',  'tracking' => 'lot', 'stock' => 20,   'min' => 5,   'desc' => 'Dry film photoresist for inner and outer layer imaging'],
            ['code' => 'CHEM-SM-GREEN',   'name' => 'Solder Mask — Green (LPI)',      'type' => 'CHEMICAL',  'unit' => 'kg',    'tracking' => 'lot', 'stock' => 50,   'min' => 10,  'desc' => 'Green liquid photo-imageable solder mask (default)'],
            ['code' => 'CHEM-SM-BLACK',   'name' => 'Solder Mask — Black (LPI)',      'type' => 'CHEMICAL',  'unit' => 'kg',    'tracking' => 'lot', 'stock' => 20,   'min' => 5,   'desc' => 'Black LPI solder mask'],
            ['code' => 'CHEM-SM-BLUE',    'name' => 'Solder Mask — Blue (LPI)',       'type' => 'CHEMICAL',  'unit' => 'kg',    'tracking' => 'lot', 'stock' => 10,   'min' => 3,   'desc' => 'Blue LPI solder mask'],
            ['code' => 'CHEM-SODCAB',     'name' => 'Sodium Carbonate (1% Developer)','type' => 'CHEMICAL',  'unit' => 'kg',    'tracking' => 'none','stock' => 100,  'min' => 20,  'desc' => '1% Na2CO3 developer solution for SM and DFPR'],
            ['code' => 'CHEM-PERM',       'name' => 'Permanganate Solution',          'type' => 'CHEMICAL',  'unit' => 'litre', 'tracking' => 'none','stock' => 50,   'min' => 10,  'desc' => 'Potassium permanganate for desmear epoxy etch'],
            ['code' => 'CHEM-LEGEND-WHT', 'name' => 'Legend Ink — White (Inkjet)',    'type' => 'CHEMICAL',  'unit' => 'litre', 'tracking' => 'lot', 'stock' => 10,   'min' => 2,   'desc' => 'White UV-cure inkjet ink for Tztek legend printer'],

            // Plating bath chemicals
            ['code' => 'CHEM-CU-SULFATE',     'name' => 'Copper Sulfate (Acid Cu Bath)',        'type' => 'CHEMICAL',  'unit' => 'kg',    'tracking' => 'none','stock' => 100, 'min' => 20,  'desc' => 'CuSO4 — main Cu source for electrolytic acid copper plating bath'],
            ['code' => 'CHEM-H2SO4',          'name' => 'Sulfuric Acid H2SO4 (Plating)',        'type' => 'CHEMICAL',  'unit' => 'litre', 'tracking' => 'none','stock' => 50,  'min' => 10,  'desc' => 'H2SO4 electrolyte for acid copper plating bath'],
            ['code' => 'CHEM-PLATE-ADDITIVE', 'name' => 'Plating Bath Additives (Brightener)',  'type' => 'CHEMICAL',  'unit' => 'litre', 'tracking' => 'lot', 'stock' => 20,  'min' => 5,   'desc' => 'Carrier + brightener + leveller additives for Cu plating bath'],
            ['code' => 'CHEM-TIN-BATH',       'name' => 'Tin Plating Solution (MSA)',           'type' => 'CHEMICAL',  'unit' => 'litre', 'tracking' => 'lot', 'stock' => 30,  'min' => 8,   'desc' => 'Methanesulfonic acid tin bath for Sn etch-resist deposition'],
            ['code' => 'CHEM-AMMONIA-ETCH',   'name' => 'Ammoniacal Etchant (SES Etch Line)',   'type' => 'CHEMICAL',  'unit' => 'litre', 'tracking' => 'none','stock' => 80,  'min' => 15,  'desc' => 'Alkaline ammoniacal etchant for SES copper removal step'],

            // Consumables
            ['code' => 'CONS-DRILLBIT',   'name' => 'CNC Drill Bits (assorted)',      'type' => 'CONSUMABLE','unit' => 'pcs',   'tracking' => 'none','stock' => 500,  'min' => 100, 'desc' => 'Carbide drill bits — various sizes per Gerber hole table'],
            ['code' => 'CONS-BACKBOARD',  'name' => 'Drill Backboard (melamine)',     'type' => 'CONSUMABLE','unit' => 'pcs',   'tracking' => 'none','stock' => 200,  'min' => 50,  'desc' => 'Melamine-coated backing board for CNC drilling'],

            // Packaging
            ['code' => 'PKG-VACBAG',      'name' => 'Vacuum Moisture Barrier Bag',   'type' => 'PACKAGING', 'unit' => 'pcs',   'tracking' => 'none','stock' => 1000, 'min' => 200, 'desc' => 'Moisture barrier bag for PCB packing'],
            ['code' => 'PKG-DESICCANT',   'name' => 'Silica Gel Desiccant',          'type' => 'PACKAGING', 'unit' => 'pcs',   'tracking' => 'none','stock' => 2000, 'min' => 500, 'desc' => 'Desiccant packs for packed PCB shipment'],
        ];

        $materials = [];
        foreach ($matDefs as $d) {
            $mat = Material::updateOrCreate(
                ['code' => $d['code']],
                [
                    'name'             => $d['name'],
                    'description'      => $d['desc'],
                    'material_type_id' => $typeModels[$d['type']]->id,
                    'unit_of_measure'  => $d['unit'],
                    'tracking_type'    => $d['tracking'],
                    'stock_quantity'   => $d['stock'],
                    'min_stock_level'  => $d['min'],
                    'is_active'        => true,
                ]
            );
            $materials[$d['code']] = $mat;
        }

        return $materials;
    }

    // ══════════════════════════════════════════════════════════════════
    // MATERIAL LOTS — Sample incoming stock
    // ══════════════════════════════════════════════════════════════════

    private function seedMaterialLots(array $materials): void
    {
        $this->command->info('  → Material lots...');

        $lots = [
            ['lot' => 'LOT-CCL-2026-001', 'mat' => 'CCL-FR4-1OZ-35',  'qty' => 200, 'unit' => 'sheet', 'supplier_lot' => 'SL-CCL-0601-A'],
            ['lot' => 'LOT-CCL-2026-002', 'mat' => 'CCL-FR4-2OZ-16',  'qty' => 80,  'unit' => 'sheet', 'supplier_lot' => 'SL-CCL-0601-B'],
            ['lot' => 'LOT-PP-2026-001',  'mat' => 'PP-7628',          'qty' => 400, 'unit' => 'sheet', 'supplier_lot' => 'SL-PP-0520-A'],
            ['lot' => 'LOT-PP-2026-002',  'mat' => 'PP-2116',          'qty' => 200, 'unit' => 'sheet', 'supplier_lot' => 'SL-PP-0520-B'],
            ['lot' => 'LOT-DFPR-2026-01', 'mat' => 'CHEM-DFPR',        'qty' => 8,   'unit' => 'roll',  'supplier_lot' => 'SL-DFPR-0530-A'],
            ['lot' => 'LOT-SM-GRN-2026',  'mat' => 'CHEM-SM-GREEN',    'qty' => 20,  'unit' => 'kg',    'supplier_lot' => 'SL-SM-0610-G'],
        ];

        foreach ($lots as $d) {
            if (!isset($materials[$d['mat']])) {
                continue;
            }
            MaterialLot::updateOrCreate(
                ['lot_number' => $d['lot']],
                [
                    'material_id'        => $materials[$d['mat']]->id,
                    'quantity_received'  => $d['qty'],
                    'quantity_available' => $d['qty'],
                    'unit_of_measure'    => $d['unit'],
                    'received_at'        => now()->subDays(rand(3, 20)),
                    'status'             => 'available',
                    'supplier_lot_no'    => $d['supplier_lot'],
                ]
            );
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // ISA-95 HIERARCHY — Site → Area
    // ══════════════════════════════════════════════════════════════════

    private function seedISA95Hierarchy(array $lines): void
    {
        $this->command->info('  → ISA-95 Site / Area hierarchy...');

        $site = Site::updateOrCreate(
            ['code' => 'AC-PLANT1'],
            [
                'name'        => 'Ascent Circuits — Plant 1',
                'description' => 'Main PCB fabrication facility',
                'address'     => 'Plant 1, MIDC Industrial Area',
                'city'        => 'Bangalore',
                'country'     => 'IN',
                'timezone'    => 'Asia/Kolkata',
                'is_active'   => true,
            ]
        );

        $areaDefs = [
            ['code' => 'AREA-INNER',  'name' => 'Inner Layer Shop',   'desc' => 'Cutting, Drilling, Desmear, PTH, IL Photo Print, IL AOI'],
            ['code' => 'AREA-OUTER',  'name' => 'Outer Layer Shop',   'desc' => 'Lamination, OL Photo Print, OL AOI'],
            ['code' => 'AREA-FINISH', 'name' => 'Finishing Shop',     'desc' => 'PISM, Legend, Surface Finish, CNC Routing'],
            ['code' => 'AREA-QC',     'name' => 'Quality & Test',     'desc' => 'BBT, FQC Inspection, and Packing'],
        ];

        $areas = [];
        foreach ($areaDefs as $d) {
            $areas[$d['code']] = Area::updateOrCreate(
                ['code' => $d['code']],
                ['name' => $d['name'], 'site_id' => $site->id, 'description' => $d['desc'], 'is_active' => true]
            );
        }

        if (Schema::hasColumn('lines', 'area_id')) {
            $lineAreaMap = [
                'MAT-CUT'   => 'AREA-INNER',
                'CNC-DRL'   => 'AREA-INNER',
                'DESMEAR'   => 'AREA-INNER',
                'PTH-BH'    => 'AREA-INNER',
                'IL-PHOTO'  => 'AREA-INNER',
                'IL-AOI'    => 'AREA-INNER',
                'LAMINATE'  => 'AREA-OUTER',
                'OL-PHOTO'  => 'AREA-OUTER',
                'OL-AOI'    => 'AREA-OUTER',
                'PISM'      => 'AREA-FINISH',
                'LEGEND'    => 'AREA-FINISH',
                'SF-FINISH' => 'AREA-FINISH',
                'CNC-ROUTE' => 'AREA-FINISH',
                'BBT'       => 'AREA-QC',
                'FQC-PACK'  => 'AREA-QC',
            ];

            foreach ($lineAreaMap as $lineCode => $areaCode) {
                if (isset($lines[$lineCode], $areas[$areaCode])) {
                    $lines[$lineCode]->update(['area_id' => $areas[$areaCode]->id]);
                }
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // SKILLS & PERSONNEL CLASSES
    // ══════════════════════════════════════════════════════════════════

    private function seedSkillsAndPersonnelClasses(): void
    {
        $this->command->info('  → Skills & Personnel Classes...');

        $skillDefs = [
            ['code' => 'PCB_CUTTING',      'name' => 'Panel Cutting & Deburring',    'desc' => 'Operating manual and automatic CCL cutting machines; deburring technique'],
            ['code' => 'CNC_DRILLING',     'name' => 'CNC Drilling Operation',       'desc' => 'Setting up and operating CNC drill machines, loading G-code/M-code programs, POKA YOKE checklist'],
            ['code' => 'PHOTO_IMAGING',    'name' => 'Photo Imaging (IL & OL)',      'desc' => 'Clean room entry, DFPR lamination, UV exposure, DES/SES line operation'],
            ['code' => 'PLATING_PROCESS',  'name' => 'Plating & Metallisation',      'desc' => 'PTH/Black Hole operation, Cu/Sn plating, chemistry monitoring'],
            ['code' => 'SOLDER_MASK',      'name' => 'Solder Mask Application',      'desc' => 'PISM coating, exposure, developing, curing — defect identification'],
            ['code' => 'SURFACE_FINISH',   'name' => 'Surface Finish Operation',     'desc' => 'ENIG, OSP, HASL, Immersion Tin process operation and chemistry control'],
            ['code' => 'PCB_AOI',          'name' => 'AOI Operation & Disposition',  'desc' => 'Operating AOI machines, defect verification, pass/rework/reject decision'],
            ['code' => 'PCB_BBT',          'name' => 'Bare Board Electrical Test',   'desc' => 'Flying probe tester operation, test program loading, failure analysis'],
            ['code' => 'PCB_FQC',          'name' => 'Final Quality Inspection',     'desc' => 'IPC-6012/A-600 visual, dimensional, bow/twist inspection; CoC sign-off'],
            ['code' => 'PCB_LEGEND',       'name' => 'Legend / Silkscreen Print',    'desc' => 'Inkjet legend printer operation, UV curing, clean room protocol'],
            ['code' => 'PCB_ROUTING',      'name' => 'CNC Routing & V-Score',        'desc' => 'CNC router and V-score machine operation, dimensional verification'],
            ['code' => 'SAP_PRODUCTION',   'name' => 'SAP Production Transactions',  'desc' => 'Creating and updating production orders, confirmations in SAP PP module'],
            ['code' => 'QC_INSPECTION',    'name' => 'Quality Control Inspection',   'desc' => 'PCB defect classification per IPC standards, AQL sampling, rejection decisions'],
            ['code' => 'CLEAN_ROOM',       'name' => 'Clean Room Protocol',          'desc' => 'Correct gowning, entry/exit procedure, contamination control in photolithography areas'],
        ];

        $skills = [];
        foreach ($skillDefs as $d) {
            $skills[$d['code']] = Skill::updateOrCreate(
                ['code' => $d['code']],
                ['name' => $d['name'], 'description' => $d['desc']]
            );
        }

        $classDefs = [
            [
                'code' => 'PCB_OPERATOR',
                'name' => 'PCB Fab Operator',
                'desc' => 'General production operator — trained on assigned stage(s)',
                'skills' => ['PCB_CUTTING', 'CNC_DRILLING'],
            ],
            [
                'code' => 'PHOTO_OPERATOR',
                'name' => 'Photo Imaging Operator',
                'desc' => 'Clean room certified operator for IL/OL photo printing',
                'skills' => ['PHOTO_IMAGING', 'CLEAN_ROOM'],
            ],
            [
                'code' => 'PLATING_TECHNICIAN',
                'name' => 'Plating Technician',
                'desc' => 'Skilled in plating and chemistry monitoring',
                'skills' => ['PLATING_PROCESS', 'SURFACE_FINISH'],
            ],
            [
                'code' => 'QC_INSPECTOR',
                'name' => 'QC Inspector (PCB)',
                'desc' => 'IPC-trained inspector for AOI, BBT, and FQC',
                'skills' => ['PCB_AOI', 'PCB_BBT', 'PCB_FQC', 'QC_INSPECTION'],
            ],
            [
                'code' => 'SHIFT_SUPERVISOR',
                'name' => 'Shift Supervisor',
                'desc' => 'Oversees all production lines; issues/andon resolution authority',
                'skills' => ['SAP_PRODUCTION', 'QC_INSPECTION'],
            ],
        ];

        foreach ($classDefs as $d) {
            $skillIds = array_map(fn ($s) => $skills[$s]->id, $d['skills']);
            PersonnelClass::updateOrCreate(
                ['code' => $d['code']],
                [
                    'name'               => $d['name'],
                    'description'        => $d['desc'],
                    'required_skill_ids' => $skillIds,
                    'is_active'          => true,
                ]
            );
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // PROCESS SEGMENTS — ISA-95 reusable step definitions
    // ══════════════════════════════════════════════════════════════════

    private function seedProcessSegments(): void
    {
        $this->command->info('  → Process Segments (ISA-95)...');

        // Valid segment types: production, inspection, maintenance, setup, cleaning, transport, other
        $defs = [
            ['code' => 'SEG-JTR-VER',  'name' => 'JTR Verification',      'type' => 'other',       'dur' => 10, 'ops' => 1, 'inst' => 'Verify all JTR fields: Part No., SAP No., Lot No., Layer count, Panel size, Pre-preg, Cu weight. Raise GERBER_MISMATCH if any field is wrong.'],
            ['code' => 'SEG-CUTTING',  'name' => 'Material Cutting',       'type' => 'production',  'dur' => 30, 'ops' => 1, 'inst' => 'Cut CCL to panel size per JTR dimensions. Deburr all edges. Record CCL lot number.'],
            ['code' => 'SEG-DRILLING', 'name' => 'CNC Drilling',           'type' => 'production',  'dur' => 60, 'ops' => 1, 'inst' => 'Load G-code from ME dept. Complete POKA YOKE checklist. Drill all holes. Run hole-checker. Record bit regrind levels.'],
            ['code' => 'SEG-DESMEAR',  'name' => 'Desmear Process',        'type' => 'production',  'dur' => 45, 'ops' => 1, 'inst' => 'Run Sweller → Permanganate → Neutraliser cycle. Verify chemistry parameters before loading.'],
            ['code' => 'SEG-PTH',      'name' => 'PTH / Black Hole',       'type' => 'production',  'dur' => 60, 'ops' => 1, 'inst' => 'Metallise hole walls. Auto-dose (0.2 sqm/panel). Log chemistry gr/L and mS/cm every 2 hrs.'],
            ['code' => 'SEG-IMAGING',  'name' => 'Photo Imaging',          'type' => 'production',  'dur' => 40, 'ops' => 2, 'inst' => 'Clean room: laminate DFPR, expose UV (check artwork film), run DES or SES line. Record all parameters.'],
            ['code' => 'SEG-AOI',      'name' => 'AOI Inspection',         'type' => 'inspection',  'dur' => 30, 'ops' => 1, 'inst' => 'Run AOI machine. Verify all flagged defects. Disposition: Pass / Rework / Reject. Record defect codes.'],
            ['code' => 'SEG-PLATING',  'name' => 'Copper Plating',         'type' => 'production',  'dur' => 90, 'ops' => 1, 'inst' => 'Electroplate Cu to target thickness. Monitor bath chemistry. XRF thickness check on sample.'],
            ['code' => 'SEG-PISM',     'name' => 'Solder Mask (PISM)',      'type' => 'production',  'dur' => 60, 'ops' => 1, 'inst' => 'Coat, pre-cure, expose, develop (1% Na-carbonate), final cure 60–150°C. Inspect for bubbles, peeling, misalignment.'],
            ['code' => 'SEG-LEGEND',   'name' => 'Legend Printing',         'type' => 'production',  'dur' => 30, 'ops' => 1, 'inst' => 'Inkjet print in clean room. Set UV energy, speed, ink pressure. Dry 80°C / 45min. Inspect legibility.'],
            ['code' => 'SEG-SF',       'name' => 'Surface Finish',          'type' => 'production',  'dur' => 60, 'ops' => 1, 'inst' => 'Apply ENIG / OSP / HASL / Imm.Tin per JTR. Record chemistry pH. XRF thickness verification.'],
            ['code' => 'SEG-ROUTING',  'name' => 'CNC Routing',             'type' => 'production',  'dur' => 30, 'ops' => 1, 'inst' => 'Load routing program. Route profile and/or V-score. Dimensional check ±0.1mm. Inspect cut edges.'],
            ['code' => 'SEG-BBT',      'name' => 'Bare Board Test',         'type' => 'inspection',  'dur' => 45, 'ops' => 1, 'inst' => '100% flying probe test. Load test program from Gerber netlist. Record pass/fail and failure codes.'],
            ['code' => 'SEG-FQC',      'name' => 'Final QC Inspection',     'type' => 'inspection',  'dur' => 30, 'ops' => 1, 'inst' => 'IPC-6012 visual, dimensional (±0.1mm), bow/twist (≤0.75%), surface finish and marking check. QC stamp on JTR.'],
            ['code' => 'SEG-PACKING',  'name' => 'Packing & Dispatch',      'type' => 'other',       'dur' => 20, 'ops' => 1, 'inst' => 'Vacuum seal, moisture barrier bag, desiccant. Lot label with Part/SAP/Lot/Qty/Rev/Date. Attach CoC. Sign JTR.'],
        ];

        foreach ($defs as $d) {
            ProcessSegment::updateOrCreate(
                ['code' => $d['code']],
                [
                    'name'                       => $d['name'],
                    'description'                => $d['name'] . ' — standard PCB fab segment',
                    'segment_type'               => $d['type'],
                    'estimated_duration_minutes' => $d['dur'],
                    'required_operators'         => $d['ops'],
                    'standard_instruction'       => $d['inst'],
                    'is_active'                  => true,
                ]
            );
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // CUSTOM FIELDS — PCB / JTR specific Work Order fields
    // ══════════════════════════════════════════════════════════════════

    private function seedCustomFields(): void
    {
        $this->command->info('  → Custom Work Order fields (JTR / PCB specs)...');

        $fields = [
            // ── JTR / SAP Tracking ──────────────────────────────────────────
            ['key' => 'pcb_part_number',    'label' => 'PCB Part Number',          'type' => 'text',    'required' => true,  'pos' => 1,  'config' => [],
             'note' => 'Customer part number as per Gerber/SAP'],
            ['key' => 'pcb_revision',       'label' => 'Gerber Revision',           'type' => 'text',    'required' => true,  'pos' => 2,  'config' => [],
             'note' => 'Gerber data revision (e.g. Rev C)'],
            ['key' => 'sap_order_number',   'label' => 'SAP Order Number',          'type' => 'text',    'required' => true,  'pos' => 3,  'config' => [],
             'note' => 'SAP production order number for traceability'],
            ['key' => 'customer_name',      'label' => 'Customer Name',             'type' => 'text',    'required' => true,  'pos' => 4,  'config' => [],
             'note' => 'End customer / OEM name'],
            ['key' => 'purchase_order_no',  'label' => 'Customer PO Number',        'type' => 'text',    'required' => false, 'pos' => 5,  'config' => [],
             'note' => 'Customer purchase order reference'],

            // ── PCB Specifications ──────────────────────────────────────────
            ['key' => 'layer_count',        'label' => 'Layer Count',               'type' => 'integer', 'required' => true,  'pos' => 6,  'config' => ['min' => 1, 'max' => 32],
             'note' => 'Number of copper layers'],
            ['key' => 'board_thickness',    'label' => 'Finished Board Thickness (mm)', 'type' => 'number', 'required' => true, 'pos' => 7, 'config' => ['min' => 0.2, 'max' => 6.4],
             'note' => 'Final board thickness in mm'],
            ['key' => 'base_material',      'label' => 'Base Material',             'type' => 'select',  'required' => true,  'pos' => 8,
             'config' => ['options' => [
                 ['value' => 'FR4',       'label' => 'FR-4 (Standard)'],
                 ['value' => 'FR4-HiTg',  'label' => 'FR-4 High-Tg'],
                 ['value' => 'Rogers',    'label' => 'Rogers (RF)'],
                 ['value' => 'Polyimide', 'label' => 'Polyimide (Flex)'],
                 ['value' => 'Aluminum',  'label' => 'Aluminium (Metal Core)'],
             ]],
             'note' => 'Substrate material'],
            ['key' => 'copper_weight_outer','label' => 'Copper Weight — Outer (oz)', 'type' => 'select', 'required' => true,  'pos' => 9,
             'config' => ['options' => [
                 ['value' => '0.5oz', 'label' => '0.5 oz'],
                 ['value' => '1oz',   'label' => '1 oz (standard)'],
                 ['value' => '2oz',   'label' => '2 oz'],
                 ['value' => '3oz',   'label' => '3 oz'],
             ]],
             'note' => 'Outer layer copper foil weight'],
            ['key' => 'copper_weight_inner','label' => 'Copper Weight — Inner (oz)', 'type' => 'select', 'required' => false, 'pos' => 10,
             'config' => ['options' => [
                 ['value' => '0.5oz', 'label' => '0.5 oz'],
                 ['value' => '1oz',   'label' => '1 oz (standard)'],
                 ['value' => '2oz',   'label' => '2 oz'],
             ]],
             'note' => 'Inner layer copper foil weight (multilayer only)'],
            ['key' => 'surface_finish',     'label' => 'Surface Finish',            'type' => 'select',  'required' => true,  'pos' => 11,
             'config' => ['options' => [
                 ['value' => 'ENIG',    'label' => 'ENIG (Electroless Ni / Immersion Au)'],
                 ['value' => 'OSP',     'label' => 'OSP (Organic Solderability Preservative)'],
                 ['value' => 'HASL_LF', 'label' => 'LF-HASL (Lead-Free, 270°C)'],
                 ['value' => 'HASL_Pb', 'label' => 'Leaded HASL (63Sn/37Pb, 250°C)'],
                 ['value' => 'ImSn',    'label' => 'Immersion Tin'],
                 ['value' => 'ImAg',    'label' => 'Immersion Silver'],
             ]],
             'note' => 'Final surface finish for pads'],
            ['key' => 'solder_mask_color',  'label' => 'Solder Mask Colour',        'type' => 'select',  'required' => true,  'pos' => 12,
             'config' => ['options' => [
                 ['value' => 'Green',  'label' => 'Green (default)'],
                 ['value' => 'Black',  'label' => 'Black'],
                 ['value' => 'Blue',   'label' => 'Blue'],
                 ['value' => 'Red',    'label' => 'Red'],
                 ['value' => 'White',  'label' => 'White'],
                 ['value' => 'Pink',   'label' => 'Pink'],
                 ['value' => 'Yellow', 'label' => 'Yellow'],
                 ['value' => 'None',   'label' => 'No Solder Mask'],
             ]],
             'note' => 'SM colour per JTR (default: Green)'],
            ['key' => 'legend_color',       'label' => 'Legend / Silkscreen Colour','type' => 'select',  'required' => false, 'pos' => 13,
             'config' => ['options' => [
                 ['value' => 'White',  'label' => 'White (default)'],
                 ['value' => 'Yellow', 'label' => 'Yellow'],
                 ['value' => 'Black',  'label' => 'Black'],
                 ['value' => 'None',   'label' => 'No Legend'],
             ]],
             'note' => 'Legend ink colour'],
            ['key' => 'min_trace_space',    'label' => 'Min Trace / Space (mil)',   'type' => 'number',  'required' => true,  'pos' => 14, 'config' => ['min' => 1],
             'note' => 'Minimum trace and space in mils per Gerber design rules'],
            ['key' => 'min_hole_size',      'label' => 'Min Drill Hole Size (mm)',  'type' => 'number',  'required' => true,  'pos' => 15, 'config' => ['min' => 0.1],
             'note' => 'Smallest mechanical drill hole in mm'],
            ['key' => 'board_dimensions',   'label' => 'Board Dimensions (mm × mm)','type' => 'text',   'required' => true,  'pos' => 16, 'config' => [],
             'note' => 'Finished board size, e.g. 100×80'],
            ['key' => 'panel_array',        'label' => 'Panel Array (e.g. 3×4)',   'type' => 'text',    'required' => false, 'pos' => 17, 'config' => [],
             'note' => 'How many boards per panel, e.g. 2×5'],
            ['key' => 'ipc_class',          'label' => 'IPC Class',                'type' => 'select',  'required' => true,  'pos' => 18,
             'config' => ['options' => [
                 ['value' => 'Class1', 'label' => 'IPC Class 1 — General Electronic'],
                 ['value' => 'Class2', 'label' => 'IPC Class 2 — Dedicated Service (standard)'],
                 ['value' => 'Class3', 'label' => 'IPC Class 3 — High Reliability'],
             ]],
             'note' => 'IPC-6012 acceptability class'],

            // ── Compliance flags ────────────────────────────────────────────
            ['key' => 'itar_controlled',    'label' => 'ITAR Controlled',           'type' => 'boolean', 'required' => false, 'pos' => 19, 'config' => [],
             'note' => 'Mark YES if board is ITAR restricted'],
            ['key' => 'ul_marking_required','label' => 'UL Marking Required',       'type' => 'boolean', 'required' => false, 'pos' => 20, 'config' => [],
             'note' => 'Customer requires UL logo on legend'],
            ['key' => 'rosh_compliant',     'label' => 'RoHS Compliant',            'type' => 'boolean', 'required' => false, 'pos' => 21, 'config' => [],
             'note' => 'Board and materials are RoHS compliant'],

            // ── Gerber / documentation reference ────────────────────────────
            ['key' => 'gerber_file_ref',    'label' => 'Gerber File Reference',     'type' => 'text',    'required' => false, 'pos' => 22, 'config' => [],
             'note' => 'SAP document no. or file path to Gerber data package'],

            // ── Plating process data (recorded at Plating step by operator) ──
            // Base Cu comes from SAP/JTR; MES uses it to calculate total Cu and SES line speed
            ['key' => 'base_cu_thickness_um',   'label' => 'Base Cu Thickness (µm)',        'type' => 'select',  'required' => false, 'pos' => 23,
             'config' => ['options' => [
                 ['value' => '18',  'label' => '18 µm (0.5 oz)'],
                 ['value' => '35',  'label' => '35 µm (1 oz) — standard'],
                 ['value' => '70',  'label' => '70 µm (2 oz)'],
                 ['value' => '105', 'label' => '105 µm (3 oz)'],
             ]],
             'note' => 'Base Cu foil thickness from JTR/SAP — used by MES to calculate SES line speed'],
            ['key' => 'dfpr_type',              'label' => 'DFPR Type Used',                'type' => 'text',    'required' => false, 'pos' => 24, 'config' => [],
             'note' => 'Dry film photoresist type/grade used — stored in SAP with part number'],
            ['key' => 'total_cu_thickness_um',  'label' => 'Total Cu After Plating (µm)',   'type' => 'number',  'required' => false, 'pos' => 25, 'config' => ['min' => 18, 'max' => 200],
             'note' => 'Base Cu + plating added (e.g. 35+30=65µm). MES calculates this automatically'],
            ['key' => 'plating_area_sqm',       'label' => 'Panel Plating Area (m²)',       'type' => 'number',  'required' => false, 'pos' => 26, 'config' => ['min' => 0.01],
             'note' => 'Total panel surface area in m² — used for auto-dosing calculation (1 panel ≈ 0.2 m²)'],
            ['key' => 'ses_line_speed_mpm',     'label' => 'SES Line Speed (m/min)',        'type' => 'number',  'required' => false, 'pos' => 27, 'config' => ['min' => 0.3, 'max' => 3.0],
             'note' => 'SES roller/conveyor speed — inversely proportional to total Cu thickness. Calculated by MES, confirmed by operator'],
            ['key' => 'rectifier_current_a',    'label' => 'Rectifier Current (A)',         'type' => 'number',  'required' => false, 'pos' => 28, 'config' => ['min' => 0],
             'note' => 'Actual rectifier current during Cu plating — recorded for traceability (replaces paper trail)'],
            ['key' => 'bath_temp_actual_c',     'label' => 'Bath Temp Actual (°C)',         'type' => 'number',  'required' => false, 'pos' => 29, 'config' => ['min' => 15, 'max' => 45],
             'note' => 'Actual plating bath temperature — MES monitors via OPC-UA. Alert if >35°C (PLATE_RECTIFIER_OVERHEAT)'],
            ['key' => 'plating_time_actual_min','label' => 'Actual Plating Time (min)',     'type' => 'number',  'required' => false, 'pos' => 30, 'config' => ['min' => 0],
             'note' => 'Actual time panels spent in Cu plating bath — recorded per panel lot'],

            // ── BBT process data (recorded at BBT step by operator / auto from EMX6151) ──
            ['key' => 'bbt_machine_used',      'label' => 'BBT Machine Used',              'type' => 'select',  'required' => false, 'pos' => 31,
             'config' => ['options' => [
                 ['value' => 'EMX6151',     'label' => 'EMX6151 Auto Flying Probe (New Plant)'],
                 ['value' => 'MachoVision', 'label' => 'MachoVision Flying Probe'],
                 ['value' => 'MU2000R',     'label' => 'MU2000R Flying Probe'],
             ]],
             'note' => 'Flying probe machine used for this lot'],
            ['key' => 'bbt_test_voltage_v',    'label' => 'BBT Test Voltage (V)',          'type' => 'number',  'required' => false, 'pos' => 32, 'config' => ['min' => 100, 'max' => 500],
             'note' => 'Test voltage applied during BBT — minimum 200 VDC as per ACPL spec'],
            ['key' => 'bbt_isolation_mohm',    'label' => 'Isolation Resistance Min (MΩ)', 'type' => 'number',  'required' => false, 'pos' => 33, 'config' => ['min' => 0],
             'note' => 'Minimum isolation resistance measured — must be ≥10 MΩ. Below → PCB_ISOLATION_FAIL'],
            ['key' => 'bbt_continuity_ohm',    'label' => 'Continuity Resistance Max (Ω)', 'type' => 'number',  'required' => false, 'pos' => 34, 'config' => ['min' => 0],
             'note' => 'Max continuity resistance measured — ≤20Ω (aspect ratio ≥8) or ≤50Ω (others)'],
            ['key' => 'bbt_pass_count',        'label' => 'BBT Pass Count',                'type' => 'integer', 'required' => false, 'pos' => 35, 'config' => ['min' => 0],
             'note' => 'Number of boards that passed BBT in this lot'],
            ['key' => 'bbt_fail_count',        'label' => 'BBT Fail Count',                'type' => 'integer', 'required' => false, 'pos' => 36, 'config' => ['min' => 0],
             'note' => 'Number of boards that failed BBT — failure codes logged per board; pushed to SAP QM notification'],
        ];

        foreach ($fields as $f) {
            CustomFieldDefinition::updateOrCreate(
                ['entity_type' => 'work_order', 'key' => $f['key']],
                [
                    'label'     => $f['label'],
                    'type'      => $f['type'],
                    'config'    => $f['config'],
                    'required'  => $f['required'],
                    'position'  => $f['pos'],
                    'is_active' => true,
                ]
            );
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // USERS — Demo accounts
    // ══════════════════════════════════════════════════════════════════

    private function seedUsers(array $lines): array
    {
        $this->command->info('  → Demo users...');

        $supervisorRole = Role::where('name', 'Supervisor')->first();
        $operatorRole   = Role::where('name', 'Operator')->first();
        $users = [];

        // Supervisor
        $supervisor = User::updateOrCreate(
            ['email' => 'pcb.supervisor@ascent.local'],
            [
                'name'                  => 'Rajan Sharma (Shift Supervisor)',
                'username'              => 'rajan.sharma',
                'password'              => Hash::make('Sup3rvisor!'),
                'account_type'          => 'user',
                'force_password_change' => false,
            ]
        );
        if ($supervisorRole && !$supervisor->hasRole('Supervisor')) {
            $supervisor->assignRole($supervisorRole);
        }
        $supervisor->lines()->syncWithoutDetaching(array_map(fn ($l) => $l->id, $lines));
        $users[] = $supervisor;

        // Operators — one per major stage area
        $operatorDefs = [
            [
                'email' => 'cutting.operator@ascent.local', 'name' => 'Suresh Nair',
                'username' => 'suresh.nair',
                'lines' => ['MAT-CUT', 'CNC-DRL'],
            ],
            [
                'email' => 'photo.operator@ascent.local', 'name' => 'Priya Menon',
                'username' => 'priya.menon',
                'lines' => ['IL-PHOTO', 'OL-PHOTO', 'LAMINATE'],
            ],
            [
                'email' => 'plating.operator@ascent.local', 'name' => 'Arjun Pillai',
                'username' => 'arjun.pillai',
                'lines' => ['DESMEAR', 'PTH-BH', 'OL-AOI', 'IL-AOI'],
            ],
            [
                'email' => 'finish.operator@ascent.local', 'name' => 'Deepa Kumar',
                'username' => 'deepa.kumar',
                'lines' => ['PISM', 'LEGEND', 'SF-FINISH'],
            ],
            [
                'email' => 'cnc.operator@ascent.local', 'name' => 'Vijay Krishnan',
                'username' => 'vijay.krishnan',
                'lines' => ['CNC-ROUTE', 'BBT'],
            ],
            [
                'email' => 'qc.inspector@ascent.local', 'name' => 'Anitha Reddy',
                'username' => 'anitha.reddy',
                'lines' => ['BBT', 'FQC-PACK', 'IL-AOI', 'OL-AOI'],
            ],
        ];

        foreach ($operatorDefs as $def) {
            $user = User::updateOrCreate(
                ['email' => $def['email']],
                [
                    'name'                  => $def['name'],
                    'username'              => $def['username'],
                    'password'              => Hash::make('Operat0r!'),
                    'account_type'          => 'user',
                    'force_password_change' => false,
                ]
            );
            if ($operatorRole && !$user->hasRole('Operator')) {
                $user->assignRole($operatorRole);
            }
            $lineIds = array_filter(array_map(
                fn ($code) => $lines[$code]->id ?? null,
                $def['lines']
            ));
            $user->lines()->syncWithoutDetaching(array_values($lineIds));
            $users[] = $user;
        }

        return $users;
    }

    // ══════════════════════════════════════════════════════════════════
    // DEMO WORK ORDERS — Live orders for dashboard testing
    // ══════════════════════════════════════════════════════════════════

    private function seedDemoWorkOrders(array $pt, array $lines): void
    {
        $this->command->info('  → Demo Work Orders...');

        $pcbFields = [
            'customer_name'       => 'ABC Electronics Pvt Ltd',
            'ipc_class'           => 'Class2',
            'base_material'       => 'FR4',
            'surface_finish'      => 'ENIG',
            'solder_mask_color'   => 'Green',
            'legend_color'        => 'White',
            'copper_weight_outer' => '1oz',
            'rosh_compliant'      => true,
        ];

        $orders = [
            [
                'order_no'        => 'JTR-2026-0001',
                'line_id'         => $lines['CNC-DRL']->id,
                'product_type_id' => $pt['PCB-4L']->id,
                'planned_qty'     => 100,
                'status'          => WorkOrder::STATUS_IN_PROGRESS,
                'priority'        => 5,
                'due_date'        => now()->addDays(3),
                'planned_start_at'=> now()->setTime(6, 0),
                'planned_end_at'  => now()->addDays(3)->setTime(14, 0),
                'description'     => '4-Layer PCB for automotive ECU — 100×80mm, ENIG, IPC Class 2',
                'extra_data'      => array_merge($pcbFields, [
                    'pcb_part_number'   => 'PART-ECU-4L-001',
                    'pcb_revision'      => 'Rev B',
                    'sap_order_number'  => 'SAP-1000001',
                    'layer_count'       => 4,
                    'board_thickness'   => 1.6,
                    'board_dimensions'  => '100×80',
                    'panel_array'       => '3×4',
                    'min_trace_space'   => 4,
                    'min_hole_size'     => 0.3,
                ]),
            ],
            [
                'order_no'        => 'JTR-2026-0002',
                'line_id'         => $lines['PISM']->id,
                'product_type_id' => $pt['PCB-2L']->id,
                'planned_qty'     => 250,
                'status'          => WorkOrder::STATUS_IN_PROGRESS,
                'priority'        => 4,
                'due_date'        => now()->addDays(2),
                'planned_start_at'=> now()->setTime(8, 0),
                'planned_end_at'  => now()->addDays(2)->setTime(18, 0),
                'description'     => 'Double-sided PCB — industrial controller board, OSP finish',
                'extra_data'      => array_merge($pcbFields, [
                    'pcb_part_number'   => 'PART-IND-2L-007',
                    'pcb_revision'      => 'Rev A',
                    'sap_order_number'  => 'SAP-1000002',
                    'layer_count'       => 2,
                    'board_thickness'   => 1.6,
                    'surface_finish'    => 'OSP',
                    'board_dimensions'  => '150×100',
                    'panel_array'       => '2×3',
                    'min_trace_space'   => 6,
                    'min_hole_size'     => 0.4,
                ]),
            ],
            [
                'order_no'        => 'JTR-2026-0003',
                'line_id'         => $lines['BBT']->id,
                'product_type_id' => $pt['PCB-4L']->id,
                'planned_qty'     => 50,
                'status'          => WorkOrder::STATUS_ACCEPTED,
                'priority'        => 3,
                'due_date'        => now()->addDays(5),
                'planned_start_at'=> now()->addDay()->setTime(6, 0),
                'planned_end_at'  => now()->addDays(5)->setTime(14, 0),
                'description'     => '4-Layer PCB — telecom board, LF-HASL finish',
                'extra_data'      => array_merge($pcbFields, [
                    'pcb_part_number'   => 'PART-TEL-4L-003',
                    'pcb_revision'      => 'Rev C',
                    'sap_order_number'  => 'SAP-1000003',
                    'layer_count'       => 4,
                    'board_thickness'   => 2.0,
                    'surface_finish'    => 'HASL_LF',
                    'board_dimensions'  => '200×150',
                    'panel_array'       => '2×2',
                    'min_trace_space'   => 5,
                    'min_hole_size'     => 0.35,
                ]),
            ],
            [
                'order_no'        => 'JTR-2026-0004',
                'line_id'         => $lines['IL-PHOTO']->id,
                'product_type_id' => $pt['PCB-6L']->id,
                'planned_qty'     => 30,
                'status'          => WorkOrder::STATUS_PENDING,
                'priority'        => 4,
                'due_date'        => now()->addDays(7),
                'planned_start_at'=> now()->addDays(2)->setTime(6, 0),
                'planned_end_at'  => now()->addDays(7)->setTime(14, 0),
                'description'     => '6-Layer PCB — server NIC card, ENIG, IPC Class 2',
                'extra_data'      => array_merge($pcbFields, [
                    'pcb_part_number'   => 'PART-SRV-6L-002',
                    'pcb_revision'      => 'Rev A',
                    'sap_order_number'  => 'SAP-1000004',
                    'layer_count'       => 6,
                    'board_thickness'   => 2.4,
                    'board_dimensions'  => '170×120',
                    'panel_array'       => '2×3',
                    'min_trace_space'   => 3.5,
                    'min_hole_size'     => 0.25,
                ]),
            ],
            [
                'order_no'        => 'JTR-2026-0005',
                'line_id'         => $lines['FQC-PACK']->id,
                'product_type_id' => $pt['PCB-4L']->id,
                'planned_qty'     => 75,
                'produced_qty'    => 75,
                'status'          => WorkOrder::STATUS_DONE,
                'priority'        => 2,
                'due_date'        => now()->subDay(),
                'planned_start_at'=> now()->subDays(5)->setTime(6, 0),
                'planned_end_at'  => now()->subDay()->setTime(14, 0),
                'completed_at'    => now()->subHours(4),
                'description'     => '4-Layer PCB — power supply board, COMPLETED',
                'extra_data'      => array_merge($pcbFields, [
                    'pcb_part_number'   => 'PART-PSU-4L-005',
                    'pcb_revision'      => 'Rev B',
                    'sap_order_number'  => 'SAP-1000005',
                    'layer_count'       => 4,
                    'board_thickness'   => 1.6,
                    'board_dimensions'  => '90×60',
                    'panel_array'       => '4×5',
                    'min_trace_space'   => 5,
                    'min_hole_size'     => 0.4,
                ]),
            ],
            // Unassigned — in backlog for scheduling
            [
                'order_no'        => 'JTR-2026-0006',
                'line_id'         => null,
                'product_type_id' => $pt['PCB-HDI']->id,
                'planned_qty'     => 20,
                'status'          => WorkOrder::STATUS_PENDING,
                'priority'        => 5,
                'due_date'        => now()->addDays(10),
                'description'     => 'HDI PCB — smartphone module, ENIG, IPC Class 3 — AWAITING LINE ASSIGNMENT',
                'extra_data'      => array_merge($pcbFields, [
                    'pcb_part_number'   => 'PART-HDI-001',
                    'pcb_revision'      => 'Rev A',
                    'sap_order_number'  => 'SAP-1000006',
                    'layer_count'       => 8,
                    'board_thickness'   => 1.0,
                    'ipc_class'         => 'Class3',
                    'board_dimensions'  => '60×40',
                    'panel_array'       => '5×8',
                    'min_trace_space'   => 2,
                    'min_hole_size'     => 0.1,
                ]),
            ],
            [
                'order_no'        => 'JTR-2026-0007',
                'line_id'         => null,
                'product_type_id' => $pt['PCB-2L']->id,
                'planned_qty'     => 500,
                'status'          => WorkOrder::STATUS_PENDING,
                'priority'        => 2,
                'due_date'        => now()->addDays(14),
                'description'     => 'Double-sided PCB — LED driver board — bulk order, backlog',
                'extra_data'      => array_merge($pcbFields, [
                    'pcb_part_number'   => 'PART-LED-2L-012',
                    'pcb_revision'      => 'Rev D',
                    'sap_order_number'  => 'SAP-1000007',
                    'layer_count'       => 2,
                    'board_thickness'   => 1.0,
                    'surface_finish'    => 'OSP',
                    'solder_mask_color' => 'Blue',
                    'board_dimensions'  => '50×30',
                    'panel_array'       => '6×10',
                    'min_trace_space'   => 8,
                    'min_hole_size'     => 0.5,
                ]),
            ],
        ];

        foreach ($orders as $order) {
            WorkOrder::updateOrCreate(
                ['order_no' => $order['order_no']],
                array_merge(['produced_qty' => 0], $order)
            );
        }

        // Generate additional realistic work orders spread over 60 days
        $pcbTypes = array_values($pt);
        $lineList = array_values(array_filter($lines));
        $statuses = [WorkOrder::STATUS_PENDING, WorkOrder::STATUS_ACCEPTED, WorkOrder::STATUS_IN_PROGRESS];

        for ($i = 8; $i <= 30; $i++) {
            $orderNo = sprintf('JTR-2026-%04d', $i);
            $line    = $lineList[array_rand($lineList)];
            $ptype   = $pcbTypes[array_rand($pcbTypes)];
            $daysOut = rand(1, 60);
            $qty     = rand(20, 300);
            $status  = $statuses[array_rand($statuses)];

            WorkOrder::updateOrCreate(
                ['order_no' => $orderNo],
                [
                    'line_id'          => $line->id,
                    'product_type_id'  => $ptype->id,
                    'planned_qty'      => $qty,
                    'produced_qty'     => 0,
                    'status'           => $status,
                    'priority'         => rand(1, 5),
                    'due_date'         => now()->addDays($daysOut),
                    'planned_start_at' => now()->addDays(rand(0, $daysOut - 1))->setTime(6, 0),
                    'planned_end_at'   => now()->addDays($daysOut)->setTime(18, 0),
                    'description'      => "PCB Lot {$orderNo} — scheduled production",
                    'extra_data'       => [
                        'sap_order_number' => 'SAP-' . (1000008 + $i),
                        'ipc_class'        => 'Class2',
                    ],
                ]
            );
        }
    }
}
