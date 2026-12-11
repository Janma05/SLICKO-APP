import type { Config } from "tailwindcss";
import slickoPreset from "@slicko/design-tokens/tailwind-preset";

const config: Config = {
  darkMode: ["class"],
  presets: [slickoPreset],
  content: [
    "./src/app/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/components/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/providers/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      boxShadow: {
        card: "0 1px 3px rgba(28, 25, 23, 0.05), 0 8px 24px -12px rgba(28, 25, 23, 0.08)",
        "card-hover": "0 12px 32px -12px rgba(15, 107, 78, 0.18)",
      },
    },
  },
  plugins: [],
};

export default config;
