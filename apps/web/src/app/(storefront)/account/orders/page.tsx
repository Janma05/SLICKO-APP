"use client";

import { useState } from "react";
import Link from "next/link";
import {
  ArrowRight,
  FileDown,
  Package,
  RefreshCcw,
  RotateCcw,
  Truck,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { SelfServeReturnModal } from "@/components/storefront/SelfServeReturnModal";
import { downloadGstTaxInvoice } from "@/lib/gst-invoice";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import type { OrderRecord, OrderStatus } from "@/lib/types";
import { formatInr } from "@/lib/utils";

function statusBadgeVariant(status: OrderStatus) {
  if (status === "DELIVERED" || status === "REFUNDED") return "emerald" as const;
  if (status === "SHIPPED" || status === "OUT_FOR_DELIVERY") return "amber" as const;
  if (status === "CANCELLED" || status === "RETURN_REQUESTED") return "rose" as const;
  return "sky" as const;
}

export default function OrdersListPage() {
  const { orders, pushToast } = useSlicko();
  const [returnTarget, setReturnTarget] = useState<{
    order: OrderRecord;
    mode: "EXCHANGE" | "RETURN";
  } | null>(null);

  return (
    <div className="mx-auto max-w-6xl space-y-6 px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="font-display text-3xl font-extrabold tracking-tight">
            My Orders &amp; Self-Serve Returns
          </h1>
          <p className="mt-1 text-sm text-[#5C5752] dark:text-[#A6B2AC]">
            Live status synced in real time with Slicko Operations Admin · 30-second exchanges &amp; GST invoices.
          </p>
        </div>
        <Link href="/shop">
          <Button variant="outline">Shop More Drops</Button>
        </Link>
      </div>

      <div className="space-y-4">
        {orders.map((order) => {
          const cleanId = order.orderNumber.replace("#", "");
          const eligibleForReturn =
            order.status === "DELIVERED" || order.status === "OUT_FOR_DELIVERY";
          return (
            <div
              key={order.orderNumber}
              className="rounded-3xl border border-[#E7E2DA] bg-white p-5 shadow-card transition hover:border-slicko-emerald/40 dark:border-slicko-oled-border dark:bg-slicko-oled-card sm:p-6"
            >
              <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[#E7E2DA] pb-4 dark:border-slicko-oled-border">
                <div className="flex flex-wrap items-center gap-3">
                  <span className="tabular-nums font-mono text-base font-extrabold text-slicko-emerald">
                    {order.orderNumber}
                  </span>
                  <Badge variant={statusBadgeVariant(order.status)}>
                    {order.status.replaceAll("_", " ")}
                  </Badge>
                  {order.b2bGst && (
                    <Badge variant="sky">
                      B2B GST · {order.b2bGst.gstin.slice(0, 6)}...
                    </Badge>
                  )}
                  <span className="text-xs text-[#8A837C]">{order.createdAt}</span>
                </div>
                <div className="flex flex-wrap items-center gap-2.5">
                  <span className="tabular-nums mr-1 font-display text-lg font-extrabold">
                    {formatInr(order.grandTotal)}
                  </span>
                  <Button
                    type="button"
                    size="sm"
                    variant="outline"
                    onClick={() => {
                      downloadGstTaxInvoice(order);
                      pushToast({
                        title: "GST Tax Invoice Downloaded",
                        description: `Saved invoice for ${order.orderNumber}.`,
                        tone: "emerald",
                      });
                    }}
                  >
                    <FileDown className="h-3.5 w-3.5" />
                    GST Invoice
                  </Button>
                  <Link href={`/account/orders/${cleanId}`}>
                    <Button size="sm">
                      Track Order <ArrowRight className="h-3.5 w-3.5" />
                    </Button>
                  </Link>
                </div>
              </div>

              <div className="mt-4 flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
                <div className="flex flex-wrap items-center gap-3">
                  {order.items.map((item) => (
                    <div
                      key={`${order.orderNumber}-${item.sku}`}
                      className="flex items-center gap-3 rounded-2xl bg-slicko-cream/60 p-2 pr-3.5 dark:bg-[#0F1614]"
                    >
                      <img
                        src={item.imageUrl}
                        alt={item.productTitle}
                        className="h-12 w-12 rounded-xl object-cover"
                      />
                      <div className="text-xs">
                        <p className="font-bold">{item.productTitle}</p>
                        <p className="text-[#8A837C]">
                          {item.size} × {item.quantity}
                        </p>
                      </div>
                    </div>
                  ))}
                </div>

                <div className="flex flex-wrap items-center gap-2">
                  <div className="mr-2 flex items-center gap-1.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                    <Truck className="h-4 w-4 text-slicko-emerald" />
                    <span>{order.estimatedDeliveryLabel}</span>
                  </div>

                  {eligibleForReturn && (
                    <>
                      <Button
                        type="button"
                        size="sm"
                        variant="secondary"
                        onClick={() =>
                          setReturnTarget({ order, mode: "EXCHANGE" })
                        }
                      >
                        <RefreshCcw className="h-3.5 w-3.5" />
                        Exchange Size
                      </Button>
                      <Button
                        type="button"
                        size="sm"
                        variant="outline"
                        onClick={() =>
                          setReturnTarget({ order, mode: "RETURN" })
                        }
                      >
                        <RotateCcw className="h-3.5 w-3.5" />
                        Return Item
                      </Button>
                    </>
                  )}
                </div>
              </div>
            </div>
          );
        })}

        {orders.length === 0 && (
          <div className="rounded-3xl border border-[#E7E2DA] bg-white p-12 text-center dark:border-slicko-oled-border dark:bg-slicko-oled-card">
            <Package className="mx-auto h-8 w-8 text-slicko-emerald" />
            <p className="mt-3 font-display text-xl font-bold">No orders yet</p>
          </div>
        )}
      </div>

      {returnTarget && (
        <SelfServeReturnModal
          order={returnTarget.order}
          initialMode={returnTarget.mode}
          onClose={() => setReturnTarget(null)}
        />
      )}
    </div>
  );
}
