package com.ecc.gateway.integration.forwarding.testcase;

import static com.ecc.gateway.integration.support.TestHeaders.LOCAL_HOST_V;
import static com.ecc.gateway.integration.support.TestHeaders.traefikHttpsHeaders;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import java.util.stream.Stream;
import lombok.Builder;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.support.ParameterDeclarations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

@Builder
public record UntrustedProxyRootLinksTestCase(
    // input
    String path,
    HttpHeaders requestHeaders,
    // expected results
    HttpStatus expectedStatus,
    String expectedBody
) {
    private static final String ROOT_PATH_V = "/api";

    private static final String LOCAL_HTTP_BASE_URL_V = "http://ecc-api.local";

    public static class ArgumentsProvider implements org.junit.jupiter.params.provider.ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ParameterDeclarations parameters, ExtensionContext context) {
            return Stream.of(argumentSet("Spoofed HTTPS headers from untrusted address", spoofedHttpsHeadersTestCase()));
        }
    }

    private static UntrustedProxyRootLinksTestCase spoofedHttpsHeadersTestCase() {
        HttpHeaders headers = traefikHttpsHeaders();
        headers.set(HttpHeaders.HOST, LOCAL_HOST_V);

        return UntrustedProxyRootLinksTestCase.builder()
            .path(ROOT_PATH_V)
            .requestHeaders(headers)
            .expectedStatus(HttpStatus.OK)
            .expectedBody(rootLinksJson(LOCAL_HTTP_BASE_URL_V))
            .build();
    }

    private static String rootLinksJson(String baseUrl) {
        String jobsJson = "\"jobs\":{\"href\":\"" + baseUrl + "/api/jobs\"}";
        String jobJson = "\"job\":{\"href\":\"" + baseUrl + "/api/jobs/{jobId}\",\"templated\":true}";
        String jobRunsJson = "\"jobRuns\":{\"href\":\"" + baseUrl + "/api/job-runs\"}";
        String jobRunJson = "\"jobRun\":{\"href\":\"" + baseUrl + "/api/job-runs/{runId}\",\"templated\":true}";
        String companiesJson = "\"companies\":{\"href\":\"" + baseUrl + "/api/companies\"}";
        String marketsJson = "\"markets\":{\"href\":\"" + baseUrl + "/api/markets\"}";
        String marketsDictionaryJson = "\"marketsDictionary\":{\"href\":\"" + baseUrl + "/api/dictionaries/markets\"}";
        String companiesDictionaryJson = "\"companiesDictionary\":{\"href\":\"" + baseUrl + "/api/dictionaries/companies\"}";
        String marketRecordsJson = "\"marketRecords\":{\"href\":\"" + baseUrl + "/api/data/markets\"}";
        String marketRecordJson = "\"marketRecord\":{\"href\":\"" + baseUrl + "/api/data/markets/{id}\",\"templated\":true}";
        String companyRecordsJson = "\"companyRecords\":{\"href\":\"" + baseUrl + "/api/data/companies\"}";
        String companyRecordJson = "\"companyRecord\":{\"href\":\"" + baseUrl + "/api/data/companies/{id}\",\"templated\":true}";
        String financialDataJson = "\"financialData\":{\"href\":\"" + baseUrl + "/api/data/financial-data\"}";
        String financialDataRecordJson = "\"financialDataRecord\":{\"href\":\"" + baseUrl + "/api/data/financial-data/{id}\",\"templated\":true}";
        String financialGrowthsJson = "\"financialGrowths\":{\"href\":\"" + baseUrl + "/api/data/financial-growths\"}";
        String financialGrowthJson = "\"financialGrowth\":{\"href\":\"" + baseUrl + "/api/data/financial-growths/{id}\",\"templated\":true}";
        String financialRatiosJson = "\"financialRatios\":{\"href\":\"" + baseUrl + "/api/data/financial-ratios\"}";
        String financialRatioJson = "\"financialRatio\":{\"href\":\"" + baseUrl + "/api/data/financial-ratios/{id}\",\"templated\":true}";
        String institutionalSponsorshipsJson = "\"institutionalSponsorships\":{\"href\":\"" + baseUrl + "/api/data/institutional-sponsorships\"}";
        String institutionalSponsorshipJson =
            "\"institutionalSponsorship\":{\"href\":\"" + baseUrl + "/api/data/institutional-sponsorships/{id}\",\"templated\":true}";
        String newProductsOrServicesJson = "\"newProductsOrServices\":{\"href\":\"" + baseUrl + "/api/data/new-products-or-services\"}";
        String newProductOrServiceJson =
            "\"newProductOrService\":{\"href\":\"" + baseUrl + "/api/data/new-products-or-services/{id}\",\"templated\":true}";
        String scoringDataJson = "\"scoringData\":{\"href\":\"" + baseUrl + "/api/data/scoring-data\"}";
        String scoringDataRecordJson = "\"scoringDataRecord\":{\"href\":\"" + baseUrl + "/api/data/scoring-data/{id}\",\"templated\":true}";
        String companyScoresJson = "\"companyScores\":{\"href\":\"" + baseUrl + "/api/company-scores{?page,size,sort,filter,q}\",\"templated\":true}";
        String companyScoreJson = "\"companyScore\":{\"href\":\"" + baseUrl + "/api/company-scores/{companyId}\",\"templated\":true}";
        String marketDirectionsJson = "\"marketDirections\":{\"href\":\"" + baseUrl + "/api/market-directions\"}";
        String companyDetailsJson = "\"companyDetails\":{\"href\":\"" + baseUrl + "/api/company-details/{companyId}\",\"templated\":true}";
        String annualEarningsJson =
            "\"annualEarnings\":{\"href\":\"" + baseUrl + "/api/annual-earnings{?basis,page,size,sort,filter,q}\",\"templated\":true}";
        String reportingSeasonJson = "\"reportingSeason\":{\"href\":\"" + baseUrl + "/api/reporting-season{?fiscalYear}\",\"templated\":true}";
        String watchlistJson = "\"watchlist\":{\"href\":\"" + baseUrl + "/api/watchlist\"}";

        return (
            "{\"status\":\"OK\",\"data\":{\"_links\":{" +
            jobsJson +
            "," +
            jobJson +
            "," +
            jobRunsJson +
            "," +
            jobRunJson +
            "," +
            companiesJson +
            "," +
            marketsJson +
            "," +
            marketsDictionaryJson +
            "," +
            companiesDictionaryJson +
            "," +
            marketRecordsJson +
            "," +
            marketRecordJson +
            "," +
            companyRecordsJson +
            "," +
            companyRecordJson +
            "," +
            financialDataJson +
            "," +
            financialDataRecordJson +
            "," +
            financialGrowthsJson +
            "," +
            financialGrowthJson +
            "," +
            financialRatiosJson +
            "," +
            financialRatioJson +
            "," +
            institutionalSponsorshipsJson +
            "," +
            institutionalSponsorshipJson +
            "," +
            newProductsOrServicesJson +
            "," +
            newProductOrServiceJson +
            "," +
            scoringDataJson +
            "," +
            scoringDataRecordJson +
            "," +
            companyScoresJson +
            "," +
            companyScoreJson +
            "," +
            marketDirectionsJson +
            "," +
            companyDetailsJson +
            "," +
            annualEarningsJson +
            "," +
            reportingSeasonJson +
            "," +
            watchlistJson +
            "}},\"errors\":[]}"
        );
    }
}
