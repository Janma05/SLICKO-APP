export interface FeatureAddon {
  feature: string;
  valueAddInr: number;
}

export interface ProductSkuVariant {
  sku: string;
  ean13: string;
  size: string;
  colorName: string;
  colorHex: string;
  mrpInr: number;
  sellingPriceInr: number;
  teamBuyPriceInr: number;
  emiStartingMonthlyInr?: number | null;
  slickoCoinsReward?: number;
  stockQty: number;
  stockBadge: "In stock" | "Only 1 left" | "Out of stock";
}

export interface SlickoSkuProduct {
  skuPrefix: string;
  slug: string;
  title: string;
  brand: string;
  categorySlug: string;
  collectionSlugs: string[];
  primaryImageUrl: string;
  hoverImageUrl: string;
  ratingAvg: number;
  reviewCount: number;
  express60Min: boolean;
  openBoxVerification: boolean;
  featureAddons: FeatureAddon[];
  variants: ProductSkuVariant[];
}

export interface ParsedSlickoSku {
  rawSku: string;
  categoryCode: string;
  brandCode: string;
  sequence: number;
  colorCode: string;
  sizeCode: string;
}

export interface ComputedFeaturePricing {
  mrpInr: number;
  sellingPriceInr: number;
  discountPercent: number;
  teamBuyPriceInr: number;
  emiStartingMonthlyInr: number | null;
  slickoCoinsReward: number;
}

export const CAT_CODES: Record<string, string> = {
  "mens-clothing": "MNC",
  "womens-clothing": "WMC",
  "kids-baby": "KDB",
  watches: "WTC",
  "footwear-shoes": "FTW",
  "bags-luggage": "BAG",
  beauty: "BTY",
  "home-living": "HML",
  babyshop: "BBY",
  genz: "GNZ",
  luxe: "LUX",
  winterwear: "WNT",
  "night-maxi": "NMX",
  sleepwear: "SLP",
  loungewear: "LNG",
  "new-arrivals": "NEW",
  bottomswear: "BTM",
  maternity: "MAT",
  "kids-winter-wear": "KWN",
};

export const COLOR_CODES: Record<string, string> = {
  white: "WHT",
  "triple white": "WHT",
  black: "BLK",
  "obsidian black": "BLK",
  navy: "NVY",
  beige: "BEG",
  cream: "CRM",
  olive: "OLV",
  tan: "TAN",
  silver: "SLV",
  rose: "ROS",
  mint: "MNT",
  gold: "GLD",
  indigo: "IND",
  grey: "GRY",
  burgundy: "BRG",
  charcoal: "CHR",
  espresso: "ESP",
  pastel: "PAS",
  clear: "CLR",
};

export const SLICKO_SKU_PATTERN =
  /^SLK-[A-Z0-9]{3}-[A-Z0-9]{3}-\d{3}-[A-Z0-9]{3}-[A-Z0-9]{1,6}$/;

function normalizeToken(raw: string, maxLen = 3): string {
  const cleaned = raw.replace(/[^a-zA-Z0-9]/g, "").toUpperCase();
  if (maxLen === 3) {
    return (cleaned.slice(0, 3) || "GEN").padEnd(3, "X");
  }
  return cleaned.slice(0, maxLen);
}

export function resolveColorCode(colorName: string): string {
  const key = colorName.trim().toLowerCase();
  if (key in COLOR_CODES) {
    return COLOR_CODES[key];
  }
  return normalizeToken(key, 3);
}

export function resolveSizeCode(sizeLabel: string): string {
  const cleaned = sizeLabel.replace(/[^a-zA-Z0-9]/g, "").toUpperCase();
  return cleaned.slice(0, 6) || "OS";
}

export function buildProductPrefix(params: {
  categorySlug: string;
  brand: string;
  sequence: number;
}): string {
  const cat = CAT_CODES[params.categorySlug] ?? normalizeToken(params.categorySlug, 3);
  const brd = normalizeToken(params.brand, 3);
  const seq = String(params.sequence).padStart(3, "0");
  return `SLK-${cat}-${brd}-${seq}`;
}

export function generateSlickoSku(params: {
  categorySlug: string;
  brand: string;
  sequence: number;
  colorName: string;
  size: string;
}): string {
  const prefix = buildProductPrefix({
    categorySlug: params.categorySlug,
    brand: params.brand,
    sequence: params.sequence,
  });
  const col = resolveColorCode(params.colorName);
  const siz = resolveSizeCode(params.size);
  return `${prefix}-${col}-${siz}`;
}

export function parseSlickoSku(sku: string): ParsedSlickoSku | null {
  const normalized = sku.trim().toUpperCase();
  if (!SLICKO_SKU_PATTERN.test(normalized)) {
    return null;
  }
  const [, categoryCode, brandCode, seqStr, colorCode, sizeCode] = normalized.split("-");
  return {
    rawSku: normalized,
    categoryCode,
    brandCode,
    sequence: Number.parseInt(seqStr, 10),
    colorCode,
    sizeCode,
  };
}

export function getStockBadge(qty: number): "In stock" | "Only 1 left" | "Out of stock" {
  if (qty <= 0) return "Out of stock";
  if (qty === 1) return "Only 1 left";
  return "In stock";
}

/**
 * Pure synchronous SHA-256 hex digest (UTF-8) so browser, Next.js SSR, and Expo RN
 * produce byte-for-byte identical Indian GS1 (890) EAN-13 barcodes as Django's hashlib.sha256.
 */
