package com.ocr.mapping;

import com.ocr.models.FieldDefinition;
import com.ocr.models.ExtractionRule;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

/**
 * Loads field definitions and synonym rules from the Excel definitions file.
 */
public class ExcelFieldLoader {
    private static final Logger LOGGER = Logger.getLogger(ExcelFieldLoader.class.getName());

    public static List<FieldDefinition> loadFieldDefinitions(String excelPath) {
        List<FieldDefinition> definitions = new ArrayList<>();
        File file = new File(excelPath);

        if (!file.exists()) {
            LOGGER.warning("Excel field definition file not found: " + excelPath);
            return definitions;
        }

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            boolean firstRow = true;

            for (Row row : sheet) {
                if (firstRow) {
                    firstRow = false;
                    continue; // Skip header
                }

                Cell menuNameCell = row.getCell(0);
                if (menuNameCell == null || getCellValueAsString(menuNameCell).isEmpty()) {
                    continue; // Skip empty rows
                }

                String menuName = getCellValueAsString(menuNameCell);
                String sapFieldName = getCellValueAsString(row.getCell(1));
                String sqlFieldType = getCellValueAsString(row.getCell(2));
                String listValueStr = getCellValueAsString(row.getCell(3));
                String dbTable = getCellValueAsString(row.getCell(4));

                List<String> listValues = new ArrayList<>();
                if (!listValueStr.isEmpty()) {
                    String[] vals = listValueStr.split(",");
                    for (String val : vals) {
                        String trimmed = val.trim();
                        if (!trimmed.isEmpty()) {
                            listValues.add(trimmed);
                        }
                    }
                }

                FieldDefinition def = new FieldDefinition(menuName, sapFieldName, sqlFieldType, listValues, dbTable);
                definitions.add(def);
            }

            LOGGER.info("Loaded " + definitions.size() + " field definitions from Excel");

        } catch (Exception e) {
            LOGGER.severe("Failed to load Excel fields: " + e.getMessage());
        }

