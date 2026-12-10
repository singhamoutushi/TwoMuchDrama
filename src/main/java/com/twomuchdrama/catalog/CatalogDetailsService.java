package com.twomuchdrama.catalog;

import com.twomuchdrama.dao.CatalogDAO;
import com.twomuchdrama.dao.EntertainmentDAO;
import com.twomuchdrama.model.Entertainment;

import java.io.IOException;

public class CatalogDetailsService {
    private final CatalogDAO catalogDAO = new CatalogDAO();
    private final EntertainmentDAO entertainmentDAO = new EntertainmentDAO();

    public static boolean needsDetails(Entertainment e) {
        return !e.isDetailsLoaded() && e.getExternalId() != null && !Entertainment.SOURCE_LOCAL.equals(e.getSource());
    }

    public Entertainment ensureDetails(Entertainment e) throws IOException {
        if (!needsDetails(e)) return e;
        CatalogSource source = CatalogSyncService.get().sourceFor(e.getSource());
        if (source == null) return e;
        TitleDetails details = source.loadDetails(e.getExternalId());
        catalogDAO.saveDetails(e.getId(), details);
        return entertainmentDAO.findById(e.getId()).orElse(e);
    }
}
