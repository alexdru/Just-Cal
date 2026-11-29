package com.justcal.app.ui

import com.justcal.app.domain.DiaryRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface DebugDiaryAccess {
    fun diary(): DiaryRepository
}
