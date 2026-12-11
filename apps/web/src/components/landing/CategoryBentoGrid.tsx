"use client";

import React from "react";
import Link from "next/link";
import { BENTO_CATEGORIES } from "@/data/landingSeed";
import { BentoCategoryCard } from "./cards/BentoCategoryCard";

export function CategoryBentoGrid() {
  return (
    <section
      aria-label="Shop by Category editorial bento grid"
      className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8"
    >
      <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#0F6B4E] dark:text-[#34D399]">
            Curated Worlds
          </p>
          <h2 className="mt-1 font-display text-2xl font-extrabold tracking-tight text-[#1C1917] sm:text-3xl dark:text-[#F3F0EB]">
            Shop by Category
          </h2>
        </div>
        <Link
          href="/categories"
          className="text-xs font-bold text-[#0F6B4E] hover:underline dark:text-[#34D399]"
        >
          Browse all 65k+ items →
        </Link>
      </div>

      <div className="grid grid-cols-1 gap-4 md:grid-cols-12 lg:gap-5">
        {BENTO_CATEGORIES.map((tile, idx) => (
          <BentoCategoryCard key={tile.title} tile={tile} index={idx} />
        ))}
      </div>
    </section>
  );
}
