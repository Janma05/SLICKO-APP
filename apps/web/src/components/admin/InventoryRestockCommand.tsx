"use client";

import { useMemo, useRef, useState } from "react";
import {
  AlertTriangle,
  Download,
  Edit3,
  FileSpreadsheet,
  PackageCheck,
  Plus,
  Search,
  Upload,
  Zap,
} from "lucide-react";
import { useSlicko, type BulkCsvProductRow } from "@/providers/AppProviders";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import type { Product } from "@/lib/types";
import { computeDiscountPercent, formatInr } from "@/lib/utils";

interface InventoryRestockCommandProps {
  onEditProduct: (product: Product) => void;
  onAddProduct: () => void;
}

function parseCatalogCsv(csvText: string): BulkCsvProductRow[] {
  const lines = csvText
    .split(/\r?\n/)
    .map((l) => l.trim())
    .filter(Boolean);
  if (lines.length < 2) return [];

  const rows: BulkCsvProductRow[] = [];
  for (let i = 1; i < lines.length; i += 1) {
    const cols = lines[i].split(",").map((c) => c.trim().replace(/^"|"$/g, ""));
    if (cols.length < 7) continue;
    const [title, categorySlug, brandSlug, sku, size, colorName, mrp, sellingPrice, stock] =
      cols;
    rows.push({
      title: title || "",
      categorySlug: categorySlug || "footwear",
      brandSlug: brandSlug || "nike",
      sku: sku || "",
      size: size || "Standard",
      colorName: colorName || "Classic",
      mrp: Number(mrp) || 2999,
      sellingPrice: Number(sellingPrice) || 1499,
      stock: Number(stock) || 10,
    });
  }
  return rows;
}

