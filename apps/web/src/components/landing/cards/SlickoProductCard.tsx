"use client";

import React, { useMemo, useState } from "react";
import Image from "next/image";
import Link from "next/link";
import { AnimatePresence, motion } from "framer-motion";
import { Check, Heart, Plus, Star, Zap } from "lucide-react";
import type { LandingProduct } from "@/data/landingSeed";
import { SLICKO_EASE } from "@/data/landingSeed";
import { computeDiscountPercent, formatInr } from "@/lib/utils";
import { useSlicko } from "@/providers/AppProviders";

interface SlickoProductCardProps {
  product: LandingProduct;
  expressModeActive?: boolean;
  onAddedToCart?: () => void;
  priority?: boolean;
}

export function SlickoProductCard({
  product,
  expressModeActive = false,
  onAddedToCart,
  priority = false,
}: SlickoProductCardProps) {
  const { addToCart, toggleWishlist, wishlistSlugs } = useSlicko();
  const [hovered, setHovered] = useState(false);
  const [selectedColor, setSelectedColor] = useState<string>(
    product.variants.find((v) => v.isDefault)?.colorName ??
      product.variants[0]?.colorName ??
      ""
  );
  const [justAddedVariantId, setJustAddedVariantId] = useState<number | null>(
    null
  );
  const [heartBurstKey, setHeartBurstKey] = useState(0);
  const [imgLoaded, setImgLoaded] = useState(false);

  const isWishlisted = wishlistSlugs.includes(product.slug);

  const uniqueColors = useMemo(() => {
    const map = new Map<string, string>();
    for (const v of product.variants) {
      if (!map.has(v.colorName)) {
        map.set(v.colorName, v.colorHex);
      }
    }
    return Array.from(map.entries()).map(([name, hex]) => ({ name, hex }));
  }, [product.variants]);

  const activeVariant = useMemo(() => {
    return (
      product.variants.find(
        (v) => v.colorName === selectedColor && v.availableQty > 0
      ) ??
      product.variants.find((v) => v.colorName === selectedColor) ??
      product.variants.find((v) => v.isDefault) ??
      product.variants[0]
    );
  }, [product.variants, selectedColor]);

  const sizeOptions = useMemo(() => {
    const byColor = product.variants.filter((v) => v.colorName === selectedColor);
    const list = byColor.length > 0 ? byColor : product.variants;
    const seen = new Set<string>();
    return list.filter((v) => {
      if (seen.has(v.size)) return false;
      seen.add(v.size);
      return true;
    });
  }, [product.variants, selectedColor]);

  const totalStock = useMemo(
    () => product.variants.reduce((sum, v) => sum + v.availableQty, 0),
    [product.variants]
  );

  const discountPct = activeVariant
    ? computeDiscountPercent(activeVariant.mrp, activeVariant.sellingPrice)
    : 0;

  const reviewCountLabel =
    product.reviewCount >= 1000
      ? `${(product.reviewCount / 1000).toFixed(1)}k`
      : String(product.reviewCount);

  const handleQuickAddSize = (variantId: number) => {
    addToCart(product, variantId, 1);
    setJustAddedVariantId(variantId);
    onAddedToCart?.();
    window.setTimeout(() => {
      setJustAddedVariantId((cur) => (cur === variantId ? null : cur));
    }, 1400);
  };

  const handleWishlistClick = (e: React.MouseEvent) => {
    e.preventDefault();
    e.stopPropagation();
    setHeartBurstKey((k) => k + 1);
    toggleWishlist(product);
  };

  return (
    <motion.article
      layout
      initial={{ opacity: 0, y: 16 }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true, amount: 0.15 }}
      whileHover={{ y: -4 }}
      transition={{ duration: 0.35, ease: SLICKO_EASE }}
      onMouseEnter={() => setHovered(true)}
      onMouseLeave={() => setHovered(false)}
      className="group relative flex flex-col overflow-hidden rounded-[22px] border border-[#E7E2DA] bg-white shadow-card transition-shadow duration-300 hover:shadow-card-hover dark:border-[#24302C] dark:bg-[#151C1A]"
    >
      {/* Fixed aspect-ratio media frame -> CLS = 0 */}
      <div className="relative aspect-[4/4.6] w-full overflow-hidden bg-[#F2ECE4] dark:bg-[#1C2623]">
        {!imgLoaded && (
          <div className="absolute inset-0 animate-pulse bg-gradient-to-br from-[#EFE9E0] via-[#F7F3EE] to-[#E9E2D7] dark:from-[#1A2421] dark:via-[#22302B] dark:to-[#18211E]" />
        )}

        <Link
          href={`/products/${product.slug}`}
          className="block h-full w-full"
          aria-label={`View ${product.title}`}
        >
          {/* Primary Angle */}
          <Image
            src={product.imageUrl}
            alt={product.title}
            fill
            priority={priority}
            sizes="(max-width: 640px) 50vw, (max-width: 1024px) 33vw, 25vw"
            onLoad={() => setImgLoaded(true)}
            className={`object-cover transition-all duration-500 ease-out ${
              hovered && product.secondaryImageUrl !== product.imageUrl
                ? "scale-105 opacity-0"
                : "scale-100 opacity-100 group-hover:scale-105"
            }`}
          />

          {/* Secondary Hover Angle */}
          {product.secondaryImageUrl !== product.imageUrl && (
            <Image
              src={product.secondaryImageUrl}
              alt={`${product.title} alternate view`}
              fill
              sizes="(max-width: 640px) 50vw, (max-width: 1024px) 33vw, 25vw"
              className={`object-cover transition-all duration-500 ease-out ${
                hovered ? "scale-105 opacity-100" : "scale-100 opacity-0"
              }`}
            />
          )}
        </Link>

        {/* Top-Left Discount Micro-Badge */}
        {discountPct > 0 && (
          <span className="tabular-nums pointer-events-none absolute left-3 top-3 z-10 inline-flex items-center rounded-full bg-[#3B261D] px-2.5 py-1 text-[11px] font-bold tracking-wide text-[#F7F3EE] shadow-sm dark:bg-[#0F6B4E]">
            {discountPct}% OFF
          </span>
        )}

        {/* Top-Right Animated Heart-Burst Wishlist Button */}
        <motion.button
          type="button"
          onClick={handleWishlistClick}
          whileTap={{ scale: 0.85 }}
          aria-label={
            isWishlisted
              ? `Remove ${product.title} from wishlist`
              : `Save ${product.title} to wishlist`
          }
          className="absolute right-3 top-3 z-20 flex h-9 w-9 items-center justify-center rounded-full border border-white/50 bg-white/85 text-[#1C1917] shadow-sm backdrop-blur-md transition-colors hover:bg-white dark:border-white/10 dark:bg-[#151C1A]/85 dark:text-[#F3F0EB]"
        >
          <AnimatePresence>
            {isWishlisted && heartBurstKey > 0 && (
              <motion.span
                key={heartBurstKey}
                initial={{ scale: 0.5, opacity: 0.9 }}
                animate={{ scale: 2.1, opacity: 0 }}
                exit={{ opacity: 0 }}
                transition={{ duration: 0.45, ease: SLICKO_EASE }}
                className="pointer-events-none absolute inset-0 rounded-full border-2 border-[#E11D48]"
              />
            )}
          </AnimatePresence>
          <Heart
            className={`h-4 w-4 transition-all duration-200 ${
              isWishlisted
                ? "scale-110 fill-[#E11D48] text-[#E11D48]"
                : "text-[#1C1917] dark:text-[#F3F0EB]"
            }`}
          />
        </motion.button>

        {/* Bottom-Left Stock Urgency / Express 60-Min Micro-Badge */}
        <div
          className={`pointer-events-none absolute bottom-3 left-3 z-10 flex flex-wrap gap-1.5 transition-all duration-200 ${
            hovered ? "translate-y-2 opacity-0" : "translate-y-0 opacity-100"
          }`}
        >
          {totalStock > 0 && totalStock <= 3 ? (
            <span className="inline-flex items-center gap-1 rounded-full bg-amber-100/95 px-2.5 py-1 text-[11px] font-semibold text-amber-900 shadow-sm backdrop-blur-md dark:bg-amber-500/20 dark:text-amber-200">
              <span className="h-1.5 w-1.5 animate-pulse rounded-full bg-amber-500" />
              {totalStock === 1 ? "Only 1 left" : `Only ${totalStock} left`}
            </span>
          ) : product.express60Min || expressModeActive ? (
            <span className="inline-flex items-center gap-1 rounded-full bg-[#0F6B4E]/90 px-2.5 py-1 text-[11px] font-semibold text-white shadow-sm backdrop-blur-md">
              <Zap className="h-3 w-3 fill-current" />
              Express 60-Min
            </span>
          ) : null}
        </div>

        {/* Floating Frosted Glass Quick-Size Tray (Zero-Hustle Add) */}
        <motion.div
          initial={false}
          animate={{
            y: hovered ? 0 : 18,
            opacity: hovered ? 1 : 0,
          }}
          transition={{ duration: 0.24, ease: SLICKO_EASE }}
          className={`absolute inset-x-2.5 bottom-2.5 z-20 rounded-2xl border border-white/60 bg-white/88 p-2.5 shadow-lg backdrop-blur-md dark:border-white/10 dark:bg-[#151C1A]/90 ${
            hovered ? "pointer-events-auto" : "pointer-events-none"
          }`}
        >
          <div className="mb-1.5 flex items-center justify-between px-0.5">
            <span className="text-[10px] font-bold uppercase tracking-wider text-[#57534E] dark:text-[#A8B5B0]">
              Quick Add · Select Size
            </span>
            {justAddedVariantId !== null && (
              <span className="inline-flex items-center gap-1 text-[10px] font-bold text-[#0F6B4E] dark:text-[#34D399]">
                <Check className="h-3 w-3" /> Added
              </span>
            )}
          </div>
          <div className="flex flex-wrap gap-1.5">
            {sizeOptions.slice(0, 4).map((variant) => {
              const out = variant.availableQty <= 0;
              const added = justAddedVariantId === variant.id;
              return (
                <button
                  key={variant.id}
                  type="button"
                  disabled={out}
                  onClick={(e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    handleQuickAddSize(variant.id);
                  }}
                  className={`tabular-nums flex min-w-[44px] flex-1 items-center justify-center rounded-xl px-2 py-1.5 text-[11px] font-semibold transition-all ${
                    added
                      ? "bg-[#0F6B4E] text-white"
                      : out
                        ? "cursor-not-allowed bg-[#EFEAE2]/70 text-[#A8A29E] line-through dark:bg-[#1F2A26]"
                        : "border border-[#E7E2DA] bg-white text-[#1C1917] hover:border-[#3B261D] hover:bg-[#3B261D] hover:text-white dark:border-[#2A3934] dark:bg-[#1C2623] dark:text-[#F3F0EB] dark:hover:border-[#0F6B4E] dark:hover:bg-[#0F6B4E]"
                  }`}
                >
                  {added ? <Check className="h-3.5 w-3.5" /> : variant.size}
                </button>
              );
            })}
          </div>
        </motion.div>
      </div>

      {/* Clean Metadata Footer */}
      <div className="flex flex-1 flex-col justify-between p-3.5 sm:p-4">
        <div>
          <div className="mb-1 flex items-center justify-between gap-2">
            <span className="text-[11px] font-bold uppercase tracking-[0.12em] text-[#0F6B4E] dark:text-[#34D399]">
              {product.brandName}
            </span>
            <span className="tabular-nums inline-flex items-center gap-1 rounded-full bg-[#F7F3EE] px-2 py-0.5 text-[11px] font-semibold text-[#1C1917] dark:bg-[#1D2824] dark:text-[#E7E2DA]">
              <Star className="h-3 w-3 fill-amber-400 text-amber-400" />
              {product.ratingAvg.toFixed(1)}
              <span className="font-normal text-[#78716C] dark:text-[#94A39D]">
                ({reviewCountLabel})
              </span>
            </span>
          </div>

          <Link
            href={`/products/${product.slug}`}
            className="block truncate font-display text-[15px] font-bold text-[#1C1917] transition-colors hover:text-[#0F6B4E] dark:text-[#F3F0EB] dark:hover:text-[#34D399]"
            title={product.title}
          >
            {product.title}
          </Link>

          {/* Interactive Color Swatches */}
          {uniqueColors.length > 1 && (
            <div className="mt-2 flex items-center gap-1.5">
              {uniqueColors.slice(0, 4).map((color) => {
                const active = color.name === selectedColor;
                return (
                  <button
                    key={color.name}
                    type="button"
                    onClick={() => setSelectedColor(color.name)}
                    title={color.name}
                    aria-label={`Select color ${color.name}`}
                    className={`h-4 w-4 rounded-full border transition-transform ${
                      active
                        ? "scale-110 ring-2 ring-[#0F6B4E] ring-offset-1 dark:ring-[#34D399] dark:ring-offset-[#151C1A]"
                        : "border-black/15 hover:scale-110 dark:border-white/20"
                    }`}
                    style={{ backgroundColor: color.hex }}
                  />
                );
              })}
            </div>
          )}
        </div>

        {/* Price + Mobile Quick Add */}
        <div className="mt-3 flex items-end justify-between gap-2 pt-2">
          <div className="flex flex-wrap items-baseline gap-1.5">
            <span className="tabular-nums font-display text-lg font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
              {formatInr(activeVariant?.sellingPrice ?? 0)}
            </span>
            {activeVariant && activeVariant.mrp > activeVariant.sellingPrice && (
              <span className="tabular-nums text-xs text-[#78716C] line-through dark:text-[#8E9E98]">
                {formatInr(activeVariant.mrp)}
              </span>
            )}
          </div>

          <button
            type="button"
            onClick={() => activeVariant && handleQuickAddSize(activeVariant.id)}
            aria-label={`Quick add ${product.title}`}
            className={`inline-flex h-8 items-center gap-1 rounded-full px-3 text-xs font-semibold transition-all ${
              justAddedVariantId !== null
                ? "bg-[#0F6B4E] text-white"
                : "bg-[#3B261D] text-[#F7F3EE] hover:bg-[#0F6B4E] dark:bg-[#0F6B4E] dark:hover:bg-[#137A58]"
            }`}
          >
            {justAddedVariantId !== null ? (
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
        </div>
      </div>
    </motion.article>
  );
}
