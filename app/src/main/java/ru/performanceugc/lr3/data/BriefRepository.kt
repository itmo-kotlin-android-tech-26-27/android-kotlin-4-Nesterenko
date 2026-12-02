package ru.performanceugc.lr3.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import ru.performanceugc.lr3.domain.model.Brief
import ru.performanceugc.lr3.domain.model.BusinessProfile
import ru.performanceugc.lr3.domain.model.Creator

interface BriefRepository {
    val creators: List<Creator>
    val briefs: Flow<List<Brief>>
    fun observeBrief(id: String): Flow<Brief?>
    suspend fun findBrief(id: String): Brief?
    suspend fun insertBrief(brief: Brief)
    suspend fun updateBrief(brief: Brief): Boolean
    suspend fun selectCreator(briefId: String, creatorId: String): Boolean
    suspend fun deleteBrief(id: String)
    val businesses: StateFlow<List<BusinessProfile>>
    fun saveBusiness(profile: BusinessProfile)
}
