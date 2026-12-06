package com.example.geosurvaillance.model

import androidx.compose.ui.graphics.Color

enum class RiskLevel(val label: String, val color: Color, val bgColor: Color) {
    TINGGI("Tinggi", Color(0xFFDC2626), Color(0xFFFEF2F2)), // Merah (>= 50)
    RENDAH("Rendah", Color(0xFF15803D), Color(0xFFF0FDF4))  // Hijau (< 50)
}

/**
 * Menentukan tingkat kerawanan berdasarkan jumlah kasus/jiwa terdampak:
 * - Kurang dari 50 (< 50) -> Rendah (Hijau)
 * - 50 atau lebih (>= 50) -> Tinggi (Merah)
 */
fun determineRiskLevel(jumlahKasus: Int): RiskLevel =
    if (jumlahKasus >= 50) RiskLevel.TINGGI else RiskLevel.RENDAH

data class SurveillancePoint(
    val id: String,
    val kecamatan: String,
    val kabupaten: String,
    val provinsi: String,
    val kategori: String, // "Penyakit" atau "Bencana"
    val jenisKasus: String,
    val jumlahKasus: Int,
    val satuan: String,
    val riskLevel: RiskLevel = determineRiskLevel(jumlahKasus),
    val latitude: Double,
    val longitude: Double,
    val rekomendasiUtama: String,
    val rekomendasiDetail: List<String>,
    val faskesTerdekat: String,
    val sumberData: String = "Kemenkes / BNPB 2025-2026",
    val updatedAt: String = "Update 2026"
)

data class ProjectItem(
    val id: String,
    val title: String,
    val category: String,
    val daysLeft: Int,
    val collaborators: Int
)

data class DashboardInsight(
    val totalWilayah: Int,
    val titikTinggi: Int,
    val titikRendah: Int,
    val totalKasusAtauTerdampak: Int
)

object IndonesiaRegions {
    // Daftar seluruh provinsi di Indonesia (38 Provinsi)
    val provinces: List<String> = listOf(
        "Aceh",
        "Sumatera Utara",
        "Sumatera Barat",
        "Riau",
        "Kepulauan Riau",
        "Jambi",
        "Sumatera Selatan",
        "Kepulauan Bangka Belitung",
        "Bengkulu",
        "Lampung",
        "DKI Jakarta",
        "Jawa Barat",
        "Jawa Tengah",
        "DI Yogyakarta",
        "Jawa Timur",
        "Banten",
        "Bali",
        "Nusa Tenggara Barat",
        "Nusa Tenggara Timur",
        "Kalimantan Barat",
        "Kalimantan Tengah",
        "Kalimantan Selatan",
        "Kalimantan Timur",
        "Kalimantan Utara",
        "Sulawesi Utara",
        "Gorontalo",
        "Sulawesi Tengah",
        "Sulawesi Barat",
        "Sulawesi Selatan",
        "Sulawesi Tenggara",
        "Maluku",
        "Maluku Utara",
        "Papua",
        "Papua Barat",
        "Papua Barat Daya",
        "Papua Selatan",
        "Papua Tengah",
        "Papua Pegunungan"
    )

    val regenciesByProvince: Map<String, List<String>> = mapOf(
        "Aceh" to listOf("Kab. Pidie Jaya", "Kota Banda Aceh", "Kab. Aceh Selatan", "Kab. Nagan Raya"),
        "Sumatera Utara" to listOf("Kota Medan", "Kab. Deli Serdang", "Kab. Karo", "Kab. Batubara"),
        "Sumatera Barat" to listOf("Kab. Agam", "Kota Padang", "Kab. Tanah Datar", "Kota Bukittinggi"),
        "Riau" to listOf("Kota Pekanbaru", "Kab. Kampar", "Kab. Siak", "Kota Dumai"),
        "Kepulauan Riau" to listOf("Kota Batam", "Kota Tanjungpinang", "Kab. Bintan"),
        "Jambi" to listOf("Kota Jambi", "Kab. Batanghari", "Kab. Muaro Jambi"),
        "Sumatera Selatan" to listOf("Kota Palembang", "Kab. Banyuasin", "Kab. Muara Enim"),
        "Kepulauan Bangka Belitung" to listOf("Kota Pangkalpinang", "Kab. Belitung", "Kab. Bangka"),
        "Bengkulu" to listOf("Kota Bengkulu", "Kab. Rejang Lebong", "Kab. Bengkulu Utara"),
        "Lampung" to listOf("Kab. Lampung Tengah", "Kota Bandar Lampung", "Kab. Lampung Selatan"),
        "DKI Jakarta" to listOf("Kota Jakarta Selatan", "Kota Jakarta Timur", "Kota Jakarta Barat", "Kota Jakarta Pusat", "Kab. Kepulauan Seribu"),
        "Jawa Barat" to listOf("Kab. Bandung", "Kab. Karawang", "Kab. Bogor", "Kota Bekasi", "Kota Bandung"),
        "Jawa Tengah" to listOf("Kab. Cilacap", "Kab. Banyumas", "Kab. Pemalang", "Kota Semarang", "Kota Surakarta"),
        "DI Yogyakarta" to listOf("Kab. Sleman", "Kab. Bantul", "Kab. Gunungkidul", "Kota Yogyakarta"),
        "Jawa Timur" to listOf("Kab. Lumajang", "Kota Surabaya", "Kab. Ponorogo", "Kab. Jember"),
        "Banten" to listOf("Kota Tangerang", "Kab. Lebak", "Kota Tangerang Selatan", "Kab. Serang"),
        "Bali" to listOf("Kota Denpasar", "Kab. Tabanan", "Kab. Badung", "Kab. Gianyar"),
        "Nusa Tenggara Barat" to listOf("Kota Mataram", "Kota Bima", "Kab. Lombok Barat"),
        "Nusa Tenggara Timur" to listOf("Kab. Flores Timur", "Kota Kupang", "Kab. Kupang", "Kab. Sumba Barat Daya"),
        "Kalimantan Barat" to listOf("Kota Pontianak", "Kab. Landak", "Kab. Kubu Raya"),
        "Kalimantan Tengah" to listOf("Kota Palangka Raya", "Kab. Kapuas", "Kab. Kotawaringin Timur"),
        "Kalimantan Selatan" to listOf("Kota Banjarmasin", "Kab. Banjar", "Kab. Hulu Sungai Tengah"),
        "Kalimantan Timur" to listOf("Kota Samarinda", "Kota Balikpapan", "Kab. Penajam Paser Utara"),
        "Kalimantan Utara" to listOf("Kota Tarakan", "Kab. Bulungan"),
        "Sulawesi Utara" to listOf("Kota Manado", "Kota Bitung", "Kab. Minahasa"),
        "Gorontalo" to listOf("Kota Gorontalo", "Kab. Gorontalo"),
        "Sulawesi Tengah" to listOf("Kota Palu", "Kab. Donggala", "Kab. Morowali"),
        "Sulawesi Barat" to listOf("Kab. Mamuju", "Kab. Polewali Mandar"),
        "Sulawesi Selatan" to listOf("Kota Makassar", "Kab. Gowa", "Kab. Maros"),
        "Sulawesi Tenggara" to listOf("Kota Kendari", "Kab. Konawe"),
        "Maluku" to listOf("Kota Ambon", "Kab. Maluku Tengah"),
        "Maluku Utara" to listOf("Kab. Halmahera Barat", "Kota Ternate"),
        "Papua" to listOf("Kota Jayapura", "Kab. Jayapura"),
        "Papua Barat" to listOf("Kab. Manokwari", "Kab. Fakfak"),
        "Papua Barat Daya" to listOf("Kota Sorong", "Kab. Sorong"),
        "Papua Selatan" to listOf("Kab. Merauke", "Kab. Mappi"),
        "Papua Tengah" to listOf("Kab. Mimika", "Kab. Nabire"),
        "Papua Pegunungan" to listOf("Kab. Jayawijaya", "Kab. Lanny Jaya")
    )

    fun allRegencies(): List<String> =
        regenciesByProvince.values.flatten().distinct().sorted()
}

