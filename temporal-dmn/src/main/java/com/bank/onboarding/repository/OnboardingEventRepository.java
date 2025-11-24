package com.bank.onboarding.repository;

import com.bank.onboarding.model.OnboardingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OnboardingEventRepository extends JpaRepository<OnboardingEvent, Long> {
    List<OnboardingEvent> findByWorkflowIdOrderByCreatedAtAsc(String workflowId);
}
