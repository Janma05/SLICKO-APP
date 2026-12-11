"use client";

import { useEffect, useState } from "react";
import { Check, Plus, Save, Trash2, Warehouse, X, Zap } from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import type { Product } from "@/lib/types";
import { cn, computeDiscountPercent } from "@/lib/utils";

interface VariantDraft {
  id?: number;
  sku: string;
  size: string;
  colorName: string;
  colorHex: string;
  mrp: string;
  sellingPrice: string;
  availableQty: string;
}

interface ProductEditorDrawerProps {
  open: boolean;
  editingProduct: Product | null;
  onClose: () => void;
}

const DEFAULT_VARIANT: VariantDraft = {
  sku: "",
  size: "UK 8",
  colorName: "Emerald Slate",
  colorHex: "#0F6B4E",
  mrp: "5999",
  sellingPrice: "2999",
  availableQty: "15",
};

export function ProductEditorDrawer({
  open,
  editingProduct,
  onClose,
}: ProductEditorDrawerProps) {
  const { categories, brands, darkStores, adminSaveProduct } = useSlicko();

  const [title, setTitle] = useState("");
  const [subtitle, setSubtitle] = useState("");
  const [description, setDescription] = useState("");
  const [categorySlug, setCategorySlug] = useState("footwear");
  const [brandSlug, setBrandSlug] = useState("nike");
  const [imageUrl, setImageUrl] = useState(
    "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900"
  );
  const [selectedHubs, setSelectedHubs] = useState<string[]>([
    "BLR-KRM-01",
    "BLR-IND-02",
  ]);
  const [variants, setVariants] = useState<VariantDraft[]>([DEFAULT_VARIANT]);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!open) return;
    if (editingProduct) {
      setTitle(editingProduct.title);
      setSubtitle(editingProduct.subtitle);
      setDescription(editingProduct.description);
      setCategorySlug(editingProduct.categorySlug);
      setBrandSlug(editingProduct.brandSlug);
      setImageUrl(editingProduct.imageUrl);
      setSelectedHubs(
        editingProduct.darkStoreHubs && editingProduct.darkStoreHubs.length > 0
          ? editingProduct.darkStoreHubs
          : ["BLR-KRM-01", "BLR-IND-02", "BLR-JYN-03"]
      );
      setVariants(
        editingProduct.variants.map((v) => ({
          id: v.id,
          sku: v.sku,
          size: v.size,
          colorName: v.colorName,
          colorHex: v.colorHex,
          mrp: String(v.mrp),
          sellingPrice: String(v.sellingPrice),
          availableQty: String(v.availableQty),
        }))
      );
    } else {
      setTitle("");
      setSubtitle("");
      setDescription("");
      setCategorySlug("footwear");
      setBrandSlug("nike");
      setImageUrl(
        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900"
      );
      setSelectedHubs(["BLR-KRM-01", "BLR-IND-02"]);
      setVariants([
        {
          ...DEFAULT_VARIANT,
          sku: `SLK-${Math.floor(100 + Math.random() * 900)}-UK8`,
        },
      ]);
    }
  }, [open, editingProduct]);

  if (!open) return null;

  const toggleHub = (code: string) => {
    setSelectedHubs((prev) =>
      prev.includes(code) ? prev.filter((c) => c !== code) : [...prev, code]
    );
  };

  const updateVariant = (idx: number, field: keyof VariantDraft, value: string) => {
    setVariants((prev) =>
      prev.map((row, i) => (i === idx ? { ...row, [field]: value } : row))
    );
  };

  const addVariantRow = () => {
    const base = variants[variants.length - 1] ?? DEFAULT_VARIANT;
    setVariants((prev) => [
      ...prev,
      {
        sku: `${base.sku.split("-")[0] || "SLK"}-V${prev.length + 1}`,
        size: base.size === "UK 8" ? "UK 9" : "Standard",
        colorName: base.colorName,
        colorHex: base.colorHex,
        mrp: base.mrp,
        sellingPrice: base.sellingPrice,
        availableQty: "12",
      },
    ]);
  };

  const removeVariantRow = (idx: number) => {
    if (variants.length <= 1) return;
    setVariants((prev) => prev.filter((_, i) => i !== idx));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || variants.some((v) => !v.sku.trim())) return;
    setSubmitting(true);
    try {
      await adminSaveProduct({
        id: editingProduct?.id,
        title,
        subtitle,
        description,
        categorySlug,
        brandSlug,
        imageUrl,
        darkStoreHubs: selectedHubs,
        variants: variants.map((v) => ({
          id: v.id,
          sku: v.sku,
          size: v.size,
          colorName: v.colorName,
          colorHex: v.colorHex,
          mrp: Number(v.mrp) || 1999,
          sellingPrice: Number(v.sellingPrice) || 999,
          availableQty: Number(v.availableQty) || 0,
        })),
      });
      onClose();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-[85] flex justify-end bg-black/55 backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="flex h-full w-full max-w-2xl flex-col border-l border-[#E7E2DA] bg-white shadow-2xl dark:border-slicko-oled-border dark:bg-slicko-oled-card"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Drawer Header */}
        <div className="flex items-center justify-between border-b border-[#E7E2DA] px-6 py-4 dark:border-slicko-oled-border">
          <div>
            <div className="flex items-center gap-2">
              <h2 className="font-display text-xl font-extrabold">
                {editingProduct ? "Edit Product & Variants" : "Add Multi-Variant Product"}
              </h2>
              <Badge variant="emerald">60-Min Ready</Badge>
            </div>
            <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
              Configure SKUs, live MRP discount calculation, and Bengaluru dark-store pods.
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close product editor drawer"
            className="rounded-xl p-2 text-[#8A837C] hover:bg-black/5 dark:hover:bg-white/5"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {/* Scrollable Body */}
        <form
          onSubmit={handleSubmit}
          className="flex-1 space-y-6 overflow-y-auto px-6 py-5"
        >
          {/* Basic Details */}
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Product Title *
              </label>
              <Input
                required
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="e.g. Nike Air Max Pulse Bengaluru Edition"
              />
            </div>

            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Subtitle / Spec Highlight
              </label>
              <Input
                value={subtitle}
                onChange={(e) => setSubtitle(e.target.value)}
                placeholder="Point-loaded Air cushioning · Breathable knit upper"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Category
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

            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Primary Image URL
              </label>
              <Input
                type="url"
                value={imageUrl}
                onChange={(e) => setImageUrl(e.target.value)}
              />
            </div>
          </div>

          {/* Multi-Variant Matrix */}
          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="font-display text-sm font-extrabold">
                  Product Variants ({variants.length})
                </h3>
                <p className="text-[11px] text-[#8A837C]">
                  MRP vs Selling Price auto-calculates live storefront discount badges.
                </p>
              </div>
              <Button
                type="button"
                size="sm"
                variant="outline"
                onClick={addVariantRow}
              >
                <Plus className="h-3.5 w-3.5" />
                <span>Add Variant</span>
              </Button>
            </div>

            <div className="space-y-3">
              {variants.map((variant, idx) => {
                const mrpNum = Number(variant.mrp) || 0;
                const priceNum = Number(variant.sellingPrice) || 0;
                const autoDiscount = computeDiscountPercent(mrpNum, priceNum);

                return (
                  <div
                    key={idx}
                    className="rounded-2xl border border-[#E7E2DA] bg-slicko-cream/40 p-3.5 dark:border-slicko-oled-border dark:bg-[#0F1614]"
                  >
                    <div className="mb-2.5 flex items-center justify-between">
                      <div className="flex items-center gap-2">
                        <span className="text-xs font-extrabold text-[#5C5752] dark:text-[#A6B2AC]">
                          Variant #{idx + 1}
                        </span>
                        {autoDiscount > 0 ? (
                          <Badge variant="emerald" className="tabular-nums">
                            {autoDiscount}% OFF Auto-Badge
                          </Badge>
                        ) : (
                          <Badge variant="outline">MRP Parity</Badge>
                        )}
                      </div>
                      {variants.length > 1 && (
                        <button
                          type="button"
                          onClick={() => removeVariantRow(idx)}
                          aria-label={`Remove variant ${idx + 1}`}
                          className="rounded-lg p-1 text-rose-500 hover:bg-rose-500/10"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      )}
                    </div>

                    <div className="grid gap-2.5 sm:grid-cols-3">
                      <div>
                        <label className="mb-1 block text-[10px] font-bold uppercase text-[#8A837C]">
                          SKU *
                        </label>
                        <Input
                          required
                          value={variant.sku}
                          onChange={(e) =>
                            updateVariant(idx, "sku", e.target.value.toUpperCase())
                          }
                          className="h-9 font-mono text-xs uppercase"
                        />
                      </div>
                      <div>
                        <label className="mb-1 block text-[10px] font-bold uppercase text-[#8A837C]">
                          Size / Spec
                        </label>
                        <Input
                          value={variant.size}
                          onChange={(e) => updateVariant(idx, "size", e.target.value)}
                          className="h-9 text-xs"
                        />
                      </div>
                      <div>
                        <label className="mb-1 block text-[10px] font-bold uppercase text-[#8A837C]">
                          Color + Swatch
                        </label>
                        <div className="flex items-center gap-1.5">
                          <input
                            type="color"
                            value={variant.colorHex}
                            onChange={(e) =>
                              updateVariant(idx, "colorHex", e.target.value)
                            }
                            aria-label="Color hex picker"
                            className="h-9 w-9 shrink-0 cursor-pointer rounded-lg border border-[#E7E2DA] bg-transparent p-0.5"
                          />
                          <Input
                            value={variant.colorName}
                            onChange={(e) =>
                              updateVariant(idx, "colorName", e.target.value)
                            }
                            className="h-9 text-xs"
                          />
                        </div>
                      </div>

                      <div>
                        <label className="mb-1 block text-[10px] font-bold uppercase text-[#8A837C]">
                          MRP (₹)
                        </label>
                        <Input
                          type="number"
                          min={99}
                          required
                          value={variant.mrp}
                          onChange={(e) => updateVariant(idx, "mrp", e.target.value)}
                          className="h-9 tabular-nums text-xs"
                        />
                      </div>
                      <div>
                        <label className="mb-1 block text-[10px] font-bold uppercase text-[#8A837C]">
                          Selling Price (₹)
                        </label>
                        <Input
                          type="number"
                          min={99}
                          required
                          value={variant.sellingPrice}
                          onChange={(e) =>
                            updateVariant(idx, "sellingPrice", e.target.value)
                          }
                          className="h-9 tabular-nums text-xs"
                        />
                      </div>
                      <div>
                        <label className="mb-1 block text-[10px] font-bold uppercase text-[#8A837C]">
                          Stock Qty
                        </label>
                        <Input
                          type="number"
                          min={0}
                          required
                          value={variant.availableQty}
                          onChange={(e) =>
                            updateVariant(idx, "availableQty", e.target.value)
                          }
                          className="h-9 tabular-nums text-xs"
                        />
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>

          {/* Bengaluru Dark Store Assignment for 60-Min Express */}
          <div className="space-y-2.5">
            <div className="flex items-center gap-2">
              <Warehouse className="h-4 w-4 text-slicko-emerald" />
              <h3 className="font-display text-sm font-extrabold">
                60-Min Express Dark-Store Assignment
              </h3>
            </div>
            <div className="grid gap-2.5 sm:grid-cols-2">
              {darkStores.map((hub) => {
                const assigned = selectedHubs.includes(hub.code);
                return (
                  <button
                    key={hub.code}
                    type="button"
                    onClick={() => toggleHub(hub.code)}
                    className={cn(
                      "flex items-start justify-between rounded-2xl border p-3 text-left transition",
                      assigned
                        ? "border-slicko-emerald bg-slicko-emerald-soft/65 dark:bg-[#132E25]"
                        : "border-[#E7E2DA] bg-slicko-cream/40 dark:border-slicko-oled-border dark:bg-[#0F1614]"
                    )}
                  >
                    <div>
                      <div className="flex items-center gap-1.5">
                        <span className="font-mono text-[11px] font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
                          {hub.code}
                        </span>
                        <span className="text-[10px] text-[#8A837C]">
                          PIN {hub.pinCode}
                        </span>
                      </div>
                      <p className="mt-0.5 text-xs font-bold">{hub.name}</p>
                      <p className="mt-1 inline-flex items-center gap-1 text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
                        <Zap className="h-3 w-3 text-amber-500" />
                        {hub.expressSlaMins}m SLA · {hub.capacityPercent}% load
                      </p>
                    </div>
                    <div
                      className={cn(
                        "mt-0.5 flex h-5 w-5 shrink-0 items-center justify-center rounded-full border",
                        assigned
                          ? "border-slicko-emerald bg-slicko-emerald text-white"
                          : "border-[#D6CFC7] dark:border-slicko-oled-border"
                      )}
                    >
                      {assigned && <Check className="h-3 w-3" />}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Sticky Action Footer inside form */}
          <div className="flex items-center justify-end gap-2.5 border-t border-[#E7E2DA] pt-4 dark:border-slicko-oled-border">
            <Button type="button" variant="outline" onClick={onClose}>
              Cancel
            </Button>
            <Button type="submit" disabled={submitting}>
              <Save className="h-4 w-4" />
              <span>
                {submitting
                  ? "Syncing..."
                  : editingProduct
                    ? "Save Product Changes"
                    : "Publish Product Live"}
              </span>
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}
