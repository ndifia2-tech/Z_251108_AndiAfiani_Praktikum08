
package com.veltix.praktikum8

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Repository menjadi satu-satunya pintu ke API.
class FilmRepository(
    private val api: FilmApi = ApiClient.filmApi
) {

    suspend fun getFilms(
        query: String?,
        limit: Int = 20,
        offset: Int = 0
    ): FilmListData = withContext(Dispatchers.IO) {

        val response = api.getFilms(
            limit,
            offset,
            query?.takeIf { it.isNotBlank() }
        ).execute()

        if (!response.isSuccessful) {
            error("Gagal mengambil daftar film: ${response.code()}")
        }

        val body = response.body()
            ?: error("Respons daftar film kosong")

        body.data ?: error(body.message)
    }

    suspend fun getFilm(id: Int): Film =
        withContext(Dispatchers.IO) {

            val response = api.getFilm(id).execute()

            if (!response.isSuccessful) {
                error("Gagal mengambil detail film: ${response.code()}")
            }

            val body = response.body()
                ?: error("Respons detail film kosong")

            body.data ?: error(body.message)
        }
}
