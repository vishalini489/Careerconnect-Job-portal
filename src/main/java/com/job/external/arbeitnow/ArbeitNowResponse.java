package com.job.external.arbeitnow;

import lombok.Data;

import java.util.List;

@Data
public class ArbeitNowResponse {
    private List<ArbeitNowJob> data;
}
