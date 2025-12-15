const express = require('express');
const jwt = require('jsonwebtoken');
const bcrypt = require('bcryptjs');
const { v4: uuidv4 } = require('uuid');
const cors = require('cors');

const app = express();
app.use(express.json());
app.use(cors());

const PORT = process.env.PORT || 3000;
const JWT_SECRET = process.env.JWT_SECRET || 'test-secret-key';

// ============================================================================
// IN-MEMORY DATABASE
// ============================================================================
const db = {
  users: [
    {
      id: '1',
      email: 'admin@test.com',
      password: bcrypt.hashSync('admin123', 10),
      name: 'Admin User',
      role: 'admin',
      createdAt: new Date().toISOString()
    },
    {
      id: '2',
      email: 'user@test.com',
      password: bcrypt.hashSync('user123', 10),
      name: 'Regular User',
      role: 'user',
      createdAt: new Date().toISOString()
    }
  ],
  products: [
    { id: '1', name: 'Laptop', price: 999.99, stock: 50, category: 'electronics' },
    { id: '2', name: 'Mouse', price: 29.99, stock: 200, category: 'electronics' },
    { id: '3', name: 'Desk Chair', price: 249.99, stock: 30, category: 'furniture' }
  ],
  orders: []
};

// ============================================================================
// MIDDLEWARE
// ============================================================================
const authenticate = (req, res, next) => {
  const authHeader = req.headers.authorization;
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Unauthorized', message: 'Token required' });
  }

  const token = authHeader.split(' ')[1];
  try {
    const decoded = jwt.verify(token, JWT_SECRET);
    req.user = decoded;
    next();
  } catch (err) {
    return res.status(401).json({ error: 'Unauthorized', message: 'Invalid token' });
  }
};

const requireAdmin = (req, res, next) => {
  if (req.user.role !== 'admin') {
    return res.status(403).json({ error: 'Forbidden', message: 'Admin access required' });
  }
  next();
};

// ============================================================================
// AUTH ENDPOINTS
// ============================================================================
app.post('/api/auth/register', async (req, res) => {
  const { email, password, name } = req.body;

  if (!email || !password || !name) {
    return res.status(400).json({ error: 'Bad Request', message: 'Email, password and name are required' });
  }

  if (db.users.find(u => u.email === email)) {
    return res.status(409).json({ error: 'Conflict', message: 'Email already exists' });
  }

  const user = {
    id: uuidv4(),
    email,
    password: bcrypt.hashSync(password, 10),
    name,
    role: 'user',
    createdAt: new Date().toISOString()
  };

  db.users.push(user);

  const token = jwt.sign({ id: user.id, email: user.email, role: user.role }, JWT_SECRET, { expiresIn: '1h' });

  res.status(201).json({
    user: { id: user.id, email: user.email, name: user.name, role: user.role },
    token
  });
});

app.post('/api/auth/login', async (req, res) => {
  const { email, password } = req.body;

  if (!email || !password) {
    return res.status(400).json({ error: 'Bad Request', message: 'Email and password are required' });
  }

  const user = db.users.find(u => u.email === email);
  if (!user || !bcrypt.compareSync(password, user.password)) {
    return res.status(401).json({ error: 'Unauthorized', message: 'Invalid credentials' });
  }

  const token = jwt.sign({ id: user.id, email: user.email, role: user.role }, JWT_SECRET, { expiresIn: '1h' });

  res.json({
    user: { id: user.id, email: user.email, name: user.name, role: user.role },
    token
  });
});

// ============================================================================
// USERS ENDPOINTS
// ============================================================================
app.get('/api/users', authenticate, requireAdmin, (req, res) => {
  const users = db.users.map(({ password, ...user }) => user);
  res.json({ data: users, total: users.length });
});

app.get('/api/users/:id', authenticate, (req, res) => {
  const user = db.users.find(u => u.id === req.params.id);
  if (!user) {
    return res.status(404).json({ error: 'Not Found', message: 'User not found' });
  }

  // Users can only see their own profile unless admin
  if (req.user.role !== 'admin' && req.user.id !== user.id) {
    return res.status(403).json({ error: 'Forbidden', message: 'Access denied' });
  }

  const { password, ...userData } = user;
  res.json(userData);
});

