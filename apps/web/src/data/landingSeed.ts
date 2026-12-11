import type { Product } from "@/lib/types";
import { INITIAL_PRODUCTS } from "@/lib/catalog-data";

export interface LandingProduct extends Product {
  secondaryImageUrl: string;
  express60Min: boolean;
  claimedPercent?: number;
  isUnder999?: boolean;
}

export interface BentoCategoryTile {
  slug: string;
  title: string;
  subtitle: string;
  countLabel: string;
  imageUrl: string;
  spanClass: string;
  accentTag: string;
}

export interface QuickCategoryItem {
  slug: string;
  label: string;
  iconKey:
    | "men"
    | "women"
    | "kids"
    | "electronics"
    | "home"
    | "beauty"
    | "grocery"
    | "sports";
  accentBg: string;
  accentText: string;
}

export interface FlashDealSpotlight {
  id: string;
  productSlug: string;
  title: string;
  brandName: string;
  imageUrl: string;
  mrp: number;
  dealPrice: number;
  claimedPercent: number;
  remainingUnits: number;
  variantId: number;
  sizeLabel: string;
  endsInSeconds: number;
}

export interface LookbookHotspot {
  id: string;
  productSlug: string;
  label: string;
  xPercent: number;
  yPercent: number;
  brandName: string;
  title: string;
  mrp: number;
  price: number;
  imageUrl: string;
  variantId: number;
  sizeLabel: string;
}

export interface PinDeliveryHub {
  pin: string;
  area: string;
  city: string;
  standardEta: string;
  express60Eta: string;
  expressEligible: boolean;
}

export const SLICKO_EASE: [number, number, number, number] = [0.22, 1, 0.36, 1];

export const BENGALURU_DELIVERY_HUBS: PinDeliveryHub[] = [
  {
    pin: "560041",
    area: "Jayanagar 4th Block",
    city: "Bengaluru",
    standardEta: "Arriving by 8:00 PM today",
    express60Eta: "Delivered in 45 mins · Jayanagar Dark Store",
    expressEligible: true,
  },
  {
    pin: "560001",
    area: "MG Road, Central Bengaluru",
    city: "Bengaluru",
    standardEta: "Arriving by 7:30 PM today",
    express60Eta: "Delivered in 40 mins · CBD Dark Store",
    expressEligible: true,
  },
  {
    pin: "560034",
    area: "Koramangala 4th Block",
    city: "Bengaluru",
    standardEta: "Arriving by 8:00 PM today",
    express60Eta: "Delivered in 38 mins · Koramangala Hub",
    expressEligible: true,
  },
  {
    pin: "560038",
    area: "Indiranagar 100ft Road",
    city: "Bengaluru",
    standardEta: "Arriving by 8:30 PM today",
    express60Eta: "Delivered in 42 mins · Indiranagar Hub",
    expressEligible: true,
  },
  {
    pin: "560103",
    area: "Bellandur / ORR Tech Park",
    city: "Bengaluru",
    standardEta: "Arriving tomorrow by 11:00 AM",
    express60Eta: "Delivered in 55 mins · Sarjapur Dark Store",
    expressEligible: true,
  },
];

export const QUICK_CATEGORY_RAIL: QuickCategoryItem[] = [
  {
    slug: "fashion",
    label: "Men",
    iconKey: "men",
    accentBg: "bg-[#0F6B4E]/10 dark:bg-[#19996F]/15",
    accentText: "text-[#0F6B4E] dark:text-[#34D399]",
  },
  {
    slug: "fashion",
    label: "Women",
    iconKey: "women",
    accentBg: "bg-[#E11D48]/10 dark:bg-[#FB7185]/15",
    accentText: "text-[#BE123C] dark:text-[#FDA4AF]",
  },
  {
    slug: "footwear",
    label: "Kids",
    iconKey: "kids",
    accentBg: "bg-[#D97706]/10 dark:bg-[#FBBF24]/15",
    accentText: "text-[#B45309] dark:text-[#FCD34D]",
  },
  {
    slug: "electronics",
    label: "Electronics",
    iconKey: "electronics",
    accentBg: "bg-[#2563EB]/10 dark:bg-[#60A5FA]/15",
    accentText: "text-[#1D4ED8] dark:text-[#93C5FD]",
  },
  {
    slug: "backpacks",
    label: "Home",
    iconKey: "home",
    accentBg: "bg-[#3B261D]/10 dark:bg-[#D6B8A8]/15",
    accentText: "text-[#3B261D] dark:text-[#E7D5CB]",
  },
  {
    slug: "fashion",
    label: "Beauty",
    iconKey: "beauty",
    accentBg: "bg-[#9333EA]/10 dark:bg-[#C084FC]/15",
    accentText: "text-[#7E22CE] dark:text-[#D8B4FE]",
  },
  {
    slug: "smartwatches",
    label: "Grocery",
    iconKey: "grocery",
    accentBg: "bg-[#059669]/10 dark:bg-[#34D399]/15",
    accentText: "text-[#047857] dark:text-[#6EE7B7]",
  },
  {
    slug: "running",
    label: "Sports",
    iconKey: "sports",
    accentBg: "bg-[#EA580C]/10 dark:bg-[#FB923C]/15",
    accentText: "text-[#C2410C] dark:text-[#FDBA74]",
  },
];

