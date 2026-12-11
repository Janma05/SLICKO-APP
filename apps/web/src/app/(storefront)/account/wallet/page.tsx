"use client";

import React, { useState } from "react";
import Link from "next/link";
import {
  ArrowLeft,
  ArrowUpRight,
  BadgePercent,
  CheckCircle2,
  Coins,
  CreditCard,
  Flame,
  Gift,
  KeyRound,
  Landmark,
  Lock,
  Plus,
  QrCode,
  ShieldCheck,
  Sparkles,
  Wallet,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { cn, formatInr } from "@/lib/utils";

const WALLET_OFFERS = [
  {
    id: "OFF-WEDDING-100",
    title: "Shop ₹500 & Get ₹100 Cashback",
    subtitle: "Valid on Banarasi Sarees, Ethnic & Footwear",
    code: "ROYAL100",
  },
  {
    id: "OFF-HDFC-10",
    title: "10% Instant Off on HDFC Cards",
    subtitle: "Up to ₹1,250 off on orders ₹3,500+",
    code: "HDFC10",
  },
  {
    id: "OFF-UPI-50",
    title: "Flat ₹50 Extra on Instant UPI",
    subtitle: "Auto-applies with verified UPI VPA",
    code: "UPI50",
  },
];

const PARTNER_BANKS = [
  { bank: "HDFC Bank", offer: "10% Instant Discount up to ₹1,500", min: "₹3,000" },
  { bank: "ICICI Bank", offer: "₹750 Cashback on Coral & Sapphiro", min: "₹4,999" },
  { bank: "Axis Bank", offer: "No-Cost EMI 3/6 Months + ₹500 Off", min: "₹2,500" },
  { bank: "SBI Card", offer: "5% Unlimited Cashback on Festive Edit", min: "₹1,999" },
];

export default function SmartWalletDashboardPage() {
  const {
    smartWallet,
    addWalletMoney,
    checkInCoinStreak,
    togglePayLater,
    verifyWalletUpi,
    setWalletSecurityPin,
    toggleCollectOffer,
    claimWalletScratchCard,
  } = useSlicko();

  const [topUpInput, setTopUpInput] = useState("500");
  const [vpaInput, setVpaInput] = useState(smartWallet.upiVpa);
  const [pinInput, setPinInput] = useState("");
  const [scratchProgress, setScratchProgress] = useState(
    smartWallet.scratchCardClaimed ? 100 : 0
  );

  const payLaterAvailable =
    smartWallet.payLaterLimitInr - smartWallet.payLaterUsedInr;
  const payLaterPct = Math.round(
    (smartWallet.payLaterUsedInr / smartWallet.payLaterLimitInr) * 100
  );

  const handleScratch = () => {
    if (smartWallet.scratchCardClaimed) return;
    const next = Math.min(100, scratchProgress + 34);
    setScratchProgress(next);
    if (next >= 100) {
      claimWalletScratchCard(smartWallet.scratchCardAmountInr);
    }
  };

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <Link
            href="/account"
            className="inline-flex items-center gap-1.5 text-xs font-bold text-[#6E1A2B] hover:underline dark:text-[#E2B84B]"
          >
            <ArrowLeft className="h-3.5 w-3.5" /> Back to Account
          </Link>
          <h1 className="mt-1 flex items-center gap-2 font-display text-3xl font-extrabold">
            <Wallet className="h-7 w-7 text-[#C59B27]" />
            Slicko Smart Wallet (10-Feature Hub)
          </h1>
          <p className="text-sm text-[#6E5258] dark:text-[#C8B5BC]">
            Manage balance, ₹500 → ₹100 cashback ledger, coins, Pay Later, UPI VPA, scratch rewards, and 4-digit security PIN.
          </p>
        </div>
        <Link
          href="/checkout"
          className="inline-flex min-h-[44px] items-center gap-1.5 rounded-full bg-[#6E1A2B] px-5 text-xs font-extrabold text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
        >
          Use Balance at Checkout <ArrowUpRight className="h-4 w-4" />
        </Link>
      </div>

      {/* Row 1: Module 1 (Balance + Add Money) & Module 5 (Interactive Scratch Card) */}
      <div className="grid gap-6 lg:grid-cols-12">
        {/* 1. Balance + Add Money */}
        <section className="slicko-glass rounded-3xl p-6 shadow-sm lg:col-span-7">
          <div className="flex flex-wrap items-start justify-between gap-4">
            <div>
              <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#C59B27]">
                1 · Smart Wallet Balance
              </span>
              <p className="tabular-nums mt-1 font-display text-4xl font-extrabold text-[#3A1D24] dark:text-[#F8EFEA]">
                {formatInr(smartWallet.balanceInr)}
              </p>
              <p className="mt-1 text-xs text-[#0F6B4E] dark:text-[#6EE7B7]">
                100% redeemable on Bengaluru Express, Wedding Edit &amp; UPI orders
              </p>
            </div>
            <span className="inline-flex items-center gap-1.5 rounded-full bg-[#E6F4EE] px-3 py-1 text-xs font-extrabold text-[#0F6B4E] dark:bg-[#0C2E22] dark:text-[#6EE7B7]">
              <ShieldCheck className="h-3.5 w-3.5" /> RBI PPI Compliant
            </span>
          </div>

          <div className="mt-5 flex flex-wrap gap-2">
            {[200, 500, 1000, 2000].map((amt) => (
              <button
                key={amt}
                type="button"
                onClick={() => addWalletMoney(amt)}
                className="slicko-press tabular-nums min-h-[40px] rounded-full border border-[rgba(197,155,39,0.4)] bg-white/85 px-4 text-xs font-extrabold hover:border-[#6E1A2B] dark:bg-[#241219]"
              >
                + {formatInr(amt)}
              </button>
            ))}
          </div>

          <form
            onSubmit={(e) => {
              e.preventDefault();
              const val = Number(topUpInput);
              if (val > 0) addWalletMoney(val);
            }}
            className="mt-4 flex gap-2"
          >
            <Input
              type="number"
              min={50}
              max={25000}
              value={topUpInput}
              onChange={(e) => setTopUpInput(e.target.value)}
              placeholder="Custom ₹ amount"
              className="tabular-nums max-w-[200px] font-bold"
            />
            <Button
              type="submit"
              className="min-h-[44px] bg-[#6E1A2B] text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
            >
              <Plus className="h-4 w-4" /> Add Money via UPI
            </Button>
          </form>
        </section>

        {/* 5. Interactive Scratch Card Canvas */}
        <section className="slicko-glass flex flex-col justify-between rounded-3xl p-6 shadow-sm lg:col-span-5">
          <div>
            <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#C59B27]">
              5 · Interactive Scratch Card
            </span>
            <h2 className="mt-1 font-display text-lg font-extrabold">
              Royal Festive Cashback Card
            </h2>
          </div>

          <button
            type="button"
            onClick={handleScratch}
            onMouseMove={(e) => {
              if (e.buttons === 1) handleScratch();
            }}
            className={cn(
              "relative mt-4 flex h-40 w-full flex-col items-center justify-center overflow-hidden rounded-2xl border-2 border-dashed p-5 text-center transition select-none",
              smartWallet.scratchCardClaimed
                ? "border-[#0F6B4E] bg-[#E6F4EE] dark:bg-[#0C2E22]"
                : "border-[#C59B27] bg-gradient-to-br from-[#6E1A2B] via-[#8B2438] to-[#C59B27] text-white shadow-lg"
            )}
          >
            {smartWallet.scratchCardClaimed ? (
              <>
                <Gift className="h-8 w-8 text-[#0F6B4E] dark:text-[#6EE7B7]" />
                <p className="tabular-nums mt-2 font-display text-2xl font-extrabold text-[#0F6B4E] dark:text-[#6EE7B7]">
                  Won {formatInr(smartWallet.scratchCardAmountInr)}!
                </p>
                <p className="text-xs font-semibold text-[#3A1D24] dark:text-[#F8EFEA]">
                  Credited to your Smart Wallet Balance
                </p>
              </>
            ) : (
              <>
                <Sparkles className="h-8 w-8 text-[#F8E09B]" />
                <p className="mt-2 font-display text-lg font-extrabold">
                  Tap or Drag to Scratch Foil
                </p>
                <p className="tabular-nums mt-1 text-xs text-[#F8E09B]">
                  Revealed {scratchProgress}% · Win up to ₹250 instant cashback
                </p>
              </>
            )}
          </button>
        </section>
      </div>

      {/* Row 2: Module 2 (Cashback Ledger), Module 3 (Loyalty Coins), Module 6 (₹5,000 Pay Later) */}
      <div className="grid gap-6 lg:grid-cols-12">
        {/* 2. Cashback Ledger */}
        <section className="slicko-glass rounded-3xl p-6 shadow-sm lg:col-span-5">
          <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#C59B27]">
            2 · Cashback &amp; Wallet Ledger
          </span>
          <h2 className="mt-1 font-display text-lg font-extrabold">
            Recent Transactions
          </h2>
          <div className="mt-4 space-y-2.5">
            {smartWallet.ledger.slice(0, 5).map((entry) => (
              <div
                key={entry.id}
                className="flex items-center justify-between gap-3 rounded-2xl border border-[rgba(197,155,39,0.22)] bg-white/80 px-3.5 py-2.5 dark:bg-[#241219]"
              >
                <div className="min-w-0">
                  <p className="truncate text-xs font-extrabold">{entry.title}</p>
                  <p className="truncate text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                    {entry.subtitle} · {entry.date}
                  </p>
                </div>
                <span
                  className={cn(
                    "tabular-nums shrink-0 text-sm font-extrabold",
                    entry.type === "CREDIT"
                      ? "text-[#0F6B4E] dark:text-[#6EE7B7]"
                      : "text-rose-600"
                  )}
                >
                  {entry.type === "CREDIT" ? "+" : "-"}
                  {formatInr(entry.amountInr)}
                </span>
              </div>
            ))}
          </div>
        </section>

        {/* 3. Loyalty Coins */}
        <section className="slicko-glass flex flex-col justify-between rounded-3xl p-6 shadow-sm lg:col-span-3">
          <div>
            <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#C59B27]">
              3 · Loyalty Coins
            </span>
            <div className="mt-2 flex items-center gap-2">
              <Coins className="h-7 w-7 text-[#C59B27]" />
              <span className="tabular-nums font-display text-3xl font-extrabold">
                {smartWallet.coins}
              </span>
            </div>
            <p className="mt-1 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
              10 Coins = ₹10 instant discount · Streak Day {smartWallet.coinStreakDays}/7
            </p>
          </div>
          <Button
            disabled={smartWallet.checkedInToday}
            onClick={checkInCoinStreak}
            className="mt-5 min-h-[44px] w-full bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
          >
            <Flame className="h-4 w-4" />
            {smartWallet.checkedInToday ? "Checked In Today ✓" : "Daily Check-In +50"}
          </Button>
        </section>

        {/* 6. ₹5,000 Pay Later */}
        <section className="slicko-glass flex flex-col justify-between rounded-3xl p-6 shadow-sm lg:col-span-4">
          <div>
            <div className="flex items-center justify-between gap-2">
              <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#C59B27]">
                6 · Slicko Pay Later
              </span>
              <button
                type="button"
                onClick={togglePayLater}
                className={cn(
                  "rounded-full px-3 py-1 text-[11px] font-extrabold",
                  smartWallet.payLaterEnabled
                    ? "bg-[#0F6B4E] text-white"
                    : "bg-black/10 text-[#6E5258]"
                )}
              >
                {smartWallet.payLaterEnabled ? "Active" : "Paused"}
              </button>
            </div>
            <p className="tabular-nums mt-2 font-display text-2xl font-extrabold">
              {formatInr(payLaterAvailable)}{" "}
              <span className="text-xs font-semibold text-[#6E5258] dark:text-[#C8B5BC]">
                / {formatInr(smartWallet.payLaterLimitInr)} available
              </span>
            </p>
            <div className="mt-3 h-2 w-full overflow-hidden rounded-full bg-[#EDE1D9] dark:bg-[#3A2029]">
              <div
                style={{ width: `${payLaterPct}%` }}
                className="h-full rounded-full bg-[#6E1A2B] dark:bg-[#E2B84B]"
              />
            </div>
            <p className="tabular-nums mt-2 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
              Used this cycle: {formatInr(smartWallet.payLaterUsedInr)} · 0% interest if paid by 5th of next month.
            </p>
          </div>
          <div className="mt-4 flex items-center gap-2 rounded-xl bg-[#FCF6E3]/80 px-3 py-2 text-xs font-bold text-[#3A1D24] dark:bg-[#2B2111] dark:text-[#F8E09B]">
            <CreditCard className="h-4 w-4 text-[#C59B27]" />
            Ready as 1-tap payment rail in Checkout
          </div>
        </section>
      </div>

      {/* Row 3: Module 7 (UPI Hub & QR), Module 8 (VPA Verification), Module 9 (4-Digit Security PIN) */}
      <div className="grid gap-6 lg:grid-cols-12">
        {/* 7 & 8. UPI Hub, QR & VPA Verification */}
        <section className="slicko-glass rounded-3xl p-6 shadow-sm lg:col-span-7">
          <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#C59B27]">
            7 &amp; 8 · UPI Hub, Scan QR &amp; VPA Verification
          </span>
          <div className="mt-4 grid gap-5 sm:grid-cols-12">
            <div className="space-y-3 sm:col-span-7">
              <label className="block text-xs font-bold">
                Linked Primary UPI Handle (VPA)
              </label>
              <div className="flex gap-2">
                <Input
                  value={vpaInput}
                  onChange={(e) => setVpaInput(e.target.value)}
                  placeholder={smartWallet.upiVpa || "yourname@okhdfcbank"}
                />
                <Button
                  type="button"
                  onClick={() => verifyWalletUpi(vpaInput)}
                  className="bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
                >
                  Verify
                </Button>
              </div>
              <p
                className={cn(
                  "flex items-center gap-1.5 text-xs font-bold",
                  smartWallet.upiVerified
                    ? "text-[#0F6B4E] dark:text-[#6EE7B7]"
                    : "text-rose-600"
                )}
              >
                <CheckCircle2 className="h-4 w-4" />
                {smartWallet.upiVerified
                  ? `Verified VPA: ${smartWallet.upiVpa} (NPCI Instant)`
                  : "Enter a valid UPI ID to enable instant refunds"}
              </p>
            </div>

            <div className="flex items-center gap-3 rounded-2xl border border-[rgba(197,155,39,0.3)] bg-white/85 p-3.5 dark:bg-[#241219] sm:col-span-5">
              <div className="flex h-16 w-16 shrink-0 items-center justify-center rounded-xl bg-[#F9EBEE] text-[#6E1A2B] dark:bg-[#2E1720] dark:text-[#E2B84B]">
                <QrCode className="h-11 w-11" />
              </div>
              <div className="text-xs">
                <p className="font-extrabold">Slicko UPI QR</p>
                <p className="font-mono text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                  slicko.retail@icici
                </p>
                <p className="mt-0.5 text-[10px] font-bold text-[#0F6B4E] dark:text-[#6EE7B7]">
                  Zero Convenience Fee
                </p>
              </div>
            </div>
          </div>
        </section>

        {/* 9. 4-Digit Security PIN */}
        <section className="slicko-glass rounded-3xl p-6 shadow-sm lg:col-span-5">
          <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#C59B27]">
            9 · 4-Digit Security PIN
          </span>
          <div className="mt-2 flex items-center gap-2">
            <Lock className="h-4 w-4 text-[#0F6B4E]" />
            <h2 className="font-display text-base font-extrabold">
              Wallet &amp; Pay Later PIN Guard
            </h2>
          </div>
          <p className="mt-1 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
            Status:{" "}
            <strong className="text-[#0F6B4E] dark:text-[#6EE7B7]">
              {smartWallet.securityPinSet ? "Active & Encrypted" : "Not Set"}
            </strong>
          </p>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              if (setWalletSecurityPin(pinInput)) setPinInput("");
            }}
            className="mt-4 flex gap-2"
          >
            <Input
              type="password"
              inputMode="numeric"
              maxLength={4}
              value={pinInput}
              onChange={(e) => setPinInput(e.target.value.replace(/\D/g, "").slice(0, 4))}
              placeholder="Enter new 4-digit PIN"
              className="font-mono tracking-widest"
            />
            <Button
              type="submit"
              variant="outline"
              className="min-h-[44px] border-[#6E1A2B] text-[#6E1A2B] dark:border-[#E2B84B] dark:text-[#E2B84B]"
            >
              <KeyRound className="h-4 w-4" /> Set PIN
            </Button>
          </form>
        </section>
      </div>

      {/* Row 4: Module 4 (Collected Offers) & Module 10 (Partner Bank Offers) */}
      <div className="grid gap-6 lg:grid-cols-12">
        {/* 4. Collected Offers */}
        <section className="slicko-glass rounded-3xl p-6 shadow-sm lg:col-span-6">
          <div className="flex items-center gap-2">
            <BadgePercent className="h-5 w-5 text-[#C59B27]" />
            <div>
              <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#C59B27]">
                4 · Collected Offers Vault
              </span>
              <h2 className="font-display text-lg font-extrabold">
                Auto-Apply Coupons &amp; Cashback
              </h2>
            </div>
          </div>
          <div className="mt-4 space-y-2.5">
            {WALLET_OFFERS.map((offer) => {
              const collected = smartWallet.collectedOfferIds.includes(offer.id);
              return (
                <div
                  key={offer.id}
                  className="flex items-center justify-between gap-3 rounded-2xl border border-[rgba(197,155,39,0.28)] bg-white/85 p-3.5 dark:bg-[#241219]"
                >
                  <div>
                    <p className="text-xs font-extrabold">{offer.title}</p>
                    <p className="text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                      {offer.subtitle} · Code{" "}
                      <span className="font-mono font-bold">{offer.code}</span>
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => toggleCollectOffer(offer.id, offer.title)}
                    className={cn(
                      "min-h-[38px] shrink-0 rounded-full px-3.5 text-xs font-extrabold transition",
                      collected
                        ? "bg-[#0F6B4E] text-white"
                        : "border border-[#6E1A2B] text-[#6E1A2B] hover:bg-[#6E1A2B] hover:text-white dark:border-[#E2B84B] dark:text-[#E2B84B]"
                    )}
                  >
                    {collected ? "Collected ✓" : "Collect"}
                  </button>
                </div>
              );
            })}
          </div>
        </section>

        {/* 10. Partner Bank Offers */}
        <section className="slicko-glass rounded-3xl p-6 shadow-sm lg:col-span-6">
          <div className="flex items-center gap-2">
            <Landmark className="h-5 w-5 text-[#C59B27]" />
            <div>
              <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#C59B27]">
                10 · Partner Bank Offers
              </span>
              <h2 className="font-display text-lg font-extrabold">
                Instant Card &amp; No-Cost EMI Partners
              </h2>
            </div>
          </div>
          <div className="mt-4 grid gap-3 sm:grid-cols-2">
            {PARTNER_BANKS.map((item) => (
              <div
                key={item.bank}
                className="rounded-2xl border border-[rgba(197,155,39,0.28)] bg-white/85 p-3.5 dark:bg-[#241219]"
              >
                <p className="font-display text-sm font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
                  {item.bank}
                </p>
                <p className="mt-1 text-xs font-semibold">{item.offer}</p>
                <p className="tabular-nums mt-1 text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                  Min. order {item.min}
                </p>
              </div>
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}
