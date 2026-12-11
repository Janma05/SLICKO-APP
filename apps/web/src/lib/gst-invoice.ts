import type { OrderRecord } from "@/lib/types";
import { formatInr } from "@/lib/utils";

const SELLER_GSTIN = "29AABCS9042K1Z5";
const SELLER_NAME = "Slicko Commerce Private Limited";
const SELLER_ADDRESS = "No. 42, 4th Block, Jayanagar, Bengaluru, Karnataka - 560041";

export function validateIndianGstin(gstin: string): {
  valid: boolean;
  isInterState: boolean;
  stateCode: string;
  message: string;
} {
  const normalized = gstin.trim().toUpperCase();
  if (!normalized) {
    return {
      valid: false,
      isInterState: false,
      stateCode: "",
      message: "Enter a 15-character GSTIN (e.g. 29AABCT1234F1Z2)",
    };
  }
  const pattern = /^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$/;
  if (!pattern.test(normalized)) {
    return {
      valid: false,
      isInterState: false,
      stateCode: normalized.slice(0, 2),
      message: "Invalid GSTIN format. Must be 15 alphanumeric characters (e.g. 29AABCT1234F1Z2).",
    };
  }
  const stateCode = normalized.slice(0, 2);
  const isInterState = stateCode !== "29";
  return {
    valid: true,
    isInterState,
    stateCode,
    message: isInterState
      ? `Verified Inter-State GSTIN (State ${stateCode}) · IGST 18% invoice`
      : "Verified Karnataka GSTIN (State 29) · CGST 9% + SGST 9% invoice",
  };
}

export function buildGstTaxInvoiceText(order: OrderRecord): string {
  const taxableBase = Math.max(
    0,
    order.subtotal -
      order.couponDiscount -
      (order.upiPrepaidBonus ?? 0) -
      (order.bankOfferDiscount ?? 0)
  );
  const isInterState =
    order.b2bGst?.isInterState ??
    (order.address.state.toLowerCase() !== "karnataka" &&
      !order.address.pinCode.startsWith("56"));

  const halfGst = Math.round(order.gstAmount / 2);
  const otherHalfGst = order.gstAmount - halfGst;

  const lines: string[] = [
    "================================================================",
    "                  TAX INVOICE (GST COMPLIANT)                   ",
    "================================================================",
    `Seller      : ${SELLER_NAME}`,
    `Seller GSTIN: ${SELLER_GSTIN} (State: Karnataka - 29)`,
    `Dispatch Hub: ${SELLER_ADDRESS}`,
    "----------------------------------------------------------------",
    `Invoice No  : INV-${order.orderNumber.replace("#", "")}`,
    `Order No    : ${order.orderNumber}`,
    `Order Date  : ${new Date(order.createdAt).toLocaleString("en-IN")}`,
    `Supply Type : ${order.b2bGst ? "B2B Tax Invoice (Input Tax Credit Eligible)" : "B2C Retail Tax Invoice"}`,
    `Place Supply: ${order.address.city}, ${order.address.state} (${order.address.pinCode})`,
    "----------------------------------------------------------------",
    `Buyer Name  : ${order.b2bGst?.companyName || order.customerName}`,
    `Contact     : ${order.customerName} | ${order.customerEmail} | ${order.address.phone}`,
    ...(order.b2bGst
      ? [`Buyer GSTIN : ${order.b2bGst.gstin} (${isInterState ? "Inter-State IGST" : "Intra-State CGST+SGST"})`]
      : []),
    `Ship To     : ${order.address.street}, ${order.address.locality}, ${order.address.city} - ${order.address.pinCode}`,
    "================================================================",
    "ITEMS (HSN/SAC 6404 / 8518)",
    "----------------------------------------------------------------",
    ...order.items.map(
      (item, idx) =>
        `${idx + 1}. ${item.productTitle} [${item.sku}]\n   Size: ${item.size} | Color: ${item.colorName} | Qty: ${item.quantity} x ${formatInr(item.unitPrice)} = ${formatInr(item.lineTotal)}`
    ),
    "================================================================",
    `Subtotal (Gross)        : ${formatInr(order.subtotal)}`,
    ...(order.couponDiscount > 0
      ? [`Coupon (${order.couponCode || "PROMO"})        : -${formatInr(order.couponDiscount)}`]
      : []),
    ...(order.upiPrepaidBonus && order.upiPrepaidBonus > 0
      ? [`UPI Prepaid Instant Off : -${formatInr(order.upiPrepaidBonus)}`]
      : []),
    ...(order.bankOfferDiscount && order.bankOfferDiscount > 0
      ? [`Bank Card Offer Off     : -${formatInr(order.bankOfferDiscount)}`]
      : []),
    `Taxable Value           : ${formatInr(taxableBase)}`,
    ...(isInterState
      ? [`IGST @ 18%              : ${formatInr(order.gstAmount)}`]
      : [
          `CGST @ 9%               : ${formatInr(halfGst)}`,
          `SGST @ 9%               : ${formatInr(otherHalfGst)}`,
        ]),
    `Delivery (${order.deliverySpeed})    : ${order.deliveryFee === 0 ? "FREE" : formatInr(order.deliveryFee)}`,
    ...(order.codFee > 0 ? [`COD Handling Fee        : ${formatInr(order.codFee)}`] : []),
    ...(order.slickoCashUsed && order.slickoCashUsed > 0
      ? [`Slicko Cash Applied     : -${formatInr(order.slickoCashUsed)}`]
      : []),
    "----------------------------------------------------------------",
    `TOTAL PAYABLE (INR)     : ${formatInr(order.grandTotal)}`,
    `Payment Mode            : ${order.paymentMethod}`,
    `Courier / AWB           : ${order.courierPartner} (${order.trackingNumber})`,
    "================================================================",
    "This is a computer-generated GST invoice. No physical signature required.",
  ];

  return lines.join("\n");
}

export function downloadGstTaxInvoice(order: OrderRecord): void {
  if (typeof window === "undefined") return;
  const content = buildGstTaxInvoiceText(order);
  const blob = new Blob([content], { type: "text/plain;charset=utf-8" });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = `Slicko-GST-Invoice-${order.orderNumber.replace("#", "")}.txt`;
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  URL.revokeObjectURL(url);
}