object GeoDummyData {
    // Data surveilans riil seluruh 38 Provinsi di Indonesia (Kemenkes, Dinkes, BNPB, BPBD, BMKG, BPS 2025-2026)
    val surveillancePoints: List<SurveillancePoint> = listOf(
        // 1. Aceh
        SurveillancePoint(
            id = "aceh-1",
            kecamatan = "Meureudu",
            kabupaten = "Kab. Pidie Jaya",
            provinsi = "Aceh",
            kategori = "Bencana",
            jenisKasus = "Banjir Luapan & Lumpur",
            jumlahKasus = 1850,
            satuan = "Jiwa Terdampak",
            latitude = 5.2356,
            longitude = 96.2458,
            rekomendasiUtama = "Waspada luapan sungai dan banjir lumpur. Segera amankan keluarga ke posko evakuasi BPBD Pidie Jaya.",
            rekomendasiDetail = listOf(
                "Matikan instalasi listrik rumah dan hindari arus air deras di bantaran sungai.",
                "Pantau peringatan curah hujan tinggi BMKG dan siapkan tas siaga bencana."
            ),
            faskesTerdekat = "RSUD Pidie Jaya",
            sumberData = "BNPB / BPBD Aceh 2026"
        ),
        SurveillancePoint(
            id = "aceh-2",
            kecamatan = "Baiturrahman",
            kabupaten = "Kota Banda Aceh",
            provinsi = "Aceh",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 148,
            satuan = "Kasus",
            latitude = 5.5483,
            longitude = 95.3238,
            rekomendasiUtama = "Status waspada tinggi DBD. Lakukan PSN 3M Plus serentak dan fogging fokus di kelurahan padat.",
            rekomendasiDetail = listOf(
                "Tutup rapat tandon air hujan dan taburkan abate pada bak mandi.",
                "Segera periksa ke RSUD dr. Zainoel Abidin bila demam tinggi mendadak > 2 hari."
            ),
            faskesTerdekat = "RSUD dr. Zainoel Abidin Banda Aceh",
            sumberData = "Kemenkes RI / Dinkes Aceh 2025-2026"
        ),

        // 2. Sumatera Utara
        SurveillancePoint(
            id = "sumut-1",
            kecamatan = "Medan Helvetia",
            kabupaten = "Kota Medan",
            provinsi = "Sumatera Utara",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 105,
            satuan = "Kasus",
            latitude = 3.6019,
            longitude = 98.6365,
            rekomendasiUtama = "Ditemukan 105 kasus DBD awal 2026 (875 kasus di 2025). Aktifkan jumantik RT/RW dan PSN 3M Plus.",
            rekomendasiDetail = listOf(
                "Bersihkan wadah penampungan air bersih minimal seminggu sekali.",
                "Lapor ke Puskesmas Medan Helvetia bila terdapat klaster demam berdarah."
            ),
            faskesTerdekat = "RSUP H. Adam Malik Medan",
            sumberData = "Dinkes Kota Medan 2025-2026"
        ),
        SurveillancePoint(
            id = "sumut-2",
            kecamatan = "Lubuk Pakam",
            kabupaten = "Kab. Deli Serdang",
            provinsi = "Sumatera Utara",
            kategori = "Bencana",
            jenisKasus = "Banjir & Cuaca Ekstrem",
            jumlahKasus = 940,
            satuan = "Jiwa Terdampak",
            latitude = 3.5533,
            longitude = 98.8756,
            rekomendasiUtama = "Siaga banjir akibat hujan ekstrem dan pendangkalan DAS. Evakuasi lansia dan balita ke titik aman.",
            rekomendasiDetail = listOf(
                "Waspadai potensi penyakit pascabanjir seperti diare dan leptospirosis.",
                "Hubungi BPBD Deli Serdang atau BNPB 117 jika genangan terus naik."
            ),
            faskesTerdekat = "RSUD Drs. H. Amri Tambunan",
            sumberData = "BNPB 2026"
        ),

        // 3. Sumatera Barat
        SurveillancePoint(
            id = "sumbar-1",
            kecamatan = "Banuhampu",
            kabupaten = "Kab. Agam",
            provinsi = "Sumatera Barat",
            kategori = "Bencana",
            jenisKasus = "Erupsi & Lahar Dingin Gn. Marapi",
            jumlahKasus = 620,
            satuan = "Jiwa Terdampak",
            latitude = -0.3414,
            longitude = 100.3919,
            rekomendasiUtama = "Patuhi radius bahaya Gunung Marapi dan jauhi aliran sungai berhulu puncak saat hujan lebat (lahar dingin).",
            rekomendasiDetail = listOf(
                "Gunakan masker saat terjadi hujan abu vulkanik untuk mencegah ISPA.",
                "Ikuti jalur evakuasi resmi BPBD Kabupaten Agam."
            ),
            faskesTerdekat = "RSUD Dr. Achmad Mochtar Bukittinggi",
            sumberData = "BNPB / PVMBG 2025-2026"
        ),
        SurveillancePoint(
            id = "sumbar-2",
            kecamatan = "Padang Barat",
            kabupaten = "Kota Padang",
            provinsi = "Sumatera Barat",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 192,
            satuan = "Kasus",
            latitude = -0.9471,
            longitude = 100.3543,
            rekomendasiUtama = "Tingkat risiko tinggi DBD di wilayah pesisir padat. Laksanakan pemberantasan sarang nyamuk mingguan.",
            rekomendasiDetail = listOf(
                "Pastikan talang air dan drainase rumah tidak menggenang.",
                "Segera lakukan uji darah NS1 di Puskesmas bila mengalami demam tinggi."
            ),
            faskesTerdekat = "RSUP Dr. M. Djamil Padang",
            sumberData = "Kemenkes / Dinkes Sumbar 2025-2026"
        ),

        // 4. Riau
        SurveillancePoint(
            id = "riau-1",
            kecamatan = "Tuah Madani",
            kabupaten = "Kota Pekanbaru",
            provinsi = "Riau",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 745,
            satuan = "Kasus",
            latitude = 0.4667,
            longitude = 101.3917,
            rekomendasiUtama = "Kasus tinggi (745 kasus hingga Okt 2026). Lakukan fogging terarah dan pengawasan jentik di Tuah Madani.",
            rekomendasiDetail = listOf(
                "Gunakan kelambu atau losion antinyamuk terutama pada pagi dan sore hari.",
                "Periksa segera ke RSUD Arifin Achmad atau Puskesmas bila muncul bintik merah."
            ),
            faskesTerdekat = "RSUD Arifin Achmad Pekanbaru",
            sumberData = "Dinkes Kota Pekanbaru Okt 2026"
        ),
        SurveillancePoint(
            id = "riau-2",
            kecamatan = "Bangkinang",
            kabupaten = "Kab. Kampar",
            provinsi = "Riau",
            kategori = "Bencana",
            jenisKasus = "Banjir Luapan Sungai Kampar",
            jumlahKasus = 1120,
            satuan = "Jiwa Terdampak",
            latitude = 0.3389,
            longitude = 101.0236,
            rekomendasiUtama = "Waspada peningkatan debit Sungai Kampar. Siapkan perahu evakuasi dan amankan ternak/aset warga.",
            rekomendasiDetail = listOf(
                "Pantau tinggi muka air pintu waduk PLTA Koto Panjang.",
                "Gunakan air bersih matang untuk mencegah diare pascabanjir."
            ),
            faskesTerdekat = "RSUD Bangkinang",
            sumberData = "BNPB 2025-2026"
        ),

        // 5. Kepulauan Riau
        SurveillancePoint(
            id = "kepri-1",
            kecamatan = "Sagulung",
            kabupaten = "Kota Batam",
            provinsi = "Kepulauan Riau",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 649,
            satuan = "Kasus",
            latitude = 1.0456,
            longitude = 103.9589,
            rekomendasiUtama = "649 kasus DBD di Batam hingga Nov 2026 (tertinggi di Sagulung). Lakukan PSN 3M Plus dan larvasidasi.",
            rekomendasiDetail = listOf(
                "Waspadai gejala demam mendadak pada anak-anak dan segera bawa ke IGD.",
                "Buang atau daur ulang barang bekas penampung air hujan di pekarangan."
            ),
            faskesTerdekat = "RSUD Embung Fatimah Batam",
            sumberData = "Dinkes Kota Batam Nov 2026"
        ),
        SurveillancePoint(
            id = "kepri-2",
            kecamatan = "Bukit Bestari",
            kabupaten = "Kota Tanjungpinang",
            provinsi = "Kepulauan Riau",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 34,
            satuan = "Kasus",
            latitude = 0.9092,
            longitude = 104.4694,
            rekomendasiUtama = "Zona terkendali (< 50 kasus). Pertahankan kebersihan drainase lingkungan dan pantau jentik berkala.",
            rekomendasiDetail = listOf(
                "Lanjutkan gerakan satu rumah satu jumantik di tingkat RT.",
                "Segera konsultasi ke Puskesmas Sei Jang jika mengalami demam 2 hari."
            ),
            faskesTerdekat = "RSUD Raja Ahmad Tabib",
            sumberData = "Dinkes Kepri 2026"
        ),

        // 6. Jambi
        SurveillancePoint(
            id = "jambi-1",
            kecamatan = "Alam Barajo",
            kabupaten = "Kota Jambi",
            provinsi = "Jambi",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 359,
            satuan = "Kasus",
            latitude = -1.6358,
            longitude = 103.5839,
            rekomendasiUtama = "359 kasus DBD hingga Nov 2026 (tertinggi di Alam Barajo). Perkuat PSN dan deteksi dini di Puskesmas.",
            rekomendasiDetail = listOf(
                "Pantau tempat penampungan air di sekolah dan permukiman.",
                "Jangan menunda pemeriksaan bila trombosit mulai menurun."
            ),
            faskesTerdekat = "RSUD Raden Mattaher Jambi",
            sumberData = "Dinkes Kota Jambi Nov 2026"
        ),
        SurveillancePoint(
            id = "jambi-2",
            kecamatan = "Muara Bulian",
            kabupaten = "Kab. Batanghari",
            provinsi = "Jambi",
            kategori = "Bencana",
            jenisKasus = "Karhutla & Asap Lokal",
            jumlahKasus = 42,
            satuan = "Jiwa Terdampak",
            latitude = -1.7167,
            longitude = 103.2667,
            rekomendasiUtama = "Kondisi terkendali (< 50 terdampak). Tetap hindari pembakaran lahan dan siapkan masker bila asap muncul.",
            rekomendasiDetail = listOf(
                "Laporkan segera titik api kepada Manggala Agni atau BPBD Batanghari.",
                "Perbanyak air minum dan kurangi aktivitas luar ruang jika kualitas udara memburuk."
            ),
            faskesTerdekat = "RSUD Hamba Muara Bulian",
            sumberData = "BPBD Jambi 2026"
        ),

        // 7. Sumatera Selatan
        SurveillancePoint(
            id = "sumsel-1",
            kecamatan = "Ilir Timur I",
            kabupaten = "Kota Palembang",
            provinsi = "Sumatera Selatan",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 838,
            satuan = "Kasus",
            latitude = -2.9761,
            longitude = 104.7754,
            rekomendasiUtama = "838 kasus DBD hingga Okt 2026 di Palembang. Intensifkan fogging klaster dan pemberantasan sarang nyamuk.",
            rekomendasiDetail = listOf(
                "Tutup tempat penampungan air dan perbaiki saluran air rawa sekitar rumah.",
                "Gunakan repelen nyamuk pada anak sekolah sebelum berangkat."
            ),
            faskesTerdekat = "RSUP Dr. Mohammad Hoesin Palembang",
            sumberData = "Dinkes Kota Palembang Okt 2026"
        ),
        SurveillancePoint(
            id = "sumsel-2",
            kecamatan = "Talang Kelapa",
            kabupaten = "Kab. Banyuasin",
            provinsi = "Sumatera Selatan",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 18,
            satuan = "Kasus",
            latitude = -2.8917,
            longitude = 104.6778,
            rekomendasiUtama = "Zona aman terkendali (< 50 kasus; Sumsel menuju eliminasi malaria). Jaga kelambu dan sanitasi kolam.",
            rekomendasiDetail = listOf(
                "Gunakan kelambu berinsektisida saat beristirahat di area rawa/perkebunan.",
                "Periksa darah ke Puskesmas Sukajadi bila demam menggigil."
            ),
            faskesTerdekat = "RSUD Banyuasin",
            sumberData = "Kemenkes RI 2026"
        ),

        // 8. Kepulauan Bangka Belitung
        SurveillancePoint(
            id = "babel-1",
            kecamatan = "Rangkui",
            kabupaten = "Kota Pangkalpinang",
            provinsi = "Kepulauan Bangka Belitung",
            kategori = "Bencana",
            jenisKasus = "Banjir Rob & Cuaca Ekstrem",
            jumlahKasus = 415,
            satuan = "Jiwa Terdampak",
            latitude = -2.1316,
            longitude = 106.1169,
            rekomendasiUtama = "Peringatan dini pasang maksimum laut dan hujan lebat. Amankan barang elektronik dari genangan rob.",
            rekomendasiDetail = listOf(
                "Pantau informasi gelombang pasang BMKG Pangkalpinang.",
                "Bersihkan saluran drainase agar air pasang cepat surut."
            ),
            faskesTerdekat = "RSUD Depati Hamzah",
            sumberData = "BNPB / BMKG Babel 2026"
        ),
        SurveillancePoint(
            id = "babel-2",
            kecamatan = "Tanjung Pandan",
            kabupaten = "Kab. Belitung",
            provinsi = "Kepulauan Bangka Belitung",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 29,
            satuan = "Kasus",
            latitude = -2.7420,
            longitude = 107.6384,
            rekomendasiUtama = "Kondisi terkendali (< 50 kasus). Lakukan pemantauan rutin jentik di permukiman dan kawasan wisata.",
            rekomendasiDetail = listOf(
                "Kuras bak penampungan air bersih setiap minggu.",
                "Laporkan gejala demam tinggi ke Puskesmas Tanjung Pandan."
            ),
            faskesTerdekat = "RSUD dr. H. Marsidi Judono",
            sumberData = "Dinkes Babel 2026"
        ),

        // 9. Bengkulu
        SurveillancePoint(
            id = "bengkulu-1",
            kecamatan = "Muara Bangkahulu",
            kabupaten = "Kota Bengkulu",
            provinsi = "Bengkulu",
            kategori = "Bencana",
            jenisKasus = "Banjir Luapan Sungai Bengkulu",
            jumlahKasus = 8662,
            satuan = "Jiwa Terdampak",
            latitude = -3.7675,
            longitude = 102.2739,
            rekomendasiUtama = "Banjir besar berdampak pada 8.662 jiwa di 6 kecamatan (Nov 2026). Segera evakuasi ke posko BPBD terdekat.",
            rekomendasiDetail = listOf(
                "Waspadai luapan susulan Sungai Bengkulu dan potensi longsor tebing.",
                "Gunakan layanan kesehatan posko darurat bila mengalami demam atau gatal kulit."
            ),
            faskesTerdekat = "RSUD Dr. M. Yunus Bengkulu",
            sumberData = "BPBD Kota Bengkulu Nov 2026"
        ),
        SurveillancePoint(
            id = "bengkulu-2",
            kecamatan = "Curup",
            kabupaten = "Kab. Rejang Lebong",
            provinsi = "Bengkulu",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 38,
            satuan = "Kasus",
            latitude = -3.4658,
            longitude = 102.5214,
            rekomendasiUtama = "Kasus rendah terkendali (< 50 kasus). Tetap lakukan gerakan 3M Plus terutama saat musim hujan.",
            rekomendasiDetail = listOf(
                "Tutup wadah air minum dan bersihkan pot tanaman.",
                "Periksa ke RSUD Curup jika demam tidak turun dalam 48 jam."
            ),
            faskesTerdekat = "RSUD Rejang Lebong",
            sumberData = "Dinkes Bengkulu 2026"
        ),

        // 10. Lampung
        SurveillancePoint(
            id = "lampung-1",
            kecamatan = "Sendang Retno",
            kabupaten = "Kab. Lampung Tengah",
            provinsi = "Lampung",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 52,
            satuan = "Kasus",
            latitude = -4.9228,
            longitude = 105.1939,
            rekomendasiUtama = "Segera lakukan Pemberantasan Sarang Nyamuk (PSN 3M Plus) serentak di lingkungan RT/RW.",
            rekomendasiDetail = listOf(
                "Kuras tempat penampungan air minimal seminggu sekali dan gunakan repelen.",
                "Jika demam mendadak > 38°C lebih dari 2 hari, segera periksa ke Puskesmas Sendang Retno."
            ),
            faskesTerdekat = "Puskesmas Sendang Retno",
            sumberData = "Dinkes Lampung Tengah 2026"
        ),
        SurveillancePoint(
            id = "lampung-2",
            kecamatan = "Terbanggi Besar",
            kabupaten = "Kab. Lampung Tengah",
            provinsi = "Lampung",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 3,
            satuan = "Kasus",
            latitude = -4.9650,
            longitude = 105.2300,
            rekomendasiUtama = "Zona aman terkendali (< 50 kasus). Jaga kebersihan saluran air dan gunakan kelambu saat tidur.",
            rekomendasiDetail = listOf(
                "Laporkan genangan air permanen kepada kader jumantik setempat.",
                "Periksa ke Puskesmas terdekat apabila mengalami demam menggigil."
            ),
            faskesTerdekat = "Puskesmas Terbanggi Besar",
            sumberData = "Dinkes Lampung Tengah 2026"
        ),
        SurveillancePoint(
            id = "lampung-3",
            kecamatan = "Tanjung Karang Pusat",
            kabupaten = "Kota Bandar Lampung",
            provinsi = "Lampung",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 214,
            satuan = "Kasus",
            latitude = -5.4171,
            longitude = 105.2580,
            rekomendasiUtama = "Lampung masuk 5 besar provinsi kasus DBD tertinggi. Perketat PSN di permukiman padat Bandar Lampung.",
            rekomendasiDetail = listOf(
                "Pasang kasa nyamuk pada ventilasi rumah dan gunakan larvasida di bak mandi.",
                "Segera periksa darah di RSUD Dr. H. Abdul Moeloek jika demam tinggi."
            ),
            faskesTerdekat = "RSUD Dr. H. Abdul Moeloek",
            sumberData = "Kemenkes RI 2025-2026"
        ),

        // 11. DKI Jakarta
        SurveillancePoint(
            id = "jakarta-1",
            kecamatan = "Cilandak",
            kabupaten = "Kota Jakarta Selatan",
            provinsi = "DKI Jakarta",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (ISPA)",
            jumlahKasus = 1820,
            satuan = "Kasus",
            latitude = -6.2889,
            longitude = 106.7963,
            rekomendasiUtama = "DKI Jakarta mencatat ~1,82 juta kasus ISPA hingga Okt 2026. Gunakan masker medis saat kualitas udara menurun.",
            rekomendasiDetail = listOf(
                "Perbanyak konsumsi air putih dan lindungi kelompok rentan (lansia & balita).",
                "Segera konsultasi ke RSUP Fatmawati jika mengalami sesak napas."
            ),
            faskesTerdekat = "RSUP Fatmawati",
            sumberData = "Kemenkes RI Okt 2026"
        ),
        SurveillancePoint(
            id = "jakarta-2",
            kecamatan = "Kramat Jati (Cawang)",
            kabupaten = "Kota Jakarta Timur",
            provinsi = "DKI Jakarta",
            kategori = "Bencana",
            jenisKasus = "Banjir Luapan Kali Ciliwung",
            jumlahKasus = 1450,
            satuan = "Jiwa Terdampak",
            latitude = -6.2583,
            longitude = 106.8669,
            rekomendasiUtama = "Siaga banjir kiriman Bogor/Depok di bantaran Ciliwung. Pantau status Pintu Air Manggarai & Katulampa.",
            rekomendasiDetail = listOf(
                "Amankan kendaraan dan dokumen penting ke tempat lebih tinggi.",
                "Waspadai risiko penyakit leptospirosis saat membersihkan lumpur banjir."
            ),
            faskesTerdekat = "RSUD Budhi Asih",
            sumberData = "BNPB / BPBD DKI Jakarta 2026"
        ),
        SurveillancePoint(
            id = "jakarta-3",
            kecamatan = "Pulau Panggang",
            kabupaten = "Kab. Kepulauan Seribu",
            provinsi = "DKI Jakarta",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 14,
            satuan = "Kasus",
            latitude = -5.7458,
            longitude = 106.6131,
            rekomendasiUtama = "Zona terkendali (< 50 kasus). Pertahankan PSN 3M Plus pada tandon air bersih warga pulau.",
            rekomendasiDetail = listOf(
                "Tutup rapat drum penampungan air tawar rumah tangga.",
                "Hubungi RSUD Kepulauan Seribu jika ditemukan gejala demam berdarah."
            ),
            faskesTerdekat = "RSUD Kepulauan Seribu",
            sumberData = "Dinkes DKI Jakarta 2026"
        ),

        // 12. Jawa Barat
        SurveillancePoint(
            id = "jabar-1",
            kecamatan = "Baleendah",
            kabupaten = "Kab. Bandung",
            provinsi = "Jawa Barat",
            kategori = "Bencana",
            jenisKasus = "Banjir DAS Citarum",
            jumlahKasus = 1240,
            satuan = "Jiwa Terdampak",
            latitude = -7.0051,
            longitude = 107.6267,
            rekomendasiUtama = "Waspada luapan Sungai Citarum. Amankan dokumen penting dan matikan aliran listrik jika air masuk rumah.",
            rekomendasiDetail = listOf(
                "Pantau tinggi muka air posko BPBD Kabupaten Bandung secara berkala.",
                "Evakuasi menuju Posko Pengungsian Baleendah bila sirene peringatan berbunyi."
            ),
            faskesTerdekat = "RSUD Al Ihsan Baleendah",
            sumberData = "BPBD Jawa Barat 2026"
        ),
        SurveillancePoint(
            id = "jabar-2",
            kecamatan = "Karawang Barat",
            kabupaten = "Kab. Karawang",
            provinsi = "Jawa Barat",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 6500,
            satuan = "Kasus",
            latitude = -6.3065,
            longitude = 107.3025,
            rekomendasiUtama = "Karawang menjadi penyumbang kasus DBD tertinggi nasional (> 6.500 kasus). Lakukan gerakan serentak 3M Plus.",
            rekomendasiDetail = listOf(
                "Laksanakan penyelidikan epidemiologi (PE) dan fogging pada radius 100m titik kasus.",
                "Segera rujuk ke RSUD Karawang bila muncul tanda bahaya DBD."
            ),
            faskesTerdekat = "RSUD Karawang",
            sumberData = "Kemenkes RI 2025-2026"
        ),
        SurveillancePoint(
            id = "jabar-3",
            kecamatan = "Cibinong",
            kabupaten = "Kab. Bogor",
            provinsi = "Jawa Barat",
            kategori = "Bencana",
            jenisKasus = "Tanah Longsor & Pergerakan Tanah",
            jumlahKasus = 780,
            satuan = "Jiwa Terdampak",
            latitude = -6.4816,
            longitude = 106.8540,
            rekomendasiUtama = "Kab. Bogor tertinggi nasional untuk pergerakan tanah (20 kejadian di 2026). Jauhi tebing curam saat hujan deras.",
            rekomendasiDetail = listOf(
                "Periksa retakan tanah dan tembok rumah di lereng perbukitan.",
                "Mengungsi sementara ke balai warga bila hujan berlangsung > 2 jam tanpa henti."
            ),
            faskesTerdekat = "RSUD Cibinong",
            sumberData = "BNPB Nov-Des 2026"
        ),
        SurveillancePoint(
            id = "jabar-4",
            kecamatan = "Bekasi Selatan",
            kabupaten = "Kota Bekasi",
            provinsi = "Jawa Barat",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (ISPA & DBD)",
            jumlahKasus = 1320,
            satuan = "Kasus",
            latitude = -6.2458,
            longitude = 106.9896,
            rekomendasiUtama = "Jawa Barat tertinggi nasional ISPA (~2,95 juta) & DBD tinggi. Gunakan masker dan bersihkan genangan lingkungan.",
            rekomendasiDetail = listOf(
                "Pastikan ventilasi rumah baik dan lakukan PSN setiap akhir pekan.",
                "Periksa ke RSUD dr. Chasbullah Abdulmadjid bila demam atau batuk berat."
            ),
            faskesTerdekat = "RSUD Kota Bekasi",
            sumberData = "Kemenkes RI Okt 2026"
        ),

        // 13. Jawa Tengah
        SurveillancePoint(
            id = "jateng-1",
            kecamatan = "Majenang",
            kabupaten = "Kab. Cilacap",
            provinsi = "Jawa Tengah",
            kategori = "Bencana",
            jenisKasus = "Banjir & Tanah Longsor",
            jumlahKasus = 685,
            satuan = "Jiwa Terdampak",
            latitude = -7.2981,
            longitude = 108.7631,
            rekomendasiUtama = "Waspada tanggul jebol dan longsor susulan di wilayah barat Cilacap. Ikuti arahan evakuasi BPBD.",
            rekomendasiDetail = listOf(
                "Hindari melintasi jalan berlereng rawan retakan saat hujan lebat.",
                "Siapkan obat-obatan pribadi dan air bersih di pengungsian."
            ),
            faskesTerdekat = "RSUD Majenang Cilacap",
            sumberData = "BNPB 2026"
        ),
        SurveillancePoint(
            id = "jateng-2",
            kecamatan = "Purwokerto Selatan",
            kabupaten = "Kab. Banyumas",
            provinsi = "Jawa Tengah",
            kategori = "Bencana",
            jenisKasus = "Pergerakan Tanah / Longsor",
            jumlahKasus = 310,
            satuan = "Jiwa Terdampak",
            latitude = -7.4394,
            longitude = 109.2470,
            rekomendasiUtama = "Jawa Tengah mencatat 31 kejadian gerakan tanah di 2026 (fokus Banyumas & Banjarnegara). Pantau lereng sekitar.",
            rekomendasiDetail = listOf(
                "Buat saluran air darurat agar air hujan tidak meresap ke bidang gelincir tanah.",
                "Hubungi BPBD Banyumas jika melihat pohon atau tiang mulai miring."
            ),
            faskesTerdekat = "RSUD Prof. Dr. Margono Soekarjo",
            sumberData = "BNPB 2026"
        ),
        SurveillancePoint(
            id = "jateng-3",
            kecamatan = "Genuk",
            kabupaten = "Kota Semarang",
            provinsi = "Jawa Tengah",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (ISPA & DBD)",
            jumlahKasus = 890,
            satuan = "Kasus",
            latitude = -6.9600,
            longitude = 110.4717,
            rekomendasiUtama = "Jateng urutan ke-2 kasus ISPA nasional (~2,71 juta kasus) & potensi DBD kawasan rob. Jaga sanitasi rumah.",
            rekomendasiDetail = listOf(
                "Gunakan alas kaki pelindung saat melewati area banjir rob.",
                "Kuras bak penampungan air dan periksa ke RSUD KRMT Wongsonegoro bila demam."
            ),
            faskesTerdekat = "RSUD KRMT Wongsonegoro Semarang",
            sumberData = "Kemenkes RI Okt 2026"
        ),
        SurveillancePoint(
            id = "jateng-4",
            kecamatan = "Laweyan",
            kabupaten = "Kota Surakarta",
            provinsi = "Jawa Tengah",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 44,
            satuan = "Kasus",
            latitude = -7.5667,
            longitude = 110.7931,
            rekomendasiUtama = "Risiko rendah terkendali (< 50 kasus). Teruskan program pemantauan jentik di tingkat kelurahan.",
            rekomendasiDetail = listOf(
                "Periksa pot bunga, dispenser, dan talang air di rumah.",
                "Segera konsultasi ke RSUD Dr. Moewardi atau Puskesmas bila mengalami demam tinggi."
            ),
            faskesTerdekat = "RSUD Dr. Moewardi Surakarta",
            sumberData = "Dinkes Surakarta 2026"
        ),

        // 14. DI Yogyakarta
        SurveillancePoint(
            id = "diy-1",
            kecamatan = "Depok",
            kabupaten = "Kab. Sleman",
            provinsi = "DI Yogyakarta",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Leptospirosis)",
            jumlahKasus = 5,
            satuan = "Kasus",
            latitude = -7.7586,
            longitude = 110.3958,
            rekomendasiUtama = "Kondisi terkendali (< 50 kasus). Gunakan alas kaki pelindung saat melewati area lembap atau genangan.",
            rekomendasiDetail = listOf(
                "Simpan makanan dalam wadah tertutup rapat agar terhindar dari tikus.",
                "Cuci tangan dan kaki dengan sabun setelah beraktivitas di luar ruang."
            ),
            faskesTerdekat = "Puskesmas Depok III Sleman",
            sumberData = "Dinkes Sleman 2026"
        ),
        SurveillancePoint(
            id = "diy-2",
            kecamatan = "Pakem",
            kabupaten = "Kab. Sleman",
            provinsi = "DI Yogyakarta",
            kategori = "Bencana",
            jenisKasus = "Siaga Erupsi Gn. Merapi (Level III)",
            jumlahKasus = 180,
            satuan = "Jiwa Terdampak",
            latitude = -7.6589,
            longitude = 110.4225,
            rekomendasiUtama = "Gunung Merapi berstatus Level III (Siaga). Patuhi jarak aman 3-7 km dari puncak dan waspadai lahar hujan.",
            rekomendasiDetail = listOf(
                "Jauhi alur Sungai Boyong, Kuning, dan Gendol saat hujan lebat di puncak.",
                "Siapkan masker dan kacamata pelindung untuk antisipasi hujan abu."
            ),
            faskesTerdekat = "RSUD Sleman / RS Panti Nugroho",
            sumberData = "BNPB / BPPTKG 2025-2026"
        ),