export const BENTO_CATEGORIES: BentoCategoryTile[] = [
  {
    slug: "fashion",
    title: "Fashion & Editorial",
    subtitle: "Tailored silhouettes, heavy cottons & everyday essentials",
    countLabel: "25k+ products",
    imageUrl:
      "https://images.unsplash.com/photo-1483985988355-763728e1935b?w=1000&q=85",
    spanClass: "md:col-span-6 lg:col-span-6 lg:row-span-2 min-h-[340px] lg:min-h-[460px]",
    accentTag: "NEW SEASON",
  },
  {
    slug: "electronics",
    title: "Electronics & Audio",
    subtitle: "Flagship ANC headphones, TWS & smart desks",
    countLabel: "12k+ products",
    imageUrl:
      "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=900&q=85",
    spanClass: "md:col-span-6 lg:col-span-6 min-h-[220px]",
    accentTag: "TOP RATED",
  },
  {
    slug: "footwear",
    title: "Sneaker Vault",
    subtitle: "Authenticated drops from Nike, Adidas & Puma",
    countLabel: "4k+ products",
    imageUrl:
      "https://images.unsplash.com/photo-1552346154-21d32810aba3?w=900&q=85",
    spanClass: "md:col-span-6 lg:col-span-3 min-h-[220px]",
    accentTag: "VERIFIED",
  },
  {
    slug: "backpacks",
    title: "Home & Living",
    subtitle: "Warm minimalist decor, lamps & studio carry",
    countLabel: "8k+ products",
    imageUrl:
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?w=900&q=85",
    spanClass: "md:col-span-6 lg:col-span-3 min-h-[220px]",
    accentTag: "CURATED",
  },
  {
    slug: "smartwatches",
    title: "Beauty & Skincare",
    subtitle: "Dermatologist-backed serums & daily glow kits",
    countLabel: "10k+ products",
    imageUrl:
      "https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=900&q=85",
    spanClass: "md:col-span-6 lg:col-span-5 min-h-[230px]",
    accentTag: "60-MIN EXPRESS",
  },
  {
    slug: "running",
    title: "Sports & Fitness",
    subtitle: "High-return runners, gym kits & recovery gear",
    countLabel: "6k+ products",
    imageUrl:
      "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=1000&q=85",
    spanClass: "md:col-span-6 lg:col-span-7 min-h-[230px]",
    accentTag: "BESTSELLERS",
  },
];

export const PARTNER_BRANDS = [
  { name: "Nike", slug: "nike" },
  { name: "Adidas", slug: "adidas" },
  { name: "Puma", slug: "puma" },
  { name: "boAt", slug: "boat" },
  { name: "Sony", slug: "sony" },
  { name: "Skybags", slug: "skybags" },
  { name: "Levi's", slug: "levis" },
  { name: "Samsung", slug: "samsung" },
];

export const TRUST_PILLS = [
  "Free Delivery above ₹999",
  "18% GST Invoice Included",
  "Easy 7-Day Size Swaps",
  "UPI, RuPay & COD Ready",
];

