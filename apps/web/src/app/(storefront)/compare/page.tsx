"use client";

import React, { useMemo } from "react";
import Link from "next/link";
import {
  ArrowLeft,
  CheckCircle2,
  Scale,
  ShieldCheck,
  ShoppingBag,
  Star,
  X,
  Zap,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { computeDiscountPercent, formatInr } from "@/lib/utils";
import { Button } from "@/components/ui/button";

export default function ComparePage() {
  const {
    products,
    compareSlugs,
    toggleCompare,
    clearCompare,
    addToCart,
    setCartDrawerOpen,
  } = useSlicko();

  const items = useMemo(() => {
    const matched = products.filter((p) => compareSlugs.includes(p.slug));
    return matched.length > 0 ? matched : products.slice(0, 2);
  }, [products, compareSlugs]);

  const specKeys = useMemo(() => {
    const set = new Set<string>();
    items.forEach((p) => Object.keys(p.specs).forEach((k) => set.add(k)));
    return Array.from(set).slice(0, 6);
  }, [items]);

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <Link
            href="/shop"
            className="inline-flex items-center gap-1.5 text-xs font-bold text-[#6E1A2B] hover:underline dark:text-[#E2B84B]"
          >
            <ArrowLeft className="h-3.5 w-3.5" /> Back to Catalog
          </Link>
          <h1 className="mt-1 flex items-center gap-2 font-display text-3xl font-extrabold">
            <Scale className="h-6 w-6 text-[#C59B27]" />
            Side-by-Side Product Comparison ({items.length}/4)
          </h1>
        </div>
        {compareSlugs.length > 0 && (
          <Button variant="outline" onClick={clearCompare} className="min-h-[44px]">
            Clear Tray
          </Button>
        )}
      </div>

      <div className="slicko-glass overflow-x-auto rounded-3xl p-4 shadow-sm sm:p-6">
        <table className="w-full min-w-[680px] border-collapse text-left text-sm">
          <thead>
            <tr className="border-b border-[rgba(197,155,39,0.28)]">
              <th className="w-44 py-4 pr-4 align-top text-xs font-extrabold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
                Specification
              </th>
              {items.map((product) => {
                const v = product.variants[0];
                const disc = computeDiscountPercent(v.mrp, v.sellingPrice);
                return (
                  <th key={product.slug} className="w-60 px-3 py-4 align-top">
                    <div className="relative rounded-2xl border border-[rgba(197,155,39,0.28)] bg-white/90 p-3 dark:bg-[#241219]">
                      <button
                        type="button"
                        onClick={() => toggleCompare(product.slug)}
                        aria-label={`Remove ${product.title}`}
                        className="absolute right-2 top-2 flex h-7 w-7 items-center justify-center rounded-full bg-black/10 hover:bg-rose-500 hover:text-white"
                      >
                        <X className="h-3.5 w-3.5" />
                      </button>
                      <img
                        src={product.imageUrl}
                        alt={product.title}
                        className="aspect-[4/3] w-full rounded-xl object-cover"
                      />
                      <p className="mt-2.5 text-[10px] font-extrabold uppercase tracking-wider text-[#6E1A2B] dark:text-[#E2B84B]">
                        {product.brandName}
                      </p>
                      <Link
                        href={`/product/${product.slug}`}
                        className="mt-0.5 line-clamp-1 font-display text-sm font-extrabold hover:underline"
                      >
                        {product.title}
                      </Link>
                      <div className="mt-2 flex items-baseline gap-2">
                        <span className="tabular-nums font-display text-lg font-extrabold">
                          {formatInr(v.sellingPrice)}
                        </span>
                        {disc > 0 && (
                          <span className="tabular-nums text-xs font-bold text-[#0F6B4E] dark:text-[#6EE7B7]">
                            {disc}% OFF
                          </span>
                        )}
                      </div>
                      <Button
                        size="sm"
                        onClick={() => {
                          addToCart(product, v.id, 1);
                          setCartDrawerOpen(true);
                        }}
                        className="mt-3 min-h-[40px] w-full bg-[#6E1A2B] text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
                      >
                        <ShoppingBag className="h-3.5 w-3.5" /> Add to Bag
                      </Button>
                    </div>
                  </th>
                );
              })}
            </tr>
          </thead>
          <tbody className="divide-y divide-[rgba(197,155,39,0.2)] text-xs">
            <tr>
              <td className="py-3.5 pr-4 font-bold text-[#6E5258] dark:text-[#C8B5BC]">
                Customer Rating
              </td>
              {items.map((p) => (
                <td key={p.slug} className="tabular-nums px-3 py-3.5 font-extrabold">
                  <span className="inline-flex items-center gap-1">
                    <Star className="h-3.5 w-3.5 fill-amber-400 text-amber-400" />
                    {p.ratingAvg.toFixed(1)} ({p.reviewCount} reviews)
                  </span>
                </td>
              ))}
            </tr>
            <tr>
              <td className="py-3.5 pr-4 font-bold text-[#6E5258] dark:text-[#C8B5BC]">
                Bengaluru Express
              </td>
              {items.map((p) => (
                <td key={p.slug} className="px-3 py-3.5 font-bold">
                  {p.isExpress60Min !== false ? (
                    <span className="inline-flex items-center gap-1 text-[#0F6B4E] dark:text-[#6EE7B7]">
                      <Zap className="h-3.5 w-3.5" /> 60-Min Dark Store
                    </span>
                  ) : (
                    <span>Standard 2–3 Days</span>
                  )}
                </td>
              ))}
            </tr>
            <tr>
              <td className="py-3.5 pr-4 font-bold text-[#6E5258] dark:text-[#C8B5BC]">
                Quality Guarantee
              </td>
              {items.map((p) => (
                <td key={p.slug} className="px-3 py-3.5 font-bold">
                  <span className="inline-flex items-center gap-1 text-[#6E1A2B] dark:text-[#E2B84B]">
                    <ShieldCheck className="h-3.5 w-3.5" /> Slicko Assured + Open-Box OTP
                  </span>
                </td>
              ))}
            </tr>
            <tr>
              <td className="py-3.5 pr-4 font-bold text-[#6E5258] dark:text-[#C8B5BC]">
                Colour Swatches
              </td>
              {items.map((p) => (
                <td key={p.slug} className="px-3 py-3.5">
                  <div className="flex items-center gap-1.5">
                    {p.variants.slice(0, 4).map((v) => (
                      <span
                        key={v.id}
                        title={v.colorName}
                        className="h-4 w-4 rounded-full border border-black/20"
                        style={{ backgroundColor: v.colorHex }}
                      />
                    ))}
                  </div>
                </td>
              ))}
            </tr>
            {specKeys.map((key) => (
              <tr key={key}>
                <td className="py-3.5 pr-4 font-bold text-[#6E5258] dark:text-[#C8B5BC]">
                  {key}
                </td>
                {items.map((p) => (
                  <td key={p.slug} className="px-3 py-3.5 font-semibold">
                    {p.specs[key] ?? (
                      <span className="inline-flex items-center gap-1 text-[#8A837C]">
                        <CheckCircle2 className="h-3 w-3" /> Standard Slicko Spec
                      </span>
                    )}
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
