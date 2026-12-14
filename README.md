# Sullam ERP Backend

Spring Boot 3 backend for the Sullam ERP inventory and POS prototype.

## Run

```powershell
cd C:\Users\rasha\sullam-erp-backend
mvn spring-boot:run
```

The application uses a local H2 file database at `./data/sullam-erp`. Initial Arabic products,
customers, and suppliers are inserted only when all core tables are empty.

## Main endpoints

- `GET /api/products`
- `GET /api/products/low-stock`
- `POST /api/products`
- `GET /api/parties`
- `POST /api/parties`
- `GET /api/invoices`
- `POST /api/invoices`
- `GET /api/dashboard/summary`
