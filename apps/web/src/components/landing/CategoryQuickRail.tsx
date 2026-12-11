"use client";

import React from "react";
import Link from "next/link";
import { motion } from "framer-motion";
import {
  Baby,
  Dumbbell,
  Home,
  Laptop,
  Shirt,
  ShoppingBasket,
  Sparkles,
  UserRound,
} from "lucide-react";
import {
  QUICK_CATEGORY_RAIL,
  SLICKO_EASE,
  type QuickCategoryItem,
} from "@/data/landingSeed";

const ICON_MAP: Record<QuickCategoryItem["iconKey"], React.ElementType> = {
  men: Shirt,
  women: UserRound,
  kids: Baby,
  electronics: Laptop,
  home: Home,
  beauty: Sparkles,
  grocery: ShoppingBasket,
  sports: Dumbbell,
};

export function CategoryQuickRail() {
  return (
    <section
      aria-label="Quick category shortcuts"
      className="mx-auto max-w-7xl px-4 py-6 sm:px-6 lg:px-8"
    >
      <div className="mb-4 flex items-center justify-between">
        <div>
          <p className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#0F6B4E] dark:text-[#34D399]">
            Instant Aisles
          </p>
          <h2 className="font-display text-xl font-extrabold tracking-tight text-[#1C1917] sm:text-2xl dark:text-[#F3F0EB]">
            Shop by Department
          </h2>
        </div>
        <Link
          href="/categories"
          className="text-xs font-bold text-[#0F6B4E] hover:underline dark:text-[#34D399]"
        >
          All Categories →
        </Link>
      </div>

      <div className="no-scrollbar flex gap-3 overflow-x-auto pb-2 pt-1 sm:grid sm:grid-cols-4 lg:grid-cols-8">
        {QUICK_CATEGORY_RAIL.map((item, idx) => {
          const Icon = ICON_MAP[item.iconKey];
          return (
            <motion.div
              key={item.label}
              initial={{ opacity: 0, y: 12 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.2 }}
              transition={{ duration: 0.35, delay: idx * 0.04, ease: SLICKO_EASE }}
              whileHover={{ y: -4 }}
              className="min-w-[92px] sm:min-w-0"
            >
              <Link
                href={`/shop?category=${item.slug}`}
                className="group flex flex-col items-center gap-2.5 rounded-[22px] border border-[#E7E2DA] bg-white px-3 py-4 text-center shadow-sm transition-all hover:border-[#0F6B4E]/45 hover:shadow-card-hover dark:border-[#24302C] dark:bg-[#151C1A]"
              >
                <span
                  className={`flex h-12 w-12 items-center justify-center rounded-2xl transition-transform duration-300 group-hover:scale-110 ${item.accentBg} ${item.accentText}`}
                >
                  <Icon className="h-5 w-5" />
                </span>
                <span className="font-display text-xs font-bold text-[#1C1917] transition-colors group-hover:text-[#0F6B4E] dark:text-[#F3F0EB] dark:group-hover:text-[#34D399]">
                  {item.label}
                </span>
              </Link>
            </motion.div>
          );
        })}
      </div>
    </section>
  );
}