        return definitions;
    }

    /**
     * Converts FieldDefinitions into generalized ExtractionRules with
     * comprehensive domain-specific keywords/synonyms for each field.
     *
     * <p>This is the CRITICAL method for detection accuracy — every field
     * needs enough keyword coverage to find its value in varied real-world
     * PCB specification sheets.</p>
     */
    public static List<ExtractionRule> createRulesFromDefinitions(List<FieldDefinition> definitions) {
        List<ExtractionRule> rules = new ArrayList<>();

        for (FieldDefinition def : definitions) {
            String name = def.getMenuName();
            String upperName = name.toUpperCase();
            
            // Build primary keywords (synonyms used for anchoring)
            List<String> keywords = new ArrayList<>();
            keywords.add(name);
            
            // ━━━ Comprehensive domain-specific synonyms ━━━━━━━━━━━━━━━━━━━━━
            
            if (upperName.contains("THICKNESS")) {
                // ── PCB Finished Thickness (mm) ──
                // Anchors are tried in order — most specific first.
                // Phase 1 (strict anchor match) now runs before Phase 0, so for PDFs with
                // a clear "Final PCB thickness: 1.6mm" label the specific anchor returns
                // immediately and MATERIAL as a fallback is never reached.
                // "MATERIAL" is kept at the end to cover formats like:
                //   "MATERIAL OF PRINT CIRCUIT BOARD : 1.6\u00b110% MM"
                keywords.addAll(Arrays.asList(
                    "FINAL PCB THICKNESS",                // most specific — try first
                    "FINAL THICKNESS",
                    "PCB THICKNESS",
                    "BOARD THICKNESS",
                    "FINISHED THICKNESS",
                    "PCB FINISHED THICKNESS",
                    "OVERALL THICKNESS",
                    "BOARD FINISHED THICKNESS",
                    "TOTAL THICKNESS",
                    "LAMINATE THICKNESS",
                    "THICKNESS OF PCB",
                    "THICKNESS OF BOARD",
                    "THICKNESS OF PRINT CIRCUIT BOARD",   // e.g. "THICKNESS OF PRINT CIRCUIT BOARD : 1.6 MM"
                    "THICKNESS OF PRINTED CIRCUIT BOARD",
                    "FINISHED BOARD THICKNESS",
                    "NOMINAL THICKNESS",
                    "PWB THICKNESS",
                    "FINISHED PWB THICKNESS",
                    "MATERIAL THICKNESS",
                    "THK", "THKNS",
                    "THICKNESS",                          // generic fallback (requires mm/+/- unit suffix)
                    "MATERIAL"                            // last resort — covers "MATERIAL OF PRINT CIRCUIT BOARD : 1.6 MM"
                ));
            }


            else if (upperName.contains("PTH OR NPTH") || upperName.contains("PTH/NPTH")) {
                // ── PTH or NPTH ──
                keywords.addAll(Arrays.asList(
                    "PTH OR NPTH", "PTH/NPTH", "PLATED THROUGH HOLE",
                    "NON PLATED THROUGH HOLE", "PLATING TYPE",
                    "HOLE PLATING", "PLATED HOLES", "NON-PLATED",
                    "THROUGH HOLE TYPE"
                ));
            }

            else if (upperName.contains("FINAL FINISH") || upperName.contains("FINISH SIDE")) {
                // ── Final Finish Side ──
                keywords.addAll(Arrays.asList(
                    "FINAL FINISH", "FINISH SIDE", "SURFACE FINISH",
                    "FINAL FINISH SIDE", "FINISH TYPE",
                    "SURFACE FINISH TYPE", "PLATING FINISH",
                    "PAD FINISH", "SOLDER FINISH",
                    "COMPONENT SIDE FINISH", "SOLDER SIDE FINISH",
                    "BOTH SIDE FINISH", "BOTH SIDES FINISH",
                    "PLATING", "FINISH"
                ));
            }

            else if (upperName.contains("SM CURING")) {
                // ── SM Curing Type ──
                keywords.addAll(Arrays.asList(
                    "SOLDER MASK TYPE", "SM TYPE", "MASK CURE",
                    "SM CURING", "SOLDER MASK CURING",
                    "MASK CURING TYPE", "PHOTO IMAGEABLE",
                    "THERMAL CURE", "UV CURE", "PISM", "LPI MASK",
                    "LIQUID PHOTO IMAGEABLE", "LPI", "UV SM",
                    "THERMAL SM", "UVSM", "UV SOLDER MASK",
                    "THERMAL SOLDER MASK", "MASK TYPE",
                    "SM PROCESS"
                ));
            }

            else if (upperName.contains("SM FINISH SS")) {
                // ── SM Finish SS (Solder Side surface finish) ──
                keywords.addAll(Arrays.asList(
                    "SM FINISH SS", "SOLDER MASK FINISH SOLDER SIDE",
                    "FINISH SOLDER SIDE", "SS FINISH",
                    "SURFACE FINISH SOLDER SIDE",
                    "SOLDER SIDE SURFACE FINISH",
                    "BOTTOM FINISH", "BOTTOM SIDE FINISH",
                    "SECONDARY SIDE FINISH"
                ));
            }

            else if (upperName.contains("SM FINISH CS")) {
                // ── SM Finish CS (Component Side surface finish) ──
                keywords.addAll(Arrays.asList(
                    "SM FINISH CS", "SOLDER MASK FINISH COMPONENT SIDE",
                    "FINISH COMPONENT SIDE", "CS FINISH",
                    "SURFACE FINISH COMPONENT SIDE",
                    "COMPONENT SIDE SURFACE FINISH",
                    "TOP FINISH", "TOP SIDE FINISH",
                    "PRIMARY SIDE FINISH"
                ));
            }

            else if (upperName.contains("SM COLOR SS")) {
                // ── SM Color SS (Solder Mask Color - Solder Side) ──
                keywords.addAll(Arrays.asList(
                    "SOLDER MASK COLOR", "SM COLOR", "MASK COLOR",
                    "SOLDERMASK COLOR", "SOLDER MASK COLOUR",
                    "SM COLOUR", "MASK COLOUR",
                    "SOLDER MASK COLOR SS", "SM COLOR SS",
                    "SOLDER MASK SS", "SOLDER MASK SOLDER SIDE",
                    "SM COLOR SOLDER SIDE",
                    "SOLDER MASK", "SOLDERMASK",
                    "BOTTOM MASK COLOR", "BOTTOM SM COLOR",
                    "SECONDARY SIDE SM COLOR",
                    "MASK SS", "MASKING"
                ));
            }

            else if (upperName.contains("SM COLOR CS")) {
                // ── SM Color CS (Solder Mask Color - Component Side) ──
                keywords.addAll(Arrays.asList(
                    "SOLDER MASK COLOR", "SM COLOR", "MASK COLOR",
                    "SOLDERMASK COLOR", "SOLDER MASK COLOUR",
                    "SM COLOUR", "MASK COLOUR",
                    "SOLDER MASK COLOR CS", "SM COLOR CS",
                    "SOLDER MASK CS", "SOLDER MASK COMPONENT SIDE",
                    "SM COLOR COMPONENT SIDE",
                    "SOLDER MASK", "SOLDERMASK",
                    "TOP MASK COLOR", "TOP SM COLOR",
                    "PRIMARY SIDE SM COLOR",
                    "MASK CS", "MASKING"
                ));
            }

            else if (upperName.contains("LEGEND") && upperName.contains("COLOR") && upperName.contains("COMPONENT")) {
                // ── Legend Color Component Side ──
                keywords.addAll(Arrays.asList(
                    "LEGEND COLOR", "LEGEND COLOUR",
                    "LEGEND COLOR COMPONENT SIDE", "LEGEND CS",
                    "LEGEND PRINTING", "LEGEND PRINT",
                    "SILKSCREEN COLOR", "SILK SCREEN COLOR",
                    "SILKSCREEN COLOUR", "SILK SCREEN COLOUR",
                    "LP COLOR", "LP COLOUR",
                    "LP", "SYMBOL PRINT",
                    "LEGEND PRINTING COLOR", "LEGEND PRINTING COLOUR",
                    "COMPONENT MARKING COLOR", "COMPONENT MARKING",
                    "TOP LEGEND", "TOP LEGEND COLOR",
                    "TOP SILK", "TOP SILKSCREEN",
                    "PRIMARY SIDE LEGEND",
                    "IDENT", "IDENT COLOR", "COMPONENT IDENT",
                    "INK COLOR", "PRINT COLOR", "PRINT COLOUR",
                    "MARKING INK", "MARKING COLOR", "LEGEND"
                ));
            }

            else if (upperName.contains("LEGEND") && upperName.contains("COLOR") && upperName.contains("SOLDER")) {
                // ── Legend Color Solder Side ──
                keywords.addAll(Arrays.asList(
                    "LEGEND COLOR", "LEGEND COLOUR",
                    "LEGEND COLOR SOLDER SIDE", "LEGEND SS",
                    "LEGEND PRINTING", "LEGEND PRINT",
                    "SILKSCREEN COLOR", "SILK SCREEN COLOR",
                    "SILKSCREEN COLOUR", "SILK SCREEN COLOUR",
                    "LP COLOR", "LP COLOUR",
                    "LP", "SYMBOL PRINT",
                    "LEGEND PRINTING COLOR SOLDER", "BOTTOM LEGEND",
                    "BOTTOM LEGEND COLOR", "BOTTOM SILK",
                    "BOTTOM SILKSCREEN", "SECONDARY SIDE LEGEND",
                    "SOLDER SIDE LEGEND", "SS LEGEND",
                    "IDENT SS", "SOLDER SIDE IDENT", "LEGEND"
                ));
            }

            else if (upperName.contains("UL LOGO")) {
                // ── UL Logo Required ──
                keywords.addAll(Arrays.asList(
                    "UL MARK", "UL LOGO", "UL REQUIREMENT",
                    "UL MARKING", "UL CERTIFICATION",
                    "UNDERWRITERS", "UL REQUIRED", "UL LOGO REQUIRED",
                    "UL RECOGNIZED", "UL LISTING", "UL APPROVAL",
                    "UL FILE NO", "UL FILE NUMBER",
                    "SAFETY MARK", "SAFETY CERTIFICATION"
                ));
            }

            else if (upperName.contains("SCORING")) {
                // ── Scoring Required ──
                keywords.addAll(Arrays.asList(
                    "SCORING", "V-SCORING", "V SCORING",
                    "V-CUT", "VCUT", "V CUT",
                    "V-SCORE", "VSCORE", "V SCORE", "V~SCORE",
                    "V-GROOVE", "V GROOVE", "VGROOVE", "GROOVING",
                    "JUMP SCORING", "JUMP-SCORING", "JUMP SCORE",
                    "SCORE LINE", "SCORING LINE",
                    "SCORING REQUIRED", "PANEL SCORING"
                ));
            }

            else if (upperName.contains("VIA FILLING")) {
                // ── Via Filling Type ──
                keywords.addAll(Arrays.asList(
                    "VIA PLUG", "VIA FILL", "VIA FILLING",
                    "PLUGGED VIA", "FILLED VIA", "VIA PLUGGING",
                    "TENTED VIA", "VIA TENTING",
                    "RESIN FILL", "RESIN FILLING",
                    "EPOXY VIA", "EPOXY FILL", "EPOXY FILLING",
                    "SM PLUGGING", "SOLDER MASK PLUGGING",
                    "COPPER FILLING", "COPPER FILL",
                    "VIA PROTECTION", "HOLE PLUGGING",
                    "VIA COVERING", "HOLE FILL", "VIA HOLE"
                ));
            }

            else if (upperName.contains("VIA-IN-PAD") || upperName.contains("VIA IN PAD")) {
                // ── Via-in-Pad Technology Required ──
                keywords.addAll(Arrays.asList(
                    "VIP", "VIA IN PAD", "VIA-IN-PAD",
                    "VIAINPAD", "PAD VIA", "VIA IN PAD TECHNOLOGY",
                    "VIP TECHNOLOGY", "ACTIVE PAD VIA",
                    "VIA ON PAD", "VIA UNDER PAD"
                ));
            }

            else if (upperName.contains("PEELABLE")) {
                // ── Peelable Mask Required ──
                keywords.addAll(Arrays.asList(
                    "PEELABLE MASK", "PEELABLE SM", "PEELABLE SOLDER MASK",
                    "PSM", "PIM", "PEEL MASK", "PEELABLE",
                    "PEELOFF MASK", "PEEL OFF MASK",
                    "TEMPORARY MASK", "PEELABLE INK",
                    "PEELABLE RESIST", "BLUE PEEL",
                    "LATEX MASK", "PEELABLE LACQUER"
                ));
            }

            else if (upperName.contains("CARBON")) {
                // ── Carbon Printing Required ──
                keywords.addAll(Arrays.asList(
                    "CARBON INK", "CARBON CONTACT", "CARBON PRINT",
                    "CARBON PRINTING", "CONDUCTIVE CARBON",
                    "CARBON PAD", "CARBON PASTE",
                    "CARBON CONDUCTOR", "CARBON LAYER",
                    "CARBON BRIDGE", "CARBON ELEMENT"
                ));
            }

            else if (upperName.contains("IMPEDANCE")) {
                // ── Controlled Impedance Required ──
                keywords.addAll(Arrays.asList(
                    "IMPEDANCE CONTROL", "IMPEDANCE CTRL",
                    "CONTROLLED IMPEDANCE", "IMPEDANCE",
                    "DIFFERENTIAL IMPEDANCE", "SINGLE ENDED IMPEDANCE",
                    "IPC-2141", "IPC 2141",
                    "IMPEDANCE REQUIREMENT", "IMPEDANCE MATCHING",
                    "CHARACTERISTIC IMPEDANCE",
                    "IMPEDANCE TOLERANCE", "IMPEDANCE TEST",
                    "IMPEDANCE COUPON", "TDR TEST", "TDR"
                ));
            }

            else if (upperName.contains("PTH SLOTS") || upperName.contains("CUTOUT")) {
                // ── PTH Slots/Cutouts Required ──
                keywords.addAll(Arrays.asList(
                    "PTH SLOT", "PTH SLOTS", "PLATED SLOT",
                    "ROUTED SLOT", "ROUTING SLOT",
                    "OBLONG HOLE", "SLOT HOLE", "SLOTTED HOLE",
                    "CUTOUT", "BOARD CUTOUT", "INTERNAL CUTOUT",
                    "ROUTING", "MILLING", "ROUTED CUTOUT",
                    "PLATED CUTOUT", "PLATED ROUTING"
                ));
            }

            else if (upperName.contains("EDGE PLATING")) {
                // ── Edge Plating Required ──
                keywords.addAll(Arrays.asList(
                    "EDGE PLATED", "EDGE PLATING", "EDGE PLATE",
                    "SIDE PLATING", "SIDE PLATED",
                    "CASTELLATION", "CASTELLATED", "CASTELLATED HOLES",
                    // NOTE: "EDGE CONNECTOR" removed — edge connectors ≠ edge plating
                    "GOLD FINGER", "GOLD FINGERS",
                    "EDGE METALLIZATION", "BOARD EDGE PLATING",
                    "WRAP AROUND PLATING", "WRAP PLATING"
                ));
            }

            else if (upperName.contains("PRESS FIT")) {
                // ── Press Fit ──
                keywords.addAll(Arrays.asList(
                    "PRESSFIT", "PRESS-FIT", "PRESS FIT",
                    "PRESS FIT CONNECTOR", "PF HOLES",
                    "PRESS FIT HOLES", "COMPLIANT PIN",
                    "PRESS FIT PIN", "PRESSFIT HOLE",
                    "PRESS FIT TECHNOLOGY", "PRESS-FIT HOLE",
                    "FORCE FIT", "INTERFERENCE FIT",
                    "PRESS FIT ZONE"
                ));
            }

            ExtractionRule rule = new ExtractionRule(name, def.getSapFieldName(), def.getSqlFieldType(), def.getListValues(), keywords);
            rules.add(rule);
        }

        LOGGER.info("Created " + rules.size() + " extraction rules with expanded keywords");
        return rules;
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                double val = cell.getNumericCellValue();
                if (val == (long) val) {
                    return String.valueOf((long) val);
                } else {
                    return String.valueOf(val);
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }
}
