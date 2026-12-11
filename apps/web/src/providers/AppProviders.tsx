"use client";

import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from "react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { ThemeProvider } from "next-themes";
import {
  BENGALURU_DARK_STORES,
  buildAddressesFor,
  INITIAL_ADMIN_METRICS,
  INITIAL_BANK_OFFERS,
  INITIAL_BRANDS,
  INITIAL_CATEGORIES,
  INITIAL_COUPONS,
  INITIAL_FLASH_DROPS,
  INITIAL_ORDERS,
  INITIAL_PRODUCTS,
} from "@/lib/catalog-data";
import { setStoredToken, slickoApi } from "@/lib/api";
import {
  authenticateWebAccount,
  getActiveWebSessionAccount,
  getDefaultUpiHandle,
  getFirstName,
  hasCompletedWebOnboarding,
  hasRegisteredWebAccounts,
  registerWebAccount,
  setActiveWebSessionEmail,
  setWebOnboardingCompleted,
  type RegisteredWebAccount,
  type WebAuthResult,
} from "@/lib/account-vault";
import type {
  AdminBankOffer,
  AdminCoupon,
  AdminDashboardMetrics,
  B2bGstDetails,
  Brand,
  CartItem,
  CartSummary,
  Category,
  DarkStoreHub,
  DeliverySpeed,
  FlashDropCampaign,
  OrderRecord,
  OrderStatus,
  PaymentMethod,
  Product,
  ProductVariant,
  RefundDestination,
  SavedAddress,
  SelfServeReturnPayload,
  SubscriptionItem,
  ToastMessage,
  UserProfile,
  VipTier,
} from "@/lib/types";

export interface AddProductInput {
  title: string;
  subtitle: string;
  categorySlug: string;
  brandSlug: string;
  sku: string;
  ean13?: string;
  baseMrp?: number;
  baseSellingPrice?: number;
  mrp: number;
  sellingPrice: number;
  teamBuyPriceInr?: number;
  emiStartingMonthlyInr?: number | null;
  slickoCoinsReward?: number;
  featureAddons?: Array<{ feature: string; valueAddInr: number }>;
  initialStock: number;
  size: string;
  colorName: string;
  imageUrl: string;
}

export interface SaveProductInput {
  id?: number;
  title: string;
  subtitle: string;
  description: string;
  categorySlug: string;
  brandSlug: string;
  imageUrl: string;
  darkStoreHubs: string[];
  variants: Array<Omit<ProductVariant, "id"> & { id?: number }>;
}

export interface BulkCsvProductRow {
  title: string;
  categorySlug: string;
  brandSlug: string;
  sku: string;
  size: string;
  colorName: string;
  mrp: number;
  sellingPrice: number;
  stock: number;
}

export interface CreateFlashDropInput {
  title: string;
  tagline: string;
  discountPercent: number;
  perUserCap: number;
  durationHours: number;
  productSlugs: string[];
  autoPublishWeb: boolean;
  autoPublishMobile: boolean;
  launchNow: boolean;
}

export interface CreateCouponInput {
  code: string;
  discountType: "FLAT" | "PERCENT";
  value: number;
  maxDiscountCap?: number;
  minOrderInr: number;
  firstOrderOnly: boolean;
  redemptionLimit: number;
  description: string;
}

interface PlaceOrderInput {
  address: SavedAddress;
  paymentMethod: PaymentMethod;
  upiVpa?: string;
  emiTenure?: number;
  b2bGst?: B2bGstDetails;
  upiPrepaidBonus?: number;
  bankOfferDiscount?: number;
}

interface SlickoContextValue {
  products: Product[];
  categories: Category[];
  brands: Brand[];
  darkStores: DarkStoreHub[];
  orders: OrderRecord[];
  adminMetrics: AdminDashboardMetrics;
  coupons: AdminCoupon[];
  bankOffers: AdminBankOffer[];
  flashDrops: FlashDropCampaign[];
  user: UserProfile | null;
  vipTier: VipTier;
  useSlickoCash: boolean;
  setUseSlickoCash: (enabled: boolean) => void;
  subscriptions: SubscriptionItem[];
  priceDropAlerts: Record<string, boolean>;
  togglePriceDropAlert: (slug: string) => void;
  createSubscription: (
    product: Product,
    variantId: number,
    intervalDays: 15 | 30 | 60
  ) => void;
  skipSubscriptionCycle: (id: string) => void;
  swapSubscriptionVariant: (id: string) => void;
  togglePauseSubscription: (id: string) => void;
  submitSelfServeReturnOrExchange: (
    orderNumber: string,
    payload: SelfServeReturnPayload
  ) => void;
  rescheduleOrderDelivery: (orderNumber: string, slotLabel: string) => void;
  claimScratchReward: (orderNumber: string, amountInr: number) => void;
  claimReferralBonus: () => void;
  deliveryPin: string;
  setDeliveryPin: (pin: string) => void;
  cartSummary: CartSummary;
  wishlistSlugs: string[];
  notifications: Array<{ id: string; title: string; subtitle: string; time: string; unread: boolean }>;
  markNotificationsRead: () => void;
  addToCart: (product: Product, variantId: number, quantity?: number) => void;
  updateCartQty: (variantId: number, quantity: number) => void;
  removeFromCart: (variantId: number) => void;
  applyCoupon: (code: string) => { ok: boolean; message: string };
  setDeliverySpeed: (speed: DeliverySpeed) => void;
  toggleWishlist: (product: Product) => void;
  moveAllWishlistToCart: () => void;
  placeOrder: (input: PlaceOrderInput) => Promise<OrderRecord>;
  authHydrated: boolean;
  hasCompletedOnboarding: boolean;
  hasRegisteredAccounts: boolean;
  completeOnboarding: () => void;
  revisitOnboarding: () => void;
  loginUser: (email: string, password: string) => Promise<WebAuthResult>;
  signupUser: (
    fullName: string,
    email: string,
    phone: string,
    password: string,
    confirmPassword: string
  ) => Promise<WebAuthResult>;
  logoutUser: () => void;
  addProductReview: (
    slug: string,
    review: { rating: number; title: string; comment: string }
  ) => void;
  adminCreateProduct: (input: AddProductInput) => Promise<Product>;
  adminSaveProduct: (input: SaveProductInput) => Promise<Product>;
  adminRestockVariant: (productId: number, variantId: number, deltaQty: number) => Promise<void>;
  adminBulkImportProducts: (rows: BulkCsvProductRow[]) => { created: number; restocked: number };
  adminUpdateOrderStatus: (orderNumber: string, status: OrderStatus) => Promise<void>;
  adminApproveReturnRefund: (
    orderNumber: string,
    destination: RefundDestination
  ) => Promise<void>;
  adminCreateCoupon: (input: CreateCouponInput) => { ok: boolean; message: string };
  adminToggleCoupon: (code: string) => void;
  adminToggleBankOffer: (id: string) => void;
  adminCreateFlashDrop: (input: CreateFlashDropInput) => Promise<FlashDropCampaign>;
  adminToggleFlashDropStatus: (id: string) => void;
  pushToast: (toast: Omit<ToastMessage, "id">) => void;
  toasts: ToastMessage[];
  dismissToast: (id: string) => void;
  // Enhanced Responsive Web Storefront State (Non-Destructive Extensions)
  language: "en" | "kn" | "hi";
  setLanguage: (lang: "en" | "kn" | "hi") => void;
  giftMode: boolean;
  setGiftMode: (enabled: boolean) => void;
  liteMode: boolean;
  setLiteMode: (enabled: boolean) => void;
  express60Min: boolean;
  setExpress60Min: (enabled: boolean) => void;
  cartDrawerOpen: boolean;
  setCartDrawerOpen: (open: boolean) => void;
  compareSlugs: string[];
  toggleCompare: (slug: string) => void;
  clearCompare: () => void;
  savedForLater: CartItem[];
  saveForLater: (variantId: number) => void;
  moveSavedToCart: (variantId: number) => void;
  giftWrapEnabled: boolean;
  setGiftWrapEnabled: (enabled: boolean) => void;
  buyNowItem: CartItem | null;
  startBuyNow: (product: Product, variantId: number, quantity?: number) => void;
  clearBuyNow: () => void;
  smartWallet: {
    balanceInr: number;
    coins: number;
    coinStreakDays: number;
    checkedInToday: boolean;
    payLaterLimitInr: number;
    payLaterUsedInr: number;
    payLaterEnabled: boolean;
    upiVpa: string;
    upiVerified: boolean;
    securityPinSet: boolean;
    collectedOfferIds: string[];
    scratchCardClaimed: boolean;
    scratchCardAmountInr: number;
    ledger: Array<{
      id: string;
      title: string;
      subtitle: string;
      amountInr: number;
      type: "CREDIT" | "DEBIT";
      date: string;
    }>;
  };
  addWalletMoney: (amountInr: number) => void;
  checkInCoinStreak: () => void;
  togglePayLater: () => void;
  verifyWalletUpi: (vpa: string) => boolean;
  setWalletSecurityPin: (pin: string) => boolean;
  toggleCollectOffer: (offerId: string, label: string) => void;
  claimWalletScratchCard: (amountInr: number) => void;
  supportTickets: Array<{
    id: string;
    subject: string;
    orderNumber?: string;
    category: string;
    status: "OPEN" | "IN_PROGRESS" | "RESOLVED";
    createdAt: string;
    message: string;
  }>;
  createSupportTicket: (input: {
    subject: string;
    orderNumber?: string;
    category: string;
    message: string;
  }) => string;
  sharedLookVotes: Record<
    string,
    { love: number; skip: number; userVote?: "love" | "skip" }
  >;
  voteSharedLook: (slug: string, vote: "love" | "skip") => void;
}

const SlickoContext = createContext<SlickoContextValue | null>(null);

const STATUS_TIMELINE_TITLES: Record<OrderStatus, string> = {
  PENDING_PAYMENT: "Awaiting Payment Confirmation",
  PROCESSING: "Order Confirmed & Packing at Hub",
  SHIPPED: "Dispatched via Courier Partner",
  OUT_FOR_DELIVERY: "Out for Delivery in Bengaluru",
  DELIVERED: "Delivered Safely",
  RETURN_REQUESTED: "Return Requested by Customer",
  REFUNDED: "Return Approved & Refund Issued",
  CANCELLED: "Order Cancelled",
};

export function useSlicko() {
  const ctx = useContext(SlickoContext);
  if (!ctx) {
    throw new Error("useSlicko must be used inside AppProviders");
  }
  return ctx;
}

