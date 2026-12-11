import { Check } from "lucide-react";
import { cn } from "@/lib/utils";

const STEPS = [
  { num: 1, label: "Cart" },
  { num: 2, label: "Address" },
  { num: 3, label: "Payment" },
  { num: 4, label: "Confirmed" },
];

export function CheckoutProgress({ currentStep }: { currentStep: 1 | 2 | 3 | 4 }) {
  return (
    <div className="mb-8 rounded-2xl border border-[#E7E2DA] bg-white px-4 py-4 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card sm:px-8">
      <div className="flex items-center justify-between">
        {STEPS.map((step, idx) => {
          const done = step.num < currentStep;
          const active = step.num === currentStep;
          return (
            <div key={step.num} className="flex flex-1 items-center">
              <div className="flex items-center gap-2.5">
                <div
                  className={cn(
                    "tabular-nums flex h-8 w-8 shrink-0 items-center justify-center rounded-full text-xs font-extrabold transition",
                    done && "bg-slicko-emerald text-white",
                    active &&
                      "bg-slicko-emerald text-white ring-4 ring-slicko-emerald/20",
                    !done &&
                      !active &&
                      "bg-slicko-cream text-[#8A837C] dark:bg-[#0F1614]"
                  )}
                >
                  {done ? <Check className="h-4 w-4" /> : step.num}
                </div>
                <span
                  className={cn(
                    "hidden text-xs font-bold sm:inline",
                    active || done
                      ? "text-[#1C1917] dark:text-white"
                      : "text-[#8A837C]"
                  )}
                >
                  {step.label}
                </span>
              </div>
              {idx < STEPS.length - 1 && (
                <div
                  className={cn(
                    "mx-2 h-0.5 flex-1 rounded-full sm:mx-4",
                    done
                      ? "bg-slicko-emerald"
                      : "bg-[#E7E2DA] dark:bg-slicko-oled-border"
                  )}
                />
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
