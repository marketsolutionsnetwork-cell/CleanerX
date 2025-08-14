package com.cleanerx.app.common.areas.modules

import com.cleanerx.app.common.areas.DataArea

interface DataAreaModule {

    suspend fun firstPass(): Collection<DataArea> = emptySet()

    suspend fun secondPass(firstPass: Collection<DataArea>): Collection<DataArea> = emptySet()
}