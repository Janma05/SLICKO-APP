"use client";

import React, { useState } from "react";
import Link from "next/link";
import { AnimatePresence, motion } from "framer-motion";
import {
  ArrowRight,
  Bookmark,
  Check,
  Gift,
  MessageCircle,
  Minus,
  Plus,
  ShoppingBag,
  Sparkles,
  Tag,
  Trash2,
  X,
} from "lucide-react";
import { SLICKO_EASE } from "@/data/landingSeed";
import { cn, formatInr } from "@/lib/utils";
import { useSlicko } from "@/providers/AppProviders";

interface MiniCartDrawerProps {
  open: boolean;
  onClose: () => void;
}

const CASHBACK_THRESHOLD_INR = 500;
const CASHBACK_REWARD_INR = 100;

const IMPULSE_ADD_CHIPS = [
  {
    id: "imp-socks",
    title: "Combed Cotton No-Show Socks (3-Pack)",
    price: 249,
    mrp: 399,
    tag: "Under ₹299",
  },
  {
    id: "imp-bindi",
    title: "Royal Kundan Velvet Bindi Set",
    price: 179,
    mrp: 299,
    tag: "Wedding Pick",
  },
  {
    id: "imp-wipe",
    title: "Sneaker Care Quick-Wipe Kit (12 pcs)",
    price: 199,
    mrp: 349,
    tag: "Express 60m",
  },
];

