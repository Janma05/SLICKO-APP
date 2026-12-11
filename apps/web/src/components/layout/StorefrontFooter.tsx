import Link from "next/link";
import { ShieldCheck, Truck, RefreshCw } from "lucide-react";
import { SlickoLogo } from "@/components/brand/SlickoLogo";

export function StorefrontFooter() {
  return (
    <footer className="mt-16 border-t border-[#E7E2DA] bg-white dark:border-slicko-oled-border dark:bg-slicko-oled-card">
      <div className="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
        <div className="grid gap-8 border-b border-[#E7E2DA] pb-10 dark:border-slicko-oled-border md:grid-cols-3">
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
              <Truck className="h-5 w-5" />
            </div>
            <div>
              <p className="text-sm font-bold">Bengaluru Same-Day Express</p>
              <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                Pin 560001–560103 dispatched from Jayanagar Hub
              </p>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
              <ShieldCheck className="h-5 w-5" />
            </div>
            <div>
              <p className="text-sm font-bold">100% Authentic & GST Invoiced</p>
              <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                Verified brand warranty across all 10 partner labels
              </p>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-slicko-emerald-soft text-slicko-emerald dark:bg-[#132E25] dark:text-[#6EE7B7]">
              <RefreshCw className="h-5 w-5" />
            </div>
            <div>
              <p className="text-sm font-bold">10-Day Hassle-Free Returns</p>
              <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                Instant UPI refunds straight to your bank handle
              </p>
            </div>
          </div>
        </div>

        <div className="mt-10 grid gap-8 sm:grid-cols-2 lg:grid-cols-4">
          <div>
            <Link href="/" className="inline-flex items-center bg-transparent">
              <SlickoLogo showTagline />
            </Link>
            <p className="mt-3 text-xs leading-relaxed text-[#5C5752] dark:text-[#A6B2AC]">
              Shop Smart. Live Better. India&apos;s curated storefront for sneakers,
              flagship audio, smartwatches, and everyday carry.
            </p>
          </div>

          <div>
            <h3 className="text-xs font-bold uppercase tracking-wider text-[#8A837C]">
              Shop
            </h3>
            <ul className="mt-3 space-y-2 text-sm">
              <li>
                <Link href="/shop" className="hover:text-slicko-emerald">
                  All Products
                </Link>
              </li>
              <li>
                <Link href="/categories" className="hover:text-slicko-emerald">
                  Browse Categories
                </Link>
              </li>
              <li>
                <Link href="/shop?deals=true" className="hover:text-slicko-emerald">
                  Flash Deals
                </Link>
              </li>
              <li>
                <Link href="/shop?category=footwear" className="hover:text-slicko-emerald">
                  Sneaker Vault
                </Link>
              </li>
            </ul>
          </div>

          <div>
            <h3 className="text-xs font-bold uppercase tracking-wider text-[#8A837C]">
              Account
            </h3>
            <ul className="mt-3 space-y-2 text-sm">
              <li>
                <Link href="/account" className="hover:text-slicko-emerald">
                  My Profile
                </Link>
              </li>
              <li>
                <Link href="/account/orders" className="hover:text-slicko-emerald">
                  Track Orders
                </Link>
              </li>
              <li>
                <Link href="/account/wishlist" className="hover:text-slicko-emerald">
                  Wishlist
                </Link>
              </li>
              <li>
                <Link href="/cart" className="hover:text-slicko-emerald">
                  Shopping Cart
                </Link>
              </li>
            </ul>
          </div>

          <div>
            <h3 className="text-xs font-bold uppercase tracking-wider text-[#8A837C]">
              Operations & Help
            </h3>
            <ul className="mt-3 space-y-2 text-sm">
              <li>
                <Link href="/contact" className="hover:text-slicko-emerald">
                  Bengaluru Help Center
                </Link>
              </li>
              <li>
                <Link href="/admin" className="hover:text-slicko-emerald">
                  Slicko Admin Portal
                </Link>
              </li>
              <li>
                <Link href="/login" className="hover:text-slicko-emerald">
                  Customer Sign In
                </Link>
              </li>
              <li>
                <Link href="/signup" className="hover:text-slicko-emerald">
                  Create Account
                </Link>
              </li>
            </ul>
          </div>
        </div>

        <div className="mt-10 flex flex-col items-center justify-between gap-3 border-t border-[#E7E2DA] pt-6 text-xs text-[#8A837C] dark:border-slicko-oled-border sm:flex-row">
          <p>© {new Date().getFullYear()} Slicko Retail Pvt. Ltd. · Bengaluru, Karnataka</p>
          <p className="tabular-nums">GSTIN: 29AABCS9482K1Z4 · UPI & RuPay Enabled</p>
        </div>
      </div>
    </footer>
  );
}
