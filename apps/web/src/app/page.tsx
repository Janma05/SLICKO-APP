"use client";

import React, { useMemo, useState } from "react";
import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import { MotionConfig } from "framer-motion";
import { ArrowRight, Package, Sparkles, User, Wallet } from "lucide-react";
import {
  LANDING_SEED_PRODUCTS,
  toLandingProducts,
  type LandingProduct,
} from "@/data/landingSeed";
import { slickoApi } from "@/lib/api";
import { getFirstName, getInitials } from "@/lib/account-vault";
import { formatInr } from "@/lib/utils";
import { useSlicko } from "@/providers/AppProviders";
import { SlickoLogo } from "@/components/brand/SlickoLogo";
import { GetStartedOnboarding } from "@/components/onboarding/GetStartedOnboarding";
import { AuthExperience } from "@/components/onboarding/AuthExperience";
import { StorefrontNavbar } from "@/components/layout/StorefrontNavbar";
import { RoyalEditorialHero } from "@/components/landing/RoyalEditorialHero";
import { CashbackAndStreakStrip } from "@/components/landing/CashbackAndStreakStrip";
import { BrandMarquee } from "@/components/landing/BrandMarquee";
import { CategoryBentoGrid } from "@/components/landing/CategoryBentoGrid";
import { CategoryQuickRail } from "@/components/landing/CategoryQuickRail";
import { LandingFooter } from "@/components/landing/LandingFooter";
import { PromoAppBanner } from "@/components/landing/PromoAppBanner";
import { ShopTheLookBundle } from "@/components/landing/ShopTheLookBundle";
import { ProductCard } from "@/components/storefront/ProductCard";

function getTimeOfDayGreeting(): string {
  const hour = new Date().getHours();
  if (hour >= 5 && hour < 12) return "Good morning";
  if (hour >= 12 && hour < 17) return "Good afternoon";
  if (hour >= 17 && hour < 22) return "Good evening";
  return "Welcome back";
}