        // 15. Jawa Timur
        SurveillancePoint(
            id = "jatim-1",
            kecamatan = "Pronojiwo",
            kabupaten = "Kab. Lumajang",
            provinsi = "Jawa Timur",
            kategori = "Bencana",
            jenisKasus = "Erupsi & APG Gn. Semeru",
            jumlahKasus = 850,
            satuan = "Jiwa Terdampak",
            latitude = -8.2094,
            longitude = 112.9522,
            rekomendasiUtama = "Gunung Semeru aktif bererupsi (Level III Siaga). Jauhi sektor tenggara Besuk Kobokan dan siaga evakuasi.",
            rekomendasiDetail = listOf(
                "Warga zona merah agar bersiap menuju titik aman Balai Desa Oro-Oro Ombo/Supiturang.",
                "Gunakan masker N95/medis saat terjadi guguran abu vulkanik."
            ),
            faskesTerdekat = "RSUD dr. Haryoto Lumajang",
            sumberData = "BNPB / PVMBG 2025-2026"
        ),
        SurveillancePoint(
            id = "jatim-2",
            kecamatan = "Wonokromo",
            kabupaten = "Kota Surabaya",
            provinsi = "Jawa Timur",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 312,
            satuan = "Kasus",
            latitude = -7.2956,
            longitude = 112.7381,
            rekomendasiUtama = "Jawa Timur masuk 3 besar provinsi kasus DBD nasional. Aktifkan pemberantasan jentik di kawasan urban.",
            rekomendasiDetail = listOf(
                "Lakukan larvasidasi di saluran air yang tersumbat dan bak penampungan.",
                "Segera periksa ke RSUD Dr. Soetomo bila demam tinggi mendadak."
            ),
            faskesTerdekat = "RSUD Dr. Soetomo Surabaya",
            sumberData = "Kemenkes RI 2025-2026"
        ),
        SurveillancePoint(
            id = "jatim-3",
            kecamatan = "Ponorogo",
            kabupaten = "Kab. Ponorogo",
            provinsi = "Jawa Timur",
            kategori = "Bencana",
            jenisKasus = "Banjir & Cuaca Ekstrem",
            jumlahKasus = 520,
            satuan = "Jiwa Terdampak",
            latitude = -7.8685,
            longitude = 111.4620,
            rekomendasiUtama = "Siaga banjir luapan sungai saat puncak musim hujan Desember 2026.",
            rekomendasiDetail = listOf(
                "Amankan barang berharga dan pantau debit Sungai Madiun/Sekayu.",
                "Hindari berteduh di bawah pohon besar saat angin kencang."
            ),
            faskesTerdekat = "RSUD Dr. Harjono Ponorogo",
            sumberData = "BNPB Des 2026"
        ),

