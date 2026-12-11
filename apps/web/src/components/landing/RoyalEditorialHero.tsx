"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import {
  ArrowRight,
  Clock,
  Crown,
  Flame,
  Radio,
  ShieldCheck,
  Sparkles,
  Tag,
  Zap,
} from "lucide-react";
import type { Product } from "@/lib/types";
import { cn, formatInr } from "@/lib/utils";
import { useSlicko } from "@/providers/AppProviders";

interface RoyalEditorialHeroProps {
  featuredProducts: Product[];
}

export function RoyalEditorialHero({
  featuredProducts,
}: RoyalEditorialHeroProps) {
  const { addToCart, setCartDrawerOpen, setExpress60Min } = useSlicko();
  const [activeCampaign, setActiveCampaign] = useState<"wedding" | "festive">(
    "wedding"
  );
  const [activeHotspotIdx, setActiveHotspotIdx] = useState<number>(0);
  const [secondsLeft, setSecondsLeft] = useState<number>(4 * 3600 + 38 * 60 + 19);

  useEffect(() => {
    const timer = setInterval(() => {
      setSecondsLeft((prev) => (prev > 0 ? prev - 1 : 4 * 3600 + 38 * 60 + 19));
    }, 1000);
    return () => clearInterval(timer);
  }, []);

  const hours = String(Math.floor(secondsLeft / 3600)).padStart(2, "0");
  const mins = String(Math.floor((secondsLeft % 3600) / 60)).padStart(2, "0");
  const secs = String(secondsLeft % 60).padStart(2, "0");

  const hotspots = [
    {
      label: "Heritage Zari Drape",
      x: "26%",
      y: "36%",
      product: featuredProducts[0],
    },
    {
      label: "Signature Timepiece",
      x: "68%",
      y: "52%",
      product: featuredProducts[1] ?? featuredProducts[0],
    },
    {
      label: "Bridal Footwear Pick",
      x: "48%",
      y: "74%",
      product: featuredProducts[2] ?? featuredProducts[0],
    },
  ];

  const activeHotspot = hotspots[activeHotspotIdx] ?? hotspots[0];
  const isWedding = activeCampaign === "wedding";

  return (
    <section className="relative overflow-hidden border-b border-[rgba(197,155,39,0.28)] py-8 sm:py-10">
      {/* Distinct Background Ambient Gradient per Campaign (Never Merged) */}
      <div
        aria-hidden="true"
        className={cn(
          "pointer-events-none absolute inset-0 transition-opacity duration-500",
          isWedding
            ? "bg-[radial-gradient(ellipse_at_top_left,rgba(110,26,43,0.16),transparent_58%),radial-gradient(ellipse_at_bottom_right,rgba(197,155,39,0.14),transparent_55%)] dark:bg-[radial-gradient(ellipse_at_top_left,rgba(110,26,43,0.42),transparent_60%),radial-gradient(ellipse_at_bottom_right,rgba(226,184,75,0.16),transparent_55%)]"
            : "bg-[radial-gradient(ellipse_at_top_left,rgba(15,107,78,0.18),transparent_58%),radial-gradient(ellipse_at_bottom_right,rgba(245,158,11,0.16),transparent_55%)] dark:bg-[radial-gradient(ellipse_at_top_left,rgba(15,107,78,0.34),transparent_60%),radial-gradient(ellipse_at_bottom_right,rgba(245,158,11,0.18),transparent_55%)]"
        )}
      />

      <div className="relative mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
        {/* Campaign Switcher + Quick Pills Row */}
        <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
          <div
            role="tablist"
            aria-label="Hero campaign switcher"
            className="slicko-glass inline-flex rounded-full p-1"
          >
            <button
              type="button"
              role="tab"
              aria-selected={isWedding}
              onClick={() => setActiveCampaign("wedding")}
              className={cn(
                "min-h-[38px] inline-flex items-center gap-1.5 rounded-full px-4 py-1.5 text-xs font-extrabold transition",
                isWedding
                  ? "bg-[#6E1A2B] text-white shadow-sm dark:bg-[#E2B84B] dark:text-[#14090D]"
                  : "text-[#3A1D24] hover:text-[#6E1A2B] dark:text-[#F8EFEA]"
              )}
            >
              <Crown className="h-3.5 w-3.5" />
              Royal Wedding &amp; Festive Edit
            </button>
            <button
              type="button"
              role="tab"
              aria-selected={!isWedding}
              onClick={() => setActiveCampaign("festive")}
              className={cn(
                "min-h-[38px] inline-flex items-center gap-1.5 rounded-full px-4 py-1.5 text-xs font-extrabold transition",
                !isWedding
                  ? "bg-[#0F6B4E] text-white shadow-sm"
                  : "text-[#3A1D24] hover:text-[#0F6B4E] dark:text-[#F8EFEA]"
              )}
            >
              <Flame className="h-3.5 w-3.5 text-amber-400" />
              Christmas &amp; Festive Live Sale
            </button>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() => setExpress60Min(true)}
              className="slicko-glass inline-flex min-h-[38px] items-center gap-1.5 rounded-full px-3.5 py-1.5 text-xs font-extrabold text-[#3A1D24] transition hover:border-[#6E1A2B] dark:text-[#F8EFEA]"
            >
              <Zap className="h-3.5 w-3.5 text-[#C59B27] dark:text-[#E2B84B]" />
              60-Min Try at Home
            </button>
            <Link
              href="/shop?deals=true"
              className="inline-flex min-h-[38px] items-center gap-1.5 rounded-full bg-rose-600/95 px-3.5 py-1.5 text-xs font-extrabold text-white shadow-sm transition hover:bg-rose-700"
            >
              <Radio className="h-3.5 w-3.5 animate-pulse" />
              LIVE Drops
            </Link>
          </div>
        </div>

        {/* Split-Screen Frosted Glass Editorial Grid */}
        <div className="grid gap-6 lg:grid-cols-12">
          {/* Left 7 Cols: Editorial Copy & Dual Campaign CTA */}
          <div
            className={cn(
              "slicko-glass relative flex flex-col justify-between overflow-hidden rounded-3xl p-6 shadow-xl sm:p-9 lg:col-span-7",
              isWedding
                ? "border-[rgba(197,155,39,0.45)]"
                : "border-[rgba(15,107,78,0.45)]"
            )}
          >
            <div>
              <div className="flex flex-wrap items-center gap-2">
                <span
                  className={cn(
                    "inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-[11px] font-extrabold uppercase tracking-wider",
                    isWedding
                      ? "bg-[#6E1A2B]/12 text-[#6E1A2B] dark:bg-[#E2B84B]/18 dark:text-[#E2B84B]"
                      : "bg-[#0F6B4E]/15 text-[#0F6B4E] dark:bg-[#0C2E22] dark:text-[#6EE7B7]"
                  )}
                >
                  <Sparkles className="h-3.5 w-3.5" />
                  {isWedding
                    ? "BENGALURU BRIDAL & HERITAGE EDIT"
                    : "FESTIVE MEGA LIVE SALE · UP TO 60% OFF"}
                </span>

                <span className="tabular-nums inline-flex items-center gap-1.5 rounded-full border border-[rgba(197,155,39,0.4)] bg-[#3A1D24] px-3 py-1 font-mono text-xs font-extrabold text-[#F8E09B] dark:bg-[#14090D]">
                  <Clock className="h-3.5 w-3.5 text-[#E2B84B]" />
                  {hours}:{mins}:{secs}
                </span>
              </div>

              <h1 className="font-editorial mt-5 text-3xl font-bold leading-tight tracking-tight text-[#3A1D24] dark:text-[#F8EFEA] sm:text-5xl">
                {isWedding
                  ? "The Royal Wedding & Festive Edit"
                  : "Christmas & Festive Live Sale"}
              </h1>

              <p className="mt-3 max-w-xl text-sm leading-relaxed text-[#6E5258] dark:text-[#C8B5BC] sm:text-base">
                {isWedding
                  ? "Pure Katan Banarasi Silk Sarees with 0.8m unstitched zari blouse pieces, authenticated luxury timepieces, and curated trousseau looks delivered in 60 minutes across Bengaluru."
                  : "Ticking festive flash drops across 19 departments and 570+ SKUs. Stack ₹100 Smart Wallet Cashback on ₹500+ orders plus ₹50 instant UPI prepaid bonus."}
              </p>

              <div className="mt-6 flex flex-wrap items-center gap-3">
                <Link
                  href={isWedding ? "/shop?category=sarees" : "/shop?deals=true"}
                  className={cn(
                    "slicko-press inline-flex min-h-[48px] items-center gap-2 rounded-full px-6 py-3 text-sm font-extrabold text-white shadow-lg transition",
                    isWedding
                      ? "bg-[#6E1A2B] hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D] dark:hover:bg-[#F4D272]"
                      : "bg-[#0F6B4E] hover:bg-[#137A58]"
                  )}
                >
                  <span>
                    {isWedding ? "Explore Royal Edit" : "Shop Festive Live Deals"}
                  </span>
                  <ArrowRight className="h-4 w-4" />
                </Link>
                <Link
                  href="/welcome"
                  className="inline-flex min-h-[48px] items-center gap-2 rounded-full border border-[rgba(197,155,39,0.45)] bg-white/80 px-5 py-3 text-sm font-bold text-[#3A1D24] transition hover:border-[#6E1A2B] dark:bg-[#241219] dark:text-[#F8EFEA]"
                >
                  <span>60-Min Try at Home Guide</span>
                </Link>
              </div>
            </div>

            {/* Bottom Trust Bar inside Hero */}
            <div className="mt-8 grid grid-cols-3 gap-3 border-t border-[rgba(197,155,39,0.25)] pt-5 text-xs">
              <div>
                <p className="tabular-nums font-display text-lg font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
                  19 / 570+
                </p>
                <p className="text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                  Categories &amp; Live SKUs
                </p>
              </div>
              <div>
                <p className="tabular-nums font-display text-lg font-extrabold text-[#0F6B4E] dark:text-[#6EE7B7]">
                  ~20 MINS
                </p>
                <p className="text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                  Bengaluru Dark-Store ETA
                </p>
              </div>
              <div>
                <p className="tabular-nums font-display text-lg font-extrabold text-[#3A1D24] dark:text-[#F8EFEA]">
                  100% OTP
                </p>
                <p className="text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                  Open-Box Handover Guard
                </p>
              </div>
            </div>
          </div>

          {/* Right 5 Cols: Interactive "Shop the Frame" Visual Lookbook */}
          <div className="relative overflow-hidden rounded-3xl border border-[rgba(197,155,39,0.4)] bg-[#241219] shadow-xl lg:col-span-5">
            <div className="relative aspect-[4/5] w-full sm:aspect-[16/11] lg:aspect-auto lg:h-full lg:min-h-[430px]">
              <img
                src={
                  isWedding
                    ? featuredProducts[0]?.imageUrl
                    : featuredProducts[1]?.imageUrl ?? featuredProducts[0]?.imageUrl
                }
                alt={
                  isWedding
                    ? "Royal Wedding Collection Lookbook"
                    : "Christmas and Festive Live Sale Spotlight"
                }
                className="h-full w-full object-cover opacity-90 transition-all duration-500"
              />
              <div
                aria-hidden="true"
                className={cn(
                  "absolute inset-0",
                  isWedding
                    ? "bg-gradient-to-t from-[#14090D]/90 via-[#3A1D24]/30 to-transparent"
                    : "bg-gradient-to-t from-[#071D15]/90 via-[#0F6B4E]/25 to-transparent"
                )}
              />

              {/* Top Tag */}
              <div className="absolute left-4 top-4 inline-flex items-center gap-1.5 rounded-full bg-black/55 px-3 py-1 text-[11px] font-bold text-[#F8E09B] backdrop-blur-md">
                <Tag className="h-3 w-3" />
                Tap pins to Shop the Frame
              </div>

              {/* Interactive Clickable Hotspots */}
              {hotspots.map((spot, idx) => {
                const selected = idx === activeHotspotIdx;
                return (
                  <button
                    key={spot.label}
                    type="button"
                    onClick={() => setActiveHotspotIdx(idx)}
                    style={{ left: spot.x, top: spot.y }}
                    aria-label={`Inspect ${spot.label}`}
                    className={cn(
                      "absolute -translate-x-1/2 -translate-y-1/2 flex h-10 w-10 items-center justify-center rounded-full border-2 transition-transform",
                      selected
                        ? "scale-110 border-[#E2B84B] bg-[#6E1A2B] text-white shadow-lg"
                        : "border-white/90 bg-black/50 text-white hover:scale-105"
                    )}
                  >
                    <span className="h-2.5 w-2.5 rounded-full bg-[#E2B84B]" />
                  </button>
                );
              })}

              {/* Bottom Frosted Hotspot Product Card */}
              {activeHotspot?.product && (
                <div className="slicko-glass-strong absolute inset-x-4 bottom-4 flex items-center justify-between gap-3 rounded-2xl p-3.5 shadow-xl">
                  <div className="min-w-0">
                    <p className="inline-flex items-center gap-1 text-[10px] font-extrabold uppercase tracking-wider text-[#6E1A2B] dark:text-[#E2B84B]">
                      <ShieldCheck className="h-3 w-3" />
                      {activeHotspot.label} · Slicko Assured
                    </p>
                    <Link
                      href={`/product/${activeHotspot.product.slug}`}
                      className="mt-0.5 block truncate font-display text-sm font-extrabold text-[#3A1D24] hover:underline dark:text-[#F8EFEA]"
                    >
                      {activeHotspot.product.title}
                    </Link>
                    <p className="tabular-nums text-xs font-extrabold text-[#0F6B4E] dark:text-[#6EE7B7]">
                      {formatInr(activeHotspot.product.variants[0].sellingPrice)}
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => {
                      addToCart(
                        activeHotspot.product,
                        activeHotspot.product.variants[0].id,
                        1
                      );
                      setCartDrawerOpen(true);
                    }}
                    className="slicko-press min-h-[40px] shrink-0 rounded-full bg-[#6E1A2B] px-4 py-2 text-xs font-extrabold text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
                  >
                    Quick Add
                  </button>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
