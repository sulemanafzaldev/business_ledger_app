# Business Ledger

Business Ledger is an Android app for small businesses to manage inventory, purchases, sales, and reports. It is built with Kotlin, XML layouts, MVVM, and Supabase.

## Features

- **Dashboard:** monthly sales, gross and net profit, today's sales, inventory counts, stock value, and a monthly chart
- **Products:** add, edit, delete, search, and filter by category or stock status
- **Purchases:** record incoming stock and update inventory
- **Sales:** record sales with totals and profit; stock is updated by the Supabase sale function
- **Reports:** filter sales and expenses by date range, view best sellers, and review stock valuation
- **Authentication:** sign up, sign in, password updates, and sign out with Supabase Auth
- **Expenses:** record and review expenses; expenses are included in net profit reports

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| Architecture | MVVM with repositories and a small application dependency container |
| UI | XML layouts, Material Components, Navigation Component, View Binding |
| Backend | Supabase Auth and PostgreSQL/PostgREST |
| Charts | MPAndroidChart |

## Project structure

```text
app/src/main/java/com/bkuc/businessledger/
├── adapter/       RecyclerView adapters
├── data/          Supabase client configuration and serializable models
├── di/            Application dependency container and ViewModel factory
├── repo/          Supabase-backed repositories
├── ui/            Fragments, activities, authentication, and dialogs
├── utils/         Formatting, chart, and settings helpers
└── viewmodel/     Screen state and business presentation logic

app/src/main/res/  XML layouts, navigation, menus, themes, and drawables
app/src/test/      Local unit tests
app/src/androidTest/ Instrumented Android tests
gradle/            Wrapper and dependency version catalog
```

## Supabase setup

1. Open the project in Android Studio and let Gradle sync.
2. Create a Supabase project and configure the `products`, `sales`, `purchases`, and `expenses` tables plus the `complete_sale` and `add_purchase` database functions. The SQL schema is managed separately and is not included in this repository.
3. Add your project URL and **publishable** key to the root `local.properties` file (which is ignored by Git):

   ```properties
   supabase.url=https://YOUR_PROJECT.supabase.co
   supabase.publishableKey=YOUR_SUPABASE_PUBLISHABLE_KEY
   ```

   For CI, set the `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` environment variables, or pass them as Gradle project properties. These take precedence over `local.properties`.
4. Build and run the `app` configuration.

The app only needs a Supabase publishable/anon key. Never use a `service_role` key in a mobile app. The URL and publishable key are compiled into the app and should be treated as public client configuration; secure access with Supabase Row Level Security policies.

## Roadmap

- Export reports to PDF or Excel
- Add barcode scanning
- Add offline support

## Author

Suleman Afzal
