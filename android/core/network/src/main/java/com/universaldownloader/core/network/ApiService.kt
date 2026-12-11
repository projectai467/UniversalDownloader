package com.universaldownloader.core.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("health")
    suspend fun health(): HealthResponse

    @GET("platforms")
    suspend fun platforms(): PlatformsResponse

    @GET("capabilities")
    suspend fun capabilities(): CapabilitiesResponse

    @POST("inspect")
    suspend fun inspect(@Body request: InspectRequest): InspectResponse
}

data class HealthResponse(
    val status: String,
    val service: String,
    val environment: String,
    val timestamp: String,
)

data class PlatformsResponse(val platforms: List<PlatformDescriptor>)

data class CapabilitiesResponse(val capabilities: List<CapabilityDescriptor>)

data class PlatformDescriptor(
    val id: String,
    val name: String,
    val domains: List<String>,
    val enabled: Boolean,
    val supportsInspection: Boolean,
    val supportsDownload: Boolean,
)

data class CapabilityDescriptor(
    val platform: String,
    val inspection: Boolean,
    val metadata: Boolean,
    val download: Boolean,
    val formats: Boolean,
    val qualitySelection: Boolean,
    val note: String,
)

data class InspectRequest(val url: String)

data class InspectResponse(
    val normalizedUrl: String,
    val platform: String,
    val platformName: String,
    val valid: Boolean,
    val downloadAvailable: Boolean,
    val metadata: MetadataStatus,
    val formats: List<FormatDescriptor>,
    val note: String,
    val capabilities: CapabilityDescriptor,
)

data class MetadataStatus(
    val status: String,
    val title: String?,
    val thumbnailUrl: String?,
    val durationSeconds: Long?,
)

data class FormatDescriptor(
    val id: String,
    val container: String,
    val mimeType: String,
    val quality: String,
    val sizeBytes: Long?,
)
