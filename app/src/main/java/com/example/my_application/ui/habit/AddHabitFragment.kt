package com.example.my_application.ui.habit

import android.graphics.BitmapFactory
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.my_application.R
import com.example.my_application.databinding.FragmentAddHabitBinding
import com.example.my_application.model.HabitCategory
import com.example.my_application.network.RetrofitClient
import com.example.my_application.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.URL

class AddHabitFragment : Fragment() {

    private var _binding: FragmentAddHabitBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddHabitViewModel by viewModels()

    private var categories: List<HabitCategory> = emptyList()
    private var selectedCategoryId: Long? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentAddHabitBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.loadCategories()
        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            val name = binding.etHabitName.text.toString()
            val description = binding.etHabitDescription.text.toString()
            val goal = binding.etHabitGoal.text.toString()

            if (name.isBlank()) {
                binding.etHabitName.error = "Name is required"
                return@setOnClickListener
            }
            if (goal.isBlank()) {
                binding.etHabitGoal.error = "Goal is required"
                return@setOnClickListener
            }
            val categoryId = selectedCategoryId
            if (categoryId == null) {
                Toast.makeText(requireContext(), "Categories have not loaded yet", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.saveHabit(name, description, goal, categoryId)
        }
    }

    private fun setupObservers() {
        viewModel.categories.observe(viewLifecycleOwner) { result ->
            result.onSuccess { list ->
                categories = list
                selectedCategoryId = list.firstOrNull()?.id
                showCategories()
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.result.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                findNavController().popBackStack()
            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCategories() {
        binding.gridCategories.removeAllViews()
        val context = requireContext()
        categories.forEachIndexed { index, category ->
            val tile = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(12), dp(8), dp(12))
                contentDescription = category.name
                isClickable = true
                isFocusable = true
                minimumHeight = dp(112)
            }

            val icon = ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
                setImageResource(categoryIcon(category.name))
                setColorFilter(ContextCompat.getColor(context, R.color.progr3ss_green))
                contentDescription = category.name
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            val name = TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(8)
                }
                gravity = Gravity.CENTER
                text = category.name
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.progr3ss_green))
            }

            tile.addView(icon)
            tile.addView(name)
            tile.setOnClickListener {
                selectedCategoryId = category.id
                updateCategorySelection()
            }

            val params = GridLayout.LayoutParams(
                GridLayout.spec(index / 3),
                GridLayout.spec(index % 3, 1f)
            ).apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }
            binding.gridCategories.addView(tile, params)
            loadCategoryIcon(category, icon)
        }
        updateCategorySelection()
    }

    private fun updateCategorySelection() {
        val selectedBorder = ContextCompat.getColor(requireContext(), R.color.progr3ss_lime)
        val normalBorder = ContextCompat.getColor(requireContext(), R.color.progr3ss_green)
        categories.forEachIndexed { index, category ->
            val selected = category.id == selectedCategoryId
            binding.gridCategories.getChildAt(index)?.background = selectionBackground(
                borderColor = if (selected) selectedBorder else normalBorder,
                borderWidthDp = if (selected) 3 else 1
            )
        }
    }

    private fun loadCategoryIcon(category: HabitCategory, image: ImageView) {
        val iconUrl = category.iconUrl?.takeIf { it.isNotBlank() } ?: return
        image.tag = iconUrl
        val appContext = requireContext().applicationContext
        val token = SessionManager(appContext).fetchAuthToken()

        viewLifecycleOwner.lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    val baseUrl = URL(RetrofitClient.BASE_URL)
                    val url = URL(baseUrl, iconUrl)
                    val connection = url.openConnection().apply {
                        connectTimeout = 5_000
                        readTimeout = 5_000
                        if (url.protocol == baseUrl.protocol && url.host == baseUrl.host) {
                            token?.let { setRequestProperty("Authorization", "Bearer $it") }
                        }
                    }
                    connection.getInputStream().use {
                        BitmapFactory.decodeStream(it) ?: throw IOException("Invalid image data")
                    }
                } catch (error: IOException) {
                    Log.e("AddHabitFragment", "Could not load category icon: $iconUrl", error)
                    null
                }
            }

            if (image.tag == iconUrl && bitmap != null) {
                image.clearColorFilter()
                image.setImageBitmap(bitmap)
            }
        }
    }

    private fun selectionBackground(borderColor: Int, borderWidthDp: Int) =
        GradientDrawable().apply {
            setColor(ContextCompat.getColor(requireContext(), R.color.progr3ss_dark_green))
            setCornerRadius(dp(14).toFloat())
            setStroke(dp(borderWidthDp), borderColor)
        }

    private fun categoryIcon(name: String): Int =
        when (name.lowercase()) {
            "exercise" -> R.drawable.ic_gym
            "reading" -> R.drawable.ic_read
            "study" -> R.drawable.ic_code
            "hydration" -> R.drawable.ic_water
            "writing" -> R.drawable.ic_write
            "running" -> R.drawable.ic_run
            else -> R.drawable.ic_other
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}