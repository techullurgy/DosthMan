package com.techullurgy.dosthman.shared.previews

import com.techullurgy.dosthman.domain.models.ContentType
import com.techullurgy.dosthman.domain.models.HttpMethod
import com.techullurgy.dosthman.domain.models.HttpRequest
import com.techullurgy.dosthman.domain.models.SavedHttpRequest
import com.techullurgy.dosthman.shared.uimodels.KeyValueItem
import com.techullurgy.dosthman.shared.uimodels.RequestBody
import com.techullurgy.dosthman.shared.uimodels.UiHttpMethod
import com.techullurgy.dosthman.shared.uimodels.UiHttpRequest
import com.techullurgy.dosthman.shared.uimodels.UiHttpResponse
import com.techullurgy.dosthman.shared.uimodels.UiHttpStatusCode

// ---- Requests -----------------------------------------------------------------------------------

internal object Samples {
    val emptyRequest = UiHttpRequest()

    val getWithParams = UiHttpRequest(
        url = "https://api.example.com/v1/users",
        method = UiHttpMethod.Get,
        params = listOf(KeyValueItem("page", "2"), KeyValueItem("limit", "25"), KeyValueItem("sort", "name", enabled = false)),
        headers = listOf(KeyValueItem("Accept", "application/json")),
    )

    val postJson = UiHttpRequest(
        url = "https://api.example.com/v1/users",
        method = UiHttpMethod.Post,
        headers = listOf(KeyValueItem("Content-Type", "application/json"), KeyValueItem("Authorization", "Bearer eyJhbGciOi…")),
        body = RequestBody.Text("""{"name": "Ada", "email": "ada@example.com", "roles": ["admin", "dev"]}"""),
    )

    val manyHeaders = UiHttpRequest(
        url = "https://api.example.com/v1/reports/2026/quarterly/summary?include=details&format=json&locale=en_US",
        method = UiHttpMethod.Put,
        headers = (1..12).map { KeyValueItem("X-Custom-Header-$it", "value-$it", enabled = it % 4 != 0) },
        params = (1..6).map { KeyValueItem("param$it", "v$it") },
    )

    fun ofMethod(method: UiHttpMethod) = UiHttpRequest(url = "https://api.example.com/v1/items/42", method = method)

    // ---- Responses ----

    private val jsonBody = """{
  "id": 42,
  "name": "Ada Lovelace",
  "email": "ada@example.com",
  "roles": ["admin", "dev"],
  "address": { "city": "London", "zip": "N1 9GU" }
}"""

    private val responseHeaders = mapOf(
        "Content-Type" to listOf("application/json; charset=utf-8"),
        "Cache-Control" to listOf("no-cache"),
        "Set-Cookie" to listOf("a=1; Path=/", "b=2; Path=/"),
        "X-Request-Id" to listOf("9f1c2b7e-4d6a-4a13-8d77-0c1a5d3e9b10"),
    )

    private val requestHeaders = mapOf(
        "Accept" to listOf("application/json"),
        "User-Agent" to listOf("DosthMan/1.0"),
    )

    fun response(
        code: Int,
        text: String,
        content: String = jsonBody,
        contentType: ContentType = ContentType.ApplicationJson,
        timeTaken: Long = 184,
        manyHeaders: Boolean = false,
    ) = UiHttpResponse.Data(
        requestKey = "preview",
        statusCode = UiHttpStatusCode(code, text),
        requestHeaders = requestHeaders,
        responseHeaders = if (manyHeaders) (1..14).associate { "X-Header-$it" to listOf("value-$it") } + responseHeaders else responseHeaders,
        timeTaken = timeTaken,
        content = content,
        contentType = contentType,
    )

    val ok = response(200, "OK")
    val created = response(201, "Created")
    val noContent = response(204, "No Content", content = "")
    val redirect = response(301, "Moved Permanently", content = "", timeTaken = 52)
    val notFound = response(404, "Not Found", content = "Resource not found", contentType = ContentType.TextPlain)
    val serverError = response(500, "Internal Server Error", content = """{"error":"boom","trace":"NullPointerException at line 42"}""", timeTaken = 2310)
    val failure = UiHttpResponse.Failure("Unable to resolve host \"api.example.com\"")

    // ---- Saved requests / sidebar ----

    private fun saved(key: String, name: String?, request: UiHttpRequest) = SavedHttpRequest(
        requestKey = key,
        name = name,
        request = HttpRequest(
            method = HttpMethod.valueOf(request.method.name),
            url = request.url,
            headers = request.headers.associate { it.key to it.value },
            params = request.params.associate { it.key to it.value },
            body = (request.body as? RequestBody.Text)?.content,
        ),
    )

    val savedRequests = listOf(
        saved("s1", "List users", getWithParams),
        saved("s2", "Create user", postJson),
        saved("s3", "Update report with a really long request name that overflows", manyHeaders),
        saved("s4", null, ofMethod(UiHttpMethod.Delete)),
        saved("s5", "Health check", ofMethod(UiHttpMethod.Head)),
    )
}
