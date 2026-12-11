export type OrderStatus =
  | "PENDING_PAYMENT"
  | "PROCESSING"
  | "SHIPPED"
  | "OUT_FOR_DELIVERY"
  | "DELIVERED"
  | "RETURN_REQUESTED"
  | "REFUNDED"
  | "CANCELLED";

export type RefundDestination = "ORIGINAL_SOURCE" | "SLICKO_CASH";

export type SalesTimeframe = "HOURLY" | "WEEKLY" | "MONTHLY";

export type PaymentMethod =
  | "UPI"
  | "CARD"
  | "NETBANKING"
  | "WALLET"
  | "COD"
  | "EMI";

export type DeliverySpeed = "STANDARD" | "EXPRESS";

export type CategoryDepartmentType = "CORE" | "COLLECTION";

export interface CategoryFacetAttribute {
  key: string;
  label: string;
  type: "multi_select" | "boolean";
  options: string[];
}

export interface CategoryFacetSchema {
  sizeLabel: string;
  sizeSystem: string[];
  attributes: CategoryFacetAttribute[];
}

export interface Category {
  slug: string;
  name: string;
  departmentType?: CategoryDepartmentType;
  iconName: string;
  description: string;
  imageUrl: string;
  productCount: number;
  tag: string;
  subcategories?: string[];
  facetSchema?: CategoryFacetSchema;
}

export interface Brand {
  slug: string;
  name: string;
  tier?: "MASS" | "PREMIUM" | "LUXE";
  tagline: string;
}

export interface ProductVariant {
  id: number;
  sku: string;
  ean13?: string;
  size: string;
  colorName: string;
  colorHex: string;
  mrp: number;
  sellingPrice: number;
  teamBuyPriceInr?: number;
  emiStartingMonthlyInr?: number | null;
  slickoCoinsReward?: number;
  availableQty: number;
  isDefault?: boolean;
}

export interface ProductReview {
  id: number;
  authorName: string;
  rating: number;
  title: string;
  comment: string;
  createdAt: string;
  isVerifiedPurchase: boolean;
}

export interface Product {
  id: number;
  skuPrefix?: string;
  slug: string;
  title: string;
  subtitle: string;
  description: string;
  categorySlug: string;
  categoryName: string;
  collections?: string[];
  brandSlug: string;
  brandName: string;
  imageUrl: string;
  hoverImageUrl?: string;
  galleryUrls: string[];
  badge: string;
  tags: string[];
  specs: Record<string, string>;
  attributes?: Record<string, string | boolean>;
  featureAddons?: Array<{ feature: string; valueAddInr: number }>;
  isExpress60Min?: boolean;
  isLuxe?: boolean;
  isNewArrival?: boolean;
  ratingAvg: number;
  reviewCount: number;
  isFeatured: boolean;
  darkStoreHubs?: string[];
  variants: ProductVariant[];
  reviews: ProductReview[];
}

export interface SavedAddress {
  id: number;
  label: string;
  fullName: string;
  street: string;
  locality: string;
  city: string;
  state: string;
  pinCode: string;
  phone: string;
  isDefault: boolean;
}

export interface UserProfile {
  id: number;
  email: string;
  fullName: string;
  phone: string;
  isStaff: boolean;
  isPremium: boolean;
  slickoCashInr: number;
  addresses: SavedAddress[];
}

export interface CartItem {
  variantId: number;
  productSlug: string;
  productTitle: string;
  brandName: string;
  sku: string;
  size: string;
  colorName: string;
  colorHex: string;
  imageUrl: string;
  quantity: number;
  mrp: number;
  unitPrice: number;
  availableQty: number;
}

export type VipTier = "SILVER" | "GOLD" | "EMERALD_VIP";

export interface B2bGstDetails {
  gstin: string;
  companyName: string;
  isInterState: boolean;
}

export interface SubscriptionItem {
  id: string;
  productSlug: string;
  productTitle: string;
  brandName: string;
  imageUrl: string;
  variantId: number;
  variantLabel: string;
  unitPrice: number;
  discountedPrice: number;
  intervalDays: 15 | 30 | 60;
  status: "ACTIVE" | "PAUSED";
  nextDeliveryDate: string;
  skippedCycles: number;
}

