package com.example.aplikasi_mobile_java.data.api

import com.example.aplikasi_mobile_java.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("logout")
    suspend fun logout(): Response<ApiMessage>

    @GET("me")
    suspend fun me(): Response<ApiSingleResponse<UserData>>

    @GET("products")
    suspend fun getProducts(): Response<ApiListResponse<Product>>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): Response<ApiSingleResponse<Product>>

    @POST("products")
    suspend fun createProduct(@Body request: ProductRequest): Response<ApiSingleResponse<Product>>

    @PUT("products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Body request: ProductRequest,
    ): Response<ApiSingleResponse<Product>>

    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") id: Int): Response<ApiMessage>

    @GET("customers")
    suspend fun getCustomers(): Response<ApiListResponse<Customer>>

    @GET("customers/{id}")
    suspend fun getCustomer(@Path("id") id: Int): Response<ApiSingleResponse<Customer>>

    @POST("customers")
    suspend fun createCustomer(@Body request: CustomerRequest): Response<ApiSingleResponse<Customer>>

    @PUT("customers/{id}")
    suspend fun updateCustomer(
        @Path("id") id: Int,
        @Body request: CustomerRequest,
    ): Response<ApiSingleResponse<Customer>>

    @DELETE("customers/{id}")
    suspend fun deleteCustomer(@Path("id") id: Int): Response<ApiMessage>

    @GET("transactions")
    suspend fun getTransactions(): Response<ApiListResponse<Transaction>>

    @GET("transactions/{id}")
    suspend fun getTransaction(@Path("id") id: Int): Response<ApiSingleResponse<Transaction>>

    @POST("transactions")
    suspend fun createTransaction(@Body request: TransactionRequest): Response<ApiSingleResponse<Transaction>>

    @PUT("transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: Int,
        @Body request: TransactionRequest,
    ): Response<ApiSingleResponse<Transaction>>

    @DELETE("transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: Int): Response<ApiMessage>

    @GET("generate-inv")
    suspend fun generateInvNumber(): Response<GenerateInvResponse>
}