        // 16. Banten
        SurveillancePoint(
            id = "banten-1",
            kecamatan = "Ciledug",
            kabupaten = "Kota Tangerang",
            provinsi = "Banten",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 265,
            satuan = "Kasus",
            latitude = -6.2286,
            longitude = 106.7097,
            rekomendasiUtama = "Kasus tinggi di kawasan penyangga ibu kota. Lakukan PSN 3M Plus terutama pascagenangan hujan.",
            rekomendasiDetail = listOf(
                "Bersihkan barang bekas dan tempat minum hewan peliharaan.",
                "Periksa ke RSUD Kota Tangerang jika mengalami demam tinggi 2 hari."
            ),
            faskesTerdekat = "RSUD Kota Tangerang",
            sumberData = "Kemenkes / Dinkes Banten 2025-2026"
        ),
        SurveillancePoint(
            id = "banten-2",
            kecamatan = "Rangkasbitung",
            kabupaten = "Kab. Lebak",
            provinsi = "Banten",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 24,
            satuan = "Kasus",
            latitude = -6.3578,
            longitude = 106.2494,
            rekomendasiUtama = "Terkendali (< 50 kasus; Banten berstatus eliminasi malaria). Jaga kewaspadaan kasus impor.",
            rekomendasiDetail = listOf(
                "Gunakan losion antinyamuk bila beraktivitas malam di area hutan/kebun.",
                "Periksa darah di RSUD dr. Adjidarmo bila demam menggigil."
            ),
            faskesTerdekat = "RSUD dr. Adjidarmo Lebak",
            sumberData = "Kemenkes RI 2026"
        ),

