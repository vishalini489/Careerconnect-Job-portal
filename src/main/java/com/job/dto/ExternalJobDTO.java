package com.job.dto;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;

@Value
@Builder
public class ExternalJobDTO {
    String title;
    String company;
    String location;
    boolean remote;
    List<String> tags;
    List<String> jobTypes;
    String url;
    LocalDate postedOn;
}
