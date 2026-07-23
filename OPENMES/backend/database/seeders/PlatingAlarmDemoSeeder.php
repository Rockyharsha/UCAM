<?php

namespace Database\Seeders;

use App\Models\Batch;
use App\Models\BatchStep;
use App\Models\Line;
use App\Models\ProcessTemplate;
use App\Models\ProductType;
use App\Models\User;
use App\Models\WorkOrder;
use App\Models\Workstation;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;
use Spatie\Permission\Models\Role;

/**
 * Plating & BBT Alarm Demo Seeder — Ascent Circuits PCB
 * -------------------------------------------------------
 * Seeds realistic demo work orders and in-progress batches that simulate
 * the four MES integration scenarios described during the factory visit:
 *
 *  SCENARIO A — Plating: Rectifier Overheat
 *    WO-PLATE-001  is IN_PROGRESS at the Cu plating step.
 *    Bath temp has exceeded 35°C; a PLATE_RECTIFIER_OVERHEAT issue is open.
 *    Operator must verify ice bath and acknowledge or escalate.
 *
 *  SCENARIO B — Plating: Water Level Low
 *    WO-PLATE-002  is IN_PROGRESS at the Cu plating step.
 *    Bath water level sensor has triggered LOW; a PLATE_WATER_LEVEL_LOW
 *    issue is open. Operator must open the auto-dosing valve.
 *
 *  SCENARIO C — Plating: SES Line Speed Mismatch
 *    WO-PLATE-003  has base Cu 105 µm (total 135 µm after plating).
 *    MES calculated SES line speed = 0.75 m/min; machine is set to 1.5 m/min.
 *    A PLATE_LINE_SPEED_MISMATCH issue is open — WO is BLOCKED.
 *
 *  SCENARIO D — BBT: Failure with Disposition
 *    WO-BBT-001  is at the BBT step (EMX6151).
 *    3 boards tested; board serial SN-003 FAILED (isolation 2 MΩ < spec 10 MΩ).
 *    PCB_ISOLATION_FAIL issue raised; QC disposition = Scrapped.
 *
 * Prerequisites: run AscentCircuitsPcbSeeder first.
 *
 * Run with:
 *   docker compose exec backend php artisan db:seed --class=PlatingAlarmDemoSeeder
 */
class PlatingAlarmDemoSeeder extends Seeder
{
    public function run(): void
    {
        $this->command->info('🔌 Plating & BBT Alarm Demo Seeder — starting...');

        // Resolve lines and workstations seeded by AscentCircuitsPcbSeeder
        $lines        = $this->resolveLines();
        $workstations = $this->resolveWorkstations();
        $productTypes = $this->resolveProductTypes();
        $template     = $this->resolveTemplate($productTypes);

        $users = $this->seedDemoUsers($lines);

        $this->seedScenarioA($lines, $productTypes, $template, $workstations, $users);
        $this->seedScenarioB($lines, $productTypes, $template, $workstations, $users);
        $this->seedScenarioC($lines, $productTypes, $template, $workstations, $users);
        $this->seedScenarioD($lines, $productTypes, $template, $workstations, $users);

        $this->command->info('✅ Plating & BBT Alarm Demo Seeder — complete!');
        $this->command->info('   Demo scenarios visible in Work Orders and Andon/Issues panels.');
    }

    // ══════════════════════════════════════════════════════════════════
    // RESOLVE — look up records created by AscentCircuitsPcbSeeder
    // ══════════════════════════════════════════════════════════════════

    private function resolveLines(): array
    {
        $codes = ['OL-PHOTO', 'BBT'];
        $result = [];
        foreach ($codes as $code) {
            $line = Line::where('code', $code)->first();
            if ($line) {
                $result[$code] = $line;
            }
        }
        return $result;
    }

