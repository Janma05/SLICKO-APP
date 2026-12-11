"use client";

import React from "react";
import Link from "next/link";
import {
  ArrowUpRight,
  Award,
  Box,
  CheckCircle2,
  Plus,
  Store,
  TrendingUp,
  Zap,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Button } from "@/components/ui/button";
import { formatInr } from "@/lib/utils";

export default function SellerPortalPage() {
  const { products, darkStores, adminRestockVariant, pushToast } = useSlicko();

  const totalUnits = products.reduce(
    (sum, p) => sum + p.variants.reduce((vSum, v) => vSum + v.availableQty, 0),
    0
  );
  const lowStockSkus = products.filter((p) =>
    p.variants.some((v) => v.availableQty <= 5)
  );

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-[#C59B27]">
            <Store className="h-4 w-4" />
            Verified Partner · Silk &amp; Lifestyle Guild Bengaluru
          </span>
          <h1 className="mt-1 font-display text-3xl font-extrabold">
            Slicko Seller Portal
          </h1>
          <p className="mt-1 text-sm text-[#6E5258] dark:text-[#C8B5BC]">
            Monitor Multi-Seller Buy Box win rate, 60-Min dark-store stock allocation, and payout settlements.
          </p>
        </div>
        <Link
          href="/admin"
          className="inline-flex min-h-[44px] items-center gap-1.5 rounded-full bg-[#6E1A2B] px-5 text-xs font-extrabold text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
        >
          Open Operations Admin <ArrowUpRight className="h-4 w-4" />
        </Link>
      </div>

      {/* KPI Strip */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {[
          {
            label: "Buy Box Win Rate",
            value: "91.4%",
            sub: "Ranked #1 in Royal Ethnic & Luxe",
            icon: Award,
          },
          {
            label: "Active Hub Inventory",
            value: `${totalUnits.toLocaleString("en-IN")} units`,
            sub: `${products.length} listed catalog SKUs`,
            icon: Box,
          },
          {
            label: "60-Min SLA Compliance",
            value: "98.6%",
            sub: "Across 4 Bengaluru dark stores",
            icon: Zap,
          },
          {
            label: "Next UPI Settlement",
            value: formatInr(284500),
            sub: "Scheduled Tomorrow, 10:00 AM",
            icon: TrendingUp,
          },
        ].map((kpi) => {
          const Icon = kpi.icon;
          return (
            <div key={kpi.label} className="slicko-glass rounded-2xl p-5 shadow-sm">
              <div className="flex items-center justify-between">
                <span className="text-xs font-bold text-[#6E5258] dark:text-[#C8B5BC]">
                  {kpi.label}
                </span>
                <Icon className="h-4 w-4 text-[#C59B27]" />
              </div>
              <p className="tabular-nums mt-2 font-display text-2xl font-extrabold">
                {kpi.value}
              </p>
              <p className="mt-1 text-[11px] text-[#0F6B4E] dark:text-[#6EE7B7]">
                {kpi.sub}
              </p>
            </div>
          );
        })}
      </div>

      {/* Bengaluru Dark Store Hubs + Live SKU Restock Table */}
      <div className="grid gap-6 lg:grid-cols-12">
        <section className="slicko-glass rounded-3xl p-6 shadow-sm lg:col-span-4">
          <h2 className="font-display text-lg font-extrabold">
            Bengaluru Dark-Store Allocations
          </h2>
          <div className="mt-4 space-y-3">
            {darkStores.map((hub) => (
              <div
                key={hub.code}
                className="rounded-2xl border border-[rgba(197,155,39,0.28)] bg-white/85 p-3.5 dark:bg-[#241219]"
              >
                <div className="flex items-center justify-between">
                  <span className="font-display text-sm font-extrabold">
                    {hub.name}
                  </span>
                  <span className="tabular-nums rounded-full bg-[#E6F4EE] px-2.5 py-0.5 text-[10px] font-extrabold text-[#0F6B4E] dark:bg-[#0C2E22] dark:text-[#6EE7B7]">
                    ~{hub.expressSlaMins}m ETA
                  </span>
                </div>
                <p className="tabular-nums mt-1 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                  Code: {hub.code} · PIN {hub.pinCode} · Capacity {hub.capacityPercent}%
                </p>
              </div>
            ))}
          </div>
        </section>

        <section className="slicko-glass rounded-3xl p-6 shadow-sm lg:col-span-8">
          <div className="flex items-center justify-between gap-2">
            <div>
              <h2 className="font-display text-lg font-extrabold">
                Live Catalog &amp; 1-Tap Dark-Store Restock
              </h2>
              <p className="text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                {lowStockSkus.length} SKUs nearing low-stock threshold
              </p>
            </div>
          </div>

          <div className="mt-4 space-y-2.5">
            {products.slice(0, 8).map((p) => {
              const v = p.variants[0];
              return (
                <div
                  key={p.slug}
                  className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-[rgba(197,155,39,0.25)] bg-white/85 p-3 dark:bg-[#241219]"
                >
                  <div className="flex items-center gap-3">
                    <img
                      src={p.imageUrl}
                      alt={p.title}
                      className="h-12 w-12 rounded-xl object-cover"
                    />
                    <div>
                      <p className="text-sm font-bold">{p.title}</p>
                      <p className="tabular-nums text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                        SKU {v.sku} · {formatInr(v.sellingPrice)} ·{" "}
                        <span className="font-extrabold text-[#0F6B4E] dark:text-[#6EE7B7]">
                          {v.availableQty} in stock
                        </span>
                      </p>
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="hidden items-center gap-1 text-[11px] font-bold text-[#0F6B4E] sm:inline-flex">
                      <CheckCircle2 className="h-3.5 w-3.5" /> Buy Box Won
                    </span>
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={async () => {
                        await adminRestockVariant(p.id, v.id, 10);
                        pushToast({
                          title: `Restocked +10 units`,
                          description: `${p.title} synced across Bengaluru Express dark stores.`,
                          tone: "emerald",
                        });
                      }}
                      className="min-h-[38px]"
                    >
                      <Plus className="h-3.5 w-3.5" /> +10 Stock
                    </Button>
                  </div>
                </div>
              );
            })}
          </div>
        </section>
      </div>
    </div>
  );
}
