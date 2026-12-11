package com.loginext.challenge.driverAllocation.controller;

import com.loginext.challenge.driverAllocation.dto.DltReplayRequest;
import com.loginext.challenge.driverAllocation.kafka.recovery.DltReplayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "allocation.kafka",
        name = "enabled",
        havingValue = "true"
)
@RequestMapping("/internal/kafka/dlt")
public class DltReplayController {


    private final DltReplayService replayService;

    public Map<String,Object>replay(@Valid @RequestBody
                                    DltReplayRequest request){

        return replayService.replay(
                request.partition(),
                request.offset()
        );
    }




}
