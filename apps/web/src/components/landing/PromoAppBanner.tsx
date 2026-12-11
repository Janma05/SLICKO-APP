"use client";

import React, { useState } from "react";
import { motion } from "framer-motion";
import { Check, Copy, Smartphone, Sparkles, Zap } from "lucide-react";
import { SLICKO_EASE } from "@/data/landingSeed";
import { useSlicko } from "@/providers/AppProviders";

export function PromoAppBanner() {
  const { applyCoupon, pushToast } = useSlicko();
  const [copied, setCopied] = useState(false);

  const handleCopyAndApply = async () => {
    try {
      await navigator.clipboard?.writeText("SLICKO10");
    } catch {
      // Ignore clipboard permission errors in restricted contexts
    }
    applyCoupon("SLICKO10");
    pushToast({
      title: "Code SLICKO10 copied & applied!",
      description: "Flat ₹250 OFF unlocked in your Slicko bag.",
      tone: "emerald",
    });
    setCopied(true);
    window.setTimeout(() => setCopied(false), 2200);
  };

  return (
    <section
      aria-label="SLICKO10 promo and mobile app showcase"
      className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8"
    >
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        whileInView={{ opacity: 1, y: 0 }}
        viewport={{ once: true, amount: 0.2 }}
        transition={{ duration: 0.55, ease: SLICKO_EASE }}
        className="relative overflow-hidden rounded-[30px] border border-[#0F6B4E]/30 bg-gradient-to-br from-[#0F6B4E] via-[#0B4F39] to-[#3B261D] p-7 text-white shadow-xl sm:p-10 lg:p-12"
      >
        {/* Subtle Editorial Radial Highlights */}
        <div className="pointer-events-none absolute -left-24 -top-24 h-72 w-72 rounded-full bg-emerald-300/20 blur-3xl" />
        <div className="pointer-events-none absolute -bottom-24 right-10 h-72 w-72 rounded-full bg-amber-300/15 blur-3xl" />

        <div className="relative z-10 grid grid-cols-1 items-center gap-8 lg:grid-cols-12">
          {/* Left Copy + 1-Click Copy SLICKO10 */}
          <div className="lg:col-span-7">
            <span className="inline-flex items-center gap-1.5 rounded-full border border-white/25 bg-white/15 px-3.5 py-1 text-[11px] font-bold uppercase tracking-[0.14em] text-emerald-100 backdrop-blur-md">
              <Sparkles className="h-3.5 w-3.5" />
              Exclusive Instant Savings
            </span>

            <h2 className="mt-4 font-display text-3xl font-extrabold leading-tight tracking-tight sm:text-4xl lg:text-[42px]">
              Big Deals. Bigger Savings.
            </h2>

            <p className="mt-3 max-w-xl text-sm leading-relaxed text-emerald-50/90 sm:text-base">
              Use code{" "}
              <span className="rounded-md bg-white/20 px-2 py-0.5 font-mono font-bold text-white">
                SLICKO10
              </span>{" "}
              for an instant flat <strong className="tabular-nums">₹250 OFF</strong>{" "}
              on footwear, ANC audio & lifestyle essentials—plus unlock 60-min
              Bengaluru express delivery and AR try-on in the Slicko Mobile App.
            </p>

            <div className="mt-6 flex flex-wrap items-center gap-3">
              <button
                type="button"
                onClick={() => void handleCopyAndApply()}
                className={`inline-flex h-12 items-center gap-2 rounded-full px-6 text-sm font-extrabold shadow-lg transition-all ${
                  copied
                    ? "bg-emerald-300 text-[#0B0F0E]"
                    : "bg-[#F7F3EE] text-[#3B261D] hover:scale-[1.02] hover:bg-white"
                }`}
              >
                {copied ? (
                  <>
                    <Check className="h-4 w-4" />
                    Copied ✓ (Applied to Bag)
                  </>
                ) : (
                  <>
                    <Copy className="h-4 w-4" />
                    Copy Code · SLICKO10
                  </>
                )}
              </button>

              <span className="inline-flex items-center gap-2 rounded-full border border-white/25 bg-white/10 px-4 py-2.5 text-xs font-semibold text-white backdrop-blur-md">
                <Smartphone className="h-4 w-4 text-emerald-300" />
                Android & iOS Native App Ready
              </span>
            </div>
          </div>

          {/* Right: Sleek Mobile App Preview Mockup */}
          <div className="flex justify-center lg:col-span-5 lg:justify-end">
            <div className="w-full max-w-[290px] rounded-[32px] border-[5px] border-white/20 bg-[#0B0F0E] p-4 shadow-2xl">
              <div className="mx-auto mb-3 h-1.5 w-14 rounded-full bg-white/20" />
              <div className="space-y-3 rounded-2xl bg-[#151C1A] p-3.5">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-2">
                    <span className="flex h-6 w-6 items-center justify-center rounded-lg bg-[#0F6B4E] font-display text-xs font-extrabold text-white">
                      S
                    </span>
                    <span className="font-display text-xs font-bold text-white">
                      Slicko Mobile
                    </span>
                  </div>
                  <span className="inline-flex items-center gap-1 rounded-full bg-[#0F6B4E]/30 px-2 py-0.5 text-[10px] font-bold text-emerald-300">
                    <Zap className="h-2.5 w-2.5 fill-current" />
                    45 min
                  </span>
                </div>

                <div className="rounded-xl bg-gradient-to-r from-[#0F6B4E] to-[#137A58] p-3 text-left">
                  <p className="text-[10px] font-bold uppercase tracking-wider text-emerald-100">
                    Live Bengaluru Drop
                  </p>
                  <p className="mt-0.5 font-display text-sm font-extrabold text-white">
                    Nike Air Force 1 &apos;07
                  </p>
                  <div className="mt-2 flex items-center justify-between">
                    <span className="tabular-nums font-display text-sm font-extrabold text-white">
                      ₹2,499
                    </span>
                    <span className="rounded-full bg-white px-2.5 py-0.5 text-[10px] font-extrabold text-[#0F6B4E]">
                      Try in AR →
                    </span>
                  </div>
                </div>

                <div className="flex items-center justify-between rounded-xl border border-white/10 bg-white/5 px-3 py-2 text-[11px]">
                  <span className="text-[#C6D1CD]">SLICKO10 Savings</span>
                  <span className="tabular-nums font-bold text-emerald-300">
                    -₹250 Applied
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </motion.div>
    </section>
  );
}
