"use client";

import { use, useMemo, useState } from "react";
import Link from "next/link";
import {
  ArrowLeft,
  CalendarClock,
  Check,
  CheckCircle2,
  FileDown,
  KeyRound,
  MapPin,
  Navigation,
  Package,
  RefreshCcw,
  RotateCcw,
  ShieldCheck,
  Truck,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { SelfServeReturnModal } from "@/components/storefront/SelfServeReturnModal";
import { downloadGstTaxInvoice } from "@/lib/gst-invoice";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import type { OrderStatus } from "@/lib/types";
import { cn, formatInr } from "@/lib/utils";

const STAGES: Array<{ key: OrderStatus; label: string; sub: string }> = [
  { key: "PROCESSING", label: "Processing", sub: "Packed at Hub" },
  { key: "SHIPPED", label: "Shipped", sub: "In Transit" },
  { key: "OUT_FOR_DELIVERY", label: "Out for Delivery", sub: "Rider En Route" },
  { key: "DELIVERED", label: "Delivered", sub: "OTP Verified" },
];

const STAGE_INDEX: Record<OrderStatus, number> = {
  PENDING_PAYMENT: 0,
  PROCESSING: 0,
  SHIPPED: 1,
  OUT_FOR_DELIVERY: 2,
  DELIVERED: 3,
  RETURN_REQUESTED: 3,
  REFUNDED: 3,
  CANCELLED: -1,
};

const RESCHEDULE_SLOTS = [
  "Today, 7:00 PM – 9:00 PM (Evening Express)",
  "Tomorrow, 9:00 AM – 12:00 PM (Morning Slot)",
  "Tomorrow, 2:00 PM – 5:00 PM (Afternoon Slot)",
];

const OPEN_BOX_CHECKS = [
  {
    id: "seal",
    title: "Verify Brand Tamper-Evident Security Seal",
    desc: "Inspect outer Slicko box and manufacturer seal before sharing OTP.",
  },
  {
    id: "serial",
    title: "Match Product Model, Color & Serial / IMEI",
    desc: "Confirm exact SKU, variant size, and serial number against invoice.",
  },
  {
    id: "physical",
    title: "Check Physical Condition & In-Box Accessories",
    desc: "Ensure zero transit damage and all cables / manuals are present.",
  },
  {
    id: "otp",
    title: "Share 4-Digit Delivery OTP Only After Approval",
    desc: "Rider marks handover complete once you verify the checklist.",
  },
];

export default function OrderTrackingDetailPage({
  params,
}: {
  params: Promise<{ orderNumber: string }>;
}) {
  const { orderNumber } = use(params);
  const { orders, rescheduleOrderDelivery, pushToast } = useSlicko();
  const [returnModalMode, setReturnModalMode] = useState<
    null | "EXCHANGE" | "RETURN"
  >(null);
  const [selectedSlot, setSelectedSlot] = useState<string>(RESCHEDULE_SLOTS[0]);
  const [showSlotPicker, setShowSlotPicker] = useState(false);
  const [checkedItems, setCheckedItems] = useState<Record<string, boolean>>({
    seal: true,
  });

  const decoded = decodeURIComponent(orderNumber);
  const normalized = decoded.startsWith("#") ? decoded : `#${decoded}`;

  const order = useMemo(
    () => orders.find((o) => o.orderNumber === normalized) ?? orders[0],
    [orders, normalized]
  );

  const activeStageIdx = STAGE_INDEX[order.status] ?? 0;
  const isHighValueOpenBox =
    order.grandTotal >= 1400 ||
    order.items.some((i) =>
      /sony|apple|marshall|watch|headphone|speaker|airpods/i.test(i.productTitle)
    );
  const completedChecks = Object.values(checkedItems).filter(Boolean).length;

  return (
    <div className="mx-auto max-w-5xl space-y-6 px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <Link
          href="/account/orders"
          className="inline-flex items-center gap-1.5 text-xs font-bold text-slicko-emerald hover:underline"
        >
          <ArrowLeft className="h-3.5 w-3.5" /> Back to My Orders
        </Link>

        <div className="flex flex-wrap items-center gap-2">
          <Button
            type="button"
            size="sm"
            variant="outline"
            onClick={() => {
              downloadGstTaxInvoice(order);
              pushToast({
                title: "GST Tax Invoice Downloaded",
                description: order.b2bGst
                  ? `B2B GSTIN (${order.b2bGst.gstin}) invoice saved.`
                  : `Retail GST invoice for ${order.orderNumber} saved.`,
                tone: "emerald",
              });
            }}
          >
            <FileDown className="h-3.5 w-3.5" />
            Download GST Invoice
          </Button>
          {order.status !== "CANCELLED" && (
            <>
              <Button
                type="button"
                size="sm"
                variant="secondary"
                onClick={() => setReturnModalMode("EXCHANGE")}
              >
                <RefreshCcw className="h-3.5 w-3.5" />
                Exchange Size
              </Button>
              <Button
                type="button"
                size="sm"
                variant="outline"
                onClick={() => setReturnModalMode("RETURN")}
              >
                <RotateCcw className="h-3.5 w-3.5" />
                Return Item
              </Button>
            </>
          )}
        </div>
      </div>

      {/* Live 4-Stage Horizontal Stepper Card */}
      <section className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card sm:p-8">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div>
            <div className="flex flex-wrap items-center gap-2.5">
              <h1 className="tabular-nums font-display text-2xl font-extrabold sm:text-3xl">
                Order {order.orderNumber}
              </h1>
              <Badge
                variant={
                  order.status === "DELIVERED" || order.status === "REFUNDED"
                    ? "emerald"
                    : order.status === "CANCELLED" ||
                        order.status === "RETURN_REQUESTED"
                      ? "rose"
                      : "amber"
                }
              >
                {order.status.replaceAll("_", " ")}
              </Badge>
              {order.b2bGst && (
                <Badge variant="sky">
                  B2B ITC · {order.b2bGst.isInterState ? "IGST 18%" : "CGST+SGST"}
                </Badge>
              )}
            </div>
            <p className="mt-1 text-sm text-[#5C5752] dark:text-[#A6B2AC]">
              {order.courierPartner} · Tracking{" "}
              <span className="font-mono font-bold">{order.trackingNumber}</span>
            </p>
          </div>

          <div className="flex items-center gap-2 rounded-2xl border border-slicko-emerald/25 bg-slicko-emerald-soft px-4 py-2.5 text-xs font-bold text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
            <KeyRound className="h-4 w-4" />
            <span>Delivery OTP:</span>
            <span className="tabular-nums font-mono text-base font-extrabold">
              {order.deliveryOtp}
            </span>
          </div>
        </div>

        {/* 4-Stage Horizontal Stepper */}
        {order.status === "CANCELLED" ? (
          <div className="mt-8 rounded-2xl bg-status-rose-bg p-4 text-sm font-bold text-status-rose-fg dark:bg-[#341118] dark:text-[#FDA4AF]">
            This order was cancelled. Any prepaid amount has been refunded to your original payment method.
          </div>
        ) : (
          <div className="mt-8">
            <div className="grid grid-cols-4 gap-2">
              {STAGES.map((stage, idx) => {
                const completed =
                  idx < activeStageIdx ||
                  order.status === "DELIVERED" ||
                  order.status === "RETURN_REQUESTED" ||
                  order.status === "REFUNDED";
                const current =
                  idx === activeStageIdx &&
                  order.status !== "DELIVERED" &&
                  order.status !== "RETURN_REQUESTED" &&
                  order.status !== "REFUNDED";
                return (
                  <div
                    key={stage.key}
                    className="relative flex flex-col items-center text-center"
                  >
                    {idx < STAGES.length - 1 && (
                      <div
                        className={cn(
                          "absolute left-1/2 top-4 h-1 w-full -translate-y-1/2",
                          idx < activeStageIdx
                            ? "bg-slicko-emerald"
                            : "bg-[#E7E2DA] dark:bg-slicko-oled-border"
                        )}
                      />
                    )}
                    <div
                      className={cn(
                        "relative z-10 flex h-9 w-9 items-center justify-center rounded-full text-xs font-extrabold transition-all",
                        completed && "bg-slicko-emerald text-white",
                        current &&
                          "bg-slicko-emerald text-white ring-4 ring-slicko-emerald/25",
                        !completed &&
                          !current &&
                          "border-2 border-[#E7E2DA] bg-white text-[#8A837C] dark:border-slicko-oled-border dark:bg-slicko-oled-card"
                      )}
                    >
                      {completed ? <Check className="h-4 w-4" /> : idx + 1}
                    </div>
                    <p
                      className={cn(
                        "mt-2.5 text-xs font-bold",
                        completed || current
                          ? "text-[#1C1917] dark:text-white"
                          : "text-[#8A837C]"
                      )}
                    >
                      {stage.label}
                    </p>
                    <p className="hidden text-[11px] text-[#8A837C] sm:block">
                      {stage.sub}
                    </p>
                  </div>
                );
              })}
            </div>
          </div>
        )}

        {/* Bengaluru Live Hub Route Card + Interactive Dark-Store-to-Doorstep Map + 1-Tap Reschedule */}
        <div className="mt-7 rounded-2xl border border-[rgba(197,155,39,0.35)] bg-[#FDF8F5]/80 p-4 dark:border-[rgba(226,184,75,0.28)] dark:bg-[#14090D]">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]">
                <Navigation className="h-5 w-5" />
              </div>
              <div>
                <p className="text-xs font-extrabold text-[#3A1D24] dark:text-[#F8EFEA]">
                  Bengaluru Hyperlocal Route · Hub BLR-JYN → {order.address.locality} (
                  {order.address.pinCode})
                </p>
                <p className="mt-0.5 text-xs text-[#0F6B4E] dark:text-[#6EE7B7]">
                  Active ETA: {order.estimatedDeliveryLabel} · Live GPS Telemetry Active
                </p>
              </div>
            </div>

            {order.status !== "DELIVERED" && order.status !== "CANCELLED" && (
              <Button
                type="button"
                size="sm"
                variant="outline"
                onClick={() => setShowSlotPicker((prev) => !prev)}
              >
                <CalendarClock className="h-3.5 w-3.5 text-[#6E1A2B] dark:text-[#E2B84B]" />
                {showSlotPicker ? "Hide Slots" : "Reschedule Delivery Slot"}
              </Button>
            )}
          </div>

          {/* Interactive Bengaluru Dark-Store-to-Doorstep Vector Map */}
          <div className="relative mt-4 overflow-hidden rounded-2xl border border-[rgba(197,155,39,0.28)] bg-gradient-to-br from-[#F9EBEE] via-[#FDF8F5] to-[#E6F4EE] p-4 dark:from-[#241219] dark:via-[#14090D] dark:to-[#0C2E22]">
            <svg
              viewBox="0 0 640 160"
              className="h-36 w-full"
              aria-label="Bengaluru Dark-Store to Doorstep live route map"
            >
              {/* Subtle Bengaluru road grid */}
              <g stroke="currentColor" strokeOpacity="0.12" strokeWidth="1">
                <line x1="0" y1="40" x2="640" y2="40" />
                <line x1="0" y1="80" x2="640" y2="80" />
                <line x1="0" y1="120" x2="640" y2="120" />
                <line x1="120" y1="0" x2="120" y2="160" />
                <line x1="280" y1="0" x2="280" y2="160" />
                <line x1="440" y1="0" x2="440" y2="160" />
              </g>
              {/* Route curve */}
              <path
                d="M 65 112 C 180 112, 220 42, 340 58 C 440 72, 485 104, 575 48"
                fill="none"
                stroke="#C59B27"
                strokeWidth="4"
                strokeDasharray="8 6"
                strokeLinecap="round"
              />
              <path
                d="M 65 112 C 180 112, 220 42, 340 58"
                fill="none"
                stroke="#0F6B4E"
                strokeWidth="4.5"
                strokeLinecap="round"
              />
              {/* Origin: Dark Store Hub */}
              <circle cx="65" cy="112" r="10" fill="#6E1A2B" />
              <circle cx="65" cy="112" r="4" fill="#F8E09B" />
              <text x="42" y="140" fontSize="11" fontWeight="700" fill="currentColor">
                Hub BLR-JYN
              </text>
              {/* Live Rider Position */}
              <circle cx="340" cy="58" r="14" fill="#0F6B4E" fillOpacity="0.22" />
              <circle cx="340" cy="58" r="8" fill="#0F6B4E" />
              <text x="296" y="34" fontSize="11" fontWeight="800" fill="#0F6B4E">
                Rider 1.4 km away
              </text>
              {/* Destination: Doorstep */}
              <circle cx="575" cy="48" r="10" fill="#C59B27" />
              <circle cx="575" cy="48" r="4" fill="#14090D" />
              <text x="512" y="80" fontSize="11" fontWeight="700" fill="currentColor">
                {order.address.locality} ({order.address.pinCode})
              </text>
            </svg>
          </div>

          {showSlotPicker && (
            <div className="mt-4 space-y-2.5 border-t border-[#E7E2DA] pt-3.5 dark:border-slicko-oled-border">
              <p className="text-[11px] font-bold uppercase tracking-wider text-[#8A837C]">
                Pick a Convenient Bengaluru Handover Window
              </p>
              <div className="grid gap-2 sm:grid-cols-3">
                {RESCHEDULE_SLOTS.map((slot) => (
                  <button
                    key={slot}
                    type="button"
                    onClick={() => setSelectedSlot(slot)}
                    className={cn(
                      "rounded-xl border p-2.5 text-left text-xs font-semibold transition",
                      selectedSlot === slot
                        ? "border-slicko-emerald bg-slicko-emerald text-white"
                        : "border-[#E7E2DA] bg-white dark:border-slicko-oled-border dark:bg-slicko-oled-card"
                    )}
                  >
                    {slot}
                  </button>
                ))}
              </div>
              <div className="flex justify-end">
                <Button
                  type="button"
                  size="sm"
                  onClick={() => {
                    rescheduleOrderDelivery(order.orderNumber, selectedSlot);
                    setShowSlotPicker(false);
                  }}
                >
                  Confirm New Slot
                </Button>
              </div>
            </div>
          )}
        </div>
      </section>

      {/* Open-Box Inspection Checklist for High-Value Electronics */}
      {isHighValueOpenBox && (
        <section className="rounded-3xl border border-slicko-emerald/30 bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-2.5">
              <div className="flex h-10 w-10 items-center justify-center rounded-2xl bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
                <ShieldCheck className="h-5 w-5" />
              </div>
              <div>
                <h2 className="font-display text-base font-extrabold">
                  Open-Box Handover Inspection Checklist
                </h2>
                <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                  High-value protection enabled · Inspect your item with the rider before sharing OTP{" "}
                  <span className="font-mono font-bold text-slicko-emerald">
                    {order.deliveryOtp}
                  </span>
                </p>
              </div>
            </div>
            <Badge variant={completedChecks === OPEN_BOX_CHECKS.length ? "emerald" : "amber"}>
              {completedChecks}/{OPEN_BOX_CHECKS.length} Verified
            </Badge>
          </div>

          <div className="mt-4 grid gap-2.5 sm:grid-cols-2">
            {OPEN_BOX_CHECKS.map((item) => {
              const isChecked = Boolean(checkedItems[item.id]);
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() =>
                    setCheckedItems((prev) => ({
                      ...prev,
                      [item.id]: !prev[item.id],
                    }))
                  }
                  className={cn(
                    "flex items-start gap-3 rounded-2xl border p-3.5 text-left transition",
                    isChecked
                      ? "border-slicko-emerald bg-slicko-emerald-soft/50 dark:bg-[#132E25]/60"
                      : "border-[#E7E2DA] bg-slicko-cream/30 hover:border-slicko-emerald/40 dark:border-slicko-oled-border dark:bg-[#0F1614]"
                  )}
                >
                  <CheckCircle2
                    className={cn(
                      "mt-0.5 h-4 w-4 shrink-0",
                      isChecked ? "text-slicko-emerald" : "text-[#A6A09A]"
                    )}
                  />
                  <div>
                    <p className="text-xs font-extrabold">{item.title}</p>
                    <p className="mt-0.5 text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
                      {item.desc}
                    </p>
                  </div>
                </button>
              );
            })}
          </div>
        </section>
      )}

      {/* Timeline + Items & Payment Breakdown */}
      <div className="grid gap-6 lg:grid-cols-12">
        <section className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-7">
          <div className="flex items-center gap-2 font-display text-base font-extrabold">
            <Truck className="h-5 w-5 text-slicko-emerald" />
            Immutable Shipment Timeline
          </div>

          <ol className="mt-5 space-y-5 border-l-2 border-slicko-emerald/30 pl-5">
            {[...order.timeline].reverse().map((ev) => (
              <li key={ev.id} className="relative">
                <span className="absolute -left-[27px] top-1 h-3 w-3 rounded-full bg-slicko-emerald ring-4 ring-white dark:ring-slicko-oled-card" />
                <div className="flex items-center justify-between gap-2">
                  <p className="text-sm font-bold">{ev.title}</p>
                  <span className="tabular-nums text-xs text-[#8A837C]">
                    {ev.occurredAt}
                  </span>
                </div>
                <p className="mt-0.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                  {ev.note}
                </p>
                <p className="mt-0.5 text-[11px] font-semibold text-slicko-emerald">
                  {ev.location}
                </p>
              </li>
            ))}
          </ol>
        </section>

        <section className="space-y-5 rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-5">
          <div className="flex items-center gap-2 font-display text-base font-extrabold">
            <Package className="h-5 w-5 text-slicko-emerald" />
            Items ({order.items.length})
          </div>
          <div className="space-y-3">
            {order.items.map((item) => (
              <div key={item.sku} className="flex items-center gap-3">
                <img
                  src={item.imageUrl}
                  alt={item.productTitle}
                  className="h-14 w-14 rounded-xl object-cover"
                />
                <div className="min-w-0 flex-1 text-xs">
                  <Link
                    href={`/products/${item.productSlug}`}
                    className="block truncate font-bold hover:text-slicko-emerald"
                  >
                    {item.productTitle}
                  </Link>
                  <p className="text-[#8A837C]">
                    {item.size} × {item.quantity}
                  </p>
                </div>
                <span className="tabular-nums text-sm font-bold">
                  {formatInr(item.lineTotal)}
                </span>
              </div>
            ))}
          </div>

          <div className="space-y-2 border-t border-[#E7E2DA] pt-4 text-xs dark:border-slicko-oled-border">
            <div className="flex items-center gap-1.5 font-bold">
              <MapPin className="h-3.5 w-3.5 text-slicko-emerald" />
              Delivering to {order.address.locality}, Bengaluru{" "}
              {order.address.pinCode}
            </div>
            {order.b2bGst && (
              <p className="rounded-xl bg-slicko-cream/60 px-3 py-2 font-mono text-[11px] text-[#5C5752] dark:bg-[#0F1614] dark:text-[#A6B2AC]">
                B2B GSTIN: <strong>{order.b2bGst.gstin}</strong> ·{" "}
                {order.b2bGst.companyName}
              </p>
            )}
            <div className="mt-3 flex items-center justify-between text-sm font-extrabold">
              <span>Total Paid ({order.paymentMethod})</span>
              <span className="tabular-nums font-display text-lg text-slicko-emerald">
                {formatInr(order.grandTotal)}
              </span>
            </div>
          </div>
        </section>
      </div>

      {returnModalMode && (
        <SelfServeReturnModal
          order={order}
          initialMode={returnModalMode}
          onClose={() => setReturnModalMode(null)}
        />
      )}
    </div>
  );
}
