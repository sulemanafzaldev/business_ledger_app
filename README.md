# Business Ledger

A mobile app for small businesses to manage products, purchases, sales and profit reports in one place. Built with Kotlin, MVVM and Supabase.

## Features

- **Home dashboard:** monthly sales, gross profit, net profit, today's sales, products, categories, units in stock and stock value
- **Products:** add, edit, delete, search and filter by stock status (In stock / Low stock / Out of stock)
- **Purchases:** record incoming stock, stock increases automatically
- **Sales:** record sales with live total and profit, stock decreases automatically
- **Reports:** Today / This week / This month / Previous month, monthly performance chart, best sellers and stock valuation

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| Architecture | MVVM (View, ViewModel, Repository) |
| UI | XML layouts, Material Design 3, Navigation Component |
| Backend | Supabase (PostgreSQL) |
| Charts | MPAndroidChart |

## Project structure

```
com.bkuc.businessledger
├── data        # Supabase client, models, repositories
├── ui          # Fragments, ViewModels, adapters
│   └── dialog  # New sale / Add purchase dialogs
└── MainActivity.kt
```

## Setup

1. Clone the repository and open it in Android Studio.
2. Create a project on [Supabase](https://supabase.com) and run the SQL for the `products`, `sales`, `purchases` and `expenses` tables and the `complete_sale` and `add_purchase` functions.
3. Open `SupabaseProvider.kt` and set your own values:
   ```kotlin
   supabaseUrl = "https://YOUR_PROJECT.supabase.co"
   supabaseKey = "YOUR_ANON_KEY"
   ```
4. Sync Gradle and run the app.

> Only use the public **anon / publishable** key in the app. Never put the `service_role` key in the code.

## Roadmap

- Add expenses screen
- User login with Supabase Auth
- Export reports to PDF / Excel
- Barcode scanning
- Offline mode

## Author

Suleman Afzal
