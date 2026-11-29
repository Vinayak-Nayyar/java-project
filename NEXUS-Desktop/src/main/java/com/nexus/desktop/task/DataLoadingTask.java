package com.nexus.desktop.task;

import javafx.concurrent.Task;
import java.util.List;
import java.util.concurrent.Callable;

public class DataLoadingTask<T> extends Task<List<T>> {
    private final Callable<List<T>> loader;

    public DataLoadingTask(Callable<List<T>> loader) {
        this.loader = loader;
    }

    @Override
    protected List<T> call() throws Exception {
        return loader.call();
    }
}
