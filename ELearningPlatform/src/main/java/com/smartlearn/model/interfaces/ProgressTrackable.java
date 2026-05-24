package com.smartlearn.model.interfaces;

public interface ProgressTrackable {
    double getProgressPercent();
    void updateProgress(double newProgress);
}
