package com.bkuc.businessledger.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.bkuc.businessledger.data.local.BusinessLedgerDatabase
import com.bkuc.businessledger.repo.CategoriesRepository
import com.bkuc.businessledger.repo.DashboardRepository
import com.bkuc.businessledger.repo.ExpensesRepository
import com.bkuc.businessledger.repo.ProductDetailRepository
import com.bkuc.businessledger.repo.ProductsRepository
import com.bkuc.businessledger.repo.PurchasesRepository
import com.bkuc.businessledger.repo.SalesRepository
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

class AppContainer(context: Context) {
    private val database = BusinessLedgerDatabase.getDatabase(context)

    val categoriesRepository = CategoriesRepository(database)
    val dashboardRepository = DashboardRepository(database)
    val expensesRepository = ExpensesRepository(database)
    val productDetailRepository = ProductDetailRepository(database)
    val productsRepository = ProductsRepository(database)
    val purchasesRepository = PurchasesRepository(database)
    val salesRepository = SalesRepository(database)

    val viewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val viewModel = when {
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
                else -> throw IllegalArgumentException(
                    "Unsupported ViewModel: ${modelClass.name}"
                )
            }
            return viewModel as T
        }
    }
}
