import * as React from "react";
import { cn } from "@/lib/utils";

export const Input = React.forwardRef<
  HTMLInputElement,
  React.InputHTMLAttributes<HTMLInputElement>
>(({ className, ...props }, ref) => (
  <input
    ref={ref}
    className={cn(
      "flex h-11 w-full rounded-xl border border-[#E7E2DA] bg-white px-3.5 py-2 text-sm text-[#1C1917] placeholder:text-[#8A837C] focus:border-slicko-emerald focus:outline-none focus:ring-2 focus:ring-slicko-emerald/20 disabled:cursor-not-allowed disabled:opacity-50 dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#F3F0EB] dark:placeholder:text-[#6E7D76]",
      className
    )}
    {...props}
  />
));
Input.displayName = "Input";
