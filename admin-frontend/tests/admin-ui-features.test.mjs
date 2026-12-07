import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";

const page = readFileSync(new URL("../src/app/page.tsx", import.meta.url), "utf8");

test("product form supports validated image upload, preview, and removal", () => {
  assert.match(page, /type=\"file\" accept=\"image\/jpeg,image\/png,image\/webp\"/);
  assert.match(page, /product-image-preview/);
  assert.match(page, /Remove image/);
  assert.match(page, /1\.5\*1024\*1024/);
});

test("product descriptions are saved from the admin form and shown in the storefront", () => {
  const customerStore = readFileSync(new URL("../../customer-frontend/src/components/store.tsx", import.meta.url), "utf8");
  assert.match(page, /<textarea rows=\{5\} value=\{form\.description\}/);
  assert.match(page, /description:form\.description\.trim\(\)/);
  assert.match(customerStore, /description:p\.description\|\|""/);
  assert.match(customerStore, /<p>\{p\.description\}<\/p>/);
});

test("dashboard combines analytics without a separate Analytics navigation item", () => {
  assert.match(page, /Analytics · Revenue overview/);
  assert.match(page, /Analytics · Order status/);
  assert.doesNotMatch(page, /items:\[\[\"Dashboard",LayoutDashboard\],\[\"Analytics"/);
});
