# Gson models are consumed through Retrofit reflection.
-keep class com.universaldownloader.core.network.** { *; }

# Room entities/DAOs are generated and referenced by annotations.
-keep class com.universaldownloader.core.database.** { *; }

# Hilt/WorkManager constructs workers reflectively.
-keep class com.universaldownloader.core.data.download.MediaDownloadWorker { *; }