export interface SelfServeReturnPayload {
  mode: "EXCHANGE" | "RETURN";
  reason: string;
  pickupSlot: string;
  refundDestination: RefundDestination;
  exchangeSize?: string;
  damagePhotoName?: string;
}

export interface CartSummary {
  items: CartItem[];
  itemCount: number;
  mrpTotal: number;
  subtotal: number;
  catalogSavings: number;
  couponCode: string;
  couponDiscount: number;
  deliverySpeed: DeliverySpeed;
  deliveryFee: number;
  vipFreeExpressApplied: boolean;
  taxableAmount: number;
  gstAmount: number;
  slickoCashApplied: number;
  grandTotal: number;
  totalSavings: number;
}

export interface OrderTimelineEvent {
  id: number;
  status: OrderStatus;
  title: string;
  note: string;
  location: string;
  occurredAt: string;
}

export interface OrderItemRecord {
  variantId: number;
  productSlug: string;
  productTitle: string;
  brandName: string;
  sku: string;
  size: string;
  colorName: string;
  imageUrl: string;
  quantity: number;
  mrp: number;
  unitPrice: number;
  lineTotal: number;
}

export interface OrderRecord {
  orderNumber: string;
  customerName: string;
  customerEmail: string;
  status: OrderStatus;
  paymentMethod: PaymentMethod;
  mrpTotal: number;
  subtotal: number;
  couponCode: string;
  couponDiscount: number;
  gstAmount: number;
  deliverySpeed: DeliverySpeed;
  deliveryFee: number;
  codFee: number;
  slickoCashUsed?: number;
  upiPrepaidBonus?: number;
  bankOfferDiscount?: number;
  grandTotal: number;
  address: SavedAddress;
  courierPartner: string;
  trackingNumber: string;
  deliveryOtp: string;
  estimatedDeliveryLabel: string;
  createdAt: string;
  b2bGst?: B2bGstDetails;
  returnReason?: string;
  exchangeRequestedSize?: string;
  pickupSlot?: string;
  refundDestination?: RefundDestination;
  refundedAt?: string;
  scratchRewardClaimedInr?: number;
  items: OrderItemRecord[];
  timeline: OrderTimelineEvent[];
}

export interface HourlySalesPoint {
  timeSlot: string;
  revenueInr: number;
  ordersCount: number;
}

export interface BengaluruZoneDemand {
  pinCode: string;
  zoneName: string;
  darkStoreCode: string;
  ordersCount: number;
  revenueInr: number;
  expressSharePercent: number;
  avgDeliveryMins: number;
  intensityScore: number; // 0 to 100
  trendPercent: number;
}

export interface DarkStoreHub {
  code: string;
  name: string;
  pinCode: string;
  expressSlaMins: number;
  capacityPercent: number;
}

export interface AdminCoupon {
  code: string;
  discountType: "FLAT" | "PERCENT";
  value: number;
  maxDiscountCap?: number;
  minOrderInr: number;
  firstOrderOnly: boolean;
  isActive: boolean;
  redemptionCount: number;
  redemptionLimit: number;
  description: string;
}

export interface AdminBankOffer {
  id: string;
  bankName: string;
  badge: string;
  title: string;
  minOrderInr: number;
  instantDiscountInr: number;
  paymentChannel: "CARD" | "UPI" | "EMI";
  isActive: boolean;
  redemptions: number;
}

export interface FlashDropCampaign {
  id: string;
  title: string;
  tagline: string;
  discountPercent: number;
  perUserCap: number;
  productSlugs: string[];
  durationHours: number;
  endsAtEpochMs: number;
  status: "LIVE" | "SCHEDULED" | "PAUSED";
  autoPublishWeb: boolean;
  autoPublishMobile: boolean;
  claimsCount: number;
}

export interface AdminDashboardMetrics {
  totalRevenueInr: number;
  activeOrders: number;
  conversionRatePercent: number;
  lowStockAlertCount: number;
  refundRatePercent: number;
  hourlySalesSeries: HourlySalesPoint[];
  weeklySalesSeries: HourlySalesPoint[];
  monthlySalesSeries: HourlySalesPoint[];
  bengaluruDemandZones: BengaluruZoneDemand[];
}

export interface ToastMessage {
  id: string;
  title: string;
  description?: string;
  tone?: "emerald" | "amber" | "rose";
}
