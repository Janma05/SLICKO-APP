"use client";

import { useMemo, useState } from "react";
import Link from "next/link";
import {
  ArrowRight,
  CheckCircle2,
  ExternalLink,
  FileDown,
  RotateCcw,
  Search,
  Wallet,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import type { OrderRecord, OrderStatus } from "@/lib/types";
import { cn, formatInr } from "@/lib/utils";

const ORDER_STATUS_OPTIONS: OrderStatus[] = [
  "PENDING_PAYMENT",
  "PROCESSING",
  "SHIPPED",
  "OUT_FOR_DELIVERY",
  "DELIVERED",
  "RETURN_REQUESTED",
  "REFUNDED",
  "CANCELLED",
];

const FILTER_TABS: Array<{ id: "ALL" | OrderStatus; label: string }> = [
  { id: "ALL", label: "All Orders" },
  { id: "PROCESSING", label: "Processing" },
  { id: "SHIPPED", label: "Shipped" },
  { id: "OUT_FOR_DELIVERY", label: "Out for Delivery" },
  { id: "DELIVERED", label: "Delivered" },
  { id: "RETURN_REQUESTED", label: "Return Queue" },
  { id: "REFUNDED", label: "Refunded" },
];

const NEXT_STAGE_MAP: Partial<Record<OrderStatus, OrderStatus>> = {
  PENDING_PAYMENT: "PROCESSING",
  PROCESSING: "SHIPPED",
  SHIPPED: "OUT_FOR_DELIVERY",
  OUT_FOR_DELIVERY: "DELIVERED",
};

function statusTone(status: OrderStatus): string {
  if (status === "DELIVERED" || status === "REFUNDED") {
    return "border-emerald-300 bg-status-delivered-bg text-status-delivered-fg dark:border-emerald-800 dark:bg-[#0C2E22] dark:text-[#6EE7B7]";
  }
  if (status === "SHIPPED" || status === "OUT_FOR_DELIVERY") {
    return "border-amber-300 bg-status-shipped-bg text-status-shipped-fg dark:border-amber-800 dark:bg-[#2F210B] dark:text-[#FCD34D]";
  }
  if (status === "RETURN_REQUESTED" || status === "CANCELLED") {
    return "border-rose-300 bg-status-rose-bg text-status-rose-fg dark:border-rose-900 dark:bg-[#341118] dark:text-[#FDA4AF]";
  }
  return "border-sky-300 bg-status-processing-bg text-status-processing-fg dark:border-sky-900 dark:bg-[#0B2536] dark:text-[#7DD3FC]";
}

function downloadGstInvoice(order: OrderRecord): void {
  const taxableValue = Math.max(0, order.subtotal - order.couponDiscount);
  const isInterState = Boolean(order.b2bGst?.isInterState);
  const cgst = Math.round(order.gstAmount / 2);
  const sgst = order.gstAmount - cgst;
  const cleanNum = order.orderNumber.replace("#", "");

  const itemRows = order.items
    .map(
      (item, idx) => `
      <tr>
        <td style="padding:10px;border-bottom:1px solid #E7E2DA;">${idx + 1}</td>
        <td style="padding:10px;border-bottom:1px solid #E7E2DA;">
          <strong>${item.productTitle}</strong><br/>
          <span style="color:#666;font-size:12px;">SKU: ${item.sku} · ${item.size} · ${item.colorName}</span>
        </td>
        <td style="padding:10px;border-bottom:1px solid #E7E2DA;text-align:center;">6404</td>
        <td style="padding:10px;border-bottom:1px solid #E7E2DA;text-align:center;">${item.quantity}</td>
        <td style="padding:10px;border-bottom:1px solid #E7E2DA;text-align:right;">₹${item.unitPrice.toLocaleString("en-IN")}</td>
        <td style="padding:10px;border-bottom:1px solid #E7E2DA;text-align:right;">₹${item.lineTotal.toLocaleString("en-IN")}</td>
      </tr>`
    )
    .join("");

  const taxRows = isInterState
    ? `<div style="display:flex;justify-content:space-between;padding:5px 0;"><span>IGST (18%)</span><span>₹${order.gstAmount.toLocaleString("en-IN")}</span></div>`
    : `<div style="display:flex;justify-content:space-between;padding:5px 0;"><span>CGST (9%)</span><span>₹${cgst.toLocaleString("en-IN")}</span></div>
      <div style="display:flex;justify-content:space-between;padding:5px 0;"><span>SGST (9%)</span><span>₹${sgst.toLocaleString("en-IN")}</span></div>`;

  const html = `<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <title>Slicko GST Tax Invoice — ${order.orderNumber}</title>
</head>
<body style="font-family:system-ui,-apple-system,sans-serif;background:#F7F3EE;padding:32px;color:#1C1917;">
  <div style="max-width:780px;margin:0 auto;background:#FFFFFF;border:1px solid #E7E2DA;border-radius:16px;padding:32px;">
    <div style="display:flex;justify-content:space-between;align-items:flex-start;border-bottom:2px solid #0F6B4E;padding-bottom:16px;">
      <div>
        <h1 style="margin:0;color:#0F6B4E;font-size:24px;letter-spacing:1px;">SLICKO COMMERCE PVT. LTD.</h1>
        <p style="margin:4px 0 0;font-size:12px;color:#5C5752;">GSTIN: <strong>29AABCS1429B1Z5</strong> · State Code: 29 (Karnataka)</p>
        <p style="margin:2px 0 0;font-size:12px;color:#5C5752;">Jayanagar Fulfillment Hub, Bengaluru 560041, India</p>
      </div>
      <div style="text-align:right;">
        <div style="font-size:11px;font-weight:700;text-transform:uppercase;color:#8A837C;">${order.b2bGst ? "B2B Tax Invoice (ITC Eligible)" : "Tax Invoice (18% GST)"}</div>
        <div style="font-size:18px;font-weight:800;margin-top:2px;">INV-${cleanNum}</div>
        <div style="font-size:12px;color:#5C5752;">Order: ${order.orderNumber} · ${order.createdAt}</div>
      </div>
    </div>

    <div style="display:flex;justify-content:space-between;margin-top:20px;font-size:13px;">
      <div>
        <div style="font-size:11px;font-weight:700;color:#8A837C;text-transform:uppercase;">Billed &amp; Shipped To</div>
        <strong>${order.b2bGst?.companyName || order.customerName}</strong><br/>
        ${order.b2bGst ? `Buyer GSTIN: <strong>${order.b2bGst.gstin}</strong><br/>` : ""}
        ${order.address.street}, ${order.address.locality}<br/>
        ${order.address.city}, ${order.address.state} - ${order.address.pinCode}<br/>
        Phone: ${order.address.phone}
      </div>
      <div style="text-align:right;">
        <div style="font-size:11px;font-weight:700;color:#8A837C;text-transform:uppercase;">Payment &amp; Logistics</div>
        Method: <strong>${order.paymentMethod}</strong><br/>
        Courier: ${order.courierPartner}<br/>
        AWB: ${order.trackingNumber}
      </div>
    </div>

    <table style="width:100%;border-collapse:collapse;margin-top:24px;font-size:13px;">
      <thead>
        <tr style="background:#F7F3EE;text-align:left;font-size:11px;text-transform:uppercase;color:#5C5752;">
          <th style="padding:10px;">#</th>
          <th style="padding:10px;">Item Description</th>
          <th style="padding:10px;text-align:center;">HSN</th>
          <th style="padding:10px;text-align:center;">Qty</th>
          <th style="padding:10px;text-align:right;">Unit Price</th>
          <th style="padding:10px;text-align:right;">Line Total</th>
        </tr>
      </thead>
      <tbody>${itemRows}</tbody>
    </table>

    <div style="margin-top:20px;margin-left:auto;width:320px;font-size:13px;">
      <div style="display:flex;justify-content:space-between;padding:5px 0;"><span>Subtotal</span><span>₹${order.subtotal.toLocaleString("en-IN")}</span></div>
      ${order.couponDiscount > 0 ? `<div style="display:flex;justify-content:space-between;padding:5px 0;color:#0F6B4E;"><span>Promo (${order.couponCode})</span><span>-₹${order.couponDiscount.toLocaleString("en-IN")}</span></div>` : ""}
      <div style="display:flex;justify-content:space-between;padding:5px 0;"><span>Taxable Value</span><span>₹${taxableValue.toLocaleString("en-IN")}</span></div>
      ${taxRows}
      <div style="display:flex;justify-content:space-between;padding:5px 0;"><span>Delivery Fee (${order.deliverySpeed})</span><span>₹${order.deliveryFee.toLocaleString("en-IN")}</span></div>
      ${order.codFee > 0 ? `<div style="display:flex;justify-content:space-between;padding:5px 0;"><span>COD Handling Fee</span><span>₹${order.codFee.toLocaleString("en-IN")}</span></div>` : ""}
      <div style="display:flex;justify-content:space-between;padding:10px 0;border-top:2px solid #1C1917;margin-top:6px;font-size:16px;font-weight:800;">
        <span>Grand Total</span><span>₹${order.grandTotal.toLocaleString("en-IN")}</span>
      </div>
    </div>

    <p style="margin-top:28px;font-size:11px;color:#8A837C;border-top:1px solid #E7E2DA;padding-top:12px;">
      Computer-generated 18% GST Tax Invoice issued by Slicko Commerce Pvt. Ltd., Bengaluru. No physical signature required.
    </p>
  </div>
</body>
</html>`;

  const blob = new Blob([html], { type: "text/html;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = `Slicko-GST-Invoice-${cleanNum}.html`;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}

export function OrderFulfillmentBoard() {
  const {
    orders,
    adminUpdateOrderStatus,
    adminApproveReturnRefund,
    pushToast,
  } = useSlicko();

  const [statusFilter, setStatusFilter] = useState<"ALL" | OrderStatus>("ALL");
  const [query, setQuery] = useState("");

  const returnQueue = useMemo(
    () => orders.filter((o) => o.status === "RETURN_REQUESTED"),
    [orders]
  );

  const filteredOrders = useMemo(() => {
    const q = query.trim().toLowerCase();
    return orders.filter((order) => {
      if (statusFilter !== "ALL" && order.status !== statusFilter) return false;
      if (!q) return true;
      return (
        order.orderNumber.toLowerCase().includes(q) ||
        order.customerName.toLowerCase().includes(q) ||
        order.address.pinCode.includes(q) ||
        order.address.locality.toLowerCase().includes(q)
      );
    });
  }, [orders, statusFilter, query]);

  const handleDownloadInvoice = (order: OrderRecord) => {
    downloadGstInvoice(order);
    pushToast({
      title: `18% GST Invoice Ready`,
      description: `Downloaded INV-${order.orderNumber.replace("#", "")} (CGST 9% + SGST 9%).`,
      tone: "emerald",
    });
  };

  return (
    <div className="space-y-6">
      {/* Return & Refund Approval Queue */}
      <div className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
        <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[#E7E2DA] pb-4 dark:border-slicko-oled-border">
          <div className="flex items-center gap-2.5">
            <div className="flex h-10 w-10 items-center justify-center rounded-2xl bg-rose-500/10 text-rose-600 dark:text-rose-400">
              <RotateCcw className="h-5 w-5" />
            </div>
            <div>
              <h2 className="font-display text-lg font-extrabold">
                1-Click Return &amp; Refund Approval Queue
              </h2>
              <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                Approve QC-verified returns directly to Original UPI/Card or instant Slicko Cash wallet credit.
              </p>
            </div>
          </div>
          <Badge variant={returnQueue.length > 0 ? "rose" : "emerald"} className="tabular-nums">
            {returnQueue.length} pending approval
          </Badge>
        </div>

        {returnQueue.length === 0 ? (
          <div className="mt-4 flex items-center gap-3 rounded-2xl border border-dashed border-slicko-emerald/40 bg-slicko-emerald-soft/40 p-4 text-xs dark:bg-[#132E25]/50">
            <CheckCircle2 className="h-5 w-5 shrink-0 text-slicko-emerald" />
            <span className="font-semibold">
              All customer return requests have been processed and refunded. Zero SLA breaches.
            </span>
          </div>
        ) : (
          <div className="mt-4 grid gap-4 md:grid-cols-2">
            {returnQueue.map((order) => (
              <div
                key={order.orderNumber}
                className="flex flex-col justify-between rounded-2xl border border-rose-200 bg-rose-50/40 p-4 dark:border-rose-900/50 dark:bg-[#241115]"
              >
                <div>
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <span className="font-mono text-sm font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
                        {order.orderNumber}
                      </span>
                      <Badge variant="outline">{order.paymentMethod}</Badge>
                    </div>
                    <span className="tabular-nums font-display text-base font-extrabold">
                      {formatInr(order.grandTotal)}
                    </span>
                  </div>

                  <p className="mt-1 text-xs font-bold">
                    {order.customerName} · {order.address.locality} ({order.address.pinCode})
                  </p>
                  <p className="mt-1 text-xs text-[#5C5752] dark:text-[#D5C3C6]">
                    &ldquo;{order.returnReason || "Customer requested doorstep QC return"}&rdquo;
                  </p>
                  <p className="mt-1.5 text-[11px] font-semibold text-[#8A837C]">
                    Item: {order.items[0]?.productTitle} ({order.items[0]?.size})
                  </p>
                </div>

                <div className="mt-4 flex flex-wrap gap-2 border-t border-rose-200/70 pt-3 dark:border-rose-900/40">
                  <Button
                    type="button"
                    size="sm"
                    variant="outline"
                    onClick={() =>
                      void adminApproveReturnRefund(
                        order.orderNumber,
                        "ORIGINAL_SOURCE"
                      )
                    }
                  >
                    <RotateCcw className="h-3.5 w-3.5" />
                    <span>Refund {order.paymentMethod}</span>
                  </Button>
                  <Button
                    type="button"
                    size="sm"
                    onClick={() =>
                      void adminApproveReturnRefund(
                        order.orderNumber,
                        "SLICKO_CASH"
                      )
                    }
                  >
                    <Wallet className="h-3.5 w-3.5" />
                    <span>Instant Slicko Cash</span>
                  </Button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Main Filterable Fulfillment Board */}
      <div className="overflow-hidden rounded-3xl border border-[#E7E2DA] bg-white shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
        <div className="space-y-4 border-b border-[#E7E2DA] p-6 dark:border-slicko-oled-border">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <h2 className="font-display text-lg font-extrabold">
                Order Fulfillment &amp; GST Dispatch Board
              </h2>
              <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                Inline status transitions sync instantly to customer live tracking and trigger GST tax invoices.
              </p>
            </div>
            <div className="relative">
              <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[#8A837C]" />
              <Input
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Order #, customer, or PIN..."
                className="h-9 w-60 pl-9 text-xs"
              />
            </div>
          </div>

          {/* Filter Pills */}
          <div className="flex flex-wrap gap-2">
            {FILTER_TABS.map((tab) => {
              const count =
                tab.id === "ALL"
                  ? orders.length
                  : orders.filter((o) => o.status === tab.id).length;
              const active = statusFilter === tab.id;
              return (
                <button
                  key={tab.id}
                  type="button"
                  onClick={() => setStatusFilter(tab.id)}
                  className={cn(
                    "inline-flex items-center gap-1.5 rounded-full border px-3 py-1.5 text-xs font-bold transition",
                    active
                      ? "border-slicko-emerald bg-slicko-emerald text-white"
                      : "border-[#E7E2DA] bg-slicko-cream/50 text-[#5C5752] hover:border-slicko-emerald/40 dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#A6B2AC]"
                  )}
                >
                  <span>{tab.label}</span>
                  <span
                    className={cn(
                      "tabular-nums rounded-full px-1.5 py-0.5 text-[10px]",
                      active
                        ? "bg-white/20 text-white"
                        : "bg-black/5 text-[#5C5752] dark:bg-white/10 dark:text-[#A6B2AC]"
                    )}
                  >
                    {count}
                  </span>
                </button>
              );
            })}
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full min-w-[920px] text-left text-sm">
            <thead className="border-b border-[#E7E2DA] bg-slicko-cream/70 text-[11px] font-bold uppercase tracking-wider text-[#8A837C] dark:border-slicko-oled-border dark:bg-[#0F1614]">
              <tr>
                <th className="px-6 py-3.5">Order ID</th>
                <th className="px-4 py-3.5">Customer &amp; PIN</th>
                <th className="px-4 py-3.5">Items</th>
                <th className="px-4 py-3.5">Amount &amp; GST</th>
                <th className="px-4 py-3.5">Live Status Control</th>
                <th className="px-6 py-3.5 text-right">Invoice &amp; Track</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#E7E2DA] dark:divide-slicko-oled-border">
              {filteredOrders.map((order) => {
                const cleanSlug = order.orderNumber.replace("#", "");
                const nextStage = NEXT_STAGE_MAP[order.status];
                return (
                  <tr
                    key={order.orderNumber}
                    className="transition hover:bg-slicko-cream/40 dark:hover:bg-[#1C2824]/40"
                  >
                    <td className="px-6 py-4">
                      <p className="tabular-nums font-mono text-sm font-extrabold text-slicko-emerald">
                        {order.orderNumber}
                      </p>
                      <Badge variant="outline" className="mt-1 text-[10px]">
                        {order.paymentMethod} · {order.deliverySpeed}
                      </Badge>
                    </td>
                    <td className="px-4 py-4">
                      <p className="font-bold">{order.customerName}</p>
                      <p className="text-xs text-[#8A837C]">
                        {order.address.locality} ({order.address.pinCode}) · {order.createdAt}
                      </p>
                    </td>
                    <td className="px-4 py-4 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                      <p className="font-semibold text-[#1C1917] dark:text-white">
                        {order.items[0]?.productTitle}
                      </p>
                      <p className="text-[11px]">
                        {order.items[0]?.sku}
                        {order.items.length > 1 && ` +${order.items.length - 1} more`}
                      </p>
                    </td>
                    <td className="px-4 py-4">
                      <p className="tabular-nums font-display font-extrabold">
                        {formatInr(order.grandTotal)}
                      </p>
                      <p className="tabular-nums text-[11px] text-[#8A837C]">
                        incl. {formatInr(order.gstAmount)} GST (18%)
                      </p>
                    </td>
                    <td className="px-4 py-4">
                      <div className="flex items-center gap-2">
                        <select
                          aria-label={`Update status for ${order.orderNumber}`}
                          value={order.status}
                          onChange={(e) =>
                            void adminUpdateOrderStatus(
                              order.orderNumber,
                              e.target.value as OrderStatus
                            )
                          }
                          className={cn(
                            "h-9 cursor-pointer rounded-xl border px-2.5 text-xs font-bold focus:outline-none focus:ring-2 focus:ring-slicko-emerald",
                            statusTone(order.status)
                          )}
                        >
                          {ORDER_STATUS_OPTIONS.map((st) => (
                            <option
                              key={st}
                              value={st}
                              className="bg-white text-[#1C1917] dark:bg-slicko-oled-card dark:text-white"
                            >
                              {st.replaceAll("_", " ")}
                            </option>
                          ))}
                        </select>
                        {nextStage && (
                          <button
                            type="button"
                            title={`Advance to ${nextStage.replaceAll("_", " ")}`}
                            onClick={() =>
                              void adminUpdateOrderStatus(order.orderNumber, nextStage)
                            }
                            className="inline-flex h-9 items-center gap-1 rounded-xl border border-slicko-emerald/30 bg-slicko-emerald-soft px-2.5 text-[11px] font-bold text-slicko-emerald transition hover:bg-slicko-emerald hover:text-white dark:bg-[#132E25] dark:text-[#6EE7B7]"
                          >
                            <span>Next</span>
                            <ArrowRight className="h-3 w-3" />
                          </button>
                        )}
                      </div>
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="inline-flex items-center gap-2">
                        <button
                          type="button"
                          onClick={() => handleDownloadInvoice(order)}
                          className="inline-flex items-center gap-1 rounded-xl border border-[#E7E2DA] bg-slicko-cream/70 px-2.5 py-1.5 text-xs font-bold text-[#1C1917] transition hover:border-slicko-emerald hover:text-slicko-emerald dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-white"
                        >
                          <FileDown className="h-3.5 w-3.5" />
                          <span>GST Bill</span>
                        </button>
                        <Link
                          href={`/account/orders/${cleanSlug}`}
                          className="inline-flex items-center gap-1 text-xs font-bold text-slicko-emerald hover:underline"
                        >
                          <span>Track</span>
                          <ExternalLink className="h-3.5 w-3.5" />
                        </Link>
                      </div>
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
