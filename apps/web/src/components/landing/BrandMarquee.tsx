"use client";

import React from "react";
import Link from "next/link";
import { ShieldCheck, Sparkles, Truck, Wallet } from "lucide-react";
import { PARTNER_BRANDS, TRUST_PILLS } from "@/data/landingSeed";

const PILL_ICONS = [Truck, ShieldCheck, Sparkles, Wallet];

export function BrandMarquee() {
  const repeatedBrands = [...PARTNER_BRANDS, ...PARTNER_BRANDS];

  return (
    <section
      aria-label="Official partner brands and trust guarantees"
      className="mx-auto max-w-7xl px-4 py-5 sm:px-6 lg:px-8"
    >
      <div className="overflow-hidden rounded-[24px] border border-[#E7E2DA] bg-white/90 py-4 shadow-sm dark:border-[#24302C] dark:bg-[#151C1A]/90">
        {/* Trust Guarantees Strip */}
        <div className="mb-3.5 flex flex-wrap items-center justify-center gap-2 border-b border-[#E7E2DA]/80 px-4 pb-3.5 dark:border-[#24302C]">
          {TRUST_PILLS.map((label, idx) => {
            const Icon = PILL_ICONS[idx % PILL_ICONS.length];
            return (
              <span
                key={label}
                className="inline-flex items-center gap-1.5 rounded-full bg-[#F7F3EE] px-3 py-1 text-[11px] font-semibold text-[#3B261D] dark:bg-[#1D2824] dark:text-[#D5DFDB]"
              >
                <Icon className="h-3.5 w-3.5 text-[#0F6B4E] dark:text-[#34D399]" />
                {label}
              </span>
            );
          })}
        </div>

        {/* Seamless Dual-Track Infinite Partner Marquee */}
        <div className="relative overflow-hidden">
          <div className="pointer-events-none absolute inset-y-0 left-0 z-10 w-16 bg-gradient-to-r from-white to-transparent dark:from-[#151C1A]" />
          <div className="pointer-events-none absolute inset-y-0 right-0 z-10 w-16 bg-gradient-to-l from-white to-transparent dark:from-[#151C1A]" />

          <div className="animate-slicko-marquee flex items-center gap-10 px-4">
            {repeatedBrands.map((brand, idx) => (
              <Link
                key={`${brand.slug}-${idx}`}
                href={`/shop?brand=${brand.slug}`}
                className="group flex shrink-0 items-center gap-2.5 px-2 py-1 transition-all duration-200"
              >
                <span className="h-2 w-2 rounded-full bg-[#E7E2DA] transition-colors group-hover:bg-[#0F6B4E] dark:bg-[#2E3D38] dark:group-hover:bg-[#34D399]" />
                <span className="font-display text-lg font-extrabold tracking-tight text-[#78716C] transition-colors duration-200 group-hover:text-[#0F6B4E] sm:text-xl dark:text-[#84958F] dark:group-hover:text-[#34D399]">
                  {brand.name}
                </span>
              </Link>
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}
