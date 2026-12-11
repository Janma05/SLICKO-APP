"use client";

import { useState } from "react";
import {
  Camera,
  CheckCircle2,
  Clock,
  RefreshCcw,
  RotateCcw,
  Sparkles,
  Wallet,
  X,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import type { OrderRecord, RefundDestination } from "@/lib/types";
import { cn, formatInr } from "@/lib/utils";

const EXCHANGE_SIZES = ["UK 7", "UK 8", "UK 9", "UK 10", "UK 11", "S", "M", "L", "XL"];

const REASONS = [
  "Size runs slightly tight — need next size",
  "Size runs loose — need smaller size",
  "Received damaged / defective box",
  "Color or finish looks different than expected",
  "Changed mind / ordered by mistake",
];

const PICKUP_SLOTS = [
  "Today, 5:00 PM – 8:00 PM (Bengaluru Express Pickup)",
  "Tomorrow, 10:00 AM – 1:00 PM",
  "Tomorrow, 3:00 PM – 6:00 PM",
];

interface SelfServeReturnModalProps {
  order: OrderRecord;
  initialMode?: "EXCHANGE" | "RETURN";
  onClose: () => void;
}

export function SelfServeReturnModal({
  order,
  initialMode = "EXCHANGE",
  onClose,
}: SelfServeReturnModalProps) {
  const { submitSelfServeReturnOrExchange } = useSlicko();
  const [mode, setMode] = useState<"EXCHANGE" | "RETURN">(initialMode);
  const [selectedSize, setSelectedSize] = useState<string>(
    order.items[0]?.size === "UK 9" ? "UK 10" : "UK 9"
  );
  const [reason, setReason] = useState<string>(REASONS[0]);
  const [pickupSlot, setPickupSlot] = useState<string>(PICKUP_SLOTS[0]);
  const [refundDestination, setRefundDestination] =
    useState<RefundDestination>("SLICKO_CASH");
  const [damagePhotoName, setDamagePhotoName] = useState<string>("");

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    submitSelfServeReturnOrExchange(order.orderNumber, {
      mode,
      reason,
      pickupSlot,
      refundDestination,
      exchangeSize: mode === "EXCHANGE" ? selectedSize : undefined,
      damagePhotoName: damagePhotoName || undefined,
    });
    onClose();
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4 backdrop-blur-sm"
      role="dialog"
      aria-modal="true"
      aria-label="Self-serve exchange and return flow"
    >
      <div className="max-h-[90vh] w-full max-w-xl overflow-y-auto rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-2xl dark:border-slicko-oled-border dark:bg-slicko-oled-card">
        <div className="flex items-start justify-between gap-3 border-b border-[#E7E2DA] pb-4 dark:border-slicko-oled-border">
          <div>
            <div className="flex items-center gap-2">
              <Badge variant="emerald">30-Second Self-Serve</Badge>
              <span className="font-mono text-xs font-bold text-[#8A837C]">
                {order.orderNumber}
              </span>
            </div>
            <h2 className="mt-1 font-display text-xl font-extrabold">
              {mode === "EXCHANGE"
                ? "Instant Size Exchange"
                : "Doorstep Return & Instant Refund"}
            </h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close modal"
            className="flex h-9 w-9 items-center justify-center rounded-xl text-[#8A837C] hover:bg-slicko-cream dark:hover:bg-[#1A2622]"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="mt-5 space-y-5">
          {/* Mode Toggle */}
          <div className="grid grid-cols-2 gap-2.5">
            <button
              type="button"
              onClick={() => setMode("EXCHANGE")}
              className={cn(
                "flex items-center justify-center gap-2 rounded-2xl border p-3.5 text-xs font-extrabold transition",
                mode === "EXCHANGE"
                  ? "border-slicko-emerald bg-slicko-emerald text-white shadow-sm"
                  : "border-[#E7E2DA] bg-slicko-cream/50 text-[#1C1917] dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#F4F2EE]"
              )}
            >
              <RefreshCcw className="h-4 w-4" />
              Exchange Size (Free)
            </button>
            <button
              type="button"
              onClick={() => setMode("RETURN")}
              className={cn(
                "flex items-center justify-center gap-2 rounded-2xl border p-3.5 text-xs font-extrabold transition",
                mode === "RETURN"
                  ? "border-slicko-emerald bg-slicko-emerald text-white shadow-sm"
                  : "border-[#E7E2DA] bg-slicko-cream/50 text-[#1C1917] dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#F4F2EE]"
              )}
            >
              <RotateCcw className="h-4 w-4" />
              Return for Refund
            </button>
          </div>

          {/* Exchange Size Picker */}
          {mode === "EXCHANGE" && (
            <div>
              <p className="mb-2 text-xs font-extrabold uppercase tracking-wider text-[#8A837C]">
                Select Replacement Size
              </p>
              <div className="flex flex-wrap gap-2">
                {EXCHANGE_SIZES.map((sz) => (
                  <button
                    key={sz}
                    type="button"
                    onClick={() => setSelectedSize(sz)}
                    className={cn(
                      "rounded-xl border px-3 py-1.5 text-xs font-bold transition",
                      selectedSize === sz
                        ? "border-slicko-emerald bg-slicko-emerald text-white"
                        : "border-[#E7E2DA] bg-white hover:border-slicko-emerald dark:border-slicko-oled-border dark:bg-[#0F1614]"
                    )}
                  >
                    {sz}
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Reason Picker */}
          <div>
            <p className="mb-2 text-xs font-extrabold uppercase tracking-wider text-[#8A837C]">
              Reason
            </p>
            <div className="space-y-2">
              {REASONS.map((r) => (
                <button
                  key={r}
                  type="button"
                  onClick={() => setReason(r)}
                  className={cn(
                    "flex w-full items-center justify-between rounded-xl border px-3.5 py-2.5 text-left text-xs font-semibold transition",
                    reason === r
                      ? "border-slicko-emerald bg-slicko-emerald-soft/60 text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]"
                      : "border-[#E7E2DA] bg-white hover:border-slicko-emerald/40 dark:border-slicko-oled-border dark:bg-[#0F1614]"
                  )}
                >
                  <span>{r}</span>
                  {reason === r && <CheckCircle2 className="h-4 w-4 shrink-0" />}
                </button>
              ))}
            </div>
          </div>

          {/* Optional Photo Upload */}
          <div>
            <p className="mb-2 text-xs font-extrabold uppercase tracking-wider text-[#8A837C]">
              Optional Packaging / Item Photo
            </p>
            <label className="flex cursor-pointer items-center justify-between rounded-xl border border-dashed border-slicko-emerald/45 bg-slicko-cream/40 px-4 py-3 text-xs font-bold text-[#5C5752] hover:bg-slicko-emerald-soft/40 dark:bg-[#0F1614] dark:text-[#A6B2AC]">
              <span className="flex items-center gap-2">
                <Camera className="h-4 w-4 text-slicko-emerald" />
                {damagePhotoName
                  ? `Attached: ${damagePhotoName}`
                  : "Upload photo for instant QC approval (optional)"}
              </span>
              <span className="text-slicko-emerald underline">Browse</span>
              <input
                type="file"
                accept="image/*"
                className="hidden"
                onChange={(e) => {
                  const file = e.target.files?.[0];
                  if (file) setDamagePhotoName(file.name);
                }}
              />
            </label>
          </div>

          {/* Bengaluru Doorstep Pickup Slot */}
          <div>
            <p className="mb-2 flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-[#8A837C]">
              <Clock className="h-3.5 w-3.5 text-slicko-emerald" />
              Bengaluru Doorstep Pickup Slot ({order.address.locality})
            </p>
            <div className="space-y-2">
              {PICKUP_SLOTS.map((slot) => (
                <button
                  key={slot}
                  type="button"
                  onClick={() => setPickupSlot(slot)}
                  className={cn(
                    "flex w-full items-center justify-between rounded-xl border px-3.5 py-2.5 text-left text-xs font-semibold transition",
                    pickupSlot === slot
                      ? "border-slicko-emerald bg-slicko-emerald-soft/60 text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]"
                      : "border-[#E7E2DA] bg-white dark:border-slicko-oled-border dark:bg-[#0F1614]"
                  )}
                >
                  <span>{slot}</span>
                  {pickupSlot === slot && <CheckCircle2 className="h-4 w-4 shrink-0" />}
                </button>
              ))}
            </div>
          </div>

          {/* Refund Destination Selector (for Returns) */}
          {mode === "RETURN" && (
            <div>
              <p className="mb-2 text-xs font-extrabold uppercase tracking-wider text-[#8A837C]">
                Refund Speed &amp; Mode ({formatInr(order.grandTotal)})
              </p>
              <div className="grid gap-2.5 sm:grid-cols-2">
                <button
                  type="button"
                  onClick={() => setRefundDestination("SLICKO_CASH")}
                  className={cn(
                    "rounded-2xl border p-3.5 text-left transition",
                    refundDestination === "SLICKO_CASH"
                      ? "border-slicko-emerald bg-slicko-emerald-soft/60 dark:bg-[#132E25]"
                      : "border-[#E7E2DA] dark:border-slicko-oled-border"
                  )}
                >
                  <div className="flex items-center justify-between">
                    <Wallet className="h-4 w-4 text-slicko-emerald" />
                    <Badge variant="emerald">Instant</Badge>
                  </div>
                  <p className="mt-2 text-xs font-extrabold">
                    Instant Slicko Cash
                  </p>
                  <p className="mt-0.5 text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
                    Credited within 10 mins of rider doorstep pickup
                  </p>
                </button>

                <button
                  type="button"
                  onClick={() => setRefundDestination("ORIGINAL_SOURCE")}
                  className={cn(
                    "rounded-2xl border p-3.5 text-left transition",
                    refundDestination === "ORIGINAL_SOURCE"
                      ? "border-slicko-emerald bg-slicko-emerald-soft/60 dark:bg-[#132E25]"
                      : "border-[#E7E2DA] dark:border-slicko-oled-border"
                  )}
                >
                  <div className="flex items-center justify-between">
                    <Sparkles className="h-4 w-4 text-slicko-emerald" />
                    <Badge variant="sky">2–4 Days</Badge>
                  </div>
                  <p className="mt-2 text-xs font-extrabold">
                    Original Payment Mode
                  </p>
                  <p className="mt-0.5 text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
                    Refund to original {order.paymentMethod} account
                  </p>
                </button>
              </div>
            </div>
          )}

          <div className="flex items-center justify-end gap-2.5 border-t border-[#E7E2DA] pt-4 dark:border-slicko-oled-border">
            <Button type="button" variant="outline" onClick={onClose}>
              Cancel
            </Button>
            <Button type="submit">
              {mode === "EXCHANGE"
                ? `Confirm Exchange (${selectedSize})`
                : "Schedule Doorstep Pickup"}
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}
