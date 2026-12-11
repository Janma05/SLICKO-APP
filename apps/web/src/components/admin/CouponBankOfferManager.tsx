"use client";

import { useState } from "react";
import {
  CreditCard,
  Percent,
  Plus,
  ShieldCheck,
  Tag,
  TicketPercent,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { cn, formatInr } from "@/lib/utils";

export function CouponBankOfferManager() {
  const {
    coupons,
    bankOffers,
    adminCreateCoupon,
    adminToggleCoupon,
    adminToggleBankOffer,
  } = useSlicko();

  const [code, setCode] = useState("");
  const [discountType, setDiscountType] = useState<"FLAT" | "PERCENT">("FLAT");
  const [value, setValue] = useState("300");
  const [maxCap, setMaxCap] = useState("600");
  const [minOrder, setMinOrder] = useState("1499");
  const [redemptionLimit, setRedemptionLimit] = useState("1000");
  const [firstOrderOnly, setFirstOrderOnly] = useState(false);
  const [description, setDescription] = useState("");

  const handleCreate = (e: React.FormEvent) => {
    e.preventDefault();
    const res = adminCreateCoupon({
      code,
      discountType,
      value: Number(value) || 100,
      maxDiscountCap: discountType === "PERCENT" ? Number(maxCap) || 500 : undefined,
      minOrderInr: Number(minOrder) || 499,
      firstOrderOnly,
      redemptionLimit: Number(redemptionLimit) || 500,
      description,
    });
    if (res.ok) {
      setCode("");
      setDescription("");
    }
  };

  return (
    <div className="space-y-6">
      <div className="grid gap-6 lg:grid-cols-12">
        {/* Create New Promo Code */}
        <form
          onSubmit={handleCreate}
          className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-5"
        >
          <div className="flex items-center justify-between border-b border-[#E7E2DA] pb-4 dark:border-slicko-oled-border">
            <div className="flex items-center gap-2">
              <TicketPercent className="h-5 w-5 text-slicko-emerald" />
              <h2 className="font-display text-lg font-extrabold">
                Create Promo Code
              </h2>
            </div>
            <Badge variant="emerald">Instant Sync</Badge>
          </div>

          <div className="mt-4 space-y-3.5">
            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Coupon Code *
              </label>
              <Input
                required
                value={code}
                onChange={(e) => setCode(e.target.value.toUpperCase())}
                placeholder="e.g. BLR300 or FESTIVE20"
                className="font-mono uppercase"
              />
            </div>

            {/* Discount Mode Switch */}
            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={() => setDiscountType("FLAT")}
                className={cn(
                  "flex items-center justify-center gap-1.5 rounded-xl border py-2.5 text-xs font-bold transition",
                  discountType === "FLAT"
                    ? "border-slicko-emerald bg-slicko-emerald text-white"
                    : "border-[#E7E2DA] bg-slicko-cream/50 text-[#5C5752] dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#A6B2AC]"
                )}
              >
                <Tag className="h-3.5 w-3.5" />
                <span>Flat ₹ Off</span>
              </button>
              <button
                type="button"
                onClick={() => setDiscountType("PERCENT")}
                className={cn(
                  "flex items-center justify-center gap-1.5 rounded-xl border py-2.5 text-xs font-bold transition",
                  discountType === "PERCENT"
                    ? "border-slicko-emerald bg-slicko-emerald text-white"
                    : "border-[#E7E2DA] bg-slicko-cream/50 text-[#5C5752] dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#A6B2AC]"
                )}
              >
                <Percent className="h-3.5 w-3.5" />
                <span>Percentage %</span>
              </button>
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                  {discountType === "FLAT" ? "Flat Discount (₹)" : "Discount (%)"}
                </label>
                <Input
                  type="number"
                  min={1}
                  max={discountType === "PERCENT" ? 80 : 10000}
                  required
                  value={value}
                  onChange={(e) => setValue(e.target.value)}
                  className="tabular-nums"
                />
              </div>

              {discountType === "PERCENT" ? (
                <div>
                  <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                    Max Cap (₹)
                  </label>
                  <Input
                    type="number"
                    min={50}
                    value={maxCap}
                    onChange={(e) => setMaxCap(e.target.value)}
                    className="tabular-nums"
                  />
                </div>
              ) : (
                <div>
                  <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                    Redemption Cap
                  </label>
                  <Input
                    type="number"
                    min={10}
                    value={redemptionLimit}
                    onChange={(e) => setRedemptionLimit(e.target.value)}
                    className="tabular-nums"
                  />
                </div>
              )}
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                  Min Cart Threshold (₹)
                </label>
                <Input
                  type="number"
                  min={0}
                  value={minOrder}
                  onChange={(e) => setMinOrder(e.target.value)}
                  className="tabular-nums"
                />
              </div>
              <div className="flex flex-col justify-end">
                <button
                  type="button"
                  onClick={() => setFirstOrderOnly((v) => !v)}
                  className={cn(
                    "flex h-11 items-center justify-between rounded-xl border px-3 text-xs font-bold transition",
                    firstOrderOnly
                      ? "border-slicko-emerald bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]"
                      : "border-[#E7E2DA] text-[#5C5752] dark:border-slicko-oled-border dark:text-[#A6B2AC]"
                  )}
                >
                  <span>First Order Only</span>
                  <span>{firstOrderOnly ? "YES" : "NO"}</span>
                </button>
              </div>
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Customer-Facing Description
              </label>
              <Input
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="e.g. Flat ₹300 off Bengaluru weekend orders"
              />
            </div>

            <Button type="submit" className="w-full" disabled={!code.trim()}>
              <Plus className="h-4 w-4" />
              <span>Publish Coupon to Cart &amp; Checkout</span>
            </Button>
          </div>
        </form>

        {/* Active Promo Codes List with Live Redemptions */}
        <div className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-7">
          <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#E7E2DA] pb-4 dark:border-slicko-oled-border">
            <div>
              <h2 className="font-display text-lg font-extrabold">
                Live Promo Codes ({coupons.filter((c) => c.isActive).length} Active)
              </h2>
              <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                One-click toggle immediately enables or pauses redemption in Customer Cart.
              </p>
            </div>
            <Badge variant="outline" className="tabular-nums">
              {coupons
                .reduce((sum, c) => sum + c.redemptionCount, 0)
                .toLocaleString("en-IN")}{" "}
              total redemptions
            </Badge>
          </div>

          <div className="mt-4 space-y-3">
            {coupons.map((coupon) => {
              const pctUsed = Math.min(
                100,
                Math.round((coupon.redemptionCount / Math.max(1, coupon.redemptionLimit)) * 100)
              );
              return (
                <div
                  key={coupon.code}
                  className={cn(
                    "rounded-2xl border p-4 transition",
                    coupon.isActive
                      ? "border-[#E7E2DA] bg-slicko-cream/40 dark:border-slicko-oled-border dark:bg-[#0F1614]"
                      : "border-dashed border-[#D6CFC7] bg-black/[0.02] opacity-75 dark:border-slicko-oled-border"
                  )}
                >
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div>
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="rounded-lg bg-slicko-espresso px-2.5 py-1 font-mono text-xs font-extrabold tracking-wider text-white">
                          {coupon.code}
                        </span>
                        <Badge variant={coupon.isActive ? "emerald" : "amber"}>
                          {coupon.discountType === "FLAT"
                            ? `Flat ${formatInr(coupon.value)} OFF`
                            : `${coupon.value}% OFF (Cap ${formatInr(coupon.maxDiscountCap || 500)})`}
                        </Badge>
                        {coupon.firstOrderOnly && (
                          <Badge variant="sky">First Order Only</Badge>
                        )}
                      </div>
                      <p className="mt-1.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                        {coupon.description} ·{" "}
                        <span className="tabular-nums font-semibold">
                          Min cart {formatInr(coupon.minOrderInr)}
                        </span>
                      </p>
                    </div>

                    <button
                      type="button"
                      role="switch"
                      aria-checked={coupon.isActive}
                      aria-label={`Toggle coupon ${coupon.code}`}
                      onClick={() => adminToggleCoupon(coupon.code)}
                      className={cn(
                        "relative inline-flex h-7 w-12 shrink-0 cursor-pointer items-center rounded-full transition-colors",
                        coupon.isActive
                          ? "bg-slicko-emerald"
                          : "bg-[#D6CFC7] dark:bg-[#2A3632]"
                      )}
                    >
                      <span
                        className={cn(
                          "inline-block h-5 w-5 transform rounded-full bg-white shadow transition-transform",
                          coupon.isActive ? "translate-x-6" : "translate-x-1"
                        )}
                      />
                    </button>
                  </div>

                  {/* Live Redemption Progress */}
                  <div className="mt-3">
                    <div className="flex items-center justify-between text-[11px]">
                      <span className="font-semibold text-[#5C5752] dark:text-[#A6B2AC]">
                        Live Redemptions
                      </span>
                      <span className="tabular-nums font-bold">
                        {coupon.redemptionCount.toLocaleString("en-IN")} /{" "}
                        {coupon.redemptionLimit.toLocaleString("en-IN")} ({pctUsed}%)
                      </span>
                    </div>
                    <div className="mt-1.5 h-1.5 w-full overflow-hidden rounded-full bg-[#E7E2DA] dark:bg-[#1E2A26]">
                      <div
                        className="h-full rounded-full bg-slicko-emerald transition-all"
                        style={{ width: `${pctUsed}%` }}
                      />
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>

      {/* Bank & UPI Offers Strip */}
      <div className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#E7E2DA] pb-4 dark:border-slicko-oled-border">
          <div className="flex items-center gap-2">
            <CreditCard className="h-5 w-5 text-slicko-emerald" />
            <div>
              <h3 className="font-display text-lg font-extrabold">
                Instant Bank &amp; RuPay UPI Offers
              </h3>
              <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                Toggle partner card/EMI/UPI instant discounts displayed on PDP &amp; Checkout.
              </p>
            </div>
          </div>
          <Badge variant="emerald">
            <ShieldCheck className="h-3.5 w-3.5" />
            <span>
              {bankOffers.filter((b) => b.isActive).length} / {bankOffers.length} Live
            </span>
          </Badge>
        </div>

        <div className="mt-4 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          {bankOffers.map((offer) => (
            <div
              key={offer.id}
              className={cn(
                "flex flex-col justify-between rounded-2xl border p-4 transition",
                offer.isActive
                  ? "border-slicko-emerald/35 bg-slicko-emerald-soft/40 dark:border-slicko-emerald/40 dark:bg-[#10251E]"
                  : "border-[#E7E2DA] bg-slicko-cream/40 opacity-75 dark:border-slicko-oled-border dark:bg-[#0F1614]"
              )}
            >
              <div>
                <div className="flex items-center justify-between gap-2">
                  <Badge variant={offer.isActive ? "emerald" : "outline"}>
                    {offer.badge}
                  </Badge>
                  <Badge variant="outline" className="font-mono text-[10px]">
                    {offer.paymentChannel}
                  </Badge>
                </div>
                <p className="mt-2.5 font-display text-sm font-extrabold">
                  {offer.bankName}
                </p>
                <p className="mt-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                  {offer.title}
                </p>
              </div>

              <div className="mt-4 flex items-center justify-between border-t border-[#E7E2DA]/80 pt-3 dark:border-slicko-oled-border">
                <div className="text-[11px]">
                  <p className="tabular-nums font-bold">
                    Up to {formatInr(offer.instantDiscountInr)} off
                  </p>
                  <p className="tabular-nums text-[#8A837C]">
                    Min {formatInr(offer.minOrderInr)} · {offer.redemptions} used
                  </p>
                </div>
                <button
                  type="button"
                  role="switch"
                  aria-checked={offer.isActive}
                  aria-label={`Toggle ${offer.bankName} offer`}
                  onClick={() => adminToggleBankOffer(offer.id)}
                  className={cn(
                    "relative inline-flex h-6 w-11 shrink-0 cursor-pointer items-center rounded-full transition-colors",
                    offer.isActive
                      ? "bg-slicko-emerald"
                      : "bg-[#D6CFC7] dark:bg-[#2A3632]"
                  )}
                >
                  <span
                    className={cn(
                      "inline-block h-4 w-4 transform rounded-full bg-white shadow transition-transform",
                      offer.isActive ? "translate-x-6" : "translate-x-1"
                    )}
                  />
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
