"use client";

import React, { useState } from "react";
import { AnimatePresence, motion } from "framer-motion";
import {
  ArrowLeft,
  ArrowRight,
  CheckCircle2,
  Crown,
  Sparkles,
  Wallet,
  Zap,
} from "lucide-react";
import { SlickoLogo } from "@/components/brand/SlickoLogo";
import { cn } from "@/lib/utils";

interface OnboardingChapter {
  stepBadge: string;
  eyebrow: string;
  title: string;
  subtitle: string;
  imageSrc: string;
  imageAlt: string;
  icon: typeof Crown;
  highlights: string[];
  accentStat: string;
  accentLabel: string;
}

const CHAPTERS: OnboardingChapter[] = [
  {
    stepBadge: "01 / 03",
    eyebrow: "ROYAL CURATED LUXURY",
    title: "Royal Curations.\nEveryday Icons.",
    subtitle:
      "Explore 19 curated categories—from handwoven Banarasi bridal silks with 0.8m unstitched blouse pieces to flagship sneakers and studio audio—with live colour swatches and transparent ₹ pricing.",
    imageSrc: "/images/onboarding-curated-style.jpg",
    imageAlt: "Royal curated fashion, sneakers, and studio audio showcase",
    icon: Crown,
    highlights: ["19 Curated Categories", "Live Colour Swatches", "Slicko Assured"],
    accentStat: "570+ SKUs",
    accentLabel: "Hand-verified across 8 collections",
  },
  {
    stepBadge: "02 / 03",
    eyebrow: "BENGALURU HYPERLOCAL SPEED",
    title: "60-Min Express &\nTry at Home.",
    subtitle:
      "Dispatched directly from Jayanagar, Koramangala, Indiranagar, and Whitefield dark stores. Try up to 3 outfits at your doorstep, follow riders live, and verify every parcel with Open-Box 4-Digit OTP.",
    imageSrc: "/images/onboarding-express-delivery.jpg",
    imageAlt: "Bengaluru doorstep express fashion delivery parcels",
    icon: Zap,
    highlights: ["60-Min Express (~20m dispatch)", "Try 3 Outfits at Home", "Open-Box 4-Digit OTP"],
    accentStat: "60 Mins",
    accentLabel: "Bengaluru dark-store dispatch",
  },
  {
    stepBadge: "03 / 03",
    eyebrow: "SMART WALLET, AI & SOCIAL",
    title: "Smart Wallet,\nAI & Friends' Polls.",
    subtitle:
      "Unlock ₹100 cashback on every ₹500+ apparel order, peel interactive scratch cards, Snap-to-Shop any outfit photo with AI, and share looks with friends to vote Love It or Skip.",
    imageSrc: "/images/onboarding-smart-wallet.jpg",
    imageAlt: "Slicko Smart Wallet rewards pass and antique gold cashback coins",
    icon: Wallet,
    highlights: ["₹500 → ₹100 Cashback", "Snap-to-Shop AI Vision", "WhatsApp Outfit Polls"],
    accentStat: "₹650 Credit",
    accentLabel: "Ready in your Smart Wallet",
  },
];

interface GetStartedOnboardingProps {
  onGetStarted: () => void;
  onAlreadyHaveAccount: () => void;
}

