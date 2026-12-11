"use client";

import { useMemo, useState } from "react";
import { Barcode, Coins, Plus, RefreshCw, Sparkles, Trash2, Users, X } from "lucide-react";
import {
  computeFeatureBasedPricing,
  generateEan13Barcode,
  generateSlickoSku,
  getStockBadge,
  type FeatureAddon,
} from "@slicko/design-tokens";
import { useSlicko } from "@/providers/AppProviders";
import { formatInr } from "@/lib/utils";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";

const PRESET_ADDONS: FeatureAddon[] = [
  { feature: "Open-Box Authenticity Seal", valueAddInr: 150 },
  { feature: "Premium Gift Box & Care Kit", valueAddInr: 350 },
  { feature: "Water-Repellent Coating", valueAddInr: 500 },
];

export function AddProductModal({
  open,
  onClose,
}: {
  open: boolean;
  onClose: () => void;
}) {
  const { categories, brands, products, adminCreateProduct } = useSlicko();
  const [title, setTitle] = useState("");
  const [subtitle, setSubtitle] = useState("");
  const [categorySlug, setCategorySlug] = useState("footwear-shoes");
  const [brandSlug, setBrandSlug] = useState("nike");
  const [manualSku, setManualSku] = useState("");
  const [mrp, setMrp] = useState("5999");
  const [sellingPrice, setSellingPrice] = useState("3999");
  const [initialStock, setInitialStock] = useState("15");
  const [size, setSize] = useState("UK 8");
  const [colorName, setColorName] = useState("Triple White");
  const [imageUrl, setImageUrl] = useState(
    "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900"
  );
  const [featureAddons, setFeatureAddons] = useState<FeatureAddon[]>([]);
  const [newAddonName, setNewAddonName] = useState("");
  const [newAddonValue, setNewAddonValue] = useState("250");
  const [submitting, setSubmitting] = useState(false);

  const selectedBrand = useMemo(
    () => brands.find((b) => b.slug === brandSlug) ?? brands[0],
    [brands, brandSlug]
  );

  const nextSequence = useMemo(
    () => products.filter((p) => p.categorySlug === categorySlug).length + 1,
    [products, categorySlug]
  );

  const autoSku = useMemo(
    () =>
      generateSlickoSku({
        categorySlug,
        brand: selectedBrand?.name ?? brandSlug,
        sequence: nextSequence,
        colorName: colorName || "Classic",
        size: size || "OS",
      }),
    [categorySlug, selectedBrand, brandSlug, nextSequence, colorName, size]
  );

  const activeSku = (manualSku.trim() || autoSku).toUpperCase();
  const activeEan13 = useMemo(() => generateEan13Barcode(activeSku), [activeSku]);
  const stockQtyNum = Math.max(0, Number(initialStock) || 0);
  const stockBadge = getStockBadge(stockQtyNum);

  const pricing = useMemo(
    () =>
      computeFeatureBasedPricing({
        baseMrp: Number(mrp) || 0,
        baseSelling: Number(sellingPrice) || 0,
        featureAddons,
      }),
    [mrp, sellingPrice, featureAddons]
  );

  if (!open) return null;

  const togglePresetAddon = (addon: FeatureAddon) => {
    setFeatureAddons((prev) =>
      prev.some((a) => a.feature === addon.feature)
        ? prev.filter((a) => a.feature !== addon.feature)
        : [...prev, addon]
    );
  };

  const addCustomAddon = () => {
    const label = newAddonName.trim();
    const value = Number(newAddonValue) || 0;
    if (!label || value <= 0) return;
    setFeatureAddons((prev) => [...prev, { feature: label, valueAddInr: value }]);
    setNewAddonName("");
    setNewAddonValue("250");
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !activeSku) return;
    setSubmitting(true);
    try {
      await adminCreateProduct({
        title: title.trim(),
        subtitle: subtitle.trim(),
        categorySlug,
        brandSlug,
        sku: activeSku,
        ean13: activeEan13,
        baseMrp: Number(mrp) || 1999,
        baseSellingPrice: Number(sellingPrice) || 999,
        mrp: pricing.mrpInr || 1999,
        sellingPrice: pricing.sellingPriceInr || 999,
        teamBuyPriceInr: pricing.teamBuyPriceInr,
        emiStartingMonthlyInr: pricing.emiStartingMonthlyInr,
        slickoCoinsReward: pricing.slickoCoinsReward,
        featureAddons,
        initialStock: stockQtyNum,
        size: size.trim() || "Standard",
        colorName: colorName.trim() || "Classic",
        imageUrl: imageUrl.trim(),
      });
      setTitle("");
      setSubtitle("");
      setManualSku("");
      setFeatureAddons([]);
      onClose();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-[80] flex items-center justify-center bg-black/55 p-4 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="max-h-[92vh] w-full max-w-2xl overflow-y-auto rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-2xl dark:border-slicko-oled-border dark:bg-slicko-oled-card"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-[#E7E2DA] pb-4 dark:border-slicko-oled-border">
          <div>
            <h2 className="font-display text-xl font-extrabold">
              Add New Catalog Product
            </h2>
            <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
              POST /api/v1/admin/products/ · Auto-generates SLK SKU, Indian GS1 (890) EAN-13 & feature pricing
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close modal"
            className="rounded-xl p-1.5 text-[#8A837C] hover:bg-black/5"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="mt-5 space-y-5">
          {/* Live SKU, EAN-13 Barcode & Stock Badge Preview */}
          <div className="rounded-2xl border border-slicko-emerald/25 bg-slicko-emerald-soft/45 p-3.5 dark:border-[#6EE7B7]/25 dark:bg-[#10241D]">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <Barcode className="h-4 w-4 text-slicko-emerald dark:text-[#6EE7B7]" />
                <span className="font-mono text-xs font-extrabold tracking-wide text-[#1C1917] dark:text-[#F3F0EB]">
                  {activeSku}
                </span>
              </div>
              <div className="flex items-center gap-2">
                <span className="tabular-nums rounded-lg bg-white/80 px-2 py-0.5 font-mono text-[11px] font-semibold text-[#5C5752] dark:bg-black/30 dark:text-[#A6B2AC]">
                  EAN-13: {activeEan13}
                </span>
                <span
                  className={
                    stockBadge === "Out of stock"
                      ? "rounded-full bg-rose-500/15 px-2.5 py-0.5 text-[11px] font-bold text-rose-600 dark:text-rose-400"
                      : stockBadge === "Only 1 left"
                        ? "rounded-full bg-amber-500/15 px-2.5 py-0.5 text-[11px] font-bold text-amber-700 dark:text-amber-300"
                        : "rounded-full bg-slicko-emerald/15 px-2.5 py-0.5 text-[11px] font-bold text-slicko-emerald dark:text-[#6EE7B7]"
                  }
                >
                  {stockBadge}
                </span>
              </div>
            </div>

            <div className="mt-3 grid grid-cols-2 gap-2 border-t border-slicko-emerald/15 pt-2.5 text-xs sm:grid-cols-4">
              <div>
                <p className="text-[10px] font-semibold uppercase tracking-wider text-[#5C5752] dark:text-[#A6B2AC]">
                  Final Price
                </p>
                <p className="tabular-nums font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
                  {formatInr(pricing.sellingPriceInr)}{" "}
                  <span className="text-[10px] font-semibold">
                    ({pricing.discountPercent}% off)
                  </span>
                </p>
              </div>
              <div>
                <p className="flex items-center gap-1 text-[10px] font-semibold uppercase tracking-wider text-[#5C5752] dark:text-[#A6B2AC]">
                  <Users className="h-3 w-3" /> Team-Buy (-20%)
                </p>
                <p className="tabular-nums font-bold text-[#1C1917] dark:text-[#F3F0EB]">
                  {formatInr(pricing.teamBuyPriceInr)}
                </p>
              </div>
              <div>
                <p className="text-[10px] font-semibold uppercase tracking-wider text-[#5C5752] dark:text-[#A6B2AC]">
                  No-Cost EMI
                </p>
                <p className="tabular-nums font-bold text-[#1C1917] dark:text-[#F3F0EB]">
                  {pricing.emiStartingMonthlyInr
                    ? `${formatInr(pricing.emiStartingMonthlyInr)}/mo`
                    : "N/A (< ₹3k)"}
                </p>
              </div>
              <div>
                <p className="flex items-center gap-1 text-[10px] font-semibold uppercase tracking-wider text-[#5C5752] dark:text-[#A6B2AC]">
                  <Coins className="h-3 w-3" /> Slicko Coins
                </p>
                <p className="tabular-nums font-bold text-amber-700 dark:text-amber-300">
                  +{pricing.slickoCoinsReward} Coins
                </p>
              </div>
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Product Title *
              </label>
              <Input
                required
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="e.g. Nike Dunk Low Retro Emerald"
              />
            </div>

            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Subtitle / Spec Highlight
              </label>
              <Input
                value={subtitle}
                onChange={(e) => setSubtitle(e.target.value)}
                placeholder="Low-top padded collar leather sneaker"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Category (19 Departments & Collections)
              </label>
              <select
                value={categorySlug}
                onChange={(e) => setCategorySlug(e.target.value)}
                className="h-11 w-full rounded-xl border border-[#E7E2DA] bg-white px-3 text-sm font-semibold dark:border-slicko-oled-border dark:bg-[#0F1614]"
              >
                {categories.map((c) => (
                  <option key={c.slug} value={c.slug}>
                    {c.name}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Brand
              </label>
              <select
                value={brandSlug}
                onChange={(e) => setBrandSlug(e.target.value)}
                className="h-11 w-full rounded-xl border border-[#E7E2DA] bg-white px-3 text-sm font-semibold dark:border-slicko-oled-border dark:bg-[#0F1614]"
              >
                {brands.map((b) => (
                  <option key={b.slug} value={b.slug}>
                    {b.name}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <div className="mb-1 flex items-center justify-between">
                <label className="text-xs font-bold text-[#8A837C]">
                  Variant SKU (Auto-Generated)
                </label>
                {manualSku && (
                  <button
                    type="button"
                    onClick={() => setManualSku("")}
                    className="inline-flex items-center gap-1 text-[10px] font-bold text-slicko-emerald hover:underline"
                  >
                    <RefreshCw className="h-2.5 w-2.5" /> Reset Auto
                  </button>
                )}
              </div>
              <Input
                value={manualSku || autoSku}
                onChange={(e) => setManualSku(e.target.value.toUpperCase())}
                placeholder={autoSku}
                className="font-mono text-xs uppercase"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Initial Stock Qty
              </label>
              <Input
                type="number"
                min={0}
                required
                value={initialStock}
                onChange={(e) => setInitialStock(e.target.value)}
                className="tabular-nums"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Base MRP (₹)
              </label>
              <Input
                type="number"
                min={99}
                required
                value={mrp}
                onChange={(e) => setMrp(e.target.value)}
                className="tabular-nums"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Base Selling Price (₹)
              </label>
              <Input
                type="number"
                min={99}
                required
                value={sellingPrice}
                onChange={(e) => setSellingPrice(e.target.value)}
                className="tabular-nums"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Size
              </label>
              <Input value={size} onChange={(e) => setSize(e.target.value)} />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Color Name
              </label>
              <Input
                value={colorName}
                onChange={(e) => setColorName(e.target.value)}
              />
            </div>

            {/* Feature-Based Pricing Add-ons */}
            <div className="sm:col-span-2 rounded-2xl border border-[#E7E2DA] p-3.5 dark:border-slicko-oled-border">
              <div className="mb-2 flex items-center justify-between">
                <span className="flex items-center gap-1.5 text-xs font-bold text-[#1C1917] dark:text-[#F3F0EB]">
                  <Sparkles className="h-3.5 w-3.5 text-slicko-emerald" />
                  Feature-Based Pricing Add-Ons
                </span>
                <span className="tabular-nums text-[11px] font-semibold text-[#5C5752] dark:text-[#A6B2AC]">
                  +{formatInr(featureAddons.reduce((s, a) => s + a.valueAddInr, 0))} added
                </span>
              </div>

              <div className="flex flex-wrap gap-1.5">
                {PRESET_ADDONS.map((addon) => {
                  const active = featureAddons.some((a) => a.feature === addon.feature);
                  return (
                    <button
                      key={addon.feature}
                      type="button"
                      onClick={() => togglePresetAddon(addon)}
                      className={
                        active
                          ? "rounded-full bg-slicko-emerald px-2.5 py-1 text-[11px] font-bold text-white"
                          : "rounded-full border border-[#E7E2DA] bg-slicko-cream/60 px-2.5 py-1 text-[11px] font-semibold text-[#5C5752] hover:border-slicko-emerald dark:border-slicko-oled-border dark:bg-[#0B0F0E] dark:text-[#A6B2AC]"
                      }
                    >
                      {addon.feature} (+₹{addon.valueAddInr})
                    </button>
                  );
                })}
              </div>

              <div className="mt-2.5 flex gap-2">
                <Input
                  value={newAddonName}
                  onChange={(e) => setNewAddonName(e.target.value)}
                  placeholder="Custom feature (e.g. Sapphire Crystal)"
                  className="h-9 text-xs"
                />
                <Input
                  type="number"
                  min={50}
                  value={newAddonValue}
                  onChange={(e) => setNewAddonValue(e.target.value)}
                  className="tabular-nums h-9 w-24 text-xs"
                />
                <Button type="button" variant="outline" size="sm" onClick={addCustomAddon}>
                  Add
                </Button>
              </div>

              {featureAddons.length > 0 && (
                <div className="mt-2 flex flex-wrap gap-1.5">
                  {featureAddons.map((addon, idx) => (
                    <span
                      key={`${addon.feature}-${idx}`}
                      className="inline-flex items-center gap-1 rounded-lg bg-slicko-emerald-soft px-2 py-0.5 text-[11px] font-semibold text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]"
                    >
                      {addon.feature} (+₹{addon.valueAddInr})
                      <button
                        type="button"
                        aria-label={`Remove ${addon.feature}`}
                        onClick={() =>
                          setFeatureAddons((prev) => prev.filter((_, i) => i !== idx))
                        }
                      >
                        <Trash2 className="h-3 w-3" />
                      </button>
                    </span>
                  ))}
                </div>
              )}
            </div>

            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Image URL
              </label>
              <Input
                type="url"
                value={imageUrl}
                onChange={(e) => setImageUrl(e.target.value)}
              />
            </div>
          </div>

          <div className="flex justify-end gap-2.5 pt-2">
            <Button type="button" variant="outline" onClick={onClose}>
              Cancel
            </Button>
            <Button type="submit" disabled={submitting}>
              <Plus className="h-4 w-4" />
              <span>{submitting ? "Publishing..." : "Publish Product"}</span>
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}
