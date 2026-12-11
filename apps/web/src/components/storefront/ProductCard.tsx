"use client";

import React, { useState } from "react";
import Link from "next/link";
import {
  Check,
  Crown,
  Flame,
  Heart,
  Scale,
  ShieldCheck,
  ShoppingBag,
  Star,
  Zap,
} from "lucide-react";
import type { Product } from "@/lib/types";
import { useSlicko } from "@/providers/AppProviders";
import {
  cn,
  computeDiscountPercent,
  formatInr,
  getStockMeta,
} from "@/lib/utils";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";

function isAccessoryAspect(product: Product): boolean {
  const slug = product.categorySlug.toLowerCase();
  return (
    slug.includes("watch") ||
    slug.includes("bag") ||
    slug.includes("audio") ||
    slug.includes("electronic") ||
    slug.includes("beauty") ||
    slug.includes("home")
  );
}

export function ProductCard({ product }: { product: Product }) {
  const {
    addToCart,
    toggleWishlist,
    wishlistSlugs,
    compareSlugs,
    toggleCompare,
    setCartDrawerOpen,
  } = useSlicko();

  const defaultIdx = Math.max(
    0,
    product.variants.findIndex((v) => v.isDefault)
  );
  const [activeVariantIdx, setActiveVariantIdx] = useState(defaultIdx);

  const activeVariant =
    product.variants[activeVariantIdx] ?? product.variants[0];
  const wishlisted = wishlistSlugs.includes(product.slug);
  const inCompare = compareSlugs.includes(product.slug);
  const discount = computeDiscountPercent(
    activeVariant.mrp,
    activeVariant.sellingPrice
  );
  const stockMeta = getStockMeta(activeVariant.availableQty);

  const isLuxe = Boolean(
    product.isLuxe ||
      product.categorySlug === "luxe" ||
      product.collections?.includes("luxe")
  );
  const isGenZ = Boolean(
    product.categorySlug === "genz" || product.collections?.includes("genz")
  );
  const isSaree =
    product.categorySlug.includes("saree") ||
    /saree|banarasi/i.test(product.title);

  // Colour swatch scrubbing crossfade image
  const gallery =
    product.galleryUrls.length > 0 ? product.galleryUrls : [product.imageUrl];
  const primaryImage = gallery[activeVariantIdx % gallery.length] ?? product.imageUrl;
  const hoverImage =
    product.hoverImageUrl ?? gallery[(activeVariantIdx + 1) % gallery.length];
  const squareAspect = isAccessoryAspect(product);

  // Deduplicated colour swatches for scrubbing
  const colorSwatches = product.variants.reduce<
    Array<{ idx: number; colorName: string; colorHex: string }>
  >((acc, v, idx) => {
    if (!acc.some((c) => c.colorHex === v.colorHex)) {
      acc.push({ idx, colorName: v.colorName, colorHex: v.colorHex });
    }
    return acc;
  }, []);

  return (
    <div
      className={cn(
        "surface-card group relative flex flex-col overflow-hidden rounded-3xl transition-all duration-300 hover:-translate-y-1 hover:shadow-xl",
        isLuxe
          ? "border-[#C59B27]/65 ring-1 ring-[#C59B27]/20"
          : "border-[rgba(107,20,26,0.10)] dark:border-[rgba(226,184,75,0.20)]"
      )}
    >
      {/* Aspect-Locked Gallery Image Container: 4:5 Apparel/Sarees vs 1:1 Watches/Accessories */}
      <div
        className={cn(
          "relative overflow-hidden bg-[#F2EAE3] dark:bg-[#2A161E]",
          squareAspect ? "aspect-square" : "aspect-[4/5]"
        )}
      >
        <Link href={`/product/${product.slug}`} className="block h-full w-full">
          <img
            src={primaryImage}
            alt={product.title}
            className={cn(
              "h-full w-full object-cover transition-all duration-500",
              hoverImage && hoverImage !== primaryImage
                ? "group-hover:scale-105 group-hover:opacity-0"
                : "group-hover:scale-105"
            )}
          />
          {hoverImage && hoverImage !== primaryImage && (
            <img
              src={hoverImage}
              alt={`${product.title} alternate view`}
              className="absolute inset-0 h-full w-full object-cover opacity-0 transition-all duration-500 group-hover:scale-105 group-hover:opacity-100"
            />
          )}
          <div className="pointer-events-none absolute inset-x-0 bottom-0 h-24 bg-gradient-to-t from-[#12080C]/55 via-[#12080C]/15 to-transparent" />
        </Link>

        {/* Top-Left Editorial Badges */}
        <div className="absolute left-3 top-3 flex flex-col items-start gap-1.5">
          {isLuxe && (
            <span className="inline-flex items-center gap-1 rounded-full border border-[#E2B84B]/55 bg-[#12080C]/82 px-2.5 py-0.5 text-[10px] font-extrabold uppercase tracking-wider text-[#F8E09B] backdrop-blur-md">
              <Crown className="h-3 w-3 text-[#E2B84B]" />
              Authenticated Luxe
            </span>
          )}
          {!isLuxe && isGenZ && (
            <span className="inline-flex items-center gap-1 rounded-full bg-gradient-to-r from-[#6B141A] to-[#F97316] px-2.5 py-0.5 text-[10px] font-extrabold uppercase tracking-wider text-white shadow-sm">
              <Flame className="h-3 w-3" />
              FWD Drop
            </span>
          )}
          {discount > 0 && (
            <span className="tabular-nums rounded-full bg-[#6B141A]/92 px-2.5 py-0.5 text-[10px] font-extrabold text-white shadow-sm backdrop-blur-sm dark:bg-[#E2B84B] dark:text-[#12080C]">
              {discount}% OFF
            </span>
          )}
        </div>

        {/* Top-Right Frosted Wishlist & Compare Action Stack (>= 44px touch targets) */}
        <div className="absolute right-2.5 top-2.5 flex flex-col gap-1.5">
          <button
            type="button"
            onClick={() => toggleWishlist(product)}
            aria-label={wishlisted ? "Remove from wishlist" : "Add to wishlist"}
            className={cn(
              "slicko-glass flex h-10 w-10 items-center justify-center rounded-full shadow-sm transition hover:scale-105",
              wishlisted ? "text-rose-500" : "text-[#261215] dark:text-[#F8EFEA]"
            )}
          >
            <Heart className={cn("h-4 w-4", wishlisted && "fill-current")} />
          </button>
          <button
            type="button"
            onClick={() => toggleCompare(product.slug)}
            aria-label={inCompare ? "Remove from compare" : "Add to compare"}
            title="Compare SKU (up to 4)"
            className={cn(
              "flex h-10 w-10 items-center justify-center rounded-full shadow-sm transition hover:scale-105",
              inCompare
                ? "bg-[#6B141A] text-white dark:bg-[#E2B84B] dark:text-[#12080C]"
                : "slicko-glass text-[#261215] dark:text-[#F8EFEA]"
            )}
          >
            {inCompare ? (
              <Check className="h-4 w-4" />
            ) : (
              <Scale className="h-4 w-4" />
            )}
          </button>
        </div>

        {/* Bottom-Left Status + Express 60m + Saree Blouse Piece Tag */}
        <div className="absolute bottom-3 left-3 flex flex-wrap items-center gap-1.5">
          <Badge variant={stockMeta.tone} className="backdrop-blur-md">
            {stockMeta.label}
          </Badge>
          {product.isExpress60Min && (
            <span className="inline-flex items-center gap-0.5 rounded-full bg-white/88 px-2 py-0.5 text-[10px] font-extrabold text-[#0F6B4E] shadow-xs backdrop-blur-md dark:bg-[#12080C]/88 dark:text-[#6EE7B7]">
              <Zap className="h-2.5 w-2.5" /> 60m
            </span>
          )}
          {isSaree && (
            <span className="rounded-full bg-[#12080C]/85 px-2 py-0.5 text-[10px] font-bold text-[#F8E09B] backdrop-blur-md">
              0.8m Blouse Piece
            </span>
          )}
        </div>
      </div>

      {/* Crisp Gallery Card Body */}
      <div className="flex flex-1 flex-col p-4">
        <div className="flex items-center justify-between gap-2 text-[11px]">
          <span className="inline-flex items-center gap-1 font-extrabold uppercase tracking-[0.08em] text-[#6B141A] dark:text-[#E2B84B]">
            <ShieldCheck className="h-3.5 w-3.5 text-[#C59B27]" />
            {product.brandName}
          </span>
          <span className="tabular-nums inline-flex items-center gap-1 font-bold text-[#261215] dark:text-[#F8EFEA]">
            <Star className="h-3.5 w-3.5 fill-amber-400 text-amber-400" />
            {product.ratingAvg.toFixed(1)}
          </span>
        </div>

        <Link
          href={`/product/${product.slug}`}
          className="mt-1.5 line-clamp-1 font-display text-[15px] font-bold tracking-[-0.01em] text-[#261215] transition-colors group-hover:text-[#6B141A] dark:text-[#F8EFEA] dark:group-hover:text-[#E2B84B]"
        >
          {product.title}
        </Link>

        <p className="mt-0.5 line-clamp-1 text-xs text-[#6A4F54] dark:text-[#C8B5BC]">
          {product.subtitle}
        </p>

        {/* Card-Level Interactive Colour Swatch Scrubbing */}
        {colorSwatches.length > 1 && (
          <div className="mt-2.5 flex items-center gap-1.5">
            {colorSwatches.slice(0, 5).map((sw) => {
              const selected = activeVariant.colorHex === sw.colorHex;
              return (
                <button
                  key={sw.colorHex}
                  type="button"
                  onMouseEnter={() => setActiveVariantIdx(sw.idx)}
                  onClick={() => setActiveVariantIdx(sw.idx)}
                  aria-label={`Select color ${sw.colorName}`}
                  title={sw.colorName}
                  className={cn(
                    "h-4 w-4 rounded-full border transition-transform",
                    selected
                      ? "scale-110 ring-2 ring-[#6B141A] ring-offset-1 dark:ring-[#E2B84B] dark:ring-offset-[#1E0F15]"
                      : "border-black/20 hover:scale-105"
                  )}
                  style={{ backgroundColor: sw.colorHex }}
                />
              );
            })}
            <span className="ml-1 truncate text-[10px] font-semibold text-[#6A4F54] dark:text-[#C8B5BC]">
              {activeVariant.colorName}
            </span>
          </div>
        )}

        {/* Unified Price & Cashback Cluster + Minimal Pill Add CTA */}
        <div className="mt-auto flex items-end justify-between gap-2 pt-4">
          <div>
            <p className="tabular-nums font-display text-lg font-extrabold text-[#261215] dark:text-[#F8EFEA]">
              {formatInr(activeVariant.sellingPrice)}
            </p>
            <div className="flex items-center gap-1.5">
              <span className="tabular-nums text-xs text-[#8A7D79] line-through">
                {formatInr(activeVariant.mrp)}
              </span>
              <span className="text-[10px] font-bold text-[#0F6B4E] dark:text-[#6EE7B7]">
                Slicko Assured
              </span>
            </div>
          </div>
          <Button
            size="sm"
            disabled={activeVariant.availableQty <= 0}
            onClick={() => {
              addToCart(product, activeVariant.id, 1);
              setCartDrawerOpen(true);
            }}
            className="slicko-press min-h-[40px] rounded-full bg-[#6B141A] px-4 text-white hover:bg-[#520E13] dark:bg-[#E2B84B] dark:text-[#12080C] dark:hover:bg-[#F1CF6B]"
          >
            <ShoppingBag className="h-3.5 w-3.5" />
            <span>Add</span>
          </Button>
        </div>
      </div>
    </div>
  );
}
