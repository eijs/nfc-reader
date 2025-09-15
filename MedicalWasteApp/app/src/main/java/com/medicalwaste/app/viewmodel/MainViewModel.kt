package com.medicalwaste.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// 移除API相关导入，只保留操作日志功能
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel : ViewModel() {
    
    // LiveData for UI observation
    val operationLog = MutableLiveData<String>()
    
    private val logBuilder = StringBuilder()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    

    
    // 移除芯片查询和绑定方法，只保留操作日志功能
    
    /**
     * 添加操作日志
     */
    private fun addLog(message: String) {
        val timestamp = dateFormat.format(Date())
        logBuilder.append("[$timestamp] $message\n")
        operationLog.value = logBuilder.toString()
    }
    
    /**
     * 清除操作日志
     */
    fun clearLog() {
        logBuilder.clear()
        operationLog.value = "操作日志已清除\n"
    }
    
    /**
     * NFC芯片读取日志
     */
    fun logNfcRead(chipContent: String) {
        addLog("NFC读取成功: $chipContent")
    }
}