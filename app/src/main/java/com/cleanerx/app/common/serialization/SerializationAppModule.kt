package com.cleanerx.app.common.serialization

import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.cleanerx.app.common.serialization.*
import com.cleanerx.app.exclusion.core.types.Exclusion
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class SerializationAppModule {

    @Provides
    @Singleton
    fun moshi(
        @SerializationIO moshiIO: Moshi = SerializationIOModule().moshi()
    ): Moshi = moshiIO.newBuilder().apply {
        add(Exclusion.MOSHI_FACTORY)
    }.build()
}