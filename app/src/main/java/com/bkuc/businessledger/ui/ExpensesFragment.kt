package com.bkuc.businessledger.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bkuc.businessledger.R
import com.bkuc.businessledger.adapter.ExpenseAdapter
import com.bkuc.businessledger.di.appContainer
import com.bkuc.businessledger.databinding.FragmentExpensesBinding
import com.bkuc.businessledger.databinding.ItemStatCardBinding
import com.bkuc.businessledger.ui.dialog.AddExpenseDialogFragment
import com.bkuc.businessledger.utils.formatRs
import com.bkuc.businessledger.viewmodel.ExpensesViewModel

class ExpensesFragment : Fragment() {
    private var _binding: FragmentExpensesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ExpensesViewModel by viewModels { appContainer.viewModelFactory }
    private val adapter = ExpenseAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpensesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvExpenses.layoutManager = LinearLayoutManager(requireContext())
        binding.rvExpenses.adapter = adapter
        setupCards()

        binding.btnAddExpense.setOnClickListener {
            AddExpenseDialogFragment().show(parentFragmentManager, AddExpenseDialogFragment.TAG)
        }

        parentFragmentManager.setFragmentResultListener(
            AddExpenseDialogFragment.RESULT_KEY, viewLifecycleOwner
        ) { _, result ->
            viewModel.add(
                title = result.getString(AddExpenseDialogFragment.ARG_TITLE).orEmpty(),
                amount = result.getDouble(AddExpenseDialogFragment.ARG_AMOUNT),
                expenseDate = result.getString(AddExpenseDialogFragment.ARG_DATE).orEmpty()
            )
        }

        viewModel.items.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            binding.tvEmpty.isVisible = items.isEmpty()
        }
        viewModel.summary.observe(viewLifecycleOwner) { summary ->
            binding.cardTotal.tvValue.text = formatRs(summary.total)
            binding.cardCount.tvValue.text = summary.count.toString()
        }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }

    private fun setupCards() {
        with(binding) {
            cardTotal.setup(
                "Total expenses", "All recorded expenses",
                R.drawable.ic_wallet, R.color.icon_orange, R.color.icon_orange_bg
            )
            cardCount.setup(
                "Transactions", "Expense records",
                R.drawable.ic_document, R.color.icon_slate, R.color.icon_slate_bg
            )
        }
    }

    private fun ItemStatCardBinding.setup(
        title: String, subtitle: String, icon: Int, iconColor: Int, iconBackground: Int
    ) {
        tvTitle.text = title
        tvSubtitle.text = subtitle
        ivIcon.setImageResource(icon)
        ivIcon.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(requireContext(), iconColor)
        )
        iconBg.setCardBackgroundColor(ContextCompat.getColor(requireContext(), iconBackground))
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
