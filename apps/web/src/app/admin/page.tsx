"use client";

import { useMemo, useState } from "react";
import Link from "next/link";
import {
  Activity,
  AlertTriangle,
  ArrowUpRight,
  Boxes,
  Flame,
  IndianRupee,
  Plus,
  RotateCcw,
  ShoppingCart,
  TicketPercent,
  TrendingUp,
  Truck,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { SalesOverviewChart } from "@/components/admin/SalesOverviewChart";
import { BengaluruDemandHeatmap } from "@/components/admin/BengaluruDemandHeatmap";
import { FlashDropScheduler } from "@/components/admin/FlashDropScheduler";
import { CouponBankOfferManager } from "@/components/admin/CouponBankOfferManager";
import { InventoryRestockCommand } from "@/components/admin/InventoryRestockCommand";
import { OrderFulfillmentBoard } from "@/components/admin/OrderFulfillmentBoard";
import { ProductEditorDrawer } from "@/components/admin/ProductEditorDrawer";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import type { Product } from "@/lib/types";
import { cn, formatInr } from "@/lib/utils";

type AdminTab = "pulse" | "orders" | "inventory" | "drops" | "promos";

export default function AdminDashboardPage() {
  const {
    adminMetrics,
    orders,
    products,
    coupons,
    flashDrops,
    adminRestockVariant,
  } = useSlicko();

  const [activeTab, setActiveTab] = useState<AdminTab>("pulse");
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [editingProduct, setEditingProduct] = useState<Product | null>(null);

  const lowStockSkus = useMemo(
    () =>
      products.flatMap((p) =>
        p.variants
          .filter((v) => v.availableQty <= 5)
          .map((v) => ({
            productId: p.id,
            variantId: v.id,
            productTitle: p.title,
            sku: v.sku,
            size: v.size,
            availableQty: v.availableQty,
          }))
      ),
    [products]
  );

  const pendingReturnsCount = useMemo(
    () => orders.filter((o) => o.status === "RETURN_REQUESTED").length,
    [orders]
  );

  const liveFlashDropsCount = useMemo(
    () => flashDrops.filter((d) => d.status === "LIVE").length,
    [flashDrops]
  );

  const activeCouponsCount = useMemo(
    () => coupons.filter((c) => c.isActive).length,
    [coupons]
  );

  const openAddDrawer = () => {
    setEditingProduct(null);
    setDrawerOpen(true);
  };

  const openEditDrawer = (product: Product) => {
    setEditingProduct(product);
    setDrawerOpen(true);
  };

  const kpiCards = [
    {
      label: "Total Revenue",
      value: formatInr(adminMetrics.totalRevenueInr),
      delta: "+14.2% today",
      Icon: IndianRupee,
      tone: "emerald" as const,
      targetTab: "pulse" as AdminTab,
    },
    {
      label: "Active Orders",
      value: `${adminMetrics.activeOrders}`,
      delta: "Bengaluru Hub live",
      Icon: ShoppingCart,
      tone: "sky" as const,
      targetTab: "orders" as AdminTab,
    },
    {
      label: "Conversion Rate",
      value: `${adminMetrics.conversionRatePercent.toFixed(2)}%`,
      delta: "+0.41% vs 7d avg",
      Icon: TrendingUp,
      tone: "emerald" as const,
      targetTab: "drops" as AdminTab,
    },
    {
      label: "Low Stock Alerts",
      value: `${lowStockSkus.length} SKUs`,
      delta: "Threshold ≤ 5 units",
      Icon: AlertTriangle,
      tone: (lowStockSkus.length > 0 ? "amber" : "emerald") as "amber" | "emerald",
      targetTab: "inventory" as AdminTab,
    },
    {
      label: "Refund Rate",
      value: `${adminMetrics.refundRatePercent.toFixed(2)}%`,
      delta:
        pendingReturnsCount > 0
          ? `${pendingReturnsCount} returns pending`
          : "All returns cleared",
      Icon: RotateCcw,
      tone: (pendingReturnsCount > 0 ? "rose" : "emerald") as "rose" | "emerald",
      targetTab: "orders" as AdminTab,
    },
  ];

  const workspaceTabs: Array<{
    id: AdminTab;
    label: string;
    Icon: typeof Activity;
    badge?: string;
    badgeTone?: "emerald" | "amber" | "rose" | "outline";
  }> = [
    { id: "pulse", label: "Live Pulse & Heatmap", Icon: Activity },
    {
      id: "orders",
      label: "Orders & Returns",
      Icon: Truck,
      badge: pendingReturnsCount > 0 ? `${pendingReturnsCount} returns` : `${orders.length}`,
      badgeTone: pendingReturnsCount > 0 ? "rose" : "outline",
    },
    {
      id: "inventory",
      label: "Inventory & CSV",
      Icon: Boxes,
      badge: `${lowStockSkus.length} low`,
      badgeTone: lowStockSkus.length > 0 ? "amber" : "emerald",
    },
    {
      id: "drops",
      label: "Flash Drops",
      Icon: Flame,
      badge: `${liveFlashDropsCount} live`,
      badgeTone: liveFlashDropsCount > 0 ? "emerald" : "outline",
    },
    {
      id: "promos",
      label: "Coupons & Banks",
      Icon: TicketPercent,
      badge: `${activeCouponsCount} active`,
      badgeTone: "emerald",
    },
  ];

  return (
    <div className="min-h-[calc(100vh-2.75rem)] bg-slicko-cream pb-16 dark:bg-slicko-oled-canvas">
      {/* SLICKO ADMIN Command Header */}
      <header className="sticky top-0 z-30 border-b border-[#E7E2DA] bg-white/90 backdrop-blur-xl dark:border-slicko-oled-border dark:bg-slicko-oled-card/90">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between gap-4 px-4 sm:px-6 lg:px-8">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-slicko-espresso text-base font-extrabold text-white">
              S
            </div>
            <div>
              <div className="flex items-center gap-2">
                <span className="font-display text-lg font-extrabold tracking-wide">
                  SLICKO ADMIN
                </span>
                <Badge variant="emerald">OPS &amp; GROWTH</Badge>
              </div>
              <p className="hidden text-xs text-[#5C5752] dark:text-[#A6B2AC] sm:block">
                Bengaluru Dark Stores · Flash Drops · Coupons · GST Fulfillment
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2.5">
            <Link href="/" className="hidden sm:block">
              <Button variant="outline" size="sm">
                <span>View Storefront</span>
                <ArrowUpRight className="h-3.5 w-3.5" />
              </Button>
            </Link>
            <Button size="sm" onClick={openAddDrawer}>
              <Plus className="h-4 w-4" />
              <span>Add Product</span>
            </Button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl space-y-6 px-4 pt-6 sm:px-6 lg:px-8">
        {/* 5-KPI Real-Time Strip */}
        <section className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
          {kpiCards.map(({ label, value, delta, Icon, tone, targetTab }) => (
            <button
              key={label}
              type="button"
              onClick={() => setActiveTab(targetTab)}
              className="group flex flex-col justify-between rounded-3xl border border-[#E7E2DA] bg-white p-5 text-left shadow-card transition hover:-translate-y-0.5 hover:border-slicko-emerald/45 dark:border-slicko-oled-border dark:bg-slicko-oled-card"
            >
              <div className="flex items-center justify-between gap-2">
                <p className="text-[11px] font-bold uppercase tracking-wider text-[#8A837C]">
                  {label}
                </p>
                <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
                  <Icon className="h-4 w-4" />
                </div>
              </div>
              <p className="tabular-nums mt-3 font-display text-2xl font-extrabold tracking-tight">
                {value}
              </p>
              <div className="mt-2.5">
                <Badge variant={tone}>{delta}</Badge>
              </div>
            </button>
          ))}
        </section>

        {/* Operations Suite Tab Switcher */}
        <nav
          aria-label="Admin operations modules"
          className="flex gap-2 overflow-x-auto pb-1"
        >
          {workspaceTabs.map(({ id, label, Icon, badge, badgeTone }) => {
            const active = activeTab === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => setActiveTab(id)}
                className={cn(
                  "inline-flex shrink-0 items-center gap-2 rounded-2xl border px-4 py-2.5 text-xs font-extrabold transition",
                  active
                    ? "border-slicko-emerald bg-slicko-emerald text-white shadow-sm"
                    : "border-[#E7E2DA] bg-white text-[#5C5752] hover:border-slicko-emerald/40 hover:text-[#1C1917] dark:border-slicko-oled-border dark:bg-slicko-oled-card dark:text-[#A6B2AC] dark:hover:text-white"
                )}
              >
                <Icon className="h-4 w-4" />
                <span>{label}</span>
                {badge && (
                  <span
                    className={cn(
                      "tabular-nums rounded-full px-2 py-0.5 text-[10px] font-bold",
                      active
                        ? "bg-white/20 text-white"
                        : badgeTone === "rose"
                          ? "bg-rose-500/15 text-rose-600 dark:text-rose-300"
                          : badgeTone === "amber"
                            ? "bg-amber-500/15 text-amber-700 dark:text-amber-300"
                            : "bg-slicko-emerald/15 text-slicko-emerald dark:text-[#6EE7B7]"
                    )}
                  >
                    {badge}
                  </span>
                )}
              </button>
            );
          })}
        </nav>

        {/* TAB 1: Live Revenue Pulse + Bengaluru PIN Heatmap + Actionable Watchlists */}
        {activeTab === "pulse" && (
          <div className="space-y-6">
            <section className="grid gap-6 lg:grid-cols-12">
              <div className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-7">
                <SalesOverviewChart
                  hourly={adminMetrics.hourlySalesSeries}
                  weekly={adminMetrics.weeklySalesSeries}
                  monthly={adminMetrics.monthlySalesSeries}
                />
              </div>

              <div className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-5">
                <BengaluruDemandHeatmap zones={adminMetrics.bengaluruDemandZones} />
              </div>
            </section>

            {/* Quick-Action Command Row: Low-Stock Inline Restock + Live Drops & Returns Summary */}
            <section className="grid gap-6 lg:grid-cols-12">
              <div className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-7">
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2 font-display text-base font-extrabold">
                    <AlertTriangle className="h-5 w-5 text-amber-500" />
                    Quick Restock Watchlist (≤ 5 Units)
                  </div>
                  <button
                    type="button"
                    onClick={() => setActiveTab("inventory")}
                    className="text-xs font-bold text-slicko-emerald hover:underline"
                  >
                    Open Full Inventory →
                  </button>
                </div>

                <div className="mt-4 space-y-2.5">
                  {lowStockSkus.slice(0, 4).map((item) => (
                    <div
                      key={item.sku}
                      className="flex flex-wrap items-center justify-between gap-2 rounded-2xl border border-[#E7E2DA] bg-slicko-cream/50 px-3.5 py-2.5 text-xs dark:border-slicko-oled-border dark:bg-[#0F1614]"
                    >
                      <div className="min-w-0">
                        <p className="truncate font-bold">{item.productTitle}</p>
                        <p className="font-mono text-[11px] text-[#8A837C]">
                          {item.sku} · {item.size}
                        </p>
                      </div>
                      <div className="flex items-center gap-2">
                        <Badge
                          variant={item.availableQty === 0 ? "rose" : "amber"}
                          className="tabular-nums"
                        >
                          {item.availableQty} left
                        </Badge>
                        <Button
                          type="button"
                          size="sm"
                          onClick={() =>
                            void adminRestockVariant(
                              item.productId,
                              item.variantId,
                              15
                            )
                          }
                        >
                          +15 Restock
                        </Button>
                      </div>
                    </div>
                  ))}
                  {lowStockSkus.length === 0 && (
                    <p className="rounded-2xl bg-slicko-emerald-soft/50 p-4 text-xs font-semibold text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
                      All Bengaluru dark-store SKUs are stocked above the 5-unit safety buffer.
                    </p>
                  )}
                </div>
              </div>

              <div className="flex flex-col justify-between rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-5">
                <div>
                  <h3 className="font-display text-base font-extrabold">
                    Merchandising &amp; Ops Shortcuts
                  </h3>
                  <p className="mt-0.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                    Jump directly into live growth campaigns and customer escalations.
                  </p>

                  <div className="mt-4 space-y-2.5">
                    <button
                      type="button"
                      onClick={() => setActiveTab("orders")}
                      className="flex w-full items-center justify-between rounded-2xl border border-[#E7E2DA] bg-slicko-cream/40 px-4 py-3 text-left text-xs transition hover:border-slicko-emerald dark:border-slicko-oled-border dark:bg-[#0F1614]"
                    >
                      <div>
                        <p className="font-extrabold">Return &amp; Refund Approval Queue</p>
                        <p className="text-[#8A837C]">
                          Approve UPI/Card refunds or Instant Slicko Cash
                        </p>
                      </div>
                      <Badge variant={pendingReturnsCount > 0 ? "rose" : "emerald"}>
                        {pendingReturnsCount} pending
                      </Badge>
                    </button>

                    <button
                      type="button"
                      onClick={() => setActiveTab("drops")}
                      className="flex w-full items-center justify-between rounded-2xl border border-[#E7E2DA] bg-slicko-cream/40 px-4 py-3 text-left text-xs transition hover:border-slicko-emerald dark:border-slicko-oled-border dark:bg-[#0F1614]"
                    >
                      <div>
                        <p className="font-extrabold">Flash Drop &amp; Deal Scheduler</p>
                        <p className="text-[#8A837C]">
                          Auto-publish timed countdown banners to Web &amp; Mobile
                        </p>
                      </div>
                      <Badge variant="emerald">{liveFlashDropsCount} live</Badge>
                    </button>

                    <button
                      type="button"
                      onClick={() => setActiveTab("promos")}
                      className="flex w-full items-center justify-between rounded-2xl border border-[#E7E2DA] bg-slicko-cream/40 px-4 py-3 text-left text-xs transition hover:border-slicko-emerald dark:border-slicko-oled-border dark:bg-[#0F1614]"
                    >
                      <div>
                        <p className="font-extrabold">One-Click Coupon &amp; Bank Offers</p>
                        <p className="text-[#8A837C]">
                          Manage SLICKO10, FIRST200, UPI50 &amp; HDFC/ICICI cards
                        </p>
                      </div>
                      <Badge variant="emerald">{activeCouponsCount} active</Badge>
                    </button>
                  </div>
                </div>
              </div>
            </section>
          </div>
        )}

        {/* TAB 2: Order Fulfillment & Return Approval Queue */}
        {activeTab === "orders" && <OrderFulfillmentBoard />}

        {/* TAB 3: Smart Inventory, Inline Restock & Bulk CSV Command */}
        {activeTab === "inventory" && (
          <InventoryRestockCommand
            onEditProduct={openEditDrawer}
            onAddProduct={openAddDrawer}
          />
        )}

        {/* TAB 4: Flash Drop & Deal Scheduler */}
        {activeTab === "drops" && <FlashDropScheduler />}

        {/* TAB 5: One-Click Coupon & Bank Offer Manager */}
        {activeTab === "promos" && <CouponBankOfferManager />}
      </main>

      <ProductEditorDrawer
        open={drawerOpen}
        editingProduct={editingProduct}
        onClose={() => setDrawerOpen(false)}
      />
    </div>
  );
}
