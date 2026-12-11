"use client";

import { useState } from "react";
import { Building2, Calculator, CheckCircle2, CreditCard, Sparkles } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { cn, formatInr } from "@/lib/utils";

interface BankOfferProfile {
  id: string;
  name: string;
  shortName: string;
  minOrderInr: number;
  instantDiscountPercent: number;
  maxDiscountInr: number;
  cashbackLabel: string;
  noCostTenures: number[];
  standardAprPercent: number;
}

const BANK_PROFILES: BankOfferProfile[] = [
  {
    id: "hdfc",
    name: "HDFC Bank",
    shortName: "HDFC",
    minOrderInr: 2000,
    instantDiscountPercent: 10,
    maxDiscountInr: 750,
    cashbackLabel: "5% extra Reward Points on Millennia / Infinia",
    noCostTenures: [3, 6],
    standardAprPercent: 13.5,
  },
  {
    id: "icici",
    name: "ICICI Bank",
    shortName: "ICICI",
    minOrderInr: 1500,
    instantDiscountPercent: 8,
    maxDiscountInr: 600,
    cashbackLabel: "5% Unlimited Cashback on Amazon Pay ICICI Card",
    noCostTenures: [3, 6],
    standardAprPercent: 14.0,
  },
  {
    id: "sbi",
    name: "SBI Card",
    shortName: "SBI",
    minOrderInr: 2500,
    instantDiscountPercent: 10,
    maxDiscountInr: 1000,
    cashbackLabel: "5% statement cashback on SBI Cashback Card",
    noCostTenures: [3, 6, 9],
    standardAprPercent: 13.0,
  },
  {
    id: "axis",
    name: "Axis Bank",
    shortName: "Axis",
    minOrderInr: 1500,
    instantDiscountPercent: 7.5,
    maxDiscountInr: 500,
    cashbackLabel: "4% Edge Miles on Axis Ace & Flipkart Axis Cards",
    noCostTenures: [3, 6],
    standardAprPercent: 14.5,
  },
];

const TENURES = [3, 6, 9, 12] as const;

interface BankEmiCalculatorProps {
  amountInr: number;
  appliedBankId?: string | null;
  onApplyBankOffer?: (bankName: string, bankId: string, discountInr: number) => void;
  compact?: boolean;
}

