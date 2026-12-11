"use client";

import React, { useMemo, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import {
  Bell,
  CalendarClock,
  CheckCircle2,
  ChevronRight,
  Heart,
  Minus,
  Plus,
  RefreshCw,
  Ruler,
  ShieldCheck,
  ShoppingBag,
  Sparkles,
  Star,
  Store,
  TrendingDown,
  Truck,
  X,
  Zap,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { FitConfidenceBadge } from "@/components/ai/FitConfidenceBadge";
import { CompleteTheVibeBundler } from "@/components/ai/CompleteTheVibeBundler";
import { AiReviewDigest } from "@/components/ai/AiReviewDigest";
import { PinServiceabilityWidget } from "@/components/storefront/PinServiceabilityWidget";
import { generateReviewDigest } from "@/lib/ai-engine";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { cn, computeDiscountPercent, formatInr, getStockMeta } from "@/lib/utils";

const SELLERS = [
  {
    id: "seller-hub",
    name: "Slicko Retail Bengaluru Hub",
    rating: 4.9,
    eta: "60-Min Express (~20 mins)",
    priceDelta: 0,
    tag: "Lowest & Fastest",
  },
  {
    id: "seller-guild",
    name: "Silk & Heritage Weavers Guild BLR",
    rating: 4.8,
    eta: "Same-Day Evening Slot",
    priceDelta: 90,
    tag: "Verified Artisan",
  },
  {
    id: "seller-luxe",
    name: "Prestige Vault Indiranagar",
    rating: 4.9,
    eta: "Tomorrow Morning",
    priceDelta: 150,
    tag: "Gift Box Included",
  },
];

export function ProductDetailView({ slug }: { slug: string }) {
  const router = useRouter();
  const {
    products,
    orders,
    addToCart,
    startBuyNow,
    setCartDrawerOpen,
    toggleWishlist,
    wishlistSlugs,
    deliveryPin,
    addProductReview,
    createSubscription,
    priceDropAlerts,
    togglePriceDropAlert,
  } = useSlicko();

  const product = useMemo(
    () => products.find((p) => p.slug === slug) ?? products[0],
    [products, slug]
  );

  const [activeImgIdx, setActiveImgIdx] = useState(0);
  const [selectedVariantId, setSelectedVariantId] = useState<number>(
    () => (product.variants.find((v) => v.isDefault) ?? product.variants[0]).id
  );
  const [qty, setQty] = useState(1);
  const [purchaseMode, setPurchaseMode] = useState<"ONE_TIME" | "SUBSCRIBE">(
    "ONE_TIME"
  );
  const [subInterval, setSubInterval] = useState<15 | 30 | 60>(30);
  const [activeTab, setActiveTab] = useState<"description" | "specs" | "reviews">(
    "reviews"
  );
  const [activeSentimentTag, setActiveSentimentTag] = useState<string | null>(
    null
  );
  const [reviewRating, setReviewRating] = useState(5);
  const [reviewTitle, setReviewTitle] = useState("");
  const [reviewComment, setReviewComment] = useState("");

  // Hover Magnification Loupe State
  const [loupe, setLoupe] = useState({ active: false, x: 50, y: 50 });

  // Interactive 94% Fit Match Calculator State
  const [heightCm, setHeightCm] = useState(168);
  const [fitPreference, setFitPreference] = useState<"Tailored" | "Regular" | "Relaxed">(
    "Regular"
  );

  // Multi-Seller Buy Box Drawer State
  const [selectedSellerId, setSelectedSellerId] = useState(SELLERS[0].id);
  const [sellerDrawerOpen, setSellerDrawerOpen] = useState(false);

  const activeVariant =
    product.variants.find((v) => v.id === selectedVariantId) ??
    product.variants[0];
  const activeSeller =
    SELLERS.find((s) => s.id === selectedSellerId) ?? SELLERS[0];

  const effectivePrice = activeVariant.sellingPrice + activeSeller.priceDelta;
  const subscribePrice = Math.round(effectivePrice * 0.9);
  const wishlisted = wishlistSlugs.includes(product.slug);
  const alertActive = Boolean(priceDropAlerts[product.slug]);
  const discount = computeDiscountPercent(activeVariant.mrp, effectivePrice);
  const stockMeta = getStockMeta(activeVariant.availableQty);
  const gallery =
    product.galleryUrls.length > 0 ? product.galleryUrls : [product.imageUrl];
  const isSaree =
    product.categorySlug.includes("saree") ||
    /saree|banarasi|silk/i.test(product.title);

  // 30-Day ₹ Price Sparkline Data Points
  const sparklinePoints = useMemo(() => {
    const base = activeVariant.sellingPrice;
    const series = [
      Math.round(base * 1.18),
      Math.round(base * 1.15),
      Math.round(base * 1.12),
      Math.round(base * 1.16),
      Math.round(base * 1.09),
      Math.round(base * 1.06),
      Math.round(base * 1.03),
      base,
    ];
    const min = Math.min(...series);
    const max = Math.max(...series);
    const range = Math.max(1, max - min);
    const coords = series.map((val, idx) => {
      const x = (idx / (series.length - 1)) * 240;
      const y = 46 - ((val - min) / range) * 34;
      return `${x.toFixed(1)},${y.toFixed(1)}`;
    });
    return { series, min, max, polyline: coords.join(" ") };
  }, [activeVariant.sellingPrice]);

  const computedFitScore = useMemo(() => {
    const base = fitPreference === "Regular" ? 94 : fitPreference === "Tailored" ? 92 : 95;
    const adjust = heightCm >= 160 && heightCm <= 178 ? 0 : -2;
    return base + adjust;
  }, [heightCm, fitPreference]);

  const reviewDigest = useMemo(() => generateReviewDigest(product), [product]);
  const filteredReviews = useMemo(() => {
    if (!activeSentimentTag) return product.reviews;
    const tagDef = reviewDigest.sentimentTags.find(
      (t) => t.tag === activeSentimentTag
    );
    if (!tagDef) return product.reviews;
    const matched = product.reviews.filter((r) => {
      const text = `${r.title} ${r.comment}`.toLowerCase();
      return tagDef.keywords.some((kw) => text.includes(kw));
    });
    return matched.length > 0 ? matched : product.reviews;
  }, [activeSentimentTag, product.reviews, reviewDigest.sentimentTags]);

  const handleReviewSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!reviewComment.trim()) return;
    addProductReview(product.slug, {
      rating: reviewRating,
      title: reviewTitle.trim() || "Verified Slicko Purchase",
      comment: reviewComment.trim(),
    });
    setReviewTitle("");
    setReviewComment("");
  };

  const handleAddToCart = () => {
    if (purchaseMode === "SUBSCRIBE") {
      createSubscription(product, activeVariant.id, subInterval);
    } else {
      addToCart(product, activeVariant.id, qty);
      setCartDrawerOpen(true);
    }
  };

  const handleBuyNow = () => {
    startBuyNow(product, activeVariant.id, qty);
    router.push("/checkout?mode=buynow");
  };

  return (
    <div className="mx-auto max-w-7xl space-y-10 px-4 py-8 sm:px-6 lg:px-8">
      {/* Breadcrumb */}
      <nav className="flex items-center gap-1.5 text-xs font-semibold text-[#6E5258] dark:text-[#C8B5BC]">
        <Link href="/" className="hover:text-[#6E1A2B] dark:hover:text-[#E2B84B]">
          Home
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <Link
          href={`/shop?category=${product.categorySlug}`}
          className="hover:text-[#6E1A2B] dark:hover:text-[#E2B84B]"
        >
          {product.categoryName}
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <span className="truncate text-[#3A1D24] dark:text-[#F8EFEA]">
          {product.title}
        </span>
      </nav>

      {/* Two-Column Sticky Desktop Layout */}
      <div className="grid gap-10 lg:grid-cols-12">
        {/* LEFT COLUMN (Sticky): Vertical Thumbnail Rail + Hover-Magnification Loupe + 30-Day ₹ Sparkline */}
        <div className="space-y-4 lg:col-span-6 lg:sticky lg:top-36 lg:self-start">
          <div className="flex flex-col-reverse gap-3 sm:flex-row">
            {/* Vertical Thumbnail Rail on Desktop */}
            <div className="flex gap-2.5 overflow-x-auto sm:w-20 sm:flex-col sm:overflow-visible">
              {gallery.map((url, idx) => (
                <button
                  key={`${url}-${idx}`}
                  type="button"
                  onClick={() => setActiveImgIdx(idx)}
                  className={cn(
                    "h-18 w-18 shrink-0 overflow-hidden rounded-2xl border-2 transition sm:h-20 sm:w-20",
                    idx === activeImgIdx
                      ? "border-[#6E1A2B] shadow-md dark:border-[#E2B84B]"
                      : "border-transparent opacity-70 hover:opacity-100"
                  )}
                >
                  <img
                    src={url}
                    alt={`${product.title} angle ${idx + 1}`}
                    className="h-full w-full object-cover"
                  />
                </button>
              ))}
            </div>

            {/* Main Image with Interactive Hover-Magnification Loupe */}
            <div
              onMouseEnter={() => setLoupe((l) => ({ ...l, active: true }))}
              onMouseLeave={() => setLoupe((l) => ({ ...l, active: false }))}
              onMouseMove={(e) => {
                const rect = e.currentTarget.getBoundingClientRect();
                const x = ((e.clientX - rect.left) / rect.width) * 100;
                const y = ((e.clientY - rect.top) / rect.height) * 100;
                setLoupe({ active: true, x, y });
              }}
              className="relative flex-1 aspect-[4/5] cursor-zoom-in overflow-hidden rounded-3xl border border-[rgba(197,155,39,0.35)] bg-white shadow-lg dark:bg-[#241219]"
            >
              <img
                src={gallery[activeImgIdx] ?? product.imageUrl}
                alt={product.title}
                style={
                  loupe.active
                    ? {
                        transformOrigin: `${loupe.x}% ${loupe.y}%`,
                        transform: "scale(1.85)",
                      }
                    : undefined
                }
                className="h-full w-full object-cover transition-transform duration-150 ease-out"
              />
              {discount > 0 && (
                <span className="tabular-nums absolute left-4 top-4 rounded-full bg-[#6E1A2B] px-3 py-1 text-xs font-extrabold text-white shadow-sm dark:bg-[#E2B84B] dark:text-[#14090D]">
                  {discount}% OFF
                </span>
              )}
              <span className="pointer-events-none absolute bottom-3 right-3 rounded-full bg-black/55 px-2.5 py-1 text-[10px] font-bold text-white backdrop-blur">
                {loupe.active ? "2× Loupe Active" : "Hover to Magnify"}
              </span>
            </div>
          </div>

          {/* 30-Day ₹ Price Sparkline Card */}
          <div className="slicko-glass rounded-2xl p-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <TrendingDown className="h-4 w-4 text-[#0F6B4E] dark:text-[#6EE7B7]" />
                <div>
                  <p className="text-xs font-extrabold">
                    30-Day ₹ Price History Sparkline
                  </p>
                  <p className="tabular-nums text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                    Lowest in 30 days: {formatInr(sparklinePoints.min)} · Peak:{" "}
                    {formatInr(sparklinePoints.max)}
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => togglePriceDropAlert(product.slug)}
                className={cn(
                  "inline-flex min-h-[34px] items-center gap-1 rounded-full border px-3 text-[11px] font-bold transition",
                  alertActive
                    ? "border-[#0F6B4E] bg-[#0F6B4E] text-white"
                    : "border-[rgba(197,155,39,0.35)] bg-white/80 dark:bg-[#14090D]"
                )}
              >
                <Bell className="h-3 w-3" />
                {alertActive ? "Drop Alert On" : "Track Price"}
              </button>
            </div>
            <svg
              viewBox="0 0 240 56"
              className="mt-3 h-14 w-full overflow-visible"
              aria-label="30-day price trend sparkline"
            >
              <polyline
                fill="none"
                stroke="#C59B27"
                strokeWidth="2.5"
                strokeLinecap="round"
                strokeLinejoin="round"
                points={sparklinePoints.polyline}
              />
              <circle cx="240" cy="46" r="4" fill="#0F6B4E" />
            </svg>
          </div>

          <PinServiceabilityWidget />
        </div>

        {/* RIGHT COLUMN: Swatches, 0.8m Saree Tag, 94% Fit Match, Multi-Seller Buy Box, Add to Cart + Buy Now */}
        <div className="space-y-5 lg:col-span-6">
          <div>
            <div className="flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-1 text-xs font-extrabold uppercase tracking-wider text-[#6E1A2B] dark:text-[#E2B84B]">
                <ShieldCheck className="h-3.5 w-3.5 text-[#C59B27]" />
                {product.brandName} · Slicko Assured
              </span>
              <span className="tabular-nums inline-flex items-center gap-1 rounded-full bg-amber-50 px-2.5 py-0.5 text-xs font-bold text-amber-800 dark:bg-amber-950/40 dark:text-amber-300">
                <Star className="h-3.5 w-3.5 fill-amber-400 text-amber-400" />
                {product.ratingAvg.toFixed(1)} ({product.reviewCount})
              </span>
              <Badge variant={stockMeta.tone}>{stockMeta.label}</Badge>
              {isSaree && (
                <span className="rounded-full border border-[#C59B27]/50 bg-[#FCF6E3] px-2.5 py-0.5 text-[11px] font-extrabold text-[#6E1A2B] dark:bg-[#2B2111] dark:text-[#E2B84B]">
                  Includes 0.8m Unstitched Blouse Piece
                </span>
              )}
            </div>

            <h1 className="mt-2 font-display text-3xl font-extrabold tracking-tight sm:text-4xl">
              {product.title}
            </h1>
            <p className="mt-1.5 text-sm text-[#6E5258] dark:text-[#C8B5BC]">
              {product.subtitle}
            </p>
          </div>

          {/* Pricing + Multi-Seller Buy Box Trigger */}
          <div className="slicko-glass rounded-2xl p-5">
            <div className="flex flex-wrap items-baseline gap-3">
              <span className="tabular-nums font-display text-3xl font-extrabold">
                {formatInr(
                  purchaseMode === "SUBSCRIBE" ? subscribePrice : effectivePrice
                )}
              </span>
              <span className="tabular-nums text-base text-[#8A837C] line-through">
                {formatInr(activeVariant.mrp)}
              </span>
              {discount > 0 && (
                <Badge variant="emerald" className="tabular-nums">
                  {discount}% OFF · Save {formatInr(activeVariant.mrp - effectivePrice)}
                </Badge>
              )}
            </div>
            <p className="mt-1.5 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
              Inclusive of all GST · No-Cost EMI from{" "}
              <span className="tabular-nums font-bold text-[#6E1A2B] dark:text-[#E2B84B]">
                {formatInr(Math.round(effectivePrice / 6))}/mo
              </span>{" "}
              · Counts toward ₹500 → ₹100 Smart Wallet Cashback
            </p>

            {/* Multi-Seller Buy Box Summary Row */}
            <div className="mt-4 flex flex-wrap items-center justify-between gap-2 rounded-xl border border-[rgba(197,155,39,0.28)] bg-white/80 px-3.5 py-2.5 text-xs dark:bg-[#14090D]">
              <div className="flex items-center gap-2">
                <Store className="h-4 w-4 text-[#6E1A2B] dark:text-[#E2B84B]" />
                <div>
                  <p className="font-bold">
                    Sold by <span className="text-[#6E1A2B] dark:text-[#E2B84B]">{activeSeller.name}</span>
                  </p>
                  <p className="text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                    ★ {activeSeller.rating} · {activeSeller.eta}
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setSellerDrawerOpen(true)}
                className="min-h-[34px] rounded-full border border-[#6E1A2B]/35 px-3 text-[11px] font-extrabold text-[#6E1A2B] hover:bg-[#F9EBEE] dark:border-[#E2B84B]/40 dark:text-[#E2B84B]"
              >
                Compare {SELLERS.length} Sellers
              </button>
            </div>
          </div>

          {/* Colour Swatches & Size Selector */}
          <div className="space-y-3">
            <div className="flex items-center justify-between text-xs font-bold">
              <span className="uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
                Colour Swatches &amp; Size
              </span>
              <span className="tabular-nums text-[#6E1A2B] dark:text-[#E2B84B]">
                SKU: {activeVariant.sku}
              </span>
            </div>
            <div className="flex flex-wrap gap-2.5">
              {product.variants.map((variant, idx) => {
                const selected = variant.id === activeVariant.id;
                const out = variant.availableQty <= 0;
                return (
                  <button
                    key={variant.id}
                    type="button"
                    onClick={() => {
                      setSelectedVariantId(variant.id);
                      setActiveImgIdx(idx % gallery.length);
                      setQty(1);
                    }}
                    className={cn(
                      "flex min-h-[44px] items-center gap-2 rounded-xl border px-3.5 py-2 text-xs font-bold transition",
                      selected
                        ? "border-[#6E1A2B] bg-[#F9EBEE] text-[#6E1A2B] dark:border-[#E2B84B] dark:bg-[#2E1720] dark:text-[#E2B84B]"
                        : "border-[rgba(197,155,39,0.28)] bg-white/85 hover:border-[#6E1A2B] dark:bg-[#241219]",
                      out && "opacity-50"
                    )}
                  >
                    <span
                      className="h-4 w-4 rounded-full border border-black/20"
                      style={{ backgroundColor: variant.colorHex }}
                    />
                    <span>
                      {variant.size} · {variant.colorName}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Interactive 94% Fit Match Calculator + AI Fit Confidence */}
          <div className="slicko-glass rounded-2xl p-4 space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <Ruler className="h-4 w-4 text-[#6E1A2B] dark:text-[#E2B84B]" />
                <p className="text-xs font-extrabold">
                  Interactive Fit Match Calculator
                </p>
              </div>
              <span className="tabular-nums inline-flex items-center gap-1 rounded-full bg-[#0F6B4E]/15 px-3 py-1 text-xs font-extrabold text-[#0F6B4E] dark:text-[#6EE7B7]">
                <Sparkles className="h-3 w-3" />
                {computedFitScore}% Fit Match · Size {activeVariant.size}
              </span>
            </div>

            <div className="grid gap-3 sm:grid-cols-2">
              <div>
                <div className="mb-1 flex justify-between text-[11px] font-semibold">
                  <span>Height</span>
                  <span className="tabular-nums font-bold">{heightCm} cm</span>
                </div>
                <input
                  type="range"
                  min={148}
                  max={192}
                  value={heightCm}
                  onChange={(e) => setHeightCm(Number(e.target.value))}
                  className="w-full accent-[#6E1A2B] dark:accent-[#E2B84B]"
                />
              </div>
              <div className="flex items-center gap-1.5">
                {(["Tailored", "Regular", "Relaxed"] as const).map((pref) => (
                  <button
                    key={pref}
                    type="button"
                    onClick={() => setFitPreference(pref)}
                    className={cn(
                      "min-h-[36px] flex-1 rounded-xl border text-[11px] font-bold transition",
                      fitPreference === pref
                        ? "border-[#6E1A2B] bg-[#6E1A2B] text-white dark:border-[#E2B84B] dark:bg-[#E2B84B] dark:text-[#14090D]"
                        : "border-[rgba(197,155,39,0.28)] bg-white/80 dark:bg-[#14090D]"
                    )}
                  >
                    {pref}
                  </button>
                ))}
              </div>
            </div>

            <FitConfidenceBadge
              product={product}
              orders={orders}
              selectedSize={activeVariant.size}
              onSelectRecommendedSize={(recSize) => {
                const match = product.variants.find((v) => v.size === recSize);
                if (match) setSelectedVariantId(match.id);
              }}
            />
          </div>

          {/* Subscribe & Save 10% (Preserved) */}
          <div className="slicko-glass rounded-2xl p-4">
            <div className="grid gap-2.5 sm:grid-cols-2">
              <button
                type="button"
                onClick={() => setPurchaseMode("ONE_TIME")}
                className={cn(
                  "rounded-xl border p-3 text-left transition",
                  purchaseMode === "ONE_TIME"
                    ? "border-[#6E1A2B] bg-[#F9EBEE]/70 dark:border-[#E2B84B] dark:bg-[#2E1720]"
                    : "border-[rgba(197,155,39,0.28)]"
                )}
              >
                <p className="text-xs font-extrabold">One-Time Purchase</p>
                <p className="tabular-nums mt-0.5 text-sm font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
                  {formatInr(effectivePrice)}
                </p>
              </button>
              <button
                type="button"
                onClick={() => setPurchaseMode("SUBSCRIBE")}
                className={cn(
                  "rounded-xl border p-3 text-left transition",
                  purchaseMode === "SUBSCRIBE"
                    ? "border-[#6E1A2B] bg-[#F9EBEE]/70 dark:border-[#E2B84B] dark:bg-[#2E1720]"
                    : "border-[rgba(197,155,39,0.28)]"
                )}
              >
                <div className="flex items-center justify-between">
                  <p className="flex items-center gap-1 text-xs font-extrabold">
                    <CalendarClock className="h-3.5 w-3.5 text-[#0F6B4E]" />
                    Subscribe &amp; Save 10%
                  </p>
                  <Badge variant="emerald">-10%</Badge>
                </div>
                <p className="tabular-nums mt-0.5 text-sm font-extrabold text-[#0F6B4E] dark:text-[#6EE7B7]">
                  {formatInr(subscribePrice)} / cycle
                </p>
              </button>
            </div>
            {purchaseMode === "SUBSCRIBE" && (
              <div className="mt-3 flex flex-wrap items-center justify-between gap-2 border-t border-[rgba(197,155,39,0.2)] pt-3">
                <span className="text-[11px] font-bold">Auto-deliver every:</span>
                <div className="flex gap-1.5">
                  {([15, 30, 60] as const).map((days) => (
                    <button
                      key={days}
                      type="button"
                      onClick={() => setSubInterval(days)}
                      className={cn(
                        "tabular-nums rounded-lg border px-2.5 py-1 text-xs font-bold",
                        subInterval === days
                          ? "border-[#6E1A2B] bg-[#6E1A2B] text-white"
                          : "border-[rgba(197,155,39,0.3)]"
                      )}
                    >
                      {days} Days
                    </button>
                  ))}
                </div>
              </div>
            )}
          </div>

          {/* Quantity + Side-by-Side Independent Add to Cart & Buy Now CTAs */}
          <div className="flex flex-wrap items-center gap-3 pt-1">
            <div className="inline-flex h-12 items-center rounded-xl border border-[rgba(197,155,39,0.35)] bg-white dark:bg-[#241219]">
              <button
                type="button"
                aria-label="Decrease quantity"
                onClick={() => setQty((q) => Math.max(1, q - 1))}
                className="flex h-full w-11 items-center justify-center hover:text-[#6E1A2B]"
              >
                <Minus className="h-4 w-4" />
              </button>
              <span className="tabular-nums w-9 text-center text-sm font-bold">
                {qty}
              </span>
              <button
                type="button"
                aria-label="Increase quantity"
                onClick={() =>
                  setQty((q) =>
                    Math.min(Math.max(1, activeVariant.availableQty), q + 1)
                  )
                }
                className="flex h-full w-11 items-center justify-center hover:text-[#6E1A2B]"
              >
                <Plus className="h-4 w-4" />
              </button>
            </div>

            <Button
              size="lg"
              variant="outline"
              disabled={activeVariant.availableQty <= 0}
              onClick={handleAddToCart}
              className="slicko-press min-h-[48px] flex-1 border-[#6E1A2B] text-[#6E1A2B] hover:bg-[#F9EBEE] dark:border-[#E2B84B] dark:text-[#E2B84B]"
            >
              <ShoppingBag className="h-4 w-4" />
              <span>
                {purchaseMode === "SUBSCRIBE" ? "Start Plan" : "Add to Cart"}
              </span>
            </Button>

            <Button
              size="lg"
              disabled={activeVariant.availableQty <= 0}
              onClick={handleBuyNow}
              className="slicko-press min-h-[48px] flex-1 bg-[#6E1A2B] text-white shadow-md hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
            >
              <Zap className="h-4 w-4" />
              <span>Buy Now</span>
            </Button>

            <Button
              size="lg"
              variant="outline"
              onClick={() => toggleWishlist(product)}
              aria-label="Toggle wishlist"
              className="min-h-[48px] w-12 p-0"
            >
              <Heart
                className={cn(
                  "h-5 w-5",
                  wishlisted && "fill-rose-500 text-rose-500"
                )}
              />
            </Button>
          </div>

          {/* Trust Badges */}
          <div className="slicko-glass grid gap-3 rounded-2xl p-4 sm:grid-cols-3">
            <div className="flex items-center gap-2 text-xs font-semibold">
              <Truck className="h-4 w-4 shrink-0 text-[#0F6B4E]" />
              <span>60-Min to Bengaluru {deliveryPin}</span>
            </div>
            <div className="flex items-center gap-2 text-xs font-semibold">
              <ShieldCheck className="h-4 w-4 shrink-0 text-[#C59B27]" />
              <span>Open-Box 4-Digit OTP</span>
            </div>
            <div className="flex items-center gap-2 text-xs font-semibold">
              <RefreshCw className="h-4 w-4 shrink-0 text-[#6E1A2B] dark:text-[#E2B84B]" />
              <span>30-Sec Size Exchange</span>
            </div>
          </div>
        </div>
      </div>

      {/* Complete the Vibe Dynamic Bundler */}
      <CompleteTheVibeBundler product={product} />

      {/* Description / Specs / AI Review Digest & Reviews */}
      <section className="slicko-glass rounded-3xl p-6 shadow-sm sm:p-8">
        <div className="flex flex-wrap gap-2 border-b border-[rgba(197,155,39,0.25)] pb-4">
          {(
            [
              ["reviews", `AI Review Digest & Reviews (${product.reviews.length})`],
              ["description", "Description"],
              ["specs", "Specifications"],
            ] as const
          ).map(([key, label]) => (
            <button
              key={key}
              type="button"
              onClick={() => setActiveTab(key)}
              className={cn(
                "min-h-[40px] rounded-xl px-4 py-2 text-sm font-bold transition",
                activeTab === key
                  ? "bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
                  : "text-[#6E5258] hover:bg-[#F9EBEE] dark:text-[#C8B5BC] dark:hover:bg-[#2E1720]"
              )}
            >
              {label}
            </button>
          ))}
        </div>

        <div className="pt-6">
          {activeTab === "description" && (
            <div className="max-w-3xl space-y-3 text-sm leading-relaxed text-[#6E5258] dark:text-[#C8B5BC]">
              <p>{product.description}</p>
              <p>
                Dispatched directly from Slicko&apos;s Bengaluru climate-controlled dark store with tamper-evident packaging, GST invoice, and Open-Box OTP handover protection.
              </p>
            </div>
          )}

          {activeTab === "specs" && (
            <dl className="grid gap-3 sm:grid-cols-2">
              {Object.entries(product.specs).map(([k, v]) => (
                <div
                  key={k}
                  className="flex items-center justify-between rounded-xl border border-[rgba(197,155,39,0.25)] px-4 py-3 text-sm"
                >
                  <dt className="font-semibold text-[#6E5258] dark:text-[#C8B5BC]">{k}</dt>
                  <dd className="font-bold">{v}</dd>
                </div>
              ))}
            </dl>
          )}

          {activeTab === "reviews" && (
            <div className="space-y-6">
              <AiReviewDigest
                product={product}
                activeSentimentTag={activeSentimentTag}
                onSelectTag={setActiveSentimentTag}
              />

              <div className="grid gap-8 lg:grid-cols-12">
                <div className="space-y-4 lg:col-span-7">
                  {filteredReviews.map((r) => (
                    <div
                      key={r.id}
                      className="rounded-2xl border border-[rgba(197,155,39,0.25)] bg-white/80 p-4 dark:bg-[#241219]"
                    >
                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-bold">{r.authorName}</span>
                          {r.isVerifiedPurchase && (
                            <span className="inline-flex items-center gap-1 text-[11px] font-semibold text-[#0F6B4E] dark:text-[#6EE7B7]">
                              <CheckCircle2 className="h-3.5 w-3.5" /> Verified
                            </span>
                          )}
                        </div>
                        <span className="text-xs text-[#8A837C]">{r.createdAt}</span>
                      </div>
                      <div className="mt-1 flex items-center gap-1">
                        {Array.from({ length: r.rating }).map((_, idx) => (
                          <Star
                            key={idx}
                            className="h-3.5 w-3.5 fill-amber-400 text-amber-400"
                          />
                        ))}
                      </div>
                      <p className="mt-2 text-sm font-bold">{r.title}</p>
                      <p className="mt-1 text-xs leading-relaxed text-[#6E5258] dark:text-[#C8B5BC]">
                        {r.comment}
                      </p>
                    </div>
                  ))}
                </div>

                <form
                  onSubmit={handleReviewSubmit}
                  className="space-y-3 rounded-2xl border border-[rgba(197,155,39,0.28)] bg-white/85 p-5 dark:bg-[#241219] lg:col-span-5"
                >
                  <h3 className="font-display text-base font-bold">Write a Review</h3>
                  <div className="flex items-center gap-1.5">
                    {[1, 2, 3, 4, 5].map((n) => (
                      <button
                        key={n}
                        type="button"
                        onClick={() => setReviewRating(n)}
                        aria-label={`Rate ${n} stars`}
                      >
                        <Star
                          className={cn(
                            "h-5 w-5",
                            n <= reviewRating
                              ? "fill-amber-400 text-amber-400"
                              : "text-[#8A837C]"
                          )}
                        />
                      </button>
                    ))}
                  </div>
                  <Input
                    value={reviewTitle}
                    onChange={(e) => setReviewTitle(e.target.value)}
                    placeholder="Headline (e.g. Gorgeous silk drape & 20-min delivery)"
                  />
                  <textarea
                    value={reviewComment}
                    onChange={(e) => setReviewComment(e.target.value)}
                    rows={3}
                    placeholder="Share your experience..."
                    className="w-full rounded-xl border border-[rgba(197,155,39,0.3)] bg-[#FDF8F5] p-3 text-sm focus:border-[#6E1A2B] focus:outline-none dark:bg-[#14090D]"
                  />
                  <Button
                    type="submit"
                    className="min-h-[44px] w-full bg-[#6E1A2B] text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
                  >
                    Post Review
                  </Button>
                </form>
              </div>
            </div>
          )}
        </div>
      </section>

      {/* Multi-Seller Buy Box Slide-Over Drawer */}
      {sellerDrawerOpen && (
        <div
          className="fixed inset-0 z-[80] flex justify-end bg-[#14090D]/60 backdrop-blur-sm"
          onClick={() => setSellerDrawerOpen(false)}
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="slicko-glass-strong flex h-full w-full max-w-md flex-col p-6 shadow-2xl"
          >
            <div className="flex items-center justify-between border-b border-[rgba(197,155,39,0.28)] pb-4">
              <div>
                <h2 className="font-display text-lg font-extrabold">
                  Multi-Seller Buy Box
                </h2>
                <p className="text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                  Choose your preferred verified Bengaluru seller
                </p>
              </div>
              <button
                type="button"
                onClick={() => setSellerDrawerOpen(false)}
                className="flex h-10 w-10 items-center justify-center rounded-full border border-[rgba(197,155,39,0.3)]"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <div className="mt-4 space-y-3">
              {SELLERS.map((seller) => {
                const selected = seller.id === selectedSellerId;
                return (
                  <button
                    key={seller.id}
                    type="button"
                    onClick={() => {
                      setSelectedSellerId(seller.id);
                      setSellerDrawerOpen(false);
                    }}
                    className={cn(
                      "w-full rounded-2xl border p-4 text-left transition",
                      selected
                        ? "border-[#6E1A2B] bg-[#F9EBEE] dark:border-[#E2B84B] dark:bg-[#2E1720]"
                        : "border-[rgba(197,155,39,0.28)] bg-white/85 dark:bg-[#241219]"
                    )}
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-display text-sm font-extrabold">
                        {seller.name}
                      </span>
                      <span className="rounded-full bg-[#FCF6E3] px-2 py-0.5 text-[10px] font-extrabold text-[#6E1A2B] dark:bg-[#2B2111] dark:text-[#E2B84B]">
                        {seller.tag}
                      </span>
                    </div>
                    <p className="mt-1 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                      ★ {seller.rating} · {seller.eta}
                    </p>
                    <p className="tabular-nums mt-2 font-display text-base font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
                      {formatInr(activeVariant.sellingPrice + seller.priceDelta)}
                    </p>
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
