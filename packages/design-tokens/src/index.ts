export { slickoColors, type SlickoColors } from "./colors";
export {
  slickoFontFamilies,
  slickoTypeScale,
  tabularNumsNativeStyle,
  tabularNumsWebStyle,
} from "./typography";
export {
  CAT_CODES,
  COLOR_CODES,
  SLICKO_SKU_PATTERN,
  buildProductPrefix,
  computeFeatureBasedPricing,
  generateEan13Barcode,
  generateSlickoSku,
  getStockBadge,
  parseSlickoSku,
  resolveColorCode,
  resolveSizeCode,
  type ComputedFeaturePricing,
  type FeatureAddon,
  type ParsedSlickoSku,
  type ProductSkuVariant,
  type SlickoSkuProduct,
} from "./skuCatalog";
export {
  expandBlueprintsToSkus,
  type BlueprintInput,
  type ExpandedSkuRecord,
} from "./skuBlueprints";

export const slickoRadii = {
  sm: 8,
  md: 12,
  lg: 16,
  xl: 20,
  "2xl": 24,
  pill: 9999,
} as const;

export const slickoSpacing = {
  xs: 4,
  sm: 8,
  md: 12,
  lg: 16,
  xl: 20,
  "2xl": 24,
  "3xl": 32,
  minTouchTarget: 48,
} as const;