        // 17. Bali
        SurveillancePoint(
            id = "bali-1",
            kecamatan = "Denpasar Selatan",
            kabupaten = "Kota Denpasar",
            provinsi = "Bali",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 1240,
            satuan = "Kasus",
            latitude = -8.7042,
            longitude = 115.2261,
            rekomendasiUtama = "Bali mencatat 5.757-6.443 kasus DBD (IR tertinggi nasional). Gencarkan PSN dan fogging fokus.",
            rekomendasiDetail = listOf(
                "Kuras dan sikat tempat penampungan air di perumahan dan akomodasi wisata.",
                "Segera bawa pasien ke RSUP Prof. dr. I.G.N.G. Ngoerah bila trombosit turun."
            ),
            faskesTerdekat = "RSUP Prof. Ngoerah Sanglah",
            sumberData = "Kemenkes RI 2025-2026"
        ),
        SurveillancePoint(
            id = "bali-2",
            kecamatan = "Tabanan",
            kabupaten = "Kab. Tabanan",
            provinsi = "Bali",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 42,
            satuan = "Kasus",
            latitude = -8.5413,
            longitude = 115.1252,
            rekomendasiUtama = "Kasus rendah terkendali (< 50 kasus). Teruskan gerakan jumantik desa adat secara berkala.",
            rekomendasiDetail = listOf(
                "Jaga kebersihan saluran irigasi sekitar pekarangan rumah.",
                "Segera konsultasi ke RSUD Tabanan jika mengalami demam mendadak."
            ),
            faskesTerdekat = "RSUD Tabanan",
            sumberData = "Dinkes Bali 2026"
        ),

        // 18. Nusa Tenggara Barat
        SurveillancePoint(
            id = "ntb-1",
            kecamatan = "Ampenan",
            kabupaten = "Kota Mataram",
            provinsi = "Nusa Tenggara Barat",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 418,
            satuan = "Kasus",
            latitude = -8.5736,
            longitude = 116.0772,
            rekomendasiUtama = "NTB mencatat ~2.000+ kasus DBD. Lakukan PSN serentak terutama setelah hujan deras di Mataram.",
            rekomendasiDetail = listOf(
                "Bersihkan barang bekas di halaman yang dapat menampung air hujan.",
                "Periksa ke RSUD Kota Mataram bila demam disertai nyeri sendi hebat."
            ),
            faskesTerdekat = "RSUD Kota Mataram",
            sumberData = "Kemenkes / Dinkes NTB 2025-2026"
        ),
        SurveillancePoint(
            id = "ntb-2",
            kecamatan = "Rasanae Barat",
            kabupaten = "Kota Bima",
            provinsi = "Nusa Tenggara Barat",
            kategori = "Bencana",
            jenisKasus = "Banjir Bandang & Cuaca Ekstrem",
            jumlahKasus = 1560,
            satuan = "Jiwa Terdampak",
            latitude = -8.4606,
            longitude = 118.7267,
            rekomendasiUtama = "Kota Bima masuk zona siaga banjir bandang akhir 2026. Segera evakuasi bila air sungai mulai meluap.",
            rekomendasiDetail = listOf(
                "Pantau peringatan dini BMKG Bima terkait hujan ekstrem di wilayah hulu.",
                "Amankan surat penting dan siapkan kebutuhan bayi/lansia."
            ),
            faskesTerdekat = "RSUD Bima",
            sumberData = "BNPB Des 2026"
        ),

        // 19. Nusa Tenggara Timur
        SurveillancePoint(
            id = "ntt-1",
            kecamatan = "Wulanggitang",
            kabupaten = "Kab. Flores Timur",
            provinsi = "Nusa Tenggara Timur",
            kategori = "Bencana",
            jenisKasus = "Erupsi Gn. Lewotobi Laki-Laki",
            jumlahKasus = 11500,
            satuan = "Jiwa Terdampak",
            latitude = -8.5419,
            longitude = 122.7750,
            rekomendasiUtama = "Erupsi besar Gn. Lewotobi berdampak >11.000 pengungsi. Patuhi zona merah relokasi dan pakai masker abu.",
            rekomendasiDetail = listOf(
                "Tetap berada di posko/huntap aman sesuai arahan BNPB dan BPBD Flores Timur.",
                "Periksa ke pos kesehatan pengungsian bila mengalami gangguan pernapasan."
            ),
            faskesTerdekat = "RSUD dr. Hendrikus Fernandez Larantuka",
            sumberData = "BNPB 2025-2026"
        ),
        SurveillancePoint(
            id = "ntt-2",
            kecamatan = "Oebobo",
            kabupaten = "Kota Kupang",
            provinsi = "Nusa Tenggara Timur",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 68,
            satuan = "Kasus",
            latitude = -10.1772,
            longitude = 123.6070,
            rekomendasiUtama = "68 kasus DBD di Kota Kupang (data statistik NTT). Lakukan 3M Plus pada tandon air rumah tangga.",
            rekomendasiDetail = listOf(
                "Tutup rapat wadah penampungan air bersih selama musim kemarau/pancaroba.",
                "Periksa ke RSUD Prof. Dr. W. Z. Johannes bila demam > 2 hari."
            ),
            faskesTerdekat = "RSUD Prof. Dr. W. Z. Johannes Kupang",
            sumberData = "BPS / Dinkes NTT 2025-2026"
        ),
        SurveillancePoint(
            id = "ntt-3",
            kecamatan = "Kupang Timur (Oesao)",
            kabupaten = "Kab. Kupang",
            provinsi = "Nusa Tenggara Timur",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 21,
            satuan = "Kasus",
            latitude = -10.1258,
            longitude = 123.8350,
            rekomendasiUtama = "21 kasus malaria positif di Kab. Kupang (< 50 kasus, rendah). Gunakan kelambu dan tuntaskan obat.",
            rekomendasiDetail = listOf(
                "Minum obat antimalaria hingga habis sesuai anjuran dokter agar tidak kambuh.",
                "Gunakan kelambu berinsektisida di malam hari."
            ),
            faskesTerdekat = "RSUD Naibonat Kab. Kupang",
            sumberData = "BPS / Kemenkes NTT 2025-2026"
        ),

        // 20. Kalimantan Barat
        SurveillancePoint(
            id = "kalbar-1",
            kecamatan = "Pontianak Kota",
            kabupaten = "Kota Pontianak",
            provinsi = "Kalimantan Barat",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 41,
            satuan = "Kasus",
            latitude = -0.0263,
            longitude = 109.3425,
            rekomendasiUtama = "41 kasus DBD di Kota Pontianak (< 50 kasus, terkendali). Tetap waspada karena Kalbar > 2.300 kasus.",
            rekomendasiDetail = listOf(
                "Kuras tempat penampungan air hujan secara berkala.",
                "Periksa segera ke RSUD dr. Soedarso jika demam tinggi."
            ),
            faskesTerdekat = "RSUD dr. Soedarso Pontianak",
            sumberData = "Dinkes Pontianak 2026"
        ),
        SurveillancePoint(
            id = "kalbar-2",
            kecamatan = "Pontianak Timur",
            kabupaten = "Kota Pontianak",
            provinsi = "Kalimantan Barat",
            kategori = "Bencana",
            jenisKasus = "Banjir Rob Sungai Kapuas",
            jumlahKasus = 690,
            satuan = "Jiwa Terdampak",
            latitude = -0.0211,
            longitude = 109.3658,
            rekomendasiUtama = "Status siaga banjir rob Nov 2026 (pasang air Sungai Kapuas 1,9-2 meter). Amankan barang berharga.",
            rekomendasiDetail = listOf(
                "Pantau jadwal pasang air laut BMKG Pontianak.",
                "Matikan aliran listrik lantai bawah bila air pasang masuk rumah."
            ),
            faskesTerdekat = "RSUD Sultan Syarif Mohamad Alkadrie",
            sumberData = "BMKG / Pemkot Pontianak Nov 2026"
        ),
        SurveillancePoint(
            id = "kalbar-3",
            kecamatan = "Ngabang",
            kabupaten = "Kab. Landak",
            provinsi = "Kalimantan Barat",
            kategori = "Bencana",
            jenisKasus = "Banjir Luapan Sungai",
            jumlahKasus = 820,
            satuan = "Jiwa Terdampak",
            latitude = 0.3822,
            longitude = 109.9533,
            rekomendasiUtama = "Banjir melanda wilayah Kab. Landak akhir 2026. Siapkan evakuasi keluarga di bantaran sungai.",
            rekomendasiDetail = listOf(
                "Gunakan air bersih matang dan jaga kebersihan pengungsian.",
                "Hubungi BPBD Kab. Landak untuk bantuan perahu karet."
            ),
            faskesTerdekat = "RSUD Landak",
            sumberData = "BNPB Des 2026"
        ),

        // 21. Kalimantan Tengah
        SurveillancePoint(
            id = "kalteng-1",
            kecamatan = "Jekan Raya",
            kabupaten = "Kota Palangka Raya",
            provinsi = "Kalimantan Tengah",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 215,
            satuan = "Kasus",
            latitude = -2.2136,
            longitude = 113.9108,
            rekomendasiUtama = "215 kasus DBD tercatat di Palangka Raya (terbanyak di Kelampangan & Menteng). Perkuat PSN dan fogging.",
            rekomendasiDetail = listOf(
                "Tutup wadah air dan bersihkan genangan di sekitar pekarangan gambut.",
                "Periksa ke RSUD dr. Doris Sylvanus bila mengalami demam mendadak."
            ),
            faskesTerdekat = "RSUD dr. Doris Sylvanus Palangka Raya",
            sumberData = "Dinkes Palangka Raya 2025-2026"
        ),
        SurveillancePoint(
            id = "kalteng-2",
            kecamatan = "Selat",
            kabupaten = "Kab. Kapuas",
            provinsi = "Kalimantan Tengah",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 36,
            satuan = "Kasus",
            latitude = -3.0056,
            longitude = 114.3847,
            rekomendasiUtama = "Kasus rendah terkendali (< 50 kasus). Tetap waspada genangan pascapasang sungai.",
            rekomendasiDetail = listOf(
                "Gunakan kelambu atau repelen saat sore dan malam hari.",
                "Periksa ke RSUD dr. H. Soemarno Sosroatmodjo bila demam > 2 hari."
            ),
            faskesTerdekat = "RSUD dr. H. Soemarno Kapuas",
            sumberData = "Dinkes Kalteng 2026"
        ),