// Enrich catalog products with guaranteed secondary hover angle, express flags, and under-999 coverage
const EXTRA_UNDER_999_PRODUCTS: LandingProduct[] = [
  {
    id: 901,
    slug: "nike-dri-fit-essential-tee",
    title: "Nike Dri-FIT Essential Training Tee",
    subtitle: "Sweat-wicking breathable knit for Bengaluru humidity",
    description:
      "Engineered with moisture-wicking Dri-FIT jersey fabric and flatlock shoulder seams for friction-free training or relaxed everyday layering.",
    categorySlug: "fashion",
    categoryName: "Apparel & Denim",
    brandSlug: "nike",
    brandName: "Nike",
    imageUrl:
      "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=900&q=85",
    secondaryImageUrl:
      "https://images.unsplash.com/photo-1583743814966-8936f5b7be1a?w=900&q=85",
    galleryUrls: [
      "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=900&q=85",
      "https://images.unsplash.com/photo-1583743814966-8936f5b7be1a?w=900&q=85",
    ],
    badge: "50% OFF",
    tags: ["Bestsellers", "Trending", "Under ₹999"],
    specs: { Fabric: "100% Recycled Polyester Dri-FIT", Fit: "Athletic Regular" },
    ratingAvg: 4.7,
    reviewCount: 4120,
    isFeatured: true,
    express60Min: true,
    isUnder999: true,
    variants: [
      {
        id: 9011,
        sku: "NK-DFT-S-BLK",
        size: "S",
        colorName: "Obsidian Black",
        colorHex: "#1C1917",
        mrp: 1795,
        sellingPrice: 899,
        availableQty: 14,
        isDefault: false,
      },
      {
        id: 9012,
        sku: "NK-DFT-M-BLK",
        size: "M",
        colorName: "Obsidian Black",
        colorHex: "#1C1917",
        mrp: 1795,
        sellingPrice: 899,
        availableQty: 19,
        isDefault: true,
      },
      {
        id: 9013,
        sku: "NK-DFT-L-EMR",
        size: "L",
        colorName: "Forest Emerald",
        colorHex: "#0F6B4E",
        mrp: 1795,
        sellingPrice: 899,
        availableQty: 9,
        isDefault: false,
      },
      {
        id: 9014,
        sku: "NK-DFT-XL-CRM",
        size: "XL",
        colorName: "Warm Stone",
        colorHex: "#D6CCC2",
        mrp: 1795,
        sellingPrice: 899,
        availableQty: 6,
        isDefault: false,
      },
    ],
    reviews: [],
  },
  {
    id: 902,
    slug: "skybags-brat-urban-backpack",
    title: "Skybags Brat 28L Urban Laptop Backpack",
    subtitle: "Water-repellent twill with padded 16-inch sleeve",
    description:
      "Lightweight everyday commuter pack with quick-stash metro card pocket, rain cover, and ergonomic air-mesh back padding.",
    categorySlug: "backpacks",
    categoryName: "Backpacks & Travel",
    brandSlug: "skybags",
    brandName: "Skybags",
    imageUrl:
      "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=900&q=85",
    secondaryImageUrl:
      "https://images.unsplash.com/photo-1581605405669-fcdf81165afa?w=900&q=85",
    galleryUrls: [
      "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=900&q=85",
      "https://images.unsplash.com/photo-1581605405669-fcdf81165afa?w=900&q=85",
    ],
    badge: "54% OFF",
    tags: ["Bestsellers", "New Arrivals", "Under ₹999"],
    specs: { Capacity: "28 Liters", Laptop: "Fits up to 16-inch" },
    ratingAvg: 4.5,
    reviewCount: 6840,
    isFeatured: true,
    express60Min: true,
    isUnder999: true,
    variants: [
      {
        id: 9021,
        sku: "SKY-BRT-28-EMR",
        size: "28L",
        colorName: "Emerald Slate",
        colorHex: "#0F6B4E",
        mrp: 2099,
        sellingPrice: 949,
        availableQty: 11,
        isDefault: true,
      },
      {
        id: 9022,
        sku: "SKY-BRT-28-ESP",
        size: "28L",
        colorName: "Espresso Brown",
        colorHex: "#3B261D",
        mrp: 2099,
        sellingPrice: 949,
        availableQty: 4,
        isDefault: false,
      },
      {
        id: 9023,
        sku: "SKY-BRT-32-BLK",
        size: "32L",
        colorName: "Jet Charcoal",
        colorHex: "#1F2937",
        mrp: 2299,
        sellingPrice: 999,
        availableQty: 8,
        isDefault: false,
      },
    ],
    reviews: [],
  },
];

const SECONDARY_ANGLES: Record<string, string> = {
  "nike-air-force-1":
    "https://images.unsplash.com/photo-1600269452121-4f2416e55c28?w=900&q=85",
  "adidas-ultraboost-light":
    "https://images.unsplash.com/photo-1587563871167-1ee9c731aefb?w=900&q=85",
  "puma-smash-v2":
    "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=900&q=85",
  "boat-airdopes-141":
    "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=900&q=85",
  "sony-wh-1000xm5":
    "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=900&q=85",
};

