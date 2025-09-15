package com.medicalwaste.app.api

import android.util.Log
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class ApiService {
    
    companion object {
        private const val BASE_URL = "http://192.168.1.100:8080"
        private const val TAG = "ApiService"
        
        // 移除查询和绑定接口，只保留基础结构
    }
    

    
    // 移除所有API接口方法，只保留基础结构
    
    /**
     * 生成HmacMd5签名
     */
    private fun generateHmacMd5Signature(data: String): String {
        return try {
            val secretKey = "medical_waste_secret_key" // 实际项目中应该从配置文件读取
            val mac = Mac.getInstance("HmacMD5")
            val secretKeySpec = SecretKeySpec(secretKey.toByteArray(), "HmacMD5")
            mac.init(secretKeySpec)
            
            val hashBytes = mac.doFinal(data.toByteArray())
            hashBytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Signature generation error", e)
            ""
        }
    }
}

// 移除查询和绑定相关数据类，只保留基础结构