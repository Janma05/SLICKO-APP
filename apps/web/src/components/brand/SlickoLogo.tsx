"use client";

import React, { useState } from "react";
import { cn } from "@/lib/utils";

interface SlickoLogoProps {
  className?: string;
  compact?: boolean;
  showTagline?: boolean;
}

/**
 * Transparent left-aligned Slicko Gradient Ribbon Wordmark.
 * Renders /images/slicko-wordmark-light.png if provided in public/images,
 * falling back seamlessly to crisp inline vector rendering with automatic
 * Dark Mode contrast adaptation against Velvet Night (#14090D).
 */
export function SlickoLogo({
  className,
  compact = false,
  showTagline = true,
}: SlickoLogoProps) {
  const [pngFailed, setPngFailed] = useState(false);

  return (
    <div
      className={cn(
        "inline-flex shrink-0 flex-col items-start bg-transparent select-none",
        className
      )}
    >
      {!pngFailed ? (
        <>
          <img
            src="/images/slicko-wordmark-light.png"
            alt="Slicko — Shop Smart. Live Better."
            onError={() => setPngFailed(true)}
            className={cn(
              "block w-auto object-contain bg-transparent dark:hidden",
              compact ? "h-8" : "h-9 sm:h-10"
            )}
          />
          <img
            src="/images/slicko-wordmark-dark.png"
            alt="Slicko — Shop Smart. Live Better."
            onError={() => setPngFailed(true)}
            className={cn(
              "hidden w-auto object-contain bg-transparent dark:block",
              compact ? "h-8" : "h-9 sm:h-10"
            )}
          />
          {showTagline && !compact && (
            <span className="mt-0.5 pl-0.5 text-[7.5px] font-bold uppercase tracking-[0.18em] text-[#6E1A2B] dark:text-[#E2B84B]">
              SHOP SMART. LIVE BETTER.
            </span>
          )}
        </>
      ) : (
        <div className="flex items-center gap-1.5 bg-transparent">
          <span className="font-display text-xl font-extrabold tracking-tight text-[#3A1D24] dark:text-[#F8EFEA]">
            Slick<span className="text-[#F97316]">o</span>
          </span>
        </div>
      )}
    </div>
  );
}
