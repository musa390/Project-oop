export type MockProductItem = {
  id: string;
  name: string;
  category: string;
  collection: string;
  sku: string;
  price: number;
  stock: number;
  status: "Active" | "Draft" | "Archived";
  size: string;
  image?: string;
  description?: string;
  notes?: {
    top: string;
    heart: string;
    base: string;
  };
  variants?: Array<{
    size: '30ml' | '50ml' | '100ml';
    sku: string;
    price: number;
    stock: number;
  }>;
};

export const MOCK_PRODUCTS: MockProductItem[] = [
  {
    id: "LP-001",
    name: "Midnight Oud",
    category: "Eau de Parfum",
    collection: "Oud",
    sku: "LUX-MO-50",
    price: 3510,
    stock: 30,
    status: "Active",
    size: "50ml",
    description: "A deep, mysterious oud fragrance that unfolds like a moonlit night in the desert with saffron and rich agarwood.",
    notes: {
      top: "Saffron, Black Pepper, Bergamot",
      heart: "Agarwood (Oud), Rose, Incense",
      base: "Sandalwood, Musk, Amber, Vetiver"
    },
    variants: [
      { size: "30ml", sku: "LP-001-30ML", price: 2610, stock: 50 },
      { size: "50ml", sku: "LP-001-50ML", price: 3510, stock: 30 },
      { size: "100ml", sku: "LP-001-100ML", price: 4500, stock: 20 }
    ]
  },
  {
    id: "LP-002",
    name: "Rose Élégante",
    category: "Eau de Parfum",
    collection: "Floral",
    sku: "LUX-RE-50",
    price: 2960,
    stock: 30,
    status: "Active",
    size: "50ml",
    description: "An exquisite Bulgarian rose blooming at the heart of this sophisticated, romantic floral masterpiece.",
    notes: {
      top: "Lychee, Pink Pepper, Bergamot",
      heart: "Bulgarian Rose, Peony, Jasmine",
      base: "Cedarwood, White Musk, Sandalwood"
    },
    variants: [
      { size: "30ml", sku: "LP-002-30ML", price: 2200, stock: 50 },
      { size: "50ml", sku: "LP-002-50ML", price: 2960, stock: 30 },
      { size: "100ml", sku: "LP-002-100ML", price: 3800, stock: 20 }
    ]
  },
  {
    id: "LP-003",
    name: "Citrus Bloom",
    category: "Eau de Toilette",
    collection: "Citrus",
    sku: "LUX-CB-30",
    price: 1860,
    stock: 50,
    status: "Active",
    size: "30ml",
    description: "A burst of sunshine in a bottle with Sicilian lemon, grapefruit, and neroli over soft cedarwood.",
    notes: {
      top: "Sicilian Lemon, Grapefruit, Neroli",
      heart: "Orange Blossom, Jasmine, Green Tea",
      base: "Cedarwood, Vetiver, White Musk"
    },
    variants: [
      { size: "30ml", sku: "LP-003-30ML", price: 1860, stock: 50 },
      { size: "50ml", sku: "LP-003-50ML", price: 2500, stock: 30 },
      { size: "100ml", sku: "LP-003-100ML", price: 3200, stock: 20 }
    ]
  },
  {
    id: "LP-004",
    name: "Amber Noir",
    category: "Eau de Parfum",
    collection: "Amber",
    sku: "LUX-AN-50",
    price: 3280,
    stock: 30,
    status: "Active",
    size: "50ml",
    description: "A dark, sensual amber creation wrapping you in smoky resins, cardamom, and velvety tonka bean.",
    notes: {
      top: "Cardamom, Clove, Black Plum",
      heart: "Labdanum, Benzoin, Cistus",
      base: "Dark Amber, Patchouli, Tonka Bean"
    },
    variants: [
      { size: "30ml", sku: "LP-004-30ML", price: 2440, stock: 50 },
      { size: "50ml", sku: "LP-004-50ML", price: 3280, stock: 30 },
      { size: "100ml", sku: "LP-004-100ML", price: 4200, stock: 20 }
    ]
  },
  {
    id: "LP-005",
    name: "Fresh Aqua",
    category: "Eau de Toilette",
    collection: "Fresh",
    sku: "LUX-FA-50",
    price: 2730,
    stock: 30,
    status: "Active",
    size: "50ml",
    description: "Ocean-inspired freshness capturing sea salt, cool mint, aquatic accords, and ambergris.",
    notes: {
      top: "Sea Salt, Mint, Bergamot",
      heart: "Aquatic Accord, Water Lily, Cucumber",
      base: "Driftwood, Ambergris, Musk"
    },
    variants: [
      { size: "30ml", sku: "LP-005-30ML", price: 2030, stock: 50 },
      { size: "50ml", sku: "LP-005-50ML", price: 2730, stock: 30 },
      { size: "100ml", sku: "LP-005-100ML", price: 3500, stock: 20 }
    ]
  },
  {
    id: "LP-006",
    name: "Woody Cedar",
    category: "Eau de Parfum",
    collection: "Woody",
    sku: "LUX-WC-100",
    price: 3900,
    stock: 20,
    status: "Active",
    size: "100ml",
    description: "Noble Atlas cedarwood supported by pink pepper, juniper berry, vetiver, and smoky oakmoss.",
    notes: {
      top: "Pink Pepper, Juniper Berry, Bergamot",
      heart: "Atlas Cedarwood, Vetiver, Guaiac Wood",
      base: "Oakmoss, Musks, Labdanum"
    },
    variants: [
      { size: "30ml", sku: "LP-006-30ML", price: 2260, stock: 50 },
      { size: "50ml", sku: "LP-006-50ML", price: 3040, stock: 30 },
      { size: "100ml", sku: "LP-006-100ML", price: 3900, stock: 20 }
    ]
  },
  {
    id: "LP-007",
    name: "Lumière Blanc",
    category: "Eau de Parfum",
    collection: "Lumière",
    sku: "LUX-LB-50",
    price: 4060,
    stock: 30,
    status: "Active",
    size: "50ml",
    description: "A radiant, translucent floral evoking morning sun with white peach, aldehydes, magnolia, and iris.",
    notes: {
      top: "White Peach, Aldehydes, Bergamot",
      heart: "White Rose, Magnolia, Iris",
      base: "Sandalwood, White Musk, Cashmeran"
    },
    variants: [
      { size: "30ml", sku: "LP-007-30ML", price: 3020, stock: 50 },
      { size: "50ml", sku: "LP-007-50ML", price: 4060, stock: 30 },
      { size: "100ml", sku: "LP-007-100ML", price: 5200, stock: 20 }
    ]
  },
  {
    id: "LP-008",
    name: "Signature Gold",
    category: "Eau de Parfum",
    collection: "Signature",
    sku: "LUX-SG-100",
    price: 6000,
    stock: 20,
    status: "Active",
    size: "100ml",
    description: "The crown jewel of LUXE PERFUME: Taif rose, premium oud, saffron, golden amber, and Mysore sandalwood.",
    notes: {
      top: "Saffron, Blackcurrant, Oud Rose",
      heart: "Taif Rose, Agarwood, Jasmine Absolute",
      base: "Mysore Sandalwood, Golden Amber, Civet, Musk"
    },
    variants: [
      { size: "30ml", sku: "LP-008-30ML", price: 3480, stock: 50 },
      { size: "50ml", sku: "LP-008-50ML", price: 4680, stock: 30 },
      { size: "100ml", sku: "LP-008-100ML", price: 6000, stock: 20 }
    ]
  },
  {
    id: "LP-009",
    name: "Velvet Rose",
    category: "Eau de Parfum",
    collection: "Floral",
    sku: "LUX-VR-50",
    price: 3200,
    stock: 8,
    status: "Active",
    size: "50ml",
    description: "Opulent Damask rose and raspberry with modern patchouli and praline.",
    notes: {
      top: "Raspberry, Pink Pepper, Violet Leaf",
      heart: "Damask Rose, Turkish Rose, Violet",
      base: "Patchouli, Praline, Musks, Sandalwood"
    },
    variants: [
      { size: "30ml", sku: "LP-009-30ML", price: 2380, stock: 50 },
      { size: "50ml", sku: "LP-009-50ML", price: 3200, stock: 8 },
      { size: "100ml", sku: "LP-009-100ML", price: 4100, stock: 20 }
    ]
  },
  {
    id: "LP-010",
    name: "Ocean Breeze",
    category: "Eau de Toilette",
    collection: "Fresh",
    sku: "LUX-OB-30",
    price: 1910,
    stock: 50,
    status: "Active",
    size: "30ml",
    description: "Carefree summer radiance with citrus mist, sea spray, white petals, and warm driftwood.",
    notes: {
      top: "Citrus, Marine Accord, Sea Spray",
      heart: "Sea Salt, White Flowers, Coconut Water",
      base: "Driftwood, Sandalwood, Musks"
    },
    variants: [
      { size: "30ml", sku: "LP-010-30ML", price: 1910, stock: 50 },
      { size: "50ml", sku: "LP-010-50ML", price: 2570, stock: 30 },
      { size: "100ml", sku: "LP-010-100ML", price: 3300, stock: 20 }
    ]
  },
  {
    id: "LP-011",
    name: "Dark Amber",
    category: "Eau de Parfum",
    collection: "Amber",
    sku: "LUX-DA-100",
    price: 4600,
    stock: 5,
    status: "Active",
    size: "100ml",
    description: "Hypnotic, dark amber enriched with smoky frankincense, benzoin resin, and rich castoreum.",
    notes: {
      top: "Smoky Incense, Dark Resins, Black Pepper",
      heart: "Labdanum, Myrrh, Smoked Woods",
      base: "Castoreum, Benzoin, Dark Musk, Oakmoss"
    },
    variants: [
      { size: "30ml", sku: "LP-011-30ML", price: 2670, stock: 50 },
      { size: "50ml", sku: "LP-011-50ML", price: 3590, stock: 30 },
      { size: "100ml", sku: "LP-011-100ML", price: 4600, stock: 5 }
    ]
  },
  {
    id: "LP-012",
    name: "Persian Oud",
    category: "Eau de Parfum",
    collection: "Oud",
    sku: "LUX-PO-100",
    price: 5500,
    stock: 20,
    status: "Active",
    size: "100ml",
    description: "Majestic Persian agarwood echoing ancient spice caravans with saffron, frankincense, and Turkish rose.",
    notes: {
      top: "Saffron, Rose, Cardamom, Cinnamon",
      heart: "Persian Agarwood, Turkish Rose, Frankincense",
      base: "Sandalwood, Amber, Musks, Labdanum"
    },
    variants: [
      { size: "30ml", sku: "LP-012-30ML", price: 3190, stock: 50 },
      { size: "50ml", sku: "LP-012-50ML", price: 4290, stock: 30 },
      { size: "100ml", sku: "LP-012-100ML", price: 5500, stock: 20 }
    ]
  }
];

