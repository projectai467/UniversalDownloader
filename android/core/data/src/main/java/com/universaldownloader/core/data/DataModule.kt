package com.universaldownloader.core.data

import com.universaldownloader.core.domain.repository.AppRepository
import com.universaldownloader.core.domain.repository.DownloadRepository
import com.universaldownloader.core.data.download.DownloadRepositoryImpl
import com.universaldownloader.core.domain.repository.LibraryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun bindAppRepository(repository: AppRepositoryImpl): AppRepository
    @Binds
    abstract fun bindDownloadRepository(repository: DownloadRepositoryImpl): DownloadRepository
    @Binds
    abstract fun bindLibraryRepository(repository: LibraryRepositoryImpl): LibraryRepository
}
