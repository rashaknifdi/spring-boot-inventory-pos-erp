window.Api = (() => {
  const baseUrl = "/api/v1";

  async function request(path, options = {}) {
    const response = await fetch(`${baseUrl}${path}`, {
      ...options,
      headers: {
        "Accept": "application/json",
        ...(options.body ? {"Content-Type": "application/json"} : {}),
        ...(options.headers || {})
      }
    });

    if (!response.ok) {
      let message = `تعذر إكمال الطلب (${response.status})`;
      try {
        const error = await response.json();
        message = error.message || error.error || message;
        if (error.fieldErrors) {
          const fields = Object.values(error.fieldErrors).join("، ");
          if (fields) message = `${message}: ${fields}`;
        }
      } catch (_) {}
      throw new Error(message);
    }

    if (response.status === 204) return null;
    return response.json();
  }

  return {
    getDashboard: () => request("/dashboard/summary"),
    getAlerts: () => request("/dashboard/alerts"),
    getProducts: () => request("/products"),
    getProduct: id => request(`/products/${id}`),
    createProduct: body => request("/products", {method: "POST", body: JSON.stringify(body)}),
    updateProduct: (id, body) => request(`/products/${id}`, {method: "PUT", body: JSON.stringify(body)}),
    deleteProduct: id => request(`/products/${id}`, {method: "DELETE"}),
    getParties: () => request("/parties"),
    createParty: body => request("/parties", {method: "POST", body: JSON.stringify(body)}),
    getInvoices: () => request("/invoices"),
    createInvoice: body => request("/invoices", {method: "POST", body: JSON.stringify(body)}),
    async exportReport() {
      const response = await fetch(`${baseUrl}/reports/export`);
      if (!response.ok) {
        throw new Error("تعذر تصدير التقرير");
      }
      const blob = await response.blob();
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = "sullam-report.csv";
      document.body.appendChild(link);
      link.click();
      link.remove();
      URL.revokeObjectURL(url);
    }
  };
})();
