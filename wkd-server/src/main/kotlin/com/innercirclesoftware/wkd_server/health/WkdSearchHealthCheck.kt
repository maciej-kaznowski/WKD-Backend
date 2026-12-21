package com.innercirclesoftware.wkd_server.health

import arrow.core.flatMap
import arrow.core.getOrElse
import arrow.core.left
import arrow.core.right
import com.innercirclesoftware.wkd_api.models.Journey
import com.innercirclesoftware.wkd_api.models.Station
import com.innercirclesoftware.wkd_core.Wkd
import com.innercirclesoftware.wkd_core.health.HealthReportingService
import com.innercirclesoftware.wkd_core.services.JourneyService
import io.micronaut.context.annotation.Context
import io.micronaut.context.annotation.Requires
import io.micronaut.management.endpoint.info.InfoEndpoint
import io.micronaut.management.health.indicator.AbstractHealthIndicator
import io.micronaut.runtime.context.scope.Refreshable
import jakarta.inject.Inject
import java.time.LocalDate
import java.time.LocalTime

@Context
@Refreshable
@Requires(beans = [InfoEndpoint::class])
class WkdSearchHealthCheck @Inject constructor(
    private val journeyService: JourneyService,
    private val healthReportingService: HealthReportingService,
) : AbstractHealthIndicator<List<Journey>>() {

    private val time: LocalTime = LocalTime.of(9, 0)
    private val from: Station = Station.GRODZISK_MAZ_RADONSKA
    private val to: Station = Station.WARSZAWA_SRODMIESCIE_WKD

    override fun getHealthInformation(): List<Journey> {
        val journeyTime = LocalDate.now(Wkd.TIMEZONE)
            .atTime(time)
            .atZone(Wkd.TIMEZONE)
            .toInstant()
        return journeyService.searchJourneys(journeyTime, from, to)
            .mapLeft { error -> "Failed to search journeys: $error" }
            .flatMap { journeys ->
                if (journeys.isNotEmpty()) journeys.right() else "No journeys returned".left()
            }
            .onRight { healthReportingService.reportInternalCheck() }
            .onLeft { healthReportingService.reportInternalCheck(success = false) }
            .getOrElse { error -> throw IllegalStateException(error) }
    }

    override fun getName(): String = "Search scraping"
}
