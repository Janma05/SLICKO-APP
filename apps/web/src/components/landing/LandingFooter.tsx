"use client";

import React, { useState } from "react";
import Link from "next/link";
import { ArrowRight, Check, Mail, MapPin, Phone } from "lucide-react";
import { SlickoLogo } from "@/components/brand/SlickoLogo";
import { useSlicko } from "@/providers/AppProviders";

const PAYMENT_RAILS = ["UPI", "Visa", "Mastercard", "RuPay", "COD"];

export function LandingFooter() {
  const { pushToast } = useSlicko();
  const [email, setEmail] = useState("");
  const [subscribed, setSubscribed] = useState(false);

  const handleSubscribe = (e: React.FormEvent) => {
    e.preventDefault();
    if (!email.trim() || !email.includes("@")) return;
    setSubscribed(true);
    setEmail("");
    pushToast({
      title: "You're on the Flash Drops list!",
      description: "Early Bengaluru drop alerts & exclusive SLICKO codes unlocked.",
      tone: "emerald",
    });
  };

  return (
    <footer className="mt-10 border-t border-[#E7E2DA] bg-white dark:border-[#24302C] dark:bg-[#101614]">
      <div className="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
        <div className="grid grid-cols-1 gap-10 md:grid-cols-2 lg:grid-cols-12">
          {/* Column 1: Brand Statement */}
          <div className="lg:col-span-4">
            <Link href="/" className="inline-flex items-center bg-transparent">
              <SlickoLogo showTagline />
            </Link>

            <p className="mt-4 max-w-sm text-sm leading-relaxed text-[#57534E] dark:text-[#94A39D]">
              India&apos;s flagship modern retail storefront for curated
              footwear, personal audio, apparel, and everyday essentials—built
              for hyperlocal Bengaluru speed and transparent GST checkout.
            </p>

            {/* Payment Rail Badges */}
            <div className="mt-5 flex flex-wrap gap-1.5">
              {PAYMENT_RAILS.map((rail) => (
                <span
                  key={rail}
                  className="rounded-lg border border-[#E7E2DA] bg-[#F7F3EE] px-2.5 py-1 text-[11px] font-bold text-[#3B261D] dark:border-[#24302C] dark:bg-[#151C1A] dark:text-[#D5DFDB]"
                >
                  {rail}
                </span>
              ))}
            </div>
          </div>

          {/* Column 2: Quick Links */}
          <div className="lg:col-span-2">
            <h3 className="font-display text-sm font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
              Storefront
            </h3>
            <ul className="mt-3.5 space-y-2.5 text-sm text-[#57534E] dark:text-[#94A39D]">
              <li>
                <Link href="/shop" className="hover:text-[#0F6B4E] dark:hover:text-[#34D399]">
                  Shop All
                </Link>
              </li>
              <li>
                <Link href="/categories" className="hover:text-[#0F6B4E] dark:hover:text-[#34D399]">
                  Categories
                </Link>
              </li>
              <li>
                <Link href="/account/wishlist" className="hover:text-[#0F6B4E] dark:hover:text-[#34D399]">
                  Wishlist Boards
                </Link>
              </li>
              <li>
                <Link href="/cart" className="hover:text-[#0F6B4E] dark:hover:text-[#34D399]">
                  Shopping Bag
                </Link>
              </li>
              <li>
                <Link href="/admin" className="hover:text-[#0F6B4E] dark:hover:text-[#34D399]">
                  Admin Portal
                </Link>
              </li>
            </ul>
          </div>

          {/* Column 3: Bengaluru Support */}
          <div className="lg:col-span-3">
            <h3 className="font-display text-sm font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
              Bengaluru Support Hub
            </h3>
            <ul className="mt-3.5 space-y-3 text-sm text-[#57534E] dark:text-[#94A39D]">
              <li className="flex items-start gap-2.5">
                <MapPin className="mt-0.5 h-4 w-4 shrink-0 text-[#0F6B4E] dark:text-[#34D399]" />
                <span>
                  11th Main, Jayanagar 4th Block, Bengaluru, Karnataka 560041
                </span>
              </li>
              <li className="flex items-center gap-2.5">
                <Phone className="h-4 w-4 shrink-0 text-[#0F6B4E] dark:text-[#34D399]" />
                <span className="tabular-nums">+91 80 4123 9800 (8 AM – 10 PM)</span>
              </li>
              <li className="flex items-center gap-2.5">
                <Mail className="h-4 w-4 shrink-0 text-[#0F6B4E] dark:text-[#34D399]" />
                <span>care@slicko.in</span>
              </li>
            </ul>
          </div>

          {/* Column 4: Newsletter Signup */}
          <div className="lg:col-span-3">
            <h3 className="font-display text-sm font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
              Get early access to Flash Drops
            </h3>
            <p className="mt-2 text-xs leading-relaxed text-[#57534E] dark:text-[#94A39D]">
              First-dibs sneaker drops, Bengaluru 60-min express codes, and
              weekly curated bundles. No spam.
            </p>

            <form onSubmit={handleSubscribe} className="mt-4 space-y-2.5">
              <div className="flex items-center overflow-hidden rounded-full border border-[#E7E2DA] bg-[#F7F3EE] p-1 focus-within:border-[#0F6B4E] dark:border-[#24302C] dark:bg-[#151C1A]">
                <input
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@example.com"
                  aria-label="Email address for Flash Drops"
                  className="min-w-0 flex-1 bg-transparent px-3.5 py-1.5 text-xs text-[#1C1917] outline-none placeholder:text-[#78716C] dark:text-[#F3F0EB]"
                />
                <button
                  type="submit"
                  className="inline-flex h-8 shrink-0 items-center gap-1 rounded-full bg-[#3B261D] px-4 text-xs font-bold text-white transition-colors hover:bg-[#0F6B4E] dark:bg-[#0F6B4E] dark:hover:bg-[#137A58]"
                >
                  {subscribed ? (
                    <>
                      <Check className="h-3.5 w-3.5" />
                      Joined
                    </>
                  ) : (
                    <>
                      Join
                      <ArrowRight className="h-3.5 w-3.5" />
                    </>
                  )}
                </button>
              </div>
              {subscribed && (
                <p className="text-[11px] font-semibold text-[#0F6B4E] dark:text-[#34D399]">
                  Subscribed! Watch your inbox for Friday&apos;s Sneaker Vault drop.
                </p>
              )}
            </form>
          </div>
        </div>

        <div className="mt-10 flex flex-col items-center justify-between gap-3 border-t border-[#E7E2DA] pt-6 text-xs text-[#78716C] sm:flex-row dark:border-[#24302C] dark:text-[#84958F]">
          <p>© {new Date().getFullYear()} Slicko Commerce Pvt. Ltd. · Bengaluru, India.</p>
          <div className="flex items-center gap-4">
            <Link href="/contact" className="hover:text-[#0F6B4E]">
              Help Center
            </Link>
            <Link href="/account/orders" className="hover:text-[#0F6B4E]">
              Track Order
            </Link>
            <span>GSTIN: 29AABCS1429B1Z5</span>
          </div>
        </div>
      </div>
    </footer>
  );
}
