package com.example.homework_33

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.homework_33.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import kotlin.getValue


class MainActivity : AppCompatActivity() {

    private val viewModel: MainActivityViewModel by viewModels()
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.startButton.setOnClickListener {
            if (viewModel.uiState.value is MainActivityViewModel.UIstate.Loading) {
                Toast.makeText(this, "Загрузка уже идёт, подождите", Toast.LENGTH_SHORT).show()
            } else viewModel.startDownload()
        }
        binding.myProgressBar.setOnClickListener {
            binding.myProgressBar.resize(binding.myProgressBar, binding.myProgressBar.width + 50)
        }
        binding.main.setOnClickListener {
            binding.myProgressBar.resize(binding.myProgressBar, binding.myProgressBar.width - 50)
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is MainActivityViewModel.UIstate.Loading -> showLoadingUi(state.message)
                        is MainActivityViewModel.UIstate.Start -> showStartUI()
                        is MainActivityViewModel.UIstate.Success -> showSucessUi(state.result)
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.progress.collect { percent ->
                    binding.progressTextView.text = percent.toString() + "%"
                    binding.myProgressBar.setProgress(percent)
                }
            }
        }
    }

    private fun showStartUI() {}

    private fun showLoadingUi(message: String) {
        binding.textStateView.visibility = View.VISIBLE
        binding.progressTextView.visibility = View.VISIBLE
        binding.textStateView.text = message
        binding.myProgressBar.visibility = View.VISIBLE
    }

    private fun showSucessUi(result: String) {
        binding.textStateView.text = result
    }
}