"use client";

import React, { useEffect, useMemo, useRef, useState } from "react";
import Image from "next/image";
import Link from "next/link";
import { AnimatePresence, motion } from "framer-motion";
import { useTheme } from "next-themes";
import {
  ChevronDown,
  Command,
  Heart,
  LogOut,
  MapPin,
  Moon,
  Package,
  Search,
  ShieldCheck,
  ShoppingBag,
  Sparkles,
  Sun,
  User,
  X,
  Zap,
} from "lucide-react";
import {
  BENGALURU_DELIVERY_HUBS,
  SLICKO_EASE,
  type LandingProduct,
} from "@/data/landingSeed";
import { formatInr } from "@/lib/utils";
import { SlickoLogo } from "@/components/brand/SlickoLogo";
import { useSlicko } from "@/providers/AppProviders";

interface LandingNavbarProps {
  products: LandingProduct[];
  express60Min: boolean;
  onToggleExpress60Min: (enabled: boolean) => void;
  onOpenMiniCart: () => void;
}

export function LandingNavbar({
  products,
  express60Min,
  onToggleExpress60Min,
  onOpenMiniCart,
}: LandingNavbarProps) {
  const {
    deliveryPin,
    setDeliveryPin,
    cartSummary,
    wishlistSlugs,
    user,
    logoutUser,
    addToCart,
  } = useSlicko();
  const { theme, setTheme } = useTheme();

  const [scrolled, setScrolled] = useState(false);
  const [pinPopoverOpen, setPinPopoverOpen] = useState(false);
  const [accountOpen, setAccountOpen] = useState(false);
  const [searchOpen, setSearchOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [customPin, setCustomPin] = useState("");
  const [mounted, setMounted] = useState(false);

  const searchInputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    setMounted(true);
    const onScroll = () => setScrolled(window.scrollY > 18);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  // Global Cmd+K / Ctrl+K shortcut for Instant Search Palette
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === "k") {
        e.preventDefault();
        setSearchOpen((prev) => !prev);
      } else if (e.key === "Escape") {
        setSearchOpen(false);
        setPinPopoverOpen(false);
        setAccountOpen(false);
      }
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, []);

  useEffect(() => {
    if (searchOpen) {
      window.setTimeout(() => searchInputRef.current?.focus(), 60);
    }
  }, [searchOpen]);

  const activeHub = useMemo(
    () =>
      BENGALURU_DELIVERY_HUBS.find((h) => h.pin === deliveryPin) ??
      BENGALURU_DELIVERY_HUBS[0],
    [deliveryPin]
  );

  const searchResults = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return products.slice(0, 6);
    return products
      .filter(
        (p) =>
          p.title.toLowerCase().includes(q) ||
          p.brandName.toLowerCase().includes(q) ||
          p.categoryName.toLowerCase().includes(q) ||
          p.tags.some((t) => t.toLowerCase().includes(q))
      )
      .slice(0, 6);
  }, [products, searchQuery]);

  const handleApplyCustomPin = (e: React.FormEvent) => {
    e.preventDefault();
    const cleaned = customPin.replace(/\D/g, "").slice(0, 6);
    if (cleaned.length === 6) {
      setDeliveryPin(cleaned);
      setCustomPin("");
      setPinPopoverOpen(false);
    }
  };

  return (
    <>
      <header
        className={`sticky top-0 z-40 w-full transition-all duration-300 ${
          scrolled
            ? "border-b border-[#E7E2DA]/90 bg-white/85 shadow-sm backdrop-blur-md dark:border-[#24302C]/90 dark:bg-[#0B0F0E]/85"
            : "border-b border-transparent bg-[#F7F3EE]/70 backdrop-blur-sm dark:bg-[#0B0F0E]/70"
        }`}
      >
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between gap-3 px-4 sm:px-6 lg:px-8">
          {/* Left: Brand Mark + Bengaluru PIN Pill + Nav Links */}
          <div className="flex items-center gap-3 lg:gap-5">
            <Link
              href="/"
              className="group flex items-center bg-transparent focus:outline-none"
              aria-label="Slicko Home"
            >
              <SlickoLogo compact showTagline={false} />
            </Link>

            {/* Interactive Bengaluru PIN + 60-Min Express Popover */}
            <div className="relative">
              <button
                type="button"
                onClick={() => {
                  setPinPopoverOpen((v) => !v);
                  setAccountOpen(false);
                }}
                aria-expanded={pinPopoverOpen}
                className="inline-flex items-center gap-1.5 rounded-full border border-[#E7E2DA] bg-white/90 px-3 py-1.5 text-xs font-semibold text-[#1C1917] transition-colors hover:border-[#0F6B4E] dark:border-[#24302C] dark:bg-[#151C1A] dark:text-[#F3F0EB]"
              >
                <MapPin className="h-3.5 w-3.5 text-[#0F6B4E] dark:text-[#34D399]" />
                <span className="hidden sm:inline">Deliver to</span>
                <span className="tabular-nums font-bold">
                  Bengaluru {deliveryPin}
                </span>
                {express60Min && (
                  <span className="hidden items-center gap-0.5 rounded-full bg-[#0F6B4E] px-1.5 py-0.5 text-[10px] font-bold text-white md:inline-flex">
                    <Zap className="h-2.5 w-2.5 fill-current" />
                    60m
                  </span>
                )}
                <ChevronDown className="h-3.5 w-3.5 text-[#78716C]" />
              </button>

              <AnimatePresence>
                {pinPopoverOpen && (
                  <motion.div
                    initial={{ opacity: 0, y: 8, scale: 0.97 }}
                    animate={{ opacity: 1, y: 0, scale: 1 }}
                    exit={{ opacity: 0, y: 6, scale: 0.97 }}
                    transition={{ duration: 0.2, ease: SLICKO_EASE }}
                    className="absolute left-0 top-11 z-50 w-80 rounded-2xl border border-[#E7E2DA] bg-white p-4 shadow-xl dark:border-[#24302C] dark:bg-[#151C1A]"
                  >
                    <div className="mb-3 flex items-center justify-between">
                      <div>
                        <p className="font-display text-sm font-bold text-[#1C1917] dark:text-[#F3F0EB]">
                          Hyperlocal Bengaluru Delivery
                        </p>
                        <p className="text-[11px] text-[#78716C] dark:text-[#94A39D]">
                          {express60Min
                            ? activeHub.express60Eta
                            : activeHub.standardEta}
                        </p>
                      </div>
                      <button
                        type="button"
                        onClick={() => setPinPopoverOpen(false)}
                        aria-label="Close delivery PIN selector"
                        className="rounded-lg p-1 text-[#78716C] hover:bg-[#F7F3EE] dark:hover:bg-[#1D2824]"
                      >
                        <X className="h-4 w-4" />
                      </button>
                    </div>

                    {/* Express 60-Min Dark Store Switch */}
                    <div className="mb-3 flex items-center justify-between rounded-xl border border-[#0F6B4E]/25 bg-[#0F6B4E]/8 px-3 py-2.5 dark:bg-[#0F6B4E]/15">
                      <div className="flex items-center gap-2">
                        <Zap className="h-4 w-4 fill-[#0F6B4E] text-[#0F6B4E] dark:fill-[#34D399] dark:text-[#34D399]" />
                        <div>
                          <p className="text-xs font-bold text-[#1C1917] dark:text-[#F3F0EB]">
                            Express 60-Min Mode
                          </p>
                          <p className="text-[10px] text-[#57534E] dark:text-[#A8B5B0]">
                            Filter dark-store ready stock
                          </p>
                        </div>
                      </div>
                      <button
                        type="button"
                        role="switch"
                        aria-checked={express60Min}
                        onClick={() => onToggleExpress60Min(!express60Min)}
                        className={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors ${
                          express60Min
                            ? "bg-[#0F6B4E]"
                            : "bg-[#D6D0C6] dark:bg-[#2A3833]"
                        }`}
                      >
                        <span
                          className={`inline-block h-4 w-4 transform rounded-full bg-white shadow transition-transform ${
                            express60Min ? "translate-x-6" : "translate-x-1"
                          }`}
                        />
                      </button>
                    </div>

                    <div className="space-y-1.5">
                      {BENGALURU_DELIVERY_HUBS.map((hub) => {
                        const selected = hub.pin === deliveryPin;
                        return (
                          <button
                            key={hub.pin}
                            type="button"
                            onClick={() => {
                              setDeliveryPin(hub.pin);
                              setPinPopoverOpen(false);
                            }}
                            className={`flex w-full items-center justify-between rounded-xl px-3 py-2 text-left text-xs transition-colors ${
                              selected
                                ? "bg-[#0F6B4E] text-white"
                                : "hover:bg-[#F7F3EE] dark:hover:bg-[#1D2824]"
                            }`}
                          >
                            <div>
                              <span className="tabular-nums font-bold">
                                {hub.pin}
                              </span>{" "}
                              · <span>{hub.area}</span>
                            </div>
                            <span
                              className={`text-[10px] font-semibold ${
                                selected
                                  ? "text-emerald-100"
                                  : "text-[#0F6B4E] dark:text-[#34D399]"
                              }`}
                            >
                              {express60Min ? "60 min" : "Today"}
                            </span>
                          </button>
                        );
                      })}
                    </div>

                    <form
                      onSubmit={handleApplyCustomPin}
                      className="mt-3 flex gap-1.5"
                    >
                      <input
                        type="text"
                        inputMode="numeric"
                        maxLength={6}
                        value={customPin}
                        onChange={(e) => setCustomPin(e.target.value)}
                        placeholder="Enter 6-digit PIN"
                        className="tabular-nums flex-1 rounded-xl border border-[#E7E2DA] bg-[#F7F3EE] px-3 py-1.5 text-xs outline-none focus:border-[#0F6B4E] dark:border-[#24302C] dark:bg-[#0B0F0E]"
                      />
                      <button
                        type="submit"
                        className="rounded-xl bg-[#3B261D] px-3 py-1.5 text-xs font-bold text-white hover:bg-[#0F6B4E]"
                      >
                        Apply
                      </button>
                    </form>
                  </motion.div>
                )}
              </AnimatePresence>
            </div>

            {/* Desktop Nav Links */}
            <nav
              aria-label="Primary navigation"
              className="hidden items-center gap-1 lg:flex"
            >
              {[
                { label: "Home", href: "/" },
                { label: "Shop", href: "/shop" },
                { label: "Categories", href: "/categories" },
                { label: "Deals", href: "#trending-deals" },
                { label: "Admin", href: "/admin" },
              ].map((item) => (
                <Link
                  key={item.label}
                  href={item.href}
                  className="rounded-full px-3 py-1.5 text-sm font-medium text-[#44403C] transition-colors hover:bg-white hover:text-[#0F6B4E] dark:text-[#C4CFCB] dark:hover:bg-[#151C1A] dark:hover:text-[#34D399]"
                >
                  {item.label}
                </Link>
              ))}
            </nav>
          </div>

          {/* Right: Cmd+K Search + Wishlist + Mini-Cart + Theme + Account */}
          <div className="flex items-center gap-1.5 sm:gap-2">
            <button
              type="button"
              onClick={() => setSearchOpen(true)}
              aria-label="Open instant search"
              className="inline-flex h-10 items-center gap-2 rounded-full border border-[#E7E2DA] bg-white/90 px-3 text-xs font-medium text-[#57534E] transition-colors hover:border-[#0F6B4E] hover:text-[#1C1917] dark:border-[#24302C] dark:bg-[#151C1A] dark:text-[#A8B5B0] dark:hover:text-white"
            >
              <Search className="h-4 w-4 text-[#0F6B4E] dark:text-[#34D399]" />
              <span className="hidden md:inline">Search sneakers, audio...</span>
              <kbd className="hidden items-center gap-0.5 rounded-md border border-[#E7E2DA] bg-[#F7F3EE] px-1.5 py-0.5 font-sans text-[10px] font-semibold text-[#78716C] xl:inline-flex dark:border-[#24302C] dark:bg-[#0B0F0E]">
                <Command className="h-2.5 w-2.5" />K
              </kbd>
            </button>

            <Link
              href="/account/wishlist"
              aria-label="Wishlist"
              className="relative flex h-10 w-10 items-center justify-center rounded-full border border-[#E7E2DA] bg-white/90 text-[#1C1917] transition-colors hover:border-[#0F6B4E] dark:border-[#24302C] dark:bg-[#151C1A] dark:text-[#F3F0EB]"
            >
              <Heart className="h-4 w-4" />
              {wishlistSlugs.length > 0 && (
                <motion.span
                  key={wishlistSlugs.length}
                  initial={{ scale: 0.6 }}
                  animate={{ scale: 1 }}
                  className="tabular-nums absolute -right-1 -top-1 flex h-5 min-w-[20px] items-center justify-center rounded-full bg-[#E11D48] px-1 text-[10px] font-bold text-white"
                >
                  {wishlistSlugs.length}
                </motion.span>
              )}
            </Link>

            <button
              type="button"
              onClick={onOpenMiniCart}
              aria-label="Open mini cart drawer"
              className="relative flex h-10 items-center gap-1.5 rounded-full bg-[#3B261D] px-3.5 text-xs font-bold text-[#F7F3EE] shadow-sm transition-colors hover:bg-[#0F6B4E] dark:bg-[#0F6B4E] dark:hover:bg-[#137A58]"
            >
              <ShoppingBag className="h-4 w-4" />
              <span className="hidden sm:inline">Bag</span>
              <motion.span
                key={cartSummary.itemCount}
                initial={{ scale: 0.6 }}
                animate={{ scale: 1 }}
                className="tabular-nums inline-flex h-5 min-w-[20px] items-center justify-center rounded-full bg-white/20 px-1.5 text-[11px] font-extrabold text-white"
              >
                {cartSummary.itemCount}
              </motion.span>
            </button>

            <button
              type="button"
              onClick={() => setTheme(theme === "dark" ? "light" : "dark")}
              aria-label="Toggle color theme"
              className="flex h-10 w-10 items-center justify-center rounded-full border border-[#E7E2DA] bg-white/90 text-[#1C1917] transition-colors hover:border-[#0F6B4E] dark:border-[#24302C] dark:bg-[#151C1A] dark:text-[#F3F0EB]"
            >
              {mounted && theme === "dark" ? (
                <Sun className="h-4 w-4 text-amber-300" />
              ) : (
                <Moon className="h-4 w-4" />
              )}
            </button>

            {/* Account Menu */}
            <div className="relative">
              <button
                type="button"
                onClick={() => {
                  setAccountOpen((v) => !v);
                  setPinPopoverOpen(false);
                }}
                aria-label="Account menu"
                className="flex h-10 items-center gap-2 rounded-full border border-[#E7E2DA] bg-white/90 pl-1.5 pr-3 text-xs font-semibold text-[#1C1917] transition-colors hover:border-[#0F6B4E] dark:border-[#24302C] dark:bg-[#151C1A] dark:text-[#F3F0EB]"
              >
                <span className="flex h-7 w-7 items-center justify-center rounded-full bg-[#0F6B4E] text-[11px] font-bold text-white">
                  {user ? user.fullName.slice(0, 2).toUpperCase() : "YK"}
                </span>
                <span className="hidden xl:inline">
                  {user?.fullName ?? "Sign In"}
                </span>
              </button>

              <AnimatePresence>
                {accountOpen && (
                  <motion.div
                    initial={{ opacity: 0, y: 8, scale: 0.97 }}
                    animate={{ opacity: 1, y: 0, scale: 1 }}
                    exit={{ opacity: 0, y: 6, scale: 0.97 }}
                    transition={{ duration: 0.18, ease: SLICKO_EASE }}
                    className="absolute right-0 top-12 z-50 w-60 rounded-2xl border border-[#E7E2DA] bg-white p-2 shadow-xl dark:border-[#24302C] dark:bg-[#151C1A]"
                  >
                    {user ? (
                      <>
                        <div className="border-b border-[#E7E2DA] px-3 py-2.5 dark:border-[#24302C]">
                          <p className="font-display text-sm font-bold text-[#1C1917] dark:text-[#F3F0EB]">
                            {user.fullName}
                          </p>
                          <p className="truncate text-[11px] text-[#78716C]">
                            {user.email}
                          </p>
                          <span className="mt-1 inline-flex items-center gap-1 rounded-full bg-[#0F6B4E]/12 px-2 py-0.5 text-[10px] font-bold text-[#0F6B4E] dark:text-[#34D399]">
                            <Sparkles className="h-2.5 w-2.5" />
                            Slicko Cash: {formatInr(user.slickoCashInr)}
                          </span>
                        </div>
                        <div className="mt-1 space-y-0.5">
                          <Link
                            href="/account"
                            onClick={() => setAccountOpen(false)}
                            className="flex items-center gap-2 rounded-xl px-3 py-2 text-xs font-medium hover:bg-[#F7F3EE] dark:hover:bg-[#1D2824]"
                          >
                            <User className="h-3.5 w-3.5 text-[#0F6B4E]" />
                            Profile & Addresses
                          </Link>
                          <Link
                            href="/account/orders"
                            onClick={() => setAccountOpen(false)}
                            className="flex items-center gap-2 rounded-xl px-3 py-2 text-xs font-medium hover:bg-[#F7F3EE] dark:hover:bg-[#1D2824]"
                          >
                            <Package className="h-3.5 w-3.5 text-[#0F6B4E]" />
                            My Orders & Tracking
                          </Link>
                          <Link
                            href="/admin"
                            onClick={() => setAccountOpen(false)}
                            className="flex items-center gap-2 rounded-xl px-3 py-2 text-xs font-medium hover:bg-[#F7F3EE] dark:hover:bg-[#1D2824]"
                          >
                            <ShieldCheck className="h-3.5 w-3.5 text-[#0F6B4E]" />
                            Admin Operations Portal
                          </Link>
                          <button
                            type="button"
                            onClick={() => {
                              logoutUser();
                              setAccountOpen(false);
                            }}
                            className="flex w-full items-center gap-2 rounded-xl px-3 py-2 text-xs font-semibold text-rose-600 hover:bg-rose-50 dark:text-rose-400 dark:hover:bg-rose-500/10"
                          >
                            <LogOut className="h-3.5 w-3.5" />
                            Sign Out
                          </button>
                        </div>
                      </>
                    ) : (
                      <div className="space-y-1 p-1">
                        <Link
                          href="/signup"
                          onClick={() => setAccountOpen(false)}
                          className="block w-full rounded-xl bg-[#6E1A2B] px-3 py-2 text-center text-xs font-bold text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
                        >
                          Create Slicko Account
                        </Link>
                        <Link
                          href="/login"
                          onClick={() => setAccountOpen(false)}
                          className="block rounded-xl px-3 py-2 text-center text-xs font-semibold hover:bg-[#F7F3EE] dark:hover:bg-[#1D2824]"
                        >
                          Sign In with Email
                        </Link>
                      </div>
                    )}
                  </motion.div>
                )}
              </AnimatePresence>
            </div>
          </div>
        </div>
      </header>

      {/* Cmd+K Instant Command Search Modal */}
      <AnimatePresence>
        {searchOpen && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="fixed inset-0 z-50 flex items-start justify-center bg-black/50 px-4 pt-[12vh] backdrop-blur-sm"
            onClick={() => setSearchOpen(false)}
          >
            <motion.div
              initial={{ opacity: 0, y: -12, scale: 0.97 }}
              animate={{ opacity: 1, y: 0, scale: 1 }}
              exit={{ opacity: 0, y: -10, scale: 0.97 }}
              transition={{ duration: 0.22, ease: SLICKO_EASE }}
              onClick={(e) => e.stopPropagation()}
              role="dialog"
              aria-modal="true"
              aria-label="Instant product search"
              className="w-full max-w-2xl overflow-hidden rounded-3xl border border-[#E7E2DA] bg-white shadow-2xl dark:border-[#24302C] dark:bg-[#151C1A]"
            >
              <div className="flex items-center gap-3 border-b border-[#E7E2DA] px-5 py-4 dark:border-[#24302C]">
                <Search className="h-5 w-5 text-[#0F6B4E] dark:text-[#34D399]" />
                <input
                  ref={searchInputRef}
                  type="text"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  placeholder="Search Nike Air Force 1, boAt Airdopes, Sony XM5, under ₹999..."
                  className="flex-1 bg-transparent text-sm text-[#1C1917] outline-none placeholder:text-[#78716C] dark:text-[#F3F0EB]"
                />
                <button
                  type="button"
                  onClick={() => setSearchOpen(false)}
                  aria-label="Close search"
                  className="rounded-lg p-1 text-[#78716C] hover:bg-[#F7F3EE] dark:hover:bg-[#1D2824]"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>

              <div className="max-h-[60vh] overflow-y-auto p-3">
                <div className="mb-2 flex items-center justify-between px-2">
                  <span className="text-[11px] font-bold uppercase tracking-wider text-[#78716C]">
                    {searchQuery.trim()
                      ? `Instant Matches (${searchResults.length})`
                      : "Trending Instant Picks"}
                  </span>
                  <Link
                    href={`/shop${searchQuery ? `?q=${encodeURIComponent(searchQuery)}` : ""}`}
                    onClick={() => setSearchOpen(false)}
                    className="text-xs font-semibold text-[#0F6B4E] hover:underline dark:text-[#34D399]"
                  >
                    View all in Shop →
                  </Link>
                </div>

                {searchResults.length === 0 ? (
                  <p className="py-10 text-center text-sm text-[#78716C]">
                    No instant matches for &ldquo;{searchQuery}&rdquo;. Try Nike,
                    Sony, or boAt.
                  </p>
                ) : (
                  <div className="space-y-1.5">
                    {searchResults.map((p) => {
                      const v = p.variants.find((x) => x.isDefault) ?? p.variants[0];
                      return (
                        <div
                          key={p.slug}
                          className="flex items-center justify-between gap-3 rounded-2xl p-2 transition-colors hover:bg-[#F7F3EE] dark:hover:bg-[#1C2623]"
                        >
                          <Link
                            href={`/products/${p.slug}`}
                            onClick={() => setSearchOpen(false)}
                            className="flex min-w-0 flex-1 items-center gap-3"
                          >
                            <div className="relative h-12 w-12 shrink-0 overflow-hidden rounded-xl bg-[#EFEAE2]">
                              <Image
                                src={p.imageUrl}
                                alt={p.title}
                                fill
                                sizes="48px"
                                className="object-cover"
                              />
                            </div>
                            <div className="min-w-0">
                              <p className="text-[10px] font-bold uppercase tracking-wider text-[#0F6B4E] dark:text-[#34D399]">
                                {p.brandName} · {p.categoryName}
                              </p>
                              <p className="truncate font-display text-sm font-bold text-[#1C1917] dark:text-[#F3F0EB]">
                                {p.title}
                              </p>
                            </div>
                          </Link>

                          <div className="flex shrink-0 items-center gap-3">
                            <span className="tabular-nums font-display text-sm font-extrabold text-[#1C1917] dark:text-[#F3F0EB]">
                              {formatInr(v?.sellingPrice ?? 0)}
                            </span>
                            <button
                              type="button"
                              onClick={() => {
                                if (v) addToCart(p, v.id, 1);
                                setSearchOpen(false);
                                onOpenMiniCart();
                              }}
                              className="rounded-full bg-[#3B261D] px-3 py-1.5 text-xs font-bold text-white hover:bg-[#0F6B4E] dark:bg-[#0F6B4E]"
                            >
                              + Add
                            </button>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>
    </>
  );
}
