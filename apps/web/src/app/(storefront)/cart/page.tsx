"use client";

import { useState } from "react";
import Link from "next/link";
import {
  ArrowRight,
  Bookmark,
  Crown,
  Gift,
  MessageCircle,
  Minus,
  Plus,
  ShoppingBag,
  Sparkles,
  Tag,
  Trash2,
  Wallet,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { CheckoutProgress } from "@/components/storefront/CheckoutProgress";
import { PinServiceabilityWidget } from "@/components/storefront/PinServiceabilityWidget";
import { BankEmiCalculator } from "@/components/storefront/BankEmiCalculator";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { formatInr, getStockMeta } from "@/lib/utils";

const IMPULSE_CHIPS = [
  { id: "imp-1", label: "Silk Tassel Hair Pin", price: 199 },
  { id: "imp-2", label: "Velvet Bindi Bridal Pack", price: 149 },
  { id: "imp-3", label: "Sneaker Care Wipes (12x)", price: 249 },
];

export default function CartPage() {
  const {
    user,
    vipTier,
    products,
    cartSummary,
    useSlickoCash,
    setUseSlickoCash,
    updateCartQty,
    removeFromCart,
    addToCart,
    applyCoupon,
    savedForLater,
    saveForLater,
    moveSavedToCart,
    giftWrapEnabled,
    setGiftWrapEnabled,
    smartWallet,
    pushToast,
  } = useSlicko();
  const [couponInput, setCouponInput] = useState(
    cartSummary.couponCode || "SLICKO10"
  );

  const cashbackRemaining = Math.max(0, 500 - cartSummary.subtotal);
  const cashbackPct = Math.min(100, Math.round((cartSummary.subtotal / 500) * 100));
  const giftWrapFee = giftWrapEnabled ? 49 : 0;
  const displayGrandTotal = cartSummary.grandTotal + giftWrapFee;

  const handleCouponSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    applyCoupon(couponInput);
  };

  const firstName = user?.fullName?.trim().split(/\s+/)[0] || "";

  const handleSharePollWhatsApp = () => {
    const shareUrl =
      typeof window !== "undefined"
        ? `${window.location.origin}/shared-look/wedding-edit`
        : "https://slicko.in/shared-look/wedding-edit";
    const itemLines = cartSummary.items
      .map(
        (item, index) =>
          `${index + 1}. ${item.productTitle} (${item.size}) — ${formatInr(
            item.unitPrice * item.quantity
          )}`
      )
      .join("\n");
    const text = `Help ${firstName || "me"} decide on this Slicko Bengaluru bag! Vote Love It / Skip 👉 ${shareUrl}\n\n${itemLines}`;
    if (typeof window !== "undefined") {
      window.open(
        `https://wa.me/?text=${encodeURIComponent(text)}`,
        "_blank",
        "noopener,noreferrer"
      );
    }
    pushToast({
      title: "WhatsApp Vote Poll Shared!",
      description: "Friends can vote live on /shared-look/wedding-edit.",
      tone: "emerald",
    });
  };

  const availableCash = Math.max(user?.slickoCashInr ?? 0, smartWallet.balanceInr);

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <CheckoutProgress currentStep={1} />

      <div className="mb-6 flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="font-display text-3xl font-extrabold tracking-tight">
            {firstName ? `${firstName}’s Shopping Cart` : "Your Shopping Cart"}
          </h1>
          <p className="tabular-nums mt-1 text-sm text-[#6E5258] dark:text-[#C8B5BC]">
            {cartSummary.itemCount} item{cartSummary.itemCount === 1 ? "" : "s"} reserved
            with live Bengaluru dark-store stock
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2.5">
          {cartSummary.items.length > 0 && (
            <>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={handleSharePollWhatsApp}
                className="min-h-[40px] border-[#0F6B4E]/40 text-[#0F6B4E] hover:bg-[#E6F4EE] dark:text-[#6EE7B7]"
              >
                <MessageCircle className="h-4 w-4" />
                Ask for Votes (WhatsApp)
              </Button>
              <Link
                href="/shared-look/wedding-edit"
                className="inline-flex min-h-[40px] items-center rounded-full border border-[rgba(197,155,39,0.4)] px-3.5 text-xs font-bold hover:bg-[#F9EBEE] dark:hover:bg-[#2E1720]"
              >
                Preview Vote Page
              </Link>
            </>
          )}
          <Link
            href="/shop"
            className="text-sm font-bold text-[#6E1A2B] hover:underline dark:text-[#E2B84B]"
          >
            ← Continue Shopping
          </Link>
        </div>
      </div>

      {/* Live Animated ₹500 → ₹100 Cashback Progress Bar */}
      <div className="slicko-glass mb-6 rounded-2xl p-4">
        <div className="mb-1.5 flex flex-wrap items-center justify-between gap-2 text-xs font-bold">
          <span className="inline-flex items-center gap-1.5">
            <Sparkles className="h-4 w-4 text-[#C59B27]" />
            {cashbackRemaining === 0 ? (
              <span className="text-[#0F6B4E] dark:text-[#6EE7B7]">
                ₹100 Eligible-Category Smart Wallet Cashback Unlocked!
              </span>
            ) : (
              <>
                Add{" "}
                <span className="tabular-nums font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
                  {formatInr(cashbackRemaining)}
                </span>{" "}
                more to unlock ₹100 Smart Wallet Cashback
              </>
            )}
          </span>
          <span className="tabular-nums text-[#6E1A2B] dark:text-[#E2B84B]">
            {cashbackPct}%
          </span>
        </div>
        <div className="h-2.5 w-full overflow-hidden rounded-full bg-[#EDE1D9] dark:bg-[#3A2029]">
          <div
            style={{ width: `${cashbackPct}%` }}
            className="h-full rounded-full bg-gradient-to-r from-[#6E1A2B] via-[#C59B27] to-[#0F6B4E] transition-all duration-500"
          />
        </div>
      </div>

      {cartSummary.items.length === 0 ? (
        <div className="slicko-glass rounded-3xl p-14 text-center shadow-sm">
          <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-[#F9EBEE] text-[#6E1A2B] dark:bg-[#2E1720] dark:text-[#E2B84B]">
            <ShoppingBag className="h-7 w-7" />
          </div>
          <h2 className="mt-4 font-display text-2xl font-bold">
            Your cart is empty
          </h2>
          <p className="mt-1 text-sm text-[#6E5258] dark:text-[#C8B5BC]">
            Explore Royal Banarasi Sarees, Seiko watches, and Bengaluru 60-Min Express drops.
          </p>
          <Link href="/shop" className="mt-6 inline-block">
            <Button
              size="lg"
              className="min-h-[48px] bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
            >
              Browse Products <ArrowRight className="h-4 w-4" />
            </Button>
          </Link>
        </div>
      ) : (
        <div className="grid gap-8 lg:grid-cols-12">
          <div className="space-y-4 lg:col-span-8">
            <PinServiceabilityWidget />

            {cartSummary.items.map((item) => {
              const stockMeta = getStockMeta(item.availableQty);
              return (
                <div
                  key={item.variantId}
                  className="slicko-glass flex flex-col gap-4 rounded-2xl p-4 shadow-sm sm:flex-row sm:items-center"
                >
                  <Link
                    href={`/product/${item.productSlug}`}
                    className="h-24 w-24 shrink-0 overflow-hidden rounded-xl bg-[#FDF8F5]"
                  >
                    <img
                      src={item.imageUrl}
                      alt={item.productTitle}
                      className="h-full w-full object-cover"
                    />
                  </Link>

                  <div className="min-w-0 flex-1 space-y-1">
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#6E1A2B] dark:text-[#E2B84B]">
                        {item.brandName}
                      </span>
                      <Badge variant={stockMeta.tone}>{stockMeta.label}</Badge>
                    </div>
                    <Link
                      href={`/product/${item.productSlug}`}
                      className="block truncate font-display text-base font-bold hover:text-[#6E1A2B] dark:hover:text-[#E2B84B]"
                    >
                      {item.productTitle}
                    </Link>
                    <p className="text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                      Size: <span className="font-semibold">{item.size}</span> · Color:{" "}
                      <span className="font-semibold">{item.colorName}</span>
                    </p>
                  </div>

                  <div className="flex items-center justify-between gap-4 sm:flex-col sm:items-end">
                    <div className="text-right">
                      <p className="tabular-nums font-display text-lg font-extrabold">
                        {formatInr(item.unitPrice * item.quantity)}
                      </p>
                      <p className="tabular-nums text-xs text-[#8A837C] line-through">
                        {formatInr(item.mrp * item.quantity)}
                      </p>
                    </div>

                    <div className="flex items-center gap-1.5">
                      <div className="inline-flex h-10 items-center rounded-xl border border-[rgba(197,155,39,0.3)] bg-white/80 dark:bg-[#14090D]">
                        <button
                          type="button"
                          aria-label="Decrease quantity"
                          onClick={() =>
                            updateCartQty(item.variantId, item.quantity - 1)
                          }
                          className="flex h-full w-9 items-center justify-center hover:text-[#6E1A2B]"
                        >
                          <Minus className="h-3.5 w-3.5" />
                        </button>
                        <span className="tabular-nums w-8 text-center text-xs font-bold">
                          {item.quantity}
                        </span>
                        <button
                          type="button"
                          aria-label="Increase quantity"
                          disabled={item.quantity >= item.availableQty}
                          onClick={() =>
                            updateCartQty(item.variantId, item.quantity + 1)
                          }
                          className="flex h-full w-9 items-center justify-center hover:text-[#6E1A2B] disabled:opacity-40"
                        >
                          <Plus className="h-3.5 w-3.5" />
                        </button>
                      </div>

                      <button
                        type="button"
                        aria-label="Save for later"
                        title="Save for Later"
                        onClick={() => saveForLater(item.variantId)}
                        className="flex h-10 w-10 items-center justify-center rounded-xl text-[#6E5258] hover:bg-[#F9EBEE] hover:text-[#6E1A2B] dark:text-[#C8B5BC]"
                      >
                        <Bookmark className="h-4 w-4" />
                      </button>

                      <button
                        type="button"
                        aria-label="Remove item"
                        onClick={() => removeFromCart(item.variantId)}
                        className="flex h-10 w-10 items-center justify-center rounded-xl text-[#8A837C] hover:bg-rose-50 hover:text-rose-600 dark:hover:bg-rose-950/40"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </div>
                  </div>
                </div>
              );
            })}

            {/* Under-₹299 Impulse Add Chips */}
            <div className="slicko-glass rounded-2xl p-5">
              <p className="mb-3 text-xs font-extrabold uppercase tracking-wider text-[#6E1A2B] dark:text-[#E2B84B]">
                Boost Your Cashback · Under-₹299 Impulse Adds
              </p>
              <div className="flex flex-wrap gap-2">
                {IMPULSE_CHIPS.map((chip) => (
                  <button
                    key={chip.id}
                    type="button"
                    onClick={() => {
                      const p = products[products.length - 1] ?? products[0];
                      if (p) addToCart(p, p.variants[0].id, 1);
                      pushToast({
                        title: `Added ${chip.label} (₹${chip.price})`,
                        description: "Added to your Bengaluru Express bag.",
                        tone: "emerald",
                      });
                    }}
                    className="slicko-press inline-flex min-h-[40px] items-center gap-2 rounded-full border border-[rgba(197,155,39,0.4)] bg-white/85 px-4 py-1.5 text-xs font-bold hover:border-[#6E1A2B] dark:bg-[#241219]"
                  >
                    <span>{chip.label}</span>
                    <span className="tabular-nums font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
                      + ₹{chip.price}
                    </span>
                  </button>
                ))}
              </div>
            </div>

            {/* Save for Later Tray */}
            {savedForLater.length > 0 && (
              <div className="slicko-glass rounded-2xl p-5">
                <h2 className="font-display text-base font-extrabold">
                  Saved for Later ({savedForLater.length})
                </h2>
                <div className="mt-3 space-y-2.5">
                  {savedForLater.map((saved) => (
                    <div
                      key={saved.variantId}
                      className="flex items-center justify-between gap-3 rounded-xl border border-[rgba(197,155,39,0.25)] bg-white/80 p-3 dark:bg-[#241219]"
                    >
                      <div className="flex items-center gap-3">
                        <img
                          src={saved.imageUrl}
                          alt={saved.productTitle}
                          className="h-12 w-12 rounded-lg object-cover"
                        />
                        <div className="text-xs">
                          <p className="font-bold">{saved.productTitle}</p>
                          <p className="tabular-nums text-[#6E5258] dark:text-[#C8B5BC]">
                            {formatInr(saved.unitPrice)} · Size {saved.size}
                          </p>
                        </div>
                      </div>
                      <Button
                        size="sm"
                        variant="outline"
                        onClick={() => moveSavedToCart(saved.variantId)}
                      >
                        Move to Cart
                      </Button>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {/* Coupon Box */}
            <div className="slicko-glass rounded-2xl p-5">
              <div className="flex items-center gap-2 text-sm font-bold">
                <Tag className="h-4 w-4 text-[#6E1A2B] dark:text-[#E2B84B]" />
                Apply Slicko Coupon
              </div>
              <form onSubmit={handleCouponSubmit} className="mt-3 flex gap-2">
                <Input
                  value={couponInput}
                  onChange={(e) => setCouponInput(e.target.value.toUpperCase())}
                  placeholder="Enter code (e.g. SLICKO10)"
                  className="font-mono font-bold uppercase"
                />
                <Button
                  type="submit"
                  className="bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
                >
                  Apply
                </Button>
                {cartSummary.couponCode && (
                  <Button
                    type="button"
                    variant="outline"
                    onClick={() => {
                      setCouponInput("");
                      applyCoupon("");
                    }}
                  >
                    Remove
                  </Button>
                )}
              </form>
              <div className="mt-3 flex flex-wrap gap-2">
                {["SLICKO10", "FIRST200", "UPI50"].map((code) => (
                  <button
                    key={code}
                    type="button"
                    onClick={() => {
                      setCouponInput(code);
                      applyCoupon(code);
                    }}
                    className="rounded-full border border-dashed border-[#C59B27] bg-[#FCF6E3]/80 px-3 py-1 font-mono text-xs font-bold text-[#6E1A2B] dark:bg-[#2B2111] dark:text-[#E2B84B]"
                  >
                    {code}
                  </button>
                ))}
              </div>
            </div>

            <BankEmiCalculator amountInr={displayGrandTotal} />
          </div>

          {/* Right: Sticky Order Summary */}
          <aside className="lg:col-span-4">
            <div className="slicko-glass sticky top-36 space-y-5 rounded-3xl p-6 shadow-sm">
              <div className="flex items-center justify-between gap-2">
                <h2 className="font-display text-lg font-extrabold">Order Summary</h2>
                {vipTier === "EMERALD_VIP" && (
                  <Badge variant="emerald">
                    <Crown className="h-3 w-3" /> Royal VIP
                  </Badge>
                )}
              </div>

              {/* +₹49 Royal Gift Wrap Toggle */}
              <label className="flex cursor-pointer items-center justify-between gap-3 rounded-2xl border border-[rgba(197,155,39,0.35)] bg-[#FCF6E3]/70 p-3.5 text-xs dark:bg-[#2B2111]/70">
                <div className="flex items-center gap-2.5">
                  <Gift className="h-4 w-4 text-[#6E1A2B] dark:text-[#E2B84B]" />
                  <div>
                    <p className="font-extrabold">Add Royal Bridal Gift Wrap</p>
                    <p className="tabular-nums text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
                      Satin ribbon box + custom message (+₹49)
                    </p>
                  </div>
                </div>
                <input
                  type="checkbox"
                  checked={giftWrapEnabled}
                  onChange={(e) => setGiftWrapEnabled(e.target.checked)}
                  className="h-4 w-4 accent-[#6E1A2B]"
                />
              </label>

              {/* Smart Wallet Balance Toggle */}
              {availableCash > 0 && (
                <label className="flex cursor-pointer items-center justify-between gap-3 rounded-2xl border border-[#0F6B4E]/35 bg-[#E6F4EE]/60 p-3.5 dark:bg-[#0C2E22]/60">
                  <div className="flex items-center gap-2.5">
                    <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#0F6B4E] text-white">
                      <Wallet className="h-4 w-4" />
                    </div>
                    <div>
                      <p className="text-xs font-extrabold">Use Smart Wallet Cash</p>
                      <p className="tabular-nums text-[11px] text-[#0F6B4E] dark:text-[#6EE7B7]">
                        Available: {formatInr(availableCash)}
                      </p>
                    </div>
                  </div>
                  <input
                    type="checkbox"
                    checked={useSlickoCash}
                    onChange={(e) => setUseSlickoCash(e.target.checked)}
                    className="h-4 w-4 accent-[#0F6B4E]"
                  />
                </label>
              )}

              <dl className="space-y-3 text-sm">
                <div className="flex justify-between">
                  <dt className="text-[#6E5258] dark:text-[#C8B5BC]">Subtotal (MRP)</dt>
                  <dd className="tabular-nums font-semibold">
                    {formatInr(cartSummary.mrpTotal)}
                  </dd>
                </div>
                <div className="flex justify-between text-[#0F6B4E] dark:text-[#6EE7B7]">
                  <dt>Discount</dt>
                  <dd className="tabular-nums font-bold">
                    -{formatInr(cartSummary.catalogSavings)}
                  </dd>
                </div>
                <div className="flex justify-between text-[#0F6B4E] dark:text-[#6EE7B7]">
                  <dt>
                    Coupon {cartSummary.couponCode ? `(${cartSummary.couponCode})` : ""}
                  </dt>
                  <dd className="tabular-nums font-bold">
                    -{formatInr(cartSummary.couponDiscount)}
                  </dd>
                </div>
                {giftWrapFee > 0 && (
                  <div className="flex justify-between">
                    <dt className="text-[#6E5258] dark:text-[#C8B5BC]">Royal Gift Wrap</dt>
                    <dd className="tabular-nums font-bold text-[#6E1A2B] dark:text-[#E2B84B]">
                      +₹49
                    </dd>
                  </div>
                )}
                <div className="flex justify-between">
                  <dt className="text-[#6E5258] dark:text-[#C8B5BC]">Delivery</dt>
                  <dd className="tabular-nums font-bold text-[#0F6B4E] dark:text-[#6EE7B7]">
                    {cartSummary.deliveryFee === 0
                      ? "FREE"
                      : formatInr(cartSummary.deliveryFee)}
                  </dd>
                </div>
                <div className="flex justify-between">
                  <dt className="text-[#6E5258] dark:text-[#C8B5BC]">GST (18%)</dt>
                  <dd className="tabular-nums font-semibold">
                    {formatInr(cartSummary.gstAmount)}
                  </dd>
                </div>
                {cartSummary.slickoCashApplied > 0 && (
                  <div className="flex justify-between text-[#0F6B4E] dark:text-[#6EE7B7]">
                    <dt>Smart Wallet Applied</dt>
                    <dd className="tabular-nums font-bold">
                      -{formatInr(cartSummary.slickoCashApplied)}
                    </dd>
                  </div>
                )}

                <div className="flex justify-between border-t border-[rgba(197,155,39,0.28)] pt-3 text-base font-extrabold">
                  <dt>Total Payable</dt>
                  <dd className="tabular-nums font-display text-xl">
                    {formatInr(displayGrandTotal)}
                  </dd>
                </div>
              </dl>

              <Link href="/checkout" className="block">
                <Button
                  size="lg"
                  className="slicko-press min-h-[48px] w-full bg-[#6E1A2B] text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
                >
                  Proceed to 2-Column Checkout
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </Link>
            </div>
          </aside>
        </div>
      )}
    </div>
  );
}
