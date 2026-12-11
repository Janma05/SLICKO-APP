"use client";

import React from "react";
import Link from "next/link";
import { Check, Coins, Flame, Sparkles, Wallet } from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { cn, formatInr } from "@/lib/utils";

const STREAK_DAYS = [
  { day: 1, reward: "+20" },
  { day: 2, reward: "+25" },
  { day: 3, reward: "+30" },
  { day: 4, reward: "+40" },
  { day: 5, reward: "+50" },
  { day: 6, reward: "+75" },
  { day: 7, reward: "+150" },
];

export function CashbackAndStreakStrip() {
  const { cartSummary, smartWallet, checkInCoinStreak } = useSlicko();

  const remaining = Math.max(0, 500 - cartSummary.subtotal);
  const pct = Math.min(100, Math.round((cartSummary.subtotal / 500) * 100));

  return (
    <section className="mx-auto max-w-7xl px-4 py-6 sm:px-6 lg:px-8">
      <div className="grid gap-4 lg:grid-cols-12">
        {/* Left 7 Cols: Full-Width Animated ₹500 → ₹100 Cashback Progress Banner */}
        <div className="slicko-glass flex flex-col justify-between rounded-3xl p-5 shadow-sm lg:col-span-7">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div className="flex items-start gap-3">
              <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]">
                <Wallet className="h-5 w-5" />
              </div>
              <div>
                <p className="text-[11px] font-extrabold uppercase tracking-wider text-[#C59B27] dark:text-[#E2B84B]">
                  Smart Wallet Eligible-Category Cashback
                </p>
                <h2 className="font-display text-lg font-extrabold text-[#3A1D24] dark:text-[#F8EFEA]">
                  Shop for ₹500 &amp; Get ₹100 Cashback
                </h2>
                <p className="mt-0.5 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                  {remaining === 0
                    ? "Unlocked! ₹100 will be credited to your Smart Wallet immediately on delivery."
                    : `Add ${formatInr(remaining)} more in eligible categories to unlock ₹100 Smart Wallet Cashback.`}
                </p>
              </div>
            </div>

            <Link
              href="/account/wallet"
              className="inline-flex min-h-[40px] items-center gap-1.5 rounded-full border border-[rgba(197,155,39,0.4)] bg-white/85 px-3.5 text-xs font-extrabold text-[#6E1A2B] hover:bg-[#F9EBEE] dark:bg-[#241219] dark:text-[#E2B84B]"
            >
              <Sparkles className="h-3.5 w-3.5" />
              Wallet: {formatInr(smartWallet.balanceInr)}
            </Link>
          </div>

          <div className="mt-4">
            <div className="mb-1.5 flex items-center justify-between text-xs font-bold">
              <span className="tabular-nums text-[#3A1D24] dark:text-[#F8EFEA]">
                Bag Progress: {formatInr(Math.min(500, cartSummary.subtotal))} / ₹500
              </span>
              <span className="tabular-nums text-[#0F6B4E] dark:text-[#6EE7B7]">
                {pct}% Complete
              </span>
            </div>
            <div className="h-2.5 w-full overflow-hidden rounded-full bg-[#EDE1D9] dark:bg-[#3A2029]">
              <div
                style={{ width: `${pct}%` }}
                className="h-full rounded-full bg-gradient-to-r from-[#6E1A2B] via-[#C59B27] to-[#0F6B4E] transition-all duration-500 dark:from-[#E2B84B] dark:to-[#34D399]"
              />
            </div>
          </div>
        </div>

        {/* Right 5 Cols: 7-Day Slicko Coin Streak Strip */}
        <div className="slicko-glass flex flex-col justify-between rounded-3xl p-5 shadow-sm lg:col-span-5">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <Flame className="h-5 w-5 text-[#F97316]" />
              <div>
                <h3 className="font-display text-sm font-extrabold text-[#3A1D24] dark:text-[#F8EFEA]">
                  7-Day Slicko Coin Streak
                </h3>
                <p className="tabular-nums text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                  Balance: {smartWallet.coins} Coins · Day {smartWallet.coinStreakDays}/7
                </p>
              </div>
            </div>
            <button
              type="button"
              disabled={smartWallet.checkedInToday}
              onClick={checkInCoinStreak}
              className={cn(
                "slicko-press min-h-[38px] rounded-full px-3.5 text-xs font-extrabold transition",
                smartWallet.checkedInToday
                  ? "bg-[#0F6B4E]/15 text-[#0F6B4E] dark:text-[#6EE7B7]"
                  : "bg-[#6E1A2B] text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
              )}
            >
              {smartWallet.checkedInToday ? "Checked In ✓" : "Check In +50"}
            </button>
          </div>

          <div className="mt-4 grid grid-cols-7 gap-1.5">
            {STREAK_DAYS.map((item) => {
              const completed = item.day <= smartWallet.coinStreakDays;
              return (
                <div
                  key={item.day}
                  className={cn(
                    "flex flex-col items-center justify-center rounded-xl border py-2 text-center transition",
                    completed
                      ? "border-[#C59B27] bg-[#FCF6E3] text-[#3A1D24] dark:bg-[#2B2111] dark:text-[#F8E09B]"
                      : "border-[#EDE1D9] bg-white/60 text-[#6E5258] dark:border-[#3A2029] dark:bg-[#14090D] dark:text-[#C8B5BC]"
                  )}
                >
                  <span className="text-[9px] font-bold">D{item.day}</span>
                  {completed ? (
                    <Check className="my-0.5 h-3.5 w-3.5 text-[#0F6B4E] dark:text-[#6EE7B7]" />
                  ) : (
                    <Coins className="my-0.5 h-3.5 w-3.5 text-[#C59B27]" />
                  )}
                  <span className="tabular-nums text-[9px] font-extrabold">
                    {item.reward}
                  </span>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </section>
  );
}
