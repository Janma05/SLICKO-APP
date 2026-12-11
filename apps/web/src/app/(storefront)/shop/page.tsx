"use client";

import { Suspense, useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { useSearchParams } from "next/navigation";
import {
  ArrowRight,
  Crown,
  Flame,
  Scale,
  SlidersHorizontal,
  Sparkles,
  Star,
  X,
  Zap,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { ProductCard } from "@/components/storefront/ProductCard";
import { SemanticVisualSearchBar } from "@/components/ai/SemanticVisualSearchBar";
import { CatalogGridSkeleton } from "@/components/ui/SlickoSkeletons";
import { rankProductsBySemanticIntent } from "@/lib/ai-engine";
import {
  getFacetSchemaForCategory,
  productMatchesCategory,
} from "@/lib/catalog-19";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { cn, computeDiscountPercent, formatInr } from "@/lib/utils";

function ShopContent() {
  const searchParams = useSearchParams();
  const {
    products,
    categories,
    brands,
    pushToast,
    express60Min,
    compareSlugs,
    toggleCompare,
    clearCompare,
  } = useSlicko();

  const [query, setQuery] = useState(searchParams.get("q") || "");
  const [selectedCategories, setSelectedCategories] = useState<string[]>(() => {
    const c = searchParams.get("category") || searchParams.get("collection");
    return c ? [c] : [];
  });
  const [selectedBrands, setSelectedBrands] = useState<string[]>(() => {
    const b = searchParams.get("brand");
    return b ? [b] : [];
  });
  const [brandSearch, setBrandSearch] = useState("");
  const [maxPrice, setMaxPrice] = useState<number>(75000);
  const [selectedSizes, setSelectedSizes] = useState<string[]>([]);
  const [selectedAttrs, setSelectedAttrs] = useState<Record<string, string[]>>({});
  const [dealsOnly, setDealsOnly] = useState(searchParams.get("deals") === "true");
  const [expressOnly, setExpressOnly] = useState(
    searchParams.get("express_60min") === "true" || express60Min
  );
  const [luxeOnly, setLuxeOnly] = useState(searchParams.get("luxe") === "true");
  const [minRating, setMinRating] = useState<number>(0);
  const [sortBy, setSortBy] = useState("featured");
  const [mobileFiltersOpen, setMobileFiltersOpen] = useState(false);

  useEffect(() => {
    setExpressOnly(express60Min);
  }, [express60Min]);

  useEffect(() => {
    const q = searchParams.get("q");
    const c = searchParams.get("category") || searchParams.get("collection");
    const b = searchParams.get("brand");
    const d = searchParams.get("deals");
    const l = searchParams.get("luxe");
    const e = searchParams.get("express_60min");
    if (q !== null) setQuery(q);
    if (c) {
      setSelectedCategories([c]);
      setSelectedAttrs({});
      setSelectedSizes([]);
    }
    if (b) setSelectedBrands([b]);
    setDealsOnly(d === "true");
    if (l !== null) setLuxeOnly(l === "true");
    if (e !== null) setExpressOnly(e === "true");
  }, [searchParams]);

  const coreDepartments = useMemo(
    () => categories.filter((c) => c.departmentType !== "COLLECTION"),
    [categories]
  );
  const curatedCollections = useMemo(
    () => categories.filter((c) => c.departmentType === "COLLECTION"),
    [categories]
  );

  const activeCategorySlug = selectedCategories[0];
  const activeCategory = useMemo(
    () => categories.find((c) => c.slug === activeCategorySlug),
    [categories, activeCategorySlug]
  );
  const activeFacetSchema = useMemo(
    () => activeCategory?.facetSchema ?? getFacetSchemaForCategory(activeCategorySlug),
    [activeCategory, activeCategorySlug]
  );

  const toggleItem = (
    list: string[],
    value: string,
    setter: (v: string[]) => void
  ) => {
    setter(list.includes(value) ? list.filter((x) => x !== value) : [...list, value]);
  };

  const toggleAttrValue = (key: string, value: string) => {
    setSelectedAttrs((prev) => {
      const existing = prev[key] ?? [];
      const next = existing.includes(value)
        ? existing.filter((v) => v !== value)
        : [...existing, value];
      if (next.length === 0) {
        const clone = { ...prev };
        delete clone[key];
        return clone;
      }
      return { ...prev, [key]: next };
    });
  };

  const filteredBrands = useMemo(() => {
    const q = brandSearch.trim().toLowerCase();
    if (!q) return brands;
    return brands.filter((b) => b.name.toLowerCase().includes(q));
  }, [brands, brandSearch]);

  const filteredProducts = useMemo(() => {
    const q = query.trim();
    const semanticPool = q
      ? rankProductsBySemanticIntent(products, q).matches.map((m) => m.product)
      : products;

    const list = semanticPool.filter((p) => {
      const def = p.variants[0];
      if (
        selectedCategories.length > 0 &&
        !selectedCategories.some((catSlug) => productMatchesCategory(p, catSlug))
      ) {
        return false;
      }
      if (selectedBrands.length > 0 && !selectedBrands.includes(p.brandSlug)) {
        return false;
      }
      if (maxPrice < 65000 && def.sellingPrice > maxPrice) {
        return false;
      }
      if (selectedSizes.length > 0) {
        const hasSize = p.variants.some((v) => selectedSizes.includes(v.size));
        if (!hasSize) return false;
      }
      if (dealsOnly) {
        const disc = computeDiscountPercent(def.mrp, def.sellingPrice);
        if (disc < 30 && !p.tags.includes("Flash Deal")) return false;
      }
      if (expressOnly && p.isExpress60Min === false) {
        return false;
      }
      if (luxeOnly && !p.isLuxe && p.categorySlug !== "luxe") {
        return false;
      }
      if (minRating > 0 && p.ratingAvg < minRating) {
        return false;
      }

      for (const [attrKey, selectedValues] of Object.entries(selectedAttrs)) {
        if (selectedValues.length === 0) continue;
        const rawVal = p.attributes?.[attrKey];
        if (rawVal === undefined || rawVal === null) return false;
        const normalized = String(rawVal).toLowerCase();
        const matchesAny = selectedValues.some((v) =>
          normalized.includes(v.toLowerCase())
        );
        if (!matchesAny) return false;
      }

      return true;
    });

    if (q && sortBy === "featured") {
      return list;
    }

    return [...list].sort((a, b) => {
      const pa = a.variants[0].sellingPrice;
      const pb = b.variants[0].sellingPrice;
      if (sortBy === "price-asc") return pa - pb;
      if (sortBy === "price-desc") return pb - pa;
      if (sortBy === "rating") return b.ratingAvg - a.ratingAvg;
      if (sortBy === "discount") {
        return (
          computeDiscountPercent(b.variants[0].mrp, pb) -
          computeDiscountPercent(a.variants[0].mrp, pa)
        );
      }
      return Number(b.isFeatured) - Number(a.isFeatured);
    });
  }, [
    products,
    query,
    selectedCategories,
    selectedBrands,
    maxPrice,
    selectedSizes,
    selectedAttrs,
    dealsOnly,
    expressOnly,
    luxeOnly,
    minRating,
    sortBy,
  ]);

  const clearAll = () => {
    setQuery("");
    setSelectedCategories([]);
    setSelectedBrands([]);
    setSelectedSizes([]);
    setSelectedAttrs({});
    setMaxPrice(75000);
    setDealsOnly(false);
    setExpressOnly(false);
    setLuxeOnly(false);
    setMinRating(0);
  };

  const activeAttrEntries = Object.entries(selectedAttrs).flatMap(([k, vals]) =>
    vals.map((v) => ({ key: k, value: v }))
  );

  const comparedProducts = useMemo(
    () => products.filter((p) => compareSlugs.includes(p.slug)),
    [products, compareSlugs]
  );

  const filterPanelContent = (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2 font-display text-sm font-extrabold uppercase tracking-wider">
          <SlidersHorizontal className="h-4 w-4 text-[#6E1A2B] dark:text-[#E2B84B]" />
          Dynamic Filters
        </div>
        <button
          type="button"
          onClick={clearAll}
          className="text-xs font-bold text-[#6E1A2B] hover:underline dark:text-[#E2B84B]"
        >
          Reset All
        </button>
      </div>

      {/* 11 Core Departments */}
      <div className="space-y-2">
        <p className="text-[11px] font-extrabold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
          11 Core Departments
        </p>
        <div className="max-h-52 space-y-1 overflow-y-auto pr-1">
          {coreDepartments.map((cat) => (
            <label
              key={cat.slug}
              className="flex min-h-[36px] cursor-pointer items-center justify-between rounded-lg px-2 py-1 text-xs hover:bg-[#F9EBEE] dark:hover:bg-[#2E1720]"
            >
              <span className="flex items-center gap-2">
                <input
                  type="checkbox"
                  checked={selectedCategories.includes(cat.slug)}
                  onChange={() => {
                    toggleItem(selectedCategories, cat.slug, setSelectedCategories);
                    setSelectedAttrs({});
                    setSelectedSizes([]);
                  }}
                  className="h-4 w-4 rounded accent-[#6E1A2B]"
                />
                <span className="font-semibold">{cat.name}</span>
              </span>
              <span className="tabular-nums text-[11px] text-[#8A837C]">
                {cat.productCount}
              </span>
            </label>
          ))}
        </div>
      </div>

      {/* Dynamic Size System */}
      <div className="space-y-2.5 border-t border-[rgba(197,155,39,0.22)] pt-4">
        <div className="flex items-center justify-between">
          <p className="text-[11px] font-extrabold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
            {activeFacetSchema.sizeLabel}
          </p>
          {activeCategory && (
            <span className="text-[10px] font-bold text-[#6E1A2B] dark:text-[#E2B84B]">
              {activeCategory.name}
            </span>
          )}
        </div>
        <div className="flex flex-wrap gap-1.5">
          {activeFacetSchema.sizeSystem.map((sz) => {
            const active = selectedSizes.includes(sz);
            return (
              <button
                key={sz}
                type="button"
                onClick={() => toggleItem(selectedSizes, sz, setSelectedSizes)}
                className={cn(
                  "tabular-nums min-h-[34px] rounded-xl border px-2.5 py-1 text-[11px] font-bold transition",
                  active
                    ? "border-[#6E1A2B] bg-[#6E1A2B] text-white dark:border-[#E2B84B] dark:bg-[#E2B84B] dark:text-[#14090D]"
                    : "border-[rgba(197,155,39,0.28)] bg-white/75 hover:border-[#6E1A2B] dark:bg-[#14090D]"
                )}
              >
                {sz}
              </button>
            );
          })}
        </div>
      </div>

      {/* Dynamic JSONB Attribute Facets */}
      {activeFacetSchema.attributes.map((facet) => (
        <div
          key={facet.key}
          className="space-y-2 border-t border-[rgba(197,155,39,0.22)] pt-4"
        >
          <div className="flex items-center justify-between">
            <p className="text-[11px] font-extrabold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
              {facet.label}
            </p>
            <Sparkles className="h-3 w-3 text-[#C59B27]" />
          </div>
          <div className="flex flex-wrap gap-1.5">
            {facet.options.map((option) => {
              const active = (selectedAttrs[facet.key] ?? []).includes(option);
              const displayLabel =
                facet.type === "boolean"
                  ? option === "true"
                    ? "Yes"
                    : "No"
                  : option;
              return (
                <button
                  key={option}
                  type="button"
                  onClick={() => toggleAttrValue(facet.key, option)}
                  className={cn(
                    "min-h-[32px] rounded-full border px-2.5 py-1 text-[11px] font-bold transition",
                    active
                      ? "border-[#6E1A2B] bg-[#6E1A2B] text-white dark:border-[#E2B84B] dark:bg-[#E2B84B] dark:text-[#14090D]"
                      : "border-[rgba(197,155,39,0.28)] bg-white/75 text-[#3A1D24] hover:border-[#6E1A2B] dark:bg-[#14090D] dark:text-[#F8EFEA]"
                  )}
                >
                  {displayLabel}
                </button>
              );
            })}
          </div>
        </div>
      ))}

      {/* Price Range Slider */}
      <div className="space-y-2 border-t border-[rgba(197,155,39,0.22)] pt-4">
        <div className="flex items-center justify-between">
          <p className="text-[11px] font-extrabold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
            Max Price
          </p>
          <span className="tabular-nums text-xs font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
            {maxPrice >= 65000 ? "₹65,000+" : formatInr(maxPrice)}
          </span>
        </div>
        <input
          type="range"
          min={499}
          max={65000}
          step={500}
          value={Math.min(maxPrice, 65000)}
          onChange={(e) => {
            const val = Number(e.target.value);
            setMaxPrice(val >= 65000 ? 75000 : val);
          }}
          className="w-full accent-[#6E1A2B] dark:accent-[#E2B84B]"
        />
        <div className="tabular-nums flex justify-between text-[10px] text-[#8A837C]">
          <span>₹499</span>
          <span>₹15,000</span>
          <span>₹65,000+</span>
        </div>
      </div>

      {/* Brands Filter */}
      <div className="space-y-2 border-t border-[rgba(197,155,39,0.22)] pt-4">
        <p className="text-[11px] font-extrabold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
          Brands ({brands.length})
        </p>
        <Input
          value={brandSearch}
          onChange={(e) => setBrandSearch(e.target.value)}
          placeholder="Search Seiko, Nike, Feathers..."
          className="h-10 text-xs"
        />
        <div className="max-h-44 space-y-1 overflow-y-auto pr-1">
          {filteredBrands.map((brand) => (
            <label
              key={brand.slug}
              className="flex min-h-[34px] cursor-pointer items-center justify-between gap-2 rounded-lg px-2 py-1 text-xs hover:bg-[#F9EBEE] dark:hover:bg-[#2E1720]"
            >
              <span className="flex items-center gap-2 truncate">
                <input
                  type="checkbox"
                  checked={selectedBrands.includes(brand.slug)}
                  onChange={() =>
                    toggleItem(selectedBrands, brand.slug, setSelectedBrands)
                  }
                  className="h-4 w-4 rounded accent-[#6E1A2B]"
                />
                <span className="truncate font-medium">{brand.name}</span>
              </span>
              {brand.tier === "LUXE" && (
                <span className="rounded bg-[#3A1D24] px-1.5 py-0.5 text-[9px] font-extrabold text-[#F8E09B]">
                  LUXE
                </span>
              )}
            </label>
          ))}
        </div>
      </div>
    </div>
  );

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-8 pb-28 sm:px-6 lg:px-8">
      {/* Top Header */}
      <div className="flex flex-col gap-4 border-b border-[rgba(197,155,39,0.25)] pb-5 md:flex-row md:items-center md:justify-between">
        <div>
          <div className="flex flex-wrap items-center gap-2">
            <h1 className="font-display text-3xl font-extrabold tracking-tight">
              {activeCategory
                ? activeCategory.name
                : dealsOnly
                  ? "Flash Deals & Live Drops"
                  : "Shop Slicko 19-Category Catalog"}
            </h1>
            {activeCategory?.departmentType === "COLLECTION" && (
              <Badge variant="emerald">Curated Collection</Badge>
            )}
          </div>
          <p className="tabular-nums mt-1 text-sm text-[#6E5258] dark:text-[#C8B5BC]">
            Showing{" "}
            <span className="font-extrabold text-[#3A1D24] dark:text-[#F8EFEA]">
              {filteredProducts.length}
            </span>{" "}
            of {products.length} items across 19 departments &amp; curated collections
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          {/* Mobile Filter Drawer Trigger */}
          <button
            type="button"
            onClick={() => setMobileFiltersOpen(true)}
            className="slicko-glass inline-flex min-h-[44px] items-center gap-2 rounded-xl px-4 text-xs font-extrabold lg:hidden"
          >
            <SlidersHorizontal className="h-4 w-4 text-[#6E1A2B] dark:text-[#E2B84B]" />
            Filters
          </button>

          <select
            aria-label="Sort products"
            value={sortBy}
            onChange={(e) => setSortBy(e.target.value)}
            className="h-11 rounded-xl border border-[rgba(197,155,39,0.35)] bg-white px-3.5 text-sm font-semibold focus:border-[#6E1A2B] focus:outline-none dark:bg-[#241219]"
          >
            <option value="featured">Sort: AI Relevance</option>
            <option value="price-asc">Price: Low to High</option>
            <option value="price-desc">Price: High to Low</option>
            <option value="rating">Top Rated</option>
            <option value="discount">Biggest Discount</option>
          </select>
        </div>
      </div>

      {/* Curated Collections Pill Strip */}
      <div className="no-scrollbar flex items-center gap-2 overflow-x-auto pb-1">
        <button
          type="button"
          onClick={() => {
            setSelectedCategories([]);
            setSelectedAttrs({});
          }}
          className={cn(
            "min-h-[38px] shrink-0 rounded-full px-4 py-1.5 text-xs font-extrabold transition",
            selectedCategories.length === 0
              ? "bg-[#6E1A2B] text-white shadow-sm dark:bg-[#E2B84B] dark:text-[#14090D]"
              : "border border-[rgba(197,155,39,0.3)] bg-white/80 text-[#3A1D24] hover:border-[#6E1A2B] dark:bg-[#241219] dark:text-[#F8EFEA]"
          )}
        >
          All 19 Categories
        </button>
        {curatedCollections.map((col) => {
          const active = selectedCategories.includes(col.slug);
          return (
            <button
              key={col.slug}
              type="button"
              onClick={() => {
                setSelectedCategories(active ? [] : [col.slug]);
                setSelectedAttrs({});
                setSelectedSizes([]);
              }}
              className={cn(
                "min-h-[38px] shrink-0 rounded-full px-4 py-1.5 text-xs font-bold transition",
                active
                  ? "bg-[#3A1D24] text-[#F8E09B] shadow-sm dark:bg-[#E2B84B] dark:text-[#14090D]"
                  : "border border-[rgba(197,155,39,0.3)] bg-white/80 text-[#3A1D24] hover:border-[#6E1A2B] dark:bg-[#241219] dark:text-[#F8EFEA]"
              )}
            >
              {col.name}
            </button>
          );
        })}
      </div>

      <SemanticVisualSearchBar
        query={query}
        onQueryChange={setQuery}
        onApplySemanticIntent={(intent) => {
          if (intent.maxPrice && intent.maxPrice < 65000) {
            setMaxPrice(intent.maxPrice);
          } else {
            setMaxPrice(75000);
          }
        }}
        onVisualMatchSelected={(presetQuery) => {
          setQuery(presetQuery);
          pushToast({
            title: "Snap-to-Shop Visual Match complete!",
            description: "Surfaced visually similar Slicko SKUs in stock.",
            tone: "emerald",
          });
        }}
      />

      {/* Quick Filter Pills */}
      <div className="flex flex-wrap items-center gap-2">
        <button
          type="button"
          onClick={() => setExpressOnly((v) => !v)}
          className={cn(
            "inline-flex min-h-[38px] items-center gap-1.5 rounded-full border px-3.5 py-1.5 text-xs font-bold transition",
            expressOnly
              ? "border-[#0F6B4E] bg-[#0F6B4E] text-white"
              : "border-[rgba(197,155,39,0.3)] bg-white/80 text-[#3A1D24] hover:border-[#0F6B4E] dark:bg-[#241219] dark:text-[#F8EFEA]"
          )}
        >
          <Zap className="h-3.5 w-3.5" /> 60-Min Express
        </button>
        <button
          type="button"
          onClick={() => setLuxeOnly((v) => !v)}
          className={cn(
            "inline-flex min-h-[38px] items-center gap-1.5 rounded-full border px-3.5 py-1.5 text-xs font-bold transition",
            luxeOnly
              ? "border-[#C59B27] bg-[#3A1D24] text-[#F8E09B]"
              : "border-[rgba(197,155,39,0.3)] bg-white/80 text-[#3A1D24] hover:border-[#C59B27] dark:bg-[#241219] dark:text-[#F8EFEA]"
          )}
        >
          <Crown className="h-3.5 w-3.5" /> Authenticated Luxe
        </button>
        <button
          type="button"
          onClick={() => setDealsOnly((v) => !v)}
          className={cn(
            "inline-flex min-h-[38px] items-center gap-1.5 rounded-full border px-3.5 py-1.5 text-xs font-bold transition",
            dealsOnly
              ? "border-[#6E1A2B] bg-[#6E1A2B] text-white"
              : "border-[rgba(197,155,39,0.3)] bg-white/80 text-[#3A1D24] hover:border-[#6E1A2B] dark:bg-[#241219] dark:text-[#F8EFEA]"
          )}
        >
          <Flame className="h-3.5 w-3.5" /> 30%+ Off Deals
        </button>
        <button
          type="button"
          onClick={() => setMinRating((r) => (r >= 4.7 ? 0 : 4.7))}
          className={cn(
            "inline-flex min-h-[38px] items-center gap-1.5 rounded-full border px-3.5 py-1.5 text-xs font-bold transition",
            minRating >= 4.7
              ? "border-[#C59B27] bg-[#FCF6E3] text-[#3A1D24] dark:bg-[#2B2111] dark:text-[#F8E09B]"
              : "border-[rgba(197,155,39,0.3)] bg-white/80 text-[#3A1D24] hover:border-[#C59B27] dark:bg-[#241219] dark:text-[#F8EFEA]"
          )}
        >
          <Star className="h-3.5 w-3.5 fill-amber-400 text-amber-400" /> 4.7★ &amp; Above
        </button>
      </div>

      {/* Persistent 280px Left Filter Sidebar + Responsive 3-to-4 Col Product Grid */}
      <div className="mt-6 grid gap-7 lg:grid-cols-[280px_1fr]">
        <aside className="hidden lg:block">
          <div className="slicko-glass sticky top-36 max-h-[76vh] overflow-y-auto rounded-3xl p-5 shadow-sm">
            {filterPanelContent}
          </div>
        </aside>

        <div>
          {(selectedCategories.length > 0 ||
            selectedBrands.length > 0 ||
            selectedSizes.length > 0 ||
            activeAttrEntries.length > 0 ||
            dealsOnly ||
            luxeOnly ||
            expressOnly) && (
            <div className="mb-4 flex flex-wrap items-center gap-2">
              {selectedCategories.map((c) => (
                <button
                  key={c}
                  type="button"
                  onClick={() =>
                    toggleItem(selectedCategories, c, setSelectedCategories)
                  }
                  className="inline-flex min-h-[32px] items-center gap-1 rounded-full bg-[#F9EBEE] px-3 py-1 text-xs font-bold text-[#6E1A2B] dark:bg-[#2E1720] dark:text-[#E2B84B]"
                >
                  {c} <X className="h-3 w-3" />
                </button>
              ))}
              {activeAttrEntries.map((entry) => (
                <button
                  key={`${entry.key}-${entry.value}`}
                  type="button"
                  onClick={() => toggleAttrValue(entry.key, entry.value)}
                  className="inline-flex min-h-[32px] items-center gap-1 rounded-full bg-[#3A1D24] px-3 py-1 text-xs font-bold text-[#F8E09B]"
                >
                  {entry.key.replaceAll("_", " ")}: {entry.value}{" "}
                  <X className="h-3 w-3" />
                </button>
              ))}
              {selectedBrands.map((b) => (
                <button
                  key={b}
                  type="button"
                  onClick={() => toggleItem(selectedBrands, b, setSelectedBrands)}
                  className="inline-flex min-h-[32px] items-center gap-1 rounded-full bg-[#F9EBEE] px-3 py-1 text-xs font-bold text-[#6E1A2B] dark:bg-[#2E1720] dark:text-[#E2B84B]"
                >
                  {b} <X className="h-3 w-3" />
                </button>
              ))}
            </div>
          )}

          {filteredProducts.length === 0 ? (
            <div className="slicko-glass rounded-3xl p-12 text-center shadow-sm">
              <p className="font-display text-xl font-extrabold">
                No matching SKUs for these exact filters
              </p>
              <p className="mt-1.5 text-sm text-[#6E5258] dark:text-[#C8B5BC]">
                Reset your filters or jump back into our Bengaluru Express &amp; Royal Wedding bestsellers.
              </p>
              <div className="mt-5 flex flex-wrap justify-center gap-2.5">
                <Button
                  onClick={clearAll}
                  className="min-h-[44px] bg-[#6E1A2B] text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
                >
                  Reset All Filters
                </Button>
                <Button
                  variant="outline"
                  className="min-h-[44px]"
                  onClick={() => {
                    clearAll();
                    setExpressOnly(true);
                  }}
                >
                  Show 60-Min Express Picks
                </Button>
              </div>
            </div>
          ) : (
            <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
              {filteredProducts.map((product) => (
                <ProductCard key={product.slug} product={product} />
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Mobile Bottom Filter Drawer */}
      {mobileFiltersOpen && (
        <div
          className="fixed inset-0 z-[80] flex items-end bg-[#14090D]/60 backdrop-blur-sm lg:hidden"
          onClick={() => setMobileFiltersOpen(false)}
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="slicko-glass-strong max-h-[82vh] w-full overflow-y-auto rounded-t-3xl p-5 shadow-2xl"
          >
            <div className="mb-3 flex justify-end">
              <button
                type="button"
                onClick={() => setMobileFiltersOpen(false)}
                className="flex h-10 w-10 items-center justify-center rounded-full border border-[rgba(197,155,39,0.3)]"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            {filterPanelContent}
            <Button
              onClick={() => setMobileFiltersOpen(false)}
              className="mt-5 min-h-[48px] w-full bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
            >
              Show {filteredProducts.length} Results
            </Button>
          </div>
        </div>
      )}

      {/* Sticky Bottom Compare X/4 Tray */}
      {comparedProducts.length > 0 && (
        <div className="fixed inset-x-0 bottom-4 z-40 mx-auto max-w-4xl px-4">
          <div className="slicko-glass-strong flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-[rgba(197,155,39,0.5)] px-4 py-3 shadow-2xl">
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]">
                <Scale className="h-5 w-5" />
              </div>
              <div>
                <p className="tabular-nums text-xs font-extrabold">
                  Compare {comparedProducts.length}/4 Selected
                </p>
                <div className="mt-1 flex items-center gap-1.5">
                  {comparedProducts.map((p) => (
                    <span
                      key={p.slug}
                      className="inline-flex items-center gap-1 rounded-full bg-white/90 px-2 py-0.5 text-[10px] font-bold text-[#3A1D24] dark:bg-[#14090D] dark:text-[#F8EFEA]"
                    >
                      <span className="max-w-[90px] truncate">{p.title}</span>
                      <button
                        type="button"
                        onClick={() => toggleCompare(p.slug)}
                        aria-label={`Remove ${p.title} from compare`}
                      >
                        <X className="h-3 w-3" />
                      </button>
                    </span>
                  ))}
                </div>
              </div>
            </div>

            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={clearCompare}
                className="min-h-[40px] rounded-full px-3 text-xs font-bold text-[#6E5258] hover:underline dark:text-[#C8B5BC]"
              >
                Clear
              </button>
              <Link
                href="/compare"
                className="slicko-press inline-flex min-h-[42px] items-center gap-1.5 rounded-full bg-[#6E1A2B] px-5 text-xs font-extrabold text-white shadow-md hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
              >
                <span>Compare Now</span>
                <ArrowRight className="h-3.5 w-3.5" />
              </Link>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default function ShopPage() {
  return (
    <Suspense
      fallback={
        <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
          <CatalogGridSkeleton count={6} />
        </div>
      }
    >
      <ShopContent />
    </Suspense>
  );
}
