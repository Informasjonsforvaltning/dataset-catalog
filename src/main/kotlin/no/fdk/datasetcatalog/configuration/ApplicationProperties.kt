package no.fdk.datasetcatalog.configuration

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("application")
data class ApplicationProperties(
    val organizationCatalogHost: String,
    val catalogUriHost: String,
    val datasetCatalogUriHost: String,
    val harvestAdminUri: String,
)
