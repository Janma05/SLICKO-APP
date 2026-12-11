/** @type {import('tailwindcss').Config} */
module.exports = {
  theme: {
    extend: {
      colors: {
        slicko: {
          garnet: "#6E1A2B",
          "garnet-pressed": "#561321",
          "garnet-soft": "#F9EBEE",
          ivory: "#FDF8F5",
          "plum-ink": "#3A1D24",
          "velvet-canvas": "#14090D",
          "velvet-card": "#241219",
          "velvet-border": "#3A2029",
          "rose-ivory": "#F8EFEA",
          "antique-gold": "#C59B27",
          "antique-gold-dark": "#E2B84B",
          emerald: "#0F6B4E",
          "emerald-pressed": "#137A58",
          "emerald-bright": "#28A77E",
          "emerald-soft": "#E6F4EE",
          espresso: "#3A1D24",
          "espresso-pressed": "#4F2932",
          "espresso-soft": "#F3EAE4",
          cream: "#FDF8F5",
          "warm-border": "#EDE1D9",
          "oled-canvas": "#14090D",
          "oled-card": "#241219",
          "oled-border": "#3A2029",
          gold: "#C59B27",
        },
        status: {
          "delivered-bg": "#ECFDF5",
          "delivered-fg": "#047857",
          "shipped-bg": "#FFFBEB",
          "shipped-fg": "#B45309",
          "processing-bg": "#F0F9FF",
          "processing-fg": "#0369A1",
          "rose-bg": "#FFF1F2",
          "rose-fg": "#BE123C",
        },
      },
      fontFamily: {
        display: ["var(--font-jakarta)", "Plus Jakarta Sans", "system-ui", "sans-serif"],
        editorial: ["var(--font-playfair)", "Playfair Display", "Georgia", "serif"],
        sans: ["var(--font-inter)", "Inter", "system-ui", "sans-serif"],
      },
      borderRadius: {
        "2xl": "1.25rem",
        "3xl": "1.5rem",
      },
      spacing: {
        touch: "3rem",
      },
    },
  },
  plugins: [],
};
