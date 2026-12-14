package no.fdk.datasetcatalog.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer
import java.time.LocalDate
import java.time.LocalDateTime

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class DatasetDTO(
    val id: String,
    val catalogId: String,
    @param:JsonSerialize(using = LocalDateTimeSerializer::class)
    @param:JsonDeserialize(using = LocalDateTimeDeserializer::class)
    val lastModified: LocalDateTime?,
    val uri: String?,
    val published: Boolean? = false,
    val approved: Boolean? = false,
    val originalUri: String? = null,
    val specializedType: SpecializedType? = null,
    val applicationProfile: ApplicationProfile = ApplicationProfile.DCAT_AP_NO,
    val concepts: Set<String>? = null,
    val title: LocalizedStrings? = null,
    val description: LocalizedStrings? = null,
    val contactPoints: List<ContactPoint>? = null,
    val keywords: LocalizedStringLists? = null,
    @param:JsonSerialize(using = LocalDateSerializer::class)
    @param:JsonDeserialize(using = LocalDateDeserializer::class)
    val issued: LocalDate? = null,
    @param:JsonSerialize(using = LocalDateSerializer::class)
    @param:JsonDeserialize(using = LocalDateDeserializer::class)
    val modified: LocalDate? = null,
    val language: List<String>? = null,
    val landingPage: List<String>? = null,
    val page: List<String>? = null,
    val euDataTheme: Set<String>? = null,
    val losTheme: Set<String>? = null,
    val mobilityTheme: Set<String>? = null,
    val distribution: List<DistributionDBO>? = null,
    val sample: List<DistributionDBO>? = null,
    val temporal: List<PeriodOfTimeDBO>? = null,
    val spatial: List<String>? = null,
    val accessRight: String? = null,
    val applicableLegislation: List<ApplicableLegislation>? = null,
    val applicableLegislationFromReferenceData: List<LegalResourceReference>? = null,
    @Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE)
    val accuracy: QualityAnnotationDBO? = null,
    @Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE)
    val completeness: QualityAnnotationDBO? = null,
    @Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE)
    val currentness: QualityAnnotationDBO? = null,
    @Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE)
    val availability: QualityAnnotationDBO? = null,
    @Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE)
    val relevance: QualityAnnotationDBO? = null,
    val qualityAnnotations: List<QualityAnnotation>? = null,
    val references: List<ReferenceDBO>? = null,
    val relatedResources: List<UriWithLabel>? = null,
    val wasGeneratedBy: List<String>? = null,
    @get:JsonProperty("isAuthoritative")
    @param:JsonProperty("isAuthoritative")
    val isAuthoritative: Boolean? = null,
    val frequency: String? = null,
    val conformsTo: List<StandardDBO>? = null,
    val informationModelsFromOtherSources: List<UriWithLabel>? = null,
    val informationModelsFromFDK: List<String>? = null,
    val qualifiedAttributions: Set<String>? = null,
    val type: List<String>? = null,
    val inSeries: String? = null,
    val seriesDatasetOrder: Map<String, Int>? = null,
    val costs: List<Cost>? = null,
)

typealias DatasetDBO = DatasetDTO

