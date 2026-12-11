"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useTheme } from "next-themes";
import {
  LayoutDashboard,
  Moon,
  ShoppingBag,
  Sparkles,
  Store,
  Sun,
  WifiLow,
} from "lucide-react";
import { useEffect, useState } from "react";
import { useSlicko } from "@/providers/AppProviders";
import { cn } from "@/lib/utils";

export function TopUtilityBar() {
  const pathname = usePathname();
  const isAdmin = pathname.startsWith("/admin");
  const isSeller = pathname.startsWith("/seller");
  const { resolvedTheme, setTheme } = useTheme();
  const { liteMode, setLiteMode } = useSlicko();
  const [mounted, setMounted] = useState(false);

  useEffect(() => {
    setMounted(true);
  }, []);

  const isDark = mounted && resolvedTheme === "dark";

  return (
    <div className="sticky top-0 z-50 border-b border-[rgba(197,155,39,0.28)] bg-[#3A1D24] text-[#FDF8F5] dark:border-[rgba(226,184,75,0.22)] dark:bg-[#0E0609]">
      <div className="mx-auto flex h-11 max-w-7xl items-center justify-between gap-3 px-4 sm:px-6 lg:px-8">
        <div className="hidden items-center gap-2 text-xs text-[#F3DFD6] lg:flex">
          <Sparkles className="h-3.5 w-3.5 text-[#E2B84B]" />
          <span>Bengaluru Express Dispatch · Shop ₹500 &amp; Get ₹100 Cashback</span>
          <span className="tabular-nums rounded-full border border-[#E2B84B]/35 bg-[#6E1A2B]/80 px-2 py-0.5 font-mono text-[11px] font-semibold text-[#F8E09B]">
            SLICKO10 → -₹250
          </span>
        </div>

        <div className="flex flex-1 items-center justify-between gap-2 lg:flex-initial lg:justify-end">
          {/* Customer Storefront | Seller Portal | Admin Dashboard Switcher */}
          <div
            role="navigation"
            aria-label="Workspace mode switcher"
            className="inline-flex items-center rounded-full bg-black/30 p-0.5 ring-1 ring-[#E2B84B]/25"
          >
            <Link
              href="/"
              className={cn(
                "inline-flex min-h-[32px] items-center gap-1.5 rounded-full px-3 py-1 text-xs font-semibold transition-all",
                !isAdmin && !isSeller
                  ? "bg-[#6E1A2B] text-white shadow-sm dark:bg-[#E2B84B] dark:text-[#14090D]"
                  : "text-white/80 hover:text-white"
              )}
            >
              <ShoppingBag className="h-3.5 w-3.5" />
              <span>Storefront</span>
            </Link>
            <Link
              href="/seller"
              className={cn(
                "inline-flex min-h-[32px] items-center gap-1.5 rounded-full px-3 py-1 text-xs font-semibold transition-all",
                isSeller
                  ? "bg-[#6E1A2B] text-white shadow-sm dark:bg-[#E2B84B] dark:text-[#14090D]"
                  : "text-white/80 hover:text-white"
              )}
            >
              <Store className="h-3.5 w-3.5" />
              <span className="hidden sm:inline">Seller</span>
            </Link>
            <Link
              href="/admin"
              className={cn(
                "inline-flex min-h-[32px] items-center gap-1.5 rounded-full px-3 py-1 text-xs font-semibold transition-all",
                isAdmin
                  ? "bg-[#6E1A2B] text-white shadow-sm dark:bg-[#E2B84B] dark:text-[#14090D]"
                  : "text-white/80 hover:text-white"
              )}
            >
              <LayoutDashboard className="h-3.5 w-3.5" />
              <span>Admin</span>
            </Link>
          </div>

          <div className="flex items-center gap-1.5">
            {/* Data-Saver Lite Mode Solid Fallback Toggle */}
            <button
              type="button"
              onClick={() => setLiteMode(!liteMode)}
              aria-pressed={liteMode}
              title="Toggle Data-Saver Lite Mode (Solid surfaces)"
              className={cn(
                "inline-flex min-h-[32px] items-center gap-1 rounded-full border px-2.5 py-1 text-[11px] font-semibold transition",
                liteMode
                  ? "border-[#E2B84B] bg-[#E2B84B]/20 text-[#F8E09B]"
                  : "border-white/15 bg-white/10 text-white/85 hover:bg-white/20"
              )}
            >
              <WifiLow className="h-3.5 w-3.5" />
              <span className="hidden sm:inline">
                {liteMode ? "Lite On" : "Lite"}
              </span>
            </button>

            {/* Light / Dark Mode Toggle */}
            <button
              type="button"
              onClick={() => setTheme(isDark ? "light" : "dark")}
              aria-label="Toggle color theme"
              className="inline-flex min-h-[32px] items-center gap-1.5 rounded-full border border-white/15 bg-white/10 px-3 py-1 text-xs font-semibold text-white transition hover:bg-white/20"
            >
              {isDark ? (
                <>
                  <Sun className="h-3.5 w-3.5 text-[#E2B84B]" />
                  <span className="hidden sm:inline">Ivory</span>
                </>
              ) : (
                <>
                  <Moon className="h-3.5 w-3.5 text-[#F8E09B]" />
                  <span className="hidden sm:inline">Velvet</span>
                </>
              )}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
