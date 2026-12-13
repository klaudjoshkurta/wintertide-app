package com.klaudjoshkurta.wintertide.domain.repository

import com.klaudjoshkurta.wintertide.domain.model.DailySurprise

interface SurpriseRepository {
    fun getSurprises(): List<DailySurprise>

    fun getSurprise(day: Int): DailySurprise?
}