export function MiniCartDrawer({ open, onClose }: MiniCartDrawerProps) {
  const {
    cartSummary,
    updateCartQty,
    removeFromCart,
    applyCoupon,
    deliveryPin,
    products,
    addToCart,
    savedForLater,
    saveForLater,
    moveSavedToCart,
    giftWrapEnabled,
    setGiftWrapEnabled,
    pushToast,
  } = useSlicko();
  const [couponInput, setCouponInput] = useState("");

  const cashbackRemaining = Math.max(
    0,
    CASHBACK_THRESHOLD_INR - cartSummary.subtotal
  );
  const cashbackPct = Math.min(
    100,
    Math.round((cartSummary.subtotal / CASHBACK_THRESHOLD_INR) * 100)
  );
  const giftWrapFee = giftWrapEnabled ? 49 : 0;
  const drawerTotal = cartSummary.grandTotal + giftWrapFee;

  const handleApplyCoupon = (e: React.FormEvent) => {
    e.preventDefault();
    if (!couponInput.trim()) return;
    const res = applyCoupon(couponInput.trim());
    if (res.ok) setCouponInput("");
  };

  const handleImpulseAdd = (chip: (typeof IMPULSE_ADD_CHIPS)[number]) => {
    const candidate =
      products.find((p) => p.variants[0]?.sellingPrice <= 1299) ?? products[0];
    if (candidate) {
      addToCart(candidate, candidate.variants[0].id, 1);
      pushToast({
        title: `Added ${chip.title} (₹${chip.price})`,
        description: "Counted toward your ₹500 → ₹100 Smart Wallet cashback!",
        tone: "emerald",
      });
    }
  };

  const handleSharePoll = () => {
    const shareUrl =
      typeof window !== "undefined"
        ? `${window.location.origin}/shared-look/wedding-edit`
        : "https://slicko.in/shared-look/wedding-edit";
    const text = `Help me pick from my Slicko Royal Edit bag! Vote Love It or Skip 👉 ${shareUrl}`;
    if (typeof window !== "undefined") {
      window.open(
        `https://wa.me/?text=${encodeURIComponent(text)}`,
        "_blank",
        "noopener,noreferrer"
      );
    }
    pushToast({
      title: "WhatsApp Vote Poll Link Ready",
      description: "Friends can vote live on /shared-look/wedding-edit.",
      tone: "emerald",
    });
  };

  return (
    <AnimatePresence>
      {open && (
        <div className="fixed inset-0 z-[80] flex justify-end">
          {/* Frosted Backdrop */}
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            onClick={onClose}
            className="fixed inset-0 bg-[#14090D]/60 backdrop-blur-sm"
          />

          {/* Slide-Over Glass Panel */}
          <motion.aside
            initial={{ x: "100%" }}
            animate={{ x: 0 }}
            exit={{ x: "100%" }}
            transition={{ duration: 0.3, ease: SLICKO_EASE }}
            role="dialog"
            aria-modal="true"
            aria-label="Shopping bag drawer"
            className="slicko-glass-strong relative z-10 flex h-full w-full max-w-md flex-col border-l border-[rgba(197,155,39,0.35)] shadow-2xl dark:border-[rgba(226,184,75,0.28)]"
          >
            {/* Header */}
            <div className="flex items-center justify-between border-b border-[rgba(197,155,39,0.28)] px-5 py-4">
              <div className="flex items-center gap-2.5">
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#6E1A2B] text-white shadow-sm dark:bg-[#E2B84B] dark:text-[#14090D]">
                  <ShoppingBag className="h-4 w-4" />
                </div>
                <div>
                  <h2 className="font-display text-base font-extrabold text-[#3A1D24] dark:text-[#F8EFEA]">
                    Your Slicko Bag
                  </h2>
                  <p className="tabular-nums text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                    {cartSummary.itemCount} item
                    {cartSummary.itemCount === 1 ? "" : "s"} · Bengaluru{" "}
                    {deliveryPin}
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={onClose}
                aria-label="Close bag drawer"
                className="flex h-11 w-11 items-center justify-center rounded-full border border-[rgba(197,155,39,0.3)] text-[#3A1D24] hover:bg-[#F9EBEE] dark:text-[#F8EFEA] dark:hover:bg-[#2E1720]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            {/* Animated ₹500 → ₹100 Eligible-Category Cashback Bar */}
            <div className="border-b border-[rgba(197,155,39,0.25)] bg-[#F9EBEE]/70 px-5 py-3 dark:bg-[#241219]/90">
              <div className="mb-1.5 flex items-center justify-between text-xs font-semibold">
                <span className="inline-flex items-center gap-1.5 text-[#3A1D24] dark:text-[#F8EFEA]">
                  <Sparkles className="h-3.5 w-3.5 text-[#C59B27] dark:text-[#E2B84B]" />
                  {cashbackRemaining === 0 ? (
                    <span className="font-bold text-[#0F6B4E] dark:text-[#6EE7B7]">
                      ₹{CASHBACK_REWARD_INR} Smart Wallet Cashback Unlocked!
                    </span>
                  ) : (
                    <>
                      Add{" "}
                      <span className="tabular-nums font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
                        {formatInr(cashbackRemaining)}
                      </span>{" "}
                      to unlock ₹{CASHBACK_REWARD_INR} Cashback
                    </>
                  )}
                </span>
                <span className="tabular-nums text-[11px] font-bold text-[#6E1A2B] dark:text-[#E2B84B]">
                  {cashbackPct}%
                </span>
              </div>
              <div className="h-2 w-full overflow-hidden rounded-full bg-[#EDE1D9] dark:bg-[#3A2029]">
                <motion.div
                  initial={false}
                  animate={{ width: `${cashbackPct}%` }}
                  transition={{ duration: 0.4, ease: SLICKO_EASE }}
                  className="h-full rounded-full bg-gradient-to-r from-[#6E1A2B] via-[#C59B27] to-[#0F6B4E] dark:from-[#E2B84B] dark:to-[#34D399]"
                />
              </div>
            </div>

            {/* Scrollable Body */}
            <div className="flex-1 space-y-4 overflow-y-auto p-4">
              {cartSummary.items.length === 0 ? (
                <div className="flex flex-col items-center justify-center py-10 text-center">
                  <div className="mb-3 flex h-14 w-14 items-center justify-center rounded-2xl bg-[#F9EBEE] text-[#6E1A2B] dark:bg-[#2E1720] dark:text-[#E2B84B]">
                    <ShoppingBag className="h-6 w-6" />
                  </div>
                  <p className="font-display text-base font-bold text-[#3A1D24] dark:text-[#F8EFEA]">
                    Your bag is empty
                  </p>
                  <p className="mt-1 max-w-xs text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                    Add an under-₹299 impulse essential below or explore the Royal Wedding &amp; Festive Edit.
                  </p>
                </div>
              ) : (
                <div className="space-y-3">
                  {cartSummary.items.map((item) => (
                    <motion.div
                      layout
                      key={item.variantId}
                      className="flex gap-3 rounded-2xl border border-[rgba(197,155,39,0.28)] bg-white/95 p-3 shadow-sm dark:border-[rgba(226,184,75,0.22)] dark:bg-[#241219]"
                    >
                      <Link
                        href={`/product/${item.productSlug}`}
                        onClick={onClose}
                        className="h-20 w-20 shrink-0 overflow-hidden rounded-xl bg-[#FDF8F5]"
                      >
                        <img
                          src={item.imageUrl}
                          alt={item.productTitle}
                          className="h-full w-full object-cover"
                        />
                      </Link>

                      <div className="flex min-w-0 flex-1 flex-col justify-between">
                        <div className="flex items-start justify-between gap-2">
                          <div className="min-w-0">
                            <p className="text-[10px] font-bold uppercase tracking-wider text-[#6E1A2B] dark:text-[#E2B84B]">
                              {item.brandName}
                            </p>
                            <Link
                              href={`/product/${item.productSlug}`}
                              onClick={onClose}
                              className="block truncate font-display text-sm font-bold text-[#3A1D24] dark:text-[#F8EFEA]"
                            >
                              {item.productTitle}
                            </Link>
                            <p className="text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                              Size {item.size} · {item.colorName}
                            </p>
                          </div>
                          <div className="flex items-center gap-1">
                            <button
                              type="button"
                              onClick={() => saveForLater(item.variantId)}
                              aria-label="Save for later"
                              title="Save for Later"
                              className="flex h-8 w-8 items-center justify-center rounded-lg text-[#6E5258] hover:bg-[#F9EBEE] hover:text-[#6E1A2B] dark:text-[#C8B5BC] dark:hover:bg-[#2E1720]"
                            >
                              <Bookmark className="h-3.5 w-3.5" />
                            </button>
                            <button
                              type="button"
                              onClick={() => removeFromCart(item.variantId)}
                              aria-label={`Remove ${item.productTitle}`}
                              className="flex h-8 w-8 items-center justify-center rounded-lg text-[#6E5258] hover:bg-rose-50 hover:text-rose-600 dark:hover:bg-rose-500/15"
                            >
                              <Trash2 className="h-3.5 w-3.5" />
                            </button>
                          </div>
                        </div>

                        <div className="mt-2 flex items-center justify-between">
                          <div className="flex items-center rounded-full border border-[rgba(197,155,39,0.3)] bg-[#FDF8F5] p-0.5 dark:bg-[#14090D]">
                            <button
                              type="button"
                              onClick={() =>
                                updateCartQty(item.variantId, item.quantity - 1)
                              }
                              aria-label="Decrease quantity"
                              className="flex h-7 w-7 items-center justify-center rounded-full hover:bg-white dark:hover:bg-[#241219]"
                            >
                              <Minus className="h-3 w-3" />
                            </button>
                            <span className="tabular-nums min-w-[24px] text-center text-xs font-bold">
                              {item.quantity}
                            </span>
                            <button
                              type="button"
                              onClick={() =>
                                updateCartQty(item.variantId, item.quantity + 1)
                              }
                              aria-label="Increase quantity"
                              className="flex h-7 w-7 items-center justify-center rounded-full hover:bg-white dark:hover:bg-[#241219]"
                            >
                              <Plus className="h-3 w-3" />
                            </button>
                          </div>

                          <span className="tabular-nums font-display text-sm font-extrabold text-[#3A1D24] dark:text-[#F8EFEA]">
                            {formatInr(item.unitPrice * item.quantity)}
                          </span>
                        </div>
                      </div>
                    </motion.div>
                  ))}
                </div>
              )}

              {/* Under-₹299 Impulse-Add Chips */}
              <div className="rounded-2xl border border-[rgba(197,155,39,0.28)] bg-white/90 p-3.5 dark:bg-[#241219]">
                <p className="mb-2 text-[11px] font-extrabold uppercase tracking-wider text-[#6E1A2B] dark:text-[#E2B84B]">
                  Quick Impulse Adds Under ₹299
                </p>
                <div className="space-y-2">
                  {IMPULSE_ADD_CHIPS.map((chip) => (
                    <div
                      key={chip.id}
                      className="flex items-center justify-between gap-2 rounded-xl border border-[#EDE1D9] bg-[#FDF8F5]/70 px-3 py-2 dark:border-[#3A2029] dark:bg-[#14090D]"
                    >
                      <div className="min-w-0">
                        <p className="truncate text-xs font-bold text-[#3A1D24] dark:text-[#F8EFEA]">
                          {chip.title}
                        </p>
                        <p className="tabular-nums text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                          <span className="font-bold text-[#6E1A2B] dark:text-[#E2B84B]">
                            ₹{chip.price}
                          </span>{" "}
                          <span className="line-through opacity-70">₹{chip.mrp}</span> ·{" "}
                          {chip.tag}
                        </p>
                      </div>
                      <button
                        type="button"
                        onClick={() => handleImpulseAdd(chip)}
                        className="slicko-press min-h-[34px] shrink-0 rounded-full bg-[#6E1A2B] px-3 py-1 text-[11px] font-bold text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
                      >
                        + Add
                      </button>
                    </div>
                  ))}
                </div>
              </div>

              {/* +₹49 Royal Gift Wrap & WhatsApp Ask for Votes */}
              <div className="grid gap-2.5 sm:grid-cols-2">
                <label className="flex cursor-pointer items-center justify-between gap-2 rounded-2xl border border-[rgba(197,155,39,0.3)] bg-white/90 p-3 text-xs dark:bg-[#241219]">
                  <span className="flex items-center gap-2 font-bold">
                    <Gift className="h-4 w-4 text-[#6E1A2B] dark:text-[#E2B84B]" />
                    <span>
                      Gift Wrap <span className="tabular-nums text-[#C59B27]">+₹49</span>
                    </span>
                  </span>
                  <input
                    type="checkbox"
                    checked={giftWrapEnabled}
                    onChange={(e) => setGiftWrapEnabled(e.target.checked)}
                    className="h-4 w-4 accent-[#6E1A2B]"
                  />
                </label>

                <button
                  type="button"
                  onClick={handleSharePoll}
                  className="flex min-h-[44px] items-center justify-center gap-1.5 rounded-2xl border border-[#0F6B4E]/35 bg-[#E6F4EE]/70 px-3 py-2 text-xs font-bold text-[#0F6B4E] transition hover:bg-[#E6F4EE] dark:bg-[#0C2E22] dark:text-[#6EE7B7]"
                >
                  <MessageCircle className="h-4 w-4" />
                  Ask for Votes
                </button>
              </div>

              {/* Save for Later Tray */}
              {savedForLater.length > 0 && (
                <div className="rounded-2xl border border-[rgba(197,155,39,0.28)] bg-white/90 p-3.5 dark:bg-[#241219]">
                  <p className="mb-2 text-[11px] font-extrabold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
                    Saved for Later ({savedForLater.length})
                  </p>
                  <div className="space-y-2">
                    {savedForLater.map((saved) => (
                      <div
                        key={saved.variantId}
                        className="flex items-center justify-between gap-2 rounded-xl bg-[#FDF8F5] px-2.5 py-2 text-xs dark:bg-[#14090D]"
                      >
                        <div className="min-w-0">
                          <p className="truncate font-bold">{saved.productTitle}</p>
                          <p className="tabular-nums text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                            {formatInr(saved.unitPrice)}
                          </p>
                        </div>
                        <button
                          type="button"
                          onClick={() => moveSavedToCart(saved.variantId)}
                          className="shrink-0 rounded-full border border-[#6E1A2B] px-2.5 py-1 text-[11px] font-bold text-[#6E1A2B] hover:bg-[#6E1A2B] hover:text-white dark:border-[#E2B84B] dark:text-[#E2B84B]"
                        >
                          Move to Bag
                        </button>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* Coupon Bar */}
              {cartSummary.items.length > 0 && (
                <div className="rounded-2xl border border-[rgba(197,155,39,0.28)] bg-white/95 p-3.5 dark:bg-[#241219]">
                  <div className="mb-2 flex items-center justify-between">
                    <span className="inline-flex items-center gap-1.5 text-xs font-bold">
                      <Tag className="h-3.5 w-3.5 text-[#6E1A2B] dark:text-[#E2B84B]" />
                      Coupon &amp; Instant Savings
                    </span>
                    {cartSummary.couponCode ? (
                      <span className="inline-flex items-center gap-1 rounded-full bg-[#0F6B4E]/15 px-2 py-0.5 text-[10px] font-bold text-[#0F6B4E] dark:text-[#6EE7B7]">
                        <Check className="h-3 w-3" />
                        {cartSummary.couponCode} (-
                        {formatInr(cartSummary.couponDiscount)})
                      </span>
                    ) : (
                      <button
                        type="button"
                        onClick={() => applyCoupon("SLICKO10")}
                        className="text-[11px] font-bold text-[#6E1A2B] hover:underline dark:text-[#E2B84B]"
                      >
                        Apply SLICKO10 (-₹250)
                      </button>
                    )}
                  </div>
                  <form onSubmit={handleApplyCoupon} className="flex gap-2">
                    <input
                      type="text"
                      value={couponInput}
                      onChange={(e) => setCouponInput(e.target.value)}
                      placeholder="SLICKO10 or FIRST200"
                      className="flex-1 rounded-xl border border-[#EDE1D9] bg-[#FDF8F5] px-3 py-2 text-xs uppercase outline-none focus:border-[#6E1A2B] dark:border-[#3A2029] dark:bg-[#14090D]"
                    />
                    <button
                      type="submit"
                      className="rounded-xl bg-[#6E1A2B] px-3.5 py-2 text-xs font-bold text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
                    >
                      Apply
                    </button>
                  </form>
                </div>
              )}
            </div>

            {/* Footer Totals + Checkout CTA */}
            {cartSummary.items.length > 0 && (
              <div className="border-t border-[rgba(197,155,39,0.3)] bg-white/95 p-5 dark:bg-[#1B0D12]">
                <div className="space-y-1.5 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                  <div className="flex justify-between">
                    <span>Subtotal</span>
                    <span className="tabular-nums font-semibold text-[#3A1D24] dark:text-[#F8EFEA]">
                      {formatInr(cartSummary.subtotal)}
                    </span>
                  </div>
                  {giftWrapFee > 0 && (
                    <div className="flex justify-between">
                      <span>Royal Gift Wrap</span>
                      <span className="tabular-nums font-semibold text-[#6E1A2B] dark:text-[#E2B84B]">
                        +₹49
                      </span>
                    </div>
                  )}
                  <div className="flex items-baseline justify-between border-t border-[rgba(197,155,39,0.25)] pt-2 text-sm font-extrabold text-[#3A1D24] dark:text-[#F8EFEA]">
                    <span>Total Payable</span>
                    <span className="tabular-nums font-display text-lg">
                      {formatInr(drawerTotal)}
                    </span>
                  </div>
                </div>

                <div className="mt-4 flex gap-2">
                  <Link
                    href="/cart"
                    onClick={onClose}
                    className={cn(
                      "flex min-h-[44px] items-center justify-center rounded-full border border-[rgba(197,155,39,0.4)] px-4 text-xs font-bold text-[#3A1D24] transition-colors hover:bg-[#F9EBEE] dark:text-[#F8EFEA] dark:hover:bg-[#2E1720]"
                    )}
                  >
                    Full Cart
                  </Link>
                  <Link
                    href="/checkout"
                    onClick={onClose}
                    className="slicko-press flex min-h-[44px] flex-1 items-center justify-center gap-2 rounded-full bg-[#6E1A2B] px-5 text-xs font-bold text-white shadow-md transition-colors hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D] dark:hover:bg-[#F4D272]"
                  >
                    UPI &amp; Smart Checkout
                    <ArrowRight className="h-4 w-4" />
                  </Link>
                </div>
              </div>
            )}
          </motion.aside>
        </div>
      )}
    </AnimatePresence>
  );
}
