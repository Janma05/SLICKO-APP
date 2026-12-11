"use client";

import Link from "next/link";
import {
  AlertTriangle,
  ArrowRight,
  Bell,
  BellRing,
  Heart,
  MessageCircle,
  ShoppingBag,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { ProductCard } from "@/components/storefront/ProductCard";
import { Button } from "@/components/ui/button";
import { cn, formatInr } from "@/lib/utils";

export default function WishlistPage() {
  const {
    products,
    wishlistSlugs,
    priceDropAlerts,
    togglePriceDropAlert,
    moveAllWishlistToCart,
    pushToast,
  } = useSlicko();
  const savedProducts = products.filter((p) => wishlistSlugs.includes(p.slug));

  const handleShareWishlistWhatsApp = () => {
    const lines = savedProducts
      .map(
        (p, i) =>
          `${i + 1}. ${p.title} — ${formatInr(
            p.variants[0]?.sellingPrice ?? 0
          )}`
      )
      .join("\n");
    const msg = `My Slicko Wishlist 💚\n${lines}\nShop on Slicko: https://slicko.in/account/wishlist`;
    if (typeof window !== "undefined") {
      window.open(
        `https://wa.me/?text=${encodeURIComponent(msg)}`,
        "_blank",
        "noopener,noreferrer"
      );
    }
    pushToast({
      title: "Wishlist Shared to WhatsApp",
      description: `Formatted ${savedProducts.length} saved product(s).`,
      tone: "emerald",
    });
  };

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="font-display text-3xl font-extrabold tracking-tight">
            Saved Wishlist &amp; Price-Drop Alerts
          </h1>
          <p className="tabular-nums mt-1 text-sm text-[#5C5752] dark:text-[#A6B2AC]">
            {savedProducts.length} saved favorite
            {savedProducts.length === 1 ? "" : "s"} · Opt into instant price-drop &amp; low-stock nudges
          </p>
        </div>

        {savedProducts.length > 0 && (
          <div className="flex flex-wrap items-center gap-2.5">
            <Button
              variant="outline"
              size="lg"
              onClick={handleShareWishlistWhatsApp}
            >
              <MessageCircle className="h-4 w-4 text-slicko-emerald" />
              Share on WhatsApp
            </Button>
            <Button size="lg" onClick={moveAllWishlistToCart}>
              <ShoppingBag className="h-4 w-4" />
              <span>Add All {savedProducts.length} to Cart</span>
            </Button>
          </div>
        )}
      </div>

      {savedProducts.length === 0 ? (
        <div className="rounded-3xl border border-[#E7E2DA] bg-white p-14 text-center shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
          <Heart className="mx-auto h-10 w-10 text-rose-400" />
          <h2 className="mt-4 font-display text-2xl font-bold">
            Your wishlist is empty
          </h2>
          <p className="mt-1 text-sm text-[#5C5752] dark:text-[#A6B2AC]">
            Tap the heart icon on any Slicko product to save it here and track price drops.
          </p>
          <Link href="/shop" className="mt-6 inline-block">
            <Button size="lg">
              Explore Products <ArrowRight className="h-4 w-4" />
            </Button>
          </Link>
        </div>
      ) : (
        <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
          {savedProducts.map((product) => {
            const alertOn = Boolean(priceDropAlerts[product.slug]);
            const totalStock = product.variants.reduce(
              (acc, v) => acc + v.availableQty,
              0
            );
            const isLowStock = totalStock <= 5;
            return (
              <div key={product.slug} className="flex flex-col gap-2">
                <ProductCard product={product} />

                {/* Price-Drop & Low-Stock Alert Opt-In Strip */}
                <div className="flex items-center justify-between gap-2 rounded-2xl border border-[#E7E2DA] bg-white px-3 py-2.5 shadow-xs dark:border-slicko-oled-border dark:bg-slicko-oled-card">
                  <button
                    type="button"
                    onClick={() => togglePriceDropAlert(product.slug)}
                    className={cn(
                      "inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-[11px] font-bold transition",
                      alertOn
                        ? "bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]"
                        : "bg-slicko-cream text-[#5C5752] hover:text-slicko-emerald dark:bg-[#0F1614] dark:text-[#A6B2AC]"
                    )}
                  >
                    {alertOn ? (
                      <BellRing className="h-3.5 w-3.5" />
                    ) : (
                      <Bell className="h-3.5 w-3.5" />
                    )}
                    <span>{alertOn ? "Price Alert Active" : "Notify Price Drop"}</span>
                  </button>

                  {isLowStock ? (
                    <span className="tabular-nums inline-flex items-center gap-1 text-[10px] font-extrabold text-amber-600 dark:text-amber-400">
                      <AlertTriangle className="h-3 w-3" />
                      Only {totalStock} left
                    </span>
                  ) : (
                    <span className="text-[10px] font-semibold text-[#8A837C]">
                      WhatsApp / Push
                    </span>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
