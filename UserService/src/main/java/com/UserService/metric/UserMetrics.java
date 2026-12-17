package com.UserService.metric;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.metrics.DoubleHistogram;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;
import org.springframework.stereotype.Component;

@Component
public class UserMetrics {
    Meter meter= GlobalOpenTelemetry.getMeter("UserService");
    private final LongCounter findNoOfRequestCounter= meter
            .counterBuilder("user.find_by_id_request")
            .setDescription("Calling The UserService")
            .setUnit("{Request}")
            .build();
    private final LongCounter findNoOfFailuterCounter=meter
            .counterBuilder("user.find_ByIdFailure")
            .setDescription("Calling The UserService")
            .setUnit("{Failure}")
            .build();
    public final DoubleHistogram userRequestDuration= meter
            .histogramBuilder("user.find_by_id.duration")
            .setDescription("Calling The UserService")
            .setUnit("ms")
            .build();
    public void RequestCounter(){
        findNoOfRequestCounter.add(1);
    }
    public void FailCounter(){
        findNoOfFailuterCounter.add(1);
    }

}
