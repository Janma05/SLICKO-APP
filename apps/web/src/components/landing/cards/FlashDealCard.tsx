"use client";

import React, { useState } from "react";
import Image from "next/image";
import Link from "next/link";
import { motion } from "framer-motion";
import { Check, Clock, Flame, Plus } from "lucide-react";
import type { FlashDealSpotlight } from "@/data/landingSeed";
import { SLICKO_EASE } from "@/data/landingSeed";
import {
  computeDiscountPercent,
  formatCountdown,
  formatInr,
} from "@/lib/utils";

interface FlashDealCardProps {
  deal: FlashDealSpotlight;
  secondsRemaining: number;
  onClaimDeal: (deal: FlashDealSpotlight) => void;
}

export function FlashDealCard({
  deal,
  secondsRemaining,
  onClaimDeal,
}: FlashDealCardProps) {
  const [claimed, setClaimed] = useState(false);
  const discount = computeDiscountPercent(deal.mrp, deal.dealPrice);
  const { hours, minutes, seconds } = formatCountdown(secondsRemaining);

  const handleClaim = () => {
    onClaimDeal(deal);
    setClaimed(true);
    window.setTimeout(() => setClaimed(false), 1500);
  };

  return (
    <motion.div
      whileHover={{ y: -3 }}
      transition={{ duration: 0.25, ease: SLICKO_EASE }}
      className="group flex items-center gap-3.5 rounded-2xl border border-[#E7E2DA] bg-white p-3 shadow-card transition-shadow hover:shadow-card-hover dark:border-[#24302C] dark:bg-[#151C1A]"
    >
      <Link
        href={`/products/${deal.productSlug}`}
        className="relative h-24 w-24 shrink-0 overflow-hidden rounded-xl bg-[#F4EFE8] dark:bg-[#1C2623]"
      >
        <Image
          src={deal.imageUrl}
          alt={deal.title}
          fill
          sizes="96px"
          className="object-cover transition-transform duration-500 group-hover:scale-105"
        />
        <span className="tabular-nums absolute left-1.5 top-1.5 rounded-md bg-[#3B261D] px-1.5 py-0.5 text-[10px] font-bold text-white dark:bg-[#0F6B4E]">
          -{discount}%
        </span>
      </Link>

      <div className="flex min-w-0 flex-1 flex-col justify-between gap-1.5">
        <div className="flex items-center justify-between gap-2">
          <span className="text-[10px] font-bold uppercase tracking-wider text-[#0F6B4E] dark:text-[#34D399]">
            {deal.brandName} · {deal.sizeLabel}
          </span>
          <span className="tabular-nums inline-flex items-center gap-1 rounded-full bg-amber-100 px-2 py-0.5 text-[10px] font-bold text-amber-900 dark:bg-amber-500/15 dark:text-amber-200">
            <Clock className="h-2.5 w-2.5" />
            {hours}:{minutes}:{seconds}
          </span>
        </div>

        <Link
          href={`/products/${deal.productSlug}`}
          className="truncate font-display text-sm font-bold text-[#1C1917] hover:text-[#0F6B4E] dark:text-[#F3F0EB]"
        >
          {deal.title}
        </Link>

        {/* Live Claimed Progress Bar */}
        <div className="space-y-1">
          <div className="flex items-center justify-between text-[10px] font-semibold">
            <span className="inline-flex items-center gap-1 text-amber-700 dark:text-amber-300">
              <Flame className="h-3 w-3 fill-current" />
              {deal.claimedPercent}% claimed
            </span>
            <span className="tabular-nums text-[#78716C] dark:text-[#94A39D]">
              Only {deal.remainingUnits} left
            </span>
          </div>
          <div className="h-1.5 w-full overflow-hidden rounded-full bg-[#EFEAE2] dark:bg-[#22302B]">
            <motion.div
              initial={{ width: 0 }}
              whileInView={{ width: `${deal.claimedPercent}%` }}
              viewport={{ once: true }}
              transition={{ duration: 0.7, ease: SLICKO_EASE }}
              className="h-full rounded-full bg-gradient-to-r from-[#0F6B4E] to-amber-500"
            />
          </div>
        </div>

        <div className="flex items-center justify-between gap-2 pt-0.5">
          <div className="flex items-baseline gap-1.5">
            <span className="tabular-nums font-display text-base font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
              {formatInr(deal.dealPrice)}
            </span>
            <span className="tabular-nums text-[11px] text-[#78716C] line-through dark:text-[#8E9E98]">
              {formatInr(deal.mrp)}
            </span>
          </div>

          <button
            type="button"
            onClick={handleClaim}
            className={`inline-flex items-center gap-1 rounded-full px-3 py-1 text-[11px] font-bold transition-all ${
              claimed
                ? "bg-[#0F6B4E] text-white"
                : "bg-[#3B261D] text-[#F7F3EE] hover:bg-[#0F6B4E] dark:bg-[#0F6B4E] dark:hover:bg-[#137A58]"
            }`}
          >
            {claimed ? (
              <>
                <Check className="h-3 w-3" />
                Claimed
              </>
            ) : (
              <>
                <Plus className="h-3 w-3" />
                Add Deal
              </>
            )}
          </button>
        </div>
      </div>
    </motion.div>
  );
}
