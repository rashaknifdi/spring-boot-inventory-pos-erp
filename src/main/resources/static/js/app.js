(async function () {
  const $ = selector => document.querySelector(selector);
  const $$ = selector => document.querySelectorAll(selector);
  const state = {products: [], parties: [], invoices: [], alerts: [], dashboard: null, cart: []};

  const money = value => `${Number(value || 0).toLocaleString("ar-SA", {maximumFractionDigits: 2})} ر.س`;
  const stockStatus = product => product.stockQuantity === 0
    ? ["نافد", "status-out"]
    : product.stockQuantity <= product.minStockAlert
      ? ["منخفض", "status-low"]
      : ["متوفر", "status-good"];

  function toast(message, isError = false) {
    const toast = $("#toast");
    $("#toastMessage").textContent = message;
    toast.classList.toggle("error", isError);
    toast.classList.add("show");
    clearTimeout(toast._timer);
    toast._timer = setTimeout(() => toast.classList.remove("show"), 2600);
  }

  function navigate(view) {
    $$(".view").forEach(section => section.classList.toggle("active", section.id === view));
    $$(".nav-item").forEach(item => item.classList.toggle("active", item.dataset.view === view));
    $("#sidebar").classList.remove("open");
    $("#overlay").classList.remove("open");
  }

  function openModal(id) {
    $(id).classList.add("open");
  }

  function closeModal(id) {
    $(id).classList.remove("open");
  }

  function renderDashboard() {
    const summary = state.dashboard;
    if (!summary) return;
    const inventoryValue = state.products.reduce((sum, p) => sum + Number(p.price || 0) * Number(p.stockQuantity || 0), 0);
    $("#dashboardKpis").innerHTML = `
      <div class="kpi"><div class="kpi-label">إجمالي المبيعات</div><div class="kpi-value">${money(summary.totalRevenue)}</div></div>
      <div class="kpi"><div class="kpi-label">صافي الأرباح</div><div class="kpi-value">${money(summary.totalProfit)}</div></div>
      <div class="kpi"><div class="kpi-label">قيمة المخزون الحالي</div><div class="kpi-value">${money(inventoryValue)}</div></div>
      <div class="kpi"><div class="kpi-label">تنبيهات نفاد المخزون</div><div class="kpi-value">${summary.lowStockCount}</div></div>`;

    $("#salesChart").innerHTML = `
      <defs><linearGradient id="barFill" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2563eb"/><stop offset="1" stop-color="#93c5fd"/></linearGradient></defs>
      <line x1="50" y1="190" x2="650" y2="190" stroke="#e2e8f0"/>
      <rect x="150" y="${Math.max(35, 190 - Math.min(summary.totalRevenue, 100000) / 100000 * 145)}" width="150" height="${Math.min(145, Math.min(summary.totalRevenue, 100000) / 100000 * 145)}" rx="8" fill="url(#barFill)"/>
      <rect x="400" y="${Math.max(35, 190 - Math.min(summary.totalProfit, 100000) / 100000 * 145)}" width="150" height="${Math.min(145, Math.min(summary.totalProfit, 100000) / 100000 * 145)}" rx="8" fill="#059669"/>
      <text x="225" y="218" text-anchor="middle" fill="#64748b">إجمالي المبيعات</text>
      <text x="475" y="218" text-anchor="middle" fill="#64748b">صافي الأرباح</text>`;

    $("#lowStockRows").innerHTML = summary.lowStockProducts.length
      ? summary.lowStockProducts.map(p => {
          const [label, cls] = stockStatus(p);
          return `<tr><td>${p.name}</td><td>${p.stockQuantity}</td><td><span class="status-pill ${cls}">${label}</span></td></tr>`;
        }).join("")
      : `<tr><td colspan="3" class="empty">لا توجد تنبيهات مخزون</td></tr>`;
  }

  function renderAlerts() {
    $("#notificationBadge").textContent = state.alerts.length;
    $("#notificationBadge").style.display = state.alerts.length ? "grid" : "none";
    $("#notificationItems").innerHTML = state.alerts.length
      ? state.alerts.map(p => `<div class="notification-item"><span class="notification-dot"></span><div><strong>${p.name}</strong><small>${p.stockQuantity === 0 ? "المنتج نافد من المخزون" : `الكمية المتوفرة: ${p.stockQuantity} قطع`}</small></div></div>`).join("")
      : `<div class="empty">لا توجد تنبيهات حالية</div>`;
  }

  function renderProducts() {
    const search = $("#productSearch").value.trim();
    const category = $("#categoryFilter").value;
    const filtered = state.products.filter(p =>
      (!category || p.category === category)
      && (!search || p.name.includes(search) || p.sku.includes(search)));

    $("#inventoryRows").innerHTML = filtered.length
      ? filtered.map(p => {
          const [label, cls] = stockStatus(p);
          return `<tr><td>${p.sku}</td><td><strong>${p.name}</strong></td><td>${p.category}</td><td>${money(p.costPrice)}</td><td>${money(p.price)}</td><td>${p.stockQuantity}</td><td><span class="status-pill ${cls}">${label}</span></td><td><button class="btn btn-sm btn-secondary" data-edit-product="${p.id}">تعديل</button> <button class="btn btn-sm btn-danger" data-delete-product="${p.id}">حذف</button></td></tr>`;
        }).join("")
      : `<tr><td colspan="8" class="empty">لا توجد منتجات مطابقة</td></tr>`;

    const categories = [...new Set(state.products.map(p => p.category))];
    const current = $("#categoryFilter").value;
    $("#categoryFilter").innerHTML = `<option value="">كل الفئات</option>` + categories.map(c => `<option value="${c}" ${c === current ? "selected" : ""}>${c}</option>`).join("");
  }

  function renderPos() {
    const search = $("#posSearch").value.trim();
    $("#posProducts").innerHTML = state.products.filter(p =>
      (!search || p.name.includes(search) || p.sku.includes(search)))
      .map(p => `<button class="pos-product" data-sku="${p.sku}" ${p.stockQuantity === 0 ? "disabled" : ""}><small>${p.sku} · ${p.category}</small><strong>${p.name}</strong><span class="price">${money(p.price)}</span><span class="stock">متوفر: ${p.stockQuantity}</span></button>`).join("");

    const customerParties = state.parties.filter(p => p.type === "CUSTOMER");
    $("#customerSelect").innerHTML = `<option value="">عميل نقدي / بدون طرف</option>` + customerParties.map(p => `<option value="${p.id}">${p.name}</option>`).join("");
  }

  function renderCart() {
    $("#cartItems").innerHTML = state.cart.length
      ? state.cart.map(item => `<div class="cart-item"><div><strong>${item.name}</strong><br><small>${money(item.price)} × ${item.quantity}</small></div><div class="qty"><button data-cart-action="minus" data-product-id="${item.id}">−</button><b>${item.quantity}</b><button data-cart-action="plus" data-product-id="${item.id}">+</button><button data-cart-action="remove" data-product-id="${item.id}">×</button></div></div>`).join("")
      : `<div class="empty">أضف منتجات إلى الفاتورة</div>`;
    const subtotal = state.cart.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0);
    const vat = subtotal * 0.15;
    $("#subtotal").textContent = money(subtotal);
    $("#vat").textContent = money(vat);
    $("#grandTotal").textContent = money(subtotal + vat);
  }

  function renderInvoices() {
    const rows = state.invoices.map(i => `<tr><td>${i.invoiceNumber}</td><td>${i.party ? i.party.name : "عميل نقدي"}</td><td>${new Date(i.createdAt).toLocaleDateTimeString ? new Date(i.createdAt).toLocaleString("ar-SA") : i.createdAt}</td><td>${money(i.totalAmount)}</td><td>${i.paymentMethod === "CASH" ? "نقدي" : i.paymentMethod === "CARD" ? "بطاقة" : "آجل"}</td></tr>`).join("");
    $("#recentInvoices").innerHTML = rows || `<tr><td colspan="5" class="empty">لا توجد فواتير</td></tr>`;
    $("#reportInvoices").innerHTML = rows || `<tr><td colspan="5" class="empty">لا توجد فواتير</td></tr>`;
  }

  function renderParties() {
    $("#partyCards").innerHTML = state.parties.map(p => `<div class="card report-card"><h4>${p.name}</h4><p>${p.type === "CUSTOMER" ? "عميل" : "مورد"} — رصيد ${money(p.balance)}</p></div>`).join("");
    $("#partyRows").innerHTML = state.parties.map(p => `<tr><td>${p.name}</td><td>${p.type === "CUSTOMER" ? "عميل" : "مورد"}</td><td>${p.phone}</td><td>${money(p.balance)}</td></tr>`).join("") || `<tr><td colspan="4" class="empty">لا توجد أطراف مسجلة</td></tr>`;
  }

  async function refreshAll() {
    try {
      const [dashboard, alerts, products, parties, invoices] = await Promise.all([
        Api.getDashboard(), Api.getAlerts(), Api.getProducts(), Api.getParties(), Api.getInvoices()
      ]);
      state.dashboard = dashboard;
      state.alerts = alerts;
      state.products = products;
      state.parties = parties;
      state.invoices = invoices;
      renderDashboard();
      renderAlerts();
      renderProducts();
      renderPos();
      renderCart();
      renderInvoices();
      renderParties();
      $("#reportCards").innerHTML = `
        <div class="card report-card"><h4>إجمالي الإيرادات</h4><p>${money(dashboard.totalRevenue)}</p></div>
        <div class="card report-card"><h4>إجمالي الربح</h4><p>${money(dashboard.totalProfit)}</p></div>
        <div class="card report-card"><h4>تنبيهات المخزون</h4><p>${dashboard.lowStockCount} منتج</p></div>`;
    } catch (error) {
      toast(error.message, true);
    }
  }

  $$(".nav-item").forEach(item => item.addEventListener("click", () => navigate(item.dataset.view)));
  $$("[data-go]").forEach(button => button.addEventListener("click", () => navigate(button.dataset.go)));
  $("#menuBtn").addEventListener("click", () => { $("#sidebar").classList.toggle("open"); $("#overlay").classList.toggle("open"); });
  $("#overlay").addEventListener("click", () => { $("#sidebar").classList.remove("open"); $("#overlay").classList.remove("open"); });

  $("#notificationBell").addEventListener("click", event => {
    event.stopPropagation();
    $("#notificationPopover").classList.toggle("open");
  });
  $("#markNotificationsRead").addEventListener("click", () => {
    $("#notificationBadge").style.display = "none";
    $("#notificationPopover").classList.remove("open");
  });
  document.addEventListener("click", event => {
    if (!event.target.closest(".notification-wrap")) $("#notificationPopover").classList.remove("open");
  });

  $("#productSearch").addEventListener("input", renderProducts);
  $("#categoryFilter").addEventListener("change", renderProducts);
  $("#posSearch").addEventListener("input", renderPos);

  $("#posProducts").addEventListener("click", event => {
    const button = event.target.closest("[data-sku]");
    if (!button) return;
    const product = state.products.find(p => p.sku === button.dataset.sku);
    if (!product || product.stockQuantity === 0) return;
    const line = state.cart.find(item => item.id === product.id);
    if (line) {
      if (line.quantity < product.stockQuantity) line.quantity++;
      else toast("الكمية المطلوبة تتجاوز المخزون", true);
    } else {
      state.cart.push({id: product.id, name: product.name, price: product.price, quantity: 1});
    }
    renderCart();
  });

  $("#cartItems").addEventListener("click", event => {
    const button = event.target.closest("[data-cart-action]");
    if (!button) return;
    const id = Number(button.dataset.productId);
    const line = state.cart.find(item => item.id === id);
    if (!line) return;
    if (button.dataset.cartAction === "plus") line.quantity++;
    if (button.dataset.cartAction === "minus") line.quantity--;
    if (button.dataset.cartAction === "remove" || line.quantity <= 0) state.cart = state.cart.filter(item => item.id !== id);
    renderCart();
  });

  $("#saveInvoice").addEventListener("click", async () => {
    if (!state.cart.length) return toast("أضف منتجًا إلى الفاتورة أولًا", true);
    const partyId = $("#customerSelect").value ? Number($("#customerSelect").value) : null;
    const items = state.cart.map(item => ({productId: item.id, quantity: item.quantity}));
    try {
      await Api.createInvoice({partyId, paymentMethod: $("#paymentMethod").value, items});
      state.cart = [];
      await refreshAll();
      toast("تم إتمام البيع وحفظ الفاتورة بنجاح");
    } catch (error) {
      toast(error.message, true);
    }
  });

  $("#openProductModal").addEventListener("click", () => {
    $("#productForm").reset();
    $("#productForm").elements.id.value = "";
    $("#productModalTitle").textContent = "إضافة منتج جديد";
    openModal("#productModal");
  });

  $("#inventoryRows").addEventListener("click", async event => {
    const editButton = event.target.closest("[data-edit-product]");
    const deleteButton = event.target.closest("[data-delete-product]");
    if (editButton) {
      const product = state.products.find(p => p.id === Number(editButton.dataset.editProduct));
      if (!product) return;
      const form = $("#productForm");
      form.elements.id.value = product.id;
      form.elements.name.value = product.name;
      form.elements.sku.value = product.sku;
      form.elements.category.value = product.category;
      form.elements.stockQuantity.value = product.stockQuantity;
      form.elements.costPrice.value = product.costPrice;
      form.elements.price.value = product.price;
      form.elements.minStockAlert.value = product.minStockAlert;
      $("#productModalTitle").textContent = "تعديل المنتج";
      openModal("#productModal");
    }
    if (deleteButton) {
      if (!confirm("هل تريد حذف هذا المنتج؟")) return;
      try {
        await Api.deleteProduct(Number(deleteButton.dataset.deleteProduct));
        await refreshAll();
        toast("تم حذف المنتج بنجاح");
      } catch (error) {
        toast(error.message, true);
      }
    }
  });

  $("#productForm").addEventListener("submit", async event => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const body = {
      name: form.get("name"),
      sku: form.get("sku"),
      category: form.get("category"),
      stockQuantity: Number(form.get("stockQuantity")),
      costPrice: Number(form.get("costPrice")),
      price: Number(form.get("price")),
      minStockAlert: Number(form.get("minStockAlert"))
    };
    try {
      if (form.get("id")) await Api.updateProduct(Number(form.get("id")), body);
      else await Api.createProduct(body);
      closeModal("#productModal");
      await refreshAll();
      toast(form.get("id") ? "تم تعديل المنتج بنجاح" : "تمت إضافة المنتج بنجاح");
    } catch (error) {
      toast(error.message, true);
    }
  });

  $("#openPartyModal").addEventListener("click", () => {
    $("#partyForm").reset();
    openModal("#partyModal");
  });
  $("#partyForm").addEventListener("submit", async event => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const body = {
      name: form.get("name"),
      type: form.get("type"),
      phone: form.get("phone"),
      balance: Number(form.get("balance") || 0)
    };
    try {
      await Api.createParty(body);
      closeModal("#partyModal");
      await refreshAll();
      toast("تمت إضافة الطرف بنجاح");
    } catch (error) {
      toast(error.message, true);
    }
  });

  $$("[data-close]").forEach(button => button.addEventListener("click", () => closeModal(`#${button.dataset.close}`)));

  $("#exportReport").addEventListener("click", async () => {
    try {
      await Api.exportReport();
      toast("تم تصدير التقرير بنجاح");
    } catch (error) {
      toast(error.message, true);
    }
  });

  setInterval(() => {
    $("#liveTime").textContent = "متصل الآن · " + new Date().toLocaleTimeString("ar-SA", {hour:"2-digit", minute:"2-digit"});
  }, 60000);

  await refreshAll();
})();
