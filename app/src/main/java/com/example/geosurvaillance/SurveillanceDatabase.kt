package com.example.geosurvaillance.data

import android.content.Context
import androidx.room.*
import com.example.geosurvaillance.model.GeoDummyData
import com.example.geosurvaillance.model.SurveillancePoint
import com.example.geosurvaillance.model.determineRiskLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "surveillance_points")
data class SurveillanceEntity(
    @PrimaryKey val id: String,
    val kecamatan: String,
    val kabupaten: String,
    val provinsi: String,
    val kategori: String,
    val jenisKasus: String,
    val jumlahKasus: Int,
    val satuan: String,
    val riskLevel: String,
    val latitude: Double,
    val longitude: Double,
    val rekomendasiUtama: String,
    val rekomendasiDetailRaw: String,
    val faskesTerdekat: String,
    val sumberData: String,
    val updatedAt: String
) {
    fun toDomain(): SurveillancePoint = SurveillancePoint(
        id = id,
        kecamatan = kecamatan,
        kabupaten = kabupaten,
        provinsi = provinsi,
        kategori = kategori,
        jenisKasus = jenisKasus,
        jumlahKasus = jumlahKasus,
        satuan = satuan,
        riskLevel = determineRiskLevel(jumlahKasus),
        latitude = latitude,
        longitude = longitude,
        rekomendasiUtama = rekomendasiUtama,
        rekomendasiDetail = rekomendasiDetailRaw.split("||").filter { it.isNotBlank() },
        faskesTerdekat = faskesTerdekat,
        sumberData = sumberData,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(point: SurveillancePoint): SurveillanceEntity {
            val computedRisk = determineRiskLevel(point.jumlahKasus)
            return SurveillanceEntity(
                id = point.id,
                kecamatan = point.kecamatan,
                kabupaten = point.kabupaten,
                provinsi = point.provinsi,
                kategori = point.kategori,
                jenisKasus = point.jenisKasus,
                jumlahKasus = point.jumlahKasus,
                satuan = point.satuan,
                riskLevel = computedRisk.name,
                latitude = point.latitude,
                longitude = point.longitude,
                rekomendasiUtama = point.rekomendasiUtama,
                rekomendasiDetailRaw = point.rekomendasiDetail.joinToString("||"),
                faskesTerdekat = point.faskesTerdekat,
                sumberData = point.sumberData,
                updatedAt = point.updatedAt
            )
        }
    }
}

@Dao
interface SurveillanceDao {
    @Query(
        """
        SELECT * FROM surveillance_points
        WHERE (:kategori = 'Semua Kategori' OR kategori = :kategori)
          AND (:provinsi = 'Semua Provinsi' OR provinsi = :provinsi)
          AND (:kabupaten = 'Semua Kabupaten' OR kabupaten = :kabupaten)
          AND (:query = '' 
               OR kecamatan LIKE '%' || :query || '%' 
               OR kabupaten LIKE '%' || :query || '%' 
               OR provinsi LIKE '%' || :query || '%' 
               OR jenisKasus LIKE '%' || :query || '%')
        ORDER BY CASE WHEN jumlahKasus >= 50 THEN 0 ELSE 1 END, jumlahKasus DESC
        """
    )
    fun observeFilteredPoints(
        kategori: String,
        provinsi: String,
        kabupaten: String,
        query: String
    ): Flow<List<SurveillanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SurveillanceEntity>)

    @Query("SELECT COUNT(*) FROM surveillance_points")
    suspend fun countPoints(): Int
}

@Database(entities = [SurveillanceEntity::class], version = 2, exportSchema = false)
abstract class GeoSurveillanceDatabase : RoomDatabase() {
    abstract fun surveillanceDao(): SurveillanceDao

    companion object {
        @Volatile
        private var INSTANCE: GeoSurveillanceDatabase? = null

        fun getDatabase(context: Context): GeoSurveillanceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GeoSurveillanceDatabase::class.java,
                    "geosurveillance_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class SurveillanceRepository(private val dao: SurveillanceDao) {
    suspend fun seedIfEmpty() {
        val currentCount = dao.countPoints()
        if (currentCount < GeoDummyData.surveillancePoints.size) {
            dao.insertAll(GeoDummyData.surveillancePoints.map { SurveillanceEntity.fromDomain(it) })
        }
    }

    fun getFilteredPoints(
        kategori: String,
        provinsi: String,
        kabupaten: String,
        query: String
    ): Flow<List<SurveillancePoint>> {
        return dao.observeFilteredPoints(kategori, provinsi, kabupaten, query.trim())
            .map { entities -> entities.map { it.toDomain() } }
    }
}
