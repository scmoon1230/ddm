package com.yesys.dashboard;

import java.util.List;

public record DashboardData(String fromDate, String toDate, String generatedAt,
                            Section projectRun, Section project, long apartCount, long contractorCount,
                            AttachmentSummary apartAttachments, AttachmentSummary contractorAttachments, boolean storageWarning) {
    public record Section(long totalCount, List<StatusCount> statuses, long attachmentCount,
                          long attachmentTotalKb, List<DailyCount> dailyRegistrations) {}
    public record AttachmentSummary(long attachmentCount, long attachmentTotalKb) {}
    public record StatusCount(String code, String name, long count) {}
    public record DailyCount(String date, long count) {}
}