function SlickoStateProvider({ children }: { children: React.ReactNode }) {
  const [products, setProducts] = useState<Product[]>(INITIAL_PRODUCTS);
  const [orders, setOrders] = useState<OrderRecord[]>(INITIAL_ORDERS);
  const [adminMetrics, setAdminMetrics] =
    useState<AdminDashboardMetrics>(INITIAL_ADMIN_METRICS);
  const [coupons, setCoupons] = useState<AdminCoupon[]>(INITIAL_COUPONS);
  const [bankOffers, setBankOffers] = useState<AdminBankOffer[]>(INITIAL_BANK_OFFERS);
  const [flashDrops, setFlashDrops] = useState<FlashDropCampaign[]>(INITIAL_FLASH_DROPS);
  const [user, setUser] = useState<UserProfile | null>(null);
  const [authHydrated, setAuthHydrated] = useState<boolean>(false);
  const [hasCompletedOnboarding, setHasCompletedOnboarding] = useState<boolean>(false);
  const [hasRegisteredAccounts, setHasRegisteredAccounts] = useState<boolean>(false);
  const [useSlickoCash, setUseSlickoCash] = useState<boolean>(false);
  const [priceDropAlerts, setPriceDropAlerts] = useState<Record<string, boolean>>({
    "nike-air-force-1": true,
    "sony-wh-1000xm5": true,
  });
  const [subscriptions, setSubscriptions] = useState<SubscriptionItem[]>([
    {
      id: "sub-initial-1",
      productSlug: INITIAL_PRODUCTS[3]?.slug || "skybags-backpack",
      productTitle: INITIAL_PRODUCTS[3]?.title || "Daily Essential Pack",
      brandName: INITIAL_PRODUCTS[3]?.brandName || "Skybags",
      imageUrl: INITIAL_PRODUCTS[3]?.imageUrl || INITIAL_PRODUCTS[0].imageUrl,
      variantId: INITIAL_PRODUCTS[3]?.variants[0]?.id || 401,
      variantLabel: INITIAL_PRODUCTS[3]?.variants[0]?.size || "Standard",
      unitPrice: INITIAL_PRODUCTS[3]?.variants[0]?.sellingPrice || 999,
      discountedPrice: Math.round(
        (INITIAL_PRODUCTS[3]?.variants[0]?.sellingPrice || 999) * 0.9
      ),
      intervalDays: 30,
      status: "ACTIVE",
      nextDeliveryDate: "15 Jan · Bengaluru 560041",
      skippedCycles: 0,
    },
  ]);
  const [deliveryPin, setDeliveryPinState] = useState<string>("560041");
  const [couponCode, setCouponCode] = useState<string>("SLICKO10");
  const [deliverySpeed, setDeliverySpeedState] = useState<DeliverySpeed>("STANDARD");
  const [wishlistSlugs, setWishlistSlugs] = useState<string[]>([
    "nike-air-force-1",
    "sony-wh-1000xm5",
    "puma-smash-v2",
  ]);
  const [cartItems, setCartItems] = useState<CartItem[]>([
    {
      variantId: INITIAL_PRODUCTS[0].variants[1].id,
      productSlug: INITIAL_PRODUCTS[0].slug,
      productTitle: INITIAL_PRODUCTS[0].title,
      brandName: INITIAL_PRODUCTS[0].brandName,
      sku: INITIAL_PRODUCTS[0].variants[1].sku,
      size: INITIAL_PRODUCTS[0].variants[1].size,
      colorName: INITIAL_PRODUCTS[0].variants[1].colorName,
      colorHex: INITIAL_PRODUCTS[0].variants[1].colorHex,
      imageUrl: INITIAL_PRODUCTS[0].imageUrl,
      quantity: 1,
      mrp: INITIAL_PRODUCTS[0].variants[1].mrp,
      unitPrice: INITIAL_PRODUCTS[0].variants[1].sellingPrice,
      availableQty: INITIAL_PRODUCTS[0].variants[1].availableQty,
    },
    {
      variantId: INITIAL_PRODUCTS[4].variants[1].id,
      productSlug: INITIAL_PRODUCTS[4].slug,
      productTitle: INITIAL_PRODUCTS[4].title,
      brandName: INITIAL_PRODUCTS[4].brandName,
      sku: INITIAL_PRODUCTS[4].variants[1].sku,
      size: INITIAL_PRODUCTS[4].variants[1].size,
      colorName: INITIAL_PRODUCTS[4].variants[1].colorName,
      colorHex: INITIAL_PRODUCTS[4].variants[1].colorHex,
      imageUrl: INITIAL_PRODUCTS[4].imageUrl,
      quantity: 1,
      mrp: INITIAL_PRODUCTS[4].variants[1].mrp,
      unitPrice: INITIAL_PRODUCTS[4].variants[1].sellingPrice,
      availableQty: INITIAL_PRODUCTS[4].variants[1].availableQty,
    },
  ]);

  const [notifications, setNotifications] = useState([
    {
      id: "n1",
      title: "Order #SLK12344 is Out for Delivery",
      subtitle: "BlueDart Express rider is 1.4 km from Jayanagar 560041.",
      time: "12m ago",
      unread: true,
    },
    {
      id: "n2",
      title: "Flash Drop Live: Nike Air Force 1 at ₹2,499",
      subtitle: "Use SLICKO10 at checkout for an extra ₹250 off.",
      time: "1h ago",
      unread: true,
    },
    {
      id: "n3",
      title: "₹450 Slicko Cash Ready",
      subtitle: "Valid on electronics, footwear & smartwatch orders.",
      time: "Yesterday",
      unread: false,
    },
  ]);

  const [toasts, setToasts] = useState<ToastMessage[]>([]);

  // Enhanced Responsive Web Storefront State (Non-Destructive)
  const [language, setLanguageState] = useState<"en" | "kn" | "hi">("en");
  const [giftMode, setGiftModeState] = useState<boolean>(false);
  const [liteMode, setLiteModeState] = useState<boolean>(false);
  const [express60Min, setExpress60MinState] = useState<boolean>(false);
  const [cartDrawerOpen, setCartDrawerOpen] = useState<boolean>(false);
  const [compareSlugs, setCompareSlugs] = useState<string[]>([
    INITIAL_PRODUCTS[0]?.slug ?? "nike-air-force-1",
    INITIAL_PRODUCTS[1]?.slug ?? "sony-wh-1000xm5",
  ]);
  const [savedForLater, setSavedForLater] = useState<CartItem[]>([]);
  const [giftWrapEnabled, setGiftWrapEnabled] = useState<boolean>(false);
  const [buyNowItem, setBuyNowItem] = useState<CartItem | null>(null);
  const [smartWallet, setSmartWallet] = useState({
    balanceInr: 650,
    coins: 420,
    coinStreakDays: 4,
    checkedInToday: false,
    payLaterLimitInr: 5000,
    payLaterUsedInr: 850,
    payLaterEnabled: true,
    upiVpa: "member@okhdfcbank",
    upiVerified: true,
    securityPinSet: true,
    collectedOfferIds: ["OFF-WEDDING-100", "OFF-HDFC-10"],
    scratchCardClaimed: false,
    scratchCardAmountInr: 125,
    ledger: [
      {
        id: "wl-1",
        title: "₹500 → ₹100 Cashback Credited",
        subtitle: "Eligible Festive & Apparel Order #SLK12344",
        amountInr: 100,
        type: "CREDIT" as const,
        date: "Today, 11:20 AM",
      },
      {
        id: "wl-2",
        title: "UPI Instant Top-Up",
        subtitle: "Verified UPI Handle · Ref NPCI98211",
        amountInr: 500,
        type: "CREDIT" as const,
        date: "Yesterday, 6:45 PM",
      },
      {
        id: "wl-3",
        title: "Scratch Card Bonus Reward",
        subtitle: "Slicko Royal Wedding Edit Reward",
        amountInr: 50,
        type: "CREDIT" as const,
        date: "2 days ago",
      },
    ],
  });
  const [supportTickets, setSupportTickets] = useState<
    Array<{
      id: string;
      subject: string;
      orderNumber?: string;
      category: string;
      status: "OPEN" | "IN_PROGRESS" | "RESOLVED";
      createdAt: string;
      message: string;
    }>
  >([
    {
      id: "#TKT-48219",
      subject: "Verify 0.8m unstitched blouse piece length on Banarasi Saree",
      orderNumber: "#SLK12345",
      category: "Product & Quality",
      status: "RESOLVED",
      createdAt: "Yesterday, 4:10 PM",
      message:
        "Confirmed with Silk Weavers Guild Bengaluru: includes 5.5m saree + 0.8m matching zari unstitched blouse piece.",
    },
    {
      id: "#TKT-48304",
      subject: "Express 60-Min evening slot request for Jayanagar 560041",
      orderNumber: "#SLK12344",
      category: "Delivery & Tracking",
      status: "IN_PROGRESS",
      createdAt: "Today, 10:15 AM",
      message:
        "Rider assigned from Hub BLR-JYN with Open-Box 4-digit OTP protection enabled.",
    },
  ]);
  const [sharedLookVotes, setSharedLookVotes] = useState<
    Record<string, { love: number; skip: number; userVote?: "love" | "skip" }>
  >({});

  const dismissToast = useCallback((id: string) => {
    setToasts((prev) => prev.filter((t) => t.id !== id));
  }, []);

  const pushToast = useCallback(
    (toast: Omit<ToastMessage, "id">) => {
      const id = `toast-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`;
      setToasts((prev) => [...prev.slice(-3), { ...toast, id }]);
      setTimeout(() => {
        setToasts((prev) => prev.filter((t) => t.id !== id));
      }, 3600);
    },
    []
  );

  useEffect(() => {
    if (typeof document === "undefined") return;
    document.documentElement.dataset.liteMode = liteMode ? "true" : "false";
  }, [liteMode]);

  const setLanguage = useCallback(
    (lang: "en" | "kn" | "hi") => {
      setLanguageState(lang);
      const label =
        lang === "kn" ? "ಕನ್ನಡ (Kannada)" : lang === "hi" ? "हिन्दी (Hindi)" : "English (EN)";
      pushToast({
        title: `Language switched to ${label}`,
        description: "Storefront navigation & headings updated.",
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const setGiftMode = useCallback(
    (enabled: boolean) => {
      setGiftModeState(enabled);
      pushToast({
        title: enabled ? "Gift Mode Activated" : "Gift Mode Turned Off",
        description: enabled
          ? "Prices hidden on gift receipts & +₹49 Royal Gift Wrap ready in cart."
          : "Standard invoice pricing restored.",
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const setLiteMode = useCallback(
    (enabled: boolean) => {
      setLiteModeState(enabled);
      pushToast({
        title: enabled ? "Data-Saver Lite Mode On" : "Frosted Glass Mode Restored",
        description: enabled
          ? "Solid Royal Ivory / Velvet Night surfaces active for low-bandwidth browsing."
          : "Full translucent frosted glassmorphism enabled.",
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const setExpress60Min = useCallback(
    (enabled: boolean) => {
      setExpress60MinState(enabled);
      pushToast({
        title: enabled
          ? "Express 60-Min Mode Active (~20 MINS)"
          : "Full Bengaluru Catalog Restored",
        description: enabled
          ? "Prioritizing dark-store SKUs ready for rapid Bengaluru dispatch."
          : "Showing all 19 categories and 570+ SKUs.",
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const toggleCompare = useCallback(
    (slug: string) => {
      setCompareSlugs((prev) => {
        if (prev.includes(slug)) {
          return prev.filter((s) => s !== slug);
        }
        if (prev.length >= 4) {
          pushToast({
            title: "Compare tray full (4/4)",
            description: "Remove one SKU before adding another to compare.",
            tone: "amber",
          });
          return prev;
        }
        return [...prev, slug];
      });
    },
    [pushToast]
  );

  const clearCompare = useCallback(() => setCompareSlugs([]), []);

  const saveForLater = useCallback(
    (variantId: number) => {
      const target = cartItems.find((i) => i.variantId === variantId);
      if (!target) return;
      setCartItems((prev) => prev.filter((i) => i.variantId !== variantId));
      setSavedForLater((prev) =>
        prev.some((i) => i.variantId === variantId) ? prev : [target, ...prev]
      );
      pushToast({
        title: "Saved for Later",
        description: `${target.productTitle} moved out of active bag.`,
        tone: "emerald",
      });
    },
    [cartItems, pushToast]
  );

  const moveSavedToCart = useCallback(
    (variantId: number) => {
      const target = savedForLater.find((i) => i.variantId === variantId);
      if (!target) return;
      setSavedForLater((prev) => prev.filter((i) => i.variantId !== variantId));
      setCartItems((prev) => {
        const existing = prev.find((i) => i.variantId === variantId);
        if (existing) {
          return prev.map((i) =>
            i.variantId === variantId
              ? { ...i, quantity: Math.min(i.availableQty, i.quantity + target.quantity) }
              : i
          );
        }
        return [target, ...prev];
      });
      pushToast({
        title: "Moved back to Cart",
        description: `${target.productTitle} is ready for checkout.`,
        tone: "emerald",
      });
    },
    [savedForLater, pushToast]
  );

  const startBuyNow = useCallback(
    (product: Product, variantId: number, quantity = 1) => {
      const variant =
        product.variants.find((v) => v.id === variantId) ?? product.variants[0];
      if (!variant) return;
      setBuyNowItem({
        variantId: variant.id,
        productSlug: product.slug,
        productTitle: product.title,
        brandName: product.brandName,
        sku: variant.sku,
        size: variant.size,
        colorName: variant.colorName,
        colorHex: variant.colorHex,
        imageUrl: product.imageUrl,
        quantity: Math.max(1, quantity),
        mrp: variant.mrp,
        unitPrice: variant.sellingPrice,
        availableQty: variant.availableQty,
      });
      pushToast({
        title: "Express Buy Now Ready",
        description: `${product.title} isolated for 1-click checkout without altering your cart.`,
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const clearBuyNow = useCallback(() => setBuyNowItem(null), []);

  const addWalletMoney = useCallback(
    (amountInr: number) => {
      if (amountInr <= 0) return;
      setSmartWallet((prev) => ({
        ...prev,
        balanceInr: prev.balanceInr + amountInr,
        ledger: [
          {
            id: `wl-${Date.now()}`,
            title: `Added Money via UPI`,
            subtitle: `${prev.upiVpa} · Instant Credit`,
            amountInr,
            type: "CREDIT",
            date: "Just now",
          },
          ...prev.ledger,
        ],
      }));
      setUser((prev) =>
        prev ? { ...prev, slickoCashInr: prev.slickoCashInr + amountInr } : prev
      );
      pushToast({
        title: `₹${amountInr.toLocaleString("en-IN")} added to Smart Wallet`,
        description: "Available immediately for 1-tap UPI & Wallet checkout.",
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const checkInCoinStreak = useCallback(() => {
    setSmartWallet((prev) => {
      if (prev.checkedInToday) return prev;
      const nextDays = Math.min(7, prev.coinStreakDays + 1);
      const rewardCoins = nextDays === 7 ? 150 : 50;
      return {
        ...prev,
        coins: prev.coins + rewardCoins,
        coinStreakDays: nextDays,
        checkedInToday: true,
      };
    });
    pushToast({
      title: "Daily Coin Streak Checked In!",
      description: "+50 Slicko Coins credited toward your 7-day Royal Streak.",
      tone: "emerald",
    });
  }, [pushToast]);

  const togglePayLater = useCallback(() => {
    setSmartWallet((prev) => ({
      ...prev,
      payLaterEnabled: !prev.payLaterEnabled,
    }));
  }, []);

  const verifyWalletUpi = useCallback(
    (vpa: string) => {
      const valid = /^[a-zA-Z0-9._-]{2,}@[a-zA-Z]{2,}$/.test(vpa.trim());
      setSmartWallet((prev) => ({
        ...prev,
        upiVpa: vpa.trim(),
        upiVerified: valid,
      }));
      pushToast({
        title: valid ? "UPI Handle Verified" : "Invalid UPI Handle",
        description: valid
          ? `${vpa.trim()} linked to Slicko Smart Wallet.`
          : "Enter a valid VPA like name@okhdfcbank.",
        tone: valid ? "emerald" : "rose",
      });
      return valid;
    },
    [pushToast]
  );

  const setWalletSecurityPin = useCallback(
    (pin: string) => {
      const valid = /^\d{4}$/.test(pin);
      if (!valid) {
        pushToast({
          title: "Enter a 4-digit numeric PIN",
          description: "Wallet security PIN protects instant transfers & Pay Later.",
          tone: "rose",
        });
        return false;
      }
      setSmartWallet((prev) => ({ ...prev, securityPinSet: true }));
      pushToast({
        title: "4-Digit Wallet PIN Updated",
        description: "Protected with 256-bit device binding.",
        tone: "emerald",
      });
      return true;
    },
    [pushToast]
  );

  const toggleCollectOffer = useCallback(
    (offerId: string, label: string) => {
      setSmartWallet((prev) => {
        const exists = prev.collectedOfferIds.includes(offerId);
        return {
          ...prev,
          collectedOfferIds: exists
            ? prev.collectedOfferIds.filter((id) => id !== offerId)
            : [...prev.collectedOfferIds, offerId],
        };
      });
      pushToast({
        title: "Offer Saved to Smart Wallet",
        description: `${label} will auto-apply at checkout.`,
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const claimWalletScratchCard = useCallback(
    (amountInr: number) => {
      setSmartWallet((prev) => {
        if (prev.scratchCardClaimed) return prev;
        return {
          ...prev,
          scratchCardClaimed: true,
          balanceInr: prev.balanceInr + amountInr,
          ledger: [
            {
              id: `wl-scratch-${Date.now()}`,
              title: "Interactive Scratch Card Won!",
              subtitle: "Instant Smart Wallet Cashback",
              amountInr,
              type: "CREDIT",
              date: "Just now",
            },
            ...prev.ledger,
          ],
        };
      });
      setUser((prev) =>
        prev ? { ...prev, slickoCashInr: prev.slickoCashInr + amountInr } : prev
      );
      pushToast({
        title: `Scratch Card Won: +₹${amountInr}!`,
        description: "Credited directly to your Slicko Smart Wallet.",
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const createSupportTicket = useCallback(
    (input: {
      subject: string;
      orderNumber?: string;
      category: string;
      message: string;
    }) => {
      const ticketId = `#TKT-${Math.floor(50000 + Math.random() * 49999)}`;
      setSupportTickets((prev) => [
        {
          id: ticketId,
          subject: input.subject,
          orderNumber: input.orderNumber,
          category: input.category,
          status: "OPEN",
          createdAt: "Just now",
          message: input.message,
        },
        ...prev,
      ]);
      pushToast({
        title: `Support Ticket ${ticketId} Created`,
        description: "Bengaluru Concierge typically responds in under 8 minutes.",
        tone: "emerald",
      });
      return ticketId;
    },
    [pushToast]
  );

  const voteSharedLook = useCallback(
    (slug: string, vote: "love" | "skip") => {
      setSharedLookVotes((prev) => {
        const cur = prev[slug] ?? { love: 14, skip: 2 };
        if (cur.userVote === vote) return prev;
        const nextLove =
          cur.love +
          (vote === "love" ? 1 : 0) -
          (cur.userVote === "love" ? 1 : 0);
        const nextSkip =
          cur.skip +
          (vote === "skip" ? 1 : 0) -
          (cur.userVote === "skip" ? 1 : 0);
        return {
          ...prev,
          [slug]: { love: nextLove, skip: nextSkip, userVote: vote },
        };
      });
    },
    []
  );

  // Sync saved Bengaluru PIN from localStorage on mount
  useEffect(() => {
    if (typeof window === "undefined") return;
    const saved = window.localStorage.getItem("slicko_delivery_pin");
    if (saved) setDeliveryPinState(saved);
  }, []);

  const setDeliveryPin = useCallback(
    (pin: string) => {
      setDeliveryPinState(pin);
      setStoredToken("slicko_delivery_pin", pin);
      pushToast({
        title: `Delivery PIN updated to ${pin}`,
        description: "Bengaluru Same-Day Express eligibility refreshed.",
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const categories = useMemo(() => {
    const counts = new Map<string, number>();
    for (const p of products) {
      counts.set(p.categorySlug, (counts.get(p.categorySlug) || 0) + 1);
    }
    return INITIAL_CATEGORIES.map((cat) => ({
      ...cat,
      productCount: counts.get(cat.slug) ?? cat.productCount,
    }));
  }, [products]);

  const vipTier = useMemo<VipTier>(() => {
    if (!user) return "SILVER";
    if (user.isPremium || orders.length >= 4) return "EMERALD_VIP";
    if (orders.length >= 2) return "GOLD";
    return "SILVER";
  }, [user, orders.length]);

  const cartSummary = useMemo<CartSummary>(() => {
    const itemCount = cartItems.reduce((sum, i) => sum + i.quantity, 0);
    const mrpTotal = cartItems.reduce((sum, i) => sum + i.mrp * i.quantity, 0);
    const subtotal = cartItems.reduce((sum, i) => sum + i.unitPrice * i.quantity, 0);
    const catalogSavings = Math.max(0, mrpTotal - subtotal);

    const rule = couponCode
      ? coupons.find(
          (c) => c.code.toUpperCase() === couponCode.toUpperCase() && c.isActive
        )
      : undefined;
    let couponDiscount = 0;
    if (rule && subtotal >= rule.minOrderInr) {
      if (rule.discountType === "FLAT") {
        couponDiscount = Math.min(rule.value, subtotal);
      } else {
        const rawPct = Math.round((subtotal * rule.value) / 100);
        couponDiscount = Math.min(
          rule.maxDiscountCap ? Math.min(rawPct, rule.maxDiscountCap) : rawPct,
          subtotal
        );
      }
    }
    const appliedCoupon = couponDiscount > 0 ? couponCode.toUpperCase() : "";

    const taxableAmount = Math.max(0, subtotal - couponDiscount);
    const gstAmount = Math.round(taxableAmount * 0.18);
    const vipFreeExpressApplied =
      cartItems.length > 0 && deliverySpeed === "EXPRESS" && vipTier === "EMERALD_VIP";
    const deliveryFee =
      cartItems.length === 0
        ? 0
        : deliverySpeed === "EXPRESS" && !vipFreeExpressApplied
          ? 99
          : 0;
    const preWalletTotal = taxableAmount + gstAmount + deliveryFee;
    const slickoCashApplied =
      useSlickoCash && user && user.slickoCashInr > 0 && cartItems.length > 0
        ? Math.min(user.slickoCashInr, Math.max(0, preWalletTotal - 1))
        : 0;
    const grandTotal = Math.max(0, preWalletTotal - slickoCashApplied);
    const totalSavings =
      catalogSavings +
      couponDiscount +
      slickoCashApplied +
      (vipFreeExpressApplied ? 99 : 0);

    return {
      items: cartItems,
      itemCount,
      mrpTotal,
      subtotal,
      catalogSavings,
      couponCode: appliedCoupon,
      couponDiscount,
      deliverySpeed,
      deliveryFee,
      vipFreeExpressApplied,
      taxableAmount,
      gstAmount,
      slickoCashApplied,
      grandTotal,
      totalSavings,
    };
  }, [cartItems, couponCode, coupons, deliverySpeed, useSlickoCash, user, vipTier]);

  const addToCart = useCallback(
    (product: Product, variantId: number, quantity = 1) => {
      const variant =
        product.variants.find((v) => v.id === variantId) ?? product.variants[0];
      if (!variant) return;
      if (variant.availableQty <= 0) {
        pushToast({
          title: "Currently out of stock",
          description: `${product.title} (${variant.size}) is sold out.`,
          tone: "rose",
        });
        return;
      }

      setCartItems((prev) => {
        const existing = prev.find((i) => i.variantId === variant.id);
        if (existing) {
          const nextQty = Math.min(existing.quantity + quantity, variant.availableQty);
          return prev.map((i) =>
            i.variantId === variant.id ? { ...i, quantity: nextQty } : i
          );
        }
        return [
          ...prev,
          {
            variantId: variant.id,
            productSlug: product.slug,
            productTitle: product.title,
            brandName: product.brandName,
            sku: variant.sku,
            size: variant.size,
            colorName: variant.colorName,
            colorHex: variant.colorHex,
            imageUrl: product.imageUrl,
            quantity: Math.min(quantity, variant.availableQty),
            mrp: variant.mrp,
            unitPrice: variant.sellingPrice,
            availableQty: variant.availableQty,
          },
        ];
      });

      void slickoApi.syncCartItem(variant.id, quantity, true);
      pushToast({
        title: "Added to cart",
        description: `${product.title} · ${variant.size} (${variant.colorName})`,
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const updateCartQty = useCallback((variantId: number, quantity: number) => {
    setCartItems((prev) => {
      if (quantity <= 0) {
        return prev.filter((i) => i.variantId !== variantId);
      }
      return prev.map((i) =>
        i.variantId === variantId
          ? { ...i, quantity: Math.min(quantity, Math.max(1, i.availableQty)) }
          : i
      );
    });
    void slickoApi.syncCartItem(variantId, Math.max(0, quantity), false);
  }, []);

  const removeFromCart = useCallback(
    (variantId: number) => {
      setCartItems((prev) => prev.filter((i) => i.variantId !== variantId));
      void slickoApi.syncCartItem(variantId, 0, false);
      pushToast({ title: "Removed item from cart", tone: "amber" });
    },
    [pushToast]
  );

  const applyCoupon = useCallback(
    (code: string) => {
      const normalized = code.trim().toUpperCase();
      if (!normalized) {
        setCouponCode("");
        void slickoApi.applyCoupon("");
        pushToast({ title: "Coupon removed", tone: "amber" });
        return { ok: true, message: "Coupon cleared." };
      }
      const rule = coupons.find((c) => c.code.toUpperCase() === normalized);
      if (!rule || !rule.isActive) {
        pushToast({
          title: "Coupon unavailable",
          description: "Try an active promo like SLICKO10, FIRST200, or UPI50.",
          tone: "rose",
        });
        return { ok: false, message: "Coupon is invalid or paused." };
      }
      if (cartSummary.subtotal < rule.minOrderInr) {
        const msg = `Add ₹${rule.minOrderInr - cartSummary.subtotal} more to unlock ${normalized}.`;
        pushToast({ title: "Minimum order not met", description: msg, tone: "amber" });
        return { ok: false, message: msg };
      }
      setCouponCode(normalized);
      void slickoApi.applyCoupon(normalized);
      pushToast({
        title: `Coupon ${normalized} applied!`,
        description: rule.description,
        tone: "emerald",
      });
      return { ok: true, message: rule.description };
    },
    [cartSummary.subtotal, coupons, pushToast]
  );

  const setDeliverySpeed = useCallback((speed: DeliverySpeed) => {
    setDeliverySpeedState(speed);
  }, []);

  const toggleWishlist = useCallback(
    (product: Product) => {
      setWishlistSlugs((prev) => {
        const exists = prev.includes(product.slug);
        if (exists) {
          pushToast({
            title: "Removed from Wishlist",
            description: product.title,
            tone: "amber",
          });
          return prev.filter((s) => s !== product.slug);
        }
        pushToast({
          title: "Saved to Wishlist",
          description: product.title,
          tone: "emerald",
        });
        return [product.slug, ...prev];
      });
    },
    [pushToast]
  );

  const moveAllWishlistToCart = useCallback(() => {
    let added = 0;
    for (const slug of wishlistSlugs) {
      const prod = products.find((p) => p.slug === slug);
      if (!prod) continue;
      const inStockVariant =
        prod.variants.find((v) => v.isDefault && v.availableQty > 0) ??
        prod.variants.find((v) => v.availableQty > 0);
      if (inStockVariant) {
        addToCart(prod, inStockVariant.id, 1);
        added += 1;
      }
    }
    if (added > 0) {
      pushToast({
        title: `Moved ${added} wishlist item${added > 1 ? "s" : ""} to cart`,
        description: "Ready for checkout with SLICKO10 savings.",
        tone: "emerald",
      });
    }
  }, [wishlistSlugs, products, addToCart, pushToast]);

  const placeOrder = useCallback(
    async ({
      address,
      paymentMethod,
      upiVpa,
      emiTenure,
      b2bGst,
      upiPrepaidBonus = 0,
      bankOfferDiscount = 0,
    }: PlaceOrderInput) => {
      const codFee = paymentMethod === "COD" ? 40 : 0;
      const grandTotal = Math.max(
        1,
        cartSummary.grandTotal + codFee - upiPrepaidBonus - bankOfferDiscount
      );

      // Attempt live Django API order + payment intent
      const apiOrder = await slickoApi.createOrder(address.id);
      const generatedNumber =
        apiOrder?.order_number ||
        `#SLK${Math.floor(30000 + Math.random() * 69000)}`;

      await slickoApi.createPaymentIntent({
        order_number: generatedNumber,
        method: paymentMethod,
        upi_vpa: upiVpa,
        emi_tenure_months: emiTenure,
      });

      const newOrder: OrderRecord = {
        orderNumber: generatedNumber,
        customerName: user?.fullName || address.fullName,
        customerEmail: user?.email || "member@slicko.in",
        status: "PROCESSING",
        paymentMethod,
        mrpTotal: cartSummary.mrpTotal,
        subtotal: cartSummary.subtotal,
        couponCode: cartSummary.couponCode,
        couponDiscount: cartSummary.couponDiscount,
        gstAmount: cartSummary.gstAmount,
        deliverySpeed: cartSummary.deliverySpeed,
        deliveryFee: cartSummary.deliveryFee,
        codFee,
        slickoCashUsed: cartSummary.slickoCashApplied,
        upiPrepaidBonus,
        bankOfferDiscount,
        grandTotal,
        address,
        courierPartner:
          cartSummary.deliverySpeed === "EXPRESS"
            ? "Slicko Express 60 / BlueDart"
            : "Slicko Logistics",
        trackingNumber: `BD-BLR-${generatedNumber.replace("#SLK", "")}-99`,
        deliveryOtp: String(1000 + Math.floor(Math.random() * 8999)),
        estimatedDeliveryLabel:
          cartSummary.deliverySpeed === "EXPRESS"
            ? "Today within 60 mins"
            : "Arriving in 2 Days",
        createdAt: "Just now",
        b2bGst,
        items: cartSummary.items.map((item) => ({
          variantId: item.variantId,
          productSlug: item.productSlug,
          productTitle: item.productTitle,
          brandName: item.brandName,
          sku: item.sku,
          size: item.size,
          colorName: item.colorName,
          imageUrl: item.imageUrl,
          quantity: item.quantity,
          mrp: item.mrp,
          unitPrice: item.unitPrice,
          lineTotal: item.unitPrice * item.quantity,
        })),
        timeline: [
          {
            id: 1,
            status: "PROCESSING",
            title: "Payment Confirmed & Packing at Hub",
            note: `Paid via ${paymentMethod}${upiVpa ? ` (${upiVpa})` : ""}${b2bGst ? ` · B2B GSTIN ${b2bGst.gstin}` : ""}.`,
            location: `Bengaluru Fulfillment Hub (${address.pinCode})`,
            occurredAt: "Just now",
          },
        ],
      };

      setOrders((prev) => [newOrder, ...prev]);

      // Deduct redeemed Slicko Cash + award 2% VIP cashback coins on the new order
      const cashbackCoins = Math.max(25, Math.round(grandTotal * 0.02));
      setUser((prev) =>
        prev
          ? {
              ...prev,
              slickoCashInr:
                Math.max(0, prev.slickoCashInr - cartSummary.slickoCashApplied) +
                cashbackCoins,
            }
          : prev
      );
      setUseSlickoCash(false);

      setAdminMetrics((prev) => ({
        ...prev,
        totalRevenueInr: prev.totalRevenueInr + grandTotal,
        activeOrders: prev.activeOrders + 1,
        hourlySalesSeries: prev.hourlySalesSeries.map((pt, idx) =>
          idx === prev.hourlySalesSeries.length - 2
            ? {
                ...pt,
                revenueInr: pt.revenueInr + grandTotal,
                ordersCount: pt.ordersCount + 1,
              }
            : pt
        ),
      }));
      setCartItems([]);
      setNotifications((prev) => [
        {
          id: `order-${Date.now()}`,
          title: `Order ${generatedNumber} Confirmed!`,
          subtitle: `Delivering to ${address.locality}, Bengaluru ${address.pinCode}.`,
          time: "Just now",
          unread: true,
        },
        ...prev,
      ]);

      pushToast({
        title: `Order ${generatedNumber} placed!`,
        description: "Live tracking is now active in your account.",
        tone: "emerald",
      });

      return newOrder;
    },
    [cartSummary, user, pushToast]
  );

  const applyAccountPersonalization = useCallback((account: RegisteredWebAccount) => {
    const personalAddresses = buildAddressesFor(account.fullName, account.phone);
    const personalUpi = getDefaultUpiHandle(account.fullName);

    const nextProfile: UserProfile = {
      id: account.id,
      email: account.email,
      fullName: account.fullName,
      phone: account.phone,
      isStaff: true,
      isPremium: true,
      slickoCashInr: 650,
      addresses: personalAddresses,
    };

    setUser(nextProfile);
    setHasRegisteredAccounts(true);
    setHasCompletedOnboarding(true);

    setOrders((prev) =>
      prev.map((order) => ({
        ...order,
        customerName:
          order.customerName === "Slicko Member" || order.orderNumber === "#SLK12345" || order.orderNumber === "#SLK12344"
            ? account.fullName
            : order.customerName,
        customerEmail:
          order.customerEmail === "member@slicko.in" || order.orderNumber === "#SLK12345" || order.orderNumber === "#SLK12344"
            ? account.email
            : order.customerEmail,
        address:
          order.address.id === 1 || order.address.id === 2
            ? { ...order.address, fullName: account.fullName, phone: account.phone }
            : order.address,
        timeline: order.timeline.map((step) =>
          step.id === 1 && step.note.includes("UPI payment verified")
            ? { ...step, note: `UPI payment verified via ${personalUpi}.` }
            : step.status === "DELIVERED"
              ? { ...step, note: `Handed over to ${account.fullName} with OTP verification.` }
              : step
        ),
      }))
    );

    setSmartWallet((prev) => ({
      ...prev,
      upiVpa: personalUpi,
      upiVerified: true,
      ledger: prev.ledger.map((item) =>
        item.id === "wl-2"
          ? { ...item, subtitle: `${personalUpi} · Ref NPCI98211` }
          : item
      ),
    }));
  }, []);

  useEffect(() => {
    const activeAccount = getActiveWebSessionAccount();
    setHasRegisteredAccounts(hasRegisteredWebAccounts());
    if (activeAccount) {
      applyAccountPersonalization(activeAccount);
    } else {
      setHasCompletedOnboarding(hasCompletedWebOnboarding());
    }
    setAuthHydrated(true);
  }, [applyAccountPersonalization]);

  const completeOnboarding = useCallback(() => {
    setWebOnboardingCompleted(true);
    setHasCompletedOnboarding(true);
  }, []);

  const revisitOnboarding = useCallback(() => {
    setWebOnboardingCompleted(false);
    setHasCompletedOnboarding(false);
  }, []);

  const loginUser = useCallback(
    async (email: string, password: string): Promise<WebAuthResult> => {
      const result = await authenticateWebAccount(email, password);
      if (!result.ok) {
        return result;
      }

      // Sync with live Django API if reachable without blocking local persisted auth
      void slickoApi.login(result.account.email, password);
      applyAccountPersonalization(result.account);
      pushToast({
        title: `Welcome back, ${getFirstName(result.account.fullName)}!`,
        description: `Signed in as ${result.account.fullName}`,
        tone: "emerald",
      });
      return result;
    },
    [applyAccountPersonalization, pushToast]
  );

  const signupUser = useCallback(
    async (
      fullName: string,
      email: string,
      phone: string,
      password: string,
      confirmPassword: string
    ): Promise<WebAuthResult> => {
      const result = await registerWebAccount({
        fullName,
        email,
        phone,
        password,
        confirmPassword,
      });
      if (!result.ok) {
        return result;
      }

      void slickoApi.register({
        full_name: result.account.fullName,
        email: result.account.email,
        phone: result.account.phone,
        password,
      });
      applyAccountPersonalization(result.account);
      pushToast({
        title: `Welcome to Slicko, ${getFirstName(result.account.fullName)}!`,
        description: "Account created with ₹650 Smart Wallet credit & FIRST200 unlocked.",
        tone: "emerald",
      });
      return result;
    },
    [applyAccountPersonalization, pushToast]
  );

  const logoutUser = useCallback(() => {
    setStoredToken("slicko_access_token", null);
    setStoredToken("slicko_refresh_token", null);
    setActiveWebSessionEmail(null);
    setUser(null);
    setHasRegisteredAccounts(hasRegisteredWebAccounts());
    setHasCompletedOnboarding(true);
    pushToast({ title: "Signed out of Slicko", tone: "amber" });
  }, [pushToast]);

  const addProductReview = useCallback(
    (
      slug: string,
      review: { rating: number; title: string; comment: string }
    ) => {
      setProducts((prev) =>
        prev.map((p) => {
          if (p.slug !== slug) return p;
          const nextReview = {
            id: Date.now(),
            authorName: user?.fullName || "Slicko Shopper",
            rating: review.rating,
            title: review.title,
            comment: review.comment,
            createdAt: "Just now",
            isVerifiedPurchase: true,
          };
          const nextCount = p.reviewCount + 1;
          const nextAvg = Number(
            ((p.ratingAvg * p.reviewCount + review.rating) / nextCount).toFixed(1)
          );
          return {
            ...p,
            reviewCount: nextCount,
            ratingAvg: nextAvg,
            reviews: [nextReview, ...p.reviews],
          };
        })
      );
      pushToast({
        title: "Review published",
        description: "Thank you for helping Bengaluru shoppers decide.",
        tone: "emerald",
      });
    },
    [user, pushToast]
  );

  const adminCreateProduct = useCallback(
    async (input: AddProductInput) => {
      await slickoApi.adminCreateProduct({
        title: input.title,
        subtitle: input.subtitle,
        category_slug: input.categorySlug,
        brand_slug: input.brandSlug,
        sku: input.sku,
        mrp: input.baseMrp ?? input.mrp,
        selling_price: input.baseSellingPrice ?? input.sellingPrice,
        initial_stock: input.initialStock,
        size: input.size,
        color_name: input.colorName,
        image_url: input.imageUrl,
        feature_addons: (input.featureAddons ?? []).map((a) => ({
          feature: a.feature,
          value_add_inr: a.valueAddInr,
        })),
      });

      const catObj =
        INITIAL_CATEGORIES.find((c) => c.slug === input.categorySlug) ??
        INITIAL_CATEGORIES[0];
      const brandObj =
        INITIAL_BRANDS.find((b) => b.slug === input.brandSlug) ??
        INITIAL_BRANDS[0];

      const slug = input.title
        .toLowerCase()
        .replace(/[^a-z0-9]+/g, "-")
        .replace(/^-|-$/g, "");
      const discount = Math.max(
        0,
        Math.round(((input.mrp - input.sellingPrice) / input.mrp) * 100)
      );

      const newProduct: Product = {
        id: Date.now(),
        skuPrefix: input.sku.split("-").slice(0, 4).join("-"),
        slug: `${slug}-${Math.floor(Math.random() * 900 + 100)}`,
        title: input.title,
        subtitle: input.subtitle || `${brandObj.name} latest release on Slicko`,
        description:
          input.subtitle ||
          `Curated ${brandObj.name} drop with authentic warranty and express Bengaluru dispatch.`,
        categorySlug: catObj.slug,
        categoryName: catObj.name,
        brandSlug: brandObj.slug,
        brandName: brandObj.name,
        imageUrl:
          input.imageUrl ||
          "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900",
        galleryUrls: [
          input.imageUrl ||
            "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900",
        ],
        badge: discount > 0 ? `${discount}% OFF` : "NEW DROP",
        tags: ["New Arrivals", "Trending"],
        specs: {
          Brand: brandObj.name,
          SKU: input.sku,
          ...(input.ean13 ? { "EAN-13": input.ean13 } : {}),
          Dispatch: "Bengaluru Same-Day Hub",
        },
        featureAddons: input.featureAddons,
        ratingAvg: 4.8,
        reviewCount: 1,
        isFeatured: true,
        variants: [
          {
            id: Date.now() + 1,
            sku: input.sku,
            ean13: input.ean13,
            size: input.size || "Standard",
            colorName: input.colorName || "Emerald",
            colorHex: "#0F6B4E",
            mrp: input.mrp,
            sellingPrice: input.sellingPrice,
            teamBuyPriceInr: input.teamBuyPriceInr,
            emiStartingMonthlyInr: input.emiStartingMonthlyInr,
            slickoCoinsReward: input.slickoCoinsReward,
            availableQty: input.initialStock,
            isDefault: true,
          },
        ],
        reviews: [],
      };

      setProducts((prev) => [newProduct, ...prev]);
      if (input.initialStock <= 5) {
        setAdminMetrics((prev) => ({
          ...prev,
          lowStockAlertCount: prev.lowStockAlertCount + 1,
        }));
      }

      pushToast({
        title: "Product published to Storefront",
        description: `${newProduct.title} (${input.sku}) is live in /shop.`,
        tone: "emerald",
      });
      return newProduct;
    },
    [pushToast]
  );

  const adminSaveProduct = useCallback(
    async (input: SaveProductInput) => {
      const catObj =
        INITIAL_CATEGORIES.find((c) => c.slug === input.categorySlug) ??
        INITIAL_CATEGORIES[0];
      const brandObj =
        INITIAL_BRANDS.find((b) => b.slug === input.brandSlug) ??
        INITIAL_BRANDS[0];

      const primaryVariant = input.variants[0];
      const discount = primaryVariant
        ? Math.max(
            0,
            Math.round(
              ((primaryVariant.mrp - primaryVariant.sellingPrice) /
                Math.max(1, primaryVariant.mrp)) *
                100
            )
          )
        : 0;

      const normalizedVariants: ProductVariant[] = input.variants.map((v, idx) => ({
        id: v.id ?? Date.now() + idx + 1,
        sku: v.sku.trim().toUpperCase(),
        size: v.size.trim() || "Standard",
        colorName: v.colorName.trim() || "Emerald",
        colorHex: v.colorHex || "#0F6B4E",
        mrp: Math.max(1, Number(v.mrp) || 1999),
        sellingPrice: Math.max(1, Number(v.sellingPrice) || 999),
        availableQty: Math.max(0, Number(v.availableQty) || 0),
        isDefault: idx === 0,
      }));

      let savedProduct: Product | null = null;

      if (input.id) {
        setProducts((prev) =>
          prev.map((p) => {
            if (p.id !== input.id) return p;
            const updated: Product = {
              ...p,
              title: input.title.trim(),
              subtitle: input.subtitle.trim() || p.subtitle,
              description: input.description.trim() || p.description,
              categorySlug: catObj.slug,
              categoryName: catObj.name,
              brandSlug: brandObj.slug,
              brandName: brandObj.name,
              imageUrl: input.imageUrl.trim() || p.imageUrl,
              badge: discount > 0 ? `${discount}% OFF` : p.badge,
              darkStoreHubs: input.darkStoreHubs,
              variants: normalizedVariants,
              specs: {
                ...p.specs,
                Brand: brandObj.name,
                "60-Min Dark Stores":
                  input.darkStoreHubs.length > 0
                    ? input.darkStoreHubs.join(", ")
                    : "Standard Bengaluru Hub",
              },
            };
            savedProduct = updated;
            return updated;
          })
        );
      } else {
        const slugBase = input.title
          .toLowerCase()
          .replace(/[^a-z0-9]+/g, "-")
          .replace(/^-|-$/g, "");
        const created: Product = {
          id: Date.now(),
          slug: `${slugBase}-${Math.floor(Math.random() * 900 + 100)}`,
          title: input.title.trim(),
          subtitle:
            input.subtitle.trim() || `${brandObj.name} latest drop on Slicko`,
          description:
            input.description.trim() ||
            `Curated ${brandObj.name} release with Express Bengaluru dark-store dispatch.`,
          categorySlug: catObj.slug,
          categoryName: catObj.name,
          brandSlug: brandObj.slug,
          brandName: brandObj.name,
          imageUrl:
            input.imageUrl.trim() ||
            "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900",
          galleryUrls: [
            input.imageUrl.trim() ||
              "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900",
          ],
          badge: discount > 0 ? `${discount}% OFF` : "NEW DROP",
          tags: ["New Arrivals", "Trending"],
          specs: {
            Brand: brandObj.name,
            SKU: normalizedVariants[0]?.sku || "SLK-SKU",
            "60-Min Dark Stores":
              input.darkStoreHubs.length > 0
                ? input.darkStoreHubs.join(", ")
                : "Standard Bengaluru Hub",
          },
          ratingAvg: 4.8,
          reviewCount: 1,
          isFeatured: true,
          darkStoreHubs: input.darkStoreHubs,
          variants: normalizedVariants,
          reviews: [],
        };
        savedProduct = created;
        setProducts((prev) => [created, ...prev]);

        if (primaryVariant) {
          void slickoApi.adminCreateProduct({
            title: created.title,
            subtitle: created.subtitle,
            category_slug: created.categorySlug,
            brand_slug: created.brandSlug,
            sku: primaryVariant.sku,
            mrp: primaryVariant.mrp,
            selling_price: primaryVariant.sellingPrice,
            initial_stock: primaryVariant.availableQty,
            size: primaryVariant.size,
            color_name: primaryVariant.colorName,
            image_url: created.imageUrl,
          });
        }
      }

      pushToast({
        title: input.id ? "Product updated live" : "Product published to Storefront",
        description: `${input.title} · ${normalizedVariants.length} variant${normalizedVariants.length > 1 ? "s" : ""} synced across ${input.darkStoreHubs.length || 1} dark store${input.darkStoreHubs.length > 1 ? "s" : ""}.`,
        tone: "emerald",
      });

      return (
        savedProduct ??
        products[0]
      );
    },
    [products, pushToast]
  );

  const adminRestockVariant = useCallback(
    async (productId: number, variantId: number, deltaQty: number) => {
      const safeDelta = Math.max(1, Math.floor(deltaQty));
      let targetSku = "";
      let nextQtyValue = 0;

      setProducts((prev) =>
        prev.map((p) => {
          if (p.id !== productId) return p;
          return {
            ...p,
            variants: p.variants.map((v) => {
              if (v.id !== variantId) return v;
              targetSku = v.sku;
              nextQtyValue = v.availableQty + safeDelta;
              return { ...v, availableQty: nextQtyValue };
            }),
          };
        })
      );

      setAdminMetrics((prev) => ({
        ...prev,
        lowStockAlertCount: Math.max(0, prev.lowStockAlertCount - (nextQtyValue > 5 ? 1 : 0)),
      }));

      void slickoApi.adminRestockVariant(variantId, safeDelta);

      pushToast({
        title: `Restocked +${safeDelta} units`,
        description: targetSku
          ? `${targetSku} now has ${nextQtyValue} units available across dark stores.`
          : "Inventory synced with storefront.",
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const adminBulkImportProducts = useCallback(
    (rows: BulkCsvProductRow[]) => {
      let created = 0;
      let restocked = 0;

      setProducts((prev) => {
        const nextList = [...prev];
        for (const row of rows) {
          const cleanSku = row.sku.trim().toUpperCase();
          if (!cleanSku) continue;
          let matchedExisting = false;

          for (let i = 0; i < nextList.length; i += 1) {
            const idx = nextList[i].variants.findIndex(
              (v) => v.sku.toUpperCase() === cleanSku
            );
            if (idx !== -1) {
              const updatedVariants = nextList[i].variants.map((v, vIdx) =>
                vIdx === idx
                  ? {
                      ...v,
                      availableQty: v.availableQty + Math.max(0, row.stock),
                      mrp: row.mrp > 0 ? row.mrp : v.mrp,
                      sellingPrice: row.sellingPrice > 0 ? row.sellingPrice : v.sellingPrice,
                    }
                  : v
              );
              nextList[i] = { ...nextList[i], variants: updatedVariants };
              matchedExisting = true;
              restocked += 1;
              break;
            }
          }

          if (!matchedExisting && row.title.trim()) {
            const catObj =
              INITIAL_CATEGORIES.find((c) => c.slug === row.categorySlug) ??
              INITIAL_CATEGORIES[0];
            const brandObj =
              INITIAL_BRANDS.find((b) => b.slug === row.brandSlug) ??
              INITIAL_BRANDS[0];
            const slugBase = row.title
              .toLowerCase()
              .replace(/[^a-z0-9]+/g, "-")
              .replace(/^-|-$/g, "");
            const disc =
              row.mrp > row.sellingPrice
                ? Math.round(((row.mrp - row.sellingPrice) / row.mrp) * 100)
                : 0;
            nextList.unshift({
              id: Date.now() + created + Math.floor(Math.random() * 1000),
              slug: `${slugBase}-${Math.floor(Math.random() * 900 + 100)}`,
              title: row.title.trim(),
              subtitle: `Bulk CSV imported · ${brandObj.name}`,
              description: `Imported via Slicko Admin CSV Command for Bengaluru Express dispatch.`,
              categorySlug: catObj.slug,
              categoryName: catObj.name,
              brandSlug: brandObj.slug,
              brandName: brandObj.name,
              imageUrl:
                "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900",
              galleryUrls: [
                "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900",
              ],
              badge: disc > 0 ? `${disc}% OFF` : "CSV IMPORT",
              tags: ["New Arrivals"],
              specs: { Brand: brandObj.name, SKU: cleanSku },
              ratingAvg: 4.7,
              reviewCount: 1,
              isFeatured: false,
              darkStoreHubs: ["BLR-KRM-01", "BLR-IND-02"],
              variants: [
                {
                  id: Date.now() + created * 13 + 7,
                  sku: cleanSku,
                  size: row.size || "Standard",
                  colorName: row.colorName || "Classic",
                  colorHex: "#0F6B4E",
                  mrp: row.mrp || 2999,
                  sellingPrice: row.sellingPrice || 1499,
                  availableQty: Math.max(0, row.stock),
                  isDefault: true,
                },
              ],
              reviews: [],
            });
            created += 1;
          }
        }
        return nextList;
      });

      pushToast({
        title: "Bulk CSV Import Complete",
        description: `${created} new SKU${created === 1 ? "" : "s"} added · ${restocked} existing SKU${restocked === 1 ? "" : "s"} restocked.`,
        tone: "emerald",
      });
      return { created, restocked };
    },
    [pushToast]
  );

  const adminUpdateOrderStatus = useCallback(
    async (orderNumber: string, status: OrderStatus) => {
      // Optimistic real-time update immediately synced to customer /account/orders/[orderNumber]
      setOrders((prev) =>
        prev.map((order) => {
          if (order.orderNumber !== orderNumber) return order;
          if (order.status === status) return order;
          return {
            ...order,
            status,
            timeline: [
              ...order.timeline,
              {
                id: Date.now(),
                status,
                title: STATUS_TIMELINE_TITLES[status],
                note: `Live operations update applied via Slicko Admin.`,
                location: `Bengaluru Fulfillment Hub (${order.address.pinCode})`,
                occurredAt: "Just now",
              },
            ],
          };
        })
      );

      setNotifications((prev) => [
        {
          id: `status-${Date.now()}`,
          title: `${orderNumber} → ${status.replaceAll("_", " ")}`,
          subtitle: "Customer order tracking updated in real time.",
          time: "Just now",
          unread: true,
        },
        ...prev,
      ]);

      void slickoApi.adminUpdateOrderStatus(orderNumber, status);

      pushToast({
        title: `Order ${orderNumber} updated`,
        description: `Live customer status is now ${status.replaceAll("_", " ")}.`,
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const adminApproveReturnRefund = useCallback(
    async (orderNumber: string, destination: RefundDestination) => {
      const targetOrder = orders.find((o) => o.orderNumber === orderNumber);
      if (!targetOrder) return;

      const destLabel =
        destination === "SLICKO_CASH"
          ? "Instant Slicko Cash Wallet"
          : `Original ${targetOrder.paymentMethod} Source`;

      setOrders((prev) =>
        prev.map((order) => {
          if (order.orderNumber !== orderNumber) return order;
          return {
            ...order,
            status: "REFUNDED",
            refundDestination: destination,
            refundedAt: "Just now",
            timeline: [
              ...order.timeline,
              {
                id: Date.now(),
                status: "REFUNDED",
                title: "Return Approved & Refund Credited",
                note: `₹${order.grandTotal.toLocaleString("en-IN")} issued to ${destLabel}.`,
                location: `Bengaluru Returns Desk (${order.address.pinCode})`,
                occurredAt: "Just now",
              },
            ],
          };
        })
      );

      if (destination === "SLICKO_CASH") {
        setUser((prev) =>
          prev
            ? { ...prev, slickoCashInr: prev.slickoCashInr + targetOrder.grandTotal }
            : prev
        );
      }

      setNotifications((prev) => [
        {
          id: `refund-${Date.now()}`,
          title: `Refund Issued for ${orderNumber}`,
          subtitle: `₹${targetOrder.grandTotal.toLocaleString("en-IN")} credited to ${destLabel}.`,
          time: "Just now",
          unread: true,
        },
        ...prev,
      ]);

      void slickoApi.adminApproveReturnRefund(orderNumber, destination);

      pushToast({
        title: `Return Approved · ${orderNumber}`,
        description: `₹${targetOrder.grandTotal.toLocaleString("en-IN")} refunded via ${destLabel}.`,
        tone: "emerald",
      });
    },
    [orders, pushToast]
  );

  const adminCreateCoupon = useCallback(
    (input: CreateCouponInput) => {
      const cleanCode = input.code.trim().toUpperCase().replace(/[^A-Z0-9_-]/g, "");
      if (!cleanCode) {
        return { ok: false, message: "Enter a valid alphanumeric coupon code." };
      }
      if (coupons.some((c) => c.code === cleanCode)) {
        pushToast({
          title: `Coupon ${cleanCode} already exists`,
          description: "Toggle or use a new promo code name.",
          tone: "amber",
        });
        return { ok: false, message: "Coupon code already exists." };
      }

      const nextCoupon: AdminCoupon = {
        code: cleanCode,
        discountType: input.discountType,
        value: Math.max(1, input.value),
        maxDiscountCap:
          input.discountType === "PERCENT" ? input.maxDiscountCap || 500 : undefined,
        minOrderInr: Math.max(0, input.minOrderInr),
        firstOrderOnly: input.firstOrderOnly,
        isActive: true,
        redemptionCount: 0,
        redemptionLimit: Math.max(10, input.redemptionLimit || 500),
        description:
          input.description.trim() ||
          (input.discountType === "FLAT"
            ? `Flat ₹${input.value} off on orders ₹${input.minOrderInr}+`
            : `${input.value}% off (up to ₹${input.maxDiscountCap || 500}) on orders ₹${input.minOrderInr}+`),
      };

      setCoupons((prev) => [nextCoupon, ...prev]);
      void slickoApi.adminUpsertCoupon({
        code: nextCoupon.code,
        discount_type: nextCoupon.discountType,
        value: nextCoupon.value,
        max_discount_cap: nextCoupon.maxDiscountCap,
        min_order_inr: nextCoupon.minOrderInr,
        first_order_only: nextCoupon.firstOrderOnly,
        is_active: nextCoupon.isActive,
      });

      pushToast({
        title: `Promo ${cleanCode} published!`,
        description: "Shoppers can redeem it immediately in the storefront cart.",
        tone: "emerald",
      });
      return { ok: true, message: `Coupon ${cleanCode} created.` };
    },
    [coupons, pushToast]
  );

  const adminToggleCoupon = useCallback(
    (code: string) => {
      let nextActive = true;
      setCoupons((prev) =>
        prev.map((c) => {
          if (c.code !== code) return c;
          nextActive = !c.isActive;
          return { ...c, isActive: nextActive };
        })
      );
      pushToast({
        title: `${code} ${nextActive ? "Activated" : "Paused"}`,
        description: nextActive
          ? "Redemption is now live on Web & Mobile checkout."
          : "Coupon disabled on customer checkout.",
        tone: nextActive ? "emerald" : "amber",
      });
    },
    [pushToast]
  );

  const adminToggleBankOffer = useCallback(
    (id: string) => {
      let label = "Bank offer";
      let nextState = true;
      setBankOffers((prev) =>
        prev.map((b) => {
          if (b.id !== id) return b;
          label = b.bankName;
          nextState = !b.isActive;
          return { ...b, isActive: nextState };
        })
      );
      pushToast({
        title: `${label} offer ${nextState ? "Enabled" : "Paused"}`,
        description: "Checkout payment sheet offers updated.",
        tone: nextState ? "emerald" : "amber",
      });
    },
    [pushToast]
  );

  const adminCreateFlashDrop = useCallback(
    async (input: CreateFlashDropInput) => {
      const campaign: FlashDropCampaign = {
        id: `drop-${Date.now()}`,
        title: input.title.trim(),
        tagline:
          input.tagline.trim() ||
          `Limited ${input.durationHours}-Hour Flash Drop with ${input.discountPercent}% instant savings`,
        discountPercent: Math.min(80, Math.max(5, input.discountPercent)),
        perUserCap: Math.max(1, input.perUserCap),
        productSlugs: input.productSlugs,
        durationHours: Math.max(1, input.durationHours),
        endsAtEpochMs: Date.now() + Math.max(1, input.durationHours) * 3600 * 1000,
        status: input.launchNow ? "LIVE" : "SCHEDULED",
        autoPublishWeb: input.autoPublishWeb,
        autoPublishMobile: input.autoPublishMobile,
        claimsCount: 0,
      };

      setFlashDrops((prev) => [campaign, ...prev]);

      void slickoApi.adminCreateFlashDrop({
        title: campaign.title,
        discount_percent: campaign.discountPercent,
        per_user_cap: campaign.perUserCap,
        duration_hours: campaign.durationHours,
        product_slugs: campaign.productSlugs,
        auto_publish_web: campaign.autoPublishWeb,
        auto_publish_mobile: campaign.autoPublishMobile,
      });

      setNotifications((prev) => [
        {
          id: `drop-${Date.now()}`,
          title: `Flash Drop ${campaign.status === "LIVE" ? "LIVE" : "Scheduled"}: ${campaign.title}`,
          subtitle: `${campaign.discountPercent}% off · Cap ${campaign.perUserCap}/user across ${campaign.productSlugs.length} SKUs.`,
          time: "Just now",
          unread: true,
        },
        ...prev,
      ]);

      pushToast({
        title: `Flash Drop ${campaign.status === "LIVE" ? "Launched!" : "Scheduled!"}`,
        description: `${campaign.title} synced to ${[campaign.autoPublishWeb ? "Web Home" : null, campaign.autoPublishMobile ? "Mobile Feed" : null].filter(Boolean).join(" & ") || "Admin Drafts"}.`,
        tone: "emerald",
      });

      return campaign;
    },
    [pushToast]
  );

  const adminToggleFlashDropStatus = useCallback(
    (id: string) => {
      let title = "Flash Drop";
      let nextStatus: FlashDropCampaign["status"] = "LIVE";
      setFlashDrops((prev) =>
        prev.map((d) => {
          if (d.id !== id) return d;
          title = d.title;
          nextStatus = d.status === "LIVE" ? "PAUSED" : "LIVE";
          return { ...d, status: nextStatus };
        })
      );
      pushToast({
        title: `${title} → ${nextStatus}`,
        description:
          nextStatus === "LIVE"
            ? "Countdown banner pushed live to storefront feeds."
            : "Countdown banner paused on customer feeds.",
        tone: nextStatus === "LIVE" ? "emerald" : "amber",
      });
    },
    [pushToast]
  );

  const togglePriceDropAlert = useCallback(
    (slug: string) => {
      let enabled = true;
      setPriceDropAlerts((prev) => {
        enabled = !prev[slug];
        return { ...prev, [slug]: enabled };
      });
      pushToast({
        title: enabled ? "Price-Drop & Low-Stock Alert ON" : "Alert Paused",
        description: enabled
          ? "We’ll nudge you instantly if this SKU drops in price or hits ≤ 3 stock."
          : "You won’t receive price-drop nudges for this item.",
        tone: enabled ? "emerald" : "amber",
      });
    },
    [pushToast]
  );

  const createSubscription = useCallback(
    (product: Product, variantId: number, intervalDays: 15 | 30 | 60) => {
      const variant =
        product.variants.find((v) => v.id === variantId) ?? product.variants[0];
      if (!variant) return;
      const discounted = Math.round(variant.sellingPrice * 0.9);
      const nextSub: SubscriptionItem = {
        id: `sub-${Date.now()}`,
        productSlug: product.slug,
        productTitle: product.title,
        brandName: product.brandName,
        imageUrl: product.imageUrl,
        variantId: variant.id,
        variantLabel: `${variant.size} · ${variant.colorName}`,
        unitPrice: variant.sellingPrice,
        discountedPrice: discounted,
        intervalDays,
        status: "ACTIVE",
        nextDeliveryDate: `In ${intervalDays} days · PIN ${deliveryPin}`,
        skippedCycles: 0,
      };
      setSubscriptions((prev) => [nextSub, ...prev]);
      pushToast({
        title: `Subscribed & Saving 10%!`,
        description: `${product.title} auto-delivers every ${intervalDays} days at ₹${discounted.toLocaleString("en-IN")}.`,
        tone: "emerald",
      });
    },
    [deliveryPin, pushToast]
  );

  const skipSubscriptionCycle = useCallback(
    (id: string) => {
      setSubscriptions((prev) =>
        prev.map((s) =>
          s.id === id
            ? {
                ...s,
                skippedCycles: s.skippedCycles + 1,
                nextDeliveryDate: `Skipped · Next in ${s.intervalDays * 2} days`,
              }
            : s
        )
      );
      pushToast({
        title: "Next replenishment cycle skipped",
        description: "Zero charge — your subscription resumes automatically next cycle.",
        tone: "amber",
      });
    },
    [pushToast]
  );

  const swapSubscriptionVariant = useCallback(
    (id: string) => {
      setSubscriptions((prev) =>
        prev.map((s) => {
          if (s.id !== id) return s;
          const prod = products.find((p) => p.slug === s.productSlug);
          if (!prod || prod.variants.length < 2) {
            return {
              ...s,
              intervalDays: s.intervalDays === 30 ? 60 : s.intervalDays === 60 ? 15 : 30,
            };
          }
          const idx = prod.variants.findIndex((v) => v.id === s.variantId);
          const nextVar = prod.variants[(idx + 1) % prod.variants.length];
          return {
            ...s,
            variantId: nextVar.id,
            variantLabel: `${nextVar.size} · ${nextVar.colorName}`,
            unitPrice: nextVar.sellingPrice,
            discountedPrice: Math.round(nextVar.sellingPrice * 0.9),
          };
        })
      );
      pushToast({
        title: "Subscription variant / cadence updated",
        description: "Your next auto-delivery will ship the updated option.",
        tone: "emerald",
      });
    },
    [products, pushToast]
  );

  const togglePauseSubscription = useCallback(
    (id: string) => {
      let nextState: "ACTIVE" | "PAUSED" = "PAUSED";
      setSubscriptions((prev) =>
        prev.map((s) => {
          if (s.id !== id) return s;
          nextState = s.status === "ACTIVE" ? "PAUSED" : "ACTIVE";
          return { ...s, status: nextState };
        })
      );
      pushToast({
        title:
          nextState === "PAUSED"
            ? "Subscription paused"
            : "Subscription resumed",
        description: "Manage anytime from your Loyalty & Subscriptions Hub.",
        tone: nextState === "ACTIVE" ? "emerald" : "amber",
      });
    },
    [pushToast]
  );

  const submitSelfServeReturnOrExchange = useCallback(
    (orderNumber: string, payload: SelfServeReturnPayload) => {
      const target = orders.find((o) => o.orderNumber === orderNumber);
      if (!target) return;

      const isInstantCash =
        payload.mode === "RETURN" && payload.refundDestination === "SLICKO_CASH";

      setOrders((prev) =>
        prev.map((order) => {
          if (order.orderNumber !== orderNumber) return order;
          return {
            ...order,
            status: isInstantCash ? "REFUNDED" : "RETURN_REQUESTED",
            returnReason: `${payload.mode === "EXCHANGE" ? `[Size Exchange → ${payload.exchangeSize || "UK 9"}] ` : ""}${payload.reason}`,
            exchangeRequestedSize: payload.exchangeSize,
            pickupSlot: payload.pickupSlot,
            refundDestination: payload.refundDestination,
            refundedAt: isInstantCash ? "Instant on pickup scan" : undefined,
            timeline: [
              ...order.timeline,
              {
                id: Date.now(),
                status: isInstantCash ? "REFUNDED" : "RETURN_REQUESTED",
                title:
                  payload.mode === "EXCHANGE"
                    ? `30-Sec Size Exchange Booked (${payload.exchangeSize || "New Size"})`
                    : isInstantCash
                      ? "Instant Slicko Cash Refund Credited"
                      : "Return Pickup Scheduled",
                note: `Reason: ${payload.reason}. Doorstep slot: ${payload.pickupSlot}${payload.damagePhotoName ? ` · QC Photo: ${payload.damagePhotoName}` : ""}.`,
                location: `Bengaluru Doorstep Pickup (${order.address.pinCode})`,
                occurredAt: "Just now",
              },
            ],
          };
        })
      );

      if (isInstantCash) {
        setUser((prev) =>
          prev
            ? { ...prev, slickoCashInr: prev.slickoCashInr + target.grandTotal }
            : prev
        );
      }

      pushToast({
        title:
          payload.mode === "EXCHANGE"
            ? `Exchange booked for ${orderNumber}`
            : isInstantCash
              ? `₹${target.grandTotal.toLocaleString("en-IN")} Instant Slicko Cash Credited!`
              : `Return pickup confirmed for ${orderNumber}`,
        description: `Bengaluru pickup slot: ${payload.pickupSlot}`,
        tone: "emerald",
      });
    },
    [orders, pushToast]
  );

  const rescheduleOrderDelivery = useCallback(
    (orderNumber: string, slotLabel: string) => {
      setOrders((prev) =>
        prev.map((order) => {
          if (order.orderNumber !== orderNumber) return order;
          return {
            ...order,
            estimatedDeliveryLabel: `Rescheduled: ${slotLabel}`,
            timeline: [
              ...order.timeline,
              {
                id: Date.now(),
                status: order.status,
                title: "Delivery Slot Rescheduled",
                note: `Rider notified for preferred Bengaluru handover window: ${slotLabel}.`,
                location: `Bengaluru Hub (${order.address.pinCode})`,
                occurredAt: "Just now",
              },
            ],
          };
        })
      );
      pushToast({
        title: "Delivery slot updated",
        description: `${orderNumber} will arrive during ${slotLabel}.`,
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const claimScratchReward = useCallback(
    (orderNumber: string, amountInr: number) => {
      let alreadyClaimed = false;
      setOrders((prev) =>
        prev.map((order) => {
          if (order.orderNumber !== orderNumber) return order;
          if (order.scratchRewardClaimedInr) {
            alreadyClaimed = true;
            return order;
          }
          return { ...order, scratchRewardClaimedInr: amountInr };
        })
      );
      if (alreadyClaimed) return;
      setUser((prev) =>
        prev ? { ...prev, slickoCashInr: prev.slickoCashInr + amountInr } : prev
      );
      pushToast({
        title: `You won ₹${amountInr} Slicko Cash!`,
        description: "Credited instantly to your Slicko Cash wallet.",
        tone: "emerald",
      });
    },
    [pushToast]
  );

  const claimReferralBonus = useCallback(() => {
    setUser((prev) =>
      prev ? { ...prev, slickoCashInr: prev.slickoCashInr + 250 } : prev
    );
    pushToast({
      title: "Referral Bonus +₹250 Credited!",
      description: "Share your WhatsApp link with more friends to stack Slicko Cash.",
      tone: "emerald",
    });
  }, [pushToast]);

  const markNotificationsRead = useCallback(() => {
    setNotifications((prev) => prev.map((n) => ({ ...n, unread: false })));
  }, []);

  const value = useMemo<SlickoContextValue>(
    () => ({
      products,
      categories,
      brands: INITIAL_BRANDS,
      darkStores: BENGALURU_DARK_STORES,
      orders,
      adminMetrics,
      coupons,
      bankOffers,
      flashDrops,
      user,
      vipTier,
      useSlickoCash,
      setUseSlickoCash,
      subscriptions,
      priceDropAlerts,
      togglePriceDropAlert,
      createSubscription,
      skipSubscriptionCycle,
      swapSubscriptionVariant,
      togglePauseSubscription,
      submitSelfServeReturnOrExchange,
      rescheduleOrderDelivery,
      claimScratchReward,
      claimReferralBonus,
      deliveryPin,
      setDeliveryPin,
      cartSummary,
      wishlistSlugs,
      notifications,
      markNotificationsRead,
      addToCart,
      updateCartQty,
      removeFromCart,
      applyCoupon,
      setDeliverySpeed,
      toggleWishlist,
      moveAllWishlistToCart,
      placeOrder,
      authHydrated,
      hasCompletedOnboarding,
      hasRegisteredAccounts,
      completeOnboarding,
      revisitOnboarding,
      loginUser,
      signupUser,
      logoutUser,
      addProductReview,
      adminCreateProduct,
      adminSaveProduct,
      adminRestockVariant,
      adminBulkImportProducts,
      adminUpdateOrderStatus,
      adminApproveReturnRefund,
      adminCreateCoupon,
      adminToggleCoupon,
      adminToggleBankOffer,
      adminCreateFlashDrop,
      adminToggleFlashDropStatus,
      pushToast,
      toasts,
      dismissToast,
      language,
      setLanguage,
      giftMode,
      setGiftMode,
      liteMode,
      setLiteMode,
      express60Min,
      setExpress60Min,
      cartDrawerOpen,
      setCartDrawerOpen,
      compareSlugs,
      toggleCompare,
      clearCompare,
      savedForLater,
      saveForLater,
      moveSavedToCart,
      giftWrapEnabled,
      setGiftWrapEnabled,
      buyNowItem,
      startBuyNow,
      clearBuyNow,
      smartWallet,
      addWalletMoney,
      checkInCoinStreak,
      togglePayLater,
      verifyWalletUpi,
      setWalletSecurityPin,
      toggleCollectOffer,
      claimWalletScratchCard,
      supportTickets,
      createSupportTicket,
      sharedLookVotes,
      voteSharedLook,
    }),
    [
      products,
      categories,
      orders,
      adminMetrics,
      coupons,
      bankOffers,
      flashDrops,
      user,
      vipTier,
      useSlickoCash,
      subscriptions,
      priceDropAlerts,
      togglePriceDropAlert,
      createSubscription,
      skipSubscriptionCycle,
      swapSubscriptionVariant,
      togglePauseSubscription,
      submitSelfServeReturnOrExchange,
      rescheduleOrderDelivery,
      claimScratchReward,
      claimReferralBonus,
      deliveryPin,
      setDeliveryPin,
      cartSummary,
      wishlistSlugs,
      notifications,
      markNotificationsRead,
      addToCart,
      updateCartQty,
      removeFromCart,
      applyCoupon,
      setDeliverySpeed,
      toggleWishlist,
      moveAllWishlistToCart,
      placeOrder,
      authHydrated,
      hasCompletedOnboarding,
      hasRegisteredAccounts,
      completeOnboarding,
      revisitOnboarding,
      loginUser,
      signupUser,
      logoutUser,
      addProductReview,
      adminCreateProduct,
      adminSaveProduct,
      adminRestockVariant,
      adminBulkImportProducts,
      adminUpdateOrderStatus,
      adminApproveReturnRefund,
      adminCreateCoupon,
      adminToggleCoupon,
      adminToggleBankOffer,
      adminCreateFlashDrop,
      adminToggleFlashDropStatus,
      pushToast,
      toasts,
      dismissToast,
      language,
      setLanguage,
      giftMode,
      setGiftMode,
      liteMode,
      setLiteMode,
      express60Min,
      setExpress60Min,
      cartDrawerOpen,
      compareSlugs,
      toggleCompare,
      clearCompare,
      savedForLater,
      saveForLater,
      moveSavedToCart,
      giftWrapEnabled,
      buyNowItem,
      startBuyNow,
      clearBuyNow,
      smartWallet,
      addWalletMoney,
      checkInCoinStreak,
      togglePayLater,
      verifyWalletUpi,
      setWalletSecurityPin,
      toggleCollectOffer,
      claimWalletScratchCard,
      supportTickets,
      createSupportTicket,
      sharedLookVotes,
      voteSharedLook,
    ]
  );

  return (
    <SlickoContext.Provider value={value}>{children}</SlickoContext.Provider>
  );
}

export function AppProviders({ children }: { children: React.ReactNode }) {
  const [queryClient] = useState(
    () =>
      new QueryClient({
        defaultOptions: {
          queries: {
            staleTime: 30_000,
            retry: 1,
          },
        },
      })
  );

  return (
    <ThemeProvider attribute="class" defaultTheme="light" enableSystem={false}>
      <QueryClientProvider client={queryClient}>
        <SlickoStateProvider>{children}</SlickoStateProvider>
      </QueryClientProvider>
    </ThemeProvider>
  );
}