export const MOCK_ORDERS = [
  { id: "#LX-2048", customer: "Nusrat Jahan", email: "nusrat@example.com", phone: "+880 1711-234567", address: "House 14, Road 7, Banani, Dhaka", date: "22 Nov 2026", total: 8450, status: "Processing", method: "bKash Demo", txnId: "BK-9X82K19", items: [{ name: "Midnight Oud", variant: "50ml", qty: 2, price: 3510 }, { name: "Citrus Bloom", variant: "30ml", qty: 1, price: 1860 }] },
  { id: "#LX-2047", customer: "Arif Rahman", email: "arif@example.com", phone: "+880 1819-345678", address: "Apartment 4B, Concord Tower, Gulshan-2, Dhaka", date: "22 Nov 2026", total: 4850, status: "Pending", method: "Cash on Delivery", txnId: "COD-2047", items: [{ name: "Rose Élégante", variant: "50ml", qty: 1, price: 2960 }, { name: "Citrus Bloom", variant: "30ml", qty: 1, price: 1860 }] },
  { id: "#LX-2046", customer: "Maliha Ahmed", email: "maliha@example.com", phone: "+880 1912-456789", address: "Plot 88, Block D, Bashundhara R/A, Dhaka", date: "21 Nov 2026", total: 11200, status: "Shipped", method: "Nagad Demo", txnId: "NG-4M18L02", items: [{ name: "Signature Gold", variant: "100ml", qty: 1, price: 6000 }, { name: "Lumière Blanc", variant: "50ml", qty: 1, price: 4060 }] },
  { id: "#LX-2045", customer: "Tanvir Hasan", email: "tanvir@example.com", phone: "+880 1610-567890", address: "House 23, Sector 4, Uttara, Dhaka", date: "21 Nov 2026", total: 3950, status: "Delivered", method: "Cash on Delivery", txnId: "COD-2045", items: [{ name: "Woody Cedar", variant: "100ml", qty: 1, price: 3900 }] },
  { id: "#LX-2044", customer: "Sadia Islam", email: "sadia@example.com", phone: "+880 1715-678901", address: "Flat 6A, Dhanmondi 9/A, Dhaka", date: "20 Nov 2026", total: 6900, status: "Delivered", method: "bKash Demo", txnId: "BK-7P34R88", items: [{ name: "Amber Noir", variant: "50ml", qty: 1, price: 3280 }, { name: "Ocean Breeze", variant: "30ml", qty: 1, price: 1910 }] },
  { id: "#LX-2043", customer: "Farhan Karim", email: "farhan@example.com", phone: "+880 1812-789012", address: "Suite 12, Lake View Tower, Mirpur DOHS, Dhaka", date: "19 Nov 2026", total: 5500, status: "Confirmed", method: "bKash Demo", txnId: "BK-3K49W11", items: [{ name: "Persian Oud", variant: "100ml", qty: 1, price: 5500 }] },
  { id: "#LX-2042", customer: "Raisa Chowdhury", email: "raisa@example.com", phone: "+880 1913-890123", address: "House 5, Road 11, Baridhara Diplomatic Zone, Dhaka", date: "19 Nov 2026", total: 9600, status: "Out for Delivery", method: "Nagad Demo", txnId: "NG-8V21N90", items: [{ name: "Signature Gold", variant: "100ml", qty: 1, price: 6000 }, { name: "Fresh Aqua", variant: "50ml", qty: 1, price: 2730 }] },
  { id: "#LX-2041", customer: "Nabil Mahmud", email: "nabil@example.com", phone: "+880 1511-901234", address: "House 31, Shantinagar, Dhaka", date: "18 Nov 2026", total: 3500, status: "Cancelled", method: "Cash on Delivery", txnId: "COD-2041", items: [{ name: "Fresh Aqua", variant: "100ml", qty: 1, price: 3500 }] }
];
