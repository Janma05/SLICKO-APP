"use client";

import React, { useMemo, useState } from "react";
import Image from "next/image";
import Link from "next/link";
import { motion } from "framer-motion";
import { ArrowRight, Check, MapPin, Plus, Sparkles, Zap } from "lucide-react";
import {
  BENGALURU_DELIVERY_HUBS,
  SLICKO_EASE,
  type LandingProduct,
} from "@/data/landingSeed";
import { formatInr } from "@/lib/utils";
import { useSlicko } from "@/providers/AppProviders";

interface BentoHeroProps {
  trendingPick: LandingProduct;
  express60Min: boolean;
  onToggleExpress60Min: (enabled: boolean) => void;
  onQuickAddTrending: () => void;
}

const HEADLINE_WORDS = ["Upgrade", "Your", "Style."];

export function BentoHero({
  trendingPick,
  express60Min,
  onToggleExpress60Min,
  onQuickAddTrending,
}: BentoHeroProps) {
  const { deliveryPin, addToCart } = useSlicko();
  const [addedHeroPick, setAddedHeroPick] = useState(false);

  const activeHub = useMemo(
    () =>
      BENGALURU_DELIVERY_HUBS.find((h) => h.pin === deliveryPin) ??
      BENGALURU_DELIVERY_HUBS[0],
    [deliveryPin]
  );

  const pickVariant =
    trendingPick.variants.find((v) => v.isDefault) ?? trendingPick.variants[0];

  const handleAddHeroPick = () => {
    if (!pickVariant) return;
    addToCart(trendingPick, pickVariant.id, 1);
    setAddedHeroPick(true);
    onQuickAddTrending();
    window.setTimeout(() => setAddedHeroPick(false), 1500);
  };

  return (
    <section
      aria-label="Featured seasonal collections"
      className="mx-auto max-w-7xl px-4 pb-6 pt-5 sm:px-6 lg:px-8 lg:pt-7"
    >
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-12 lg:gap-5">
        {/* Left/Main Card (8 cols): Cinematic Editorial Hero */}
        <motion.div
          initial={{ opacity: 0, y: 18 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.55, ease: SLICKO_EASE }}
          className="relative flex min-h-[450px] flex-col justify-between overflow-hidden rounded-[28px] border border-[#E7E2DA] bg-[#16221E] p-6 shadow-card sm:min-h-[510px] sm:p-9 lg:col-span-8 dark:border-[#24302C]"
        >
          {/* Priority Hero Visual */}
          <Image
            src="https://images.unsplash.com/photo-1523381210434-271e8be1f52b?w=1400&q=85"
            alt="Slicko editorial modern fashion collection"
            fill
            priority
            sizes="(max-width: 1024px) 100vw, 66vw"
            className="object-cover object-center"
          />
          <div className="pointer-events-none absolute inset-0 bg-gradient-to-r from-[#0B0F0E]/92 via-[#0B0F0E]/68 to-[#0B0F0E]/20" />
          <div className="pointer-events-none absolute inset-0 bg-gradient-to-t from-[#0B0F0E]/80 via-transparent to-transparent" />

          {/* Top Eyebrow */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.4, delay: 0.06, ease: SLICKO_EASE }}
            className="relative z-10 flex flex-wrap items-center gap-2"
          >
            <span className="inline-flex items-center gap-1.5 rounded-full border border-white/20 bg-white/15 px-3.5 py-1 text-[11px] font-bold uppercase tracking-[0.14em] text-white backdrop-blur-md">
              <Sparkles className="h-3.5 w-3.5 text-emerald-300" />
              Shop Smart. Live Better.
            </span>
            <span className="tabular-nums inline-flex items-center gap-1 rounded-full bg-[#0F6B4E]/90 px-3 py-1 text-[11px] font-bold text-white backdrop-blur-md">
              <Zap className="h-3 w-3 fill-current" />
              SLICKO10 · ₹250 OFF
            </span>
          </motion.div>

          {/* Staggered Word-by-Word Headline + CTAs */}
          <div className="relative z-10 my-auto max-w-xl py-8">
            <h1 className="font-display text-4xl font-extrabold leading-[1.05] tracking-[-0.03em] text-white sm:text-5xl lg:text-[56px]">
              <span className="flex flex-wrap gap-x-3">
                {HEADLINE_WORDS.map((word, idx) => (
                  <motion.span
                    key={word}
                    initial={{ opacity: 0, y: 20 }}
                    animate={{ opacity: 1, y: 0 }}
                    transition={{
                      duration: 0.48,
                      delay: 0.1 + idx * 0.08,
                      ease: SLICKO_EASE,
                    }}
                    className={
                      idx === 2 ? "text-emerald-300" : "text-white"
                    }
                  >
                    {word}
                  </motion.span>
                ))}
              </span>
            </h1>

            <motion.p
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.48, delay: 0.34, ease: SLICKO_EASE }}
              className="mt-4 max-w-md text-sm leading-relaxed text-white/85 sm:text-base"
            >
              Premium fashion, sneakers, and flagship audio—curated for India
              and effortlessly delivered to your Bengaluru doorstep.
            </motion.p>

            <motion.div
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.48, delay: 0.42, ease: SLICKO_EASE }}
              className="mt-6 flex flex-wrap items-center gap-3"
            >
              <Link
                href="/shop"
                className="inline-flex h-12 items-center gap-2 rounded-full bg-[#3B261D] px-6 text-sm font-bold text-[#F7F3EE] shadow-lg transition-all hover:scale-[1.02] hover:bg-[#0F6B4E]"
              >
                Shop Now
                <ArrowRight className="h-4 w-4" />
              </Link>

              <button
                type="button"
                onClick={() => {
                  onToggleExpress60Min(!express60Min);
                  document
                    .getElementById("trending-deals")
                    ?.scrollIntoView({ behavior: "smooth" });
                }}
                className={`inline-flex h-12 items-center gap-2 rounded-full border px-5 text-sm font-bold backdrop-blur-md transition-all ${
                  express60Min
                    ? "border-emerald-300/60 bg-[#0F6B4E] text-white"
                    : "border-white/30 bg-white/15 text-white hover:bg-white/25"
                }`}
              >
                <Zap className="h-4 w-4 fill-current text-emerald-300" />
                {express60Min
                  ? "Express 60-Min Active"
                  : "Explore Express 60-Min"}
              </button>
            </motion.div>
          </div>

          {/* Floating Glass "Trending Pick" Mini-Card (Bottom-Right) */}
          <motion.div
            initial={{ opacity: 0, y: 18, scale: 0.96 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            transition={{ duration: 0.5, delay: 0.5, ease: SLICKO_EASE }}
            className="relative z-10 mt-2 flex items-center justify-between gap-3 self-end rounded-2xl border border-white/25 bg-white/85 p-3 shadow-xl backdrop-blur-md sm:max-w-xs dark:border-white/15 dark:bg-[#151C1A]/85"
          >
            <div className="flex min-w-0 items-center gap-3">
              <div className="relative h-14 w-14 shrink-0 overflow-hidden rounded-xl bg-[#EFEAE2]">
                <Image
                  src={trendingPick.imageUrl}
                  alt={trendingPick.title}
                  fill
                  sizes="56px"
                  className="object-cover"
                />
              </div>
              <div className="min-w-0">
                <span className="text-[10px] font-bold uppercase tracking-wider text-[#0F6B4E] dark:text-[#34D399]">
                  Trending Pick
                </span>
                <p className="truncate font-display text-xs font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
                  {trendingPick.title}
                </p>
                <div className="flex items-baseline gap-1.5">
                  <span className="tabular-nums font-display text-sm font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
                    {formatInr(pickVariant?.sellingPrice ?? 2499)}
                  </span>
                  <span className="tabular-nums text-[10px] text-[#78716C] line-through">
                    {formatInr(pickVariant?.mrp ?? 5999)}
                  </span>
                </div>
              </div>
            </div>

            <button
              type="button"
              onClick={handleAddHeroPick}
              aria-label={`Quick add ${trendingPick.title}`}
              className={`inline-flex h-9 shrink-0 items-center gap-1 rounded-full px-3 text-xs font-bold transition-all ${
                addedHeroPick
                  ? "bg-[#0F6B4E] text-white"
                  : "bg-[#3B261D] text-white hover:bg-[#0F6B4E] dark:bg-[#0F6B4E]"
              }`}
            >
              {addedHeroPick ? (
                <>
                  <Check className="h-3.5 w-3.5" />
                  Added
                </>
              ) : (
                <>
                  <Plus className="h-3.5 w-3.5" />
                  Add
                </>
              )}
            </button>
          </motion.div>
        </motion.div>

        {/* Right Stacked Cards (4 cols) */}
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:col-span-4 lg:grid-cols-1 lg:gap-5">
          {/* Top Right Card: NEW SEASON — Up to 60% OFF */}
          <motion.div
            initial={{ opacity: 0, y: 18 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5, delay: 0.16, ease: SLICKO_EASE }}
            whileHover={{ y: -4 }}
            className="group relative flex min-h-[245px] flex-col justify-between overflow-hidden rounded-[26px] border border-[#0F6B4E]/30 bg-gradient-to-br from-[#0F6B4E] via-[#0D5B42] to-[#083B2B] p-6 text-white shadow-card"
          >
            <div className="relative z-10 max-w-[65%]">
              <span className="inline-flex rounded-full bg-white/18 px-3 py-1 text-[10px] font-bold uppercase tracking-[0.14em] text-emerald-100 backdrop-blur-sm">
                New Season Drop
              </span>
              <h2 className="mt-3 font-display text-2xl font-extrabold leading-tight tracking-tight">
                Up to 60% OFF
              </h2>
              <p className="mt-1.5 text-xs leading-relaxed text-emerald-100/90">
                Fresh sneakers, tailored denim & ANC audio curated for festive
                and everyday upgrades.
              </p>
            </div>

            <Link
              href="/shop?sort=discount"
              className="relative z-10 mt-5 inline-flex w-fit items-center gap-1.5 rounded-full bg-white px-4 py-2 text-xs font-extrabold text-[#0F6B4E] transition-transform group-hover:translate-x-0.5"
            >
              Claim Season Deals
              <ArrowRight className="h-3.5 w-3.5" />
            </Link>

            {/* Subtle Floating Product Cutout */}
            <motion.div
              animate={{ y: [0, -6, 0] }}
              transition={{ duration: 4.5, repeat: Infinity, ease: "easeInOut" }}
              className="pointer-events-none absolute -bottom-3 -right-3 h-36 w-36 overflow-hidden rounded-3xl border-2 border-white/25 shadow-2xl sm:h-40 sm:w-40"
            >
              <Image
                src="https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&q=85"
                alt="New Season featured sneaker"
                fill
                sizes="160px"
                className="object-cover"
              />
            </motion.div>
          </motion.div>

          {/* Bottom Right Card: Bengaluru 60-Min Express */}
          <motion.div
            initial={{ opacity: 0, y: 18 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5, delay: 0.24, ease: SLICKO_EASE }}
            whileHover={{ y: -4 }}
            className="relative flex min-h-[245px] flex-col justify-between overflow-hidden rounded-[26px] border border-[#24302C] bg-gradient-to-br from-[#122620] via-[#0E1E19] to-[#1E1612] p-6 text-[#F7F3EE] shadow-card"
          >
            <div className="flex items-start justify-between gap-2">
              <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-400/15 px-3 py-1 text-[10px] font-bold uppercase tracking-[0.14em] text-emerald-300">
                <Zap className="h-3 w-3 fill-current" />
                Bengaluru 60-Min Express
              </span>
              <span className="tabular-nums inline-flex items-center gap-1 rounded-full border border-white/15 bg-white/10 px-2.5 py-1 text-[10px] font-bold text-white">
                <MapPin className="h-3 w-3 text-emerald-300" />
                {deliveryPin}
              </span>
            </div>

            <div className="my-4">
              <h2 className="font-display text-2xl font-extrabold leading-tight tracking-tight text-white">
                Hyperlocal Speed.
                <br />
                <span className="text-emerald-300">Zero Wait.</span>
              </h2>
              <p className="mt-2 text-xs text-[#C6D1CD]">
                {express60Min ? activeHub.express60Eta : activeHub.standardEta}{" "}
                to {activeHub.area}.
              </p>
            </div>

            <div className="flex items-center justify-between gap-3 rounded-2xl border border-white/10 bg-white/5 px-3.5 py-2.5 backdrop-blur-sm">
              <div className="text-[11px]">
                <p className="font-bold text-white">
                  {express60Min
                    ? "Dark Store Filter ON"
                    : "Arriving by 8:00 PM today"}
                </p>
                <p className="text-[10px] text-emerald-200/80">
                  Open-Box OTP verification included
                </p>
              </div>
              <button
                type="button"
                onClick={() => onToggleExpress60Min(!express60Min)}
                className={`rounded-full px-3 py-1.5 text-[11px] font-bold transition-colors ${
                  express60Min
                    ? "bg-emerald-400 text-[#0B0F0E]"
                    : "bg-[#0F6B4E] text-white hover:bg-[#137A58]"
                }`}
              >
                {express60Min ? "Active ✓" : "Enable 60m"}
              </button>
            </div>
          </motion.div>
        </div>
      </div>
    </section>
  );
}