export function InventoryRestockCommand({
  onEditProduct,
  onAddProduct,
}: InventoryRestockCommandProps) {
  const {
    products,
    adminRestockVariant,
    adminBulkImportProducts,
    pushToast,
  } = useSlicko();

  const [query, setQuery] = useState("");
  const [customRestockQty, setCustomRestockQty] = useState<Record<number, string>>({});
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const lowStockItems = useMemo(
    () =>
      products.flatMap((p) =>
        p.variants
          .filter((v) => v.availableQty <= 5)
          .map((v) => ({
            product: p,
            variant: v,
          }))
      ),
    [products]
  );

  const filteredProducts = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return products;
    return products.filter(
      (p) =>
        p.title.toLowerCase().includes(q) ||
        p.brandName.toLowerCase().includes(q) ||
        p.categoryName.toLowerCase().includes(q) ||
        p.variants.some((v) => v.sku.toLowerCase().includes(q))
    );
  }, [products, query]);

  const handleExportCsv = () => {
    const header = [
      "title",
      "category_slug",
      "brand_slug",
      "sku",
      "size",
      "color_name",
      "mrp",
      "selling_price",
      "available_qty",
    ];
    const rows = products.flatMap((p) =>
      p.variants.map((v) =>
        [
          `"${p.title.replace(/"/g, '""')}"`,
          p.categorySlug,
          p.brandSlug,
          v.sku,
          v.size,
          v.colorName,
          v.mrp,
          v.sellingPrice,
          v.availableQty,
        ].join(",")
      )
    );
    const csv = [header.join(","), ...rows].join("\n");
    const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "slicko-catalog-inventory.csv";
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);

    pushToast({
      title: "Catalog CSV Exported",
      description: `Downloaded ${rows.length} variant SKUs as slicko-catalog-inventory.csv`,
      tone: "emerald",
    });
  };

  const handleFileUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const text = await file.text();
    const parsed = parseCatalogCsv(text);
    if (parsed.length === 0) {
      pushToast({
        title: "No valid CSV rows found",
        description:
          "Expected columns: title,category_slug,brand_slug,sku,size,color_name,mrp,selling_price,stock",
        tone: "rose",
      });
    } else {
      adminBulkImportProducts(parsed);
    }
    e.target.value = "";
  };

  const handleQuickDemoBatch = () => {
    const sampleRows: BulkCsvProductRow[] = [
      {
        title: "New Balance 550 Emerald Court",
        categorySlug: "footwear",
        brandSlug: "nike",
        sku: "NB-550-UK9-EMR",
        size: "UK 9",
        colorName: "Forest White",
        mrp: 10999,
        sellingPrice: 6999,
        stock: 22,
      },
      {
        title: "Existing SKU Restock",
        categorySlug: "footwear",
        brandSlug: "nike",
        sku: products[0]?.variants[0]?.sku || "NIKE-AF1-UK7-WHT",
        size: "UK 7",
        colorName: "Triple White",
        mrp: 5995,
        sellingPrice: 2499,
        stock: 15,
      },
    ];
    adminBulkImportProducts(sampleRows);
  };

  return (
    <div className="space-y-6">
      {/* Top Split: Low-Stock Alert Queue + Bulk CSV Ops */}
      <div className="grid gap-6 lg:grid-cols-12">
        {/* Low-Stock Alert Queue with 1-Click Inline Restock */}
        <div className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-8">
          <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#E7E2DA] pb-4 dark:border-slicko-oled-border">
            <div className="flex items-center gap-2">
              <AlertTriangle className="h-5 w-5 text-amber-500" />
              <div>
                <h2 className="font-display text-lg font-extrabold">
                  Low-Stock Alert Queue (≤ 5 Units)
                </h2>
                <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                  1-click inline restock immediately replenishes Bengaluru dark stores &amp; storefront PDP stock.
                </p>
              </div>
            </div>
            <Badge variant={lowStockItems.length > 0 ? "amber" : "emerald"} className="tabular-nums">
              {lowStockItems.length} SKUs critical
            </Badge>
          </div>

          {lowStockItems.length === 0 ? (
            <div className="mt-6 flex flex-col items-center justify-center rounded-2xl border border-dashed border-slicko-emerald/40 bg-slicko-emerald-soft/40 py-10 text-center dark:bg-[#132E25]/50">
              <PackageCheck className="h-9 w-9 text-slicko-emerald" />
              <p className="mt-2 font-display text-base font-extrabold">
                All SKUs healthy across Bengaluru dark stores!
              </p>
              <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                Zero variants below the 5-unit safety buffer.
              </p>
            </div>
          ) : (
            <div className="mt-4 space-y-2.5">
              {lowStockItems.map(({ product, variant }) => {
                const customVal = customRestockQty[variant.id] ?? "15";
                return (
                  <div
                    key={variant.id}
                    className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-[#E7E2DA] bg-slicko-cream/45 p-3.5 dark:border-slicko-oled-border dark:bg-[#0F1614]"
                  >
                    <div className="flex min-w-0 items-center gap-3">
                      <img
                        src={product.imageUrl}
                        alt={product.title}
                        className="h-11 w-11 shrink-0 rounded-xl object-cover"
                      />
                      <div className="min-w-0">
                        <p className="truncate text-sm font-extrabold">
                          {product.title}
                        </p>
                        <p className="font-mono text-[11px] text-[#8A837C]">
                          {variant.sku} · {variant.size} ({variant.colorName})
                        </p>
                      </div>
                    </div>

                    <div className="flex flex-wrap items-center gap-2">
                      <Badge
                        variant={variant.availableQty === 0 ? "rose" : "amber"}
                        className="tabular-nums"
                      >
                        {variant.availableQty} left
                      </Badge>

                      <Button
                        type="button"
                        size="sm"
                        variant="outline"
                        onClick={() =>
                          void adminRestockVariant(product.id, variant.id, 10)
                        }
                      >
                        +10
                      </Button>
                      <Button
                        type="button"
                        size="sm"
                        onClick={() =>
                          void adminRestockVariant(product.id, variant.id, 25)
                        }
                      >
                        +25
                      </Button>

                      <div className="flex items-center gap-1">
                        <Input
                          type="number"
                          min={1}
                          value={customVal}
                          onChange={(e) =>
                            setCustomRestockQty((prev) => ({
                              ...prev,
                              [variant.id]: e.target.value,
                            }))
                          }
                          aria-label={`Custom restock quantity for ${variant.sku}`}
                          className="h-8 w-16 tabular-nums px-2 text-xs"
                        />
                        <Button
                          type="button"
                          size="sm"
                          variant="outline"
                          onClick={() =>
                            void adminRestockVariant(
                              product.id,
                              variant.id,
                              Number(customVal) || 10
                            )
                          }
                        >
                          Add
                        </Button>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Bulk CSV Import / Export Command Card */}
        <div className="flex flex-col justify-between rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-4">
          <div>
            <div className="flex items-center gap-2">
              <FileSpreadsheet className="h-5 w-5 text-slicko-emerald" />
              <h2 className="font-display text-lg font-extrabold">
                Bulk CSV Command
              </h2>
            </div>
            <p className="mt-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
              Export live SKU inventory or upload a CSV to add new drops and auto-restock matching SKUs.
            </p>

            <input
              ref={fileInputRef}
              type="file"
              accept=".csv,text/csv"
              onChange={(e) => void handleFileUpload(e)}
              className="hidden"
            />

            <div className="mt-5 space-y-2.5">
              <Button
                type="button"
                className="w-full justify-between"
                onClick={() => fileInputRef.current?.click()}
              >
                <span className="flex items-center gap-2">
                  <Upload className="h-4 w-4" />
                  Import Catalog CSV
                </span>
                <span className="text-[10px] opacity-80">.CSV</span>
              </Button>

              <Button
                type="button"
                variant="outline"
                className="w-full justify-between"
                onClick={handleExportCsv}
              >
                <span className="flex items-center gap-2">
                  <Download className="h-4 w-4" />
                  Export Live Inventory CSV
                </span>
                <span className="tabular-nums text-[10px] text-[#8A837C]">
                  {products.reduce((s, p) => s + p.variants.length, 0)} SKUs
                </span>
              </Button>

              <Button
                type="button"
                variant="outline"
                className="w-full"
                onClick={handleQuickDemoBatch}
              >
                <Zap className="h-4 w-4 text-amber-500" />
                <span>Run Sample Bulk Restock Batch</span>
              </Button>
            </div>
          </div>

          <div className="mt-5 rounded-2xl border border-[#E7E2DA] bg-slicko-cream/50 p-3 text-[11px] text-[#5C5752] dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#A6B2AC]">
            <p className="font-bold text-[#1C1917] dark:text-white">
              CSV Schema Columns:
            </p>
            <p className="mt-1 break-all font-mono text-[10px]">
              title,category_slug,brand_slug,sku,size,color_name,mrp,selling_price,stock
            </p>
          </div>
        </div>
      </div>

      {/* Full Catalog Matrix with Multi-Variant Edit + Dark-Store Badges */}
      <div className="overflow-hidden rounded-3xl border border-[#E7E2DA] bg-white shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
        <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[#E7E2DA] p-6 dark:border-slicko-oled-border">
          <div>
            <h2 className="font-display text-lg font-extrabold">
              Catalog &amp; Dark-Store Inventory Matrix
            </h2>
            <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
              Edit multi-variant pricing, stock, and 60-Min Bengaluru dark-store pods.
            </p>
          </div>
          <div className="flex flex-wrap items-center gap-2.5">
            <div className="relative">
              <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[#8A837C]" />
              <Input
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search SKU, title, brand..."
                className="h-9 w-56 pl-9 text-xs"
              />
            </div>
            <Button size="sm" onClick={onAddProduct}>
              <Plus className="h-4 w-4" />
              <span>Add Product</span>
            </Button>
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full min-w-[820px] text-left text-sm">
            <thead className="border-b border-[#E7E2DA] bg-slicko-cream/70 text-[11px] font-bold uppercase tracking-wider text-[#8A837C] dark:border-slicko-oled-border dark:bg-[#0F1614]">
              <tr>
                <th className="px-6 py-3.5">Product</th>
                <th className="px-4 py-3.5">Variants</th>
                <th className="px-4 py-3.5">Price / Auto-Discount</th>
                <th className="px-4 py-3.5">60-Min Dark Stores</th>
                <th className="px-4 py-3.5">Total Stock</th>
                <th className="px-6 py-3.5 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#E7E2DA] dark:divide-slicko-oled-border">
              {filteredProducts.map((product) => {
                const primary = product.variants[0];
                const totalStock = product.variants.reduce(
                  (sum, v) => sum + v.availableQty,
                  0
                );
                const disc = primary
                  ? computeDiscountPercent(primary.mrp, primary.sellingPrice)
                  : 0;
                const hubs =
                  product.darkStoreHubs && product.darkStoreHubs.length > 0
                    ? product.darkStoreHubs
                    : ["BLR-KRM-01", "BLR-IND-02"];

                return (
                  <tr
                    key={product.id}
                    className="transition hover:bg-slicko-cream/40 dark:hover:bg-[#1C2824]/40"
                  >
                    <td className="px-6 py-3.5">
                      <div className="flex items-center gap-3">
                        <img
                          src={product.imageUrl}
                          alt={product.title}
                          className="h-11 w-11 shrink-0 rounded-xl object-cover"
                        />
                        <div className="min-w-0">
                          <p className="truncate font-bold">{product.title}</p>
                          <p className="text-xs text-[#8A837C]">
                            {product.brandName} · {product.categoryName}
                          </p>
                        </div>
                      </div>
                    </td>
                    <td className="px-4 py-3.5">
                      <div className="flex flex-wrap gap-1">
                        {product.variants.slice(0, 3).map((v) => (
                          <span
                            key={v.id}
                            className="rounded-md border border-[#E7E2DA] bg-slicko-cream/60 px-1.5 py-0.5 font-mono text-[10px] font-semibold dark:border-slicko-oled-border dark:bg-[#0F1614]"
                          >
                            {v.size} ({v.availableQty})
                          </span>
                        ))}
                        {product.variants.length > 3 && (
                          <span className="text-[10px] font-bold text-[#8A837C]">
                            +{product.variants.length - 3}
                          </span>
                        )}
                      </div>
                    </td>
                    <td className="px-4 py-3.5">
                      {primary && (
                        <div className="flex items-center gap-2">
                          <span className="tabular-nums font-display font-extrabold">
                            {formatInr(primary.sellingPrice)}
                          </span>
                          <span className="tabular-nums text-xs text-[#8A837C] line-through">
                            {formatInr(primary.mrp)}
                          </span>
                          {disc > 0 && (
                            <Badge variant="emerald" className="tabular-nums text-[10px]">
                              {disc}% OFF
                            </Badge>
                          )}
                        </div>
                      )}
                    </td>
                    <td className="px-4 py-3.5">
                      <div className="flex flex-wrap gap-1">
                        {hubs.map((code) => (
                          <Badge key={code} variant="outline" className="font-mono text-[10px]">
                            {code}
                          </Badge>
                        ))}
                      </div>
                    </td>
                    <td className="px-4 py-3.5">
                      <Badge
                        variant={
                          totalStock <= 5
                            ? "amber"
                            : totalStock === 0
                              ? "rose"
                              : "emerald"
                        }
                        className="tabular-nums"
                      >
                        {totalStock} units
                      </Badge>
                    </td>
                    <td className="px-6 py-3.5 text-right">
                      <Button
                        type="button"
                        size="sm"
                        variant="outline"
                        onClick={() => onEditProduct(product)}
                      >
                        <Edit3 className="h-3.5 w-3.5" />
                        <span>Edit</span>
                      </Button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