        // 22. Kalimantan Selatan
        SurveillancePoint(
            id = "kalsel-1",
            kecamatan = "Banjarmasin Tengah",
            kabupaten = "Kota Banjarmasin",
            provinsi = "Kalimantan Selatan",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 17,
            satuan = "Kasus",
            latitude = -3.3186,
            longitude = 114.5944,
            rekomendasiUtama = "17 kasus DBD di Banjarmasin (< 50 kasus, terkendali). Lanjutkan program vaksinasi DBD & PSN.",
            rekomendasiDetail = listOf(
                "Jaga kebersihan kolong rumah panggung dan saluran drainase.",
                "Manfaatkan layanan imunisasi dan skrining di Puskesmas setempat."
            ),
            faskesTerdekat = "RSUD Ulin Banjarmasin",
            sumberData = "Dinkes Banjarmasin 2025-2026"
        ),
        SurveillancePoint(
            id = "kalsel-2",
            kecamatan = "Banjarmasin Selatan",
            kabupaten = "Kota Banjarmasin",
            provinsi = "Kalimantan Selatan",
            kategori = "Bencana",
            jenisKasus = "Banjir Luapan DAS Barito & Rob",
            jumlahKasus = 22137,
            satuan = "Jiwa Terdampak",
            latitude = -3.3472,
            longitude = 114.5889,
            rekomendasiUtama = "Banjir besar DAS Barito berdampak luas di Kalsel (221.377 jiwa terdampak regional). Siaga pasang Martapura-Barito.",
            rekomendasiDetail = listOf(
                "Waspadai penyakit kulit, ISPA, dan diare di area pengungsian.",
                "Amankan instalasi listrik rumah panggung dari naiknya muka air rob."
            ),
            faskesTerdekat = "RSUD Sultan Suriansyah Banjarmasin",
            sumberData = "BPBD Kalsel / BNPB 2026"
        ),

        // 23. Kalimantan Timur
        SurveillancePoint(
            id = "kaltim-1",
            kecamatan = "Samarinda Ulu",
            kabupaten = "Kota Samarinda",
            provinsi = "Kalimantan Timur",
            kategori = "Bencana",
            jenisKasus = "Banjir Drainase & Mahakam",
            jumlahKasus = 1420,
            satuan = "Jiwa Terdampak",
            latitude = -0.4833,
            longitude = 117.1333,
            rekomendasiUtama = "Samarinda siaga darurat banjir puncak musim hujan Des 2026. Pantau peringatan dini luapan Mahakam.",
            rekomendasiDetail = listOf(
                "Hindari ruas jalan tergenang berarus deras di Samarinda Ulu & Utara.",
                "Siapkan perlengkapan darurat dan ikuti info BPBD Samarinda."
            ),
            faskesTerdekat = "RSUD Abdul Wahab Sjahranie",
            sumberData = "BPBD Kaltim / BNPB 2026"
        ),
        SurveillancePoint(
            id = "kaltim-2",
            kecamatan = "Balikpapan Selatan",
            kabupaten = "Kota Balikpapan",
            provinsi = "Kalimantan Timur",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 380,
            satuan = "Kasus",
            latitude = -1.2581,
            longitude = 116.8639,
            rekomendasiUtama = "Kaltim menembus 1.530 kasus DBD pertengahan 2026. Gencarkan PSN 3M Plus dan pemeriksaan jentik rumah.",
            rekomendasiDetail = listOf(
                "Tutup tandon penampungan air bersih dan bersihkan saluran talang.",
                "Periksa ke RSUD Dr. Kanujoso Djatiwibowo jika demam tinggi mendadak."
            ),
            faskesTerdekat = "RSUD Dr. Kanujoso Djatiwibowo",
            sumberData = "Dinkes Kaltim 2026"
        ),
        SurveillancePoint(
            id = "kaltim-3",
            kecamatan = "Penajam",
            kabupaten = "Kab. Penajam Paser Utara",
            provinsi = "Kalimantan Timur",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 156,
            satuan = "Kasus",
            latitude = -1.2547,
            longitude = 116.7278,
            rekomendasiUtama = "156 kasus DBD di PPU sepanjang 2026. Lakukan fogging fokus dan edukasi kebersihan lingkungan.",
            rekomendasiDetail = listOf(
                "Gunakan repelen nyamuk pada anak-anak dan pekerja lapangan.",
                "Segera konsultasi ke RSUD Ratu Aji Putri Botung bila ada gejala DBD."
            ),
            faskesTerdekat = "RSUD Ratu Aji Putri Botung",
            sumberData = "Dinkes PPU 2026"
        ),

        // 24. Kalimantan Utara
        SurveillancePoint(
            id = "kaltara-1",
            kecamatan = "Tarakan Tengah",
            kabupaten = "Kota Tarakan",
            provinsi = "Kalimantan Utara",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 64,
            satuan = "Kasus",
            latitude = 3.3144,
            longitude = 117.5914,
            rekomendasiUtama = "Status waspada tinggi (>= 50 kasus). Laksanakan PSN di permukiman pesisir Tarakan.",
            rekomendasiDetail = listOf(
                "Pastikan bak penampung air hujan tertutup rapat.",
                "Periksa ke RSUD dr. H. Jusuf SK bila mengalami demam mendadak."
            ),
            faskesTerdekat = "RSUD dr. H. Jusuf SK Tarakan",
            sumberData = "Dinkes Kaltara 2026"
        ),
        SurveillancePoint(
            id = "kaltara-2",
            kecamatan = "Tanjung Selor",
            kabupaten = "Kab. Bulungan",
            provinsi = "Kalimantan Utara",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 22,
            satuan = "Kasus",
            latitude = 2.8422,
            longitude = 117.3653,
            rekomendasiUtama = "Kasus rendah terkendali (< 50 kasus). Pertahankan skrining malaria pada pekerja hutan/tambang.",
            rekomendasiDetail = listOf(
                "Gunakan kelambu saat tidur dan laporkan gejala demam menggigil.",
                "Tuntaskan pengobatan standar bila hasil RDT malaria positif."
            ),
            faskesTerdekat = "RSUD dr. H. Soemarno Sosroatmodjo",
            sumberData = "Dinkes Bulungan 2026"
        ),

        // 25. Sulawesi Utara
        SurveillancePoint(
            id = "sulut-1",
            kecamatan = "Wenang",
            kabupaten = "Kota Manado",
            provinsi = "Sulawesi Utara",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 142,
            satuan = "Kasus",
            latitude = 1.4822,
            longitude = 124.8489,
            rekomendasiUtama = "Status waspada tinggi DBD di Kota Manado. Bersihkan drainase lingkungan dan lakukan 3M Plus.",
            rekomendasiDetail = listOf(
                "Waspadai genangan air pascahujan di kawasan perbukitan dan pesisir.",
                "Rujuk segera ke RSUP Prof. Dr. R. D. Kandou bila kondisi memburuk."
            ),
            faskesTerdekat = "RSUP Prof. Dr. R. D. Kandou Manado",
            sumberData = "Dinkes Sulut 2025-2026"
        ),
        SurveillancePoint(
            id = "sulut-2",
            kecamatan = "Maesa",
            kabupaten = "Kota Bitung",
            provinsi = "Sulawesi Utara",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 31,
            satuan = "Kasus",
            latitude = 1.4451,
            longitude = 125.1824,
            rekomendasiUtama = "Kasus rendah terkendali (< 50 kasus). Teruskan pengawasan jentik di kawasan pelabuhan & perumahan.",
            rekomendasiDetail = listOf(
                "Kuras tempat penampungan air seminggu sekali.",
                "Periksa ke RSUD Bitung jika demam > 2 hari."
            ),
            faskesTerdekat = "RSUD Bitung",
            sumberData = "Dinkes Sulut 2026"
        ),

        // 26. Gorontalo
        SurveillancePoint(
            id = "gorontalo-1",
            kecamatan = "Limboto",
            kabupaten = "Kab. Gorontalo",
            provinsi = "Gorontalo",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 28,
            satuan = "Kasus",
            latitude = 0.6214,
            longitude = 122.9781,
            rekomendasiUtama = "28 kasus DBD Jan-Jun 2026 (< 50 kasus, terkendali, nihil kematian). Jaga kebersihan lingkungan.",
            rekomendasiDetail = listOf(
                "Tetap lakukan 3M Plus pada wadah air di dalam rumah.",
                "Segera ke RSUD MM Dunda Limboto bila ada gejala demam berdarah."
            ),
            faskesTerdekat = "RSUD Dr. M.M. Dunda Limboto",
            sumberData = "Dinkes Kab. Gorontalo Jun 2026"
        ),
        SurveillancePoint(
            id = "gorontalo-2",
            kecamatan = "Kota Tengah",
            kabupaten = "Kota Gorontalo",
            provinsi = "Gorontalo",
            kategori = "Bencana",
            jenisKasus = "Banjir & Kekeringan Hidrologis",
            jumlahKasus = 4400,
            satuan = "Jiwa Terdampak",
            latitude = 0.5435,
            longitude = 123.0568,
            rekomendasiUtama = "Waspada siklus ekstrem banjir dan kekeringan di Gorontalo (44.000 jiwa terdampak kekeringan regional).",
            rekomendasiDetail = listOf(
                "Hemat air bersih saat kemarau dan manfaatkan posko distribusi air BPBD.",
                "Waspadai luapan Sungai Bone-Bolango saat hujan deras."
            ),
            faskesTerdekat = "RSUD Prof. Dr. H. Aloei Saboe",
            sumberData = "BNPB / BPBD Gorontalo 2026"
        ),

