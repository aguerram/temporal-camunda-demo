package com.demo.camunda.service;

import com.demo.common.model.SalesQualificationRequest;
import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.ProcessInstanceEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class WorkflowService {

    @Autowired
    private ZeebeClient zeebeClient;

    public String startSalesQualificationProcess(SalesQualificationRequest request) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("companyName", request.getCompanyName());
        variables.put("contactEmail", request.getContactEmail());
        variables.put("interestedInOnlineMonitoring", request.getInterestedInOnlineMonitoring());
        variables.put("interestedInPOS", request.getInterestedInPOS());
        variables.put("annualRevenue", request.getAnnualRevenue());
        variables.put("numberOfEmployees", request.getNumberOfEmployees());
        variables.put("isCurrentCustomer", request.getIsCurrentCustomer());

        ProcessInstanceEvent event = zeebeClient.newCreateInstanceCommand()
                .bpmnProcessId("sales-qualification-process")
                .latestVersion()
                .variables(variables)
                .send()
                .join();

        return String.valueOf(event.getProcessInstanceKey());
    }
}
