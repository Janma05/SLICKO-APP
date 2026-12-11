"use client";

import { useMemo } from "react";
import Link from "next/link";
import { ArrowRight, Crown, Flame, Sparkles } from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";

export default function CategoriesPage() {
  const { categories } = useSlicko();

  const coreDepartments = useMemo(
    () => categories.filter((c) => c.departmentType !== "COLLECTION"),
    [categories]
  );
  const curatedCollections = useMemo(
    () => categories.filter((c) => c.departmentType === "COLLECTION"),
    [categories]
  );

  return (
    <div className="mx-auto max-w-7xl space-y-12 px-4 py-8 sm:px-6 lg:px-8">
      {/* Header */}
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
        <div>
          <Badge variant="emerald">19-CATEGORY RETAIL TAXONOMY</Badge>
          <h1 className="mt-2 font-display text-3xl font-extrabold tracking-tight sm:text-4xl">
            11 Core Departments &amp; 8 Curated Collections
          </h1>
          <p className="mt-1 text-sm text-[#5C5752] dark:text-[#A6B2AC]">
            Explore Slicko&apos;s complete Indian &amp; global catalog with category-specific smart filters and live Bengaluru stock counts.
          </p>
        </div>
        <Link href="/shop">
          <Button size="lg">
            Shop Full Catalog <ArrowRight className="h-4 w-4" />
          </Button>
        </Link>
      </div>

      {/* Story Rings for 8 Curated Specialty Collections */}
      <section className="space-y-4">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-xs font-extrabold uppercase tracking-wider text-slicko-emerald">
              Curated Comfort, Seasonal &amp; Specialty Edits
            </p>
            <h2 className="font-display text-2xl font-extrabold">
              8 Signature Collections
            </h2>
          </div>
          <span className="hidden text-xs font-semibold text-[#8A837C] sm:inline">
            Inspired by Feathers Closet &amp; Bengaluru seasonal needs
          </span>
        </div>

        {/* Horizontal Story Rings */}
        <div className="flex gap-4 overflow-x-auto pb-2">
          {curatedCollections.map((col) => (
            <Link
              key={col.slug}
              href={`/shop?category=${col.slug}`}
              className="group flex w-28 shrink-0 flex-col items-center text-center"
            >
              <div className="relative h-20 w-20 rounded-full bg-gradient-to-tr from-slicko-emerald via-amber-400 to-slicko-espresso p-[2.5px] transition-transform group-hover:scale-105">
                <div className="h-full w-full overflow-hidden rounded-full border-2 border-white dark:border-slicko-oled-canvas">
                  <img
                    src={col.imageUrl}
                    alt={col.name}
                    className="h-full w-full object-cover"
                  />
                </div>
              </div>
              <p className="mt-2 line-clamp-1 text-xs font-extrabold text-[#1C1917] group-hover:text-slicko-emerald dark:text-white">
                {col.name}
              </p>
              <p className="tabular-nums text-[10px] font-semibold text-[#8A837C]">
                {col.productCount} styles
              </p>
            </Link>
          ))}
        </div>

        {/* 4x2 Editorial Cards for Curated Collections */}
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {curatedCollections.map((col) => (
            <Link
              key={col.slug}
              href={`/shop?category=${col.slug}`}
              className="group flex flex-col justify-between rounded-2xl border border-[#E7E2DA] bg-white p-4 shadow-card transition hover:-translate-y-0.5 hover:border-slicko-emerald/50 dark:border-slicko-oled-border dark:bg-slicko-oled-card"
            >
              <div>
                <div className="flex items-center justify-between gap-2">
                  <Badge variant="emerald">{col.tag}</Badge>
                  <span className="tabular-nums text-xs font-bold text-[#8A837C]">
                    {col.productCount} items
                  </span>
                </div>
                <h3 className="mt-2.5 font-display text-lg font-extrabold group-hover:text-slicko-emerald">
                  {col.name}
                </h3>
                <p className="mt-1 line-clamp-2 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                  {col.description}
                </p>
              </div>
              {col.subcategories && col.subcategories.length > 0 && (
                <div className="mt-3 flex flex-wrap gap-1 border-t border-[#E7E2DA] pt-3 dark:border-slicko-oled-border">
                  {col.subcategories.slice(0, 3).map((sub) => (
                    <span
                      key={sub}
                      className="rounded-full bg-slicko-cream px-2 py-0.5 text-[10px] font-semibold text-[#5C5752] dark:bg-[#0F1614] dark:text-[#A6B2AC]"
                    >
                      {sub}
                    </span>
                  ))}
                </div>
              )}
            </Link>
          ))}
        </div>
      </section>

      {/* 11 Core Departments Visual Grid */}
      <section className="space-y-4">
        <div>
          <p className="text-xs font-extrabold uppercase tracking-wider text-slicko-emerald">
            Core Retail Departments
          </p>
          <h2 className="font-display text-2xl font-extrabold">
            11 Flagship Departments
          </h2>
        </div>

        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {coreDepartments.map((cat) => {
            const isLuxe = cat.slug === "luxe";
            const isGenZ = cat.slug === "genz";
            return (
              <Link
                key={cat.slug}
                href={`/shop?category=${cat.slug}`}
                className={cn(
                  "group relative flex min-h-[270px] flex-col justify-between overflow-hidden rounded-3xl border bg-slicko-espresso p-6 text-white shadow-card transition-all hover:-translate-y-1 hover:shadow-card-hover",
                  isLuxe
                    ? "border-[#C8A97E]"
                    : "border-[#E7E2DA] dark:border-slicko-oled-border"
                )}
              >
                <img
                  src={cat.imageUrl}
                  alt={cat.name}
                  className="absolute inset-0 h-full w-full object-cover opacity-55 transition-transform duration-500 group-hover:scale-105"
                />
                <div className="absolute inset-0 bg-gradient-to-t from-black/90 via-black/40 to-black/15" />

                <div className="relative flex items-center justify-between gap-2">
                  <span
                    className={cn(
                      "inline-flex items-center gap-1 rounded-full px-3 py-1 text-[11px] font-bold backdrop-blur",
                      isLuxe
                        ? "bg-[#2C1C14]/85 text-[#F5DEB3]"
                        : isGenZ
                          ? "bg-gradient-to-r from-amber-500 to-rose-500 text-white"
                          : "bg-white/20 text-white"
                    )}
                  >
                    {isLuxe && <Crown className="h-3 w-3" />}
                    {isGenZ && <Flame className="h-3 w-3" />}
                    {cat.tag}
                  </span>
                  <span className="tabular-nums rounded-full bg-slicko-emerald px-3 py-1 text-xs font-bold text-white">
                    {cat.productCount} {cat.productCount === 1 ? "item" : "items"}
                  </span>
                </div>

                <div className="relative">
                  <h3 className="font-display text-2xl font-extrabold">
                    {cat.name}
                  </h3>
                  <p className="mt-1 line-clamp-2 text-xs text-white/80">
                    {cat.description}
                  </p>
                  {cat.subcategories && cat.subcategories.length > 0 && (
                    <div className="mt-3 flex flex-wrap gap-1">
                      {cat.subcategories.slice(0, 3).map((sub) => (
                        <span
                          key={sub}
                          className="rounded-full bg-white/15 px-2 py-0.5 text-[10px] font-semibold text-white/90 backdrop-blur"
                        >
                          {sub}
                        </span>
                      ))}
                    </div>
                  )}
                  <span className="mt-3 inline-flex items-center gap-1.5 text-xs font-bold text-[#A7F3D0] transition group-hover:translate-x-1">
                    Explore {cat.name} <ArrowRight className="h-3.5 w-3.5" />
                  </span>
                </div>
              </Link>
            );
          })}
        </div>
      </section>

      {/* Editorial Banner */}
      <section className="overflow-hidden rounded-3xl border border-[#E7E2DA] bg-white p-8 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card sm:p-10">
        <div className="grid items-center gap-8 md:grid-cols-12">
          <div className="md:col-span-7">
            <div className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-slicko-emerald">
              <Sparkles className="h-4 w-4" />
              Dynamic Smart Filtering
            </div>
            <h2 className="mt-2 font-display text-3xl font-extrabold">
              Tailored Filters for Every Department
            </h2>
            <p className="mt-2 text-sm leading-relaxed text-[#5C5752] dark:text-[#A6B2AC]">
              Browse Watches by Movement &amp; Case Diameter, Footwear by UK Size &amp; Sole
              Type, Maternity by Nursing Access, or Kids by Age Group &amp; GOTS Organic
              certification—powered by Slicko&apos;s PostgreSQL JSONB attribute engine.
            </p>
            <div className="mt-5 flex flex-wrap gap-3">
              <Link href="/shop?category=watches">
                <Button size="lg">
                  Filter Watches <ArrowRight className="h-4 w-4" />
                </Button>
              </Link>
              <Link href="/shop?category=maternity">
                <Button size="lg" variant="outline">
                  Explore Maternity
                </Button>
              </Link>
              <Link href="/shop?category=luxe">
                <Button size="lg" variant="secondary">
                  Enter Slicko Luxe
                </Button>
              </Link>
            </div>
          </div>
          <div className="md:col-span-5">
            <img
              src="https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=900"
              alt="Slicko Curated Departments"
              className="h-56 w-full rounded-2xl object-cover"
            />
          </div>
        </div>
      </section>
    </div>
  );
}