export function GetStartedOnboarding({
  onGetStarted,
  onAlreadyHaveAccount,
}: GetStartedOnboardingProps) {
  const [step, setStep] = useState(0);
  const current = CHAPTERS[step];
  const isLast = step === CHAPTERS.length - 1;
  const Icon = current.icon;

  return (
    <div className="relative flex min-h-screen flex-col overflow-hidden bg-[#14090D] text-[#F8EFEA]">
      {/* Subtle Ambient Royal Garnet & Antique Gold Glow */}
      <div
        aria-hidden
        className="pointer-events-none absolute -left-32 -top-32 h-[420px] w-[420px] rounded-full bg-[#6E1A2B]/45 blur-[120px]"
      />
      <div
        aria-hidden
        className="pointer-events-none absolute -bottom-24 -right-24 h-[380px] w-[380px] rounded-full bg-[#E2B84B]/20 blur-[120px]"
      />

      {/* Top Brand Header Bar */}
      <header className="relative z-10 mx-auto flex w-full max-w-7xl items-center justify-between px-4 py-5 sm:px-6 lg:px-8">
        <div className="flex items-center gap-3">
          <div className="rounded-2xl bg-white/95 px-3 py-1.5 shadow-lg">
            <SlickoLogo compact showTagline={false} />
          </div>
          <span className="hidden rounded-full border border-[#E2B84B]/40 bg-[#241219]/80 px-3 py-1 text-[11px] font-bold tracking-wide text-[#E2B84B] sm:inline-flex">
            Bengaluru Express · India
          </span>
        </div>

        <div className="flex items-center gap-2.5">
          <button
            type="button"
            onClick={onAlreadyHaveAccount}
            className="min-h-[44px] rounded-full border border-white/20 bg-white/5 px-4 text-xs font-bold text-[#F8EFEA] backdrop-blur-md transition hover:border-[#E2B84B] hover:text-[#E2B84B]"
          >
            Sign In
          </button>
          <button
            type="button"
            onClick={onGetStarted}
            className="min-h-[44px] rounded-full px-3 text-xs font-bold text-[#C8B5BC] transition hover:text-white"
          >
            Skip
          </button>
        </div>
      </header>

      {/* Main Split Editorial Showcase (Widescreen Desktop + Responsive Mobile) */}
      <main className="relative z-10 mx-auto flex w-full max-w-7xl flex-1 items-center px-4 pb-10 pt-2 sm:px-6 lg:px-8">
        <div className="grid w-full items-center gap-8 lg:grid-cols-12 lg:gap-12">
          {/* Visual Artwork Stage */}
          <div className="lg:col-span-6">
            <div className="relative overflow-hidden rounded-[32px] border border-[#E2B84B]/35 bg-[#241219] shadow-2xl">
              <div className="relative aspect-[4/3] w-full sm:aspect-[16/11] lg:aspect-[4/4.3]">
                <AnimatePresence mode="wait">
                  <motion.img
                    key={current.imageSrc}
                    src={current.imageSrc}
                    alt={current.imageAlt}
                    initial={{ opacity: 0, scale: 1.06 }}
                    animate={{ opacity: 1, scale: 1 }}
                    exit={{ opacity: 0, scale: 0.98 }}
                    transition={{ duration: 0.45, ease: "easeOut" }}
                    className="h-full w-full object-cover"
                  />
                </AnimatePresence>

                {/* Royal Velvet Gradient Scrim */}
                <div className="pointer-events-none absolute inset-0 bg-gradient-to-t from-[#14090D] via-[#14090D]/25 to-transparent" />

                {/* Floating Frosted Stat Chip */}
                <div className="absolute bottom-5 left-5 right-5 flex items-center justify-between gap-3 rounded-2xl border border-[#E2B84B]/40 bg-[#1C0C12]/80 px-4 py-3 backdrop-blur-xl">
                  <div className="flex items-center gap-3">
                    <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-gradient-to-br from-[#6E1A2B] to-[#9E2A40] text-[#E2B84B] shadow">
                      <Icon className="h-5 w-5" />
                    </div>
                    <div>
                      <p className="tabular-nums font-display text-base font-extrabold text-[#E2B84B]">
                        {current.accentStat}
                      </p>
                      <p className="text-xs text-[#E4D4DA]">{current.accentLabel}</p>
                    </div>
                  </div>
                  <span className="tabular-nums rounded-full border border-[#E2B84B]/40 bg-[#E2B84B]/15 px-3 py-1 text-[11px] font-extrabold text-[#E2B84B]">
                    {current.stepBadge}
                  </span>
                </div>
              </div>
            </div>
          </div>

          {/* Editorial Story & Controls Panel */}
          <div className="lg:col-span-6">
            <div className="rounded-[32px] border border-[#E2B84B]/30 bg-[#241219]/80 p-6 shadow-2xl backdrop-blur-xl sm:p-9">
              {/* Chapter Progress Pills */}
              <div className="flex items-center gap-2">
                {CHAPTERS.map((chap, idx) => (
                  <button
                    key={chap.stepBadge}
                    type="button"
                    onClick={() => setStep(idx)}
                    aria-label={`Go to step ${idx + 1}: ${chap.eyebrow}`}
                    className="group flex flex-1 flex-col gap-1.5 py-1 text-left"
                  >
                    <div
                      className={cn(
                        "h-1.5 w-full rounded-full transition-all duration-300",
                        idx === step
                          ? "bg-[#E2B84B]"
                          : idx < step
                            ? "bg-[#E2B84B]/55"
                            : "bg-white/15 group-hover:bg-white/30"
                      )}
                    />
                    <span
                      className={cn(
                        "tabular-nums text-[10px] font-bold tracking-wider transition",
                        idx === step ? "text-[#E2B84B]" : "text-[#9F8A91]"
                      )}
                    >
                      0{idx + 1}
                    </span>
                  </button>
                ))}
              </div>

              <AnimatePresence mode="wait">
                <motion.div
                  key={current.stepBadge}
                  initial={{ opacity: 0, y: 12 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, y: -10 }}
                  transition={{ duration: 0.3 }}
                  className="mt-6"
                >
                  <span className="inline-flex items-center gap-1.5 rounded-full border border-[#E2B84B]/40 bg-[#6E1A2B]/60 px-3.5 py-1 text-[11px] font-extrabold tracking-widest text-[#E2B84B]">
                    <Sparkles className="h-3.5 w-3.5" />
                    {current.stepBadge} · {current.eyebrow}
                  </span>

                  <h1 className="font-editorial mt-4 whitespace-pre-line text-3xl font-bold leading-[1.12] text-[#F8EFEA] sm:text-5xl">
                    {current.title}
                  </h1>

                  <p className="mt-4 text-sm leading-relaxed text-[#D8C5CC] sm:text-base">
                    {current.subtitle}
                  </p>

                  {/* Feature Highlight Pills */}
                  <div className="mt-6 flex flex-wrap gap-2">
                    {current.highlights.map((chip) => (
                      <span
                        key={chip}
                        className="inline-flex items-center gap-1.5 rounded-full border border-[#E2B84B]/30 bg-white/5 px-3.5 py-1.5 text-xs font-bold text-[#F8EFEA]"
                      >
                        <CheckCircle2 className="h-3.5 w-3.5 text-[#E2B84B]" />
                        {chip}
                      </span>
                    ))}
                  </div>
                </motion.div>
              </AnimatePresence>

              {/* Stepper Controls */}
              <div className="mt-8 flex flex-wrap items-center justify-between gap-3 border-t border-white/10 pt-6">
                <button
                  type="button"
                  disabled={step === 0}
                  onClick={() => setStep((s) => Math.max(0, s - 1))}
                  className={cn(
                    "inline-flex min-h-[48px] items-center gap-2 rounded-2xl border px-4 text-sm font-bold transition",
                    step === 0
                      ? "cursor-not-allowed border-white/10 text-white/30"
                      : "border-white/25 bg-white/5 text-white hover:border-[#E2B84B] hover:text-[#E2B84B]"
                  )}
                >
                  <ArrowLeft className="h-4 w-4" />
                  <span>Back</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    if (isLast) {
                      onGetStarted();
                    } else {
                      setStep((s) => Math.min(CHAPTERS.length - 1, s + 1));
                    }
                  }}
                  className="slicko-press inline-flex min-h-[48px] flex-1 items-center justify-center gap-2 rounded-2xl bg-gradient-to-r from-[#E2B84B] to-[#C59B27] px-6 text-sm font-extrabold text-[#14090D] shadow-lg transition hover:brightness-105 sm:flex-initial sm:min-w-[210px]"
                >
                  <span>{isLast ? "Get Started" : "Continue"}</span>
                  <ArrowRight className="h-4 w-4" />
                </button>
              </div>

              <p className="mt-5 text-center text-xs text-[#C8B5BC]">
                Already registered on Slicko?{" "}
                <button
                  type="button"
                  onClick={onAlreadyHaveAccount}
                  className="font-extrabold text-[#E2B84B] underline-offset-4 hover:underline"
                >
                  Sign In to your account
                </button>
              </p>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}
