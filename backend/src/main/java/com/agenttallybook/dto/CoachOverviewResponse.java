package com.agenttallybook.dto;

import com.agenttallybook.domain.MasteryStatus;
import java.util.List;
import java.util.Map;

public record CoachOverviewResponse(
        String overallAssessment,
        String focusArea,
        List<WeakNoteSummary> weakNotes,
        List<Long> suggestedNoteIds,
        Map<MasteryStatus, Integer> masteryDistribution,
        int totalNotes,
        int openWeaknessCount
) {
}
