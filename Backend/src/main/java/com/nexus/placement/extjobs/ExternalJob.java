package com.nexus.placement.extjobs;

import java.time.LocalDateTime;

/** A vacancy fetched from an outside job board. Kept separate from campus placement jobs. */
public record ExternalJob(
        String source,
        String sourceJobId,
        String title,
        String company,
        String location,
        String jobType,
        String category,
        String tags,
        String salaryText,
        String description,
        String applyUrl,
        LocalDateTime publishedAt) {
}
