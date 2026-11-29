package com.nexus.desktop.task;

import javafx.concurrent.Task;
import java.util.concurrent.Callable;

/**
 * Generic reusable JavaFX background Task for executing REST API operations asynchronously.
 */
public class ApiTask<T> extends Task<T> {
    private final Callable<T> callable;

    public ApiTask(Callable<T> callable) {
        this.callable = callable;
    }

    @Override
    protected T call() throws Exception {
        return callable.call();
    }

    public static <T> void execute(Callable<T> callable,
                                   java.util.function.Consumer<T> onSuccess,
                                   java.util.function.Consumer<Throwable> onFailure) {
        ApiTask<T> task = new ApiTask<>(callable);
        if (onSuccess != null) {
            task.setOnSucceeded(e -> onSuccess.accept(task.getValue()));
        }
        if (onFailure != null) {
            task.setOnFailed(e -> onFailure.accept(task.getException()));
        }
        new Thread(task, "nexus-api-task").start();
    }
}