app.put('/api/users/:id', authenticate, (req, res) => {
  const userIndex = db.users.findIndex(u => u.id === req.params.id);
  if (userIndex === -1) {
    return res.status(404).json({ error: 'Not Found', message: 'User not found' });
  }

  // Users can only update their own profile unless admin
  if (req.user.role !== 'admin' && req.user.id !== req.params.id) {
    return res.status(403).json({ error: 'Forbidden', message: 'Access denied' });
  }

  const { name, email } = req.body;
  if (name) db.users[userIndex].name = name;
  if (email) db.users[userIndex].email = email;

  const { password, ...userData } = db.users[userIndex];
  res.json(userData);
});

app.delete('/api/users/:id', authenticate, requireAdmin, (req, res) => {
  const userIndex = db.users.findIndex(u => u.id === req.params.id);
  if (userIndex === -1) {
    return res.status(404).json({ error: 'Not Found', message: 'User not found' });
  }

  db.users.splice(userIndex, 1);
  res.status(204).send();
});

// ============================================================================
// PRODUCTS ENDPOINTS
// ============================================================================
app.get('/api/products', (req, res) => {
  let products = [...db.products];

  // Filter by category
  if (req.query.category) {
    products = products.filter(p => p.category === req.query.category);
  }

  // Filter by price range
  if (req.query.minPrice) {
    products = products.filter(p => p.price >= parseFloat(req.query.minPrice));
  }
  if (req.query.maxPrice) {
    products = products.filter(p => p.price <= parseFloat(req.query.maxPrice));
  }

  // Search by name
  if (req.query.search) {
    products = products.filter(p =>
      p.name.toLowerCase().includes(req.query.search.toLowerCase())
    );
  }

  // Pagination
  const page = parseInt(req.query.page) || 1;
  const limit = parseInt(req.query.limit) || 10;
  const startIndex = (page - 1) * limit;
  const endIndex = startIndex + limit;
  const paginatedProducts = products.slice(startIndex, endIndex);

  res.json({
    data: paginatedProducts,
    pagination: {
      page,
      limit,
      total: products.length,
      totalPages: Math.ceil(products.length / limit)
    }
  });
});

app.get('/api/products/:id', (req, res) => {
  const product = db.products.find(p => p.id === req.params.id);
  if (!product) {
    return res.status(404).json({ error: 'Not Found', message: 'Product not found' });
  }
  res.json(product);
});

app.post('/api/products', authenticate, requireAdmin, (req, res) => {
  const { name, price, stock, category } = req.body;

  if (!name || price === undefined || stock === undefined || !category) {
    return res.status(400).json({
      error: 'Bad Request',
      message: 'Name, price, stock and category are required'
    });
  }

  const product = {
    id: uuidv4(),
    name,
    price: parseFloat(price),
    stock: parseInt(stock),
    category
  };

  db.products.push(product);
  res.status(201).json(product);
});

app.put('/api/products/:id', authenticate, requireAdmin, (req, res) => {
  const productIndex = db.products.findIndex(p => p.id === req.params.id);
  if (productIndex === -1) {
    return res.status(404).json({ error: 'Not Found', message: 'Product not found' });
  }

  const { name, price, stock, category } = req.body;
  if (name) db.products[productIndex].name = name;
  if (price !== undefined) db.products[productIndex].price = parseFloat(price);
  if (stock !== undefined) db.products[productIndex].stock = parseInt(stock);
  if (category) db.products[productIndex].category = category;

  res.json(db.products[productIndex]);
});

app.delete('/api/products/:id', authenticate, requireAdmin, (req, res) => {
  const productIndex = db.products.findIndex(p => p.id === req.params.id);
  if (productIndex === -1) {
    return res.status(404).json({ error: 'Not Found', message: 'Product not found' });
  }

  db.products.splice(productIndex, 1);
  res.status(204).send();
});

// ============================================================================
// ORDERS ENDPOINTS
// ============================================================================
app.get('/api/orders', authenticate, (req, res) => {
  let orders = req.user.role === 'admin'
    ? [...db.orders]
    : db.orders.filter(o => o.userId === req.user.id);

  // Filter by status
  if (req.query.status) {
    orders = orders.filter(o => o.status === req.query.status);
  }

  res.json({ data: orders, total: orders.length });
});

