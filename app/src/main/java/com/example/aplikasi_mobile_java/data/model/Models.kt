package com.example.aplikasi_mobile_java.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(val email: String, val password: String)

data class LoginResponse(val token: String, val user: UserData)

data class UserData(val id: Int, val name: String, val email: String)

data class ApiMessage(val message: String)

data class Product(
    val id: Int = 0,
    @SerializedName("kode_produk") val kodeProduk: String = "",
    @SerializedName("nama_produk") val namaProduk: String = "",
    val harga: Double = 0.0,
    val stok: Int = 0,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
)

data class ProductRequest(
    @SerializedName("kode_produk") val kodeProduk: String,
    @SerializedName("nama_produk") val namaProduk: String,
    val harga: Double,
    val stok: Int,
)

data class Customer(
    val id: Int = 0,
    @SerializedName("kode_customer") val kodeCustomer: String = "",
    @SerializedName("nama_customer") val namaCustomer: String = "",
    val alamat: String = "",
    val provinsi: String = "",
    val kota: String = "",
    val kecamatan: String = "",
    val kelurahan: String = "",
    @SerializedName("kode_pos") val kodePos: String = "",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
)

data class CustomerRequest(
    @SerializedName("kode_customer") val kodeCustomer: String,
    @SerializedName("nama_customer") val namaCustomer: String,
    val alamat: String,
    val provinsi: String,
    val kota: String,
    val kecamatan: String,
    val kelurahan: String,
    @SerializedName("kode_pos") val kodePos: String,
)

data class TransactionDetail(
    val id: Int = 0,
    @SerializedName("no_inv") val noInv: String = "",
    @SerializedName("kode_produk") val kodeProduk: String = "",
    @SerializedName("nama_produk") val namaProduk: String = "",
    val qty: Int = 0,
    val harga: Double = 0.0,
    val disc1: Double = 0.0,
    val disc2: Double = 0.0,
    val disc3: Double = 0.0,
    @SerializedName("harga_net") val hargaNet: Double = 0.0,
    val jumlah: Double = 0.0,
)

data class Transaction(
    val id: Int = 0,
    @SerializedName("no_inv") val noInv: String = "",
    @SerializedName("kode_customer") val kodeCustomer: String = "",
    @SerializedName("nama_customer") val namaCustomer: String = "",
    @SerializedName("alamat_customer") val alamatCustomer: String = "",
    @SerializedName("tgl_inv") val tglInv: String = "",
    val total: Double = 0.0,
    val details: List<TransactionDetail> = emptyList(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
)

data class TransactionDetailRequest(
    @SerializedName("kode_produk") val kodeProduk: String,
    val qty: Int,
    val harga: Double,
    val disc1: Double = 0.0,
    val disc2: Double = 0.0,
    val disc3: Double = 0.0,
)

data class TransactionRequest(
    @SerializedName("kode_customer") val kodeCustomer: String,
    @SerializedName("tgl_inv") val tglInv: String,
    val details: List<TransactionDetailRequest>,
)

data class ApiListResponse<T>(val data: List<T>)

data class ApiSingleResponse<T>(val data: T)

data class GenerateInvResponse(@SerializedName("no_inv") val noInv: String)
