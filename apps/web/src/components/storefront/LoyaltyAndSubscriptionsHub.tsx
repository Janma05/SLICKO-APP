"use client";

import { useState } from "react";
import {
  CheckCircle2,
  Copy,
  Crown,
  Gift,
  MessageCircle,
  Pause,
  Play,
  RefreshCw,
  Repeat,
  SkipForward,
  Sparkles,
  Zap,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { getReferralCode } from "@/lib/account-vault";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { cn, formatInr } from "@/lib/utils";

const VIP_TIERS = [
  {
    key: "SILVER" as const,
    name: "Silver Member",
    minSpend: 0,
    cashback: "1% Cashback",
    perks: "Early Flash Drop alerts + Free Standard Delivery",
  },
  {
    key: "GOLD" as const,
    name: "Gold Member",
    minSpend: 5000,
    cashback: "1.5% Cashback",
    perks: "Priority Bengaluru support + Free Size Exchanges",
  },
  {
    key: "EMERALD_VIP" as const,
    name: "Emerald VIP",
    minSpend: 10000,
    cashback: "2% Cashback Coins",
    perks: "FREE 60-Min Express Delivery + Zero-Wait Refunds",
  },
];

export function LoyaltyAndSubscriptionsHub() {
  const {
    user,
    vipTier,
    subscriptions,
    skipSubscriptionCycle,
    swapSubscriptionVariant,
    togglePauseSubscription,
    claimReferralBonus,
    pushToast,
  } = useSlicko();
  const [copied, setCopied] = useState(false);

  const referralCode = getReferralCode(user?.fullName);

  const handleCopyCode = async () => {
    try {
      if (typeof navigator !== "undefined" && navigator.clipboard) {
        await navigator.clipboard.writeText(referralCode);
      }
    } catch {
      // Fallback safely
    }
    setCopied(true);
    pushToast({
      title: "Referral Code Copied!",
      description: `Share ${referralCode} to earn ₹250 Slicko Cash per friend.`,
      tone: "emerald",
    });
    setTimeout(() => setCopied(false), 2500);
  };

  const handleWhatsAppRefer = () => {
    const text = `Shop on Slicko Bengaluru and get ₹250 instant Slicko Cash! Use my code ${referralCode} at checkout: https://slicko.in/?ref=${referralCode}`;
    if (typeof window !== "undefined") {
      window.open(
        `https://wa.me/?text=${encodeURIComponent(text)}`,
        "_blank",
        "noopener,noreferrer"
      );
    }
    pushToast({
      title: "WhatsApp Referral Invite Ready",
      description: "Your friends get ₹250 off and you earn ₹250 Slicko Cash.",
      tone: "emerald",
    });
  };

  return (
    <div className="space-y-6">
      {/* 1. Tiered VIP Virtual Pass + Viral Refer & Earn Row */}
      <div className="grid gap-6 lg:grid-cols-12">
        {/* Virtual VIP Pass */}
        <section className="relative overflow-hidden rounded-3xl border border-slicko-emerald/35 bg-gradient-to-br from-[#082E22] via-slicko-emerald to-[#0C4E39] p-6 text-white shadow-xl lg:col-span-7">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div>
              <span className="inline-flex items-center gap-1.5 rounded-full bg-white/15 px-3 py-1 text-[11px] font-extrabold uppercase tracking-wider text-[#A7F3D0]">
                <Crown className="h-3.5 w-3.5" />
                Slicko Loyalty Pass
              </span>
              <h2 className="mt-2 font-display text-2xl font-extrabold">
                {vipTier === "EMERALD_VIP"
                  ? "Emerald VIP Pass"
                  : vipTier === "GOLD"
                    ? "Gold Pass"
                    : "Silver Pass"}
              </h2>
              <p className="mt-1 text-xs text-white/80">
                Holder: {user?.fullName || "Slicko Member"} · Active Bengaluru Hyperlocal Perks
              </p>
            </div>
            <div className="rounded-2xl bg-black/25 px-4 py-2.5 text-right backdrop-blur">
              <p className="text-[10px] font-bold uppercase tracking-wider text-white/75">
                Wallet Balance
              </p>
              <p className="tabular-nums font-display text-2xl font-extrabold text-[#A7F3D0]">
                {formatInr(user?.slickoCashInr ?? 0)}
              </p>
            </div>
          </div>

          <div className="mt-5 grid gap-2.5 sm:grid-cols-3">
            {VIP_TIERS.map((tier) => {
              const current = tier.key === vipTier;
              return (
                <div
                  key={tier.key}
                  className={cn(
                    "rounded-2xl border p-3 transition",
                    current
                      ? "border-[#A7F3D0] bg-white/15 shadow-sm"
                      : "border-white/15 bg-black/15 opacity-80"
                  )}
                >
                  <div className="flex items-center justify-between gap-1">
                    <p className="text-xs font-extrabold">{tier.name}</p>
                    {current && (
                      <CheckCircle2 className="h-3.5 w-3.5 text-[#A7F3D0]" />
                    )}
                  </div>
                  <p className="mt-1 text-[11px] font-bold text-[#A7F3D0]">
                    {tier.cashback}
                  </p>
                  <p className="mt-0.5 text-[10px] leading-relaxed text-white/80">
                    {tier.perks}
                  </p>
                </div>
              );
            })}
          </div>

          <div className="mt-4 flex flex-wrap items-center gap-3 rounded-2xl bg-black/20 px-4 py-2.5 text-xs">
            <Zap className="h-4 w-4 text-amber-300" />
            <span>
              <strong>Active Perk:</strong> FREE 60-Min Express Bengaluru delivery
              applied automatically at Checkout.
            </span>
          </div>
        </section>

        {/* Viral Refer & Earn ₹250 Card */}
        <section className="flex flex-col justify-between rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-5">
          <div>
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <Gift className="h-5 w-5 text-slicko-emerald" />
                <h2 className="font-display text-lg font-extrabold">
                  Refer &amp; Earn ₹250
                </h2>
              </div>
              <Badge variant="emerald">Instant Credit</Badge>
            </div>
            <p className="mt-2 text-xs leading-relaxed text-[#5C5752] dark:text-[#A6B2AC]">
              Invite your Bengaluru friends to Slicko. They get{" "}
              <strong className="text-[#1C1917] dark:text-white">₹250 off</strong>{" "}
              their first order, and you earn{" "}
              <strong className="text-slicko-emerald dark:text-[#6EE7B7]">
                ₹250 Slicko Cash
              </strong>{" "}
              instantly!
            </p>

            {/* Copyable Referral Code Box */}
            <div className="mt-4 flex items-center justify-between gap-2 rounded-2xl border border-dashed border-slicko-emerald/50 bg-slicko-emerald-soft/45 px-4 py-3 dark:bg-[#132E25]/60">
              <div>
                <p className="text-[10px] font-bold uppercase tracking-wider text-[#5C5752] dark:text-[#A6B2AC]">
                  Your Personal Code
                </p>
                <p className="font-mono text-base font-extrabold tracking-wide text-slicko-emerald dark:text-[#6EE7B7]">
                  {referralCode}
                </p>
              </div>
              <Button
                type="button"
                size="sm"
                variant="secondary"
                onClick={handleCopyCode}
              >
                <Copy className="h-3.5 w-3.5" />
                {copied ? "Copied!" : "Copy"}
              </Button>
            </div>
          </div>

          <div className="mt-5 space-y-2.5">
            <Button
              type="button"
              className="w-full"
              onClick={handleWhatsAppRefer}
            >
              <MessageCircle className="h-4 w-4" />
              Share Invite on WhatsApp
            </Button>
            <Button
              type="button"
              variant="outline"
              className="w-full"
              onClick={claimReferralBonus}
            >
              <Sparkles className="h-4 w-4 text-slicko-emerald" />
              Simulate Friend Signup (+₹250 Cash)
            </Button>
          </div>
        </section>
      </div>

      {/* 2. Smart Replenishment ("Subscribe & Save 10%") Dashboard */}
      <section className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2.5">
            <div className="flex h-10 w-10 items-center justify-center rounded-2xl bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
              <Repeat className="h-5 w-5" />
            </div>
            <div>
              <h2 className="font-display text-lg font-extrabold">
                Smart Replenishment · Subscribe &amp; Save 10%
              </h2>
              <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                Auto-delivered essentials with 1-tap Skip Cycle, Swap Variant, or Pause
              </p>
            </div>
          </div>
          <Badge variant="emerald">
            {subscriptions.filter((s) => s.status === "ACTIVE").length} Active Plans
          </Badge>
        </div>

        <div className="mt-5 grid gap-4 md:grid-cols-2">
          {subscriptions.map((sub) => {
            const paused = sub.status === "PAUSED";
            return (
              <div
                key={sub.id}
                className={cn(
                  "rounded-2xl border p-4 transition",
                  paused
                    ? "border-[#E7E2DA] bg-slicko-cream/30 opacity-80 dark:border-slicko-oled-border dark:bg-[#0F1614]/50"
                    : "border-slicko-emerald/30 bg-slicko-cream/40 dark:border-slicko-emerald/35 dark:bg-[#0F1614]"
                )}
              >
                <div className="flex items-start gap-3.5">
                  <img
                    src={sub.imageUrl}
                    alt={sub.productTitle}
                    className="h-16 w-16 shrink-0 rounded-xl object-cover"
                  />
                  <div className="min-w-0 flex-1">
                    <div className="flex flex-wrap items-center justify-between gap-1">
                      <span className="text-[10px] font-extrabold uppercase tracking-wider text-slicko-emerald">
                        {sub.brandName} · Every {sub.intervalDays} Days
                      </span>
                      <Badge variant={paused ? "amber" : "emerald"}>
                        {sub.status}
                      </Badge>
                    </div>
                    <p className="mt-0.5 truncate font-display text-sm font-extrabold">
                      {sub.productTitle}
                    </p>
                    <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                      Variant: <span className="font-semibold">{sub.variantLabel}</span> · Next:{" "}
                      <span className="font-semibold text-[#1C1917] dark:text-white">
                        {sub.nextDeliveryDate}
                      </span>
                    </p>
                    <div className="mt-1 flex items-baseline gap-2">
                      <span className="tabular-nums font-display text-sm font-extrabold text-slicko-emerald">
                        {formatInr(sub.discountedPrice)}
                      </span>
                      <span className="tabular-nums text-xs text-[#8A837C] line-through">
                        {formatInr(sub.unitPrice)}
                      </span>
                      <span className="text-[10px] font-bold text-slicko-emerald">
                        Save 10%
                      </span>
                    </div>
                  </div>
                </div>

                {/* 1-Tap Subscription Controls */}
                <div className="mt-3.5 flex flex-wrap gap-2 border-t border-[#E7E2DA] pt-3 dark:border-slicko-oled-border">
                  <Button
                    type="button"
                    size="sm"
                    variant="outline"
                    onClick={() => skipSubscriptionCycle(sub.id)}
                  >
                    <SkipForward className="h-3.5 w-3.5" />
                    Skip Cycle
                  </Button>
                  <Button
                    type="button"
                    size="sm"
                    variant="outline"
                    onClick={() => swapSubscriptionVariant(sub.id)}
                  >
                    <RefreshCw className="h-3.5 w-3.5" />
                    Swap Variant
                  </Button>
                  <Button
                    type="button"
                    size="sm"
                    variant={paused ? "default" : "secondary"}
                    onClick={() => togglePauseSubscription(sub.id)}
                  >
                    {paused ? (
                      <>
                        <Play className="h-3.5 w-3.5" /> Resume
                      </>
                    ) : (
                      <>
                        <Pause className="h-3.5 w-3.5" /> Pause
                      </>
                    )}
                  </Button>
                </div>
              </div>
            );
          })}
        </div>
      </section>
    </div>
  );
}
