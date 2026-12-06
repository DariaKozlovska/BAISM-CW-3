package pl.testowanie.baism_3.data

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.CertificatePinner
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object RmApi {
    private const val BASE = "https://rickandmortyapi.com/api/character"

    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(120, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .callTimeout(120, TimeUnit.SECONDS)
        .certificatePinner(
            CertificatePinner.Builder()
                .add("rickandmortyapi.com", "sha256/4HQtdsbE14lqcEw5YHG4JVx5rHWfpCmS09cZ0yfVd4U=")
                .add("rickandmortyapi.com", "sha256/kIdp6NNEd8wsugYyyIYFsi1ylMCED3hZbSR8ZFsa/A4=")
                .build()
        )
        .build()

    private val imageCache = LruCache<String, ImageBitmap>(100)

    private fun getBytes(url: String): ByteArray {
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw RuntimeException("HTTP ${response.code}")
            return response.body?.bytes() ?: throw RuntimeException("Pusta odpowiedź")
        }
    }

    private fun parse(o: JSONObject) = RmCharacter(
        id = o.getInt("id"),
        name = o.getString("name"),
        status = o.getString("status"),
        species = o.getString("species"),
        type = o.optString("type", ""),
        gender = o.getString("gender"),
        origin = o.getJSONObject("origin").getString("name"),
        location = o.getJSONObject("location").getString("name"),
        image = o.getString("image"),
        episodeCount = o.getJSONArray("episode").length()
    )

    fun getAll(): List<RmCharacter> {
        val json = JSONObject(String(getBytes(BASE)))
        val results = json.getJSONArray("results")
        return List(results.length()) { parse(results.getJSONObject(it)) }
    }

    fun getById(id: Int): RmCharacter = parse(JSONObject(String(getBytes("$BASE/$id"))))

    fun getImage(url: String): ImageBitmap {
        imageCache.get(url)?.let { return it }
        val bytes = getBytes(url)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: throw RuntimeException("Nie można zdekodować obrazka")
        val image = bitmap.asImageBitmap()
        imageCache.put(url, image)
        return image
    }
}
