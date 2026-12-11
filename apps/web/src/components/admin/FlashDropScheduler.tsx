"use client";

import { useEffect, useState } from "react";
import {
  Check,
  Clock,
  Flame,
  Globe,
  Pause,
  Play,
  Rocket,
  Smartphone,
  Sparkles,
  Users,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { cn, formatCountdown, formatInr } from "@/lib/utils";

const DURATION_PRESETS = [2, 4, 6, 12, 24];

export function FlashDropScheduler() {
  const {
    products,
    flashDrops,
    adminCreateFlashDrop,
    adminToggleFlashDropStatus,
  } = useSlicko();

  const [title, setTitle] = useState("Bengaluru Friday Sneaker Rush — 4 Hours");
  const [tagline, setTagline] = useState(
    "Instant extra drop + 60-Min Dark Store dispatch across Koramangala & Indiranagar"
  );
  const [durationHours, setDurationHours] = useState(4);
  const [discountPercent, setDiscountPercent] = useState("30");
  const [perUserCap, setPerUserCap] = useState("2");
  const [selectedSlugs, setSelectedSlugs] = useState<string[]>(() =>
    products.slice(0, 3).map((p) => p.slug)
  );
  const [autoPublishWeb, setAutoPublishWeb] = useState(true);
  const [autoPublishMobile, setAutoPublishMobile] = useState(true);
  const [nowMs, setNowMs] = useState(() => Date.now());
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    const timer = setInterval(() => setNowMs(Date.now()), 1000);
    return () => clearInterval(timer);
  }, []);

  const toggleProductSlug = (slug: string) => {
    setSelectedSlugs((prev) =>
      prev.includes(slug) ? prev.filter((s) => s !== slug) : [...prev, slug]
    );
  };

  const handleLaunch = async (launchNow: boolean) => {
    if (!title.trim() || selectedSlugs.length === 0) return;
    setSubmitting(true);
    try {
      await adminCreateFlashDrop({
        title,
        tagline,
        discountPercent: Number(discountPercent) || 25,
        perUserCap: Number(perUserCap) || 1,
        durationHours,
        productSlugs: selectedSlugs,
        autoPublishWeb,
        autoPublishMobile,
        launchNow,
      });
      setTitle("");
      setTagline("");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="grid gap-6 lg:grid-cols-12">
      {/* Visual Campaign Builder */}
      <div className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-7">
        <div className="flex items-start justify-between gap-3 border-b border-[#E7E2DA] pb-4 dark:border-slicko-oled-border">
          <div>
            <div className="flex items-center gap-2">
              <Flame className="h-5 w-5 text-amber-500" />
              <h2 className="font-display text-lg font-extrabold">
                Flash Drop &amp; Deal Scheduler
              </h2>
            </div>
            <p className="mt-0.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
              Build timed campaigns, enforce per-user caps, and auto-publish countdown banners to Web &amp; Mobile Home feeds.
            </p>
          </div>
          <Badge variant="espresso">LIVE SYNC</Badge>
        </div>

        <div className="mt-5 space-y-4">
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Campaign Banner Title *
              </label>
              <Input
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="e.g. Weekend Sneaker Drop — 4 Hours"
              />
            </div>

            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Home Feed Subtitle / Hook
              </label>
              <Input
                value={tagline}
                onChange={(e) => setTagline(e.target.value)}
                placeholder="Limited Bengaluru vault drop with instant dispatch"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Flash Discount (%)
              </label>
              <Input
                type="number"
                min={5}
                max={80}
                value={discountPercent}
                onChange={(e) => setDiscountPercent(e.target.value)}
                className="tabular-nums"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Per-User Qty Cap
              </label>
              <Input
                type="number"
                min={1}
                max={10}
                value={perUserCap}
                onChange={(e) => setPerUserCap(e.target.value)}
                className="tabular-nums"
              />
            </div>
          </div>

          {/* Duration Pill Picker */}
          <div>
            <label className="mb-1.5 block text-xs font-bold text-[#8A837C]">
              Countdown Window
            </label>
            <div className="flex flex-wrap gap-2">
              {DURATION_PRESETS.map((hrs) => (
                <button
                  key={hrs}
                  type="button"
                  onClick={() => setDurationHours(hrs)}
                  className={cn(
                    "tabular-nums rounded-xl border px-3.5 py-2 text-xs font-bold transition",
                    durationHours === hrs
                      ? "border-slicko-emerald bg-slicko-emerald text-white"
                      : "border-[#E7E2DA] bg-slicko-cream/50 text-[#5C5752] hover:border-slicko-emerald/50 dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#A6B2AC]"
                  )}
                >
                  {hrs} Hours
                </button>
              ))}
            </div>
          </div>

          {/* Product Selector */}
          <div>
            <div className="mb-1.5 flex items-center justify-between">
              <label className="text-xs font-bold text-[#8A837C]">
                Assign Catalog Products ({selectedSlugs.length} selected)
              </label>
              <button
                type="button"
                onClick={() =>
                  setSelectedSlugs(
                    selectedSlugs.length === products.length
                      ? []
                      : products.slice(0, 6).map((p) => p.slug)
                  )
                }
                className="text-xs font-bold text-slicko-emerald hover:underline"
              >
                {selectedSlugs.length > 0 ? "Clear selection" : "Select top 6"}
              </button>
            </div>
            <div className="grid max-h-56 gap-2 overflow-y-auto pr-1 sm:grid-cols-2">
              {products.slice(0, 8).map((product) => {
                const picked = selectedSlugs.includes(product.slug);
                const price = product.variants[0]?.sellingPrice ?? 0;
                return (
                  <button
                    key={product.slug}
                    type="button"
                    onClick={() => toggleProductSlug(product.slug)}
                    className={cn(
                      "flex items-center gap-2.5 rounded-2xl border p-2.5 text-left transition",
                      picked
                        ? "border-slicko-emerald bg-slicko-emerald-soft/70 dark:bg-[#132E25]"
                        : "border-[#E7E2DA] bg-slicko-cream/40 hover:border-slicko-emerald/40 dark:border-slicko-oled-border dark:bg-[#0F1614]"
                    )}
                  >
                    <img
                      src={product.imageUrl}
                      alt={product.title}
                      className="h-10 w-10 shrink-0 rounded-xl object-cover"
                    />
                    <div className="min-w-0 flex-1">
                      <p className="truncate text-xs font-bold">{product.title}</p>
                      <p className="tabular-nums text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
                        {formatInr(price)} · {product.brandName}
                      </p>
                    </div>
                    <div
                      className={cn(
                        "flex h-5 w-5 shrink-0 items-center justify-center rounded-full border",
                        picked
                          ? "border-slicko-emerald bg-slicko-emerald text-white"
                          : "border-[#D6CFC7] dark:border-slicko-oled-border"
                      )}
                    >
                      {picked && <Check className="h-3 w-3" />}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Auto-Publish Feed Toggles */}
          <div className="grid gap-2.5 sm:grid-cols-2">
            <button
              type="button"
              onClick={() => setAutoPublishWeb((v) => !v)}
              className={cn(
                "flex items-center justify-between rounded-2xl border px-3.5 py-3 text-left text-xs transition",
                autoPublishWeb
                  ? "border-slicko-emerald bg-slicko-emerald-soft/60 dark:bg-[#132E25]"
                  : "border-[#E7E2DA] dark:border-slicko-oled-border"
              )}
            >
              <span className="flex items-center gap-2 font-bold">
                <Globe className="h-4 w-4 text-slicko-emerald" />
                Auto-Publish Web Home Banner
              </span>
              <Badge variant={autoPublishWeb ? "emerald" : "outline"}>
                {autoPublishWeb ? "ON" : "OFF"}
              </Badge>
            </button>

            <button
              type="button"
              onClick={() => setAutoPublishMobile((v) => !v)}
              className={cn(
                "flex items-center justify-between rounded-2xl border px-3.5 py-3 text-left text-xs transition",
                autoPublishMobile
                  ? "border-slicko-emerald bg-slicko-emerald-soft/60 dark:bg-[#132E25]"
                  : "border-[#E7E2DA] dark:border-slicko-oled-border"
              )}
            >
              <span className="flex items-center gap-2 font-bold">
                <Smartphone className="h-4 w-4 text-slicko-emerald" />
                Push to Mobile Drop Rings
              </span>
              <Badge variant={autoPublishMobile ? "emerald" : "outline"}>
                {autoPublishMobile ? "ON" : "OFF"}
              </Badge>
            </button>
          </div>

          <div className="flex flex-wrap justify-end gap-2.5 pt-1">
            <Button
              type="button"
              variant="outline"
              disabled={submitting || !title.trim() || selectedSlugs.length === 0}
              onClick={() => void handleLaunch(false)}
            >
              <Clock className="h-4 w-4" />
              <span>Schedule for Later</span>
            </Button>
            <Button
              type="button"
              disabled={submitting || !title.trim() || selectedSlugs.length === 0}
              onClick={() => void handleLaunch(true)}
            >
              <Rocket className="h-4 w-4" />
              <span>Launch Flash Drop Now</span>
            </Button>
          </div>
        </div>
      </div>

      {/* Live & Scheduled Campaigns Feed */}
      <div className="rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-5">
        <div className="flex items-center justify-between border-b border-[#E7E2DA] pb-4 dark:border-slicko-oled-border">
          <div className="flex items-center gap-2">
            <Sparkles className="h-5 w-5 text-slicko-emerald" />
            <h3 className="font-display text-base font-extrabold">
              Active &amp; Scheduled Drops
            </h3>
          </div>
          <Badge variant="emerald" className="tabular-nums">
            {flashDrops.filter((d) => d.status === "LIVE").length} Live
          </Badge>
        </div>

        <div className="mt-4 space-y-3.5">
          {flashDrops.map((drop) => {
            const remainingSecs = Math.max(
              0,
              Math.floor((drop.endsAtEpochMs - nowMs) / 1000)
            );
            const cd = formatCountdown(remainingSecs);
            const isLive = drop.status === "LIVE";

            return (
              <div
                key={drop.id}
                className="rounded-2xl border border-[#E7E2DA] bg-slicko-cream/50 p-4 dark:border-slicko-oled-border dark:bg-[#0F1614]"
              >
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <div className="flex flex-wrap items-center gap-1.5">
                      <Badge
                        variant={
                          isLive
                            ? "emerald"
                            : drop.status === "SCHEDULED"
                              ? "sky"
                              : "amber"
                        }
                      >
                        {drop.status}
                      </Badge>
                      <Badge variant="espresso" className="tabular-nums">
                        {drop.discountPercent}% OFF
                      </Badge>
                    </div>
                    <h4 className="mt-2 font-display text-sm font-extrabold">
                      {drop.title}
                    </h4>
                    <p className="mt-0.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                      {drop.tagline}
                    </p>
                  </div>
                </div>

                {/* Countdown + Telemetry */}
                <div className="mt-3 flex flex-wrap items-center justify-between gap-2 rounded-xl bg-white px-3 py-2 text-xs dark:bg-slicko-oled-card">
                  <div className="flex items-center gap-1.5 font-mono font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
                    <Clock className="h-3.5 w-3.5" />
                    <span className="tabular-nums">
                      {cd.hours} : {cd.minutes} : {cd.seconds}
                    </span>
                  </div>
                  <div className="flex items-center gap-3 text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
                    <span className="tabular-nums">
                      {drop.productSlugs.length} SKUs
                    </span>
                    <span className="inline-flex items-center gap-1 tabular-nums">
                      <Users className="h-3 w-3" />
                      Cap {drop.perUserCap}/user
                    </span>
                    <span className="tabular-nums font-bold text-[#1C1917] dark:text-white">
                      {drop.claimsCount} claims
                    </span>
                  </div>
                </div>

                {/* Channels + Live Pause/Resume */}
                <div className="mt-3 flex items-center justify-between gap-2">
                  <div className="flex items-center gap-1.5 text-[11px] font-semibold text-[#5C5752] dark:text-[#A6B2AC]">
                    {drop.autoPublishWeb && (
                      <span className="inline-flex items-center gap-1 rounded-full bg-slicko-emerald-soft px-2 py-0.5 text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
                        <Globe className="h-3 w-3" /> Web
                      </span>
                    )}
                    {drop.autoPublishMobile && (
                      <span className="inline-flex items-center gap-1 rounded-full bg-slicko-emerald-soft px-2 py-0.5 text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
                        <Smartphone className="h-3 w-3" /> Mobile
                      </span>
                    )}
                  </div>
                  <Button
                    type="button"
                    size="sm"
                    variant={isLive ? "outline" : "default"}
                    onClick={() => adminToggleFlashDropStatus(drop.id)}
                  >
                    {isLive ? (
                      <>
                        <Pause className="h-3.5 w-3.5" />
                        <span>Pause</span>
                      </>
                    ) : (
                      <>
                        <Play className="h-3.5 w-3.5" />
                        <span>Go Live</span>
                      </>
                    )}
                  </Button>
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
