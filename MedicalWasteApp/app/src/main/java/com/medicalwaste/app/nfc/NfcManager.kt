package com.medicalwaste.app.nfc

import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.MifareUltralight
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.os.Build
import java.io.IOException

class NfcManager(private val activity: Activity) {
    
    private var nfcAdapter: NfcAdapter? = null
    private var pendingIntent: PendingIntent? = null
    private var intentFiltersArray: Array<IntentFilter>? = null
    private var techListsArray: Array<Array<String>>? = null
    
    init {
        initializeNfc()
    }
    
    private fun initializeNfc() {
        nfcAdapter = NfcAdapter.getDefaultAdapter(activity)
        
        // 创建PendingIntent
        val intent = Intent(activity, activity.javaClass).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        
        pendingIntent = PendingIntent.getActivity(activity, 0, intent, flags)
        
        // 设置意图过滤器
        val ndef = IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED)
        val tagDiscovered = IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED)
        val techDiscovered = IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)
        
        intentFiltersArray = arrayOf(ndef, tagDiscovered, techDiscovered)
        
        // 设置技术列表
        techListsArray = arrayOf(
            arrayOf(MifareUltralight::class.java.name),
            arrayOf(Ndef::class.java.name),
            arrayOf(NdefFormatable::class.java.name)
        )
    }
    
    /**
     * 检查设备是否支持NFC
     */
    fun isNfcAvailable(): Boolean {
        return nfcAdapter != null
    }
    
    /**
     * 检查NFC是否已启用
     */
    fun isNfcEnabled(): Boolean {
        return nfcAdapter?.isEnabled == true
    }
    
    /**
     * 启用前台调度
     */
    fun enableForegroundDispatch() {
        nfcAdapter?.enableForegroundDispatch(
            activity,
            pendingIntent,
            intentFiltersArray,
            techListsArray
        )
    }
    
    /**
     * 禁用前台调度
     */
    fun disableForegroundDispatch() {
        nfcAdapter?.disableForegroundDispatch(activity)
    }
    
    /**
     * 读取芯片内容
     * 基于技术文档中的NfcUtils.readMifareUltralignt方法
     */
    fun readChipContent(intent: Intent): String {
        val tag: Tag? = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
        
        return tag?.let {
            try {
                // 尝试读取MifareUltralight芯片
                readMifareUltralight(it)
            } catch (e: Exception) {
                try {
                    // 如果MifareUltralight失败，尝试读取NDEF
                    readNdef(it)
                } catch (e2: Exception) {
                    "读取失败: ${e2.message}"
                }
            }
        } ?: "未检测到芯片"
    }
    
    /**
     * 读取MifareUltralight芯片
     */
    private fun readMifareUltralight(tag: Tag): String {
        val mifareUltralight = MifareUltralight.get(tag)
        
        return try {
            mifareUltralight.connect()
            
            val result = StringBuilder()
            
            // 读取前几页的数据（通常包含用户数据）
            for (page in 4..15) { // 页4-15通常是用户数据区域
                try {
                    val data = mifareUltralight.readPages(page)
                    if (data != null && data.isNotEmpty()) {
                        // 转换为可读字符串
                        val pageData = String(data, Charsets.UTF_8).trim('\u0000')
                        if (pageData.isNotEmpty()) {
                            result.append(pageData)
                        }
                    }
                } catch (e: IOException) {
                    // 某些页面可能无法读取，继续读取下一页
                    continue
                }
            }
            
            mifareUltralight.close()
            
            if (result.isNotEmpty()) {
                result.toString().take(30) // 返回30位芯片内容
            } else {
                "芯片数据为空"
            }
            
        } catch (e: IOException) {
            "MifareUltralight读取失败: ${e.message}"
        } finally {
            try {
                mifareUltralight.close()
            } catch (e: IOException) {
                // 忽略关闭异常
            }
        }
    }
    
    /**
     * 读取NDEF格式的芯片
     */
    private fun readNdef(tag: Tag): String {
        val ndef = Ndef.get(tag)
        
        return try {
            ndef.connect()
            
            val ndefMessage = ndef.ndefMessage
            val records = ndefMessage?.records
            
            if (records != null && records.isNotEmpty()) {
                val payload = records[0].payload
                val text = String(payload, Charsets.UTF_8)
                text.take(30) // 返回30位芯片内容
            } else {
                "NDEF数据为空"
            }
            
        } catch (e: IOException) {
            "NDEF读取失败: ${e.message}"
        } finally {
            try {
                ndef.close()
            } catch (e: IOException) {
                // 忽略关闭异常
            }
        }
    }
    
    /**
     * 获取芯片UID
     */
    fun getChipUid(intent: Intent): String {
        val tag: Tag? = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
        return tag?.id?.let { uid ->
            uid.joinToString("") { "%02X".format(it) }
        } ?: "无法获取UID"
    }
}