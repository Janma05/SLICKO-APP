"use client";

import { AlertTriangle, CheckCircle2, X, XCircle } from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { cn } from "@/lib/utils";

export function ToastViewport() {
  const { toasts, dismissToast } = useSlicko();
  if (toasts.length === 0) return null;

  return (
    <div
      aria-live="polite"
      className="pointer-events-none fixed bottom-5 right-5 z-[90] flex w-full max-w-sm flex-col gap-2.5 px-4 sm:px-0"
    >
      {toasts.map((toast) => {
        const tone = toast.tone ?? "emerald";
        return (
          <div
            key={toast.id}
            className={cn(
              "pointer-events-auto flex items-start gap-3 rounded-2xl border p-3.5 shadow-xl backdrop-blur-md transition-all",
              tone === "emerald" &&
                "border-slicko-emerald/30 bg-white/95 text-[#1C1917] dark:bg-slicko-oled-card/95 dark:text-[#F3F0EB]",
              tone === "amber" &&
                "border-amber-400/40 bg-white/95 text-[#1C1917] dark:bg-slicko-oled-card/95 dark:text-[#F3F0EB]",
              tone === "rose" &&
                "border-rose-400/40 bg-white/95 text-[#1C1917] dark:bg-slicko-oled-card/95 dark:text-[#F3F0EB]"
            )}
          >
            {tone === "emerald" && (
              <CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0 text-slicko-emerald" />
            )}
            {tone === "amber" && (
              <AlertTriangle className="mt-0.5 h-5 w-5 shrink-0 text-amber-500" />
            )}
            {tone === "rose" && (
              <XCircle className="mt-0.5 h-5 w-5 shrink-0 text-rose-500" />
            )}
            <div className="min-w-0 flex-1">
              <p className="text-sm font-semibold leading-tight">{toast.title}</p>
              {toast.description && (
                <p className="mt-0.5 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                  {toast.description}
                </p>
              )}
            </div>
            <button
              type="button"
              onClick={() => dismissToast(toast.id)}
              aria-label="Dismiss notification"
              className="rounded-lg p-1 text-[#8A837C] hover:bg-black/5 hover:text-[#1C1917] dark:hover:bg-white/10 dark:hover:text-white"
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        );
      })}
    </div>
  );
}
