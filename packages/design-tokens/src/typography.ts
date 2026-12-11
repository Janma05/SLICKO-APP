/**
 * Slicko Typography System — Plus Jakarta Sans (Display/Headings) + Inter (UI/Body)
 * Includes tabular-nums helpers for ₹ INR prices, MRPs, discounts, ratings, and countdown timers.
 */

export const slickoFontFamilies = {
  display: ["Plus Jakarta Sans", "system-ui", "sans-serif"] as const,
  sans: ["Inter", "system-ui", "sans-serif"] as const,
  mono: ["JetBrains Mono", "ui-monospace", "monospace"] as const,
};

export const slickoTypeScale = {
  displayLarge: { fontSize: 32, lineHeight: 38, letterSpacing: -0.5, fontWeight: "700" },
  displayMedium: { fontSize: 26, lineHeight: 32, letterSpacing: -0.3, fontWeight: "700" },
  headlineLarge: { fontSize: 22, lineHeight: 28, letterSpacing: -0.2, fontWeight: "700" },
  headlineMedium: { fontSize: 19, lineHeight: 25, letterSpacing: -0.15, fontWeight: "600" },
  headlineSmall: { fontSize: 17, lineHeight: 22, letterSpacing: 0, fontWeight: "600" },
  titleLarge: { fontSize: 16, lineHeight: 22, letterSpacing: 0, fontWeight: "600" },
  titleMedium: { fontSize: 14, lineHeight: 20, letterSpacing: 0, fontWeight: "600" },
  bodyLarge: { fontSize: 15, lineHeight: 22, letterSpacing: 0, fontWeight: "400" },
  bodyMedium: { fontSize: 14, lineHeight: 20, letterSpacing: 0, fontWeight: "400" },
  bodySmall: { fontSize: 12, lineHeight: 16, letterSpacing: 0, fontWeight: "400" },
  labelLarge: { fontSize: 14, lineHeight: 18, letterSpacing: 0.1, fontWeight: "600" },
  labelMedium: { fontSize: 12, lineHeight: 16, letterSpacing: 0.2, fontWeight: "500" },
  labelSmall: { fontSize: 11, lineHeight: 14, letterSpacing: 0.2, fontWeight: "500" },
} as const;

export const tabularNumsWebStyle = {
  fontVariantNumeric: "tabular-nums" as const,
  fontFeatureSettings: '"tnum" 1',
};

export const tabularNumsNativeStyle = {
  fontVariant: ["tabular-nums"] as const,
};
