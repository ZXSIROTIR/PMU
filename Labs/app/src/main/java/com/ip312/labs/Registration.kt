package com.ip312.labs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.ip312.labs.data.User
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel
import java.util.Calendar

class Registration : Fragment() {

    private val viewModel: MainViewModel by activityViewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.registration, container, false)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val editName = view.findViewById<EditText>(R.id.editName)
        val radioGender = view.findViewById<RadioGroup>(R.id.radioGender)
        val spinnerCourse = view.findViewById<Spinner>(R.id.spinnerCourse)
        val textDifficulty = view.findViewById<TextView>(R.id.textDifficulty)
        val seekDifficulty = view.findViewById<SeekBar>(R.id.seekDifficulty)
        val calendarBirth = view.findViewById<CalendarView>(R.id.calendarBirth)
        val buttonRegister = view.findViewById<Button>(R.id.buttonRegister)
        val textResult = view.findViewById<TextView>(R.id.textResult)
        val imageZodiac = view.findViewById<ImageView>(R.id.imageZodiac)

        setupCourseSpinner(spinnerCourse)
        setupDifficulty(seekDifficulty, textDifficulty)

        if (savedInstanceState == null) {
            calendarBirth.date = DEFAULT_BIRTH_DATE_MS
        }

        buttonRegister.setOnClickListener {

            val name = editName.text.toString().trim()

            if (name.isBlank()) {
                editName.error = "Введите ФИО"
                return@setOnClickListener
            }

            val gender = when (radioGender.checkedRadioButtonId) {
                R.id.radioMale -> "Мужской"
                R.id.radioFemale -> "Женский"
                else -> "Не указан"
            }

            val birth = Calendar.getInstance().apply {
                timeInMillis = calendarBirth.date
            }

            val day = birth.get(Calendar.DAY_OF_MONTH)
            val month = birth.get(Calendar.MONTH) + 1
            val year = birth.get(Calendar.YEAR)

            val newUser = User(
                name = name,
                gender = gender,
                course = spinnerCourse.selectedItem.toString(),
                difficulty = seekDifficulty.progress + 1,
                birthDate = "$day.$month.$year",
                zodiac = ZodiacSign.of(day, month).title
            )

            buttonRegister.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {

                val player = viewModel.registerUser(newUser)

                buttonRegister.isEnabled = true

                if (player == null) {
                    editName.error =
                        "Игрок с таким ФИО уже есть. Выберите его на вкладке «Игроки»"
                    return@launch
                }

                Toast.makeText(
                    requireContext(),
                    "Игрок «${player.name}» зарегистрирован",
                    Toast.LENGTH_SHORT
                ).show()

                editName.text.clear()
                radioGender.clearCheck()
            }
        }

        viewModel.currentUser.observe(viewLifecycleOwner) { player ->
            showProfile(player, textResult, imageZodiac)
        }
    }

    private fun setupCourseSpinner(spinner: Spinner) {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            arrayOf("1 курс", "2 курс", "3 курс", "4 курс")
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinner.adapter = adapter
    }

    private fun setupDifficulty(seek: SeekBar, text: TextView) {
        seek.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    text.text = "Уровень: ${progress + 1}"
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {
                }

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                }
            }
        )
    }

    private fun showProfile(
        player: User?,
        textResult: TextView,
        imageZodiac: ImageView
    ) {
        if (player == null) {
            textResult.text = ""
            imageZodiac.setImageDrawable(null)
            return
        }

        textResult.text = """
            ФИО: ${player.name}
            Пол: ${player.gender}
            Курс: ${player.course}
            Уровень игры: ${player.difficulty}
            Дата рождения: ${player.birthDate}
            Знак зодиака: ${player.zodiac}
        """.trimIndent()

        val sign = ZodiacSign.byTitle(player.zodiac)

        if (sign != null) {
            imageZodiac.setImageResource(sign.imageRes)
        } else {
            imageZodiac.setImageDrawable(null)
        }
    }

    private companion object {
        val DEFAULT_BIRTH_DATE_MS: Long = Calendar.getInstance().apply {
            set(2004, Calendar.SEPTEMBER, 3, 12, 0, 0)
        }.timeInMillis
    }
}
