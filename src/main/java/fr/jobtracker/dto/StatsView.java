package fr.jobtracker.dto;

import java.util.List;

public record StatsView(long total, List<LabelCount> byStatus, List<LabelCount> byMonth,
                        Double responseRate, Double interviewRate, List<LabelCount> bySource) {}