    private function resolveWorkstations(): array
    {
        $codes = [
            'PLATE-BATH-CU', 'PLATE-RECT-1', 'PLATE-ICE-1',
            'SES-ETCH-1',    'SES-STRIP1',   'SES-STRIP2',
            'BBT-EMX-1',     'BBT-MACHO-1',  'BBT-MU2K-1',
            'OL-PLATE-1',    // fallback if sub-stations not yet seeded
            'BBT-FP-1',      // fallback
        ];
        $result = [];
        foreach ($codes as $code) {
            $ws = Workstation::where('code', $code)->first();
            if ($ws) {
                $result[$code] = $ws;
            }
        }
        return $result;
    }

    private function resolveProductTypes(): array
    {
        $codes = ['PCB-4L', 'PCB-2L'];
        $result = [];
        foreach ($codes as $code) {
            $pt = ProductType::where('code', $code)->first();
            if ($pt) {
                $result[$code] = $pt;
            }
        }
        return $result;
    }

    private function resolveTemplate(array $productTypes): ?ProcessTemplate
    {
        if (empty($productTypes['PCB-4L'])) {
            return null;
        }
        return ProcessTemplate::where('product_type_id', $productTypes['PCB-4L']->id)
            ->where('is_active', true)
            ->first();
    }

    // ══════════════════════════════════════════════════════════════════
    // DEMO USERS — Plating technician + QC inspector
    // ══════════════════════════════════════════════════════════════════

    private function seedDemoUsers(array $lines): array
    {
        $operatorRole = Role::where('name', 'Operator')->first();
        $users = [];

        $defs = [
            'plating.tech' => [
                'username' => 'plate.tech',
                'name'     => 'Ramesh Iyer (Plating Technician)',
                'email'    => 'plating.tech@ascent.local',
                'lines'    => ['OL-PHOTO'],
            ],
            'bbt.inspector' => [
                'username' => 'bbt.inspector',
                'name'     => 'Kavitha Nair (BBT QC Inspector)',
                'email'    => 'bbt.inspector@ascent.local',
                'lines'    => ['BBT'],
            ],
        ];

        foreach ($defs as $key => $def) {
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
            $users[$key] = $user;
        }

        return $users;
    }

    // ══════════════════════════════════════════════════════════════════
    // HELPER — create or retrieve an issue/andon record
    // ══════════════════════════════════════════════════════════════════

    private function createIssue(
        WorkOrder $wo,
        ?Workstation $ws,
        string $issueCode,
        string $title,
        string $description,
        bool $isBlocking = true,
        string $status = 'open'
    ): void {
        $issueType = DB::table('issue_types')->where('code', $issueCode)->first();
        if (!$issueType) {
            $this->command->warn("    ⚠ Issue type [{$issueCode}] not found — skipping.");
            return;
        }

        DB::table('issues')->updateOrInsert(
            [
                'work_order_id'   => $wo->id,
                'issue_type_id'   => $issueType->id,
            ],
            [
                'workstation_id'  => $ws?->id,
                'title'           => $title,
                'description'     => $description,
                'status'          => $status,
                'is_blocking'     => $isBlocking,
                'severity'        => $issueType->severity ?? 'HIGH',
                'raised_at'       => now()->subMinutes(rand(5, 30)),
                'created_at'      => now(),
                'updated_at'      => now(),
            ]
        );
    }

    // ══════════════════════════════════════════════════════════════════
    // SHARED — seed a batch with steps marked up to a given step
    // ══════════════════════════════════════════════════════════════════

