package app.slab.di

import app.slab.Brand
import app.slab.data.SettingsStore
import app.slab.data.local.SlabDatabase
import app.slab.data.remote.CatalogApi
import app.slab.data.repository.CatalogRepository
import app.slab.data.repository.HallRepository
import app.slab.data.snapshot.SnapshotStore
import app.slab.install.CommandSuggestions
import app.slab.platform.LaunchRequest
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(
    val launch: LaunchRequest,
) {
    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val settingsStore = SettingsStore(moshi)
    var settings = settingsStore.load()
        private set

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val snapshot = SnapshotStore(moshi)
    val slabCatalog = app.slab.data.SlabCatalog(moshi)
    val database = SlabDatabase()
    val catalogApi: CatalogApi = buildApi(settings.catalogBaseUrl)
    val catalog = CatalogRepository(database, catalogApi, snapshot, slabCatalog)
    val hall = HallRepository(database, catalogApi, snapshot)
    val commands = CommandSuggestions(snapshot.mappings() ?: app.slab.data.remote.dto.CommandMappingsDto())

    fun catalogBaseUrl(): String = settings.catalogBaseUrl.ifBlank { Brand.DEFAULT_CATALOG_BASE }

    fun updateSettings(transform: (app.slab.data.AppSettings) -> app.slab.data.AppSettings) {
        settings = transform(settings)
        settingsStore.save(settings)
    }

    private fun buildApi(baseUrl: String): CatalogApi {
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(okHttp)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CatalogApi::class.java)
    }
}
