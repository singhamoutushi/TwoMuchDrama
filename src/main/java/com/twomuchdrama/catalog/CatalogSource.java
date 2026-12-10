package com.twomuchdrama.catalog;

import com.twomuchdrama.model.ContentType;

import java.io.IOException;
import java.util.List;

public interface CatalogSource {
    String getId();

    String getDisplayName();

    ContentType getContentType();

    void sync(SyncContext context) throws IOException;

    TitleDetails loadDetails(String externalId) throws IOException;

    interface SyncContext {
        int startPage();

        void save(List<CatalogItem> items, int pageReached);

        void progress(int percent, String message);

        boolean isCancelled();
    }
}
