import type { Metadata } from "next";
import { Inter, Playfair_Display, Plus_Jakarta_Sans } from "next/font/google";
import "./globals.css";
import { AppProviders } from "@/providers/AppProviders";
import { TopUtilityBar } from "@/components/layout/TopUtilityBar";
import { AskSlickoDrawer } from "@/components/ai/AskSlickoDrawer";
import { ToastViewport } from "@/components/ui/toast";

const jakarta = Plus_Jakarta_Sans({
  subsets: ["latin"],
  weight: ["500", "600", "700", "800"],
  variable: "--font-jakarta",
  display: "swap",
});

const playfair = Playfair_Display({
  subsets: ["latin"],
  weight: ["600", "700", "800"],
  variable: "--font-playfair",
  display: "swap",
});

const inter = Inter({
  subsets: ["latin"],
  weight: ["400", "500", "600", "700"],
  variable: "--font-inter",
  display: "swap",
});

export const metadata: Metadata = {
  title: "Slicko — Shop Smart. Live Better.",
  description:
    "Royal Bridal Garnet & Velvet Night Indian multi-category e-commerce storefront with Bengaluru 60-Min Express delivery, Smart Wallet, Snap-to-Shop AI, and instant UPI checkout.",
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html
      lang="en-IN"
      suppressHydrationWarning
      className={`${jakarta.variable} ${playfair.variable} ${inter.variable}`}
    >
      <body className="min-h-screen bg-[#FDF8F5] text-[#3A1D24] antialiased transition-colors duration-200 dark:bg-[#14090D] dark:text-[#F8EFEA]">
        <AppProviders>
          <TopUtilityBar />
          {children}
          <AskSlickoDrawer />
          <ToastViewport />
        </AppProviders>
      </body>
    </html>
  );
}
