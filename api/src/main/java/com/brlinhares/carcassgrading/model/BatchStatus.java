package com.brlinhares.carcassgrading.model;

/**
 * Batch life cycle (SRS 8.2): received, in slaughter, graded, report issued. A correction after
 * validation moves the batch to UNDER_REVIEW and issues a new report version (RN08).
 */
public enum BatchStatus {
    RECEIVED, IN_SLAUGHTER, GRADED, UNDER_REVIEW, REPORT_ISSUED
}
