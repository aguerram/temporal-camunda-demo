package com.demo.temporal.activity;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface EmailActivity {

    @ActivityMethod
    void sendContractEmail(String companyName, String email);

    @ActivityMethod
    void sendRegretEmail(String companyName, String email, String reason);
}
