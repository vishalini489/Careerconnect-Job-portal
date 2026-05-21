package com.job.designpatterns.strategy;

import com.job.entity.Job;
import com.job.enums.JobType;

import java.util.Comparator;
import java.util.List;

public class SortByTypeStrategy implements JobSortStrategy {

    @Override
    public List<Job> sort(List<Job> jobs) {
        return jobs.stream()
                .sorted(Comparator.comparing(
                        job -> job.getType() != null ? job.getType().name() : JobType.FULL_TIME.name()
                ))
                .toList();
    }
}

