package com.bkuc.businessledger.ui

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import com.bkuc.businessledger.R
import com.bkuc.businessledger.databinding.FragmentSettingsBinding
import com.bkuc.businessledger.databinding.ItemMoreRowBinding
import com.bkuc.businessledger.databinding.ItemSettingSwitchBinding
import com.bkuc.businessledger.utils.AppSettings

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var nameRow: ItemMoreRowBinding
    private lateinit var languageRow: ItemMoreRowBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val ctx = requireContext()

        // Business
        nameRow = addRow(
            binding.llBusiness, "Business name",
            AppSettings.businessName(ctx), R.drawable.ic_logo
        ) { showNameDialog() }

        // Preferences
        addSwitch(
            binding.llPreferences, "Dark mode", "Use a dark theme",
            R.drawable.ic_moon, AppSettings.isDark(ctx)
        ) { checked ->
            AppSettings.setDark(ctx, checked)
            AppCompatDelegate.setDefaultNightMode(
                if (checked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
        languageRow = addRow(
            binding.llPreferences, "Language", languageName(), R.drawable.ic_translate
        ) { showLanguageDialog() }

        // About
        addRow(binding.llAbout, "Business Ledger", "Version ${versionName()}", R.drawable.ic_logo) {}
    }

    // ---------- Dialogs ----------

    private fun showNameDialog() {
        val input = EditText(requireContext()).apply {
            setText(AppSettings.businessName(requireContext()))
            setSelection(text.length)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Business name")
            .setView(wrap(input))
            .setPositiveButton("Save") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isEmpty()) {
                    toast("Name cannot be empty")
                } else {
                    AppSettings.setBusinessName(requireContext(), name)
                    nameRow.tvSub.text = name
                    toast("Saved")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showLanguageDialog() {
        val options = arrayOf("English", "اردو")
        val current = if (currentTag() == "ur") 1 else 0
        AlertDialog.Builder(requireContext())
            .setTitle("Language")
            .setSingleChoiceItems(options, current) { dialog, which ->
                val tag = if (which == 1) "ur" else "en"
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---------- Helpers ----------

    private fun addRow(
        parent: ViewGroup, title: String, sub: String,
        @DrawableRes icon: Int, onClick: () -> Unit
    ): ItemMoreRowBinding {
        val row = ItemMoreRowBinding.inflate(layoutInflater, parent, false)
        row.tvTitle.text = title
        row.tvSub.text = sub
        row.ivIcon.setImageResource(icon)
        row.root.setOnClickListener { onClick() }
        parent.addView(row.root)
        return row
    }

    private fun addSwitch(
        parent: ViewGroup, title: String, sub: String,
        @DrawableRes icon: Int, checked: Boolean, onChange: (Boolean) -> Unit
    ) {
        val row = ItemSettingSwitchBinding.inflate(layoutInflater, parent, false)
        row.tvTitle.text = title
        row.tvSub.text = sub
        row.ivIcon.setImageResource(icon)
        row.sw.isChecked = checked          // listener se pehle set karein
        row.sw.setOnCheckedChangeListener { _, isChecked -> onChange(isChecked) }
        row.root.setOnClickListener { row.sw.toggle() }
        parent.addView(row.root)
    }

    private fun wrap(view: View) = LinearLayout(requireContext()).apply {
        setPadding(dp(20), dp(8), dp(20), 0)
        addView(view, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
    }

    private fun currentTag(): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        return if (locales.isEmpty) "en" else locales[0]?.language ?: "en"
    }

    private fun languageName() = if (currentTag() == "ur") "اردو" else "English"

    private fun versionName(): String = try {
        requireContext().packageManager
            .getPackageInfo(requireContext().packageName, 0).versionName ?: "1.0"
    } catch (e: Exception) { "1.0" }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
