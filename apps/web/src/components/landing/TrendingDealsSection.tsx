"use client";

import React, { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { AnimatePresence, motion } from "framer-motion";
import { ArrowRight, Clock, Flame, Zap } from "lucide-react";
import {
  FLASH_DEAL_SPOTLIGHTS,
  SLICKO_EASE,
  type FlashDealSpotlight,
  type LandingProduct,
} from "@/data/landingSeed";
import { formatCountdown } from "@/lib/utils";
import { useSlicko } from "@/providers/AppProviders";
import { FlashDealCard } from "./cards/FlashDealCard";
import { SlickoProductCard } from "./cards/SlickoProductCard";

const FILTER_TABS = [
  "Bestsellers",
  "New Arrivals",
  "Trending",
  "Under ₹999",
] as const;

type FilterTab = (typeof FILTER_TABS)[number];

interface TrendingDealsSectionProps {
  products: LandingProduct[];
  express60Min: boolean;
  onItemAdded?: () => void;
}

export function TrendingDealsSection({
  products,
  express60Min,
  onItemAdded,
}: TrendingDealsSectionProps) {
  const { addToCart } = useSlicko();
  const [activeTab, setActiveTab] = useState<FilterTab>("Bestsellers");
  const [countdownSec, setCountdownSec] = useState(4 * 3600 + 12 * 60 + 33);

  useEffect(() => {
    const id = window.setInterval(() => {
      setCountdownSec((prev) => (prev > 0 ? prev - 1 : 4 * 3600 + 12 * 60 + 33));
    }, 1000);
    return () => window.clearInterval(id);
  }, []);

  const { hours, minutes, seconds } = formatCountdown(countdownSec);

  const visibleProducts = useMemo(() => {
    const pool = express60Min
      ? products.filter((p) => p.express60Min)
      : products;

    const matched = pool.filter((p) => {
      if (activeTab === "Under ₹999") {
        return (
          p.isUnder999 ||
          p.variants.some((v) => v.sellingPrice <= 999)
        );
      }
      return p.tags.some(
        (t) => t.toLowerCase() === activeTab.toLowerCase()
      );
    });

    if (matched.length >= 4) return matched.slice(0, 8);
    if (matched.length > 0) {
      const seen = new Set(matched.map((m) => m.slug));
      const pad = pool.filter((p) => !seen.has(p.slug)).slice(0, 8 - matched.length);
      return [...matched, ...pad];
    }
    return pool.slice(0, 8);
  }, [products, activeTab, express60Min]);

  const handleClaimFlashDeal = (deal: FlashDealSpotlight) => {
    const prod =
      products.find((p) => p.slug === deal.productSlug) ?? products[0];
    if (!prod) return;
    addToCart(prod, deal.variantId, 1);
    onItemAdded?.();
  };

  return (
    <section
      id="trending-deals"
      aria-label="Deals of the Day and Trending Showcase"
      className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8"
    >
      {/* Flash Deal Spotlight Row */}
      <div className="mb-10">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2.5">
            <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-amber-500/15 text-amber-600 dark:text-amber-300">
              <Flame className="h-5 w-5 fill-current" />
            </span>
            <div>
              <h2 className="font-display text-xl font-extrabold tracking-tight text-[#1C1917] sm:text-2xl dark:text-[#F3F0EB]">
                Flash Drops · Live Now
              </h2>
              <p className="text-xs text-[#57534E] dark:text-[#94A39D]">
                Limited-unit Bengaluru drops with instant cart claim
              </p>
            </div>
          </div>

          {/* Docked Live Ticking Countdown Pill */}
          <div className="tabular-nums inline-flex items-center gap-2 rounded-full border border-amber-500/30 bg-amber-50 px-4 py-2 text-xs font-extrabold text-amber-900 shadow-sm dark:bg-amber-500/15 dark:text-amber-200">
            <Clock className="h-4 w-4 text-amber-600 dark:text-amber-300" />
            <span>Ends in</span>
            <span className="rounded-md bg-amber-900 px-1.5 py-0.5 text-white dark:bg-amber-400 dark:text-[#0B0F0E]">
              {hours}
            </span>
            <span>:</span>
            <span className="rounded-md bg-amber-900 px-1.5 py-0.5 text-white dark:bg-amber-400 dark:text-[#0B0F0E]">
              {minutes}
            </span>
            <span>:</span>
            <span className="rounded-md bg-amber-900 px-1.5 py-0.5 text-white dark:bg-amber-400 dark:text-[#0B0F0E]">
              {seconds}
            </span>
          </div>
        </div>

        <div className="grid grid-cols-1 gap-3.5 md:grid-cols-3">
          {FLASH_DEAL_SPOTLIGHTS.map((deal, idx) => (
            <FlashDealCard
              key={deal.id}
              deal={deal}
              secondsRemaining={Math.max(0, countdownSec - idx * 1450)}
              onClaimDeal={handleClaimFlashDeal}
            />
          ))}
        </div>
      </div>

      {/* Trending Now Header + Animated layoutId Sliding Tabs */}
      <div className="mb-6 flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
        <div>
          <div className="flex items-center gap-2">
            <p className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#0F6B4E] dark:text-[#34D399]">
              Zero-Hustle Quick Add
            </p>
            {express60Min && (
              <span className="inline-flex items-center gap-1 rounded-full bg-[#0F6B4E] px-2 py-0.5 text-[10px] font-bold text-white">
                <Zap className="h-2.5 w-2.5 fill-current" />
                60-Min Filter ON
              </span>
            )}
          </div>
          <h2 className="mt-1 font-display text-2xl font-extrabold tracking-tight text-[#1C1917] sm:text-3xl dark:text-[#F3F0EB]">
            Deals of the Day & Trending
          </h2>
        </div>

        {/* Shared-element layoutId Tabs */}
        <div
          role="tablist"
          aria-label="Filter trending products"
          className="no-scrollbar flex items-center gap-1 overflow-x-auto rounded-full border border-[#E7E2DA] bg-white p-1 shadow-sm dark:border-[#24302C] dark:bg-[#151C1A]"
        >
          {FILTER_TABS.map((tab) => {
            const active = activeTab === tab;
            return (
              <button
                key={tab}
                type="button"
                role="tab"
                aria-selected={active}
                onClick={() => setActiveTab(tab)}
                className={`relative shrink-0 rounded-full px-4 py-2 text-xs font-bold transition-colors ${
                  active
                    ? "text-white"
                    : "text-[#57534E] hover:text-[#1C1917] dark:text-[#A8B5B0] dark:hover:text-white"
                }`}
              >
                {active && (
                  <motion.span
                    layoutId="slicko-deals-active-tab"
                    transition={{ type: "spring", stiffness: 420, damping: 34 }}
                    className="absolute inset-0 rounded-full bg-[#0F6B4E]"
                  />
                )}
                <span className="relative z-10">{tab}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* Responsive Product Grid with AnimatePresence Transitions */}
      <AnimatePresence mode="wait">
        <motion.div
          key={`${activeTab}-${express60Min}`}
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          exit={{ opacity: 0, y: -8 }}
          transition={{ duration: 0.28, ease: SLICKO_EASE }}
          className="grid grid-cols-2 gap-3.5 sm:gap-5 lg:grid-cols-4"
        >
          {visibleProducts.map((product, index) => (
            <SlickoProductCard
              key={product.slug}
              product={product}
              expressModeActive={express60Min}
              onAddedToCart={onItemAdded}
              priority={index < 2}
            />
          ))}
        </motion.div>
      </AnimatePresence>

      <div className="mt-8 flex justify-center">
        <Link
          href="/shop"
          className="inline-flex h-11 items-center gap-2 rounded-full border border-[#3B261D] px-6 text-sm font-bold text-[#3B261D] transition-all hover:bg-[#3B261D] hover:text-[#F7F3EE] dark:border-[#34D399] dark:text-[#34D399] dark:hover:bg-[#0F6B4E] dark:hover:text-white"
        >
          Explore Full Catalog
          <ArrowRight className="h-4 w-4" />
        </Link>
      </div>
    </section>
  );
}
