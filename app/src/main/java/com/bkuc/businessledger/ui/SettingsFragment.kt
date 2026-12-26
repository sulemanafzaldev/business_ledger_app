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
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var languageRow: ItemMoreRowBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val ctx = requireContext()

        binding.tvBusinessNameHero.text = AppSettings.businessName(ctx)
        binding.btnEditBusinessName.setOnClickListener { showNameDialog() }

        addRow(
            binding.llBusiness,
            "Local storage",
            "Your records stay on this device",
            R.drawable.ic_shield_check
        ) { showStorageDialog() }

        addSwitch(
            binding.llPreferences,
            "Dark mode",
            "Use a darker, low-glare theme",
            R.drawable.ic_moon,
            AppSettings.isDark(ctx)
        ) { enabled ->
            AppSettings.setDark(ctx, enabled)
            AppCompatDelegate.setDefaultNightMode(
                if (enabled) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        languageRow = addRow(
            binding.llPreferences,
            "App language",
            "English",
            R.drawable.ic_translate
        ) { showLanguageDialog() }

        addRow(
            binding.llAbout,
            "Business Ledger",
            "Version ${versionName()} - About this app",
            R.drawable.ic_logo
        ) { showAboutDialog() }

        addRow(
            binding.llAbout,
            "Privacy policy",
            "How this app handles your ledger data",
            R.drawable.ic_shield_check
        ) { showPrivacyPolicyDialog() }
    }

    private fun showNameDialog() {
        val context = requireContext()
        val input = EditText(context).apply {
            setText(AppSettings.businessName(context))
            setSelection(text.length)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            hint = "For example, City Mart"
        }

        MaterialAlertDialogBuilder(context)
            .setTitle("Business name")
            .setMessage("Choose the name shown for your workspace.")
            .setView(wrap(input))
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()
            .also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val name = input.text.toString().trim()
                        if (name.isEmpty()) {
                            input.error = "Enter a business name"
                            return@setOnClickListener
                        }
                        AppSettings.setBusinessName(context, name)
                        binding.tvBusinessNameHero.text = name
                        Toast.makeText(context, "Business name saved", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                }
                dialog.show()
            }
    }

    private fun showLanguageDialog() {
        val options = arrayOf("English")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("App language")
            .setSingleChoiceItems(options, 0) { dialog, _ ->
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags("en")
                )
                languageRow.tvSub.text = "English"
                dialog.dismiss()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showStorageDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Local storage")
            .setMessage(
                "Your ledger records are saved in this app on this device and remain available offline."
            )
            .setPositiveButton("Got it", null)
            .show()
    }

    private fun showAboutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Business Ledger")
            .setMessage(
                "Version ${versionName()}\n\n" +
                    "A simple way to manage products, purchases, sales, and expenses.\n\n" +
                    "Your ledger is stored locally on this device."
            )
            .setPositiveButton("Done", null)
            .show()
    }

    private fun showPrivacyPolicyDialog() {
        val policy = """Last updated: December 2026

Business Ledger stores the products, purchases, sales, expenses, optional customer names, and app settings that you enter in private storage on this device.

Collection and use
The app does not send ledger information to the developer or to an app server. It does not use online accounts, advertising, or analytics. The app works offline.

Sharing and backups
Business Ledger does not sell or share your ledger information. Android cloud backup is disabled for this app. Some device manufacturers may still copy app data during their own device-to-device transfer; that transfer is controlled by the device and its settings, and the developer does not receive the copied data.

Retention and deletion
Records remain on the device until you remove them using available delete controls, clear the app's storage in Android Settings, or uninstall the app. If device migration copied data to another device, remove that copy there as well.

Security
The app uses Android's private app storage and relies on Android's app isolation and the security settings of your device. Keep your device and Android software protected.

Contact
For privacy questions, use the developer contact email shown on the Business Ledger Google Play listing. This policy applies to the Business Ledger app.""".trimIndent()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Privacy policy")
            .setMessage(policy)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun addRow(
        parent: ViewGroup,
        title: String,
        sub: String,
        @DrawableRes icon: Int,
        onClick: () -> Unit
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
        parent: ViewGroup,
        title: String,
        sub: String,
        @DrawableRes icon: Int,
        checked: Boolean,
        onChange: (Boolean) -> Unit
    ) {
        val row = ItemSettingSwitchBinding.inflate(layoutInflater, parent, false)
        row.tvTitle.text = title
        row.tvSub.text = sub
        row.ivIcon.setImageResource(icon)
        row.sw.isChecked = checked
        row.sw.setOnCheckedChangeListener { _, isChecked -> onChange(isChecked) }
        row.root.setOnClickListener { row.sw.toggle() }
        parent.addView(row.root)
    }

    private fun wrap(view: View) = LinearLayout(requireContext()).apply {
        setPadding(dp(20), dp(8), dp(20), 0)
        addView(
            view,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun versionName(): String = try {
        requireContext().packageManager
            .getPackageInfo(requireContext().packageName, 0).versionName ?: "1.0"
    } catch (_: Exception) {
        "1.0"
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
