"use client";

import React, { useMemo, useState } from "react";
import Image from "next/image";
import Link from "next/link";
import { AnimatePresence, motion } from "framer-motion";
import { Check, ShoppingBag, Sparkles } from "lucide-react";
import {
  SHOP_THE_LOOK_BUNDLE,
  SLICKO_EASE,
  type LandingProduct,
} from "@/data/landingSeed";
import { formatInr } from "@/lib/utils";
import { useSlicko } from "@/providers/AppProviders";

interface ShopTheLookBundleProps {
  products: LandingProduct[];
  onBundleAdded?: () => void;
}

export function ShopTheLookBundle({
  products,
  onBundleAdded,
}: ShopTheLookBundleProps) {
  const { addToCart, pushToast } = useSlicko();
  const [selectedIds, setSelectedIds] = useState<string[]>(
    SHOP_THE_LOOK_BUNDLE.items.map((i) => i.id)
  );
  const [activeHotspotId, setActiveHotspotId] = useState<string>(
    SHOP_THE_LOOK_BUNDLE.items[0].id
  );
  const [bundleAdded, setBundleAdded] = useState(false);

  const selectedItems = useMemo(
    () =>
      SHOP_THE_LOOK_BUNDLE.items.filter((i) => selectedIds.includes(i.id)),
    [selectedIds]
  );

  const activeHotspot = useMemo(
    () =>
      SHOP_THE_LOOK_BUNDLE.items.find((i) => i.id === activeHotspotId) ??
      SHOP_THE_LOOK_BUNDLE.items[0],
    [activeHotspotId]
  );

  const rawSubtotal = selectedItems.reduce((sum, i) => sum + i.price, 0);
  const fullBundleSelected =
    selectedItems.length === SHOP_THE_LOOK_BUNDLE.items.length;
  const effectiveSavings = fullBundleSelected
    ? SHOP_THE_LOOK_BUNDLE.bundleSavingsInr
    : selectedItems.length >= 2
      ? 250
      : 0;
  const finalBundleTotal = Math.max(0, rawSubtotal - effectiveSavings);

  const toggleItem = (id: string) => {
    setSelectedIds((prev) =>
      prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]
    );
  };

  const handleAddBundle = () => {
    if (selectedItems.length === 0) return;

    for (const item of selectedItems) {
      const matched = products.find((p) => p.slug === item.productSlug);
      if (matched) {
        addToCart(matched, item.variantId, 1);
      }
    }

    pushToast({
      title: `Added ${selectedItems.length}-piece Lookbook Bundle`,
      description:
        effectiveSavings > 0
          ? `Bundle unlocked ${formatInr(effectiveSavings)} extra savings!`
          : "Ready in your Slicko bag.",
      tone: "emerald",
    });

    setBundleAdded(true);
    onBundleAdded?.();
    window.setTimeout(() => setBundleAdded(false), 1800);
  };

  return (
    <section
      aria-label="Complete the Vibe interactive lookbook bundle"
      className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8"
    >
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        whileInView={{ opacity: 1, y: 0 }}
        viewport={{ once: true, amount: 0.2 }}
        transition={{ duration: 0.5, ease: SLICKO_EASE }}
        className="overflow-hidden rounded-[28px] border border-[#E7E2DA] bg-white shadow-card dark:border-[#24302C] dark:bg-[#151C1A]"
      >
        <div className="grid grid-cols-1 lg:grid-cols-12">
          {/* Left: Interactive Hotspot Lookbook Image */}
          <div className="relative min-h-[380px] overflow-hidden bg-[#1C2623] sm:min-h-[460px] lg:col-span-6">
            <Image
              src={SHOP_THE_LOOK_BUNDLE.heroImageUrl}
              alt="Complete the Vibe curated outfit showcase"
              fill
              sizes="(max-width: 1024px) 100vw, 50vw"
              className="object-cover"
            />
            <div className="pointer-events-none absolute inset-0 bg-gradient-to-t from-[#0B0F0E]/70 via-transparent to-[#0B0F0E]/20" />

            <span className="absolute left-5 top-5 inline-flex items-center gap-1.5 rounded-full border border-white/25 bg-black/40 px-3.5 py-1.5 text-[11px] font-bold uppercase tracking-wider text-white backdrop-blur-md">
              <Sparkles className="h-3.5 w-3.5 text-emerald-300" />
              Tap Hotspots to Inspect
            </span>

            {/* Pulsing Interactive Product Hotspots */}
            {SHOP_THE_LOOK_BUNDLE.items.map((spot) => {
              const isActive = spot.id === activeHotspotId;
              return (
                <button
                  key={spot.id}
                  type="button"
                  onClick={() => setActiveHotspotId(spot.id)}
                  aria-label={`Inspect ${spot.title}`}
                  style={{
                    left: `${spot.xPercent}%`,
                    top: `${spot.yPercent}%`,
                  }}
                  className="group absolute -translate-x-1/2 -translate-y-1/2 focus:outline-none"
                >
                  <span
                    className={`absolute -inset-2.5 animate-ping rounded-full ${
                      isActive ? "bg-emerald-400/60" : "bg-white/40"
                    }`}
                  />
                  <span
                    className={`relative flex h-8 w-8 items-center justify-center rounded-full border-2 shadow-lg transition-transform duration-200 group-hover:scale-110 ${
                      isActive
                        ? "scale-110 border-white bg-[#0F6B4E] text-white"
                        : "border-white bg-white/90 text-[#1C1917]"
                    }`}
                  >
                    <span className="h-2.5 w-2.5 rounded-full bg-current" />
                  </span>
                </button>
              );
            })}

            {/* Floating Active Hotspot Callout Pill */}
            <AnimatePresence mode="wait">
              <motion.div
                key={activeHotspot.id}
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: 6 }}
                transition={{ duration: 0.22, ease: SLICKO_EASE }}
                className="absolute bottom-5 left-5 right-5 flex items-center justify-between gap-3 rounded-2xl border border-white/25 bg-white/88 p-3 shadow-xl backdrop-blur-md sm:max-w-sm dark:border-white/15 dark:bg-[#151C1A]/90"
              >
                <div className="flex min-w-0 items-center gap-3">
                  <div className="relative h-12 w-12 shrink-0 overflow-hidden rounded-xl bg-[#EFEAE2]">
                    <Image
                      src={activeHotspot.imageUrl}
                      alt={activeHotspot.title}
                      fill
                      sizes="48px"
                      className="object-cover"
                    />
                  </div>
                  <div className="min-w-0">
                    <p className="text-[10px] font-bold uppercase tracking-wider text-[#0F6B4E] dark:text-[#34D399]">
                      {activeHotspot.label} · {activeHotspot.sizeLabel}
                    </p>
                    <p className="truncate font-display text-xs font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
                      {activeHotspot.title}
                    </p>
                    <p className="tabular-nums text-xs font-bold text-[#3B261D] dark:text-emerald-300">
                      {formatInr(activeHotspot.price)}
                    </p>
                  </div>
                </div>
                <Link
                  href={`/products/${activeHotspot.productSlug}`}
                  className="shrink-0 rounded-full bg-[#3B261D] px-3 py-1.5 text-[11px] font-bold text-white hover:bg-[#0F6B4E] dark:bg-[#0F6B4E]"
                >
                  View
                </Link>
              </motion.div>
            </AnimatePresence>
          </div>

          {/* Right: Curated Checklist + 1-Click Add Bundle CTA */}
          <div className="flex flex-col justify-between p-6 sm:p-8 lg:col-span-6 lg:p-10">
            <div>
              <span className="inline-flex items-center gap-1.5 rounded-full bg-[#0F6B4E]/12 px-3 py-1 text-[11px] font-bold uppercase tracking-[0.14em] text-[#0F6B4E] dark:bg-[#0F6B4E]/20 dark:text-[#34D399]">
                Complete the Vibe
              </span>
              <h2 className="mt-3 font-display text-2xl font-extrabold tracking-tight text-[#1C1917] sm:text-3xl dark:text-[#F3F0EB]">
                {SHOP_THE_LOOK_BUNDLE.headline}
              </h2>
              <p className="mt-2 text-sm leading-relaxed text-[#57534E] dark:text-[#94A39D]">
                {SHOP_THE_LOOK_BUNDLE.subtitle}
              </p>

              {/* Individual Selectable Items */}
              <div className="mt-6 space-y-3">
                {SHOP_THE_LOOK_BUNDLE.items.map((item) => {
                  const checked = selectedIds.includes(item.id);
                  const focused = activeHotspotId === item.id;
                  return (
                    <div
                      key={item.id}
                      onMouseEnter={() => setActiveHotspotId(item.id)}
                      className={`flex items-center justify-between gap-3 rounded-2xl border p-3 transition-all ${
                        focused
                          ? "border-[#0F6B4E] bg-[#F7F3EE]/70 shadow-sm dark:border-[#34D399]/60 dark:bg-[#1C2623]"
                          : "border-[#E7E2DA] bg-white dark:border-[#24302C] dark:bg-[#151C1A]"
                      }`}
                    >
                      <button
                        type="button"
                        onClick={() => toggleItem(item.id)}
                        aria-pressed={checked}
                        className="flex min-w-0 flex-1 items-center gap-3 text-left"
                      >
                        <span
                          className={`flex h-6 w-6 shrink-0 items-center justify-center rounded-lg border transition-colors ${
                            checked
                              ? "border-[#0F6B4E] bg-[#0F6B4E] text-white"
                              : "border-[#C7C0B6] bg-transparent dark:border-[#3A4A44]"
                          }`}
                        >
                          {checked && <Check className="h-3.5 w-3.5" />}
                        </span>
                        <div className="relative h-14 w-14 shrink-0 overflow-hidden rounded-xl bg-[#EFEAE2]">
                          <Image
                            src={item.imageUrl}
                            alt={item.title}
                            fill
                            sizes="56px"
                            className="object-cover"
                          />
                        </div>
                        <div className="min-w-0">
                          <p className="text-[10px] font-bold uppercase tracking-wider text-[#0F6B4E] dark:text-[#34D399]">
                            {item.brandName} · Size {item.sizeLabel}
                          </p>
                          <p className="truncate font-display text-sm font-bold text-[#1C1917] dark:text-[#F3F0EB]">
                            {item.title}
                          </p>
                        </div>
                      </button>

                      <div className="shrink-0 text-right">
                        <p className="tabular-nums font-display text-sm font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
                          {formatInr(item.price)}
                        </p>
                        <p className="tabular-nums text-[11px] text-[#78716C] line-through">
                          {formatInr(item.mrp)}
                        </p>
                      </div>
                    </div>
                  );
                })}
              </div>
            </div>

            {/* Bundle Price Footer + 1-Click CTA */}
            <div className="mt-6 border-t border-[#E7E2DA] pt-5 dark:border-[#24302C]">
              <div className="mb-4 flex items-center justify-between">
                <div>
                  <p className="text-xs font-medium text-[#57534E] dark:text-[#94A39D]">
                    Bundle Total ({selectedItems.length} item
                    {selectedItems.length === 1 ? "" : "s"})
                  </p>
                  <div className="flex items-baseline gap-2">
                    <span className="tabular-nums font-display text-2xl font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
                      {formatInr(finalBundleTotal)}
                    </span>
                    {effectiveSavings > 0 && (
                      <span className="tabular-nums text-xs text-[#78716C] line-through">
                        {formatInr(rawSubtotal)}
                      </span>
                    )}
                  </div>
                </div>
                {effectiveSavings > 0 && (
                  <span className="tabular-nums rounded-full bg-[#0F6B4E]/12 px-3 py-1 text-xs font-extrabold text-[#0F6B4E] dark:bg-[#0F6B4E]/20 dark:text-[#34D399]">
                    Save {formatInr(effectiveSavings)}
                  </span>
                )}
              </div>

              <button
                type="button"
                disabled={selectedItems.length === 0}
                onClick={handleAddBundle}
                className={`flex h-12 w-full items-center justify-center gap-2 rounded-full text-sm font-extrabold shadow-md transition-all disabled:cursor-not-allowed disabled:opacity-50 ${
                  bundleAdded
                    ? "bg-[#0F6B4E] text-white"
                    : "bg-[#3B261D] text-[#F7F3EE] hover:bg-[#0F6B4E] dark:bg-[#0F6B4E] dark:hover:bg-[#137A58]"
                }`}
              >
                {bundleAdded ? (
                  <>
                    <Check className="h-4 w-4" />
                    Bundle Added to Bag
                  </>
                ) : (
                  <>
                    <ShoppingBag className="h-4 w-4" />
                    Add Bundle & Save{" "}
                    {formatInr(
                      effectiveSavings || SHOP_THE_LOOK_BUNDLE.bundleSavingsInr
                    )}
                  </>
                )}
              </button>
            </div>
          </div>
        </div>
      </motion.div>
    </section>
  );
}