    private function seedBatchWithProgress(
        WorkOrder $wo,
        ?ProcessTemplate $template,
        User $operator,
        int $batchNumber,
        int $currentStep
    ): ?Batch {
        if (!$template) {
            return null;
        }

        $startedAt = now()->subHours(rand(2, 8));

        $batch = Batch::updateOrCreate(
            ['work_order_id' => $wo->id, 'batch_number' => $batchNumber],
            [
                'target_qty'   => $wo->planned_qty,
                'produced_qty' => 0,
                'status'       => Batch::STATUS_IN_PROGRESS,
                'started_at'   => $startedAt,
                'lot_number'   => 'LOT-PLATE-' . str_pad((string) $wo->id, 4, '0', STR_PAD_LEFT),
                'lot_assigned_at' => 'on_start',
                'scrap_qty'    => 0,
            ]
        );

        $templateSteps = DB::table('template_steps')
            ->where('process_template_id', $template->id)
            ->orderBy('step_number')
            ->get();

        foreach ($templateSteps as $tStep) {
            $stepNo = (int) $tStep->step_number;

            if ($stepNo < $currentStep) {
                $status          = BatchStep::STATUS_DONE;
                $startedStepAt   = $startedAt->copy()->addMinutes($stepNo * 20);
                $completedStepAt = $startedStepAt->copy()->addMinutes((int) ($tStep->estimated_duration_minutes ?? 20));
            } elseif ($stepNo === $currentStep) {
                $status          = BatchStep::STATUS_IN_PROGRESS;
                $startedStepAt   = $startedAt->copy()->addMinutes($stepNo * 20);
                $completedStepAt = null;
            } else {
                $status          = BatchStep::STATUS_PENDING;
                $startedStepAt   = null;
                $completedStepAt = null;
            }

            $duration = $completedStepAt && $startedStepAt
                ? $completedStepAt->diffInMinutes($startedStepAt)
                : null;

            BatchStep::updateOrCreate(
                ['batch_id' => $batch->id, 'step_number' => $stepNo],
                [
                    'name'             => $tStep->name,
                    'instruction'      => $tStep->instruction,
                    'workstation_id'   => $tStep->workstation_id,
                    'status'           => $status,
                    'started_at'       => $startedStepAt,
                    'completed_at'     => $completedStepAt,
                    'duration_minutes' => $duration,
                    'started_by_id'    => $startedStepAt ? $operator->id : null,
                    'completed_by_id'  => $completedStepAt ? $operator->id : null,
                ]
            );
        }

        return $batch;
    }

    // ══════════════════════════════════════════════════════════════════
    // SCENARIO A — Rectifier Overheat (CRITICAL alarm)
    // ══════════════════════════════════════════════════════════════════

    private function seedScenarioA(
        array $lines, array $pt, ?ProcessTemplate $template, array $ws, array $users
    ): void {
        $this->command->info('  → Scenario A: Rectifier Overheat...');

        $wo = WorkOrder::updateOrCreate(
            ['order_no' => 'WO-PLATE-001'],
            [
                'line_id'         => $lines['OL-PHOTO']->id ?? null,
                'product_type_id' => $pt['PCB-4L']->id ?? null,
                'planned_qty'     => 80,
                'produced_qty'    => 0,
                'status'          => WorkOrder::STATUS_IN_PROGRESS,
                'priority'        => 5,
                'due_date'        => now()->addHours(6),
                'description'     => '[DEMO A] 4L PCB — Automotive ECU board. CRITICAL: Rectifier overheat alarm active on Cu plating bath.',
                'extra_data'      => [
                    'pcb_part_number'       => 'PART-ECU-4L-DEMO-A',
                    'sap_order_number'      => 'SAP-DEMO-0001',
                    'layer_count'           => 4,
                    'base_cu_thickness_um'  => '35',
                    'total_cu_thickness_um' => 65,
                    'plating_area_sqm'      => 0.4,
                    'ses_line_speed_mpm'    => 1.35,
                    'bath_temp_actual_c'    => 38.2,  // OVER LIMIT — triggers alarm
                    'rectifier_current_a'   => 42.0,
                ],
            ]
        );

        // Step 12 = Plating step in the 4L template (IN_PROGRESS)
        $this->seedBatchWithProgress($wo, $template, $users['plating.tech'], 1, 12);

        // Raise the alarm issue
        $this->createIssue(
            $wo,
            $ws['PLATE-RECT-1'] ?? null,
            'PLATE_RECTIFIER_OVERHEAT',
            'Rectifier Overheat — Bath Temp 38.2°C (Limit: 35°C)',
            "OPC-UA signal bath_temp = 38.2°C exceeded threshold of 35°C on Rectifier Unit #1.\n\n" .
            "Background: The rectifier drives electrolytic Cu deposition (PCB = cathode, Cu balls = anode). " .
            "The reaction heats the bath water. The ice bath below should cool it back down and return cool water to the bath. " .
            "If temperature exceeds 35°C, the rectifier can overheat — fire risk during reaction.\n\n" .
            "REQUIRED ACTIONS:\n" .
            "1. Verify ice bath cooler pump is running (PLATE-ICE-1).\n" .
            "2. If pump is OFF → restart ice bath pump.\n" .
            "3. If pump is ON but temp still rising → pause plating, notify Shift Supervisor.\n" .
            "4. Do NOT resume plating until bath temp drops below 28°C.\n" .
            "5. Record corrective action taken in issue notes before closing.",
            true,
            'open'
        );
    }

