import { expect, test } from "@playwright/test";

test.describe("Slicko Web Storefront & Admin Live Sync E2E", () => {
  test("Demo Login -> Search Sneakers -> UK 9 -> Cart SLICKO10 -> UPI Checkout -> Admin Shipped -> Customer Tracking Sync", async ({
    page,
  }) => {
    // 1. Demo Login as Yuva Kishore
    await page.goto("/login");
    await page
      .getByRole("button", { name: /1-Click Demo Login \(Yuva Kishore\)/i })
      .click();
    await expect(page).toHaveURL(/\/account/);
    await expect(page.getByRole("heading", { name: /Yuva Kishore/i })).toBeVisible();

    // 2. Search Sneakers in /shop
    await page.goto("/shop");
    const searchInput = page.getByPlaceholder(/Live keyword search/i);
    await searchInput.fill("Nike Air Force 1");
    await expect(
      page.getByRole("link", { name: /Nike Air Force 1 '07/i }).first()
    ).toBeVisible();

    // 3. Open Product Detail and select UK 9 variant
    await page
      .getByRole("link", { name: /Nike Air Force 1 '07/i })
      .first()
      .click();
    await expect(page).toHaveURL(/\/products\/nike-air-force-1/);

    await page.getByRole("button", { name: /UK 9/i }).click();
    await page.getByRole("button", { name: /Add to Cart/i }).click();

    // 4. Open Cart & Apply SLICKO10 coupon
    await page.goto("/cart");
    await expect(page.getByText(/Your Shopping Cart/i)).toBeVisible();
    await page.getByRole("button", { name: "SLICKO10" }).click();
    await expect(page.getByText(/-₹250/)).toBeVisible();
    await expect(page.getByText(/GST \(18%\)/i)).toBeVisible();

    // 5. Proceed to Checkout & complete UPI Payment
    await page.getByRole("link", { name: /Proceed to Checkout/i }).click();
    await expect(page).toHaveURL(/\/checkout/);

    await expect(page.getByText(/Bengaluru Delivery Address/i)).toBeVisible();
    await page.getByRole("button", { name: /^Verify$/i }).click();
    await expect(page.getByText(/Verified UPI handle/i)).toBeVisible();

    await page.getByRole("button", { name: /Pay Now/i }).click();
    await expect(page).toHaveURL(/\/checkout\/success\/SLK\d+/);

    const orderBadgeText = await page.getByText(/Order ID: #SLK\d+/).innerText();
    const match = orderBadgeText.match(/#SLK\d+/);
    expect(match).not.toBeNull();
    const createdOrderNumber = match![0];

    // 6. Switch to Admin Dashboard via Top Utility Switcher
    await page.getByRole("link", { name: /Admin Dashboard/i }).click();
    await expect(page).toHaveURL(/\/admin/);
    await expect(page.getByText(/SLICKO ADMIN/i)).toBeVisible();

    // 7. Locate the newly created order and advance status dropdown to SHIPPED
    const statusSelect = page.getByLabel(
      `Update status for ${createdOrderNumber}`
    );
    await expect(statusSelect).toBeVisible();
    await statusSelect.selectOption("SHIPPED");
    await expect(statusSelect).toHaveValue("SHIPPED");

    // 8. Jump to Customer Track Order page and verify real-time 4-stage stepper sync
    const orderRow = page.locator("tr", { hasText: createdOrderNumber });
    await orderRow.getByRole("link", { name: /Track/i }).click();
    await expect(page).toHaveURL(
      new RegExp(`/account/orders/${createdOrderNumber.replace("#", "")}`)
    );
    await expect(
      page.getByRole("heading", { name: new RegExp(createdOrderNumber) })
    ).toBeVisible();
    await expect(page.getByText("SHIPPED", { exact: true }).first()).toBeVisible();
    await expect(
      page.getByText(/Dispatched via Courier Partner/i)
    ).toBeVisible();
  });
});
