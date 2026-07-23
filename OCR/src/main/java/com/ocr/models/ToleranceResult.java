package com.ocr.models;

/**
 * Result of a tolerance-aware numeric extraction.
 *
 * <p>PCB specification sheets frequently express numeric values with an
 * explicit tolerance — for example:
 * <ul>
 *   <li>{@code 1.6 ± 10%}  → nominal=1.6, tolerance=10, toleranceType=PERCENT</li>
 *   <li>{@code 1.6 ± 0.16 mm} → nominal=1.6, tolerance=0.16, toleranceType=ABSOLUTE</li>
 *   <li>{@code 1.57 to 1.63 mm} → treated as a range, midpoint returned as nominal</li>
 * </ul>
 * </p>
 *
 * <p>The {@link #nominal} value is always populated when extraction succeeds.
 * {@link #tolerance} and {@link #toleranceType} are optional — they are
 * {@code null} when no tolerance text was found near the value.</p>
 */
public class ToleranceResult {

    /** Tolerance type discriminator. */
    public enum ToleranceType {
        /** Tolerance expressed as a percentage, e.g. ±10% */
        PERCENT,
        /** Tolerance expressed in absolute units (same units as the nominal), e.g. ±0.16 mm */
        ABSOLUTE
    }

    // ── Fields ─────────────────────────────────────────────────────────────────

    /** The nominal (central) value, e.g. {@code "1.6"}. Never null when extraction succeeds. */
    public final String nominal;

    /** The extracted tolerance value as a string, e.g. {@code "10"} or {@code "0.16"}.
     *  {@code null} if no tolerance was found. */
    public final String tolerance;

    /** Whether {@link #tolerance} is a percentage or an absolute amount.
     *  {@code null} if {@link #tolerance} is null. */
    public final ToleranceType toleranceType;

    /** The measurement unit, e.g. {@code "mm"}.
     *  {@code null} if the unit was not explicitly stated in the text. */
    public final String unit;

    /** Character position in the source text where the nominal value starts. */
    public final int startIndex;

    /** Character position in the source text where the nominal value ends. */
    public final int endIndex;

    // ── Constructors ────────────────────────────────────────────────────────────

    /**
     * Full constructor — nominal + tolerance.
     */
    public ToleranceResult(String nominal, String tolerance, ToleranceType toleranceType,
                           String unit, int startIndex, int endIndex) {
        this.nominal       = nominal;
        this.tolerance     = tolerance;
        this.toleranceType = toleranceType;
        this.unit          = unit;
        this.startIndex    = startIndex;
        this.endIndex      = endIndex;
    }

    /**
     * Convenience constructor for nominal-only results (no tolerance found).
     */
    public ToleranceResult(String nominal, String unit, int startIndex, int endIndex) {
        this(nominal, null, null, unit, startIndex, endIndex);
    }

    // ── Helpers ─────────────────────────────────────────────────────────────────

    /** Returns {@code true} if a tolerance was captured alongside the nominal value. */
    public boolean hasTolerance() {
        return tolerance != null && !tolerance.isBlank();
    }

    /**
     * Returns a human-readable string combining the nominal value and tolerance, e.g.
     * {@code "1.6 ±10%"} or {@code "1.6 ±0.16 mm"} or just {@code "1.6"}.
     */
    public String toDisplayString() {
        if (!hasTolerance()) {
            return nominal + (unit != null ? " " + unit : "");
        }
        String sign = "±";
        String suffix = toleranceType == ToleranceType.PERCENT ? "%" : (unit != null ? " " + unit : "");
        return nominal + " " + sign + tolerance + suffix;
    }

    @Override
    public String toString() {
        return "ToleranceResult{nominal='" + nominal + "'"
                + (hasTolerance() ? ", tolerance='" + tolerance + "' (" + toleranceType + ")" : "")
                + (unit != null ? ", unit='" + unit + "'" : "")
                + "}";
    }
}
