package com.bkuc.businessledger.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bkuc.businessledger.R
import com.bkuc.businessledger.databinding.FragmentMoreBinding
import com.bkuc.businessledger.databinding.ItemMoreRowBinding
import com.bkuc.businessledger.repo.AuthRepository
import com.bkuc.businessledger.ui.auth.AuthActivity
import kotlinx.coroutines.launch

class MoreFragment : Fragment() {

    private var _binding: FragmentMoreBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        addRow("Categories", "Organize products by type", R.drawable.ic_tag) {
            findNavController().navigate(R.id.categoriesFragment)
        }
        addRow("Reports", "Sales, stock and profit", R.drawable.ic_reports) {
            findNavController().navigate(R.id.reportsFragment)
        }
        addRow("Expenses", "Coming soon", R.drawable.ic_wallet) {
            Toast.makeText(requireContext(), "Coming soon", Toast.LENGTH_SHORT).show()
        }
        addRow("Settings", "Business, theme, language and account", R.drawable.ic_settings) {
            findNavController().navigate(R.id.settingsFragment)
        }
        addRow("Log out", AuthRepository().currentEmail() ?: "", R.drawable.ic_logout) {
            viewLifecycleOwner.lifecycleScope.launch {
                AuthRepository().logout()
                startActivity(
                    Intent(requireContext(), AuthActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
                requireActivity().finish()
            }
        }
    }

    private fun addRow(title: String, sub: String, @DrawableRes icon: Int, onClick: () -> Unit) {
        val row = ItemMoreRowBinding.inflate(layoutInflater, binding.llRows, false)
        row.tvTitle.text = title
        row.tvSub.text = sub
        row.ivIcon.setImageResource(icon)
        row.root.setOnClickListener { onClick() }
        binding.llRows.addView(row.root)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}