package com.autodev.logs;

import com.autodev.model.BuildResult;

public class FakeLogGenerator {

    public BuildResult compilationFailure() {
        String log = """
                Started by user admin
                Building in workspace /var/lib/jenkins/workspace/my-service
                [INFO] Building my-service 2.4.1-SNAPSHOT
                [INFO] --- maven-compiler-plugin:3.11.0:compile ---
                [ERROR] /src/main/java/com/anila/service/OrderService.java:[83,25] error: cannot find symbol
                [ERROR]   symbol:   method calculateDiscount(Order, String)
                [ERROR]   location: class com.anila.pricing.PricingEngine
                [ERROR] 2 errors
                [INFO] BUILD FAILURE
                [INFO] Total time: 14.382 s
                Finished: FAILURE
                """;
        return new BuildResult("my-service", "#142", "FAILURE", "COMPILE", log);
    }

    public BuildResult testFailure() {
        String log = """
                Started by user admin
                Building in workspace /var/lib/jenkins/workspace/payment-service
                [INFO] Building payment-service 1.9.0
                [INFO] --- maven-surefire-plugin:3.1.2:test ---
                [ERROR] Tests run: 8, Failures: 2, Errors: 0
                [ERROR] FAILED: testRefundExceedsOriginalAmount
                  Expected: throws IllegalArgumentException
                  Actual: no exception thrown
                [INFO] BUILD FAILURE
                [INFO] Total time: 43.817 s
                Finished: FAILURE
                """;
        return new BuildResult("payment-service", "#89", "FAILURE", "TEST", log);
    }

    public BuildResult oomFailure() {
        String log = """
                Started by timer
                Building in workspace /var/lib/jenkins/workspace/data-processor
                [INFO] Building data-processor 3.2.0
                [ERROR] java.lang.OutOfMemoryError: Java heap space
                \tat com.anila.DataAggregator.loadAllRecords(DataAggregator.java:203)
                [ERROR] The forked VM terminated without properly saying goodbye.
                [INFO] BUILD FAILURE
                [INFO] Total time: 2:14 min
                Finished: FAILURE
                """;
        return new BuildResult("data-processor", "#33", "FAILURE", "OOM", log);
    }
}