
package com.veltix.praktikum8

object AuthApiClient {

    val api: AuthApi by lazy {
        RisetHubClient.retrofit.create(
            AuthApi::class.java
        )
    }
}
