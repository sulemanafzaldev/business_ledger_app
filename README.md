# Business Ledger

Business Ledger is an Android app for small businesses to manage inventory, purchases, sales, expenses, and reports. It uses Kotlin, XML layouts, MVVM, and a local Room database. Data stays on this device; there is no account or cloud sync.

## Features

- **Dashboard:** monthly sales, gross and net profit, today's sales, inventory counts, stock value, and a monthly chart
- **Products:** add, edit, delete, search, and filter by category or stock status
- **Categories:** organize products and search category records
- **Purchases:** record incoming stock; purchase records and stock updates are committed together
- **Sales:** record multiple products in one sale; sale rows and stock reductions are committed together
- **Expenses:** record and review expenses; expenses are included in net profit reports
- **Reports:** filter sales and expenses by date range, view best sellers, and review stock valuation

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| Architecture | MVVM with repositories and an application dependency container |
| UI | XML layouts, Material Components, Navigation Component, View Binding |
| Local storage | Room over SQLite |
| Charts | MPAndroidChart |

## Project structure

```text
app/src/main/java/com/bkuc/businessledger/
├── adapter/       RecyclerView adapters
├── data/          UI and business models
│   └── local/     Room entities, DAOs, database, and mappings
├── di/            Application dependency container and ViewModel factory
├── repo/          Local database repositories
├── ui/            Fragments, activities, and dialogs
├── utils/         Formatting, chart, and settings helpers
└── viewmodel/     Screen state and business presentation logic

app/src/main/res/  XML layouts, navigation, menus, themes, and drawables
gradle/            Wrapper and dependency version catalog
```

## Data storage

Room creates the `business_ledger.db` database in the app's private storage on first launch. Products, categories, sales, purchases, and expenses persist locally across app restarts. No network permission or remote-service setup is needed.

Uninstalling the app removes its local database. Export and device-to-device transfer are not currently implemented.

## Build

Open the project in Android Studio, sync Gradle, and run the `app` configuration.

## Roadmap

- Export reports to PDF or Excel
- Add barcode scanning
- Add optional encrypted backup and restore

## Author

Suleman Afzal
