import * as React from "react";
import { cva, type VariantProps } from "class-variance-authority";
import { cn } from "@/lib/utils";

const buttonVariants = cva(
  "inline-flex items-center justify-center gap-2 whitespace-nowrap rounded-xl text-sm font-semibold transition-all duration-150 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-slicko-emerald focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50",
  {
    variants: {
      variant: {
        default:
          "bg-slicko-emerald text-white shadow-sm hover:bg-slicko-emerald-pressed active:scale-[0.99]",
        espresso:
          "bg-slicko-espresso text-white shadow-sm hover:bg-slicko-espresso-pressed active:scale-[0.99]",
        outline:
          "border border-[#E7E2DA] bg-white text-[#1C1917] hover:bg-slicko-cream dark:border-slicko-oled-border dark:bg-slicko-oled-card dark:text-[#F3F0EB] dark:hover:bg-[#1C2824]",
        secondary:
          "bg-slicko-emerald-soft text-slicko-emerald hover:bg-[#D7ECE4] dark:bg-[#132E25] dark:text-[#6EE7B7]",
        ghost:
          "text-[#5C5752] hover:bg-black/5 hover:text-[#1C1917] dark:text-[#A6B2AC] dark:hover:bg-white/10 dark:hover:text-white",
        destructive: "bg-[#BE123C] text-white hover:bg-[#9F1239]",
      },
      size: {
        default: "h-11 px-5 py-2.5",
        sm: "h-9 rounded-lg px-3.5 text-xs",
        lg: "h-12 rounded-xl px-6 text-base",
        icon: "h-10 w-10",
      },
    },
    defaultVariants: {
      variant: "default",
      size: "default",
    },
  }
);

export interface ButtonProps
  extends React.ButtonHTMLAttributes<HTMLButtonElement>,
    VariantProps<typeof buttonVariants> {}

export const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
  ({ className, variant, size, ...props }, ref) => (
    <button
      ref={ref}
      className={cn(buttonVariants({ variant, size, className }))}
      {...props}
    />
  )
);
Button.displayName = "Button";
