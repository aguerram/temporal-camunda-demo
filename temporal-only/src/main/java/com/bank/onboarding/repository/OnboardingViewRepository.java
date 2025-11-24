package com.bank.onboarding.repository;

import com.bank.onboarding.model.OnboardingView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OnboardingViewRepository extends JpaRepository<OnboardingView, String> {
}
