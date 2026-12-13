package com.klaudjoshkurta.wintertide.data.repository

import com.klaudjoshkurta.wintertide.data.content.AdventContentDataSource
import com.klaudjoshkurta.wintertide.domain.model.DailySurprise
import com.klaudjoshkurta.wintertide.domain.repository.SurpriseRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineSurpriseRepository @Inject constructor(
    private val contentDataSource: AdventContentDataSource,
) : SurpriseRepository {

    private val surprisesByDay: Map<Int, DailySurprise> by lazy {
        contentDataSource.surprises.associateBy { it.day }
    }

    override fun getSurprises(): List<DailySurprise> = contentDataSource.surprises

    override fun getSurprise(day: Int): DailySurprise? = surprisesByDay[day]
}
