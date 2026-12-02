package com.eimg.mboard.app

import android.graphics.Color
import android.os.Bundle
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.appcompat.widget.Toolbar
import com.eimg.mboard.R
import com.eimg.mboard.core.KeyboardPreferences
import com.eimg.mboard.core.Language
import com.eimg.mboard.core.LongPressDelay

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        applySystemBarInsets(findViewById(R.id.root), findViewById<Toolbar>(R.id.toolbar))
        findViewById<Toolbar>(R.id.toolbar).apply {
            navigationIcon?.setTint(Color.WHITE)
            setNavigationOnClickListener { finish() }
        }

        val prefs = KeyboardPreferences(this)

        findViewById<RadioGroup>(R.id.language_group).setOnCheckedChangeListener { _, checkedId ->
            prefs.language = if (checkedId == R.id.language_english) Language.ENGLISH else Language.BURMESE
        }
        when (prefs.language) {
            Language.BURMESE -> findViewById<android.widget.RadioButton>(R.id.language_burmese).isChecked = true
            Language.ENGLISH -> findViewById<android.widget.RadioButton>(R.id.language_english).isChecked = true
        }

        bindSwitch(R.id.number_row, prefs.numberRow) { prefs.numberRow = it }
        bindSwitch(R.id.key_alternatives, prefs.keyAlternatives) { prefs.keyAlternatives = it }
        bindSwitch(R.id.auto_capitalization, prefs.autoCapitalization) { prefs.autoCapitalization = it }
        bindSwitch(R.id.haptics, prefs.haptics) { prefs.haptics = it }

        val longPressGroup = findViewById<RadioGroup>(R.id.long_press_group)
        when (prefs.longPressDelay) {
            LongPressDelay.SHORT -> findViewById<android.widget.RadioButton>(R.id.long_press_short).isChecked = true
            LongPressDelay.NORMAL -> findViewById<android.widget.RadioButton>(R.id.long_press_normal).isChecked = true
            LongPressDelay.LONG -> findViewById<android.widget.RadioButton>(R.id.long_press_long).isChecked = true
        }
        longPressGroup.setOnCheckedChangeListener { _, checkedId ->
            prefs.longPressDelay = when (checkedId) {
                R.id.long_press_normal -> LongPressDelay.NORMAL
                R.id.long_press_long -> LongPressDelay.LONG
                else -> LongPressDelay.SHORT
            }
        }
    }

    private fun bindSwitch(id: Int, value: Boolean, onChange: (Boolean) -> Unit) {
        val view = findViewById<SwitchCompat>(id)
        view.isChecked = value
        view.setOnCheckedChangeListener { _, checked -> onChange(checked) }
    }
}
