const { randomUUID } = require("node:crypto");

const firstNames = ["Anna", "Bartek", "Celina", "Dawid", "Emilia", "Filip", "Gabriela", "Hubert", "Iga", "Jan", "Karolina", "Leon"];
const lastNames = ["Kowalska", "Nowak", "Wiśniewski", "Wójcik", "Kamińska", "Lewandowski", "Zielińska", "Szymański"];
const catalog = [
  { category: "electronics", item: "Wireless headphones", minPrice: 120, maxPrice: 490 },
  { category: "electronics", item: "Mechanical keyboard", minPrice: 180, maxPrice: 640 },
  { category: "books", item: "Programming book", minPrice: 45, maxPrice: 120 },
  { category: "office", item: "Office chair", minPrice: 320, maxPrice: 980 },
  { category: "home", item: "Coffee machine", minPrice: 250, maxPrice: 870 },
  { category: "sports", item: "Fitness tracker", minPrice: 150, maxPrice: 520 },
  { category: "gaming", item: "Gaming mouse", minPrice: 90, maxPrice: 320 },
  { category: "fashion", item: "Running shoes", minPrice: 200, maxPrice: 550 }
];

function randomInt(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

function randomFloat(min, max) {
  return Number((Math.random() * (max - min) + min).toFixed(2));
}

function pick(list) {
  return list[randomInt(0, list.length - 1)];
}

function randomDateWithinLastDays(days) {
  const now = Date.now();
  const offset = randomInt(0, days * 24 * 60 * 60 * 1000);
  return new Date(now - offset).toISOString();
}

function createCustomer(index) {
  const firstName = pick(firstNames);
  const lastName = pick(lastNames);
  const slug = `${firstName}.${lastName}.${index}`.toLowerCase();
  return {
	customerId: `cust-${randomUUID()}`,
	name: `${firstName} ${lastName}`,
	email: `${slug}@example.com`
  };
}

function createOrder(customer) {
  const product = pick(catalog);
  const quantity = randomInt(1, 4);
  const unitPrice = randomFloat(product.minPrice, product.maxPrice);
  const totalAmount = Number((quantity * unitPrice).toFixed(2));
  return {
	orderId: `ord-${randomUUID()}`,
	customerId: customer.customerId,
	customerName: customer.name,
	customerEmail: customer.email,
	category: product.category,
	description: product.item,
	quantity,
	unitPrice,
	totalAmount,
	orderedAt: randomDateWithinLastDays(30)
  };
}

function generateDataset(options = {}) {
  const customerCount = options.customerCount ?? 12;
  const minOrdersPerCustomer = options.minOrdersPerCustomer ?? 3;
  const maxOrdersPerCustomer = options.maxOrdersPerCustomer ?? 7;

  const customers = Array.from({ length: customerCount }, (_, index) => createCustomer(index + 1));
  const orders = customers
	.flatMap((customer) => {
	  const ordersCount = randomInt(minOrdersPerCustomer, maxOrdersPerCustomer);
	  return Array.from({ length: ordersCount }, () => createOrder(customer));
	})
	.sort((left, right) => left.orderedAt.localeCompare(right.orderedAt));

  return {
	generatedAt: new Date().toISOString(),
	customerCount: customers.length,
	orderCount: orders.length,
	customers,
	orders
  };
}

module.exports = {
  generateDataset
};