    // ══════════════════════════════════════════════════════════════════
    // SCENARIO B — Water Level Low (HIGH alarm)
    // ══════════════════════════════════════════════════════════════════

    private function seedScenarioB(
        array $lines, array $pt, ?ProcessTemplate $template, array $ws, array $users
    ): void {
        $this->command->info('  → Scenario B: Bath Water Level Low...');

        $wo = WorkOrder::updateOrCreate(
            ['order_no' => 'WO-PLATE-002'],
            [
                'line_id'         => $lines['OL-PHOTO']->id ?? null,
                'product_type_id' => $pt['PCB-2L']->id ?? null,
                'planned_qty'     => 150,
                'produced_qty'    => 0,
                'status'          => WorkOrder::STATUS_IN_PROGRESS,
                'priority'        => 4,
                'due_date'        => now()->addHours(8),
                'description'     => '[DEMO B] 2L PCB — Industrial controller board. HIGH: Plating bath water level LOW alarm.',
                'extra_data'      => [
                    'pcb_part_number'       => 'PART-IND-2L-DEMO-B',
                    'sap_order_number'      => 'SAP-DEMO-0002',
                    'layer_count'           => 2,
                    'base_cu_thickness_um'  => '35',
                    'total_cu_thickness_um' => 65,
                    'plating_area_sqm'      => 0.38,
                    'bath_temp_actual_c'    => 24.5,
                    'rectifier_current_a'   => 38.0,
                ],
            ]
        );

        $this->seedBatchWithProgress($wo, $template, $users['plating.tech'], 1, 12);

        $this->createIssue(
            $wo,
            $ws['PLATE-BATH-CU'] ?? null,
            'PLATE_WATER_LEVEL_LOW',
            'Copper Plating Bath — Water Level LOW',
            "OPC-UA signal water_level = LOW on Copper Plating Bath (PLATE-BATH-CU).\n\n" .
            "Background: The plating bath requires a minimum water level to maintain correct chemical concentrations and " .
            "ensure even Cu deposition on all panel surfaces. Low level causes uneven plating and chemistry drift.\n\n" .
            "REQUIRED ACTIONS:\n" .
            "1. Automatic valve option: Activate the air-piston controlled supply valve.\n" .
            "   The air-piston mechanism: compressed air pumped from below raises the piston, opening the valve so water flows in.\n" .
            "   → Control via CDS (Chemical Dosing System) panel or MES command (if OPC-UA write enabled).\n" .
            "2. Manual option: Open manual fill valve at the bath.\n" .
            "3. Monitor level sensor — alarm clears automatically once level reaches NORMAL.\n" .
            "4. Do NOT adjust chemistry concentrations until level is restored (topping up changes g/L ratios).",
            true,
            'open'
        );
    }

