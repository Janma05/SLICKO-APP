"use client";

import Link from "next/link";
import {
  ArrowRight,
  Heart,
  MapPin,
  Package,
  ShieldCheck,
  Sparkles,
  Wallet,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { LoyaltyAndSubscriptionsHub } from "@/components/storefront/LoyaltyAndSubscriptionsHub";
import { formatInr } from "@/lib/utils";

export default function AccountPage() {
  const { user, orders, wishlistSlugs } = useSlicko();

  if (!user) {
    return (
      <div className="mx-auto max-w-xl px-4 py-16 text-center">
        <h1 className="font-display text-3xl font-extrabold">
          Sign in to your Slicko Account
        </h1>
        <p className="mt-2 text-sm text-[#5C5752] dark:text-[#C8B5BC]">
          View your personalized Bengaluru addresses, Smart Wallet rewards, and live BlueDart order tracking.
        </p>
        <div className="mt-6 flex flex-wrap justify-center gap-3">
          <Link href="/signup">
            <Button size="lg" className="bg-[#6E1A2B] text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]">
              <Sparkles className="h-4 w-4" /> Create Account
            </Button>
          </Link>
          <Link href="/login">
            <Button size="lg" variant="outline">
              Sign In
            </Button>
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-7xl space-y-8 px-4 py-8 sm:px-6 lg:px-8">
      {/* Header Profile Card */}
      <div className="flex flex-col justify-between gap-6 rounded-3xl bg-gradient-to-r from-slicko-emerald to-[#094734] p-7 text-white shadow-xl sm:flex-row sm:items-center sm:p-9">
        <div className="flex items-center gap-4">
          <div className="flex h-16 w-16 items-center justify-center rounded-2xl bg-white/15 font-display text-2xl font-extrabold">
            {user.fullName
              .split(" ")
              .map((w) => w[0])
              .join("")
              .slice(0, 2)}
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h1 className="font-display text-2xl font-extrabold sm:text-3xl">
                {user.fullName}
              </h1>
              {user.isPremium && (
                <Badge className="bg-slicko-gold text-[#1C1917]">
                  Slicko Prime
                </Badge>
              )}
            </div>
            <p className="mt-0.5 text-sm text-white/80">
              {user.email} · {user.phone}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-3 rounded-2xl bg-black/20 px-5 py-3.5 backdrop-blur">
          <Wallet className="h-6 w-6 text-[#A7F3D0]" />
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-wider text-white/75">
              Slicko Cash Balance
            </p>
            <p className="tabular-nums font-display text-2xl font-extrabold">
              {formatInr(user.slickoCashInr)}
            </p>
          </div>
        </div>
      </div>

      {/* Quick Navigation Cards */}
      <div className="grid gap-5 md:grid-cols-3">
        <Link
          href="/account/orders"
          className="group rounded-2xl border border-[#E7E2DA] bg-white p-6 shadow-card transition hover:border-slicko-emerald/50 dark:border-slicko-oled-border dark:bg-slicko-oled-card"
        >
          <div className="flex items-center justify-between">
            <Package className="h-6 w-6 text-slicko-emerald" />
            <span className="tabular-nums text-2xl font-extrabold">
              {orders.length}
            </span>
          </div>
          <h2 className="mt-3 font-display text-lg font-bold">
            Orders &amp; Live Tracking
          </h2>
          <p className="mt-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
            Follow BlueDart deliveries with real-time 4-stage steppers
          </p>
          <span className="mt-4 inline-flex items-center gap-1 text-xs font-bold text-slicko-emerald group-hover:translate-x-1">
            View Orders <ArrowRight className="h-3.5 w-3.5" />
          </span>
        </Link>

        <Link
          href="/account/wishlist"
          className="group rounded-2xl border border-[#E7E2DA] bg-white p-6 shadow-card transition hover:border-slicko-emerald/50 dark:border-slicko-oled-border dark:bg-slicko-oled-card"
        >
          <div className="flex items-center justify-between">
            <Heart className="h-6 w-6 text-rose-500" />
            <span className="tabular-nums text-2xl font-extrabold">
              {wishlistSlugs.length}
            </span>
          </div>
          <h2 className="mt-3 font-display text-lg font-bold">Saved Wishlist</h2>
          <p className="mt-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
            Move all saved favorites to your cart in a single click
          </p>
          <span className="mt-4 inline-flex items-center gap-1 text-xs font-bold text-slicko-emerald group-hover:translate-x-1">
            Open Wishlist <ArrowRight className="h-3.5 w-3.5" />
          </span>
        </Link>

        <Link
          href="/admin"
          className="group rounded-2xl border border-[#E7E2DA] bg-white p-6 shadow-card transition hover:border-slicko-emerald/50 dark:border-slicko-oled-border dark:bg-slicko-oled-card"
        >
          <div className="flex items-center justify-between">
            <ShieldCheck className="h-6 w-6 text-slicko-emerald" />
            <Badge variant="emerald">Staff RBAC</Badge>
          </div>
          <h2 className="mt-3 font-display text-lg font-bold">
            Slicko Admin Portal
          </h2>
          <p className="mt-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
            Manage inventory, live KPIs, and dispatch order statuses
          </p>
          <span className="mt-4 inline-flex items-center gap-1 text-xs font-bold text-slicko-emerald group-hover:translate-x-1">
            Open Admin <ArrowRight className="h-3.5 w-3.5" />
          </span>
        </Link>
      </div>

      {/* Tiered VIP Pass, Refer & Earn ₹250 & Subscribe & Save 10% Dashboard */}
      <LoyaltyAndSubscriptionsHub />

      {/* Saved Bengaluru Addresses */}
      <section className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
        <div className="flex items-center gap-2.5">
          <MapPin className="h-5 w-5 text-slicko-emerald" />
          <h2 className="font-display text-lg font-extrabold">
            Saved Bengaluru Addresses
          </h2>
        </div>
        <div className="mt-4 grid gap-4 sm:grid-cols-2">
          {user.addresses.map((addr) => (
            <div
              key={addr.id}
              className="rounded-2xl border border-[#E7E2DA] bg-slicko-cream/40 p-4 dark:border-slicko-oled-border dark:bg-[#0F1614]"
            >
              <div className="flex items-center justify-between">
                <span className="rounded-full bg-slicko-espresso px-2.5 py-0.5 text-[11px] font-bold text-white">
                  {addr.label}
                </span>
                <span className="tabular-nums text-xs font-extrabold text-slicko-emerald">
                  Bengaluru {addr.pinCode}
                </span>
              </div>
              <p className="mt-2 text-sm font-bold">{addr.fullName}</p>
              <p className="mt-0.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                {addr.street}, {addr.locality}, {addr.city}, {addr.state}
              </p>
              <p className="tabular-nums mt-1 text-xs font-semibold">
                {addr.phone}
              </p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
