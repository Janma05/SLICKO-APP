"use client";

import { useState } from "react";
import { ChevronDown, Ruler, Sparkles } from "lucide-react";
import { computeFitConfidence } from "@/lib/ai-engine";
import type { OrderRecord, Product } from "@/lib/types";
import { cn } from "@/lib/utils";

interface FitConfidenceBadgeProps {
  product: Product;
  orders: OrderRecord[];
  selectedSize: string;
  onSelectRecommendedSize?: (size: string) => void;
}

export function FitConfidenceBadge({
  product,
  orders,
  selectedSize,
  onSelectRecommendedSize,
}: FitConfidenceBadgeProps) {
  const [expanded, setExpanded] = useState(false);
  const fit = computeFitConfidence(product, orders, selectedSize);

  return (
    <div className="rounded-2xl border border-slicko-emerald/30 bg-slicko-emerald-soft/65 p-3.5 dark:border-slicko-emerald/40 dark:bg-[#10251E]">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <span className="flex h-7 w-7 items-center justify-center rounded-xl bg-slicko-emerald text-white">
            <Ruler className="h-3.5 w-3.5" />
          </span>
          <div>
            <div className="flex items-center gap-1.5">
              <span className="tabular-nums text-xs font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
                {fit.headline}
              </span>
              <Sparkles className="h-3.5 w-3.5 text-amber-500" />
            </div>
            <p className="text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
              {fit.rationale}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2">
          {fit.recommendedSize !== selectedSize && onSelectRecommendedSize && (
            <button
              type="button"
              onClick={() => onSelectRecommendedSize(fit.recommendedSize)}
              className="rounded-lg bg-slicko-emerald px-2.5 py-1 text-[11px] font-bold text-white hover:bg-[#0B553E]"
            >
              Switch to {fit.recommendedSize}
            </button>
          )}
          <button
            type="button"
            onClick={() => setExpanded((e) => !e)}
            className="inline-flex items-center gap-1 text-[11px] font-bold text-slicko-emerald hover:underline dark:text-[#6EE7B7]"
          >
            <span>Why?</span>
            <ChevronDown
              className={cn(
                "h-3.5 w-3.5 transition-transform",
                expanded && "rotate-180"
              )}
            />
          </button>
        </div>
      </div>

      {expanded && (
        <div className="mt-2.5 border-t border-slicko-emerald/20 pt-2.5 text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
          <p className="font-semibold text-[#1C1917] dark:text-white">
            {fit.brandFitNote}
          </p>
          <p className="mt-1">
            Need a quick swap later? Slicko includes 30-second doorstep Size Exchange across Bengaluru.
          </p>
        </div>
      )}
    </div>
  );
}
