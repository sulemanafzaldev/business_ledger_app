package com.bkuc.businessledger.data.local

import androidx.paging.PagingConfig

object LocalPaging {
    val config = PagingConfig(
        pageSize = 30,
        prefetchDistance = 10,
        initialLoadSize = 60,
        maxSize = 150,
        enablePlaceholders = false
    )
}
