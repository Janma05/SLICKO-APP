import { generateSlickoSku, getStockBadge, type ProductSkuVariant } from "./skuCatalog";

export interface BlueprintInput {
  categorySlug: string;
  brand: string;
  seq: number;
  title: string;
  referenceSite: string;
  baseMrpInr: number;
  baseSellingInr: number;
  primaryImageUrl: string;
  hoverImageUrl: string;
  express60Min: boolean;
  featureAddons: { feature: string; valueAddInr: number }[];
  sizes: string[];
  colors: { name: string; hex: string; deltaInr: number }[];
}

export interface ExpandedSkuRecord extends ProductSkuVariant {
  productTitle: string;
  brand: string;
  categorySlug: string;
  referenceSite: string;
  primaryImageUrl: string;
  hoverImageUrl: string;
  express60Min: boolean;
  featureAddons: { feature: string; valueAddInr: number }[];
}

export function expandBlueprintsToSkus(blueprints: BlueprintInput[]): ExpandedSkuRecord[] {
  const allSkus: ExpandedSkuRecord[] = [];

  blueprints.forEach((bp, prodIdx) => {
    const addonTotal = bp.featureAddons.reduce((sum, f) => sum + f.valueAddInr, 0);

    bp.sizes.forEach((size, sizeIdx) => {
      const color = bp.colors[sizeIdx % bp.colors.length];
      const sku = generateSlickoSku({
        categorySlug: bp.categorySlug,
        brand: bp.brand,
        sequence: bp.seq,
        colorName: color.name,
        size,
      });

      const mrpInr = bp.baseMrpInr + addonTotal + color.deltaInr;
      const sellingPriceInr = bp.baseSellingInr + addonTotal + color.deltaInr;
      const teamBuyPriceInr = Math.round(sellingPriceInr * 0.8);
      const stockQty =
        prodIdx % 19 === 4 && sizeIdx === 4
          ? 0
          : sizeIdx === 1
          ? 1
          : 8 + ((prodIdx + sizeIdx) % 18);

      // Deterministic 13-digit Indian GS1 (890) EAN barcode
      const hashDigits = Array.from(sku)
        .map((ch) => (ch.charCodeAt(0) % 10).toString())
        .join("")
        .padEnd(9, "0")
        .slice(0, 9);
      const body = `890${hashDigits}`;
      const checksum =
        (10 -
          (Array.from(body).reduce(
            (acc, d, i) => acc + Number(d) * (i % 2 === 0 ? 1 : 3),
            0
          ) %
            10)) %
        10;

      allSkus.push({
        sku,
        ean13: `${body}${checksum}`,
        productTitle: `${bp.brand} ${bp.title}`,
        brand: bp.brand,
        categorySlug: bp.categorySlug,
        referenceSite: bp.referenceSite,
        size,
        colorName: color.name,
        colorHex: color.hex,
        mrpInr,
        sellingPriceInr,
        teamBuyPriceInr,
        stockQty,
        stockBadge: getStockBadge(stockQty),
        primaryImageUrl: bp.primaryImageUrl,
        hoverImageUrl: bp.hoverImageUrl,
        express60Min: bp.express60Min,
        featureAddons: bp.featureAddons,
      });
    });
  });

  return allSkus;
}
