package com.jingluo.phonequery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    QueryScreen()
                }
            }
        }
    }
}

@Composable
fun QueryScreen() {
    var phone by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("等待查询...") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("手机号") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (phone.isBlank()) {
                    result = "请输入手机号"
                    return@Button
                }
                isLoading = true
                result = "查询中..."
                scope.launch {
                    result = queryPhone(phone)
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text(if (isLoading) "查询中..." else "查询")
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = result, style = MaterialTheme.typography.bodyLarge)
    }
}

suspend fun queryPhone(phone: String): String = withContext(Dispatchers.IO) {
    val client = OkHttpClient()
    val json = """{"phone":"$phone"}"""
    val body = json.toRequestBody("application/json".toMediaType())
    
    // ==========================================
    // 爸爸在这里替换成你真实的接口地址和Token
    // ==========================================
    val apiUrl = "http://[TARGET_HOST]:[PORT]/api/query"
    val token = "[TOKEN]"

    val request = Request.Builder()
        .url(apiUrl)
        .post(body)
        .addHeader("Authorization", "Bearer $token")
        .build()

    try {
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext "HTTP 错误: ${response.code}"
            val respStr = response.body?.string() ?: return@withContext "返回为空"
            val jsonObj = JSONObject(respStr)
            val data = jsonObj.optJSONObject("data")
            val idCard = data?.optString("id_card")
            if (idCard.isNullOrEmpty() || idCard == "null") "未找到该手机号" else idCard
        }
    } catch (e: Exception) {
        "请求失败: ${e.message}"
    }
}
