package no.fdk.datasetcatalog.rdf

import no.fdk.datasetcatalog.model.DatasetDBO
import no.fdk.datasetcatalog.model.SpecializedType
import org.apache.jena.rdf.model.Model
import org.apache.jena.rdf.model.Resource
import org.apache.jena.rdf.model.ResourceFactory
import org.apache.jena.sparql.vocabulary.FOAF
import org.apache.jena.vocabulary.DCAT
import org.apache.jena.vocabulary.DCTerms
import org.apache.jena.vocabulary.RDF

fun Model.addDatasetResource(dataset: DatasetDBO, seriesData: SeriesData, baseCatalogURI: String, publisherURI: String): Resource {
    val datasetURI =
        when {
            dataset.originalUri.isValidURI() -> dataset.originalUri
            dataset.uri.isValidURI() -> dataset.uri
            else -> "$baseCatalogURI/${dataset.catalogId}/datasets/${dataset.id}"
        }
    val datasetResource =
        safeCreateResource(datasetURI)
            .safeAddLocalizedString(DCTerms.title, dataset.title)
            .safeAddLocalizedString(DCTerms.description, dataset.description)

    if (dataset.specializedType == SpecializedType.SERIES) {
        datasetResource
            .addProperty(RDF.type, ResourceFactory.createProperty("${DCAT.getURI()}DatasetSeries"))
            .safeAddLinkedProperty(DCTerms.publisher, publisherURI)
            .safeAddLinkedProperty(ResourceFactory.createProperty("${DCAT.getURI()}first"), seriesData.first)
            .safeAddLinkedProperty(ResourceFactory.createProperty("${DCAT.getURI()}last"), seriesData.last)
    } else {
        datasetResource
            .addProperty(RDF.type, DCAT.Dataset)
            .safeAddLinkedProperty(DCTerms.publisher, publisherURI)
            .addContactPoints(dataset.contactPoints)
            .safeAddLocalizedStringList(DCAT.keyword, dataset.keywords)
            .safeAddDateTimeLiteral(DCTerms.issued, dataset.issued)
            .safeAddDateTimeLiteral(DCTerms.modified, dataset.modified)
            .safeAddURLs(DCAT.landingPage, dataset.landingPage)
            .safeAddURLs(FOAF.page, dataset.page)
            .addDatasetThemes(dataset)
            .addDatasetDistribution(DCAT.distribution, dataset.distribution)
            .addDatasetDistribution(ADMS.sample, dataset.sample)
            .addTemporal(dataset.temporal)
            .safeAddLinkListProperty(DCTerms.spatial, dataset.spatial?.map { it })
            .safeAddLinkedProperty(DCTerms.accessRights, dataset.accessRight)
            .addApplicableLegislation(dataset.applicableLegislation)
            .addApplicableLegislationFromReferenceData(dataset.applicableLegislationFromReferenceData)
            .addQualityAnnotation(dataset.accuracy, DQV.Accuracy)
            .addQualityAnnotation(dataset.completeness, DQV.Completeness)
            .addQualityAnnotation(dataset.currentness, DQV.Currentness)
            .addQualityAnnotation(dataset.availability, DQV.Availability)
            .addQualityAnnotation(dataset.relevance, DQV.Relevance)
            .addQualityAnnotations(dataset.qualityAnnotations)
            .addReferences(dataset.references)
            .addRelatedResources(dataset.relatedResources)
            .safeAddURLs(PROV.wasGeneratedBy, dataset.wasGeneratedBy)
            .addAuthoritative(dataset.isAuthoritative)
            .safeAddLinkedProperty(DCTerms.accrualPeriodicity, dataset.frequency)
            .addConformsTo(dataset.conformsTo)
            .addConformsToFromUrisWithLabel(dataset.informationModelsFromOtherSources)
            .addConformsToFromListOfUris(dataset.informationModelsFromFDK)
            .addQualifiedAttributions(dataset.qualifiedAttributions)
            .addDatasetType(dataset.type)
            .addConcepts(dataset.concepts)
            .addCosts(dataset.costs)
            .addLanguages(dataset.language)
            .safeAddLinkedProperty(ResourceFactory.createProperty("${DCAT.getURI()}inSeries"), seriesData.inSeries)
            .safeAddLinkedProperty(ResourceFactory.createProperty("${DCAT.getURI()}next"), seriesData.next)
            .safeAddLinkedProperty(ResourceFactory.createProperty("${DCAT.getURI()}prev"), seriesData.prev)
    }
    return datasetResource
}