private const val LEGACY_QUALITY_ANNOTATION_MESSAGE =
    "Legacy quality annotation, use qualityAnnotations."

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class DatasetToCreate(
    val approved: Boolean = false,
    val originalUri: String? = null,
    val specializedType: SpecializedType? = null,
    val applicationProfile: ApplicationProfile? = ApplicationProfile.DCAT_AP_NO,
    val concepts: Set<String>? = null,
    val title: LocalizedStrings? = null,
    val description: LocalizedStrings? = null,
    val contactPoints: List<ContactPoint>? = null,
    val keywords: LocalizedStringLists? = null,
    @param:JsonSerialize(using = LocalDateSerializer::class)
    @param:JsonDeserialize(using = LocalDateDeserializer::class)
    val issued: LocalDate? = null,
    @param:JsonSerialize(using = LocalDateSerializer::class)
    @param:JsonDeserialize(using = LocalDateDeserializer::class)
    val modified: LocalDate? = null,
    val language: List<String>? = null,
    val landingPage: List<String>? = null,
    val page: List<String>? = null,
    val euDataTheme: Set<String>? = null,
    val losTheme: Set<String>? = null,
    val mobilityTheme: Set<String>? = null,
    val distribution: List<DistributionDBO>? = null,
    val sample: List<DistributionDBO>? = null,
    val temporal: List<PeriodOfTimeDBO>? = null,
    val spatial: List<String>? = null,
    val accessRight: String? = null,
    val applicableLegislation: List<ApplicableLegislation>? = null,
    val applicableLegislationFromReferenceData: List<LegalResourceReference>? = null,
    @Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE)
    val accuracy: QualityAnnotationDBO? = null,
    @Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE)
    val completeness: QualityAnnotationDBO? = null,
    @Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE)
    val currentness: QualityAnnotationDBO? = null,
    @Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE)
    val availability: QualityAnnotationDBO? = null,
    @Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE)
    val relevance: QualityAnnotationDBO? = null,
    val qualityAnnotations: List<QualityAnnotation>? = null,
    val references: List<ReferenceDBO>? = null,
    val relatedResources: List<UriWithLabel>? = null,
    val wasGeneratedBy: List<String>? = null,
    @get:JsonProperty("isAuthoritative")
    @param:JsonProperty("isAuthoritative")
    val isAuthoritative: Boolean? = null,
    val frequency: String? = null,
    val conformsTo: List<StandardDBO>? = null,
    val informationModelsFromOtherSources: List<UriWithLabel>? = null,
    val informationModelsFromFDK: List<String>? = null,
    val qualifiedAttributions: Set<String>? = null,
    val type: List<String>? = null,
    val inSeries: String? = null,
    val seriesDatasetOrder: Map<String, Int>? = null,
    val costs: List<Cost>? = null,
)

enum class SpecializedType {
    SERIES,
}

enum class ApplicationProfile {
    DCAT_AP_NO,
    MOBILITYDCAT_AP,
}

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class ContactPoint(val name: LocalizedStrings? = null, val email: String? = null, val url: String? = null, val phone: String? = null)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class DistributionDBO(
    val title: LocalizedStrings? = null,
    val description: LocalizedStrings? = null,
    val downloadURL: List<String>? = null,
    val accessURL: List<String>? = null,
    val license: String? = null,
    val conformsTo: List<StandardDBO>? = null,
    val page: List<String>? = null,
    val format: List<String>? = null,
    val mediaType: List<String>? = null,
    var accessServices: Set<String>? = null,
    val mobilityDataStandard: String? = null,
    val rights: RightsDBO? = null,
    val status: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class PeriodOfTimeDBO(val startDate: String? = null, val endDate: String? = null)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Deprecated(LEGACY_QUALITY_ANNOTATION_MESSAGE, ReplaceWith("QualityAnnotation"))
data class QualityAnnotationDBO(val motivatedBy: String? = null, val hasBody: LocalizedStrings? = null)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class QualityAnnotation(val inDimension: List<String>? = null, val hasBody: LocalizedStrings? = null)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class ReferenceDBO(
    val referenceType: String? = null,
    val source: String? = null, // referenced dataset uri
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class LocalizedStrings(val nb: String? = null, val nn: String? = null, val en: String? = null)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class LocalizedStringLists(val nb: List<String>? = null, val nn: List<String>? = null, val en: List<String>? = null)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class UriWithLabel(val uri: String? = null, val prefLabel: LocalizedStrings? = null)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class StandardDBO(val prefLabel: LocalizedStrings? = null, val seeAlso: List<String>? = null)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class RightsDBO(val type: String? = null, val reuserGuidelines: List<String>? = null)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class Cost(
    val value: Double? = null,
    val description: LocalizedStrings? = null,
    val documentation: List<String>? = null,
    val currency: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class LegalResourceReference(val uri: String? = null, val title: LocalizedStrings? = null, val type: String? = null)

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
data class ApplicableLegislation(
    val title: LocalizedStrings? = null,
    val description: LocalizedStrings? = null,
    val references: List<String>? = null,
    val type: String? = null,
)