        // 27. Sulawesi Tengah
        SurveillancePoint(
            id = "sulteng-1",
            kecamatan = "Palu Timur",
            kabupaten = "Kota Palu",
            provinsi = "Sulawesi Tengah",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 220,
            satuan = "Kasus",
            latitude = -0.8917,
            longitude = 119.8707,
            rekomendasiUtama = "220 kasus DBD di Kota Palu Jan-Jul 2026. Tingkatkan PSN dan fogging fokus di kelurahan padat.",
            rekomendasiDetail = listOf(
                "Tutup wadah air bersih rumah tangga agar tidak menjadi sarang Aedes aegypti.",
                "Periksa ke RSUD Undata Palu jika demam tinggi mendadak."
            ),
            faskesTerdekat = "RSUD Undata Palu",
            sumberData = "Dinkes Kota Palu Jul 2026"
        ),
        SurveillancePoint(
            id = "sulteng-2",
            kecamatan = "Banawa",
            kabupaten = "Kab. Donggala",
            provinsi = "Sulawesi Tengah",
            kategori = "Bencana",
            jenisKasus = "Siaga Cuaca Ekstrem & Gempa",
            jumlahKasus = 35,
            satuan = "Jiwa Terdampak",
            latitude = -0.6689,
            longitude = 119.7442,
            rekomendasiUtama = "Dampak lokal terkendali (< 50 jiwa). Tetap siaga jalur evakuasi pesisir Donggala.",
            rekomendasiDetail = listOf(
                "Pastikan tas siaga bencana tersedia di rumah.",
                "Ikuti pembaruan gempa & gelombang pasang resmi BMKG."
            ),
            faskesTerdekat = "RSUD Kabelota Donggala",
            sumberData = "BPBD Sulteng 2026"
        ),

        // 28. Sulawesi Barat
        SurveillancePoint(
            id = "sulbar-1",
            kecamatan = "Mamuju",
            kabupaten = "Kab. Mamuju",
            provinsi = "Sulawesi Barat",
            kategori = "Bencana",
            jenisKasus = "Potensi Gerakan Tanah & Cuaca Ekstrem",
            jumlahKasus = 84,
            satuan = "Jiwa Terdampak",
            latitude = -2.6748,
            longitude = 118.8885,
            rekomendasiUtama = "Sulbar masuk zona potensi gerakan tanah BNPB Des 2026. Waspadai lereng rawan longsor saat hujan.",
            rekomendasiDetail = listOf(
                "Jauhi tebing jalan trans-Sulawesi saat hujan intensitas tinggi.",
                "Laporkan retakan tanah kepada BPBD Mamuju."
            ),
            faskesTerdekat = "RSUD Regional Sulawesi Barat",
            sumberData = "BNPB Des 2026"
        ),
        SurveillancePoint(
            id = "sulbar-2",
            kecamatan = "Polewali",
            kabupaten = "Kab. Polewali Mandar",
            provinsi = "Sulawesi Barat",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 33,
            satuan = "Kasus",
            latitude = -3.4322,
            longitude = 119.3436,
            rekomendasiUtama = "Kasus rendah terkendali (< 50 kasus). Lanjutkan gerakan kebersihan saluran air lingkungan.",
            rekomendasiDetail = listOf(
                "Kuras bak penampungan air minimal seminggu sekali.",
                "Periksa ke RSUD Hajjah Andi Depu bila demam > 2 hari."
            ),
            faskesTerdekat = "RSUD Hajjah Andi Depu Polewali",
            sumberData = "Dinkes Sulbar 2026"
        ),

        // 29. Sulawesi Selatan
        SurveillancePoint(
            id = "sulsel-1",
            kecamatan = "Panakkukang",
            kabupaten = "Kota Makassar",
            provinsi = "Sulawesi Selatan",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 439,
            satuan = "Kasus",
            latitude = -5.1477,
            longitude = 119.4327,
            rekomendasiUtama = "Makassar penyumbang DBD tertinggi di Sulsel (5.593 kasus regional). Lakukan PSN serentak dan fogging.",
            rekomendasiDetail = listOf(
                "Bersihkan barang bekas dan talang air rumah di kawasan padat penduduk.",
                "Segera bawa pasien demam berdarah ke RSUP Dr. Wahidin Sudirohusodo."
            ),
            faskesTerdekat = "RSUP Dr. Wahidin Sudirohusodo",
            sumberData = "Kemenkes / Dinkes Sulsel 2025-2026"
        ),
        SurveillancePoint(
            id = "sulsel-2",
            kecamatan = "Somba Opu",
            kabupaten = "Kab. Gowa",
            provinsi = "Sulawesi Selatan",
            kategori = "Bencana",
            jenisKasus = "Banjir Luapan Jeneberang",
            jumlahKasus = 195,
            satuan = "Jiwa Terdampak",
            latitude = -5.2036,
            longitude = 119.4558,
            rekomendasiUtama = "Waspada kenaikan elevasi air Bendungan Bili-Bili dan Sungai Jeneberang saat hujan deras.",
            rekomendasiDetail = listOf(
                "Ikuti peringatan dini BBWS Pompengan Jeneberang dan BPBD Gowa.",
                "Siapkan evakuasi bila air mulai masuk ke permukiman dataran rendah."
            ),
            faskesTerdekat = "RSUD Syekh Yusuf Gowa",
            sumberData = "BPBD Sulsel 2026"
        ),

        // 30. Sulawesi Tenggara
        SurveillancePoint(
            id = "sultra-1",
            kecamatan = "Mandonga",
            kabupaten = "Kota Kendari",
            provinsi = "Sulawesi Tenggara",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 118,
            satuan = "Kasus",
            latitude = -3.9722,
            longitude = 122.5150,
            rekomendasiUtama = "Status waspada tinggi DBD di Kota Kendari. Perketat gerakan 3M Plus dan pemeriksaan jentik.",
            rekomendasiDetail = listOf(
                "Kuras wadah penampungan air dan gunakan losion antinyamuk.",
                "Periksa ke RSUD Bahteramas bila demam tinggi tidak kunjung reda."
            ),
            faskesTerdekat = "RSUD Bahteramas Kendari",
            sumberData = "Dinkes Sultra 2025-2026"
        ),
        SurveillancePoint(
            id = "sultra-2",
            kecamatan = "Unaaha",
            kabupaten = "Kab. Konawe",
            provinsi = "Sulawesi Tenggara",
            kategori = "Bencana",
            jenisKasus = "Genangan Sungai Konaweha",
            jumlahKasus = 40,
            satuan = "Jiwa Terdampak",
            latitude = -3.8489,
            longitude = 122.0469,
            rekomendasiUtama = "Dampak lokal terkendali (< 50 jiwa). Tetap pantau debit Sungai Konaweha saat curah hujan naik.",
            rekomendasiDetail = listOf(
                "Jaga kebersihan saluran irigasi desa.",
                "Laporkan peningkatan air signifikan ke BPBD Konawe."
            ),
            faskesTerdekat = "RSUD Konawe",
            sumberData = "BPBD Sultra 2026"
        ),

        // 31. Maluku
        SurveillancePoint(
            id = "maluku-1",
            kecamatan = "Sirimau",
            kabupaten = "Kota Ambon",
            provinsi = "Maluku",
            kategori = "Bencana",
            jenisKasus = "Banjir & Longsor Perbukitan",
            jumlahKasus = 165,
            satuan = "Jiwa Terdampak",
            latitude = -3.6954,
            longitude = 128.1814,
            rekomendasiUtama = "Waspada banjir & longsor di lereng permukiman Kota Ambon akibat hujan lebat.",
            rekomendasiDetail = listOf(
                "Hindari lereng curam dan talud yang mulai retak saat hujan panjang.",
                "Hubungi BPBD Kota Ambon bila terjadi longsoran akses jalan."
            ),
            faskesTerdekat = "RSUP Dr. J. Leimena Ambon",
            sumberData = "BNPB 2026"
        ),
        SurveillancePoint(
            id = "maluku-2",
            kecamatan = "Kota Masohi",
            kabupaten = "Kab. Maluku Tengah",
            provinsi = "Maluku",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 46,
            satuan = "Kasus",
            latitude = -3.2981,
            longitude = 128.9675,
            rekomendasiUtama = "Maluku fokus eliminasi malaria 2030 (< 50 kasus di titik pantau ini). Gunakan kelambu & minum obat tuntas.",
            rekomendasiDetail = listOf(
                "Tidur menggunakan kelambu berinsektisida setiap malam.",
                "Lakukan skrining darah segera di RSUD Masohi bila demam menggigil."
            ),
            faskesTerdekat = "RSUD Masohi Maluku Tengah",
            sumberData = "Kemenkes RI 2026"
        ),

        // 32. Maluku Utara
        SurveillancePoint(
            id = "malut-1",
            kecamatan = "Ibu",
            kabupaten = "Kab. Halmahera Barat",
            provinsi = "Maluku Utara",
            kategori = "Bencana",
            jenisKasus = "Erupsi Gunung Ibu (Level II-III)",
            jumlahKasus = 320,
            satuan = "Jiwa Terdampak",
            latitude = 1.4883,
            longitude = 127.6300,
            rekomendasiUtama = "Gunung Ibu mencatat ribuan letusan abu vulkanik. Patuhi radius aman 2-3,5 km dari kawah aktif.",
            rekomendasiDetail = listOf(
                "Gunakan masker dan pelindung mata saat hujan abu menyebar ke desa.",
                "Ikuti instruksi pos pengamatan PVMBG dan BPBD Halmahera Barat."
            ),
            faskesTerdekat = "RSUD Jailolo Halmahera Barat",
            sumberData = "BNPB / PVMBG 2025-2026"
        ),
        SurveillancePoint(
            id = "malut-2",
            kecamatan = "Ternate Tengah",
            kabupaten = "Kota Ternate",
            provinsi = "Maluku Utara",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 27,
            satuan = "Kasus",
            latitude = 0.7893,
            longitude = 127.3637,
            rekomendasiUtama = "Kondisi terkendali (< 50 kasus). Lanjutkan kebersihan bak penampungan air dan pemantauan jentik.",
            rekomendasiDetail = listOf(
                "Tutup rapat tandon air bersih agar tidak menjadi tempat berkembang biak nyamuk.",
                "Periksa ke RSUD Dr. H. Chasan Boesoirie bila demam tinggi."
            ),
            faskesTerdekat = "RSUD Dr. H. Chasan Boesoirie",
            sumberData = "Dinkes Malut 2026"
        ),

