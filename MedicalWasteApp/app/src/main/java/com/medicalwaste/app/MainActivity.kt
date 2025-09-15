package com.medicalwaste.app

import android.content.Intent
import android.nfc.NfcAdapter
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.medicalwaste.app.databinding.ActivityMainBinding
import com.medicalwaste.app.nfc.NfcManager
import com.medicalwaste.app.viewmodel.MainViewModel

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var nfcManager: NfcManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // 初始化ViewModel
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        
        // 初始化NFC管理器
        nfcManager = NfcManager(this)
        
        // 检查NFC是否可用
        if (!nfcManager.isNfcAvailable()) {
            Toast.makeText(this, "设备不支持NFC功能", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        
        if (!nfcManager.isNfcEnabled()) {
            Toast.makeText(this, "请在设置中启用NFC功能", Toast.LENGTH_LONG).show()
        }
        
        setupUI()
        observeViewModel()
    }
    
    private fun setupUI() {
        // 仅保留NFC读取功能，移除所有按钮事件
    }
    
    private fun observeViewModel() {
        // 观察操作日志
        viewModel.operationLog.observe(this) { log ->
            binding.tvResult.text = log
        }
    }
    
    override fun onResume() {
        super.onResume()
        nfcManager.enableForegroundDispatch()
    }
    
    override fun onPause() {
        super.onPause()
        nfcManager.disableForegroundDispatch()
    }
    
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let {
            val chipContent = nfcManager.readChipContent(it)
            if (chipContent.isNotEmpty()) {
                binding.tvChipContent.text = "芯片内容: $chipContent"
                viewModel.logNfcRead(chipContent)
                Toast.makeText(this, "芯片读取成功", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "芯片读取失败", Toast.LENGTH_SHORT).show()
            }
        }
    }
}