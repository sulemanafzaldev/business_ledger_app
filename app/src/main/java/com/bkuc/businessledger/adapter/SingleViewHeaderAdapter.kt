package com.bkuc.businessledger.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class SingleViewHeaderAdapter(private val header: View) : RecyclerView.Adapter<SingleViewHeaderAdapter.Holder>() {

    class Holder(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(header)

    override fun onBindViewHolder(holder: Holder, position: Int) = Unit

    override fun getItemCount() = 1
}
