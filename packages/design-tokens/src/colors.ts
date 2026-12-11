/**
 * Slicko Brand & Semantic Color System
 * Shared across Web (Next.js + Tailwind) and Mobile (NativeWind + Jetpack Compose).
 */

export const slickoColors = {
  brand: {
    emerald: "#0F6B4E",
    emeraldPressed: "#137A58",
    emeraldBright: "#28A77E",
    emeraldSoft: "#E6F4EE",
    emeraldDarkSoft: "#12352A",
    espresso: "#3B261D",
    espressoPressed: "#4D3429",
    espressoSoft: "#F3EAE5",
    espressoDarkSoft: "#2E221D",
    gold: "#F59E0B",
  },
  light: {
    canvas: "#F7F3EE",
    card: "#FFFFFF",
    surfaceVariant: "#EFEAE2",
    border: "#E7E2DA",
    borderStrong: "#D9D3C9",
    inkPrimary: "#1C1917",
    inkSecondary: "#5C5752",
  },
  dark: {
    canvas: "#0B0F0E",
    canvasElevated: "#0F1412",
    card: "#141C19",
    surfaceVariant: "#1D2824",
    border: "#24312C",
    borderStrong: "#32423C",
    inkPrimary: "#F3F0EB",
    inkSecondary: "#A6B2AC",
  },
  status: {
    delivered: {
      bgLight: "#ECFDF5",
      fgLight: "#047857",
      bgDark: "#0C2E22",
      fgDark: "#6EE7B7",
    },
    shipped: {
      bgLight: "#FFFBEB",
      fgLight: "#B45309",
      bgDark: "#2F210B",
      fgDark: "#FCD34D",
    },
    processing: {
      bgLight: "#F0F9FF",
      fgLight: "#0369A1",
      bgDark: "#0B2536",
      fgDark: "#7DD3FC",
    },
    outOfStock: {
      bgLight: "#FFF1F2",
      fgLight: "#BE123C",
      bgDark: "#341118",
      fgDark: "#FDA4AF",
    },
  },
} as const;

export type SlickoColors = typeof slickoColors;
