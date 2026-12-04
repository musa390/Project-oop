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

test("dashboard combines analytics without a separate Analytics navigation item", () => {
  assert.match(page, /Analytics · Revenue overview/);
  assert.match(page, /Analytics · Order status/);
  assert.doesNotMatch(page, /items:\[\[\"Dashboard",LayoutDashboard\],\[\"Analytics"/);
});