export function toLandingProducts(sourceProducts: Product[]): LandingProduct[] {
  const base: LandingProduct[] = sourceProducts.map((p, idx) => {
    const lowestPrice = Math.min(...p.variants.map((v) => v.sellingPrice));
    const secondary =
      p.galleryUrls[1] ||
      SECONDARY_ANGLES[p.slug] ||
      p.imageUrl;
    const isUnder999 = lowestPrice <= 999;
    return {
      ...p,
      secondaryImageUrl: secondary,
      express60Min: idx % 2 === 0 || p.categorySlug === "footwear" || p.categorySlug === "audio",
      isUnder999,
      tags: isUnder999 && !p.tags.includes("Under ₹999")
        ? [...p.tags, "Under ₹999"]
        : p.tags,
    };
  });

  const existingSlugs = new Set(base.map((p) => p.slug));
  const extras = EXTRA_UNDER_999_PRODUCTS.filter((e) => !existingSlugs.has(e.slug));
  return [...base, ...extras];
}

export const LANDING_SEED_PRODUCTS: LandingProduct[] = toLandingProducts(INITIAL_PRODUCTS);

export const FLASH_DEAL_SPOTLIGHTS: FlashDealSpotlight[] = [
  {
    id: "fd-nike-af1",
    productSlug: "nike-air-force-1",
    title: "Nike Air Force 1 '07 Low",
    brandName: "Nike",
    imageUrl:
      "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800&q=85",
    mrp: 5999,
    dealPrice: 2499,
    claimedPercent: 78,
    remainingUnits: 3,
    variantId: INITIAL_PRODUCTS[0]?.variants[1]?.id ?? 102,
    sizeLabel: "UK 9",
    endsInSeconds: 4 * 3600 + 12 * 60 + 33,
  },
  {
    id: "fd-boat-141",
    productSlug: "boat-airdopes-141",
    title: "boAt Airdopes 141 ANC (42H)",
    brandName: "boAt",
    imageUrl:
      "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=800&q=85",
    mrp: 4490,
    dealPrice: 1299,
    claimedPercent: 86,
    remainingUnits: 2,
    variantId: INITIAL_PRODUCTS[3]?.variants[0]?.id ?? 401,
    sizeLabel: "Standard",
    endsInSeconds: 2 * 3600 + 44 * 60 + 18,
  },
  {
    id: "fd-sony-xm5",
    productSlug: "sony-wh-1000xm5",
    title: "Sony WH-1000XM5 Wireless ANC",
    brandName: "Sony",
    imageUrl:
      "https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?w=800&q=85",
    mrp: 34990,
    dealPrice: 24990,
    claimedPercent: 64,
    remainingUnits: 5,
    variantId: INITIAL_PRODUCTS[4]?.variants[0]?.id ?? 501,
    sizeLabel: "Over-Ear",
    endsInSeconds: 5 * 3600 + 18 * 60 + 50,
  },
];

export const SHOP_THE_LOOK_BUNDLE: {
  heroImageUrl: string;
  headline: string;
  subtitle: string;
  bundleSavingsInr: number;
  items: LookbookHotspot[];
} = {
  heroImageUrl:
    "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=1200&q=85",
  headline: "Complete the Vibe · Indiranagar Street Edit",
  subtitle:
    "Tap any pulsing hotspot on the lookbook to inspect fit details, toggle items in or out, and add the complete outfit in one click.",
  bundleSavingsInr: 650,
  items: [
    {
      id: "hs-sneakers",
      productSlug: "nike-air-force-1",
      label: "Sneakers",
      xPercent: 42,
      yPercent: 78,
      brandName: "Nike",
      title: "Nike Air Force 1 '07 Low",
      mrp: 5999,
      price: 2499,
      imageUrl:
        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&q=85",
      variantId: INITIAL_PRODUCTS[0]?.variants[1]?.id ?? 102,
      sizeLabel: "UK 9",
    },
    {
      id: "hs-tee",
      productSlug: "nike-dri-fit-essential-tee",
      label: "Training Tee",
      xPercent: 52,
      yPercent: 42,
      brandName: "Nike",
      title: "Nike Dri-FIT Essential Tee",
      mrp: 1795,
      price: 899,
      imageUrl:
        "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=600&q=85",
      variantId: 9012,
      sizeLabel: "M",
    },
    {
      id: "hs-backpack",
      productSlug: "skybags-brat-urban-backpack",
      label: "Daypack",
      xPercent: 68,
      yPercent: 56,
      brandName: "Skybags",
      title: "Skybags Brat 28L Backpack",
      mrp: 2099,
      price: 949,
      imageUrl:
        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600&q=85",
      variantId: 9021,
      sizeLabel: "28L",
    },
  ],
};