app.get('/api/orders/:id', authenticate, (req, res) => {
  const order = db.orders.find(o => o.id === req.params.id);
  if (!order) {
    return res.status(404).json({ error: 'Not Found', message: 'Order not found' });
  }

  // Users can only see their own orders unless admin
  if (req.user.role !== 'admin' && order.userId !== req.user.id) {
    return res.status(403).json({ error: 'Forbidden', message: 'Access denied' });
  }

  res.json(order);
});

app.post('/api/orders', authenticate, (req, res) => {
  const { items } = req.body;

  if (!items || !Array.isArray(items) || items.length === 0) {
    return res.status(400).json({
      error: 'Bad Request',
      message: 'Items array is required and cannot be empty'
    });
  }

  // Validate items and calculate total
  let total = 0;
  const orderItems = [];

  for (const item of items) {
    const product = db.products.find(p => p.id === item.productId);
    if (!product) {
      return res.status(400).json({
        error: 'Bad Request',
        message: `Product ${item.productId} not found`
      });
    }

    if (product.stock < item.quantity) {
      return res.status(400).json({
        error: 'Bad Request',
        message: `Insufficient stock for ${product.name}`
      });
    }

    // Update stock
    product.stock -= item.quantity;

    const itemTotal = product.price * item.quantity;
    total += itemTotal;

    orderItems.push({
      productId: product.id,
      productName: product.name,
      quantity: item.quantity,
      unitPrice: product.price,
      total: itemTotal
    });
  }

  const order = {
    id: uuidv4(),
    userId: req.user.id,
    items: orderItems,
    total: Math.round(total * 100) / 100,
    status: 'pending',
    createdAt: new Date().toISOString()
  };

  db.orders.push(order);
  res.status(201).json(order);
});

app.patch('/api/orders/:id/status', authenticate, requireAdmin, (req, res) => {
  const order = db.orders.find(o => o.id === req.params.id);
  if (!order) {
    return res.status(404).json({ error: 'Not Found', message: 'Order not found' });
  }

  const { status } = req.body;
  const validStatuses = ['pending', 'confirmed', 'shipped', 'delivered', 'cancelled'];

  if (!status || !validStatuses.includes(status)) {
    return res.status(400).json({
      error: 'Bad Request',
      message: `Status must be one of: ${validStatuses.join(', ')}`
    });
  }

  order.status = status;
  order.updatedAt = new Date().toISOString();

  res.json(order);
});

app.delete('/api/orders/:id', authenticate, (req, res) => {
  const orderIndex = db.orders.findIndex(o => o.id === req.params.id);
  if (orderIndex === -1) {
    return res.status(404).json({ error: 'Not Found', message: 'Order not found' });
  }

  const order = db.orders[orderIndex];

  // Users can only cancel their own orders unless admin
  if (req.user.role !== 'admin' && order.userId !== req.user.id) {
    return res.status(403).json({ error: 'Forbidden', message: 'Access denied' });
  }

  // Only pending orders can be deleted
  if (order.status !== 'pending') {
    return res.status(400).json({
      error: 'Bad Request',
      message: 'Only pending orders can be cancelled'
    });
  }

  // Restore stock
  for (const item of order.items) {
    const product = db.products.find(p => p.id === item.productId);
    if (product) {
      product.stock += item.quantity;
    }
  }

  db.orders.splice(orderIndex, 1);
  res.status(204).send();
});

// ============================================================================
// HEALTH CHECK
// ============================================================================
app.get('/api/health', (req, res) => {
  res.json({ status: 'ok', timestamp: new Date().toISOString() });
});

// ============================================================================
// ERROR HANDLER
// ============================================================================
app.use((err, req, res, next) => {
  console.error(err.stack);
  res.status(500).json({ error: 'Internal Server Error', message: 'Something went wrong' });
});

// ============================================================================
// START SERVER
// ============================================================================
app.listen(PORT, () => {
  console.log(`API running on http://localhost:${PORT}`);
  console.log('Test credentials:');
  console.log('  Admin: admin@test.com / admin123');
  console.log('  User:  user@test.com / user123');
});