function sha256HexSync(input: string): string {
  const K = [
    0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
    0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
    0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
    0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
    0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
    0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
    0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
    0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2,
  ];

  // UTF-8 encode
  const bytes: number[] = [];
  for (let i = 0; i < input.length; i++) {
    const code = input.charCodeAt(i);
    if (code < 0x80) {
      bytes.push(code);
    } else if (code < 0x800) {
      bytes.push(0xc0 | (code >> 6), 0x80 | (code & 0x3f));
    } else {
      bytes.push(0xe0 | (code >> 12), 0x80 | ((code >> 6) & 0x3f), 0x80 | (code & 0x3f));
    }
  }

  const bitLen = bytes.length * 8;
  bytes.push(0x80);
  while (bytes.length % 64 !== 56) {
    bytes.push(0);
  }
  // 64-bit big-endian bit length
  const hiLen = Math.floor(bitLen / 0x100000000);
  const loLen = bitLen >>> 0;
  bytes.push(
    (hiLen >>> 24) & 0xff,
    (hiLen >>> 16) & 0xff,
    (hiLen >>> 8) & 0xff,
    hiLen & 0xff,
    (loLen >>> 24) & 0xff,
    (loLen >>> 16) & 0xff,
    (loLen >>> 8) & 0xff,
    loLen & 0xff
  );

  let h0 = 0x6a09e667;
  let h1 = 0xbb67ae85;
  let h2 = 0x3c6ef372;
  let h3 = 0xa54ff53a;
  let h4 = 0x510e527f;
  let h5 = 0x9b05688c;
  let h6 = 0x1f83d9ab;
  let h7 = 0x5be0cd19;

  const rotr = (n: number, x: number) => (x >>> n) | (x << (32 - n));
  const w = new Array<number>(64);

  for (let offset = 0; offset < bytes.length; offset += 64) {
    for (let i = 0; i < 16; i++) {
      const j = offset + i * 4;
      w[i] =
        ((bytes[j] << 24) |
          (bytes[j + 1] << 16) |
          (bytes[j + 2] << 8) |
          bytes[j + 3]) >>>
        0;
    }
    for (let i = 16; i < 64; i++) {
      const s0 = rotr(7, w[i - 15]) ^ rotr(18, w[i - 15]) ^ (w[i - 15] >>> 3);
      const s1 = rotr(17, w[i - 2]) ^ rotr(19, w[i - 2]) ^ (w[i - 2] >>> 10);
      w[i] = (w[i - 16] + s0 + w[i - 7] + s1) >>> 0;
    }

    let a = h0;
    let b = h1;
    let c = h2;
    let d = h3;
    let e = h4;
    let f = h5;
    let g = h6;
    let h = h7;

    for (let i = 0; i < 64; i++) {
      const S1 = rotr(6, e) ^ rotr(11, e) ^ rotr(25, e);
      const ch = (e & f) ^ (~e & g);
      const temp1 = (h + S1 + ch + K[i] + w[i]) >>> 0;
      const S0 = rotr(2, a) ^ rotr(13, a) ^ rotr(22, a);
      const maj = (a & b) ^ (a & c) ^ (b & c);
      const temp2 = (S0 + maj) >>> 0;

      h = g;
      g = f;
      f = e;
      e = (d + temp1) >>> 0;
      d = c;
      c = b;
      b = a;
      a = (temp1 + temp2) >>> 0;
    }

    h0 = (h0 + a) >>> 0;
    h1 = (h1 + b) >>> 0;
    h2 = (h2 + c) >>> 0;
    h3 = (h3 + d) >>> 0;
    h4 = (h4 + e) >>> 0;
    h5 = (h5 + f) >>> 0;
    h6 = (h6 + g) >>> 0;
    h7 = (h7 + h) >>> 0;
  }

  return [h0, h1, h2, h3, h4, h5, h6, h7]
    .map((val) => val.toString(16).padStart(8, "0"))
    .join("");
}

/**
 * Generates a deterministic 13-digit Indian GS1 (890) EAN-13 barcode matching
 * apps/api/modules/catalog/sku_engine.py#generate_ean13_barcode.
 */
export function generateEan13Barcode(sku: string): string {
  const digest = sha256HexSync(sku);
  let numericBody = "890";
  for (let i = 0; i < 9; i++) {
    numericBody += String(Number.parseInt(digest[i], 16) % 10);
  }
  let total = 0;
  for (let idx = 0; idx < numericBody.length; idx++) {
    total += Number.parseInt(numericBody[idx], 10) * (idx % 2 ? 3 : 1);
  }
  const checkDigit = (10 - (total % 10)) % 10;
  return `${numericBody}${checkDigit}`;
}

/**
 * Mirrors Django compute_feature_based_pricing for instant client-side previews
 * in Kowsalya's Admin Add Product Modal and mobile/web PDPs.
 */
export function computeFeatureBasedPricing(params: {
  baseMrp: number;
  baseSelling: number;
  featureAddons?: FeatureAddon[];
  variantDelta?: number;
}): ComputedFeaturePricing {
  const addonTotal = (params.featureAddons ?? []).reduce(
    (sum, item) => sum + (Number(item.valueAddInr) || 0),
    0
  );
  const delta = params.variantDelta ?? 0;
  const mrpInr = Math.round(params.baseMrp + addonTotal + delta);
  const sellingPriceInr = Math.round(params.baseSelling + addonTotal + delta);
  const discountPercent =
    mrpInr > sellingPriceInr ? Math.round(((mrpInr - sellingPriceInr) / mrpInr) * 100) : 0;
  const teamBuyPriceInr = Math.round(sellingPriceInr * 0.8);
  const emiStartingMonthlyInr =
    sellingPriceInr >= 3000 ? Math.round(sellingPriceInr / 12) : null;
  const slickoCoinsReward = Math.round(sellingPriceInr * 0.05);

  return {
    mrpInr,
    sellingPriceInr,
    discountPercent,
    teamBuyPriceInr,
    emiStartingMonthlyInr,
    slickoCoinsReward,
  };
}
