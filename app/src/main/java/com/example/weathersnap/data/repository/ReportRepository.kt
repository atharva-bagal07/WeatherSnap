package com.example.weathersnap.data.repository

import com.example.weathersnap.data.local.dao.ReportDao
import com.example.weathersnap.data.local.entity.ReportEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepository @Inject constructor(
    private val reportDao: ReportDao
) {
    fun getAllReports(): Flow<List<ReportEntity>> =
        reportDao.getAllReports()

    suspend fun saveReport(report: ReportEntity): Long =
        withContext(Dispatchers.IO) {
            reportDao.insertReport(report)
        }

    suspend fun deleteReport(id: Long) =
        withContext(Dispatchers.IO) {
            reportDao.deleteReport(id)
        }
}