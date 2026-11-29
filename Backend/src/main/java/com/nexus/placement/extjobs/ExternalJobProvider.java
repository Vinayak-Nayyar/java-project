package com.nexus.placement.extjobs;

import java.util.List;

/** One free job source. Add another by implementing this and registering it as a Spring bean. */
public interface ExternalJobProvider {

    /** Short id stored in external_jobs.source, e.g. "remotive". */
    String name();

    /** Human readable name shown in the UI as the attribution. */
    String displayName();

    /** False when the provider needs a free API key that has not been configured. */
    boolean isEnabled();

    List<ExternalJob> fetch() throws Exception;
}
