package com.job.external.arbeitnow;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ArbeitNowJob {

    @JsonProperty("company_name")
    private String companyName;

    private String title;
    private String description;
    private String location;
    private Boolean remote;
    private List<String> tags;

    @JsonProperty("job_types")
    private List<String> jobTypes;

    private String url;

    @JsonProperty("created_at")
    private String createdAt;
}
