"use client";

import React, { useEffect, useMemo, useRef, useState } from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import {
  AlertTriangle,
  Bell,
  Camera,
  ChevronDown,
  Command,
  Gift,
  Heart,
  HelpCircle,
  LayoutDashboard,
  LogIn,
  LogOut,
  MapPin,
  Menu,
  Mic,
  Package,
  Search,
  ShoppingBag,
  Sparkles,
  Store,
  Truck,
  User,
  Wallet,
  X,
  Zap,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { getFirstName, getInitials } from "@/lib/account-vault";
import { BENGALURU_PINS } from "@/lib/catalog-data";
import { cn, formatInr } from "@/lib/utils";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { SlickoLogo } from "@/components/brand/SlickoLogo";
import { MiniCartDrawer } from "@/components/landing/MiniCartDrawer";

const CATEGORY_RAIL_ITEMS = [
  { slug: "", label: "All" },
  { slug: "sarees", label: "Banarasi Sarees" },
  { slug: "watches", label: "Watches" },
  { slug: "men", label: "Menswear" },
  { slug: "footwear", label: "Footwear" },
  { slug: "bags", label: "Bags" },
  { slug: "beauty", label: "Beauty" },
  { slug: "home-living", label: "Home & Living" },
  { slug: "babyshop", label: "BabyShop" },
  { slug: "genz", label: "GenZ" },
  { slug: "luxe", label: "Luxe" },
  { slug: "wedding-edit", label: "Royal Wedding" },
  { slug: "festive-edit", label: "Festive Live" },
];

const LANG_LABELS: Record<
  "en" | "kn" | "hi",
  { deliverTo: string; searchHint: string; expressLabel: string }
> = {
  en: {
    deliverTo: "Deliver to",
    searchHint: "Search Banarasi sarees, Seiko watches, Nike...",
    expressLabel: "Express 60-Min Mode (~20 MINS)",
  },
  kn: {
    deliverTo: "ವಿತರಣೆ ಸ್ಥಳ",
    searchHint: "ಬನಾರಸಿ ಸೀರೆ, ವಾಚ್, ಶೂ ಹುಡುಕಿ...",
    expressLabel: "ಎಕ್ಸ್‌ಪ್ರೆಸ್ 60-ನಿಮಿಷ (~20 MINS)",
  },
  hi: {
    deliverTo: "डिलीवरी स्थान",
    searchHint: "बनारसी साड़ी, घड़ी, जूते खोजें...",
    expressLabel: "एक्सप्रेस 60-मिनट (~20 MINS)",
  },
};

export function StorefrontNavbar() {
  const pathname = usePathname();
  const router = useRouter();
  const {
    user,
    deliveryPin,
    setDeliveryPin,
    cartSummary,
    wishlistSlugs,
    notifications,
    products,
    categories,
    logoutUser,
    language,
    setLanguage,
    giftMode,
    setGiftMode,
    express60Min,
    setExpress60Min,
    cartDrawerOpen,
    setCartDrawerOpen,
    smartWallet,
    orders,
    pushToast,
  } = useSlicko();

  const [pinModalOpen, setPinModalOpen] = useState(false);
  const [customPin, setCustomPin] = useState(deliveryPin);
  const [searchOpen, setSearchOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [menuDrawerOpen, setMenuDrawerOpen] = useState(false);
  const [voiceListening, setVoiceListening] = useState(false);
  const searchInputRef = useRef<HTMLInputElement>(null);
  const snapFileRef = useRef<HTMLInputElement>(null);

  const unreadCount = notifications.filter((n) => n.unread).length;
  const activePinInfo = BENGALURU_PINS.find((p) => p.pin === deliveryPin);
  const isBengaluruServiceable = Boolean(
    activePinInfo || /^560\d{3}$/.test(deliveryPin)
  );
  const liveOrder = orders[0];
  const l10n = LANG_LABELS[language];

  // Cmd+K / Ctrl+K shortcut for Global Search
  useEffect(() => {
    const handler = (e: KeyboardEvent) => {
      if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === "k") {
        e.preventDefault();
        setSearchOpen((open) => !open);
      } else if (e.key === "Escape") {
        setSearchOpen(false);
        setPinModalOpen(false);
        setMenuDrawerOpen(false);
      }
    };
    window.addEventListener("keydown", handler);
    return () => window.removeEventListener("keydown", handler);
  }, []);

  useEffect(() => {
    if (searchOpen) {
      setTimeout(() => searchInputRef.current?.focus(), 40);
    }
  }, [searchOpen]);

  const searchResults = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return products.slice(0, 6);
    return products
      .filter(
        (p) =>
          p.title.toLowerCase().includes(q) ||
          p.brandName.toLowerCase().includes(q) ||
          p.categoryName.toLowerCase().includes(q)
      )
      .slice(0, 6);
  }, [products, searchQuery]);

  const handlePinSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const cleaned = customPin.replace(/\D/g, "").slice(0, 6);
    if (cleaned.length === 6) {
      setDeliveryPin(cleaned);
      setPinModalOpen(false);
    }
  };

  const handleSnapUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    pushToast({
      title: `Snap-to-Shop AI scanned "${file.name}"`,
      description: "Matched Royal Banarasi Silk & Heritage Gold styles in stock.",
      tone: "emerald",
    });
    router.push("/shop?q=silk");
  };

  const handleVoiceSearch = () => {
    setVoiceListening(true);
    pushToast({
      title: "Listening for Voice Search...",
      description: "Matched: \"Royal Banarasi Saree under ₹5,000\"",
      tone: "emerald",
    });
    setTimeout(() => {
      setVoiceListening(false);
      setSearchQuery("Saree");
      setSearchOpen(true);
    }, 900);
  };

  const curatedCollections = useMemo(
    () => categories.filter((c) => c.departmentType === "COLLECTION"),
    [categories]
  );

  return (
    <>
      <header className="slicko-glass-strong sticky top-11 z-40 border-b border-[rgba(197,155,39,0.3)] shadow-sm dark:border-[rgba(226,184,75,0.22)]">
        {/* ROW 1: Brand Wordmark, Bengaluru PIN, Wide Cmd+K Search, Lang, Gift, Smart Wallet, Wishlist, Cart Drawer, 3-Line Menu */}
        <div className="mx-auto flex min-h-[68px] max-w-7xl items-center justify-between gap-2.5 px-4 py-2 sm:px-6 lg:px-8">
          {/* Left: Transparent Slicko Wordmark + Bengaluru PIN Selector */}
          <div className="flex items-center gap-3">
            <Link
              href="/"
              aria-label="Slicko Home"
              className="flex min-h-[44px] items-center bg-transparent"
            >
              <SlickoLogo />
            </Link>

            <button
              type="button"
              onClick={() => {
                setCustomPin(deliveryPin);
                setPinModalOpen(true);
              }}
              className="hidden min-h-[44px] items-center gap-2 rounded-2xl border border-[rgba(197,155,39,0.32)] bg-white/75 px-3 py-1.5 text-left transition hover:border-[#6E1A2B] dark:border-[rgba(226,184,75,0.25)] dark:bg-[#241219]/80 xl:flex"
            >
              <MapPin className="h-4 w-4 shrink-0 text-[#6E1A2B] dark:text-[#E2B84B]" />
              <div className="leading-tight">
                <p className="text-[10px] font-semibold text-[#6E5258] dark:text-[#C8B5BC]">
                  {user
                    ? `${l10n.deliverTo} ${getFirstName(user.fullName)}`
                    : l10n.deliverTo}
                </p>
                <p className="tabular-nums text-xs font-extrabold text-[#3A1D24] dark:text-[#F8EFEA]">
                  {isBengaluruServiceable
                    ? `${activePinInfo?.area.split(",")[0] ?? "Jayanagar"}, Bengaluru - ${deliveryPin}`
                    : `PIN ${deliveryPin} · 3-5 Days`}
                </p>
              </div>
              <ChevronDown className="h-3.5 w-3.5 text-[#C59B27]" />
            </button>
          </div>

          {/* Center: Wide Cmd+K Global Search Bar + Snap-to-Shop AI + Voice Search */}
          <div className="hidden flex-1 max-w-md items-center gap-1 rounded-2xl border border-[rgba(197,155,39,0.35)] bg-white/85 px-3 py-1 shadow-xs transition focus-within:border-[#6E1A2B] dark:border-[rgba(226,184,75,0.28)] dark:bg-[#241219]/90 md:flex">
            <button
              type="button"
              onClick={() => setSearchOpen(true)}
              className="flex min-h-[38px] flex-1 items-center gap-2 text-left text-xs text-[#6E5258] dark:text-[#C8B5BC]"
            >
              <Search className="h-4 w-4 shrink-0 text-[#6E1A2B] dark:text-[#E2B84B]" />
              <span className="truncate">{l10n.searchHint}</span>
            </button>
            <input
              ref={snapFileRef}
              type="file"
              accept="image/*"
              onChange={handleSnapUpload}
              className="hidden"
            />
            <button
              type="button"
              onClick={() => snapFileRef.current?.click()}
              aria-label="Snap-to-Shop AI visual search"
              title="Snap-to-Shop AI Visual Search"
              className="flex h-9 w-9 items-center justify-center rounded-xl text-[#6E1A2B] hover:bg-[#F9EBEE] dark:text-[#E2B84B] dark:hover:bg-[#3A2029]"
            >
              <Camera className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={handleVoiceSearch}
              aria-label="Voice Search"
              title="Voice Search"
              className={cn(
                "flex h-9 w-9 items-center justify-center rounded-xl transition",
                voiceListening
                  ? "animate-pulse bg-[#6E1A2B] text-white"
                  : "text-[#6E1A2B] hover:bg-[#F9EBEE] dark:text-[#E2B84B] dark:hover:bg-[#3A2029]"
              )}
            >
              <Mic className="h-4 w-4" />
            </button>
            <kbd className="hidden items-center gap-0.5 rounded-lg border border-[rgba(197,155,39,0.3)] bg-[#FDF8F5] px-1.5 py-0.5 font-mono text-[10px] font-bold text-[#6E5258] dark:bg-[#14090D] dark:text-[#C8B5BC] lg:inline-flex">
              <Command className="h-2.5 w-2.5" />K
            </kbd>
          </div>

          {/* Right Controls: Language, Gift Mode, Smart Wallet, Wishlist, Cart Drawer, 3-Line Menu */}
          <div className="flex items-center gap-1.5">
            {/* Tri-Lingual Switcher (EN | ಕನ್ನಡ | हिं) */}
            <div
              role="group"
              aria-label="Language switcher"
              className="hidden items-center rounded-full border border-[rgba(197,155,39,0.35)] bg-white/80 p-0.5 text-[11px] font-bold dark:bg-[#241219] lg:inline-flex"
            >
              {(
                [
                  ["en", "EN"],
                  ["kn", "ಕನ್ನಡ"],
                  ["hi", "हिं"],
                ] as const
              ).map(([code, label]) => (
                <button
                  key={code}
                  type="button"
                  onClick={() => setLanguage(code)}
                  className={cn(
                    "min-h-[30px] rounded-full px-2 py-0.5 transition",
                    language === code
                      ? "bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
                      : "text-[#6E5258] hover:text-[#3A1D24] dark:text-[#C8B5BC]"
                  )}
                >
                  {label}
                </button>
              ))}
            </div>

            {/* Gift Mode Toggle */}
            <button
              type="button"
              onClick={() => setGiftMode(!giftMode)}
              aria-pressed={giftMode}
              title="Toggle Gift Mode"
              className={cn(
                "hidden min-h-[44px] items-center gap-1.5 rounded-full border px-3 text-xs font-bold transition xl:inline-flex",
                giftMode
                  ? "border-[#C59B27] bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
                  : "border-[rgba(197,155,39,0.32)] bg-white/80 text-[#3A1D24] hover:border-[#6E1A2B] dark:bg-[#241219] dark:text-[#F8EFEA]"
              )}
            >
              <Gift className="h-3.5 w-3.5" />
              <span>Gift</span>
            </button>

            {/* Smart Wallet Pill */}
            <Link
              href="/account/wallet"
              className="hidden min-h-[44px] items-center gap-1.5 rounded-full border border-[rgba(197,155,39,0.4)] bg-[#FCF6E3]/90 px-3 text-xs font-extrabold text-[#3A1D24] transition hover:border-[#6E1A2B] dark:bg-[#2B2111] dark:text-[#F8E09B] sm:inline-flex"
            >
              <Wallet className="h-3.5 w-3.5 text-[#6E1A2B] dark:text-[#E2B84B]" />
              <span className="tabular-nums">
                {formatInr(smartWallet.balanceInr)}
              </span>
            </Link>

            {/* Personalized Account Chip */}
            {user && (
              <Link
                href="/account"
                className="hidden min-h-[44px] items-center gap-2 rounded-full border border-[rgba(197,155,39,0.35)] bg-white/85 pl-1.5 pr-3 text-xs font-extrabold text-[#3A1D24] transition hover:border-[#6E1A2B] dark:bg-[#241219] dark:text-[#F8EFEA] lg:inline-flex"
              >
                <span className="flex h-7 w-7 items-center justify-center rounded-full bg-gradient-to-br from-[#6E1A2B] to-[#C59B27] text-[10px] font-extrabold text-white">
                  {getInitials(user.fullName)}
                </span>
                <span className="max-w-[96px] truncate">
                  {getFirstName(user.fullName)}
                </span>
              </Link>
            )}

            {/* Mobile Search Button */}
            <button
              type="button"
              onClick={() => setSearchOpen(true)}
              aria-label="Open Search"
              className="flex h-11 w-11 items-center justify-center rounded-xl text-[#3A1D24] hover:bg-[#F9EBEE] dark:text-[#F8EFEA] dark:hover:bg-[#2E1720] md:hidden"
            >
              <Search className="h-5 w-5" />
            </button>

            {/* Wishlist Badge */}
            <Link
              href="/account/wishlist"
              aria-label="Wishlist"
              className="relative flex h-11 w-11 items-center justify-center rounded-xl text-[#3A1D24] transition hover:bg-[#F9EBEE] dark:text-[#F8EFEA] dark:hover:bg-[#2E1720]"
            >
              <Heart className="h-5 w-5" />
              {wishlistSlugs.length > 0 && (
                <span className="tabular-nums absolute right-1 top-1 flex h-4 min-w-4 items-center justify-center rounded-full bg-[#6E1A2B] px-1 text-[10px] font-bold text-white dark:bg-[#E2B84B] dark:text-[#14090D]">
                  {wishlistSlugs.length}
                </span>
              )}
            </Link>

            {/* Slide-Over Cart Drawer Trigger */}
            <button
              type="button"
              onClick={() => setCartDrawerOpen(true)}
              aria-label="Open Cart Drawer"
              className="relative flex h-11 w-11 items-center justify-center rounded-xl bg-[#6E1A2B] text-white shadow-sm transition hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
            >
              <ShoppingBag className="h-5 w-5" />
              {cartSummary.itemCount > 0 && (
                <span className="tabular-nums absolute -right-1 -top-1 flex h-5 min-w-5 items-center justify-center rounded-full border border-white bg-[#0F6B4E] px-1 text-[10px] font-extrabold text-white dark:border-[#14090D]">
                  {cartSummary.itemCount}
                </span>
              )}
            </button>

            {/* 3-Line Menu Drawer Trigger */}
            <button
              type="button"
              onClick={() => setMenuDrawerOpen(true)}
              aria-label="Open Account and Menu Drawer"
              className="relative flex h-11 w-11 items-center justify-center rounded-xl border border-[rgba(197,155,39,0.35)] bg-white/80 text-[#3A1D24] transition hover:border-[#6E1A2B] dark:bg-[#241219] dark:text-[#F8EFEA]"
            >
              <Menu className="h-5 w-5" />
              {unreadCount > 0 && (
                <span className="absolute right-2 top-2 h-2 w-2 rounded-full bg-[#C59B27]" />
              )}
            </button>
          </div>
        </div>

        {/* ROW 2: Horizontal Category Rail + Live Order Pill + Express 60-Min Mode Toggle */}
        <div className="border-t border-[rgba(197,155,39,0.2)] bg-[#FDF8F5]/75 dark:border-[rgba(226,184,75,0.16)] dark:bg-[#14090D]/80">
          <div className="mx-auto flex max-w-7xl items-center justify-between gap-3 px-4 py-1.5 sm:px-6 lg:px-8">
            <nav
              aria-label="Category rail"
              className="no-scrollbar flex flex-1 items-center gap-1.5 overflow-x-auto py-0.5"
            >
              {CATEGORY_RAIL_ITEMS.map((item) => {
                const href = item.slug
                  ? `/shop?category=${item.slug}`
                  : "/shop";
                const isActive =
                  pathname === "/shop" && item.slug === "";
                return (
                  <Link
                    key={item.label}
                    href={href}
                    className={cn(
                      "min-h-[34px] shrink-0 inline-flex items-center rounded-full px-3 py-1 text-xs font-bold transition",
                      isActive
                        ? "bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
                        : "text-[#3A1D24] hover:bg-[#F9EBEE] hover:text-[#6E1A2B] dark:text-[#F8EFEA] dark:hover:bg-[#241219] dark:hover:text-[#E2B84B]"
                    )}
                  >
                    {item.label}
                  </Link>
                );
              })}
              {curatedCollections.slice(0, 4).map((col) => (
                <Link
                  key={col.slug}
                  href={`/shop?category=${col.slug}`}
                  className="hidden min-h-[34px] shrink-0 items-center rounded-full border border-[rgba(197,155,39,0.3)] bg-white/70 px-3 py-1 text-[11px] font-bold text-[#6E1A2B] transition hover:bg-[#6E1A2B] hover:text-white dark:bg-[#241219] dark:text-[#E2B84B] xl:inline-flex"
                >
                  {col.name}
                </Link>
              ))}
            </nav>

            <div className="hidden shrink-0 items-center gap-2 md:flex">
              {/* Live Order Pill */}
              {liveOrder && (
                <Link
                  href={`/account/orders/${liveOrder.orderNumber.replace("#", "")}`}
                  className="inline-flex min-h-[34px] items-center gap-1.5 rounded-full border border-[#0F6B4E]/35 bg-[#E6F4EE]/85 px-3 py-1 text-[11px] font-extrabold text-[#0F6B4E] transition hover:bg-[#E6F4EE] dark:bg-[#0C2E22] dark:text-[#6EE7B7]"
                >
                  <Truck className="h-3.5 w-3.5" />
                  <span className="tabular-nums">
                    Order {liveOrder.orderNumber} • Out for Delivery
                  </span>
                </Link>
              )}

              {/* Express 60-Min Mode Toggle */}
              <button
                type="button"
                onClick={() => setExpress60Min(!express60Min)}
                aria-pressed={express60Min}
                className={cn(
                  "inline-flex min-h-[34px] items-center gap-1.5 rounded-full border px-3 py-1 text-[11px] font-extrabold transition",
                  express60Min
                    ? "border-[#C59B27] bg-[#6E1A2B] text-white shadow-sm dark:bg-[#E2B84B] dark:text-[#14090D]"
                    : "border-[rgba(197,155,39,0.35)] bg-white/85 text-[#3A1D24] hover:border-[#6E1A2B] dark:bg-[#241219] dark:text-[#F8EFEA]"
                )}
              >
                <Zap className="h-3.5 w-3.5 text-[#E2B84B] dark:text-current" />
                <span className="tabular-nums">{l10n.expressLabel}</span>
              </button>
            </div>
          </div>
        </div>
      </header>

      {/* 3-Line Slide-Over Account & Menu Drawer */}
      {menuDrawerOpen && (
        <div
          className="fixed inset-0 z-[75] flex justify-end bg-[#14090D]/60 backdrop-blur-sm"
          onClick={() => setMenuDrawerOpen(false)}
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="slicko-glass-strong flex h-full w-full max-w-sm flex-col border-l border-[rgba(197,155,39,0.35)] p-5 shadow-2xl"
          >
            <div className="flex items-center justify-between border-b border-[rgba(197,155,39,0.25)] pb-4">
              <SlickoLogo compact showTagline={false} />
              <button
                type="button"
                onClick={() => setMenuDrawerOpen(false)}
                aria-label="Close menu"
                className="flex h-11 w-11 items-center justify-center rounded-full border border-[rgba(197,155,39,0.3)]"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            {/* User Profile Card */}
            <div className="mt-4 rounded-2xl border border-[rgba(197,155,39,0.3)] bg-white/90 p-4 dark:bg-[#241219]">
              {user ? (
                <div className="flex items-center justify-between gap-3">
                  <div>
                    <p className="font-display text-sm font-extrabold">
                      {user.fullName}
                    </p>
                    <p className="text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                      {user.email}
                    </p>
                    <p className="tabular-nums mt-1 text-xs font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
                      Smart Wallet: {formatInr(smartWallet.balanceInr)} ·{" "}
                      {smartWallet.coins} Coins
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => {
                      logoutUser();
                      setMenuDrawerOpen(false);
                    }}
                    className="flex h-10 w-10 items-center justify-center rounded-xl text-rose-600 hover:bg-rose-50 dark:hover:bg-rose-950/40"
                    title="Sign out"
                  >
                    <LogOut className="h-4 w-4" />
                  </button>
                </div>
              ) : (
                <div className="grid grid-cols-2 gap-2">
                  <Link
                    href="/signup"
                    onClick={() => setMenuDrawerOpen(false)}
                    className="flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl bg-[#6E1A2B] text-xs font-bold text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
                  >
                    Create Account
                  </Link>
                  <Link
                    href="/login"
                    onClick={() => setMenuDrawerOpen(false)}
                    className="flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl border border-[rgba(197,155,39,0.4)] text-xs font-bold text-[#3A1D24] dark:text-[#F8EFEA]"
                  >
                    <LogIn className="h-3.5 w-3.5" /> Sign In
                  </Link>
                </div>
              )}
            </div>

            {/* Mobile PIN + Language + Gift Mode Quick Controls */}
            <div className="mt-3 grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={() => {
                  setMenuDrawerOpen(false);
                  setPinModalOpen(true);
                }}
                className="flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl border border-[rgba(197,155,39,0.3)] bg-white/80 px-3 text-xs font-bold dark:bg-[#241219]"
              >
                <MapPin className="h-3.5 w-3.5 text-[#6E1A2B] dark:text-[#E2B84B]" />
                PIN {deliveryPin}
              </button>
              <button
                type="button"
                onClick={() => setGiftMode(!giftMode)}
                className={cn(
                  "flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl border px-3 text-xs font-bold",
                  giftMode
                    ? "border-[#C59B27] bg-[#6E1A2B] text-white"
                    : "border-[rgba(197,155,39,0.3)] bg-white/80 dark:bg-[#241219]"
                )}
              >
                <Gift className="h-3.5 w-3.5" />
                Gift Mode {giftMode ? "ON" : "OFF"}
              </button>
            </div>

            {/* Menu Links */}
            <nav className="mt-4 flex-1 space-y-1 overflow-y-auto">
              {[
                { href: "/account/orders", label: "My Orders & Tracking", icon: Package },
                { href: "/account/wallet", label: `Smart Wallet (${formatInr(smartWallet.balanceInr)})`, icon: Wallet },
                { href: "/account/wishlist", label: `Wishlist (${wishlistSlugs.length})`, icon: Heart },
                { href: "/notifications", label: `Notifications (${unreadCount} unread)`, icon: Bell },
                { href: "/help", label: "Help Centre & Support Tickets", icon: HelpCircle },
                { href: "/compare", label: "Compare Products", icon: Sparkles },
                { href: "/account", label: "Account & Loyalty Hub", icon: User },
                { href: "/seller", label: "Seller Portal", icon: Store },
                { href: "/admin", label: "Admin Dashboard", icon: LayoutDashboard },
              ].map((item) => {
                const Icon = item.icon;
                return (
                  <Link
                    key={item.href}
                    href={item.href}
                    onClick={() => setMenuDrawerOpen(false)}
                    className="flex min-h-[44px] items-center gap-3 rounded-xl px-3 py-2 text-sm font-bold text-[#3A1D24] transition hover:bg-[#F9EBEE] dark:text-[#F8EFEA] dark:hover:bg-[#241219]"
                  >
                    <Icon className="h-4 w-4 text-[#6E1A2B] dark:text-[#E2B84B]" />
                    <span>{item.label}</span>
                  </Link>
                );
              })}
            </nav>
          </div>
        </div>
      )}

      {/* Bengaluru PIN & Dark-Store Serviceability Modal with Non-Serviceable Fallback */}
      {pinModalOpen && (
        <div
          className="fixed inset-0 z-[80] flex items-center justify-center bg-[#14090D]/60 p-4 backdrop-blur-sm"
          onClick={() => setPinModalOpen(false)}
        >
          <div
            className="slicko-glass-strong w-full max-w-md rounded-3xl p-6 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]">
                  <MapPin className="h-5 w-5" />
                </div>
                <div>
                  <h2 className="font-display text-lg font-extrabold">
                    Bengaluru PIN &amp; Dark-Store Map
                  </h2>
                  <p className="text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                    Check 60-Min Express dark-store routing
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setPinModalOpen(false)}
                className="flex h-10 w-10 items-center justify-center rounded-full hover:bg-black/5"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <form onSubmit={handlePinSubmit} className="mt-5 flex gap-2">
              <Input
                value={customPin}
                onChange={(e) => setCustomPin(e.target.value)}
                placeholder="Enter 6-digit PIN (e.g. 560041)"
                maxLength={6}
                className="tabular-nums font-semibold"
              />
              <Button type="submit" className="min-h-[44px] bg-[#6E1A2B] text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]">
                Check
              </Button>
            </form>

            {customPin.length === 6 && !/^560\d{3}$/.test(customPin) && (
              <div className="mt-3 flex items-start gap-2.5 rounded-2xl border border-amber-500/40 bg-amber-50/90 p-3 text-xs text-amber-900 dark:bg-amber-950/35 dark:text-amber-200">
                <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0" />
                <div>
                  <p className="font-bold">
                    PIN {customPin} is outside Bengaluru 60-Min Dark-Store Zone
                  </p>
                  <p className="mt-0.5">
                    Standard pan-India Air Express (3–5 business days) &amp; Smart Wallet Cashback remain fully available.
                  </p>
                </div>
              </div>
            )}

            <div className="mt-5 space-y-2">
              <p className="text-[11px] font-bold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
                Active Bengaluru Express Hubs
              </p>
              {BENGALURU_PINS.map((item) => (
                <button
                  key={item.pin}
                  type="button"
                  onClick={() => {
                    setDeliveryPin(item.pin);
                    setPinModalOpen(false);
                  }}
                  className={cn(
                    "flex min-h-[48px] w-full items-center justify-between rounded-xl border p-3 text-left transition",
                    deliveryPin === item.pin
                      ? "border-[#6E1A2B] bg-[#F9EBEE] dark:border-[#E2B84B] dark:bg-[#2E1720]"
                      : "border-[rgba(197,155,39,0.28)] hover:border-[#6E1A2B]"
                  )}
                >
                  <div>
                    <p className="tabular-nums text-sm font-bold">
                      Bengaluru {item.pin}
                    </p>
                    <p className="text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                      {item.area}
                    </p>
                  </div>
                  <span className="rounded-full bg-[#0F6B4E]/12 px-2.5 py-1 text-[11px] font-bold text-[#0F6B4E] dark:text-[#6EE7B7]">
                    {item.eta}
                  </span>
                </button>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* Cmd+K Global Search Modal */}
      {searchOpen && (
        <div
          className="fixed inset-0 z-[85] flex items-start justify-center bg-[#14090D]/65 px-4 pt-20 backdrop-blur-sm"
          onClick={() => setSearchOpen(false)}
        >
          <div
            className="slicko-glass-strong w-full max-w-xl overflow-hidden rounded-3xl shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <form
              onSubmit={(e) => {
                e.preventDefault();
                setSearchOpen(false);
                router.push(`/shop?q=${encodeURIComponent(searchQuery.trim())}`);
              }}
              className="flex items-center gap-3 border-b border-[rgba(197,155,39,0.28)] px-4 py-3.5"
            >
              <Search className="h-5 w-5 text-[#6E1A2B] dark:text-[#E2B84B]" />
              <input
                ref={searchInputRef}
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder={l10n.searchHint}
                className="flex-1 bg-transparent text-sm outline-none placeholder:text-[#6E5258]"
              />
              <button
                type="button"
                onClick={() => setSearchOpen(false)}
                className="rounded-lg px-2 py-1 text-xs font-bold text-[#6E5258] hover:bg-black/5"
              >
                ESC
              </button>
            </form>

            <div className="max-h-[420px] overflow-y-auto p-3">
              <div className="mb-2 flex items-center justify-between px-2">
                <span className="text-[11px] font-bold uppercase tracking-wider text-[#6E5258] dark:text-[#C8B5BC]">
                  {searchQuery ? "Matching SKUs" : "Trending on Slicko"}
                </span>
                <Sparkles className="h-3.5 w-3.5 text-[#C59B27]" />
              </div>

              {searchResults.length === 0 ? (
                <p className="px-2 py-8 text-center text-sm text-[#6E5258]">
                  No matches for &ldquo;{searchQuery}&rdquo;. Try Nike, Sony, Seiko, or Banarasi.
                </p>
              ) : (
                <div className="space-y-1">
                  {searchResults.map((product) => {
                    const variant = product.variants[0];
                    return (
                      <Link
                        key={product.slug}
                        href={`/product/${product.slug}`}
                        onClick={() => setSearchOpen(false)}
                        className="flex items-center gap-3 rounded-2xl p-2 transition hover:bg-[#F9EBEE] dark:hover:bg-[#2E1720]"
                      >
                        <img
                          src={product.imageUrl}
                          alt={product.title}
                          className="h-12 w-12 rounded-xl object-cover"
                        />
                        <div className="min-w-0 flex-1">
                          <p className="truncate text-sm font-bold">
                            {product.title}
                          </p>
                          <p className="text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                            {product.brandName} · {product.categoryName}
                          </p>
                        </div>
                        <div className="text-right">
                          <p className="tabular-nums text-sm font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
                            {formatInr(variant.sellingPrice)}
                          </p>
                          <p className="tabular-nums text-[11px] text-[#8A837C] line-through">
                            {formatInr(variant.mrp)}
                          </p>
                        </div>
                      </Link>
                    );
                  })}
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Global Slide-Over Cart Drawer */}
      <MiniCartDrawer
        open={cartDrawerOpen}
        onClose={() => setCartDrawerOpen(false)}
      />
    </>
  );
}
