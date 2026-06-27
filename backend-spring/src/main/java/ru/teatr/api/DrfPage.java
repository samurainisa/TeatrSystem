package ru.teatr.api;

import java.util.List;

public class DrfPage<T> {
    private final long count;
    private final String next;
    private final String previous;
    private final List<T> results;

    public DrfPage(long count, String next, String previous, List<T> results) {
        this.count = count;
        this.next = next;
        this.previous = previous;
        this.results = results;
    }

    public long getCount() {
        return count;
    }

    public String getNext() {
        return next;
    }

    public String getPrevious() {
        return previous;
    }

    public List<T> getResults() {
        return results;
    }
}