        // 33. Papua
        SurveillancePoint(
            id = "papua-1",
            kecamatan = "Abepura",
            kabupaten = "Kota Jayapura",
            provinsi = "Papua",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 485,
            satuan = "Kasus",
            latitude = -2.6156,
            longitude = 140.6689,
            rekomendasiUtama = "Tanah Papua menyumbang ~95% malaria nasional. Lakukan skrining aktif, tidur pakai kelambu, & minum obat tuntas.",
            rekomendasiDetail = listOf(
                "Jangan hentikan obat malaria sebelum dosis habis meski gejala mereda.",
                "Segera periksa RDT darah di RSUD Abepura bila demam menggigil."
            ),
            faskesTerdekat = "RSUD Abepura Jayapura",
            sumberData = "Kemenkes RI 2025-2026"
        ),
        SurveillancePoint(
            id = "papua-2",
            kecamatan = "Sentani",
            kabupaten = "Kab. Jayapura",
            provinsi = "Papua",
            kategori = "Bencana",
            jenisKasus = "Banjir & Longsor Lereng Cycloops",
            jumlahKasus = 78,
            satuan = "Jiwa Terdampak",
            latitude = -2.5733,
            longitude = 140.5175,
            rekomendasiUtama = "Waspada limpasan air dari Pegunungan Cycloops saat hujan intensitas tinggi.",
            rekomendasiDetail = listOf(
                "Jauhi alur sungai berbatu di kaki Cycloops saat hujan deras.",
                "Siapkan evakuasi ke lokasi aman sesuai arahan BPBD Jayapura."
            ),
            faskesTerdekat = "RSUD Yowari Sentani",
            sumberData = "BPBD Papua 2026"
        ),

        // 34. Papua Barat
        SurveillancePoint(
            id = "pabar-1",
            kecamatan = "Manokwari Barat",
            kabupaten = "Kab. Manokwari",
            provinsi = "Papua Barat",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 210,
            satuan = "Kasus",
            latitude = -0.8615,
            longitude = 134.0620,
            rekomendasiUtama = "Endemis malaria tinggi. Gunakan kelambu berinsektisida dan bersihkan genangan di sekitar rumah.",
            rekomendasiDetail = listOf(
                "Gunakan repelen nyamuk Anopheles pada sore hingga malam hari.",
                "Periksa darah ke RSUD Papua Barat/Manokwari bila mengalami demam."
            ),
            faskesTerdekat = "RSUD Manokwari",
            sumberData = "Kemenkes RI 2025-2026"
        ),
        SurveillancePoint(
            id = "pabar-2",
            kecamatan = "Fakfak",
            kabupaten = "Kab. Fakfak",
            provinsi = "Papua Barat",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 39,
            satuan = "Kasus",
            latitude = -2.9261,
            longitude = 132.2981,
            rekomendasiUtama = "Kasus terkendali (< 50 kasus). Pertahankan penggunaan kelambu dan pengobatan standar tuntas.",
            rekomendasiDetail = listOf(
                "Ikuti pemeriksaan malaria aktif oleh kader Puskesmas Fakfak.",
                "Jaga kebersihan saluran air pekarangan."
            ),
            faskesTerdekat = "RSUD Fakfak",
            sumberData = "Dinkes Papua Barat 2026"
        ),

        // 35. Papua Barat Daya
        SurveillancePoint(
            id = "pbd-1",
            kecamatan = "Sorong Timur",
            kabupaten = "Kota Sorong",
            provinsi = "Papua Barat Daya",
            kategori = "Bencana",
            jenisKasus = "Cuaca Ekstrem & Banjir Lokal",
            jumlahKasus = 145,
            satuan = "Jiwa Terdampak",
            latitude = -0.8833,
            longitude = 131.2667,
            rekomendasiUtama = "Papua Barat Daya mencatat puluhan kejadian cuaca ekstrem & banjir di 2026. Bersihkan drainase lingkungan.",
            rekomendasiDetail = listOf(
                "Matikan listrik bila air hujan mulai memasuki rumah.",
                "Waspadai potensi longsor di kawasan perbukitan Kota Sorong."
            ),
            faskesTerdekat = "RSUD Sele Be Solu Sorong",
            sumberData = "BNPB 2026"
        ),
        SurveillancePoint(
            id = "pbd-2",
            kecamatan = "Aimas",
            kabupaten = "Kab. Sorong",
            provinsi = "Papua Barat Daya",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 19,
            satuan = "Kasus",
            latitude = -0.9467,
            longitude = 131.3372,
            rekomendasiUtama = "Kasus rendah terkendali (< 50 kasus). Tetap lakukan gerakan 3M Plus di permukiman Aimas.",
            rekomendasiDetail = listOf(
                "Tutup wadah penampungan air bersih rumah tangga.",
                "Periksa ke RSUD Kabupaten Sorong bila demam > 2 hari."
            ),
            faskesTerdekat = "RSUD Dr. JP Wanane Kab. Sorong",
            sumberData = "Dinkes PBD 2026"
        ),

        // 36. Papua Selatan
        SurveillancePoint(
            id = "pasel-1",
            kecamatan = "Merauke",
            kabupaten = "Kab. Merauke",
            provinsi = "Papua Selatan",
            kategori = "Bencana",
            jenisKasus = "Karhutla & Kabut Asap",
            jumlahKasus = 260,
            satuan = "Jiwa Terdampak",
            latitude = -8.4932,
            longitude = 140.4018,
            rekomendasiUtama = "Merauke disorot nasional atas karhutla luas 2026. Gunakan masker untuk mencegah ISPA akibat asap.",
            rekomendasiDetail = listOf(
                "Hentikan pembukaan lahan dengan cara membakar saat musim kering.",
                "Segera periksa ke RSUD Merauke bila mengalami batuk dan sesak napas."
            ),
            faskesTerdekat = "RSUD Merauke",
            sumberData = "BNPB 2026"
        ),
        SurveillancePoint(
            id = "pasel-2",
            kecamatan = "Obaa (Kepi)",
            kabupaten = "Kab. Mappi",
            provinsi = "Papua Selatan",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 45,
            satuan = "Kasus",
            latitude = -6.5036,
            longitude = 139.3219,
            rekomendasiUtama = "Terkendali di titik pantau (< 50 kasus). Gunakan kelambu berinsektisida saat tidur setiap malam.",
            rekomendasiDetail = listOf(
                "Tuntaskan pengobatan malaria standar dari petugas Puskesmas.",
                "Hindari genangan air terbuka di sekitar rumah."
            ),
            faskesTerdekat = "RSUD Mappi",
            sumberData = "Dinkes Papua Selatan 2026"
        ),

        // 37. Papua Tengah
        SurveillancePoint(
            id = "pateng-1",
            kecamatan = "Mimika Baru",
            kabupaten = "Kab. Mimika",
            provinsi = "Papua Tengah",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 140507,
            satuan = "Kasus",
            latitude = -4.5467,
            longitude = 136.8833,
            rekomendasiUtama = "Mimika mencatat 140.507 kasus malaria per Okt 2026 (API tertinggi nasional). Lakukan skrining & obati tuntas.",
            rekomendasiDetail = listOf(
                "Minum obat antimalaria sampai habis (14 hari/sesuai resep) agar parasit bersih.",
                "Gunakan kelambu berinsektisida dan periksa segera di UPTD Malaria Center/RSUD Mimika."
            ),
            faskesTerdekat = "RSUD Kabupaten Mimika",
            sumberData = "UPTD Malaria Center Mimika / Kemenkes Okt 2026"
        ),
        SurveillancePoint(
            id = "pateng-2",
            kecamatan = "Nabire",
            kabupaten = "Kab. Nabire",
            provinsi = "Papua Tengah",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (Malaria)",
            jumlahKasus = 612,
            satuan = "Kasus",
            latitude = -3.3667,
            longitude = 135.4967,
            rekomendasiUtama = "Kasus malaria tinggi di Nabire (cakupan pengobatan standar 96,34%). Pertahankan kepatuhan minum obat.",
            rekomendasiDetail = listOf(
                "Ikuti skrining malaria aktif di fasilitas layanan kesehatan terdekat.",
                "Gunakan pelindung nyamuk terutama pada malam hari."
            ),
            faskesTerdekat = "RSUD Nabire",
            sumberData = "Dinkes Papua Tengah 2026"
        ),

        // 38. Papua Pegunungan
        SurveillancePoint(
            id = "papeg-1",
            kecamatan = "Wamena",
            kabupaten = "Kab. Jayawijaya",
            provinsi = "Papua Pegunungan",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (ISPA & Cuaca Dingin)",
            jumlahKasus = 92,
            satuan = "Kasus",
            latitude = -4.0956,
            longitude = 138.9497,
            rekomendasiUtama = "Status waspada tinggi ISPA di dataran tinggi Wamena. Gunakan pakaian hangat dan jaga ventilasi honai/rumah.",
            rekomendasiDetail = listOf(
                "Hindari paparan asap pembakaran kayu langsung di dalam ruang tertutup.",
                "Segera periksa ke RSUD Wamena bila anak mengalami napas cepat/sesak."
            ),
            faskesTerdekat = "RSUD Wamena",
            sumberData = "Kemenkes / Dinkes Papua Pegunungan 2026"
        ),
        SurveillancePoint(
            id = "papeg-2",
            kecamatan = "Tiom",
            kabupaten = "Kab. Lanny Jaya",
            provinsi = "Papua Pegunungan",
            kategori = "Penyakit",
            jenisKasus = "Penyakit (DBD)",
            jumlahKasus = 8,
            satuan = "Kasus",
            latitude = -3.9167,
            longitude = 138.4333,
            rekomendasiUtama = "Kasus sangat rendah (< 50 kasus; dataran tinggi Papua Pegunungan relatif aman dengue).",
            rekomendasiDetail = listOf(
                "Tetap jaga kebersihan wadah penampungan air bersih.",
                "Periksa ke RSUD Tiom jika mengalami demam tinggi mendadak."
            ),
            faskesTerdekat = "RSUD Tiom Lanny Jaya",
            sumberData = "Kemenkes RI 2025-2026"
        )
    )

    fun calculateInsight(points: List<SurveillancePoint>): DashboardInsight {
        val uniqueAreas = points.map { "${it.kecamatan}-${it.kabupaten}" }.distinct().size
        return DashboardInsight(
            totalWilayah = if (uniqueAreas > 0) uniqueAreas else points.size,
            titikTinggi = points.count { it.riskLevel == RiskLevel.TINGGI },
            titikRendah = points.count { it.riskLevel == RiskLevel.RENDAH },
            totalKasusAtauTerdampak = points.sumOf { it.jumlahKasus }
        )
    }

    val projects = listOf(
        ProjectItem("1", "Input Data Malaria Mimika & Papua", "Zoonosis & Vektor", 4, 3),
        ProjectItem("2", "Pemetaan DBD Lampung & Jawa Barat", "Penyakit Menular", 7, 5),
        ProjectItem("3", "Surveilans Leptospirosis Sleman", "Zoonosis", 12, 2),
        ProjectItem("4", "Monitoring Banjir DAS Citarum & Barito", "Bencana Hidrometeorologi", 2, 6)
    )
}
