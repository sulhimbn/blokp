package com.example.iurankomplek.network
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.CommunityPost
import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import com.example.iurankomplek.data.api.models.VendorResponse
import com.example.iurankomplek.data.api.models.SingleVendorResponse
import com.example.iurankomplek.data.api.models.WorkOrderResponse
import com.example.iurankomplek.data.api.models.SingleWorkOrderResponse
import com.example.iurankomplek.data.api.requests.VendorWorkOrderRequest
import com.example.iurankomplek.data.api.requests.AssignVendorRequest
import com.example.iurankomplek.data.api.requests.UpdateWorkOrderStatusRequest
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

interface ApiService {
    @GET("users")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getUsers(): Response<UserResponse>
    
    @GET("pemanfaatan")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getPemanfaatan(): Response<PemanfaatanResponse>
    
    // Communication endpoints
    @GET("announcements")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getAnnouncements(): Response<List<Announcement>>
    
    @GET("messages")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getMessages(@Query("userId") userId: String): Response<List<Message>>
    
    @GET("messages/{receiverId}")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getMessagesWithUser(@Path("receiverId") receiverId: String, @Query("senderId") senderId: String): Response<List<Message>>
    
    @POST("messages")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun sendMessage(@Query("senderId") senderId: String, @Query("receiverId") receiverId: String, @Query("content") content: String): Response<Message>
    
    @GET("community-posts")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getCommunityPosts(): Response<List<CommunityPost>>
    
    @POST("community-posts")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun createCommunityPost(@Query("authorId") authorId: String, @Query("title") title: String, @Query("content") content: String, @Query("category") category: String): Response<CommunityPost>
    
    // Payment endpoints
    @POST("payments/initiate")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun initiatePayment(
        @Query("amount") amount: String,
        @Query("description") description: String,
        @Query("customerId") customerId: String,
        @Query("paymentMethod") paymentMethod: String
    ): Response<PaymentResponse>
    
    @GET("payments/{id}/status")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getPaymentStatus(@Path("id") id: String): Response<PaymentStatusResponse>
    
    @POST("payments/{id}/confirm")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun confirmPayment(@Path("id") id: String): Response<PaymentConfirmationResponse>
    
    // Vendor Management endpoints
    @GET("vendors")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getVendors(): Response<VendorResponse>
    
    @GET("vendors/{id}")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getVendor(@Path("id") id: String): Response<SingleVendorResponse>
    
    @POST("vendors")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun createVendor(
        @Query("name") name: String,
        @Query("contactPerson") contactPerson: String,
        @Query("phoneNumber") phoneNumber: String,
        @Query("email") email: String,
        @Query("specialty") specialty: String,
        @Query("address") address: String,
        @Query("licenseNumber") licenseNumber: String,
        @Query("insuranceInfo") insuranceInfo: String,
        @Query("contractStart") contractStart: String,
        @Query("contractEnd") contractEnd: String
    ): Response<SingleVendorResponse>
    
    @PUT("vendors/{id}")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun updateVendor(
        @Path("id") id: String,
        @Query("name") name: String,
        @Query("contactPerson") contactPerson: String,
        @Query("phoneNumber") phoneNumber: String,
        @Query("email") email: String,
        @Query("specialty") specialty: String,
        @Query("address") address: String,
        @Query("licenseNumber") licenseNumber: String,
        @Query("insuranceInfo") insuranceInfo: String,
        @Query("contractStart") contractStart: String,
        @Query("contractEnd") contractEnd: String,
        @Query("isActive") isActive: Boolean
    ): Response<SingleVendorResponse>
    
    // Work Order endpoints
    @GET("work-orders")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getWorkOrders(): Response<WorkOrderResponse>
    
    @GET("work-orders/{id}")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun getWorkOrder(@Path("id") id: String): Response<SingleWorkOrderResponse>
    
    @POST("work-orders")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun createWorkOrder(
        @Query("title") title: String,
        @Query("description") description: String,
        @Query("category") category: String,
        @Query("priority") priority: String,
        @Query("propertyId") propertyId: String,
        @Query("reporterId") reporterId: String,
        @Query("estimatedCost") estimatedCost: Double
    ): Response<SingleWorkOrderResponse>
    
    @PUT("work-orders/{id}/assign")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun assignVendorToWorkOrder(
        @Path("id") id: String,
        @Query("vendorId") vendorId: String,
        @Query("scheduledDate") scheduledDate: String?
    ): Response<SingleWorkOrderResponse>
    
    @PUT("work-orders/{id}/status")
    @Throws(IOException::class, SocketTimeoutException::class, UnknownHostException::class, SSLException::class)
    suspend fun updateWorkOrderStatus(
        @Path("id") id: String,
        @Query("status") status: String,
        @Query("notes") notes: String?
    ): Response<SingleWorkOrderResponse>
}