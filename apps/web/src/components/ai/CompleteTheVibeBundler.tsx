"use client";

import { useMemo, useState } from "react";
import Link from "next/link";
import { Check, Plus, ShoppingBag, Sparkles } from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { buildCompleteTheVibeBundle } from "@/lib/ai-engine";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import type { Product } from "@/lib/types";
import { cn, formatInr } from "@/lib/utils";

export function CompleteTheVibeBundler({ product }: { product: Product }) {
  const { products, addToCart, pushToast } = useSlicko();
  const companions = useMemo(
    () => buildCompleteTheVibeBundle(product, products),
    [product, products]
  );

  const [selectedSlugs, setSelectedSlugs] = useState<string[]>(() => [
    product.slug,
    ...companions.map((c) => c.slug),
  ]);

  const bundleItems = useMemo(
    () => [product, ...companions],
    [product, companions]
  );

  const activeItems = bundleItems.filter((item) =>
    selectedSlugs.includes(item.slug)
  );
  const rawTotal = activeItems.reduce(
    (sum, item) => sum + (item.variants[0]?.sellingPrice ?? 0),
    0
  );
  const bundleEligible = activeItems.length >= 2;
  const bundleDiscount = bundleEligible ? Math.round(rawTotal * 0.15) : 0;
  const finalBundleTotal = rawTotal - bundleDiscount;

  const toggleSlug = (slug: string) => {
    if (slug === product.slug) return; // Anchor item stays checked
    setSelectedSlugs((prev) =>
      prev.includes(slug) ? prev.filter((s) => s !== slug) : [...prev, slug]
    );
  };

  const handleAddBundle = () => {
    for (const item of activeItems) {
      const v =
        item.variants.find((vr) => vr.availableQty > 0) ?? item.variants[0];
      if (v) addToCart(item, v.id, 1);
    }
    pushToast({
      title: `Complete the Vibe Bundle Added!`,
      description: bundleEligible
        ? `${activeItems.length} paired items added — unlock 15% bundle savings (${formatInr(bundleDiscount)} off)!`
        : "Item added to your Slicko cart.",
      tone: "emerald",
    });
  };

  if (companions.length === 0) return null;

  return (
    <section className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card sm:p-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <div className="flex items-center gap-2">
            <Sparkles className="h-5 w-5 text-slicko-emerald" />
            <h2 className="font-display text-xl font-extrabold">
              Complete the Vibe — Dynamic AI Bundle
            </h2>
          </div>
          <p className="mt-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
            Cross-category styling matches curated from live Bengaluru Express inventory.
          </p>
        </div>
        <Badge variant="espresso" className="px-3 py-1 text-xs">
          Buy Together &amp; Save 15%
        </Badge>
      </div>

      <div className="mt-6 grid gap-5 lg:grid-cols-12 lg:items-center">
        <div className="flex flex-wrap items-center gap-3 lg:col-span-8">
          {bundleItems.map((item, idx) => {
            const checked = selectedSlugs.includes(item.slug);
            const isCurrent = item.slug === product.slug;
            const v = item.variants[0];

            return (
              <div key={item.slug} className="flex items-center gap-3">
                {idx > 0 && (
                  <div className="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-slicko-cream text-[#8A837C] dark:bg-[#0F1614]">
                    <Plus className="h-4 w-4" />
                  </div>
                )}

                <div
                  onClick={() => toggleSlug(item.slug)}
                  role="checkbox"
                  aria-checked={checked}
                  tabIndex={0}
                  onKeyDown={(e) => {
                    if (e.key === "Enter" || e.key === " ") {
                      e.preventDefault();
                      toggleSlug(item.slug);
                    }
                  }}
                  className={cn(
                    "relative w-44 cursor-pointer rounded-2xl border p-3 transition",
                    checked
                      ? "border-slicko-emerald bg-slicko-emerald-soft/45 dark:bg-[#132E25]"
                      : "border-[#E7E2DA] bg-slicko-cream/40 opacity-60 dark:border-slicko-oled-border dark:bg-[#0F1614]"
                  )}
                >
                  <div className="absolute right-2.5 top-2.5 flex h-5 w-5 items-center justify-center rounded-full bg-slicko-emerald text-white">
                    {checked && <Check className="h-3 w-3" />}
                  </div>

                  <img
                    src={item.imageUrl}
                    alt={item.title}
                    className="h-24 w-full rounded-xl object-cover"
                  />
                  <p className="mt-2 text-[10px] font-bold uppercase tracking-wider text-slicko-emerald">
                    {isCurrent ? "This Item" : item.categoryName}
                  </p>
                  <Link
                    href={`/products/${item.slug}`}
                    onClick={(e) => e.stopPropagation()}
                    className="mt-0.5 block truncate text-xs font-extrabold hover:text-slicko-emerald"
                  >
                    {item.title}
                  </Link>
                  <p className="tabular-nums mt-1 text-xs font-extrabold">
                    {formatInr(v?.sellingPrice ?? 0)}
                  </p>
                </div>
              </div>
            );
          })}
        </div>

        {/* Bundle Summary & 1-Tap CTA */}
        <div className="rounded-2xl border border-slicko-emerald/30 bg-slicko-cream/60 p-5 dark:border-slicko-emerald/40 dark:bg-[#0F1614] lg:col-span-4">
          <p className="text-xs font-bold uppercase tracking-wider text-[#8A837C]">
            Bundle Price ({activeItems.length} items)
          </p>
          <div className="mt-1.5 flex items-baseline gap-2.5">
            <span className="tabular-nums font-display text-2xl font-extrabold text-[#1C1917] dark:text-white">
              {formatInr(finalBundleTotal)}
            </span>
            {bundleDiscount > 0 && (
              <span className="tabular-nums text-sm text-[#8A837C] line-through">
                {formatInr(rawTotal)}
              </span>
            )}
          </div>
          {bundleDiscount > 0 && (
            <p className="tabular-nums mt-1 text-xs font-bold text-slicko-emerald dark:text-[#6EE7B7]">
              Instant 15% Bundle Savings: -{formatInr(bundleDiscount)}
            </p>
          )}
          <Button
            type="button"
            className="mt-4 w-full"
            onClick={handleAddBundle}
          >
            <ShoppingBag className="h-4 w-4" />
            <span>Add {activeItems.length} Items Together</span>
          </Button>
        </div>
      </div>
    </section>
  );
}
