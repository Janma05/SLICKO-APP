"use client";

import { Suspense, useMemo, useRef, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import Link from "next/link";
import {
  AlertTriangle,
  ArrowRight,
  Banknote,
  Building2,
  CalendarClock,
  CheckCircle2,
  CreditCard,
  Crown,
  FileSpreadsheet,
  Lock,
  MapPin,
  MessageCircle,
  QrCode,
  RefreshCw,
  ShieldCheck,
  Smartphone,
  Sparkles,
  Truck,
  Wallet,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { INITIAL_ADDRESSES } from "@/lib/catalog-data";
import { slickoApi } from "@/lib/api";
import { validateIndianGstin } from "@/lib/gst-invoice";
import { CheckoutProgress } from "@/components/storefront/CheckoutProgress";
import { BankEmiCalculator } from "@/components/storefront/BankEmiCalculator";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import type { B2bGstDetails, PaymentMethod } from "@/lib/types";
import { cn, formatInr } from "@/lib/utils";

const EMI_TENURES = [3, 6, 9, 12] as const;

function CheckoutContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const isBuyNowMode = searchParams.get("mode") === "buynow";
  const {
    user,
    vipTier,
    cartSummary,
    buyNowItem,
    clearBuyNow,
    giftWrapEnabled,
    smartWallet,
    useSlickoCash,
    setUseSlickoCash,
    setDeliverySpeed,
    placeOrder,
    pushToast,
  } = useSlicko();

  const addresses = user?.addresses ?? INITIAL_ADDRESSES;
  const [selectedAddressId, setSelectedAddressId] = useState<number>(
    addresses[0].id
  );
  const [activeRail, setActiveRail] = useState<PaymentMethod>("UPI");

  const defaultUpi = `${(user?.fullName || "member")
    .trim()
    .split(/\s+/)[0]
    ?.toLowerCase()
    .replace(/[^a-z0-9]/g, "") || "member"}@okhdfcbank`;

  // UPI & Prepaid Nudge State
  const [upiVpa, setUpiVpa] = useState(defaultUpi);
  const [upiVerified, setUpiVerified] = useState<null | {
    valid: boolean;
    message: string;
  }>({ valid: true, message: "Verified UPI handle" });
  const [verifyingUpi, setVerifyingUpi] = useState(false);

  // Smart COD Verification State (for orders >= ₹1,500)
  const [codOtpSent, setCodOtpSent] = useState(false);
  const [codOtpInput, setCodOtpInput] = useState("");
  const [codVerified, setCodVerified] = useState(false);

  // B2B GST Input Tax Credit State
  const [claimB2bGst, setClaimB2bGst] = useState(false);
  const [gstinInput, setGstinInput] = useState("29AABCT1234F1Z2");
  const [companyNameInput, setCompanyNameInput] = useState(
    user?.fullName ? `${user.fullName} Enterprises` : "Slicko Business Partner"
  );

  // Interactive Bank Offer State
  const [appliedBankOffer, setAppliedBankOffer] = useState<{
    bankId: string;
    bankName: string;
    discountInr: number;
  } | null>(null);

  // Other Payment Rails State
  const [cardLast4, setCardLast4] = useState("4242");
  const [cardName, setCardName] = useState(user?.fullName || "");
  const [selectedBank, setSelectedBank] = useState("HDFC Bank");
  const [selectedWallet, setSelectedWallet] = useState("Amazon Pay");
  const [emiTenure, setEmiTenure] = useState<number>(6);
  const [submitting, setSubmitting] = useState(false);
  const [paymentError, setPaymentError] = useState<string | null>(null);
  const idempotencyKeyRef = useRef<string>(
    `SLK-IDEM-${Math.random().toString(36).slice(2, 10).toUpperCase()}`
  );
  const submittedKeyRef = useRef<string | null>(null);

  const selectedAddress =
    addresses.find((a) => a.id === selectedAddressId) ?? addresses[0];

  const gstValidation = useMemo(
    () => validateIndianGstin(gstinInput),
    [gstinInput]
  );

  const activeItems =
    isBuyNowMode && buyNowItem ? [buyNowItem] : cartSummary.items;
  const activeSubtotal =
    isBuyNowMode && buyNowItem
      ? buyNowItem.unitPrice * buyNowItem.quantity
      : cartSummary.subtotal;
  const baseGrandTotal =
    isBuyNowMode && buyNowItem
      ? buyNowItem.unitPrice * buyNowItem.quantity + cartSummary.deliveryFee
      : cartSummary.grandTotal;
  const giftWrapFee = giftWrapEnabled ? 49 : 0;

  const codFee = activeRail === "COD" ? 40 : 0;
  const upiPrepaidBonus = activeRail === "UPI" ? 50 : 0;
  const bankOfferDiscount = appliedBankOffer?.discountInr ?? 0;

  const finalTotal = Math.max(
    0,
    baseGrandTotal + giftWrapFee + codFee - upiPrepaidBonus - bankOfferDiscount
  );

  const codRequiresVerification = activeRail === "COD" && finalTotal >= 1500;

  const handleVerifyVpa = async () => {
    setVerifyingUpi(true);
    const result = await slickoApi.verifyUpiVpa(upiVpa);
    setUpiVerified({ valid: result.valid, message: result.message });
    setVerifyingUpi(false);
    pushToast({
      title: result.valid ? "UPI VPA Verified" : "Invalid UPI ID",
      description: result.message,
      tone: result.valid ? "emerald" : "rose",
    });
  };

  const handleSendCodOtp = () => {
    setCodOtpSent(true);
    setCodOtpInput("4829");
    pushToast({
      title: "COD Confirmation OTP Sent",
      description: `Verification OTP 4829 sent via SMS/WhatsApp to ${selectedAddress.phone}.`,
      tone: "emerald",
    });
  };

  const handleVerifyCodOtp = () => {
    if (codOtpInput.trim() === "4829") {
      setCodVerified(true);
      pushToast({
        title: "COD Order Verified",
        description: "High-value Cash on Delivery confirmation complete.",
        tone: "emerald",
      });
    } else {
      pushToast({
        title: "Invalid COD OTP",
        description: "Enter the 4-digit OTP 4829 sent to your mobile.",
        tone: "rose",
      });
    }
  };

  const handleConfirmCodWhatsApp = () => {
    setCodVerified(true);
    pushToast({
      title: "Confirmed via WhatsApp",
      description: "Instant WhatsApp COD intent verified for doorstep delivery.",
      tone: "emerald",
    });
  };

  const handleSwitchToUpiPrepaid = () => {
    setActiveRail("UPI");
    pushToast({
      title: "Switched to Instant UPI!",
      description: "Saved ₹40 COD fee + unlocked ₹50 extra UPI prepaid discount.",
      tone: "emerald",
    });
  };

  const handlePayNow = async () => {
    if (submitting || submittedKeyRef.current === idempotencyKeyRef.current) {
      pushToast({
        title: "Idempotent Payment Guard Active",
        description: `Request ${idempotencyKeyRef.current} is already being processed—prevented duplicate charge.`,
        tone: "amber",
      });
      return;
    }
    if (activeItems.length === 0) {
      pushToast({
        title: "Your cart is empty",
        description: "Add an item before completing checkout.",
        tone: "amber",
      });
      return;
    }
    if (activeRail === "UPI" && upiVerified && !upiVerified.valid) {
      pushToast({
        title: "Verify your UPI ID first",
        description: `Enter a valid handle like ${defaultUpi}.`,
        tone: "rose",
      });
      return;
    }
    if (codRequiresVerification && !codVerified) {
      pushToast({
        title: "Verify COD order first",
        description:
          "Complete 1-tap OTP (4829) or WhatsApp confirmation for COD orders ₹1,500+.",
        tone: "amber",
      });
      return;
    }

    let b2bGst: B2bGstDetails | undefined;
    if (claimB2bGst) {
      if (!gstValidation.valid || !companyNameInput.trim()) {
        pushToast({
          title: "Valid GSTIN & Company Name required",
          description: gstValidation.message,
          tone: "rose",
        });
        return;
      }
      b2bGst = {
        gstin: gstinInput.trim().toUpperCase(),
        companyName: companyNameInput.trim(),
        isInterState: gstValidation.isInterState,
      };
    }

    setPaymentError(null);
    setSubmitting(true);
    submittedKeyRef.current = idempotencyKeyRef.current;
    try {
      const order = await placeOrder({
        address: selectedAddress,
        paymentMethod: activeRail,
        upiVpa: activeRail === "UPI" ? upiVpa : undefined,
        emiTenure: activeRail === "EMI" ? emiTenure : undefined,
        b2bGst,
        upiPrepaidBonus,
        bankOfferDiscount,
      });
      if (isBuyNowMode) clearBuyNow();
      const cleanId = order.orderNumber.replace("#", "");
      router.push(`/checkout/success/${cleanId}`);
    } catch {
      submittedKeyRef.current = null;
      setPaymentError(
        `Temporary payment rail timeout (Key ${idempotencyKeyRef.current}). Zero amount debited—safe to retry.`
      );
    } finally {
      setSubmitting(false);
    }
  };

  if (activeItems.length === 0) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-16 text-center">
        <h1 className="font-display text-2xl font-extrabold">
          No items ready for checkout
        </h1>
        <p className="mt-2 text-sm text-[#6E5258] dark:text-[#C8B5BC]">
          Add items to your Slicko cart to experience instant Bengaluru checkout.
        </p>
        <Link href="/shop" className="mt-6 inline-block">
          <Button size="lg" className="bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]">
            Go to Shop
          </Button>
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <CheckoutProgress currentStep={3} />

      {isBuyNowMode && buyNowItem && (
        <div className="slicko-glass mb-6 flex flex-wrap items-center justify-between gap-3 rounded-2xl border-[#C59B27]/50 px-5 py-3.5 text-xs">
          <span className="font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
            Express Buy Now Active: Checking out only &ldquo;{buyNowItem.productTitle}&rdquo; — your main cart ({cartSummary.itemCount} items) remains untouched.
          </span>
          <Link href="/checkout" className="font-bold underline">
            Switch to Full Cart Checkout
          </Link>
        </div>
      )}

      {paymentError && (
        <div className="mb-6 flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-rose-500/40 bg-rose-50 p-4 text-xs text-rose-900 dark:bg-rose-950/40 dark:text-rose-200">
          <span className="flex items-center gap-2 font-bold">
            <AlertTriangle className="h-4 w-4 shrink-0" />
            {paymentError}
          </span>
          <Button size="sm" variant="outline" onClick={handlePayNow}>
            <RefreshCw className="h-3.5 w-3.5" /> Safe Idempotent Retry
          </Button>
        </div>
      )}

      <div className="grid gap-8 lg:grid-cols-12">
        {/* Left 8 Columns: Address, Delivery Speed, B2B GST, Bank Offers & Payment Accordion */}
        <div className="space-y-6 lg:col-span-8">
          {/* 1. Bengaluru Delivery Address Card */}
          <section className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <MapPin className="h-5 w-5 text-slicko-emerald" />
                <h2 className="font-display text-lg font-extrabold">
                  Bengaluru Delivery Address
                </h2>
              </div>
              <Badge variant="emerald">Same-Day Eligible</Badge>
            </div>

            <div className="mt-4 grid gap-3 sm:grid-cols-2">
              {addresses.map((addr) => {
                const selected = addr.id === selectedAddress.id;
                return (
                  <button
                    key={addr.id}
                    type="button"
                    onClick={() => setSelectedAddressId(addr.id)}
                    className={cn(
                      "rounded-2xl border p-4 text-left transition",
                      selected
                        ? "border-slicko-emerald bg-slicko-emerald-soft/60 dark:bg-[#132E25]"
                        : "border-[#E7E2DA] hover:border-slicko-emerald/40 dark:border-slicko-oled-border"
                    )}
                  >
                    <div className="flex items-center justify-between">
                      <span className="rounded-full bg-slicko-espresso px-2.5 py-0.5 text-[11px] font-bold text-white">
                        {addr.label}
                      </span>
                      <span className="tabular-nums text-xs font-extrabold text-slicko-emerald">
                        PIN {addr.pinCode}
                      </span>
                    </div>
                    <p className="mt-2 text-sm font-bold">{addr.fullName}</p>
                    <p className="mt-0.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                      {addr.street}, {addr.locality}, {addr.city}
                    </p>
                    <p className="tabular-nums mt-1 text-xs font-semibold text-[#5C5752] dark:text-[#A6B2AC]">
                      {addr.phone}
                    </p>
                  </button>
                );
              })}
            </div>
          </section>

          {/* 2. Delivery Speed Radios */}
          <section className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2.5">
                <Truck className="h-5 w-5 text-slicko-emerald" />
                <h2 className="font-display text-lg font-extrabold">
                  Choose Delivery Speed
                </h2>
              </div>
              {vipTier === "EMERALD_VIP" && (
                <Badge variant="emerald">
                  <Crown className="h-3 w-3" /> Free 60-Min Express Unlocked
                </Badge>
              )}
            </div>

            <div className="mt-4 grid gap-3 sm:grid-cols-2">
              <label
                className={cn(
                  "flex cursor-pointer items-start justify-between rounded-2xl border p-4 transition",
                  cartSummary.deliverySpeed === "STANDARD"
                    ? "border-slicko-emerald bg-slicko-emerald-soft/60 dark:bg-[#132E25]"
                    : "border-[#E7E2DA] dark:border-slicko-oled-border"
                )}
              >
                <div className="flex items-start gap-3">
                  <input
                    type="radio"
                    name="delivery_speed"
                    checked={cartSummary.deliverySpeed === "STANDARD"}
                    onChange={() => setDeliverySpeed("STANDARD")}
                    className="mt-1 accent-slicko-emerald"
                  />
                  <div>
                    <p className="text-sm font-bold">Standard Delivery</p>
                    <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                      2–3 Business Days via Slicko Logistics
                    </p>
                  </div>
                </div>
                <span className="font-bold text-slicko-emerald">FREE</span>
              </label>

              <label
                className={cn(
                  "flex cursor-pointer items-start justify-between rounded-2xl border p-4 transition",
                  cartSummary.deliverySpeed === "EXPRESS"
                    ? "border-slicko-emerald bg-slicko-emerald-soft/60 dark:bg-[#132E25]"
                    : "border-[#E7E2DA] dark:border-slicko-oled-border"
                )}
              >
                <div className="flex items-start gap-3">
                  <input
                    type="radio"
                    name="delivery_speed"
                    checked={cartSummary.deliverySpeed === "EXPRESS"}
                    onChange={() => setDeliverySpeed("EXPRESS")}
                    className="mt-1 accent-slicko-emerald"
                  />
                  <div>
                    <p className="text-sm font-bold">Bengaluru 60-Min Express</p>
                    <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                      Same-Day / Hyperlocal Dark-Store Dispatch
                    </p>
                  </div>
                </div>
                <span className="tabular-nums font-bold text-slicko-emerald">
                  {vipTier === "EMERALD_VIP" ? (
                    <span>
                      <span className="mr-1 text-xs text-[#8A837C] line-through">
                        ₹99
                      </span>
                      FREE
                    </span>
                  ) : (
                    "₹99"
                  )}
                </span>
              </label>
            </div>
          </section>

          {/* 3. B2B GST Input Tax Credit Toggle */}
          <section className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
            <label className="flex cursor-pointer items-center justify-between gap-4">
              <div className="flex items-center gap-3">
                <div className="flex h-10 w-10 items-center justify-center rounded-2xl bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
                  <FileSpreadsheet className="h-5 w-5" />
                </div>
                <div>
                  <p className="font-display text-base font-extrabold">
                    Claim GST Input Tax Credit (B2B Invoice)
                  </p>
                  <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                    Save up to 18% on business purchases with automatic CGST+SGST / IGST invoice
                  </p>
                </div>
              </div>
              <input
                type="checkbox"
                checked={claimB2bGst}
                onChange={(e) => setClaimB2bGst(e.target.checked)}
                className="h-5 w-5 accent-slicko-emerald"
              />
            </label>

            {claimB2bGst && (
              <div className="mt-4 space-y-3 border-t border-[#E7E2DA] pt-4 dark:border-slicko-oled-border">
                <div className="grid gap-3 sm:grid-cols-2">
                  <div>
                    <label className="mb-1 block text-[11px] font-bold uppercase tracking-wider text-[#8A837C]">
                      15-Character GSTIN
                    </label>
                    <Input
                      value={gstinInput}
                      onChange={(e) =>
                        setGstinInput(e.target.value.toUpperCase().slice(0, 15))
                      }
                      placeholder="29AABCT1234F1Z2"
                      className="font-mono font-bold uppercase"
                      maxLength={15}
                    />
                  </div>
                  <div>
                    <label className="mb-1 block text-[11px] font-bold uppercase tracking-wider text-[#8A837C]">
                      Registered Company Name
                    </label>
                    <Input
                      value={companyNameInput}
                      onChange={(e) => setCompanyNameInput(e.target.value)}
                      placeholder="Your Registered Business Name"
                    />
                  </div>
                </div>

                <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl bg-slicko-cream/60 px-3.5 py-2.5 text-xs dark:bg-[#0F1614]">
                  <span
                    className={cn(
                      "flex items-center gap-1.5 font-semibold",
                      gstValidation.valid
                        ? "text-slicko-emerald dark:text-[#6EE7B7]"
                        : "text-rose-600"
                    )}
                  >
                    <CheckCircle2 className="h-4 w-4 shrink-0" />
                    {gstValidation.message}
                  </span>
                  {gstValidation.valid && (
                    <Badge variant={gstValidation.isInterState ? "sky" : "emerald"}>
                      {gstValidation.isInterState
                        ? "IGST 18% Tax Split"
                        : "CGST 9% + SGST 9%"}
                    </Badge>
                  )}
                </div>
              </div>
            )}
          </section>

          {/* 4. Interactive Bank & No-Cost EMI Calculator */}
          <BankEmiCalculator
            amountInr={cartSummary.grandTotal}
            appliedBankId={appliedBankOffer?.bankId ?? null}
            onApplyBankOffer={(bankName, bankId, discountInr) => {
              if (discountInr <= 0) {
                setAppliedBankOffer(null);
                pushToast({
                  title: "Bank offer removed",
                  description: `${bankName} discount cleared.`,
                  tone: "amber",
                });
                return;
              }
              setAppliedBankOffer({ bankId, bankName, discountInr });
              setSelectedBank(bankName);
              pushToast({
                title: `${bankName} Offer Applied!`,
                description: `Instant ${formatInr(discountInr)} card discount deducted from total.`,
                tone: "emerald",
              });
            }}
          />

          {/* 5. Accordion Payment Rails + Prepaid UPI Nudge */}
          <section className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
            <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2.5">
                <Lock className="h-5 w-5 text-slicko-emerald" />
                <h2 className="font-display text-lg font-extrabold">
                  Payment Method
                </h2>
              </div>
              <span className="text-xs font-semibold text-[#8A837C]">
                256-bit Encrypted · NPCI Certified
              </span>
            </div>

            {/* Prepaid UPI Conversion Nudge Pill */}
            <div className="mb-4 flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-slicko-emerald/35 bg-gradient-to-r from-slicko-emerald-soft via-[#E6FAF3] to-slicko-cream/70 p-3.5 dark:border-slicko-emerald/45 dark:from-[#102B22] dark:to-[#132E25]">
              <div className="flex items-center gap-2.5 text-xs font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
                <Sparkles className="h-4 w-4 shrink-0" />
                <span>
                  Pay via UPI and save ₹40 COD fee + get ₹50 extra off instantly!
                </span>
              </div>
              {activeRail !== "UPI" ? (
                <Button
                  type="button"
                  size="sm"
                  onClick={handleSwitchToUpiPrepaid}
                >
                  Switch to UPI (-₹90)
                </Button>
              ) : (
                <Badge variant="emerald">₹50 UPI Bonus Active</Badge>
              )}
            </div>

            <div className="space-y-3">
              {/* UPI Rail */}
              <div
                className={cn(
                  "overflow-hidden rounded-2xl border transition",
                  activeRail === "UPI"
                    ? "border-slicko-emerald bg-slicko-emerald-soft/25 dark:bg-[#132E25]/40"
                    : "border-[#E7E2DA] dark:border-slicko-oled-border"
                )}
              >
                <button
                  type="button"
                  onClick={() => setActiveRail("UPI")}
                  className="flex w-full items-center justify-between p-4 text-left"
                >
                  <div className="flex items-center gap-3">
                    <Smartphone className="h-5 w-5 text-slicko-emerald" />
                    <div>
                      <p className="text-sm font-bold">
                        UPI (Instant Zero-Fee + ₹50 Off)
                      </p>
                      <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                        Pay with Google Pay, PhonePe, Paytm, or BHIM QR
                      </p>
                    </div>
                  </div>
                  <Badge variant="emerald">Save ₹90 vs COD</Badge>
                </button>

                {activeRail === "UPI" && (
                  <div className="border-t border-[#E7E2DA] p-4 dark:border-slicko-oled-border">
                    <div className="mb-4 flex flex-wrap gap-2">
                      {["G Pay", "PhonePe", "Paytm", "BHIM UPI"].map((app) => (
                        <span
                          key={app}
                          className="rounded-xl border border-[#E7E2DA] bg-white px-3 py-1.5 text-xs font-extrabold shadow-sm dark:border-slicko-oled-border dark:bg-slicko-oled-card"
                        >
                          {app}
                        </span>
                      ))}
                    </div>

                    <div className="grid gap-5 md:grid-cols-12">
                      <div className="space-y-3 md:col-span-7">
                        <label className="text-xs font-bold uppercase tracking-wider text-[#8A837C]">
                          Enter UPI ID / VPA
                        </label>
                        <div className="flex gap-2">
                          <Input
                            value={upiVpa}
                            onChange={(e) => {
                              setUpiVpa(e.target.value);
                              setUpiVerified(null);
                            }}
                            placeholder={defaultUpi}
                          />
                          <Button
                            type="button"
                            variant="secondary"
                            disabled={verifyingUpi}
                            onClick={handleVerifyVpa}
                          >
                            {verifyingUpi ? "Checking..." : "Verify"}
                          </Button>
                        </div>
                        {upiVerified && (
                          <p
                            className={cn(
                              "flex items-center gap-1.5 text-xs font-semibold",
                              upiVerified.valid
                                ? "text-slicko-emerald"
                                : "text-rose-600"
                            )}
                          >
                            <CheckCircle2 className="h-4 w-4" />
                            {upiVerified.message}
                          </p>
                        )}
                      </div>

                      {/* Dynamic QR Code Preview */}
                      <div className="flex items-center gap-3 rounded-2xl border border-[#E7E2DA] bg-white p-3.5 dark:border-slicko-oled-border dark:bg-slicko-oled-card md:col-span-5">
                        <div className="flex h-20 w-20 shrink-0 items-center justify-center rounded-xl bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
                          <QrCode className="h-14 w-14" />
                        </div>
                        <div className="text-xs">
                          <p className="font-bold">Scan &amp; Pay QR</p>
                          <p className="tabular-nums mt-0.5 font-extrabold text-slicko-emerald">
                            {formatInr(finalTotal)}
                          </p>
                          <p className="mt-0.5 text-[11px] text-[#8A837C]">
                            slicko.retail@icici
                          </p>
                        </div>
                      </div>
                    </div>
                  </div>
                )}
              </div>

              {/* Card Rail */}
              <div
                className={cn(
                  "overflow-hidden rounded-2xl border transition",
                  activeRail === "CARD"
                    ? "border-slicko-emerald bg-slicko-emerald-soft/25 dark:bg-[#132E25]/40"
                    : "border-[#E7E2DA] dark:border-slicko-oled-border"
                )}
              >
                <button
                  type="button"
                  onClick={() => setActiveRail("CARD")}
                  className="flex w-full items-center justify-between p-4 text-left"
                >
                  <div className="flex items-center gap-3">
                    <CreditCard className="h-5 w-5 text-slicko-emerald" />
                    <div>
                      <p className="text-sm font-bold">Credit / Debit Card</p>
                      <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                        Visa, Mastercard, RuPay · RBI tokenized checkout
                      </p>
                    </div>
                  </div>
                </button>
                {activeRail === "CARD" && (
                  <div className="grid gap-3 border-t border-[#E7E2DA] p-4 dark:border-slicko-oled-border sm:grid-cols-2">
                    <Input
                      value={cardName}
                      onChange={(e) => setCardName(e.target.value)}
                      placeholder="Cardholder Name"
                    />
                    <Input
                      value={`•••• •••• •••• ${cardLast4}`}
                      onChange={(e) =>
                        setCardLast4(
                          e.target.value.replace(/\D/g, "").slice(-4) || "4242"
                        )
                      }
                      placeholder="Card Number"
                      className="tabular-nums"
                    />
                  </div>
                )}
              </div>

              {/* Net Banking Rail */}
              <div
                className={cn(
                  "overflow-hidden rounded-2xl border transition",
                  activeRail === "NETBANKING"
                    ? "border-slicko-emerald bg-slicko-emerald-soft/25 dark:bg-[#132E25]/40"
                    : "border-[#E7E2DA] dark:border-slicko-oled-border"
                )}
              >
                <button
                  type="button"
                  onClick={() => setActiveRail("NETBANKING")}
                  className="flex w-full items-center gap-3 p-4 text-left"
                >
                  <Building2 className="h-5 w-5 text-slicko-emerald" />
                  <div>
                    <p className="text-sm font-bold">Net Banking</p>
                    <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                      HDFC, ICICI, SBI, Axis, Kotak &amp; 40+ Indian banks
                    </p>
                  </div>
                </button>
                {activeRail === "NETBANKING" && (
                  <div className="flex flex-wrap gap-2 border-t border-[#E7E2DA] p-4 dark:border-slicko-oled-border">
                    {["HDFC Bank", "ICICI Bank", "SBI", "Axis Bank", "Kotak"].map(
                      (bank) => (
                        <button
                          key={bank}
                          type="button"
                          onClick={() => setSelectedBank(bank)}
                          className={cn(
                            "rounded-xl border px-3.5 py-2 text-xs font-bold",
                            selectedBank === bank
                              ? "border-slicko-emerald bg-slicko-emerald text-white"
                              : "border-[#E7E2DA] bg-white dark:border-slicko-oled-border dark:bg-slicko-oled-card"
                          )}
                        >
                          {bank}
                        </button>
                      )
                    )}
                  </div>
                )}
              </div>

              {/* Wallets Rail */}
              <div
                className={cn(
                  "overflow-hidden rounded-2xl border transition",
                  activeRail === "WALLET"
                    ? "border-slicko-emerald bg-slicko-emerald-soft/25 dark:bg-[#132E25]/40"
                    : "border-[#E7E2DA] dark:border-slicko-oled-border"
                )}
              >
                <button
                  type="button"
                  onClick={() => setActiveRail("WALLET")}
                  className="flex w-full items-center gap-3 p-4 text-left"
                >
                  <Wallet className="h-5 w-5 text-slicko-emerald" />
                  <div>
                    <p className="text-sm font-bold">Digital Wallets</p>
                    <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                      Amazon Pay, PhonePe Wallet, Paytm, Mobikwik
                    </p>
                  </div>
                </button>
                {activeRail === "WALLET" && (
                  <div className="flex flex-wrap gap-2 border-t border-[#E7E2DA] p-4 dark:border-slicko-oled-border">
                    {[
                      `Slicko Pay Later (${formatInr(smartWallet.payLaterLimitInr - smartWallet.payLaterUsedInr)} avail.)`,
                      `Slicko Smart Wallet (${formatInr(smartWallet.balanceInr)})`,
                      "Amazon Pay",
                      "PhonePe Wallet",
                      "Paytm Wallet",
                    ].map((w) => (
                      <button
                        key={w}
                        type="button"
                        onClick={() => setSelectedWallet(w)}
                        className={cn(
                          "rounded-xl border px-3.5 py-2 text-xs font-bold",
                          selectedWallet === w
                            ? "border-[#6E1A2B] bg-[#6E1A2B] text-white dark:border-[#E2B84B] dark:bg-[#E2B84B] dark:text-[#14090D]"
                            : "border-[#E7E2DA] bg-white dark:border-slicko-oled-border dark:bg-slicko-oled-card"
                        )}
                      >
                        {w}
                      </button>
                    ))}
                  </div>
                )}
              </div>

              {/* COD (+₹40) Rail with Smart High-Value Verification */}
              <div
                className={cn(
                  "overflow-hidden rounded-2xl border transition",
                  activeRail === "COD"
                    ? "border-slicko-emerald bg-slicko-emerald-soft/25 dark:bg-[#132E25]/40"
                    : "border-[#E7E2DA] dark:border-slicko-oled-border"
                )}
              >
                <button
                  type="button"
                  onClick={() => setActiveRail("COD")}
                  className="flex w-full items-center justify-between p-4 text-left"
                >
                  <div className="flex items-center gap-3">
                    <Banknote className="h-5 w-5 text-slicko-emerald" />
                    <div>
                      <p className="text-sm font-bold">Cash on Delivery (COD)</p>
                      <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                        Pay cash or scan rider QR at your doorstep
                      </p>
                    </div>
                  </div>
                  <Badge variant="amber" className="tabular-nums">
                    +₹40 fee
                  </Badge>
                </button>

                {activeRail === "COD" && (
                  <div className="space-y-3 border-t border-[#E7E2DA] p-4 dark:border-slicko-oled-border">
                    {codRequiresVerification ? (
                      codVerified ? (
                        <div className="flex items-center gap-2 rounded-xl bg-status-delivered-bg px-3.5 py-2.5 text-xs font-bold text-status-delivered-fg dark:bg-[#0C2E22] dark:text-[#6EE7B7]">
                          <ShieldCheck className="h-4 w-4" />
                          Smart COD verification complete! Ready to dispatch.
                        </div>
                      ) : (
                        <div className="space-y-3 rounded-xl border border-amber-500/35 bg-amber-50/70 p-3.5 dark:border-amber-500/30 dark:bg-amber-950/20">
                          <div className="flex flex-wrap items-center justify-between gap-2">
                            <p className="text-xs font-extrabold text-amber-800 dark:text-amber-300">
                              Quick Verification Required for COD Orders ≥ ₹1,500
                            </p>
                            <button
                              type="button"
                              onClick={handleSwitchToUpiPrepaid}
                              className="text-[11px] font-extrabold text-slicko-emerald underline"
                            >
                              Or switch to UPI &amp; save ₹90
                            </button>
                          </div>

                          <div className="flex flex-wrap items-center gap-2">
                            {!codOtpSent ? (
                              <Button
                                type="button"
                                size="sm"
                                variant="secondary"
                                onClick={handleSendCodOtp}
                              >
                                Send 4-Digit COD OTP
                              </Button>
                            ) : (
                              <>
                                <Input
                                  value={codOtpInput}
                                  onChange={(e) =>
                                    setCodOtpInput(
                                      e.target.value.replace(/\D/g, "").slice(0, 4)
                                    )
                                  }
                                  placeholder="OTP: 4829"
                                  className="h-9 w-28 font-mono text-xs font-bold"
                                />
                                <Button
                                  type="button"
                                  size="sm"
                                  onClick={handleVerifyCodOtp}
                                >
                                  Verify OTP
                                </Button>
                              </>
                            )}
                            <Button
                              type="button"
                              size="sm"
                              variant="outline"
                              onClick={handleConfirmCodWhatsApp}
                            >
                              <MessageCircle className="h-3.5 w-3.5 text-slicko-emerald" />
                              1-Tap Confirm on WhatsApp
                            </Button>
                          </div>
                        </div>
                      )
                    ) : (
                      <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                        No extra verification needed. You can also pay via rider UPI QR at doorstep.
                      </p>
                    )}
                  </div>
                )}
              </div>

              {/* EMI (3/6/9/12 Months) Rail */}
              <div
                className={cn(
                  "overflow-hidden rounded-2xl border transition",
                  activeRail === "EMI"
                    ? "border-slicko-emerald bg-slicko-emerald-soft/25 dark:bg-[#132E25]/40"
                    : "border-[#E7E2DA] dark:border-slicko-oled-border"
                )}
              >
                <button
                  type="button"
                  onClick={() => setActiveRail("EMI")}
                  className="flex w-full items-center justify-between p-4 text-left"
                >
                  <div className="flex items-center gap-3">
                    <CalendarClock className="h-5 w-5 text-slicko-emerald" />
                    <div>
                      <p className="text-sm font-bold">
                        EMI (3 / 6 / 9 / 12 Months)
                      </p>
                      <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                        No-Cost EMI available on 3 &amp; 6 month plans
                      </p>
                    </div>
                  </div>
                  <Badge variant="emerald">0% APR</Badge>
                </button>

                {activeRail === "EMI" && (
                  <div className="grid gap-2 border-t border-[#E7E2DA] p-4 dark:border-slicko-oled-border sm:grid-cols-2">
                    {EMI_TENURES.map((months) => {
                      const noCost = months <= 6;
                      const monthly = Math.round(
                        (finalTotal * (noCost ? 1 : 1.07)) / months
                      );
                      return (
                        <button
                          key={months}
                          type="button"
                          onClick={() => setEmiTenure(months)}
                          className={cn(
                            "rounded-xl border p-3 text-left transition",
                            emiTenure === months
                              ? "border-slicko-emerald bg-slicko-emerald text-white"
                              : "border-[#E7E2DA] bg-white dark:border-slicko-oled-border dark:bg-slicko-oled-card"
                          )}
                        >
                          <p className="tabular-nums text-sm font-extrabold">
                            {formatInr(monthly)}/mo × {months}m
                          </p>
                          <p
                            className={cn(
                              "text-[11px]",
                              emiTenure === months
                                ? "text-[#A7F3D0]"
                                : "text-[#8A837C]"
                            )}
                          >
                            {noCost ? "No-Cost EMI (0% p.a.)" : "Standard 13% p.a."}
                          </p>
                        </button>
                      );
                    })}
                  </div>
                )}
              </div>
            </div>
          </section>
        </div>

        {/* Right 4 Columns: Sticky Payable Summary */}
        <aside className="lg:col-span-4">
          <div className="sticky top-28 space-y-5 rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
            <h2 className="font-display text-lg font-extrabold">
              Payable Summary
            </h2>

            <div className="max-h-48 space-y-2.5 overflow-y-auto pr-1">
              {activeItems.map((item) => (
                <div
                  key={item.variantId}
                  className="flex items-center gap-3 text-xs"
                >
                  <img
                    src={item.imageUrl}
                    alt={item.productTitle}
                    className="h-11 w-11 rounded-lg object-cover"
                  />
                  <div className="min-w-0 flex-1">
                    <p className="truncate font-bold">{item.productTitle}</p>
                    <p className="text-[#8A837C]">
                      {item.size} × {item.quantity}
                    </p>
                  </div>
                  <span className="tabular-nums font-bold">
                    {formatInr(item.unitPrice * item.quantity)}
                  </span>
                </div>
              ))}
            </div>

            {/* 1-Tap Slicko Cash Wallet Toggle */}
            {(user?.slickoCashInr ?? 0) > 0 && (
              <label className="flex cursor-pointer items-center justify-between gap-2 rounded-2xl border border-slicko-emerald/30 bg-slicko-emerald-soft/45 px-3.5 py-2.5 text-xs dark:bg-[#132E25]/60">
                <div>
                  <p className="font-extrabold">Apply Smart Wallet Cash</p>
                  <p className="tabular-nums text-[11px] text-slicko-emerald dark:text-[#6EE7B7]">
                    Balance: {formatInr(Math.max(user?.slickoCashInr ?? 0, smartWallet.balanceInr))}
                  </p>
                </div>
                <input
                  type="checkbox"
                  checked={useSlickoCash}
                  onChange={(e) => setUseSlickoCash(e.target.checked)}
                  className="h-4 w-4 accent-slicko-emerald"
                />
              </label>
            )}

            <dl className="space-y-2.5 border-t border-[#E7E2DA] pt-4 text-sm dark:border-slicko-oled-border">
              <div className="flex justify-between">
                <dt className="text-[#5C5752] dark:text-[#A6B2AC]">Subtotal</dt>
                <dd className="tabular-nums font-semibold">
                  {formatInr(activeSubtotal)}
                </dd>
              </div>
              {giftWrapFee > 0 && (
                <div className="flex justify-between">
                  <dt className="text-[#5C5752] dark:text-[#A6B2AC]">Royal Gift Wrap</dt>
                  <dd className="tabular-nums font-bold text-[#6E1A2B] dark:text-[#E2B84B]">
                    +₹49
                  </dd>
                </div>
              )}
              {cartSummary.couponDiscount > 0 && !isBuyNowMode && (
                <div className="flex justify-between text-slicko-emerald">
                  <dt>Coupon ({cartSummary.couponCode})</dt>
                  <dd className="tabular-nums font-bold">
                    -{formatInr(cartSummary.couponDiscount)}
                  </dd>
                </div>
              )}
              {upiPrepaidBonus > 0 && (
                <div className="flex justify-between text-slicko-emerald">
                  <dt>UPI Instant Bonus</dt>
                  <dd className="tabular-nums font-bold">
                    -{formatInr(upiPrepaidBonus)}
                  </dd>
                </div>
              )}
              {bankOfferDiscount > 0 && (
                <div className="flex justify-between text-slicko-emerald">
                  <dt>{appliedBankOffer?.bankName} Offer</dt>
                  <dd className="tabular-nums font-bold">
                    -{formatInr(bankOfferDiscount)}
                  </dd>
                </div>
              )}
              <div className="flex justify-between">
                <dt className="text-[#5C5752] dark:text-[#A6B2AC]">
                  {claimB2bGst && gstValidation.valid && gstValidation.isInterState
                    ? "IGST (18%)"
                    : "GST (CGST 9% + SGST 9%)"}
                </dt>
                <dd className="tabular-nums font-semibold">
                  {formatInr(cartSummary.gstAmount)}
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-[#5C5752] dark:text-[#A6B2AC]">Delivery</dt>
                <dd className="tabular-nums font-bold text-slicko-emerald">
                  {cartSummary.deliveryFee === 0
                    ? "FREE"
                    : formatInr(cartSummary.deliveryFee)}
                </dd>
              </div>
              {cartSummary.slickoCashApplied > 0 && (
                <div className="flex justify-between text-slicko-emerald">
                  <dt>Smart Wallet Applied</dt>
                  <dd className="tabular-nums font-bold">
                    -{formatInr(cartSummary.slickoCashApplied)}
                  </dd>
                </div>
              )}
              {codFee > 0 && (
                <div className="flex justify-between text-amber-600 dark:text-amber-400">
                  <dt>COD Handling Fee</dt>
                  <dd className="tabular-nums font-bold">+{formatInr(codFee)}</dd>
                </div>
              )}
              <div className="flex justify-between border-t border-[#E7E2DA] pt-3 text-base font-extrabold dark:border-slicko-oled-border">
                <dt>Grand Total</dt>
                <dd className="tabular-nums font-display text-2xl">
                  {formatInr(finalTotal)}
                </dd>
              </div>
            </dl>

            <Button
              size="lg"
              className="slicko-press min-h-[48px] w-full bg-[#6E1A2B] text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
              disabled={submitting}
              onClick={handlePayNow}
            >
              <span>
                {submitting
                  ? "Confirming Payment..."
                  : `Pay Now · ${formatInr(finalTotal)}`}
              </span>
              <ArrowRight className="h-4 w-4" />
            </Button>

            <p className="text-center text-[11px] text-[#6E5258] dark:text-[#C8B5BC]">
              Idempotency Guard{" "}
              <span className="font-mono font-bold">{idempotencyKeyRef.current}</span> ·{" "}
              {activeSubtotal >= 500
                ? "₹100 Smart Wallet Cashback Unlocked!"
                : `Earn +${formatInr(Math.max(20, Math.round(finalTotal * 0.02)))} Slicko Cash`}
            </p>
          </div>
        </aside>
      </div>
    </div>
  );
}

export default function CheckoutPage() {
  return (
    <Suspense
      fallback={
        <div className="mx-auto max-w-7xl px-4 py-12 text-sm text-[#6E5258]">
          Loading Slicko secure checkout...
        </div>
      }
    >
      <CheckoutContent />
    </Suspense>
  );
}
