package com.job.designpatterns.strategy;

import com.job.enums.SortType;
import org.springframework.stereotype.Component;

@Component
public class JobSortContext {

    public JobSortStrategy getStrategy(SortType sortType) {
        return switch (sortType) {
            case TITLE -> new SortByTitleStrategy();
            case TYPE -> new SortByTypeStrategy();
            case DATE -> new SortByDateStrategy();
        };
    }
}
