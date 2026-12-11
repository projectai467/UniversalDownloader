# Gson models are consumed through Retrofit reflection, so their field names and
# generic signatures must survive shrinking.
-keep class com.universaldownloader.core.network.** { *; }

# Retrofit builds requests from annotations and generic return types at runtime.
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Room entities/DAOs are generated and referenced by annotations.
-keep class com.universaldownloader.core.database.** { *; }

# Hilt/WorkManager constructs workers reflectively.
-keep class com.universaldownloader.core.data.download.MediaDownloadWorker { *; }

# Gson reflects over these response types even when only their fields are read.
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}
