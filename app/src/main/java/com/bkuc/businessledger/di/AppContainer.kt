package com.bkuc.businessledger.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.bkuc.businessledger.data.SupabaseProvider
import com.bkuc.businessledger.repo.AuthRepository
import com.bkuc.businessledger.repo.CategoriesRepository
import com.bkuc.businessledger.repo.DashboardRepository
import com.bkuc.businessledger.repo.ExpensesRepository
import com.bkuc.businessledger.repo.ProductDetailRepository
import com.bkuc.businessledger.repo.ProductsRepository
import com.bkuc.businessledger.repo.PurchasesRepository
import com.bkuc.businessledger.repo.SalesRepository
import com.bkuc.businessledger.viewmodel.AuthViewModel
import com.bkuc.businessledger.viewmodel.CategoriesViewModel
import com.bkuc.businessledger.viewmodel.ExpensesViewModel
import com.bkuc.businessledger.viewmodel.HomeViewModel
import com.bkuc.businessledger.viewmodel.MainViewModel
import com.bkuc.businessledger.viewmodel.NewSaleViewModel
import com.bkuc.businessledger.viewmodel.ProductDetailViewModel
import com.bkuc.businessledger.viewmodel.ProductsViewModel
import com.bkuc.businessledger.viewmodel.PurchasesViewModel
import com.bkuc.businessledger.viewmodel.ReportsViewModel
import com.bkuc.businessledger.viewmodel.SalesViewModel
import com.bkuc.businessledger.viewmodel.SettingsViewModel
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest

class AppContainer {
    private val supabaseClient = SupabaseProvider.client
    private val postgrest = supabaseClient.postgrest

    val authRepository = AuthRepository(supabaseClient.auth)
    val categoriesRepository = CategoriesRepository(postgrest)
    val dashboardRepository = DashboardRepository(postgrest)
    val expensesRepository = ExpensesRepository(postgrest)
    val productDetailRepository = ProductDetailRepository(postgrest)
    val productsRepository = ProductsRepository(postgrest)
    val purchasesRepository = PurchasesRepository(postgrest)
    val salesRepository = SalesRepository(postgrest)

    val viewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val viewModel = when {
                modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                    AuthViewModel(authRepository)
                modelClass.isAssignableFrom(CategoriesViewModel::class.java) ->
                    CategoriesViewModel(categoriesRepository)
                modelClass.isAssignableFrom(ExpensesViewModel::class.java) ->
                    ExpensesViewModel(expensesRepository)
                modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                    HomeViewModel(
                        dashboardRepository,
                        productsRepository,
                        categoriesRepository,
                        expensesRepository
                    )
                modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel()
                modelClass.isAssignableFrom(NewSaleViewModel::class.java) ->
                    NewSaleViewModel(salesRepository)
                modelClass.isAssignableFrom(ProductDetailViewModel::class.java) ->
                    ProductDetailViewModel(productDetailRepository)
                modelClass.isAssignableFrom(ProductsViewModel::class.java) ->
                    ProductsViewModel(productsRepository, categoriesRepository)
                modelClass.isAssignableFrom(PurchasesViewModel::class.java) ->
                    PurchasesViewModel(purchasesRepository)
                modelClass.isAssignableFrom(ReportsViewModel::class.java) ->
                    ReportsViewModel(salesRepository, dashboardRepository, productsRepository)
                modelClass.isAssignableFrom(SalesViewModel::class.java) ->
                    SalesViewModel(salesRepository)
                modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                    SettingsViewModel(authRepository)
                else -> throw IllegalArgumentException(
                    "Unsupported ViewModel: ${modelClass.name}"
                )
            }
            return viewModel as T
        }
    }
}