    // ══════════════════════════════════════════════════════════════════
    // SCENARIO C — SES Line Speed Mismatch (HIGH alarm, BLOCKING)
    // ══════════════════════════════════════════════════════════════════

    private function seedScenarioC(
        array $lines, array $pt, ?ProcessTemplate $template, array $ws, array $users
    ): void {
        $this->command->info('  → Scenario C: SES Line Speed Mismatch...');

        $wo = WorkOrder::updateOrCreate(
            ['order_no' => 'WO-PLATE-003'],
            [
                'line_id'         => $lines['OL-PHOTO']->id ?? null,
                'product_type_id' => $pt['PCB-4L']->id ?? null,
                'planned_qty'     => 40,
                'produced_qty'    => 0,
                'status'          => WorkOrder::STATUS_IN_PROGRESS,
                'priority'        => 4,
                'due_date'        => now()->addHours(10),
                'description'     => '[DEMO C] 4L PCB — High-power board (3oz Cu). BLOCKED: SES line speed mismatch — MES recipe vs machine setting.',
                'extra_data'      => [
                    'pcb_part_number'       => 'PART-PWR-4L-DEMO-C',
                    'sap_order_number'      => 'SAP-DEMO-0003',
                    'layer_count'           => 4,
                    // 3oz base Cu = 105 µm + 30 µm plating = 135 µm total
                    // Requires SLOW roller speed — more time to etch away thick Cu
                    'base_cu_thickness_um'  => '105',
                    'total_cu_thickness_um' => 135,
                    'ses_line_speed_mpm'    => 0.75,  // MES RECIPE: slow (135µm = most Cu to etch)
                    // Machine is currently set to 1.5 m/min (wrong — left from previous 35µm job)
                    'plating_area_sqm'      => 0.42,
                    'bath_temp_actual_c'    => 25.1,
                    'rectifier_current_a'   => 55.0,
                ],
            ]
        );

        $this->seedBatchWithProgress($wo, $template, $users['plating.tech'], 1, 13);

        $this->createIssue(
            $wo,
            $ws['SES-ETCH-1'] ?? null,
            'PLATE_LINE_SPEED_MISMATCH',
            'SES Line Speed Mismatch — Recipe: 0.75 m/min | Machine: 1.50 m/min',
            "MES recipe for PART-PWR-4L-DEMO-C requires SES roller speed = 0.75 m/min.\n" .
            "Current machine setting detected: 1.50 m/min (previous job setting, not updated).\n\n" .
            "WHY THIS MATTERS:\n" .
            "Base Cu = 105 µm (3 oz) + 30 µm plating = 135 µm total Cu to etch away.\n" .
            "Compare: a 35 µm base + 30 µm plating = 65 µm board at the previous job used 1.50 m/min.\n" .
            "Running 135 µm boards at 1.50 m/min = insufficient etch time → residual Cu left → SHORT CIRCUITS.\n\n" .
            "REQUIRED ACTIONS:\n" .
            "1. STOP the SES line immediately — do NOT run panels at wrong speed.\n" .
            "2. Set SES conveyor/roller speed to 0.75 m/min as per MES recipe.\n" .
            "3. Confirm speed setting on HMI matches MES recipe, then acknowledge this issue.\n" .
            "4. Run a test panel (dummy) and measure etch result before running production panels.\n\n" .
            "NOTE: MES calculates line speed automatically from base_cu_thickness_um field.\n" .
            "Once OPC-UA write integration is active, MES will push speed directly to PLC.",
            true,
            'open'
        );
    }

    // ══════════════════════════════════════════════════════════════════
    // SCENARIO D — BBT Failure with Disposition (board scrapped)
    // ══════════════════════════════════════════════════════════════════