export function BankEmiCalculator({
  amountInr,
  appliedBankId,
  onApplyBankOffer,
  compact = false,
}: BankEmiCalculatorProps) {
  const [selectedBankId, setSelectedBankId] = useState<string>("hdfc");
  const bank =
    BANK_PROFILES.find((b) => b.id === selectedBankId) ?? BANK_PROFILES[0];

  const eligibleForDiscount = amountInr >= bank.minOrderInr;
  const computedDiscount = eligibleForDiscount
    ? Math.min(
        bank.maxDiscountInr,
        Math.round((amountInr * bank.instantDiscountPercent) / 100)
      )
    : 0;
  const netAmount = Math.max(0, amountInr - computedDiscount);
  const isApplied = appliedBankId === bank.id;

  return (
    <div className="rounded-2xl border border-[#E7E2DA] bg-white p-5 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-xl bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
            <Calculator className="h-4 w-4" />
          </div>
          <div>
            <h3 className="font-display text-sm font-extrabold">
              Interactive Bank Offers &amp; No-Cost EMI
            </h3>
            <p className="text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
              Preview instant card discounts &amp; monthly installments
            </p>
          </div>
        </div>
        <Badge variant="emerald">0% APR up to 6m</Badge>
      </div>

      {/* Bank Selector Pills */}
      <div className="mt-4 grid grid-cols-4 gap-2">
        {BANK_PROFILES.map((item) => {
          const active = item.id === bank.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => setSelectedBankId(item.id)}
              className={cn(
                "flex items-center justify-center gap-1.5 rounded-xl border px-2.5 py-2 text-xs font-extrabold transition",
                active
                  ? "border-slicko-emerald bg-slicko-emerald text-white shadow-sm"
                  : "border-[#E7E2DA] bg-slicko-cream/50 text-[#1C1917] hover:border-slicko-emerald/50 dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#F4F2EE]"
              )}
            >
              <Building2 className="h-3.5 w-3.5 shrink-0" />
              <span>{item.shortName}</span>
            </button>
          );
        })}
      </div>

      {/* Instant Discount Banner */}
      <div className="mt-4 flex flex-wrap items-center justify-between gap-3 rounded-xl border border-slicko-emerald/30 bg-slicko-emerald-soft/45 p-3.5 dark:border-slicko-emerald/40 dark:bg-[#132E25]/60">
        <div className="space-y-0.5">
          <p className="flex items-center gap-1.5 text-xs font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
            <Sparkles className="h-3.5 w-3.5" />
            {eligibleForDiscount
              ? `${bank.name}: Save ${formatInr(computedDiscount)} instantly (${bank.instantDiscountPercent}% up to ${formatInr(bank.maxDiscountInr)})`
              : `Add ${formatInr(bank.minOrderInr - amountInr)} more to unlock ${bank.name} ${bank.instantDiscountPercent}% instant off`}
          </p>
          <p className="text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
            <CreditCard className="mr-1 inline h-3 w-3" />
            {bank.cashbackLabel}
          </p>
        </div>

        {onApplyBankOffer && (
          <Button
            type="button"
            size="sm"
            variant={isApplied ? "secondary" : "default"}
            disabled={!eligibleForDiscount}
            onClick={() =>
              onApplyBankOffer(
                bank.name,
                bank.id,
                isApplied ? 0 : computedDiscount
              )
            }
          >
            {isApplied ? (
              <>
                <CheckCircle2 className="h-3.5 w-3.5" /> Applied (-{formatInr(computedDiscount)})
              </>
            ) : (
              `Apply ${bank.shortName} Offer`
            )}
          </Button>
        )}
      </div>

      {/* EMI Plans Table */}
      <div
        className={cn(
          "mt-3.5 grid gap-2",
          compact ? "grid-cols-2" : "grid-cols-2 sm:grid-cols-4"
        )}
      >
        {TENURES.map((months) => {
          const isNoCost = bank.noCostTenures.includes(months);
          const interestFactor = isNoCost
            ? 1
            : 1 + (bank.standardAprPercent / 100) * (months / 12) * 0.55;
          const totalPayable = Math.round(netAmount * interestFactor);
          const monthly = Math.max(1, Math.round(totalPayable / months));
          const interestPaid = Math.max(0, totalPayable - netAmount);

          return (
            <div
              key={months}
              className={cn(
                "rounded-xl border p-3 text-left transition",
                isNoCost
                  ? "border-slicko-emerald/35 bg-slicko-cream/40 dark:border-slicko-emerald/35 dark:bg-[#0F1614]"
                  : "border-[#E7E2DA] bg-white dark:border-slicko-oled-border dark:bg-[#0F1614]/60"
              )}
            >
              <div className="flex items-center justify-between gap-1">
                <span className="text-[11px] font-bold text-[#5C5752] dark:text-[#A6B2AC]">
                  {months} Months
                </span>
                {isNoCost && (
                  <span className="rounded-full bg-slicko-emerald/15 px-1.5 py-0.5 text-[9px] font-extrabold uppercase text-slicko-emerald dark:text-[#6EE7B7]">
                    No-Cost
                  </span>
                )}
              </div>
              <p className="tabular-nums mt-1 font-display text-sm font-extrabold">
                {formatInr(monthly)}
                <span className="text-[11px] font-semibold text-[#8A837C]">/mo</span>
              </p>
              <p className="tabular-nums mt-0.5 text-[10px] text-[#8A837C]">
                {isNoCost
                  ? "₹0 interest · 0% p.a."
                  : `+${formatInr(interestPaid)} (${bank.standardAprPercent}% p.a.)`}
              </p>
            </div>
          );
        })}
      </div>
    </div>
  );
}
