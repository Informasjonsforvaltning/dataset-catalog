package no.fdk.datasetcatalog.rdf

import no.fdk.datasetcatalog.model.ApplicableLegislation
import no.fdk.datasetcatalog.model.Cost
import no.fdk.datasetcatalog.model.DatasetDBO
import no.fdk.datasetcatalog.model.DistributionDBO
import no.fdk.datasetcatalog.model.LegalResourceReference
import no.fdk.datasetcatalog.model.LocalizedStrings
import no.fdk.datasetcatalog.model.PeriodOfTimeDBO
import no.fdk.datasetcatalog.model.QualityAnnotation
import no.fdk.datasetcatalog.model.QualityAnnotationDBO
import no.fdk.datasetcatalog.model.RightsDBO
import no.fdk.datasetcatalog.model.StandardDBO
import org.apache.jena.datatypes.xsd.XSDDatatype
import org.apache.jena.rdf.model.ModelFactory
import org.apache.jena.sparql.vocabulary.FOAF
import org.apache.jena.vocabulary.DCAT
import org.apache.jena.vocabulary.DCTerms
import org.apache.jena.vocabulary.OA
import org.apache.jena.vocabulary.RDF
import org.apache.jena.vocabulary.RDFS
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@Tag("unit")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RDFDatasetUtilsTest {
    @Test
    fun testApplicableLegislationIsCreated() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset1")

        resource.addApplicableLegislation(
            listOf(ApplicableLegislation(title = LocalizedStrings(nb = "Åpne data-forskriften"))),
        )

        val legalResource = resource.getPropertyResourceValue(DCATAP.applicableLegislation)
        assertNotNull(legalResource)
        assertTrue { legalResource.hasProperty(RDF.type, ELI.LegalResource) }
        assertEquals("Åpne data-forskriften", legalResource.getProperty(DCTerms.title).string)
    }

    @Test
    fun testApplicableLegislationTypeIsCreated() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset1")
        val act = "https://data.norge.no/vocabulary/legal-resource-type#act"

        resource.addApplicableLegislation(listOf(ApplicableLegislation(type = act)))

        val legalResource = resource.getPropertyResourceValue(DCATAP.applicableLegislation)
        assertNotNull(legalResource)
        assertEquals(act, legalResource.getPropertyResourceValue(DCTerms.type).uri)
    }

    @Test
    fun testApplicableLegislationIsNotIncludedWhenEmpty() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset1")

        resource.addApplicableLegislation(listOf(ApplicableLegislation()))

        assertFalse { resource.hasProperty(DCATAP.applicableLegislation) }
    }

    @Test
    fun testApplicableLegislationFromReferenceDataIsCreated() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset1")
        val uri = "https://lovdata.no/eli/lov/2005/06/17/62"
        val act = "https://data.norge.no/vocabulary/legal-resource-type#act"

        resource.addApplicableLegislationFromReferenceData(
            listOf(LegalResourceReference(uri = uri, title = LocalizedStrings(nb = "Arbeidsmiljøloven"), type = act)),
        )

        val legalResource = resource.getPropertyResourceValue(DCATAP.applicableLegislation)
        assertNotNull(legalResource)
        assertTrue { legalResource.isAnon }
        assertEquals(uri, legalResource.getPropertyResourceValue(RDFS.seeAlso).uri)
        assertTrue { legalResource.hasProperty(RDF.type, ELI.LegalResource) }
        assertEquals("Arbeidsmiljøloven", legalResource.getProperty(DCTerms.title).string)
        assertEquals(act, legalResource.getPropertyResourceValue(DCTerms.type).uri)
    }

    @Test
    fun testApplicableLegislationFromReferenceDataIsNotIncludedWithoutUri() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset1")

        resource.addApplicableLegislationFromReferenceData(
            listOf(LegalResourceReference(title = LocalizedStrings(nb = "Arbeidsmiljøloven"))),
        )

        assertFalse { resource.hasProperty(DCATAP.applicableLegislation) }
    }

    @Test
    fun testApplicableLegislationIsMergedWithReferenceData() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset1")

        resource
            .addApplicableLegislation(listOf(ApplicableLegislation(title = LocalizedStrings(nb = "Manuell"))))
            .addApplicableLegislationFromReferenceData(
                listOf(LegalResourceReference(uri = "https://lovdata.no/eli/lov/2005/06/17/62")),
            )

        assertEquals(2, resource.listProperties(DCATAP.applicableLegislation).toList().size)
    }

    @Test
    fun testIfEmptyDistributionIsNotIncluded() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset1")

        resource.addDatasetDistribution(ADMS.sample, listOf(DistributionDBO()))

        assertFalse { resource.hasProperty(ADMS.sample) }
    }

    @Test
    fun testIfDistributionWithEmptyValuesIsNotIncluded() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset1")

        resource.addDatasetDistribution(
            ADMS.sample,
            listOf(
                DistributionDBO(
                    title = LocalizedStrings(nb = ""),
                    description = LocalizedStrings(nb = ""),
                    accessURL = listOf(""),
                    conformsTo = listOf(StandardDBO(prefLabel = LocalizedStrings(nb = ""), seeAlso = listOf(""))),
                    format = listOf(""),
                    license = "",
                    page = listOf(""),
                ),
                DistributionDBO(
                    title = null,
                    description = LocalizedStrings(),
                    accessURL = listOf(""),
                    conformsTo = null,
                    format = listOf(),
                    license = null,
                    page = null,
                ),
            ),
        )

        assertFalse { resource.hasProperty(ADMS.sample) }
    }

    @Test
    fun testIfNonEmptyDistributionIsIncluded() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset1")

        resource.addDatasetDistribution(ADMS.sample, listOf(DistributionDBO(accessURL = listOf("http://access-url"))))

        assertTrue { resource.hasProperty(ADMS.sample) }
    }

    @Test
    fun yearOnlyTemporalEmitsXsdGYear() {
        val datatype = temporalDatatype(PeriodOfTimeDBO(startDate = "2024"), Schema.startDate)
        assertEquals(XSDDatatype.XSDgYear.uri, datatype)
    }

    @Test
    fun yearMonthTemporalEmitsXsdGYearMonth() {
        val datatype = temporalDatatype(PeriodOfTimeDBO(startDate = "2024-06"), Schema.startDate)
        assertEquals(XSDDatatype.XSDgYearMonth.uri, datatype)
    }

    @Test
    fun fullDateTemporalEmitsXsdDate() {
        val datatype = temporalDatatype(PeriodOfTimeDBO(startDate = "2024-06-15"), Schema.startDate)
        assertEquals(XSDDatatype.XSDdate.uri, datatype)
    }

    @Test
    fun mixedPrecisionStartAndEndEmitDistinctTypes() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-mixed")
        resource.addTemporal(listOf(PeriodOfTimeDBO(startDate = "2024", endDate = "2024-06")))

        val period = resource.getProperty(DCTerms.temporal).`object`.asResource()
        assertEquals(XSDDatatype.XSDgYear.uri, period.getProperty(Schema.startDate).literal.datatypeURI)
        assertEquals(XSDDatatype.XSDgYearMonth.uri, period.getProperty(Schema.endDate).literal.datatypeURI)
    }

    @Test
    fun emptyTemporalPeriodNotEmitted() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-empty")
        resource.addTemporal(listOf(PeriodOfTimeDBO(startDate = "", endDate = null)))
        assertFalse { resource.hasProperty(DCTerms.temporal) }
    }

    @Test
    fun flexibleDateLiteralIgnoresMalformedLength() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-malformed")
        resource.safeAddFlexibleDateLiteral(Schema.startDate, "2024-06-1")
        assertFalse { resource.hasProperty(Schema.startDate) }
    }

    @Test
    fun flexibleDateLiteralIgnoresLexicallyInvalidValue() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-lexical")
        resource.safeAddFlexibleDateLiteral(Schema.startDate, "abcd")
        resource.safeAddFlexibleDateLiteral(Schema.endDate, "2024-13-01")
        assertFalse { resource.hasProperty(Schema.startDate) }
        assertFalse { resource.hasProperty(Schema.endDate) }
    }

    private fun temporalDatatype(period: PeriodOfTimeDBO, property: org.apache.jena.rdf.model.Property): String {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-temporal")
        resource.addTemporal(listOf(period))
        val periodResource = resource.getProperty(DCTerms.temporal).`object`.asResource()
        return periodResource.getProperty(property).literal.datatypeURI
    }

    @Test
    fun nullCostsListAddsNothing() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-cost")

        resource.addCosts(null)

        assertFalse { resource.hasProperty(CV.hasCost) }
    }

    @Test
    fun emptyCostsListAddsNothing() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-cost")

        resource.addCosts(emptyList())

        assertFalse { resource.hasProperty(CV.hasCost) }
    }

    @Test
    fun costWithAllFieldsIsSerialized() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-cost")

        resource.addCosts(
            listOf(
                Cost(
                    value = 125.57,
                    description = LocalizedStrings(nb = "med doc", en = "with doc"),
                    documentation = listOf("https://gebyr-doc.no"),
                    currency = "http://publications.europa.eu/resource/authority/currency/EUR",
                ),
            ),
        )

        val costResource = resource.getProperty(CV.hasCost).`object`.asResource()
        assertTrue { costResource.hasProperty(RDF.type, CV.Cost) }

        val valueLiteral = costResource.getProperty(CV.hasValue).literal
        assertEquals(125.57, valueLiteral.double)
        assertEquals(XSDDatatype.XSDdouble.uri, valueLiteral.datatypeURI)

        assertEquals(
            "http://publications.europa.eu/resource/authority/currency/EUR",
            costResource
                .getProperty(CV.currency)
                .`object`
                .asResource()
                .uri,
        )

        assertEquals(
            "https://gebyr-doc.no",
            costResource
                .getProperty(FOAF.page)
                .`object`
                .asResource()
                .uri,
        )

        val descriptions = costResource.listProperties(DCTerms.description).toList()
        assertEquals(2, descriptions.size)
        val descriptionsByLang = descriptions.associate { it.literal.language to it.literal.string }
        assertEquals("med doc", descriptionsByLang["nb"])
        assertEquals("with doc", descriptionsByLang["en"])
    }

    @Test
    fun costWithoutValueIsStillSerialized() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-cost")

        resource.addCosts(
            listOf(
                Cost(
                    value = null,
                    description = LocalizedStrings(nb = "med doc"),
                    documentation = listOf("https://gebyr-doc.no"),
                    currency = null,
                ),
            ),
        )

        val costResource = resource.getProperty(CV.hasCost).`object`.asResource()
        assertTrue { costResource.hasProperty(RDF.type, CV.Cost) }
        assertNull(costResource.getProperty(CV.hasValue))
        assertNull(costResource.getProperty(CV.currency))
        assertNotNull(costResource.getProperty(DCTerms.description))
        assertNotNull(costResource.getProperty(FOAF.page))
    }

    @Test
    fun multipleCostsAreSerialized() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-cost")

        resource.addCosts(
            listOf(
                Cost(
                    value = 125.57,
                    currency = "http://publications.europa.eu/resource/authority/currency/EUR",
                ),
                Cost(
                    description = LocalizedStrings(nb = "med doc"),
                    documentation = listOf("https://gebyr-doc.no"),
                ),
            ),
        )

        assertEquals(2, resource.listProperties(CV.hasCost).toList().size)
    }

    @Test
    fun invalidCurrencyUrlIsSkipped() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-cost")

        resource.addCosts(
            listOf(
                Cost(
                    value = 10.0,
                    currency = "not-a-uri",
                ),
            ),
        )

        val costResource = resource.getProperty(CV.hasCost).`object`.asResource()
        assertNull(costResource.getProperty(CV.currency))
        assertNotNull(costResource.getProperty(CV.hasValue))
    }

    @Test
    fun invalidDocumentationUrlsAreSkipped() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-cost")

        resource.addCosts(
            listOf(
                Cost(
                    documentation = listOf("not-a-uri", "https://gebyr-doc.no"),
                ),
            ),
        )

        val costResource = resource.getProperty(CV.hasCost).`object`.asResource()
        val pages = costResource.listProperties(FOAF.page).toList()
        assertEquals(1, pages.size)
        assertEquals("https://gebyr-doc.no", pages[0].`object`.asResource().uri)
    }

    @Test
    fun mobilityThemeEmittedAsSeparatePropertyFromDcatTheme() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-mobility-dataset")

        resource.addDatasetThemes(
            DatasetDBO(
                id = "1",
                catalogId = "1",
                lastModified = null,
                uri = "http://my-mobility-dataset",
                euDataTheme = setOf("http://eu-theme"),
                mobilityTheme = setOf("http://mobility-theme-1", "http://mobility-theme-2", "not a uri"),
            ),
        )

        val dcatThemes = resource.listProperties(DCAT.theme).toList().map { it.`object`.asResource().uri }
        assertEquals(listOf("http://eu-theme"), dcatThemes)

        val mobilityThemes =
            resource
                .listProperties(MOBILITYDCATAP.mobilityTheme)
                .toList()
                .map { it.`object`.asResource().uri }
                .sorted()
        assertEquals(listOf("http://mobility-theme-1", "http://mobility-theme-2"), mobilityThemes)
    }

    @Test
    fun distributionMobilityDataStandardEmittedAsLinkedUri() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-mds")

        resource.addDatasetDistribution(
            DCAT.distribution,
            listOf(DistributionDBO(mobilityDataStandard = "http://mobility-data-standard")),
        )

        val distribution = resource.getProperty(DCAT.distribution).`object`.asResource()
        assertEquals(
            "http://mobility-data-standard",
            distribution
                .getProperty(MOBILITYDCATAP.mobilityDataStandard)
                .`object`
                .asResource()
                .uri,
        )
    }

    @Test
    fun distributionRightsEmittedAsNestedRightsStatement() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-rights")

        resource.addDatasetDistribution(
            DCAT.distribution,
            listOf(DistributionDBO(rights = RightsDBO(type = "http://rights-type"))),
        )

        val distribution = resource.getProperty(DCAT.distribution).`object`.asResource()
        val rightsStatement = distribution.getProperty(DCTerms.rights).`object`.asResource()
        assertTrue { rightsStatement.hasProperty(RDF.type, DCTerms.RightsStatement) }
        assertFalse { rightsStatement.hasProperty(RDF.type, ODRS.RightsStatement) }
        assertEquals(
            "http://rights-type",
            rightsStatement
                .getProperty(DCTerms.type)
                .`object`
                .asResource()
                .uri,
        )
    }

    @Test
    fun distributionRightsWithoutTypeIsNotEmitted() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-rights-empty")

        resource.addDatasetDistribution(
            DCAT.distribution,
            listOf(DistributionDBO(accessURL = listOf("http://access"), rights = RightsDBO(type = null))),
        )

        val distribution = resource.getProperty(DCAT.distribution).`object`.asResource()
        assertNull(distribution.getProperty(DCTerms.rights))
    }

    @Test
    fun distributionReuserGuidelinesEmittedAsOdrsRightsStatement() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-reuser-guidelines")

        resource.addDatasetDistribution(
            DCAT.distribution,
            listOf(
                DistributionDBO(
                    rights = RightsDBO(reuserGuidelines = listOf("http://guidelines-1", "http://guidelines-2")),
                ),
            ),
        )

        val distribution = resource.getProperty(DCAT.distribution).`object`.asResource()
        val rightsStatement = distribution.getProperty(DCTerms.rights).`object`.asResource()
        assertTrue { rightsStatement.hasProperty(RDF.type, DCTerms.RightsStatement) }
        assertTrue { rightsStatement.hasProperty(RDF.type, ODRS.RightsStatement) }
        assertNull(rightsStatement.getProperty(DCTerms.type))
        val guidelines =
            rightsStatement
                .listProperties(ODRS.reuserGuidelines)
                .toList()
                .map { it.`object`.asResource().uri }
                .sorted()
        assertEquals(listOf("http://guidelines-1", "http://guidelines-2"), guidelines)
    }

    @Test
    fun distributionRightsWithTypeAndReuserGuidelinesEmittedInOneStatement() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-rights-combined")

        resource.addDatasetDistribution(
            DCAT.distribution,
            listOf(
                DistributionDBO(
                    rights = RightsDBO(type = "http://rights-type", reuserGuidelines = listOf("http://guidelines")),
                ),
            ),
        )

        val distribution = resource.getProperty(DCAT.distribution).`object`.asResource()
        assertEquals(1, distribution.listProperties(DCTerms.rights).toList().size)
        val rightsStatement = distribution.getProperty(DCTerms.rights).`object`.asResource()
        assertEquals("http://rights-type", rightsStatement.getProperty(DCTerms.type).`object`.asResource().uri)
        assertEquals("http://guidelines", rightsStatement.getProperty(ODRS.reuserGuidelines).`object`.asResource().uri)
    }

    @Test
    fun distributionRightsWithOnlyInvalidReuserGuidelinesIsNotEmitted() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-invalid-guidelines")

        resource.addDatasetDistribution(
            DCAT.distribution,
            listOf(
                DistributionDBO(
                    accessURL = listOf("http://access"),
                    rights = RightsDBO(reuserGuidelines = listOf("", "not a url")),
                ),
                DistributionDBO(rights = RightsDBO(reuserGuidelines = listOf(""))),
            ),
        )

        val distributions = resource.listProperties(DCAT.distribution).toList()
        assertEquals(1, distributions.size)
        assertNull(distributions.first().`object`.asResource().getProperty(DCTerms.rights))
    }

    @Test
    fun standardEmitsOneSeeAlsoPerLink() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-standard")

        resource.addConformsTo(
            listOf(
                StandardDBO(
                    prefLabel = LocalizedStrings(nb = "SOSI"),
                    seeAlso = listOf("http://standard-1", "", "http://standard-2"),
                ),
            ),
        )

        val standards = resource.listProperties(DCTerms.conformsTo).toList()
        assertEquals(1, standards.size)
        val standard = standards.first().`object`.asResource()
        assertTrue { standard.hasProperty(RDF.type, DCTerms.Standard) }
        assertEquals("SOSI", standard.getProperty(DCTerms.title).string)
        val seeAlso =
            standard
                .listProperties(RDFS.seeAlso)
                .toList()
                .map { it.`object`.asResource().uri }
                .sorted()
        assertEquals(listOf("http://standard-1", "http://standard-2"), seeAlso)
    }

    @Test
    fun distributionWithOnlyStandardLinkIsIncluded() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-standard-only")

        resource.addDatasetDistribution(
            DCAT.distribution,
            listOf(DistributionDBO(conformsTo = listOf(StandardDBO(seeAlso = listOf("http://standard"))))),
        )

        val distribution = resource.getProperty(DCAT.distribution).`object`.asResource()
        val standard = distribution.getProperty(DCTerms.conformsTo).`object`.asResource()
        assertEquals("http://standard", standard.getProperty(RDFS.seeAlso).`object`.asResource().uri)
    }

    @Test
    fun distributionWithOnlyStandardTitleIsIncluded() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-standard-title-only")

        resource.addDatasetDistribution(
            DCAT.distribution,
            listOf(DistributionDBO(conformsTo = listOf(StandardDBO(prefLabel = LocalizedStrings(nb = "SOSI"))))),
        )

        val distribution = resource.getProperty(DCAT.distribution).`object`.asResource()
        val standard = distribution.getProperty(DCTerms.conformsTo).`object`.asResource()
        assertEquals("SOSI", standard.getProperty(DCTerms.title).string)
    }

    @Test
    fun distributionWithOnlyMobilityFieldsIsIncluded() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-mobility-only")

        resource.addDatasetDistribution(
            DCAT.distribution,
            listOf(
                DistributionDBO(mobilityDataStandard = "http://mobility-data-standard"),
                DistributionDBO(rights = RightsDBO(type = "http://rights-type")),
                DistributionDBO(status = "http://publications.europa.eu/resource/authority/distribution-status/COMPLETED"),
            ),
        )

        assertEquals(3, resource.listProperties(DCAT.distribution).toList().size)
    }

    @Test
    fun distributionStatusEmittedAsLinkedUriForDistributionAndSample() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-status")
        val completed = "http://publications.europa.eu/resource/authority/distribution-status/COMPLETED"
        val deprecated = "http://publications.europa.eu/resource/authority/distribution-status/DEPRECATED"

        resource
            .addDatasetDistribution(DCAT.distribution, listOf(DistributionDBO(status = completed)))
            .addDatasetDistribution(ADMS.sample, listOf(DistributionDBO(status = deprecated)))

        val distribution = resource.getProperty(DCAT.distribution).`object`.asResource()
        assertEquals(completed, distribution.getProperty(ADMS.status).`object`.asResource().uri)

        val sample = resource.getProperty(ADMS.sample).`object`.asResource()
        assertEquals(deprecated, sample.getProperty(ADMS.status).`object`.asResource().uri)
    }

    @Test
    fun distributionWithEmptyStatusIsNotEmitted() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-status-empty")

        resource.addDatasetDistribution(
            DCAT.distribution,
            listOf(DistributionDBO(accessURL = listOf("http://access"), status = "")),
        )

        val distribution = resource.getProperty(DCAT.distribution).`object`.asResource()
        assertNull(distribution.getProperty(ADMS.status))
    }

    @Test
    fun datasetTypeEmitsOneTriplePerValue() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset1")

        resource.addDatasetType(
            listOf(
                "http://publications.europa.eu/resource/authority/dataset-type/TEST_DATA",
                "Kodeliste",
            ),
        )

        val types = resource.listProperties(DCTerms.type).toList()
        assertEquals(2, types.size)
        // URL value -> linked resource, non-URL value -> literal
        assertTrue {
            types.any {
                it.`object`.isResource &&
                    it.`object`.asResource().uri ==
                    "http://publications.europa.eu/resource/authority/dataset-type/TEST_DATA"
            }
        }
        assertTrue {
            types.any { it.`object`.isLiteral && it.`object`.asLiteral().string == "Kodeliste" }
        }
    }

    @Test
    fun wasGeneratedByEmitsOneLinkedResourcePerValidUri() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-provenance")

        resource.safeAddURLs(
            PROV.wasGeneratedBy,
            listOf(
                "https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user",
                "not a uri",
                "https://data.norge.no/vocabulary/provenance-activity-type#ai-creation",
            ),
        )

        assertEquals(
            setOf(
                "https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user",
                "https://data.norge.no/vocabulary/provenance-activity-type#ai-creation",
            ),
            resource.listProperties(PROV.wasGeneratedBy).toList().map { it.`object`.asResource().uri }.toSet(),
        )
    }

    @Test
    fun authoritativeIsSerializedAsQualityAnnotation() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-authoritative").addAuthoritative(true)

        assertTrue { resource.hasProperty(DQV.hasQualityAnnotation, DQVNO.isAuthoritative) }
    }

    @Test
    fun notAuthoritativeAddsNoQualityAnnotation() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-authoritative").addAuthoritative(false).addAuthoritative(null)

        assertFalse { resource.hasProperty(DQV.hasQualityAnnotation) }
    }

    @Test
    fun qualityAnnotationIsSerializedAccordingToDqvApNo() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-quality")

        resource.addQualityAnnotations(
            listOf(
                QualityAnnotation(
                    inDimension = listOf("https://data.norge.no/vocabulary/quality-dimension#currentness"),
                    hasBody = LocalizedStrings(nb = "Oppdateres daglig", en = "Updated daily"),
                ),
            ),
        )

        val annotation = resource.getPropertyResourceValue(DQV.hasQualityAnnotation)
        assertNotNull(annotation)
        assertTrue { annotation.hasProperty(RDF.type, DQV.QualityAnnotation) }
        assertTrue { annotation.hasProperty(OA.motivatedBy, DQV.qualityAssessment) }
        assertTrue { annotation.hasProperty(OA.hasTarget, resource) }
        assertEquals(
            listOf("https://data.norge.no/vocabulary/quality-dimension#currentness"),
            annotation.listProperties(DQV.inDimension).toList().map { it.`object`.asResource().uri },
        )

        val bodiesByLanguage =
            annotation
                .listProperties(OA.hasBody)
                .toList()
                .map { it.`object`.asResource() }
                .associate { it.getPropertyResourceValue(DCTerms.language).uri to it.getProperty(RDF.value).string }
        assertEquals(
            mapOf(
                LinguisticSystem.NOB.uri to "Oppdateres daglig",
                LinguisticSystem.ENG.uri to "Updated daily",
            ),
            bodiesByLanguage,
        )
    }

    @Test
    fun eachQualityAnnotationIsSerializedAsSeparateNode() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-quality")

        resource.addQualityAnnotations(
            listOf(
                QualityAnnotation(
                    inDimension = listOf("https://data.norge.no/vocabulary/quality-dimension#currentness"),
                    hasBody = LocalizedStrings(nb = "Aktualitet"),
                ),
                QualityAnnotation(
                    inDimension = listOf("https://data.norge.no/vocabulary/quality-dimension#delay"),
                    hasBody = LocalizedStrings(nb = "Tidsdifferanse"),
                ),
            ),
        )

        val dimensions =
            resource
                .listProperties(DQV.hasQualityAnnotation)
                .toList()
                .map { it.`object`.asResource().getPropertyResourceValue(DQV.inDimension).uri }
                .sorted()
        assertEquals(
            listOf(
                "https://data.norge.no/vocabulary/quality-dimension#currentness",
                "https://data.norge.no/vocabulary/quality-dimension#delay",
            ),
            dimensions,
        )
    }

    @Test
    fun qualityAnnotationWithMultipleDimensionsEmitsAllValidUris() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-quality")

        resource.addQualityAnnotations(
            listOf(
                QualityAnnotation(
                    inDimension =
                    listOf(
                        "https://data.norge.no/vocabulary/quality-dimension#currentness",
                        "not a uri",
                        "https://data.norge.no/vocabulary/quality-dimension#delay",
                    ),
                    hasBody = LocalizedStrings(nb = "Tekst"),
                ),
            ),
        )

        val annotation = resource.getPropertyResourceValue(DQV.hasQualityAnnotation)
        assertNotNull(annotation)
        assertEquals(
            listOf(
                "https://data.norge.no/vocabulary/quality-dimension#currentness",
                "https://data.norge.no/vocabulary/quality-dimension#delay",
            ),
            annotation
                .listProperties(DQV.inDimension)
                .toList()
                .map { it.`object`.asResource().uri }
                .sorted(),
        )
    }

    @Test
    fun qualityAnnotationWithInvalidDimensionIsSerializedWithoutDimension() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-quality")

        resource.addQualityAnnotations(
            listOf(QualityAnnotation(inDimension = listOf("not a uri"), hasBody = LocalizedStrings(nb = "Tekst"))),
        )

        val annotation = resource.getPropertyResourceValue(DQV.hasQualityAnnotation)
        assertNotNull(annotation)
        assertFalse { annotation.hasProperty(DQV.inDimension) }
        assertTrue { annotation.hasProperty(OA.hasBody) }
    }

    @Test
    fun qualityAnnotationWithoutBodyTextIsNotSerialized() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-quality")

        resource.addQualityAnnotations(
            listOf(
                QualityAnnotation(inDimension = listOf("https://data.norge.no/vocabulary/quality-dimension#accuracy")),
                QualityAnnotation(
                    inDimension = listOf("https://data.norge.no/vocabulary/quality-dimension#accuracy"),
                    hasBody = LocalizedStrings(nb = " ", en = ""),
                ),
            ),
        )

        assertFalse { resource.hasProperty(DQV.hasQualityAnnotation) }
    }

    @Test
    fun nullQualityAnnotationsAddsNothing() {
        val model = ModelFactory.createDefaultModel()
        val resource = model.createResource("http://my-dataset-quality")

        resource.addQualityAnnotations(null)

        assertFalse { resource.hasProperty(DQV.hasQualityAnnotation) }
    }

    @Test
    fun legacyAndNewQualityAnnotationsAreBothSerialized() {
        val model = ModelFactory.createDefaultModel()
        val dataset =
            DatasetDBO(
                id = "1",
                catalogId = "1",
                lastModified = null,
                uri = "http://my-dataset-quality",
                currentness = QualityAnnotationDBO(hasBody = LocalizedStrings(nb = "Legacy")),
                qualityAnnotations =
                listOf(
                    QualityAnnotation(
                        inDimension = listOf("https://data.norge.no/vocabulary/quality-dimension#currentness"),
                        hasBody = LocalizedStrings(nb = "Ny"),
                    ),
                ),
            )

        val resource =
            model.addDatasetResource(
                dataset,
                SeriesData(inSeries = null, next = null, prev = null, first = null, last = null),
                "http://catalogs",
                "http://publisher",
            )

        val annotations = resource.listProperties(DQV.hasQualityAnnotation).toList().map { it.`object`.asResource() }
        assertEquals(2, annotations.size)
        assertTrue { annotations.all { it.hasProperty(OA.motivatedBy, DQV.qualityAssessment) } }
        assertEquals(
            setOf(
                DQV.Currentness.uri,
                "https://data.norge.no/vocabulary/quality-dimension#currentness",
            ),
            annotations.map { it.getPropertyResourceValue(DQV.inDimension).uri }.toSet(),
        )
    }

    @Test
    fun nullOrEmptyDatasetTypeAddsNothing() {
        val model = ModelFactory.createDefaultModel()

        val nullResource = model.createResource("http://my-dataset-null")
        nullResource.addDatasetType(null)
        assertFalse { nullResource.hasProperty(DCTerms.type) }

        val emptyResource = model.createResource("http://my-dataset-empty")
        emptyResource.addDatasetType(emptyList())
        assertFalse { emptyResource.hasProperty(DCTerms.type) }
    }
}