    private function seedScenarioD(
        array $lines, array $pt, ?ProcessTemplate $template, array $ws, array $users
    ): void {
        $this->command->info('  → Scenario D: BBT Isolation Failure + Disposition...');

        $wo = WorkOrder::updateOrCreate(
            ['order_no' => 'WO-BBT-001'],
            [
                'line_id'         => $lines['BBT']->id ?? null,
                'product_type_id' => $pt['PCB-4L']->id ?? null,
                'planned_qty'     => 50,
                'produced_qty'    => 47,  // 50 tested, 3 failed → 47 passed to FQC
                'status'          => WorkOrder::STATUS_IN_PROGRESS,
                'priority'        => 3,
                'due_date'        => now()->addHours(4),
                'description'     => '[DEMO D] 4L PCB — Telecom board. BBT complete: 47 pass, 3 fail (PCB_ISOLATION_FAIL). Disposition: Scrapped.',
                'extra_data'      => [
                    'pcb_part_number'      => 'PART-TEL-4L-DEMO-D',
                    'sap_order_number'     => 'SAP-DEMO-0004',
                    'layer_count'          => 4,
                    // BBT actuals from questionnaire
                    'bbt_machine_used'     => 'EMX6151',
                    'bbt_test_voltage_v'   => 200,
                    'bbt_isolation_mohm'   => 2.1,    // FAILED boards measured 2.1 MΩ (spec ≥10 MΩ)
                    'bbt_continuity_ohm'   => 8.4,    // Passed
                    'bbt_pass_count'       => 47,
                    'bbt_fail_count'       => 3,
                    'surface_finish'       => 'HASL_LF',
                    'ipc_class'            => 'Class2',
                ],
            ]
        );

        // Step 19 = BBT step in 4L template
        $this->seedBatchWithProgress($wo, $template, $users['bbt.inspector'], 1, 19);

        // Raise the BBT isolation failure issue
        $this->createIssue(
            $wo,
            $ws['BBT-EMX-1'] ?? null,
            'PCB_ISOLATION_FAIL',
            'BBT Isolation Failure — 3 Boards (SN-003, SN-027, SN-041) | Measured: 2.1 MΩ | Spec: ≥10 MΩ',
            "EMX6151 auto flying probe test completed for WO-BBT-001 (PART-TEL-4L-DEMO-D).\n\n" .
            "TEST RESULTS:\n" .
            "  Total boards tested : 50\n" .
            "  PASS                : 47\n" .
            "  FAIL (isolation)    : 3\n\n" .
            "FAILING BOARDS:\n" .
            "  SN-003: isolation = 2.1 MΩ (spec ≥10 MΩ) — Net 47 (GND-VBAT track)\n" .
            "  SN-027: isolation = 3.4 MΩ (spec ≥10 MΩ) — Net 82 (PWR-GND track)\n" .
            "  SN-041: isolation = 1.8 MΩ (spec ≥10 MΩ) — Net 47 (same net as SN-003)\n\n" .
            "ROOT CAUSE SUSPICION: Cu bridging between GND and VBAT tracks in inner layer (Net 47 recurring). " .
            "Likely cause: imaging or etch defect in inner layer of this panel lot.\n\n" .
            "DISPOSITION (per ACPL reject criteria — >20% of linked Cu area or >20% line width):\n" .
            "  SN-003: Short area covers 35% of track width → SCRAPPED\n" .
            "  SN-027: Short area covers 28% of track width → SCRAPPED\n" .
            "  SN-041: Short area covers 42% of track width → SCRAPPED\n\n" .
            "ACTION TAKEN:\n" .
            "  ✅ Boards marked with red sticker and segregated to FAILED bin.\n" .
            "  ✅ Failure codes logged in MES (PCB_ISOLATION_FAIL x3).\n" .
            "  ✅ SAP QM notification to be raised for this production order.\n" .
            "  ✅ 47 passing boards cleared for FQC.\n\n" .
            "NOTE: Recurring Net 47 failures on multiple serials suggests a process issue, not random defect. " .
            "Engineering review recommended before next lot of same part number.",
            true,
            'resolved'  // QC inspector has already dispositioned these
        );
    }
}
