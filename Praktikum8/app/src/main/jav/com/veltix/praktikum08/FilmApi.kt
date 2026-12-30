
package com.veltix.praktikum8

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface FilmApi {

    @GET("films")
    fun getFilms(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
        @Query("q") query: String? = null
    ): Call<ApiResponse<FilmListData>>

    @GET("films/{id}")
    fun getFilm(
        @Path("id") id: Int
    ): Call<ApiResponse<Film>>
}
