"use client";

import React, { useState } from "react";
import {
  AlertCircle,
  ArrowLeft,
  ArrowRight,
  Eye,
  EyeOff,
  Lock,
  Mail,
  Phone,
  ShieldCheck,
  Sparkles,
  User,
  Zap,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { SlickoLogo } from "@/components/brand/SlickoLogo";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { cn } from "@/lib/utils";

interface AuthExperienceProps {
  initialMode?: "signup" | "signin";
  onSuccess?: () => void;
  onRevisitIntro?: () => void;
}

export function AuthExperience({
  initialMode = "signup",
  onSuccess,
  onRevisitIntro,
}: AuthExperienceProps) {
  const { loginUser, signupUser } = useSlicko();
  const [mode, setMode] = useState<"signup" | "signin">(initialMode);
  const [fullName, setFullName] = useState("");
  const [phone, setPhone] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [suggestSignIn, setSuggestSignIn] = useState(false);
  const [suggestCreateAccount, setSuggestCreateAccount] = useState(false);

  const clearFeedback = () => {
    setErrorMsg(null);
    setSuggestSignIn(false);
    setSuggestCreateAccount(false);
  };

  const switchMode = (next: "signup" | "signin") => {
    setMode(next);
    clearFeedback();
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    clearFeedback();
    setLoading(true);
    try {
      const result =
        mode === "signup"
          ? await signupUser(fullName, email, phone, password, confirmPassword)
          : await loginUser(email, password);

      if (!result.ok) {
        setErrorMsg(result.error);
        setSuggestSignIn(Boolean(result.suggestSignIn));
        setSuggestCreateAccount(Boolean(result.suggestCreateAccount));
        return;
      }

      onSuccess?.();
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="relative flex min-h-screen flex-col justify-center bg-[#FDF8F5] px-4 py-10 text-[#3A1D24] dark:bg-[#14090D] dark:text-[#F8EFEA] sm:px-6 lg:px-8">
      <div className="mx-auto w-full max-w-6xl">
        {/* Top Utility Strip */}
        <div className="mb-6 flex items-center justify-between gap-4">
          <SlickoLogo />
          {onRevisitIntro && (
            <button
              type="button"
              onClick={onRevisitIntro}
              className="inline-flex min-h-[44px] items-center gap-1.5 rounded-full border border-[rgba(197,155,39,0.4)] bg-white/85 px-4 text-xs font-bold text-[#6E1A2B] transition hover:border-[#6E1A2B] dark:bg-[#241219] dark:text-[#E2B84B]"
            >
              <ArrowLeft className="h-3.5 w-3.5" />
              <span>3-Part Intro</span>
            </button>
          )}
        </div>

        <div className="grid overflow-hidden rounded-[32px] border border-[rgba(197,155,39,0.35)] bg-white shadow-2xl dark:border-[rgba(226,184,75,0.25)] dark:bg-[#241219] lg:grid-cols-12">
          {/* Left Royal Editorial Panel */}
          <div className="relative flex flex-col justify-between overflow-hidden bg-gradient-to-br from-[#6E1A2B] via-[#4A111D] to-[#1D0B11] p-8 text-[#F8EFEA] sm:p-10 lg:col-span-5">
            <img
              src="/images/onboarding-curated-style.jpg"
              alt=""
              aria-hidden
              className="pointer-events-none absolute inset-0 h-full w-full object-cover opacity-20 mix-blend-luminosity"
            />
            <div className="relative z-10">
              <span className="inline-flex items-center gap-1.5 rounded-full border border-[#E2B84B]/45 bg-[#14090D]/55 px-3 py-1 text-[11px] font-extrabold uppercase tracking-wider text-[#E2B84B]">
                <Sparkles className="h-3.5 w-3.5" />
                {mode === "signup" ? "New Member Registration" : "Member Sign In"}
              </span>

              <h1 className="font-editorial mt-5 text-3xl font-bold leading-tight sm:text-4xl">
                {mode === "signup"
                  ? "Create Your Personal Slicko Account."
                  : "Welcome Back to Slicko India."}
              </h1>

              <p className="mt-3 text-sm leading-relaxed text-[#E7D6DC]">
                {mode === "signup"
                  ? "Register once to personalize your storefront, Bengaluru 60-Min Express addresses, Smart Wallet UPI handle, and live order tracking."
                  : "Sign in with your registered email and password to restore your personalized storefront, Smart Wallet, and wishlist."}
              </p>
            </div>

            <div className="relative z-10 mt-8 space-y-3 rounded-2xl border border-[#E2B84B]/30 bg-[#14090D]/55 p-4 text-xs text-[#F5E9ED] backdrop-blur-md">
              <div className="flex items-center gap-2.5">
                <Zap className="h-4 w-4 shrink-0 text-[#E2B84B]" />
                <span>60-Min Express &amp; Try at Home across Bengaluru</span>
              </div>
              <div className="flex items-center gap-2.5">
                <ShieldCheck className="h-4 w-4 shrink-0 text-[#6EE7B7]" />
                <span>Salted PBKDF2-SHA256 credential protection</span>
              </div>
            </div>
          </div>

          {/* Right Interactive Auth Form */}
          <div className="p-7 sm:p-10 lg:col-span-7">
            <div className="mx-auto max-w-md space-y-6">
              {/* Mode Segmented Toggle */}
              <div
                role="tablist"
                aria-label="Authentication mode"
                className="grid grid-cols-2 rounded-2xl border border-[rgba(197,155,39,0.3)] bg-[#FDF8F5] p-1 dark:bg-[#14090D]"
              >
                <button
                  type="button"
                  role="tab"
                  aria-selected={mode === "signup"}
                  onClick={() => switchMode("signup")}
                  className={cn(
                    "min-h-[44px] rounded-xl text-sm font-extrabold transition",
                    mode === "signup"
                      ? "bg-[#6E1A2B] text-white shadow dark:bg-[#E2B84B] dark:text-[#14090D]"
                      : "text-[#6E5258] hover:text-[#3A1D24] dark:text-[#C8B5BC]"
                  )}
                >
                  Create Account
                </button>
                <button
                  type="button"
                  role="tab"
                  aria-selected={mode === "signin"}
                  onClick={() => switchMode("signin")}
                  className={cn(
                    "min-h-[44px] rounded-xl text-sm font-extrabold transition",
                    mode === "signin"
                      ? "bg-[#6E1A2B] text-white shadow dark:bg-[#E2B84B] dark:text-[#14090D]"
                      : "text-[#6E5258] hover:text-[#3A1D24] dark:text-[#C8B5BC]"
                  )}
                >
                  Sign In
                </button>
              </div>

              <div>
                <h2 className="font-display text-2xl font-extrabold">
                  {mode === "signup" ? "Join Slicko" : "Sign In to Slicko"}
                </h2>
                <p className="mt-1 text-sm text-[#6E5258] dark:text-[#C8B5BC]">
                  {mode === "signup"
                    ? "Enter your details below—everything on Slicko will be tailored to your registered name."
                    : "Enter your registered email and password to continue shopping."}
                </p>
              </div>

              {errorMsg && (
                <div
                  role="alert"
                  className="rounded-2xl border border-rose-500/35 bg-rose-50/90 p-3.5 text-xs text-rose-900 dark:bg-rose-950/40 dark:text-rose-200"
                >
                  <div className="flex items-start gap-2">
                    <AlertCircle className="mt-0.5 h-4 w-4 shrink-0 text-rose-600 dark:text-rose-400" />
                    <div className="space-y-2">
                      <p className="font-semibold leading-relaxed">{errorMsg}</p>
                      {suggestSignIn && (
                        <button
                          type="button"
                          onClick={() => switchMode("signin")}
                          className="font-extrabold text-[#6E1A2B] underline dark:text-[#E2B84B]"
                        >
                          Switch to Sign In →
                        </button>
                      )}
                      {suggestCreateAccount && (
                        <button
                          type="button"
                          onClick={() => switchMode("signup")}
                          className="font-extrabold text-[#6E1A2B] underline dark:text-[#E2B84B]"
                        >
                          Create a New Account →
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              )}

              <form onSubmit={handleSubmit} className="space-y-4">
                {mode === "signup" && (
                  <>
                    <div>
                      <label className="mb-1.5 block text-xs font-bold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
                        Full Name
                      </label>
                      <div className="relative">
                        <User className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[#6E1A2B] dark:text-[#E2B84B]" />
                        <Input
                          required
                          autoComplete="name"
                          value={fullName}
                          onChange={(e) => {
                            setFullName(e.target.value);
                            clearFeedback();
                          }}
                          placeholder="e.g. Aarav Sharma"
                          className="pl-10"
                        />
                      </div>
                    </div>

                    <div>
                      <label className="mb-1.5 block text-xs font-bold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
                        Indian Mobile Number
                      </label>
                      <div className="relative">
                        <Phone className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[#6E1A2B] dark:text-[#E2B84B]" />
                        <Input
                          required
                          type="tel"
                          autoComplete="tel"
                          value={phone}
                          onChange={(e) => {
                            setPhone(e.target.value);
                            clearFeedback();
                          }}
                          placeholder="+91 98765 43210"
                          className="pl-10"
                        />
                      </div>
                    </div>
                  </>
                )}

                <div>
                  <label className="mb-1.5 block text-xs font-bold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
                    Email Address
                  </label>
                  <div className="relative">
                    <Mail className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[#6E1A2B] dark:text-[#E2B84B]" />
                    <Input
                      type="email"
                      required
                      autoComplete="email"
                      value={email}
                      onChange={(e) => {
                        setEmail(e.target.value);
                        clearFeedback();
                      }}
                      placeholder="you@example.com"
                      className="pl-10"
                    />
                  </div>
                </div>

                <div>
                  <label className="mb-1.5 block text-xs font-bold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
                    Password
                  </label>
                  <div className="relative">
                    <Lock className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[#6E1A2B] dark:text-[#E2B84B]" />
                    <Input
                      type={showPassword ? "text" : "password"}
                      required
                      minLength={6}
                      autoComplete={
                        mode === "signup" ? "new-password" : "current-password"
                      }
                      value={password}
                      onChange={(e) => {
                        setPassword(e.target.value);
                        clearFeedback();
                      }}
                      placeholder={
                        mode === "signup"
                          ? "Minimum 6 characters"
                          : "Enter your password"
                      }
                      className="pl-10 pr-11"
                    />
                    <button
                      type="button"
                      onClick={() => setShowPassword((v) => !v)}
                      aria-label={showPassword ? "Hide password" : "Show password"}
                      className="absolute right-2 top-1/2 flex h-9 w-9 -translate-y-1/2 items-center justify-center rounded-lg text-[#6E5258] hover:text-[#3A1D24] dark:text-[#C8B5BC]"
                    >
                      {showPassword ? (
                        <EyeOff className="h-4 w-4" />
                      ) : (
                        <Eye className="h-4 w-4" />
                      )}
                    </button>
                  </div>
                </div>

                {mode === "signup" && (
                  <div>
                    <label className="mb-1.5 block text-xs font-bold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
                      Confirm Password
                    </label>
                    <div className="relative">
                      <Lock className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[#6E1A2B] dark:text-[#E2B84B]" />
                      <Input
                        type={showPassword ? "text" : "password"}
                        required
                        minLength={6}
                        autoComplete="new-password"
                        value={confirmPassword}
                        onChange={(e) => {
                          setConfirmPassword(e.target.value);
                          clearFeedback();
                        }}
                        placeholder="Re-enter your password"
                        className="pl-10"
                      />
                    </div>
                  </div>
                )}

                <Button
                  type="submit"
                  size="lg"
                  disabled={loading}
                  className="min-h-[48px] w-full rounded-2xl bg-[#6E1A2B] font-extrabold text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D] dark:hover:brightness-105"
                >
                  <span>
                    {loading
                      ? mode === "signup"
                        ? "Creating Account..."
                        : "Signing In..."
                      : mode === "signup"
                        ? "Create Slicko Account"
                        : "Sign In to Slicko"}
                  </span>
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </form>

              <p className="text-center text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                {mode === "signup"
                  ? "Already registered on Slicko? "
                  : "New to Slicko? "}
                <button
                  type="button"
                  onClick={() =>
                    switchMode(mode === "signup" ? "signin" : "signup")
                  }
                  className="font-extrabold text-[#6E1A2B] hover:underline dark:text-[#E2B84B]"
                >
                  {mode === "signup" ? "Sign In" : "Create Account"}
                </button>
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
