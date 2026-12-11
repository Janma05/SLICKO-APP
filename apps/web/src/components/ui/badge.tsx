import * as React from "react";
import { cva, type VariantProps } from "class-variance-authority";
import { cn } from "@/lib/utils";

const badgeVariants = cva(
  "inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-semibold transition-colors",
  {
    variants: {
      variant: {
        emerald:
          "bg-status-delivered-bg text-status-delivered-fg dark:bg-[#0C2E22] dark:text-[#6EE7B7]",
        espresso:
          "bg-slicko-espresso text-white dark:bg-[#4D3429] dark:text-[#F3EAE5]",
        amber:
          "bg-status-shipped-bg text-status-shipped-fg dark:bg-[#2F210B] dark:text-[#FCD34D]",
        sky:
          "bg-status-processing-bg text-status-processing-fg dark:bg-[#0B2536] dark:text-[#7DD3FC]",
        rose:
          "bg-status-rose-bg text-status-rose-fg dark:bg-[#341118] dark:text-[#FDA4AF]",
        outline:
          "border border-[#E7E2DA] text-[#5C5752] dark:border-slicko-oled-border dark:text-[#A6B2AC]",
      },
    },
    defaultVariants: {
      variant: "emerald",
    },
  }
);

export interface BadgeProps
  extends React.HTMLAttributes<HTMLSpanElement>,
    VariantProps<typeof badgeVariants> {}

export function Badge({ className, variant, ...props }: BadgeProps) {
  return (
    <span className={cn(badgeVariants({ variant }), className)} {...props} />
  );
}