export default function SlickoLandingPage() {
  const {
    user,
    authHydrated,
    hasCompletedOnboarding,
    hasRegisteredAccounts,
    completeOnboarding,
    revisitOnboarding,
    products: contextProducts,
    orders,
    smartWallet,
    deliveryPin,
    express60Min,
    setCartDrawerOpen,
  } = useSlicko();

  const [authStartMode, setAuthStartMode] = useState<"signup" | "signin">("signup");

  const fallbackProducts = useMemo(
    () => toLandingProducts(contextProducts),
    [contextProducts]
  );

  // Live Django + DRF catalog hydration via @slicko/api-client with instant seed fallback
  const { data: liveLandingProducts } = useQuery<LandingProduct[]>({
    queryKey: ["slicko-landing-catalog", deliveryPin],
    initialData: fallbackProducts,
    staleTime: 60_000,
    retry: 0,
    queryFn: async () => {
      try {
        const res = await fetch(
          `${slickoApi.baseUrl}/api/v1/catalog/products/?page_size=12`,
          {
            headers: {
              Accept: "application/json",
              "X-Slicko-PinCode": deliveryPin,
            },
          }
        );
        if (!res.ok) return fallbackProducts;
        const payload = (await res.json()) as {
          results?: Array<{
            id: number;
            slug: string;
            title: string;
            subtitle?: string;
            description?: string;
            category?: { slug: string; name: string };
            brand?: { slug: string; name: string };
            image_url?: string;
            gallery_urls?: string[];
            rating_avg?: number | string;
            review_count?: number;
            variants?: Array<{
              id: number;
              sku: string;
              size: string;
              color_name: string;
              color_hex?: string;
              mrp: number | string;
              selling_price: number | string;
              available_qty?: number;
            }>;
          }>;
        };

        if (!payload?.results?.length) return fallbackProducts;

        return payload.results.map((item, idx) => {
          const variants = (item.variants ?? []).map((v, vIdx) => ({
            id: v.id,
            sku: v.sku,
            size: v.size || "Standard",
            colorName: v.color_name || "Signature",
            colorHex: v.color_hex || "#6E1A2B",
            mrp: Number(v.mrp) || 2999,
            sellingPrice: Number(v.selling_price) || 1999,
            availableQty: v.available_qty ?? 8,
            isDefault: vIdx === 0,
          }));
          const primaryImg =
            item.image_url ||
            fallbackProducts[idx % fallbackProducts.length]?.imageUrl ||
            LANDING_SEED_PRODUCTS[0].imageUrl;
          const secondaryImg =
            item.gallery_urls?.[1] ||
            fallbackProducts[idx % fallbackProducts.length]?.secondaryImageUrl ||
            primaryImg;
          const minPrice = variants.length
            ? Math.min(...variants.map((v) => v.sellingPrice))
            : 1999;

          return {
            id: item.id,
            slug: item.slug,
            title: item.title,
            subtitle: item.subtitle ?? "",
            description: item.description ?? "",
            categorySlug: item.category?.slug ?? "fashion",
            categoryName: item.category?.name ?? "Featured",
            brandSlug: item.brand?.slug ?? "slicko",
            brandName: item.brand?.name ?? "Slicko",
            imageUrl: primaryImg,
            secondaryImageUrl: secondaryImg,
            galleryUrls: item.gallery_urls?.length
              ? item.gallery_urls
              : [primaryImg, secondaryImg],
            badge: "LIVE DROP",
            tags: [
              "Bestsellers",
              idx % 2 === 0 ? "Trending" : "New Arrivals",
              ...(minPrice <= 999 ? ["Under ₹999"] : []),
            ],
            specs: {},
            ratingAvg: Number(item.rating_avg) || 4.6,
            reviewCount: item.review_count ?? 1200,
            isFeatured: true,
            express60Min: idx % 2 === 0,
            isUnder999: minPrice <= 999,
            variants:
              variants.length > 0
                ? variants
                : LANDING_SEED_PRODUCTS[0].variants,
            reviews: [],
          } satisfies LandingProduct;
        });
      } catch {
        return fallbackProducts;
      }
    },
  });

  const activeLandingProducts =
    liveLandingProducts && liveLandingProducts.length > 0
      ? liveLandingProducts
      : fallbackProducts;

  const showcaseProducts = useMemo(() => {
    const pool = express60Min
      ? contextProducts.filter((p) => p.isExpress60Min !== false)
      : contextProducts;
    const featured = pool.filter((p) => p.isFeatured);
    const rest = pool.filter((p) => !p.isFeatured);
    return [...featured, ...rest].slice(0, 12);
  }, [contextProducts, express60Min]);

  // Stage 0: Hydrating persisted session (prevents onboarding flicker for returning users)
  if (!authHydrated) {
    return (
      <div className="flex min-h-screen flex-col items-center justify-center gap-4 bg-[#FDF8F5] dark:bg-[#14090D]">
        <SlickoLogo />
        <div className="h-6 w-6 animate-spin rounded-full border-2 border-[#6E1A2B] border-t-transparent dark:border-[#E2B84B] dark:border-t-transparent" />
      </div>
    );
  }

  // Stage 1: Creative 3-Part "Get Started" Onboarding Journey
  if (!user && !hasCompletedOnboarding) {
    return (
      <MotionConfig reducedMotion="user">
        <GetStartedOnboarding
          onGetStarted={() => {
            setAuthStartMode(hasRegisteredAccounts ? "signin" : "signup");
            completeOnboarding();
          }}
          onAlreadyHaveAccount={() => {
            setAuthStartMode("signin");
            completeOnboarding();
          }}
        />
      </MotionConfig>
    );
  }

  // Stage 2: Real Create Account / Sign In (zero demo login)
  if (!user) {
    return (
      <MotionConfig reducedMotion="user">
        <AuthExperience
          initialMode={authStartMode}
          onRevisitIntro={() => revisitOnboarding()}
        />
      </MotionConfig>
    );
  }

  // Stage 3: Personalized Authenticated Slicko Storefront
  const firstName = getFirstName(user.fullName);
  const initials = getInitials(user.fullName);
  const greeting = getTimeOfDayGreeting();

  return (
    <MotionConfig reducedMotion="user">
      <div className="flex min-h-screen flex-col bg-[#FDF8F5] text-[#3A1D24] transition-colors duration-200 dark:bg-[#14090D] dark:text-[#F8EFEA]">
        {/* 1. Unified 2-Row Sticky Frosted Glass Navbar + Category Rail */}
        <StorefrontNavbar />

        <main className="flex-1">
          {/* 1b. Personalized Registered Member Welcome Strip */}
          <section className="mx-auto max-w-7xl px-4 pt-5 sm:px-6 lg:px-8">
            <div className="slicko-glass flex flex-wrap items-center justify-between gap-4 rounded-3xl border border-[rgba(197,155,39,0.35)] px-5 py-4 shadow-sm">
              <div className="flex items-center gap-3.5">
                <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-gradient-to-br from-[#6E1A2B] to-[#C59B27] font-display text-base font-extrabold text-white shadow">
                  {initials}
                </div>
                <div>
                  <p className="font-display text-lg font-extrabold leading-tight sm:text-xl">
                    {greeting}, {firstName}
                  </p>
                  <p className="mt-0.5 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                    {user.fullName} · Bengaluru {deliveryPin} Prime Member
                  </p>
                </div>
              </div>

              <div className="flex flex-wrap items-center gap-2">
                <Link
                  href="/account/wallet"
                  className="inline-flex min-h-[40px] items-center gap-1.5 rounded-full border border-[rgba(197,155,39,0.4)] bg-[#FCF6E3]/90 px-3.5 text-xs font-extrabold text-[#3A1D24] transition hover:border-[#6E1A2B] dark:bg-[#2B2111] dark:text-[#F8E09B]"
                >
                  <Wallet className="h-3.5 w-3.5 text-[#6E1A2B] dark:text-[#E2B84B]" />
                  <span className="tabular-nums">
                    Wallet {formatInr(smartWallet.balanceInr)}
                  </span>
                </Link>
                <Link
                  href="/account/orders"
                  className="inline-flex min-h-[40px] items-center gap-1.5 rounded-full border border-[rgba(197,155,39,0.35)] bg-white/85 px-3.5 text-xs font-bold text-[#3A1D24] transition hover:border-[#6E1A2B] dark:bg-[#241219] dark:text-[#F8EFEA]"
                >
                  <Package className="h-3.5 w-3.5 text-[#0F6B4E] dark:text-[#6EE7B7]" />
                  <span>{orders.length} Orders</span>
                </Link>
                <Link
                  href="/account"
                  className="inline-flex min-h-[40px] items-center gap-1.5 rounded-full bg-[#6E1A2B] px-3.5 text-xs font-extrabold text-white transition hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
                >
                  <User className="h-3.5 w-3.5" />
                  <span>My Account</span>
                </Link>
              </div>
            </div>
          </section>

          {/* 2. Split-Screen Frosted Hero: Royal Wedding & Festive Edit vs Christmas Live Sale */}
          <RoyalEditorialHero featuredProducts={contextProducts.slice(0, 4)} />

          {/* 3. Full-Width Animated ₹500 → ₹100 Cashback Progress Banner + 7-Day Coin Streak */}
          <CashbackAndStreakStrip />

          {/* 4. Infinite Trust & Partner Brand Marquee */}
          <BrandMarquee />

          {/* 5. Interactive Category Quick-Links Rail */}
          <CategoryQuickRail />

          {/* 6. Responsive 4-Column Desktop Showcase Grid with Colour Swatch Scrubbing */}
          <section className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
            <div className="mb-6 flex flex-wrap items-end justify-between gap-3">
              <div>
                <p className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-[#6E1A2B] dark:text-[#E2B84B]">
                  <Sparkles className="h-3.5 w-3.5 text-[#C59B27]" />
                  {express60Min
                    ? `60-Min Dark-Store Ready for ${firstName} · Bengaluru ${deliveryPin}`
                    : `Curated Across 19 Categories & 570+ SKUs`}
                </p>
                <h2 className="mt-1 font-display text-2xl font-extrabold tracking-tight sm:text-3xl">
                  Picked for {firstName}
                </h2>
              </div>
              <Link
                href="/shop"
                className="inline-flex min-h-[44px] items-center gap-1.5 rounded-full border border-[rgba(197,155,39,0.4)] bg-white/85 px-4 text-xs font-extrabold text-[#6E1A2B] transition hover:bg-[#6E1A2B] hover:text-white dark:bg-[#241219] dark:text-[#E2B84B]"
              >
                <span>View Full 570-SKU Catalog</span>
                <ArrowRight className="h-3.5 w-3.5" />
              </Link>
            </div>

            <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
              {showcaseProducts.map((product) => (
                <ProductCard key={product.slug} product={product} />
              ))}
            </div>
          </section>

          {/* 7. Asymmetric Bento "Shop by Category" Grid */}
          <CategoryBentoGrid />

          {/* 8. Interactive "Complete the Vibe" Bundle Spotlight */}
          <ShopTheLookBundle
            products={activeLandingProducts}
            onBundleAdded={() => setCartDrawerOpen(true)}
          />

          {/* 9. Mid-Page Value & App Experience Banner */}
          <PromoAppBanner />
        </main>

        {/* 10. Editorial Footer & Newsletter */}
        <LandingFooter />
      </div>
    </MotionConfig>
  );
}
