"use client";

import { use, useMemo } from "react";
import Link from "next/link";
import {
  ArrowRight,
  CheckCircle2,
  Coins,
  FileDown,
  MapPin,
  Package,
  Truck,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { CheckoutProgress } from "@/components/storefront/CheckoutProgress";
import { ScratchRewardCard } from "@/components/storefront/ScratchRewardCard";
import { downloadGstTaxInvoice } from "@/lib/gst-invoice";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { formatInr } from "@/lib/utils";

export default function CheckoutSuccessPage({
  params,
}: {
  params: Promise<{ orderNumber: string }>;
}) {
  const { orderNumber } = use(params);
  const { orders, pushToast } = useSlicko();

  const normalized = decodeURIComponent(orderNumber).startsWith("#")
    ? decodeURIComponent(orderNumber)
    : `#${decodeURIComponent(orderNumber)}`;

  const order = useMemo(
    () => orders.find((o) => o.orderNumber === normalized) ?? orders[0],
    [orders, normalized]
  );

  const cleanSlug = order.orderNumber.replace("#", "");
  const cashbackEarned = Math.max(20, Math.round(order.grandTotal * 0.02));

  return (
    <div className="mx-auto max-w-3xl space-y-6 px-4 py-8 sm:px-6">
      <CheckoutProgress currentStep={4} />

      <div className="overflow-hidden rounded-3xl border border-slicko-emerald/30 bg-white shadow-xl dark:border-slicko-oled-border dark:bg-slicko-oled-card">
        {/* Emerald Confirmation Header */}
        <div className="bg-gradient-to-br from-slicko-emerald to-[#094734] p-8 text-center text-white sm:p-10">
          <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-white/15 ring-8 ring-white/10">
            <CheckCircle2 className="h-9 w-9 text-[#A7F3D0]" />
          </div>
          <p className="mt-4 text-xs font-bold uppercase tracking-[0.18em] text-[#A7F3D0]">
            Order Confirmed
          </p>
          <h1 className="mt-1 font-display text-3xl font-extrabold sm:text-4xl">
            Thank you, {order.customerName}!
          </h1>
          <div className="mt-3 flex flex-wrap items-center justify-center gap-2">
            <span className="tabular-nums inline-flex items-center gap-2 rounded-full bg-black/20 px-4 py-1.5 font-mono text-sm font-bold">
              Order ID: {order.orderNumber}
            </span>
            <span className="tabular-nums inline-flex items-center gap-1.5 rounded-full bg-white/15 px-3.5 py-1.5 text-xs font-extrabold text-[#A7F3D0]">
              <Coins className="h-3.5 w-3.5" />+{formatInr(cashbackEarned)} VIP
              Cashback Earned
            </span>
          </div>
        </div>

        {/* Details Body */}
        <div className="space-y-6 p-6 sm:p-8">
          {/* Interactive Post-Order Scratch & Win Card */}
          <ScratchRewardCard
            orderNumber={order.orderNumber}
            alreadyClaimedInr={order.scratchRewardClaimedInr}
          />

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="rounded-2xl border border-[#E7E2DA] bg-slicko-cream/50 p-4 dark:border-slicko-oled-border dark:bg-[#0F1614]">
              <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slicko-emerald">
                <Truck className="h-4 w-4" />
                Estimated Delivery
              </div>
              <p className="mt-1.5 font-display text-base font-extrabold">
                {order.estimatedDeliveryLabel}
              </p>
              <p className="mt-0.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                {order.courierPartner} · Tracking {order.trackingNumber}
              </p>
            </div>

            <div className="rounded-2xl border border-[#E7E2DA] bg-slicko-cream/50 p-4 dark:border-slicko-oled-border dark:bg-[#0F1614]">
              <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slicko-emerald">
                <MapPin className="h-4 w-4" />
                Delivering To
              </div>
              <p className="mt-1.5 font-display text-base font-extrabold">
                Bengaluru {order.address.pinCode}
              </p>
              <p className="mt-0.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                {order.address.street}, {order.address.locality}
              </p>
            </div>
          </div>

          <div className="rounded-2xl border border-[#E7E2DA] p-4 dark:border-slicko-oled-border">
            <div className="flex flex-wrap items-center justify-between gap-2 text-sm">
              <span className="flex items-center gap-2 font-bold">
                <Package className="h-4 w-4 text-slicko-emerald" />
                Paid via {order.paymentMethod}
                {order.b2bGst && (
                  <Badge variant="sky">
                    B2B GSTIN · {order.b2bGst.gstin}
                  </Badge>
                )}
              </span>
              <span className="tabular-nums font-display text-lg font-extrabold text-slicko-emerald">
                {formatInr(order.grandTotal)}
              </span>
            </div>
          </div>

          <div className="flex flex-wrap items-center justify-center gap-3 pt-2">
            <Link href={`/account/orders/${cleanSlug}`}>
              <Button size="lg">
                Track This Order
                <ArrowRight className="h-4 w-4" />
              </Button>
            </Link>
            <Button
              type="button"
              size="lg"
              variant="secondary"
              onClick={() => {
                downloadGstTaxInvoice(order);
                pushToast({
                  title: "GST Tax Invoice Downloaded",
                  description: order.b2bGst
                    ? `B2B Input Tax Credit invoice saved (${order.b2bGst.gstin}).`
                    : `GST invoice for ${order.orderNumber} saved.`,
                  tone: "emerald",
                });
              }}
            >
              <FileDown className="h-4 w-4" />
              Download GST Invoice
            </Button>
            <Link href="/account/orders">
              <Button size="lg" variant="outline">
                View Orders →
              </Button>
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}
