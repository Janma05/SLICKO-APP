"use client";

import { useMemo } from "react";
import { AlertCircle, CheckCircle2, Sparkles, Target, X } from "lucide-react";
import { generateReviewDigest } from "@/lib/ai-engine";
import type { Product } from "@/lib/types";
import { cn } from "@/lib/utils";

interface AiReviewDigestProps {
  product: Product;
  activeSentimentTag: string | null;
  onSelectTag: (tag: string | null) => void;
}

export function AiReviewDigest({
  product,
  activeSentimentTag,
  onSelectTag,
}: AiReviewDigestProps) {
  const digest = useMemo(() => generateReviewDigest(product), [product]);

  return (
    <div className="space-y-4 rounded-2xl border border-slicko-emerald/25 bg-slicko-cream/55 p-5 dark:border-slicko-emerald/35 dark:bg-[#0F1614]">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <Sparkles className="h-4 w-4 text-slicko-emerald" />
          <h3 className="font-display text-sm font-extrabold">
            AI Review Digest ({product.reviewCount} verified buyer ratings)
          </h3>
        </div>
        <span className="text-[11px] font-semibold text-[#8A837C]">
          Tap any sentiment pill to filter reviews live
        </span>
      </div>

      {/* 3 Scannable Digest Blocks */}
      <div className="grid gap-3 md:grid-cols-3">
        <div className="rounded-xl border border-[#E7E2DA] bg-white p-3.5 dark:border-slicko-oled-border dark:bg-slicko-oled-card">
          <p className="flex items-center gap-1.5 text-xs font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
            <CheckCircle2 className="h-3.5 w-3.5" />
            What Buyers Love
          </p>
          <ul className="mt-2 space-y-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
            {digest.whatBuyersLove.map((item) => (
              <li key={item}>• {item}</li>
            ))}
          </ul>
        </div>

        <div className="rounded-xl border border-[#E7E2DA] bg-white p-3.5 dark:border-slicko-oled-border dark:bg-slicko-oled-card">
          <p className="flex items-center gap-1.5 text-xs font-extrabold text-amber-600 dark:text-amber-400">
            <AlertCircle className="h-3.5 w-3.5" />
            Watch Out For
          </p>
          <ul className="mt-2 space-y-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
            {digest.watchOutFor.map((item) => (
              <li key={item}>• {item}</li>
            ))}
          </ul>
        </div>

        <div className="rounded-xl border border-[#E7E2DA] bg-white p-3.5 dark:border-slicko-oled-border dark:bg-slicko-oled-card">
          <p className="flex items-center gap-1.5 text-xs font-extrabold text-sky-600 dark:text-sky-400">
            <Target className="h-3.5 w-3.5" />
            Best For
          </p>
          <div className="mt-2 flex flex-wrap gap-1.5">
            {digest.bestFor.map((tag) => (
              <span
                key={tag}
                className="rounded-lg bg-slicko-cream px-2 py-1 text-[11px] font-bold text-[#1C1917] dark:bg-[#192420] dark:text-[#E7E2DA]"
              >
                {tag}
              </span>
            ))}
          </div>
        </div>
      </div>

      {/* Tappable Sentiment Tag Cloud */}
      <div className="flex flex-wrap items-center gap-2 pt-1">
        {digest.sentimentTags.map((item) => {
          const active = activeSentimentTag === item.tag;
          return (
            <button
              key={item.tag}
              type="button"
              onClick={() => onSelectTag(active ? null : item.tag)}
              className={cn(
                "inline-flex items-center gap-1.5 rounded-full border px-3 py-1.5 text-xs font-bold transition",
                active
                  ? "border-slicko-emerald bg-slicko-emerald text-white"
                  : "border-[#E7E2DA] bg-white text-[#1C1917] hover:border-slicko-emerald/60 dark:border-slicko-oled-border dark:bg-slicko-oled-card dark:text-[#F3F0EB]"
              )}
            >
              <span>{item.tag}</span>
              <span
                className={cn(
                  "tabular-nums rounded-full px-1.5 py-0.5 text-[10px]",
                  active
                    ? "bg-white/20 text-white"
                    : "bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]"
                )}
              >
                {item.count}
              </span>
              {active && <X className="h-3 w-3" />}
            </button>
          );
        })}
      </div>
    </div>
  );
}
