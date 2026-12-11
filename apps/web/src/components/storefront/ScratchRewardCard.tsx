"use client";

import { useMemo, useRef, useState } from "react";
import { Gift, Sparkles, Trophy, Wallet } from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { formatInr } from "@/lib/utils";

interface ScratchRewardCardProps {
  orderNumber: string;
  alreadyClaimedInr?: number;
}

export function ScratchRewardCard({
  orderNumber,
  alreadyClaimedInr,
}: ScratchRewardCardProps) {
  const { claimScratchReward } = useSlicko();
  const [scratchProgress, setScratchProgress] = useState<number>(
    alreadyClaimedInr ? 100 : 0
  );
  const [revealed, setRevealed] = useState<boolean>(Boolean(alreadyClaimedInr));
  const isScratching = useRef(false);

  const rewardAmount = useMemo(() => {
    if (alreadyClaimedInr && alreadyClaimedInr > 0) return alreadyClaimedInr;
    const seed = orderNumber
      .split("")
      .reduce((acc, ch) => acc + ch.charCodeAt(0), 0);
    const pool = [75, 100, 125, 150, 200];
    return pool[seed % pool.length];
  }, [orderNumber, alreadyClaimedInr]);

  const finishReveal = () => {
    if (revealed) return;
    setScratchProgress(100);
    setRevealed(true);
    if (typeof navigator !== "undefined" && "vibrate" in navigator) {
      try {
        navigator.vibrate([15, 25, 35]);
      } catch {
        // Ignore on unsupported browsers
      }
    }
    claimScratchReward(orderNumber, rewardAmount);
  };

  const handleScratchMove = () => {
    if (!isScratching.current || revealed) return;
    if (typeof navigator !== "undefined" && "vibrate" in navigator) {
      try {
        navigator.vibrate(10);
      } catch {
        // Ignore
      }
    }
    setScratchProgress((prev) => {
      const next = Math.min(100, prev + 16);
      if (next >= 80) {
        queueMicrotask(finishReveal);
      }
      return next;
    });
  };

  return (
    <div className="overflow-hidden rounded-3xl border border-amber-400/40 bg-gradient-to-br from-[#FFF9EB] via-white to-slicko-emerald-soft/45 p-5 shadow-card dark:border-amber-500/35 dark:from-[#1B1A12] dark:via-slicko-oled-card dark:to-[#102920]">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-amber-500/15 text-amber-600 dark:text-amber-300">
            <Gift className="h-5 w-5" />
          </div>
          <div>
            <h3 className="font-display text-base font-extrabold">
              Post-Order Scratch &amp; Win Reward
            </h3>
            <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
              {revealed
                ? "Credited straight to your Slicko Cash wallet!"
                : "Rub across the gold foil card (or tap Reveal) to unlock instant cashback"}
            </p>
          </div>
        </div>
        <Badge variant={revealed ? "emerald" : "amber"}>
          {revealed ? "Credited" : "Mystery Card"}
        </Badge>
      </div>

      {/* Interactive Scratch Surface */}
      <div
        onPointerDown={() => {
          isScratching.current = true;
          handleScratchMove();
        }}
        onPointerMove={handleScratchMove}
        onPointerUp={() => {
          isScratching.current = false;
        }}
        onPointerLeave={() => {
          isScratching.current = false;
        }}
        className="relative mt-4 flex min-h-[140px] select-none flex-col items-center justify-center overflow-hidden rounded-2xl border-2 border-dashed border-slicko-emerald/40 bg-white p-6 text-center dark:bg-[#0F1614]"
      >
        {/* Revealed Prize Underneath */}
        <div className="flex flex-col items-center">
          <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
            <Trophy className="h-6 w-6" />
          </div>
          <p className="mt-2 text-xs font-extrabold uppercase tracking-wider text-slicko-emerald dark:text-[#6EE7B7]">
            You Won Instant Slicko Cash!
          </p>
          <p className="tabular-nums mt-0.5 font-display text-4xl font-extrabold text-[#1C1917] dark:text-white">
            {formatInr(rewardAmount)}
          </p>
          <p className="mt-1 flex items-center gap-1.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
            <Wallet className="h-3.5 w-3.5 text-slicko-emerald" />
            Ready to apply with 1 tap on your next order
          </p>
        </div>

        {/* Gold Foil Overlay that fades as user scratches */}
        {!revealed && (
          <div
            style={{ opacity: Math.max(0.15, 1 - scratchProgress / 100) }}
            className="absolute inset-0 flex cursor-grab flex-col items-center justify-center bg-gradient-to-br from-[#D4A017] via-[#F2C94C] to-[#B7840E] p-5 text-[#1C1917] transition-opacity active:cursor-grabbing"
          >
            <Sparkles className="h-8 w-8 animate-pulse" />
            <p className="mt-2 font-display text-lg font-extrabold">
              Scratch Here to Reveal Reward
            </p>
            <p className="tabular-nums mt-0.5 text-xs font-bold opacity-80">
              {scratchProgress > 0
                ? `${scratchProgress}% scratched — keep rubbing!`
                : "Drag your finger or mouse across the gold foil"}
            </p>
          </div>
        )}
      </div>

      {!revealed && (
        <div className="mt-3 flex justify-end">
          <Button type="button" size="sm" variant="secondary" onClick={finishReveal}>
            <Sparkles className="h-3.5 w-3.5" />
            Tap to Reveal Instantly
          </Button>
        </div>
      )}
    </div>
  );
}
