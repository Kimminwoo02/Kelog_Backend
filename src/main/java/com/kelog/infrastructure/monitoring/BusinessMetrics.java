package com.kelog.infrastructure.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class BusinessMetrics {

    private final Counter postCreatedCounter;
    private final Counter postViewCounter;
    private final Counter commentCreatedCounter;
    private final Counter userRegisteredCounter;
    private final Counter loginSuccessCounter;
    private final Counter loginFailureCounter;
    private final Counter followCounter;
    private final Timer postCreationTimer;

    public BusinessMetrics(MeterRegistry registry) {
        // Counters
        this.postCreatedCounter = Counter.builder("kelog.posts.created")
                .description("Total number of posts created")
                .register(registry);

        this.postViewCounter = Counter.builder("kelog.posts.views")
                .description("Total number of post views")
                .register(registry);

        this.commentCreatedCounter = Counter.builder("kelog.comments.created")
                .description("Total number of comments created")
                .register(registry);

        this.userRegisteredCounter = Counter.builder("kelog.users.registered")
                .description("Total number of users registered")
                .register(registry);

        this.loginSuccessCounter = Counter.builder("kelog.auth.login")
                .tag("status", "success")
                .description("Total number of successful logins")
                .register(registry);

        this.loginFailureCounter = Counter.builder("kelog.auth.login")
                .tag("status", "failure")
                .description("Total number of failed logins")
                .register(registry);

        this.followCounter = Counter.builder("kelog.follows.created")
                .description("Total number of follows")
                .register(registry);

        // Timers
        this.postCreationTimer = Timer.builder("kelog.posts.creation.time")
                .description("Time taken to create a post")
                .register(registry);
    }

    public void incrementPostCreated() {
        postCreatedCounter.increment();
    }

    public void incrementPostView() {
        postViewCounter.increment();
    }

    public void incrementCommentCreated() {
        commentCreatedCounter.increment();
    }

    public void incrementUserRegistered() {
        userRegisteredCounter.increment();
    }

    public void incrementLoginSuccess() {
        loginSuccessCounter.increment();
    }

    public void incrementLoginFailure() {
        loginFailureCounter.increment();
    }

    public void incrementFollow() {
        followCounter.increment();
    }

    public void recordPostCreationTime(long milliseconds) {
        postCreationTimer.record(milliseconds, TimeUnit.MILLISECONDS);
    }

    public Timer.Sample startPostCreationTimer() {
        return Timer.start();
    }

    public void stopPostCreationTimer(Timer.Sample sample) {
        sample.stop(postCreationTimer);
    }
}
